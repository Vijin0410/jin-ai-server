import { useTenantStore } from '@/store/useTenantStore';
import { useAuthStore } from '@/store/useAuthStore';
/** 所有租户内请求使用顶部选择的作用域，不维护第二套页面筛选状态。 */
export function useTenantFilter() {
  const tenantId = useTenantStore((s) => s.tenantId);
  const isRoot = useAuthStore((s) => s.hasRole('ROOT'));
  return { tenantId, isRoot };
}
