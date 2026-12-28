import { deleteRequest, get, patch, post, put } from '@/shared/api/client';
import type { PageData } from '@/types';
import type {
  EntityId,
  DeptFormPayload,
  DeptOption,
  DeptQuery,
  DeptVO,
  MenuFormPayload,
  MenuOption,
  MenuQuery,
  MenuVO,
  RoleFormPayload,
  RoleOption,
  RolePageQuery,
  RolePageVO,
  RouteVO,
  TenantOption,
  UserFormPayload,
  UserPageQuery,
  UserPageVO,
} from '@/features/system/model/systemTypes';
import type {
  DictFormPayload,
  DictOption,
  DictPageQuery,
  DictPageVO,
  DictTypeFormPayload,
  DictTypeOption,
  DictTypePageQuery,
  DictTypePageVO,
  TenantLoginOption,
} from '@/features/system/model/dictTypes';

export type { DictTypeOption } from '@/features/system/model/dictTypes';

export const userApi = {
  list(params: UserPageQuery): Promise<PageData<UserPageVO>> {
    return get<PageData<UserPageVO>>('/api/v1/users/page', { params });
  },

  /** 启用用户下拉 */
  options(): Promise<Array<{ value: EntityId; label: string }>> {
    return get<Array<{ value: EntityId; label: string }>>('/api/v1/users/options');
  },

  getForm(userId: EntityId): Promise<UserFormPayload> {
    return get<UserFormPayload>(`/api/v1/users/${userId}/form`);
  },

  create(payload: UserFormPayload): Promise<void> {
    return post<void, UserFormPayload>('/api/v1/users/add', payload);
  },

  update(userId: EntityId, payload: UserFormPayload): Promise<void> {
    return put<void, UserFormPayload>(`/api/v1/users/${userId}/update`, payload);
  },

  remove(ids: EntityId[]): Promise<void> {
    return deleteRequest<void>('/api/v1/users/delete', { params: { ids: ids.join(',') } });
  },

  updateStatus(userId: EntityId, status: number): Promise<void> {
    return patch<void>(`/api/v1/users/${userId}/status`, undefined, { params: { status } });
  },

  resetPassword(userId: EntityId, password: string): Promise<void> {
    return patch<void>(`/api/v1/users/${userId}/password`, undefined, { params: { password } });
  },
};

export const roleApi = {
  list(params: RolePageQuery): Promise<PageData<RolePageVO>> {
    return get<PageData<RolePageVO>>('/api/v1/roles/page', { params });
  },

  options(): Promise<RoleOption[]> {
    return get<RoleOption[]>('/api/v1/roles/options');
  },

  getForm(roleId: EntityId): Promise<RoleFormPayload> {
    return get<RoleFormPayload>(`/api/v1/roles/${roleId}/form`);
  },

  create(payload: RoleFormPayload): Promise<void> {
    return post<void, RoleFormPayload>('/api/v1/roles/add', payload);
  },

  update(roleId: EntityId, payload: RoleFormPayload): Promise<void> {
    return put<void, RoleFormPayload>(`/api/v1/roles/${roleId}/update`, payload);
  },

  remove(ids: EntityId[]): Promise<void> {
    return deleteRequest<void>('/api/v1/roles/delete', { params: { ids: ids.join(',') } });
  },

  updateStatus(roleId: EntityId, status: number): Promise<void> {
    return put<void>(`/api/v1/roles/${roleId}/status`, undefined, { params: { status } });
  },

  menuIds(roleId: EntityId, type: number): Promise<EntityId[]> {
    return get<EntityId[]>(`/api/v1/roles/${roleId}/menuIds/${type}`);
  },

  updateMenus(roleId: EntityId, type: number, menuIds: EntityId[]): Promise<void> {
    return put<void, EntityId[]>(`/api/v1/roles/${roleId}/menus/${type}`, menuIds);
  },
};

export const menuApi = {
  list(params?: MenuQuery): Promise<MenuVO[]> {
    return get<MenuVO[]>('/api/v1/menus', { params });
  },

  options(menuType?: string): Promise<MenuOption[]> {
    return get<MenuOption[]>('/api/v1/menus/options', {
      params: menuType ? { menuType } : undefined,
    });
  },

  routes(): Promise<RouteVO[]> {
    return get<RouteVO[]>('/api/v1/menus/routes');
  },

  getForm(menuId: EntityId): Promise<MenuFormPayload> {
    return get<MenuFormPayload>(`/api/v1/menus/${menuId}/form`);
  },

  create(payload: MenuFormPayload): Promise<void> {
    return post<void, MenuFormPayload>('/api/v1/menus/add', payload);
  },

  update(menuId: EntityId, payload: MenuFormPayload): Promise<void> {
    return put<void, MenuFormPayload>(`/api/v1/menus/${menuId}/update`, payload);
  },

  remove(ids: EntityId[]): Promise<void> {
    return deleteRequest<void>('/api/v1/menus/delete', { params: { ids: ids.join(',') } });
  },
};

export const deptApi = {
  list(params?: DeptQuery): Promise<DeptVO[]> {
    return get<DeptVO[]>('/api/v1/dept', { params });
  },
  options(): Promise<DeptOption[]> {
    return get<DeptOption[]>('/api/v1/dept/options');
  },
  getForm(deptId: EntityId): Promise<DeptFormPayload> {
    return get<DeptFormPayload>(`/api/v1/dept/${deptId}/form`);
  },
  create(payload: DeptFormPayload): Promise<EntityId> {
    return post<EntityId, DeptFormPayload>('/api/v1/dept/add', payload);
  },
  update(deptId: EntityId, payload: DeptFormPayload): Promise<void> {
    return put<void, DeptFormPayload>(`/api/v1/dept/${deptId}/update`, payload);
  },
  remove(ids: EntityId[]): Promise<void> {
    return deleteRequest<void>('/api/v1/dept/delete', { params: { ids: ids.join(',') } });
  },
};

export interface TenantPageQuery {
  pageNum: number;
  pageSize: number;
  keywords?: string;
  status?: number;
}

export interface TenantPageVO {
  id: EntityId;
  name: string;
  code: string;
  status?: number;
  status_text?: string;
  contact?: string;
  phone?: string;
  expireTime?: string;
  remark?: string;
  createTime?: string;
}

export interface TenantFormPayload {
  id?: EntityId;
  name: string;
  code: string;
  status?: number;
  contact?: string | null;
  phone?: string | null;
  expireTime?: string | null;
  remark?: string | null;
  adminUsername?: string;
  adminNickname?: string;
  adminPassword?: string;
  /** 开通时同步的字典类型编码（仅新增；从默认租户复制勾选类型，空则不同步字典） */
  syncDictTypes?: string[];
}

export const tenantApi = {
  list(params: TenantPageQuery): Promise<PageData<TenantPageVO>> {
    return get<PageData<TenantPageVO>>('/api/v1/tenants/page', { params });
  },
  getForm(id: EntityId): Promise<TenantFormPayload> {
    return get<TenantFormPayload>(`/api/v1/tenants/${id}/form`);
  },
  create(payload: TenantFormPayload): Promise<void> {
    return post<void, TenantFormPayload>('/api/v1/tenants/add', payload);
  },
  update(id: EntityId, payload: TenantFormPayload): Promise<void> {
    return put<void, TenantFormPayload>(`/api/v1/tenants/${id}/update`, payload);
  },
  remove(ids: EntityId[]): Promise<void> {
    return deleteRequest<void>('/api/v1/tenants/delete', { params: { ids: ids.join(',') } });
  },
  updateStatus(id: EntityId, status: number): Promise<void> {
    return patch<void>(`/api/v1/tenants/${id}/status`, undefined, { params: { status } });
  },

  /** 租户下拉（鉴权，value=租户ID）：ROOT 跨租户筛选用 */
  options(): Promise<TenantOption[]> {
    return get<TenantOption[]>('/api/v1/tenants/options');
  },

  /** 登录页公开租户下拉（无需鉴权）：value=租户编码 code，label=租户名称 */
  optionsPublic(): Promise<TenantLoginOption[]> {
    return get<TenantLoginOption[]>('/api/v1/tenants/options-public');
  },
};

export interface FileVO {
  id: EntityId;
  objectKey: string;
  originalName?: string;
  contentType?: string;
  extension?: string;
  size?: number;
  biz?: string;
  bizId?: EntityId;
  isPublic?: number;
  /** 访问 URL：私有桶统一预签名，上传后即时可用 */
  url?: string;
}

export const fileApi = {
  /** 上传文件；biz 为业务目录（头像用 avatar）。objectKey 存业务表，url 为预签名展示链接。 */
  upload(file: File, biz = 'common', isPublic = false): Promise<FileVO> {
    const form = new FormData();
    form.append('file', file);
    form.append('biz', biz);
    // 共享品牌素材仍由租户过滤与私有桶预签名控制访问，避免仅上传者可见。
    if (isPublic) form.append('isPublic', '1');
    return post<FileVO, FormData>('/api/v1/files/upload', form);
  },
  /** 按 objectKey 取可访问 URL（私有桶统一预签名，后端按归属校验）。 */
  urlByKey(objectKey: string, tenantId?: EntityId): Promise<string> {
    return get<string>('/api/v1/files/url', {
      params: { objectKey },
      headers: tenantId ? { 'X-Tenant-Id': String(tenantId) } : undefined,
    });
  },
};

export const dictTypeApi = {
  list(params: DictTypePageQuery): Promise<PageData<DictTypePageVO>> {
    return get<PageData<DictTypePageVO>>('/api/v1/dict/types/page', { params });
  },

  /** 通用字典类型下拉（value=类型编码）；开通租户勾选同步字典用 */
  options(): Promise<DictTypeOption[]> {
    return get<DictTypeOption[]>('/api/v1/dict/types/options');
  },

  getForm(id: EntityId): Promise<DictTypeFormPayload> {
    return get<DictTypeFormPayload>(`/api/v1/dict/types/${id}/form`);
  },

  create(payload: DictTypeFormPayload): Promise<void> {
    return post<void, DictTypeFormPayload>('/api/v1/dict/types/add', payload);
  },

  update(id: EntityId, payload: DictTypeFormPayload): Promise<void> {
    return put<void, DictTypeFormPayload>(`/api/v1/dict/types/${id}/update`, payload);
  },

  remove(ids: EntityId[]): Promise<void> {
    return deleteRequest<void>('/api/v1/dict/types/delete', { params: { ids: ids.join(',') } });
  },
};

export const dictApi = {
  list(params: DictPageQuery): Promise<PageData<DictPageVO>> {
    return get<PageData<DictPageVO>>('/api/v1/dict/page', { params });
  },

  getForm(id: EntityId): Promise<DictFormPayload> {
    return get<DictFormPayload>(`/api/v1/dict/${id}/form`);
  },

  create(payload: DictFormPayload): Promise<void> {
    return post<void, DictFormPayload>('/api/v1/dict/add', payload);
  },

  update(id: EntityId, payload: DictFormPayload): Promise<void> {
    return put<void, DictFormPayload>(`/api/v1/dict/${id}/update`, payload);
  },

  remove(ids: EntityId[]): Promise<void> {
    return deleteRequest<void>('/api/v1/dict/delete', { params: { ids: ids.join(',') } });
  },

  /** 按 typeCode 取字典项下拉（value=字典值，label=字典名称） */
  options(typeCode: string): Promise<DictOption[]> {
    return get<DictOption[]>('/api/v1/dict/options', { params: { typeCode } });
  },
};
