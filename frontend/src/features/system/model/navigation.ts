import { BookOpen, Building2, ListTree, Network, Plug, ShieldCheck, Users } from 'lucide-react';

/** 首页与主导航使用同一份入口。平台级操作不依赖顶部的目标租户。 */
export const systemEntries = [
  {
    title: '企业管理',
    path: '/system/tenants',
    permission: 'system:tenant:list',
    icon: Building2,
    platform: true,
    description: '开通企业账号，维护企业资料与启用状态。',
  },
  {
    title: '接入系统',
    path: '/system/clients',
    permission: 'ai:client:list',
    icon: Plug,
    platform: true,
    description: '登记业务系统，管理企业映射与信任配置。',
  },
  {
    title: '菜单管理',
    path: '/system/menus',
    permission: 'system:menu:list',
    icon: ListTree,
    platform: true,
    description: '设置页面层级、路由和操作权限。',
  },
  {
    title: '用户管理',
    path: '/system/users',
    permission: 'system:user:list',
    icon: Users,
    platform: false,
    description: '管理成员账号、所属部门和角色。',
  },
  {
    title: '角色管理',
    path: '/system/roles',
    permission: 'system:role:list',
    icon: ShieldCheck,
    platform: false,
    description: '分配菜单权限，调整数据可见范围。',
  },
  {
    title: '部门管理',
    path: '/system/dept',
    permission: 'system:dept:list',
    icon: Network,
    platform: false,
    description: '维护组织结构，调整部门上下级关系。',
  },
  {
    title: '字典管理',
    path: '/system/dict',
    permission: 'system:dict:list',
    icon: BookOpen,
    platform: false,
    description: '维护字典类型、选项和显示顺序。',
  },
];
