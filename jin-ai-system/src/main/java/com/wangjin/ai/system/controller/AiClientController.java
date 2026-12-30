package com.wangjin.ai.system.controller;

import com.wangjin.ai.system.model.form.AiClientForm;
import com.wangjin.ai.system.model.form.AiClientMappingForm;
import com.wangjin.ai.system.model.form.AiClientStatusForm;
import com.wangjin.ai.system.model.form.AiClientTrustForm;
import com.wangjin.ai.system.model.query.AdminPageQuery;
import com.wangjin.ai.system.model.query.AiClientPageQuery;
import com.wangjin.ai.system.model.vo.AiClientAuditVO;
import com.wangjin.ai.system.model.vo.AiClientCheckVO;
import com.wangjin.ai.system.model.vo.AiClientMappingVO;
import com.wangjin.ai.system.model.vo.AiClientTargetVO;
import com.wangjin.ai.system.model.vo.AiClientTrustVO;
import com.wangjin.ai.system.model.vo.AiClientVO;
import com.wangjin.ai.system.service.AiClientService;
import com.wangjin.common.result.PageResult;
import com.wangjin.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "接入系统")
@RestController
@RequestMapping("/api/v1/ai/clients")
@RequiredArgsConstructor
public class AiClientController {

    private final AiClientService service;

    @Operation(summary = "接入方分页")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('ai:client:list') and @clientAccess.current('list')")
    public PageResult<AiClientVO> page(@Valid AiClientPageQuery query) {
        var page = service.page(query);
        return PageResult.success(page.getRecords(), page.getTotal());
    }

    @Operation(summary = "可用信任配置")
    @GetMapping("/trust/options")
    @PreAuthorize("hasAnyAuthority('ai:client:add', 'ai:client:edit') and @clientAccess.current('add', 'edit')")
    public Result<List<AiClientTrustVO>> trustOptions() {
        return Result.success(service.trustOptions());
    }

    @Operation(summary = "可映射的目标企业")
    @GetMapping("/targets/options")
    @PreAuthorize("hasAuthority('ai:client:map') and @clientAccess.current('map')")
    public Result<List<AiClientTargetVO>> targets() {
        return Result.success(service.targets());
    }

    @Operation(summary = "登记接入方")
    @PostMapping("/add")
    @PreAuthorize("hasAuthority('ai:client:add') and @clientAccess.current('add')")
    public Result<Void> register(@Valid @RequestBody AiClientForm form) {
        service.register(form);
        return Result.success();
    }

    @Operation(summary = "变更信任配置")
    @PutMapping("/{id}/trust")
    @PreAuthorize("hasAuthority('ai:client:edit') and @clientAccess.current('edit')")
    public Result<Void> changeTrust(@PathVariable Long id, @Valid @RequestBody AiClientTrustForm form) {
        service.changeTrust(id, form);
        return Result.success();
    }

    @Operation(summary = "启停接入方")
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('ai:client:status') and @clientAccess.current('status')")
    public Result<Void> changeStatus(@PathVariable Long id, @Valid @RequestBody AiClientStatusForm form) {
        service.changeStatus(id, form);
        return Result.success();
    }

    @Operation(summary = "企业映射分页")
    @GetMapping("/{id}/mappings/page")
    @PreAuthorize("hasAuthority('ai:client:list') and @clientAccess.current('list')")
    public PageResult<AiClientMappingVO> mappings(@PathVariable Long id, AdminPageQuery query) {
        var page = service.mappings(id, query);
        return PageResult.success(page.getRecords(), page.getTotal());
    }

    @Operation(summary = "增加企业映射")
    @PostMapping("/{id}/mappings/add")
    @PreAuthorize("hasAuthority('ai:client:map') and @clientAccess.current('map')")
    public Result<Void> addMapping(@PathVariable Long id, @Valid @RequestBody AiClientMappingForm form) {
        service.addMapping(id, form);
        return Result.success();
    }

    @Operation(summary = "启停企业映射")
    @PutMapping("/mappings/{id}/status")
    @PreAuthorize("hasAuthority('ai:client:map') and @clientAccess.current('map')")
    public Result<Void> changeMappingStatus(@PathVariable Long id, @Valid @RequestBody AiClientStatusForm form) {
        service.changeMappingStatus(id, form);
        return Result.success();
    }

    @Operation(summary = "校验当前企业映射")
    @GetMapping("/{id}/mappings/check")
    @PreAuthorize("hasAuthority('ai:client:list') and @clientAccess.current('list')")
    public Result<AiClientCheckVO> checkMapping(@PathVariable Long id, @RequestParam String externalTenantId) {
        return Result.success(service.checkMapping(id, externalTenantId));
    }

    @Operation(summary = "接入变更记录分页")
    @GetMapping("/{id}/audits/page")
    @PreAuthorize("hasAuthority('ai:client:audit') and @clientAccess.current('audit')")
    public PageResult<AiClientAuditVO> audits(@PathVariable Long id, AdminPageQuery query) {
        var page = service.audits(id, query);
        return PageResult.success(page.getRecords(), page.getTotal());
    }
}
