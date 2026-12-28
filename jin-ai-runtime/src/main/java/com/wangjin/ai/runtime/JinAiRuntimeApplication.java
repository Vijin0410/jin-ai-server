package com.wangjin.ai.runtime;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * AI 运行服务的独立入口，便于按模型请求量扩容。
 * 当前仅暴露健康检查，可选接入 Nacos。健康状态 UP 只表明服务就绪，
 * 模型调用、授权检索和引用校验将在后续问答流程中接入。
 */
@SpringBootApplication
public class JinAiRuntimeApplication {

    public static void main(String[] args) {
        SpringApplication.run(JinAiRuntimeApplication.class, args);
    }
}
