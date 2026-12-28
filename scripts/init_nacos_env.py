"""首次部署时生成本机 Nacos 凭据，保留已有文件，避免与持久卷中的账号配置失配。"""
import base64
from pathlib import Path
import secrets

target = Path(__file__).resolve().parents[1] / ".env.nacos"
values = {
    "NACOS_AUTH_TOKEN": base64.b64encode(secrets.token_bytes(48)).decode("ascii"),
    "NACOS_AUTH_IDENTITY_KEY": "jin" + secrets.token_hex(12),
    "NACOS_AUTH_IDENTITY_VALUE": secrets.token_hex(32),
    "NACOS_ADMIN_PASSWORD": secrets.token_hex(16),
    "NACOS_USERNAME": "jinai-dev",
    "NACOS_PASSWORD": secrets.token_hex(16),
    "NACOS_SERVER_ADDR": "127.0.0.1:8848",
    "NACOS_NAMESPACE": "jin-ai-dev",
    "NACOS_REGISTER_IP": "127.0.0.1",
}
if target.exists():
    raise SystemExit("Keeping existing .env.nacos")
with target.open("x", encoding="ascii") as stream:
    for key, value in values.items():
        print(f"{key}={value}", file=stream)
print("Created local .env.nacos")
