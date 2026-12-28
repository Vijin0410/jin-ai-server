"""初始化本机 Nacos 开发环境，检查远程配置和服务注册。"""
import argparse
import json
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BASE = "http://127.0.0.1:8848/nacos/v3/"
NS = "jin-ai-dev"
GROUP = "JIN_AI"
SERVICES = ("jin-ai-admin", "jin-ai-runtime", "jin-ai-gateway")
ROLE = "jinai-dev-services"


class NacosError(RuntimeError):
    pass


def call(path, params=None, *, token=None, post=False):
    params = urllib.parse.urlencode(params or {})
    url = BASE + path
    if not post and params:
        url += "?" + params
    request = urllib.request.Request(url, data=params.encode() if post else None)
    if token:
        request.add_header("accessToken", token)
    try:
        with urllib.request.urlopen(request, timeout=5) as response:
            doc = json.load(response)
    except urllib.error.HTTPError as error:
        raise NacosError(f"{path} HTTP {error.code}") from None
    except (ValueError, OSError):
        raise NacosError(f"{path} unavailable") from None
    if str(doc.get("code", 0)) not in ("0", "200"):
        raise NacosError(f"{path} code {doc.get('code')}")
    return doc.get("data", doc)


def login(name, password):
    result = call("auth/user/login", {"username": name, "password": password}, post=True)
    if not result.get("accessToken"):
        raise NacosError("No login token")
    return result["accessToken"]


def read_env():
    return dict(line.split("=", 1) for line in (ROOT / ".env.nacos").read_text(encoding="utf-8-sig").splitlines()
                if "=" in line and not line.startswith("#"))


def config_key(service):
    return {"namespaceId": NS, "groupName": GROUP, "dataId": service + ".yaml"}


def setup(env):
    """只补齐开发空间中缺失的资源，保留控制台里已经修改过的配置。"""
    password = env["NACOS_ADMIN_PASSWORD"]
    try:
        token = login("nacos", password)
    except NacosError:
        call("auth/user/admin", {"password": password}, post=True)
        token = login("nacos", password)
    print("Nacos local administrator OK")
    namespaces = call("admin/core/namespace/list", token=token)
    if not any(row.get("namespace", row.get("namespaceId")) == NS for row in namespaces):
        call("admin/core/namespace", {"namespaceId": NS, "namespaceName": NS}, token=token, post=True)
        print("Created", NS)
    name = env["NACOS_USERNAME"]
    try:
        login(name, env["NACOS_PASSWORD"])
    except NacosError:
        call("auth/user", {"username": name, "password": env["NACOS_PASSWORD"]}, token=token, post=True)
        print("Created development client")
    for path, query, record in [
        ("auth/role", {"username": name}, {"username": name, "role": ROLE}),
        ("auth/permission", {"role": ROLE}, {"role": ROLE, "resource": NS + ":" + GROUP + ":*", "action": "rw"}),
    ]:
        items = call(path + "/list", dict(query, pageNo=1, pageSize=100), token=token)
        rows = items["pageItems"] if isinstance(items, dict) else items
        if not any(all(row.get(k) == v for k, v in record.items()) for row in rows):
            call(path, record, token=token, post=True)
            print("Created", path)
    for service in SERVICES:
        params = config_key(service)
        try:
            call("client/cs/config", params, token=token)
            print("Keeping", service)
        except NacosError as error:
            if not any(x in str(error) for x in ("404", "20004")):
                raise
            content = (ROOT / "deploy" / "nacos" / params["dataId"]).read_text(encoding="utf-8")
            call("admin/cs/config", dict(params, content=content, type="yaml"), token=token, post=True)
            print("Published", params["dataId"])


def verify(env, instances=True):
    """使用应用账号读配置，再用注册元数据验证 Java 实例实际加载了对应环境的配置。"""
    token = login(env["NACOS_USERNAME"], env["NACOS_PASSWORD"])
    for service in SERVICES:
        doc = call("client/cs/config", config_key(service), token=token)
        if not doc.get("content"):
            raise NacosError(f"Empty {service} configuration")
        print(service, "config OK", end=" ")
        if instances:
            result = call("client/ns/instance/list", {"namespaceId": NS, "groupName": GROUP,
                                                      "serviceName": service, "healthyOnly": "true"}, token=token)
            # Nacos v3 client API 直接返回实例列表。
            hosts = [h for h in result if h.get("healthy") and h.get("enabled")]
            print([f"{h['ip']}:{h['port']} {h.get('metadata', {}).get('jin-environment')}" for h in hosts])
            if not hosts or any(h.get("metadata", {}).get("jin-environment") != NS for h in hosts):
                raise NacosError("Missing healthy registration or remote metadata")
        else:
            print()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("action", choices=["init", "check"])
    action = parser.parse_args().action
    env = read_env()
    if env["NACOS_NAMESPACE"] != NS or env["NACOS_SERVER_ADDR"] != "127.0.0.1:8848":
        raise SystemExit("Local development only")
    if action == "init":
        setup(env)
        time.sleep(3)
    verify(env, action == "check")


if __name__ == "__main__":
    try:
        main()
    except NacosError as exc:
        sys.exit(str(exc))
