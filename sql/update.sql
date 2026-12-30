-- 2026-12-30 · 1.2a 接入方登记、企业映射、审计与平台菜单。
-- 前置：已安装管理库 P0 系统表与平台 ROOT。仅新增表、索引和菜单，已有登录需重新登录。
BEGIN;
-- PostgreSQL：三张登记表都归平台租户管理，目标企业只保存在 target_tenant_id。
CREATE TABLE IF NOT EXISTS ai_client (
    id            bigint PRIMARY KEY,
    tenant_id     bigint NOT NULL CHECK (tenant_id = 1),
    client_id     varchar(64) NOT NULL UNIQUE,
    name          varchar(64) NOT NULL,
    trust_ref     varchar(64) NOT NULL,
    key_version   varchar(32) NOT NULL,
    status        integer NOT NULL DEFAULT 0 CHECK (status IN (0, 1)),
    revision      integer NOT NULL DEFAULT 0,
    create_by     bigint NOT NULL,
    create_time   timestamp NOT NULL,
    update_by     bigint NOT NULL,
    update_time   timestamp NOT NULL,
    deleted       integer NOT NULL DEFAULT 0
);
COMMENT ON TABLE ai_client IS '平台登记的业务接入方';
COMMENT ON COLUMN ai_client.id IS '接入方记录ID';
COMMENT ON COLUMN ai_client.tenant_id IS '管理记录所属平台租户ID';
COMMENT ON COLUMN ai_client.client_id IS '接入方标识';
COMMENT ON COLUMN ai_client.name IS '接入方名称';
COMMENT ON COLUMN ai_client.trust_ref IS '部署环境中的信任配置别名';
COMMENT ON COLUMN ai_client.key_version IS '登记的公钥版本';
COMMENT ON COLUMN ai_client.status IS '接入方状态（1启用 0停用）';
COMMENT ON COLUMN ai_client.revision IS '变更版本号';
COMMENT ON COLUMN ai_client.create_by IS '创建人ID';
COMMENT ON COLUMN ai_client.create_time IS '创建时间';
COMMENT ON COLUMN ai_client.update_by IS '更新人ID';
COMMENT ON COLUMN ai_client.update_time IS '更新时间';
COMMENT ON COLUMN ai_client.deleted IS '逻辑删除（0未删除 1已删除）';

CREATE TABLE IF NOT EXISTS ai_client_mapping (
    id                  bigint PRIMARY KEY,
    tenant_id           bigint NOT NULL CHECK (tenant_id = 1),
    client_id           varchar(64) NOT NULL REFERENCES ai_client(client_id),
    external_tenant_id  varchar(64) NOT NULL,
    target_tenant_id    bigint NOT NULL REFERENCES sys_tenant(id) CHECK (target_tenant_id > 1),
    status              integer NOT NULL DEFAULT 1 CHECK (status IN (0, 1)),
    revision            integer NOT NULL DEFAULT 0,
    create_by           bigint NOT NULL,
    create_time         timestamp NOT NULL,
    update_by           bigint NOT NULL,
    update_time         timestamp NOT NULL,
    deleted             integer NOT NULL DEFAULT 0,
    UNIQUE (client_id, external_tenant_id, target_tenant_id)
);
-- 同一来源只能有一个启用的目标。保留已停用的映射，恢复时也要通过唯一索引。
CREATE UNIQUE INDEX IF NOT EXISTS uk_ai_client_mapping_active
    ON ai_client_mapping (client_id, external_tenant_id) WHERE status = 1 AND deleted = 0;
COMMENT ON TABLE ai_client_mapping IS '接入方外部企业与平台企业的映射';
COMMENT ON COLUMN ai_client_mapping.id IS '映射记录ID';
COMMENT ON COLUMN ai_client_mapping.tenant_id IS '管理记录所属平台租户ID';
COMMENT ON COLUMN ai_client_mapping.client_id IS '接入方标识';
COMMENT ON COLUMN ai_client_mapping.external_tenant_id IS '外部企业号';
COMMENT ON COLUMN ai_client_mapping.target_tenant_id IS '目标平台企业ID';
COMMENT ON COLUMN ai_client_mapping.status IS '映射状态（1启用 0停用）';
COMMENT ON COLUMN ai_client_mapping.revision IS '变更版本号';
COMMENT ON COLUMN ai_client_mapping.create_by IS '创建人ID';
COMMENT ON COLUMN ai_client_mapping.create_time IS '创建时间';
COMMENT ON COLUMN ai_client_mapping.update_by IS '更新人ID';
COMMENT ON COLUMN ai_client_mapping.update_time IS '更新时间';
COMMENT ON COLUMN ai_client_mapping.deleted IS '逻辑删除（0未删除 1已删除）';

CREATE TABLE IF NOT EXISTS ai_client_audit (
    id                  bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tenant_id           bigint NOT NULL CHECK (tenant_id = 1),
    client_id           varchar(64) NOT NULL REFERENCES ai_client(client_id),
    action              varchar(32) NOT NULL,
    external_tenant_id  varchar(64),
    target_tenant_id    bigint,
    previous_version    varchar(32),
    key_version         varchar(32) NOT NULL,
    operator_id         bigint NOT NULL,
    operator_name       varchar(64) NOT NULL,
    create_time         timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_ai_client_audit_history ON ai_client_audit (client_id, id DESC);
COMMENT ON TABLE ai_client_audit IS '平台接入与映射变更审计';
COMMENT ON COLUMN ai_client_audit.id IS '审计记录ID';
COMMENT ON COLUMN ai_client_audit.tenant_id IS '管理记录所属平台租户ID';
COMMENT ON COLUMN ai_client_audit.client_id IS '接入方标识';
COMMENT ON COLUMN ai_client_audit.action IS '变更动作';
COMMENT ON COLUMN ai_client_audit.external_tenant_id IS '外部企业号';
COMMENT ON COLUMN ai_client_audit.target_tenant_id IS '目标平台企业ID';
COMMENT ON COLUMN ai_client_audit.previous_version IS '变更前公钥版本';
COMMENT ON COLUMN ai_client_audit.key_version IS '操作时登记的公钥版本';
COMMENT ON COLUMN ai_client_audit.operator_id IS '操作人ID';
COMMENT ON COLUMN ai_client_audit.operator_name IS '操作人账号';
COMMENT ON COLUMN ai_client_audit.create_time IS '操作时间';

INSERT INTO sys_menu(id,parent_id,name,type,path,component,tree_path,meta,tenant_id,deleted)
VALUES (26,10,'aiClient',1,'clients','system/client/index','0,10','{"title":"接入系统","rank":26}',1,0)
ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm,tenant_id,deleted) VALUES
    (2601,26,'client_list',4,'0,10,26','{"title":"查看接入与校验映射"}','ai:client:list',1,0),
    (2602,26,'client_add',4,'0,10,26','{"title":"登记接入方"}','ai:client:add',1,0),
    (2603,26,'client_edit',4,'0,10,26','{"title":"变更信任配置"}','ai:client:edit',1,0),
    (2604,26,'client_status',4,'0,10,26','{"title":"启停接入方"}','ai:client:status',1,0),
    (2605,26,'client_map',4,'0,10,26','{"title":"管理企业映射"}','ai:client:map',1,0),
    (2606,26,'client_audit',4,'0,10,26','{"title":"查看变更记录"}','ai:client:audit',1,0)
ON CONFLICT DO NOTHING;

-- 自定义菜单占用种子编号时回滚本区块，避免把按钮挂到其他菜单或漏掉权限。
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM sys_menu WHERE id = 26 AND parent_id = 10 AND name = 'aiClient'
                   AND path = 'clients' AND type = 1 AND tenant_id = 1 AND deleted = 0)
       OR (SELECT count(DISTINCT perm) FROM sys_menu
           WHERE parent_id = 26 AND type = 4 AND tenant_id = 1 AND deleted = 0
             AND perm IN ('ai:client:list', 'ai:client:add', 'ai:client:edit',
                          'ai:client:status', 'ai:client:map', 'ai:client:audit')) <> 6 THEN
        RAISE EXCEPTION '接入菜单冲突，请检查系统菜单 26 和 2601 至 2606';
    END IF;
END $$;

INSERT INTO sys_role_menu(role_id,menu_id,type)
SELECT r.id, m.id, 1
FROM sys_role r CROSS JOIN sys_menu m
WHERE r.tenant_id = 1 AND r.code = 'ROOT' AND r.deleted = 0
  AND m.tenant_id = 1 AND m.deleted = 0
  AND (m.id = 26 OR (m.parent_id = 26 AND m.perm IN ('ai:client:list', 'ai:client:add',
       'ai:client:edit', 'ai:client:status', 'ai:client:map', 'ai:client:audit')))
ON CONFLICT DO NOTHING;
COMMIT;
