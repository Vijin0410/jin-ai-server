package com.wangjin.ai.auth.controller;

import com.wangjin.common.result.Result;
import com.wangjin.ai.auth.model.form.ChangePasswordForm;
import com.wangjin.ai.auth.model.form.LoginForm;
import com.wangjin.ai.auth.model.vo.LoginVO;
import com.wangjin.ai.auth.service.AuthService;
import com.wangjin.ai.system.model.vo.UserInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口。
 */
@Tag(name = "身份认证")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "平台或企业登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginForm form) {
        return Result.success(authService.login(form));
    }

    @Operation(summary = "获取当前用户")
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public Result<UserInfoVO> me() {
        return Result.success(authService.currentUser());
    }

    @Operation(summary = "修改当前用户密码")
    @PostMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordForm form) {
        return Result.judge(authService.changePassword(form));
    }
}
