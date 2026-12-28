package com.wangjin.ai.system.service.impl;

import com.wangjin.ai.system.model.vo.TenantDetailVO;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wangjin.common.constant.SystemConstants;
import com.wangjin.common.exception.BizException;
import com.wangjin.common.security.util.SecurityUtils;
import com.wangjin.common.security.context.UserContext;
import com.wangjin.common.enums.DataScopeEnum;
import com.wangjin.common.enums.StatusEnum;
import com.wangjin.common.web.model.Option;
import com.wangjin.ai.system.config.AdminProperties;
import com.wangjin.ai.system.constant.RoleCodes;
import com.wangjin.ai.system.constant.PresetRoleMenus;
import com.wangjin.ai.system.converter.TenantConverter;
import com.wangjin.ai.system.mapper.SysMenuMapper;
import com.wangjin.ai.system.mapper.SysTenantMapper;
import com.wangjin.ai.system.model.entity.SysMenu;
import com.wangjin.ai.system.model.entity.SysRole;
import com.wangjin.ai.system.model.entity.SysTenant;
import com.wangjin.ai.system.model.entity.SysUser;
import com.wangjin.ai.system.model.form.TenantForm;
import com.wangjin.ai.system.model.query.TenantPageQuery;
import com.wangjin.ai.system.model.vo.TenantPageVO;
import com.wangjin.ai.system.service.SysDictService;
import com.wangjin.ai.system.service.SysRoleMenuService;
import com.wangjin.ai.system.service.SysRoleService;
import com.wangjin.ai.system.service.SysTenantService;
import com.wangjin.ai.system.service.SysUserRoleService;
import com.wangjin.ai.system.service.SysUserService;
import com.wangjin.ai.system.util.TenantContextRunner;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * 租户：CRUD + 开通时初始化租户管理员角色和账号。
 * <p>
 */
@Service
public class SysTenantServiceImpl extends ServiceImpl<SysTenantMapper, SysTenant> implements SysTenantService {

    private final TenantConverter tenantConverter;
    private final SysRoleService roleService;
    private final SysRoleMenuService roleMenuService;
    private final SysUserRoleService userRoleService;
    private final SysUserService userService;
    private final SysMenuMapper menuMapper;
    private final PasswordEncoder passwordEncoder;
    private final AdminProperties adminProperties;
    private final SysDictService dictService;

    public SysTenantServiceImpl(TenantConverter tenantConverter,
                                SysRoleService roleService,
                                SysRoleMenuService roleMenuService,
                                SysUserRoleService userRoleService,
                                @Lazy SysUserService userService,
                                SysMenuMapper menuMapper,
                                PasswordEncoder passwordEncoder,
                                AdminProperties adminProperties,
                                @Lazy SysDictService dictService) {
        this.tenantConverter = tenantConverter;
        this.roleService = roleService;
        this.roleMenuService = roleMenuService;
        this.userRoleService = userRoleService;
        this.userService = userService;
        this.menuMapper = menuMapper;
        this.passwordEncoder = passwordEncoder;
        this.adminProperties = adminProperties;
        this.dictService = dictService;
    }

    @Override
    public Page<TenantPageVO> getTenantPage(TenantPageQuery query) {
        Page<SysTenant> page = this.page(
                new Page<>(query.getPageNum(), query.getPageSize()),
                new LambdaQueryWrapper<SysTenant>()
                        .and(StrUtil.isNotBlank(query.getKeywords()), w -> w
                                .like(SysTenant::getName, query.getKeywords())
                                .or()
                                .like(SysTenant::getCode, query.getKeywords()))
                        .eq(query.getStatus() != null, SysTenant::getStatus, query.getStatus())
                        .orderByDesc(SysTenant::getCreateTime)
        );
        return tenantConverter.entity2Page(page);
    }

    @Override
    public TenantDetailVO getTenantForm(Long id) {
        SysTenant entity = this.getById(id);
        Assert.notNull(entity, "租户不存在");
        TenantDetailVO form = tenantConverter.entity2Form(entity);
        return form;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveTenant(TenantForm form) {
        long count = this.count(new LambdaQueryWrapper<SysTenant>().eq(SysTenant::getCode, form.getCode()));
        Assert.isTrue(count == 0, "租户编码已存在");

        SysTenant entity = tenantConverter.form2Entity(form);
        if (entity.getStatus() == null) {
            entity.setStatus(StatusEnum.ENABLE.getValue());
        }
        boolean ok = this.save(entity);
        Assert.isTrue(ok, "保存租户失败");

        String adminUsername = StrUtil.blankToDefault(form.getAdminUsername(), "admin");
        String adminNickname = StrUtil.blankToDefault(form.getAdminNickname(),
                StrUtil.blankToDefault(form.getContact(), form.getName() + "管理员"));
        String rawPassword = StrUtil.blankToDefault(form.getAdminPassword(), adminProperties.getDefaultPassword());

        TenantContextRunner.run(entity.getId(), () -> bootstrapTenant(
                entity.getId(),
                adminUsername,
                adminNickname,
                rawPassword,
                form.getSyncDictTypes()
        ));
        return true;
    }

    /**
     * 开通：预置角色 + 管理员用户。
     * <p>
     */
    private void bootstrapTenant(Long tenantId,
                                 String adminUsername, String adminNickname, String rawPassword,
                                 java.util.List<String> syncDictTypes) {
        // 租户内管理员（本租户全部数据，不含租户管理）；ROOT 是系统管理员，仅默认租户，不在开通时创建
        SysRole tenantAdmin = savePresetRole("租户管理员", RoleCodes.TENANT_ADMIN.getCode(), 1, DataScopeEnum.ALL.getValue(), tenantId);

        List<SysMenu> menus = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>());
        roleMenuService.updateRoleMenus(tenantAdmin.getId(), 1, PresetRoleMenus.resolve(RoleCodes.TENANT_ADMIN, menus));

        long exists = userService.count(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, adminUsername)
                .eq(SysUser::getTenantId, tenantId));
        Assert.isTrue(exists == 0, "管理员用户名已存在");

        SysUser admin = new SysUser();
        admin.setUsername(adminUsername);
        admin.setNickname(adminNickname);
        admin.setPassword(passwordEncoder.encode(rawPassword));
        admin.setStatus(StatusEnum.ENABLE.getValue());
        // lastPasswordChangeTime 默认 null -> 首次登录强制改密
        admin.setTenantId(tenantId);
        userService.save(admin);
        userRoleService.saveUserRoles(admin.getId(), List.of(tenantAdmin.getId()));

        if (CollUtil.isNotEmpty(syncDictTypes)) {
            dictService.copyFromDefaultTenant(tenantId, syncDictTypes);
        }
    }

    private SysRole savePresetRole(String name, String code, int sort, Integer dataScope, Long tenantId) {
        SysRole role = new SysRole();
        role.setName(name);
        role.setCode(code);
        role.setSort(sort);
        role.setStatus(StatusEnum.ENABLE.getValue());
        role.setDataScope(dataScope);
        role.setTenantId(tenantId);
        roleService.save(role);
        return role;
    }

    @Override
    public boolean updateTenant(Long id, TenantForm form) {
        SysTenant exist = this.getById(id);
        Assert.notNull(exist, "租户不存在");
        if (!exist.getCode().equals(form.getCode())) {
            long count = this.count(new LambdaQueryWrapper<SysTenant>()
                    .eq(SysTenant::getCode, form.getCode())
                    .ne(SysTenant::getId, id));
            Assert.isTrue(count == 0, "租户编码已存在");
        }
        SysTenant entity = tenantConverter.form2Entity(form);
        entity.setId(id);
        return this.updateById(entity);
    }

    @Override
    public boolean deleteTenants(String ids) {
        Assert.isTrue(StrUtil.isNotBlank(ids), "删除数据为空");
        List<Long> idList = Arrays.stream(ids.split(",")).map(Long::parseLong).toList();
        Assert.isFalse(idList.contains(SystemConstants.DEFAULT_TENANT_ID), "默认租户不可删除");
        return this.removeByIds(idList);
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        Assert.isFalse(SystemConstants.DEFAULT_TENANT_ID.equals(id) && StatusEnum.DISABLE.getValue().equals(status),
                "默认租户不可禁用");
        return this.update(new LambdaUpdateWrapper<SysTenant>()
                .eq(SysTenant::getId, id)
                .set(SysTenant::getStatus, status));
    }

    @Override
    public List<Option<Long>> listOptions() {
        return this.list(new LambdaQueryWrapper<SysTenant>()
                        .eq(!SecurityUtils.isRoot(), SysTenant::getId, UserContext.getTenantId())
                        .eq(SysTenant::getStatus, StatusEnum.ENABLE.getValue())
                        .and(w -> w.isNull(SysTenant::getExpireTime)
                                .or().gt(SysTenant::getExpireTime, LocalDateTime.now(ZoneId.of("Asia/Shanghai"))))
                        .orderByAsc(SysTenant::getId))
                .stream()
                .map(t -> new Option<>(t.getId(), t.getName()))
                .toList();
    }

    @Override
    public List<Option<String>> listLoginOptions() {
        return this.list(new LambdaQueryWrapper<SysTenant>()
                        .eq(SysTenant::getStatus, StatusEnum.ENABLE.getValue())
                        .orderByAsc(SysTenant::getId))
                .stream()
                .map(t -> new Option<>(t.getCode(), t.getName()))
                .toList();
    }

    @Override
    public SysTenant getByCode(String code) {
        if (StrUtil.isBlank(code)) {
            return null;
        }
        SysTenant tenant = this.getOne(new LambdaQueryWrapper<SysTenant>()
                .eq(SysTenant::getCode, code)
                .eq(SysTenant::getStatus, StatusEnum.ENABLE.getValue())
                .last("LIMIT 1"));
        if (tenant != null) requireAvailableTenant(tenant.getId());
        return tenant;
    }

    @Override
    public void requireAvailableTenant(Long tenantId) {
        SysTenant tenant = this.getById(tenantId);
        if (tenant == null || !StatusEnum.ENABLE.getValue().equals(tenant.getStatus())) {
            throw new BizException("租户不存在或已禁用");
        }
        if (tenant.getExpireTime() != null
                && !tenant.getExpireTime().isAfter(LocalDateTime.now(ZoneId.of("Asia/Shanghai")))) {
            throw new BizException("租户已到期");
        }
    }
}
