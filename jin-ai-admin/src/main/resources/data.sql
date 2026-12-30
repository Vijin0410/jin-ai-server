-- PostgreSQL：全量系统种子；生产执行 schema.sql -> init_data.sql。
-- 首次密码由 ADMIN_INITIAL_PASSWORD 注入，启动后必须修改。
BEGIN;
INSERT INTO sys_tenant(id,name,code,status,deleted) VALUES (1,'平台','default',1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_role(id,name,code,sort,status,data_scope, tenant_id,deleted) VALUES (1,'系统管理员','ROOT',1,1,1, 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_user(id,username,password,nickname,status, tenant_id,deleted) VALUES (1,'admin','!UNINITIALIZED!','系统管理员',1, 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_user_role(user_id,role_id) VALUES (1,1) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,path,component,tree_path,meta, tenant_id,deleted)
VALUES (10,0,'system',2,'/system','Layout','0','{"title":"系统管理","rank":10}', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,path,component,tree_path,meta, tenant_id,deleted)
VALUES (20,10,'user',1,'users','system/user/index','0,10','{"title":"用户管理","rank":20}', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2001,20,'user_list',4,'0,10,20','{"title":"list"}','system:user:list', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2002,20,'user_view',4,'0,10,20','{"title":"view"}','system:user:view', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2003,20,'user_add',4,'0,10,20','{"title":"add"}','system:user:add', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2004,20,'user_edit',4,'0,10,20','{"title":"edit"}','system:user:edit', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2005,20,'user_delete',4,'0,10,20','{"title":"delete"}','system:user:delete', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2006,20,'user_password',4,'0,10,20','{"title":"password"}','system:user:password', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2007,20,'user_status',4,'0,10,20','{"title":"status"}','system:user:status', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,path,component,tree_path,meta, tenant_id,deleted)
VALUES (21,10,'role',1,'roles','system/role/index','0,10','{"title":"角色管理","rank":21}', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2101,21,'role_list',4,'0,10,21','{"title":"list"}','system:role:list', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2102,21,'role_view',4,'0,10,21','{"title":"view"}','system:role:view', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2103,21,'role_add',4,'0,10,21','{"title":"add"}','system:role:add', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2104,21,'role_edit',4,'0,10,21','{"title":"edit"}','system:role:edit', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2105,21,'role_delete',4,'0,10,21','{"title":"delete"}','system:role:delete', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2106,21,'role_assign',4,'0,10,21','{"title":"assign"}','system:role:assign', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2107,21,'role_status',4,'0,10,21','{"title":"status"}','system:role:status', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,path,component,tree_path,meta, tenant_id,deleted)
VALUES (22,10,'menu',1,'menus','system/menu/index','0,10','{"title":"菜单管理","rank":22}', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2201,22,'menu_list',4,'0,10,22','{"title":"list"}','system:menu:list', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2202,22,'menu_view',4,'0,10,22','{"title":"view"}','system:menu:view', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2203,22,'menu_add',4,'0,10,22','{"title":"add"}','system:menu:add', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2204,22,'menu_edit',4,'0,10,22','{"title":"edit"}','system:menu:edit', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2205,22,'menu_delete',4,'0,10,22','{"title":"delete"}','system:menu:delete', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,path,component,tree_path,meta, tenant_id,deleted)
VALUES (23,10,'dept',1,'dept','system/dept/index','0,10','{"title":"部门管理","rank":23}', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2301,23,'dept_list',4,'0,10,23','{"title":"list"}','system:dept:list', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2302,23,'dept_view',4,'0,10,23','{"title":"view"}','system:dept:view', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2303,23,'dept_add',4,'0,10,23','{"title":"add"}','system:dept:add', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2304,23,'dept_edit',4,'0,10,23','{"title":"edit"}','system:dept:edit', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2305,23,'dept_delete',4,'0,10,23','{"title":"delete"}','system:dept:delete', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,path,component,tree_path,meta, tenant_id,deleted)
VALUES (24,10,'dict',1,'dict','system/dict/index','0,10','{"title":"字典管理","rank":24}', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2401,24,'dict_list',4,'0,10,24','{"title":"list"}','system:dict:list', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2402,24,'dict_view',4,'0,10,24','{"title":"view"}','system:dict:view', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2403,24,'dict_add',4,'0,10,24','{"title":"add"}','system:dict:add', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2404,24,'dict_edit',4,'0,10,24','{"title":"edit"}','system:dict:edit', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2405,24,'dict_delete',4,'0,10,24','{"title":"delete"}','system:dict:delete', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,path,component,tree_path,meta, tenant_id,deleted)
VALUES (25,10,'tenant',1,'tenants','system/tenant/index','0,10','{"title":"租户管理","rank":25}', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2501,25,'tenant_list',4,'0,10,25','{"title":"list"}','system:tenant:list', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2502,25,'tenant_view',4,'0,10,25','{"title":"view"}','system:tenant:view', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2503,25,'tenant_add',4,'0,10,25','{"title":"add"}','system:tenant:add', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2504,25,'tenant_edit',4,'0,10,25','{"title":"edit"}','system:tenant:edit', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2505,25,'tenant_delete',4,'0,10,25','{"title":"delete"}','system:tenant:delete', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_menu(id,parent_id,name,type,tree_path,meta,perm, tenant_id,deleted)
VALUES (2506,25,'tenant_status',4,'0,10,25','{"title":"status"}','system:tenant:status', 1,0) ON CONFLICT DO NOTHING;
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
INSERT INTO sys_role_menu(role_id,menu_id,type) SELECT 1,id,1 FROM sys_menu WHERE deleted=0 ON CONFLICT DO NOTHING;
INSERT INTO sys_dict_type(id,name,code,status,group_code, tenant_id,deleted) VALUES (1,'性别','gender',1,'system', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_dict_type(id,name,code,status,group_code, tenant_id,deleted) VALUES (2,'通用状态','status',1,'system', 1,0) ON CONFLICT DO NOTHING;
INSERT INTO sys_dict(id,type_code,name,value,sort,status,defaulted, tenant_id) VALUES (10,'gender','未知','0',0,1,0, 1) ON CONFLICT DO NOTHING;
INSERT INTO sys_dict(id,type_code,name,value,sort,status,defaulted, tenant_id) VALUES (11,'gender','男','1',1,1,0, 1) ON CONFLICT DO NOTHING;
INSERT INTO sys_dict(id,type_code,name,value,sort,status,defaulted, tenant_id) VALUES (12,'gender','女','2',2,1,0, 1) ON CONFLICT DO NOTHING;
INSERT INTO sys_dict(id,type_code,name,value,sort,status,defaulted, tenant_id) VALUES (21,'status','启用','1',1,1,0, 1) ON CONFLICT DO NOTHING;
INSERT INTO sys_dict(id,type_code,name,value,sort,status,defaulted, tenant_id) VALUES (22,'status','禁用','0',2,1,0, 1) ON CONFLICT DO NOTHING;
COMMIT;
-- @development-begin
-- 项目自行添加开发演示数据，禁止放入真实资料。
-- @development-end
