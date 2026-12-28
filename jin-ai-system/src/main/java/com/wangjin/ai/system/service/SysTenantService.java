package com.wangjin.ai.system.service;

import com.wangjin.ai.system.model.vo.TenantDetailVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wangjin.common.web.model.Option;
import com.wangjin.ai.system.model.entity.SysTenant;
import com.wangjin.ai.system.model.form.TenantForm;
import com.wangjin.ai.system.model.query.TenantPageQuery;
import com.wangjin.ai.system.model.vo.TenantPageVO;

import java.util.List;

public interface SysTenantService extends IService<SysTenant> {

    /** 校验切换目标存在、启用且未到期；由请求拦截器调用。 */
    void requireAvailableTenant(Long tenantId);

    Page<TenantPageVO> getTenantPage(TenantPageQuery query);

    TenantDetailVO getTenantForm(Long id);

    boolean saveTenant(TenantForm form);

    boolean updateTenant(Long id, TenantForm form);

    boolean deleteTenants(String ids);

    boolean updateStatus(Long id, Integer status);

    List<Option<Long>> listOptions();

    /** 登录时按编码查询启用且未过期的租户，不可用时返回 null。 */
    SysTenant getByCode(String code);
}
