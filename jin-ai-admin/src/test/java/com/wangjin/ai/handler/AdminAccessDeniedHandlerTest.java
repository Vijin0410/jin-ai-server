package com.wangjin.ai.handler;

import com.wangjin.common.result.ResultCode;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminAccessDeniedHandlerTest {

    @RestController
    static class DeniedEndpoint {
        @GetMapping("/denied")
        String denied() {
            throw new AccessDeniedException("无权访问该租户");
        }
    }

    @Test
    void deniedRequestsReturnForbidden() throws Exception {
        MockMvcBuilders.standaloneSetup(new DeniedEndpoint())
                .setControllerAdvice(new AdminAccessDeniedHandler()).build()
                .perform(get("/denied"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(ResultCode.ACCESS_UNAUTHORIZED.getCode()));
    }
}
