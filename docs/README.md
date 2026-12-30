# 开发文档

新窗口先读 [AGENTS.md](../AGENTS.md) 和 [开发计划顶部的接续说明](implementation-plan.md#新窗口从这里开始)。任务编号、验收证据和下一项只在计划中维护。

- [启动与构建](../README.md) 介绍一体打包、三个进程和本地依赖。
- [Nacos Docker 部署手册](deployment/nacos-deployment.md) 包含首次部署、环境初始化、日常启停、验证和回退。
- [架构与技术选择](architecture.md) 解释租户边界、依赖及部署决策。
- [需求与开发计划](implementation-plan.md) 包含[必须同步推进的总体需求](implementation-plan.md#必须同步推进的总体需求)、[第一版学习顺序](implementation-plan.md#学习顺序)与[各模块长期优化](implementation-plan.md#long-term)。
- [理发店问答设计与实验](rag-design.md) 用一条退款制度解释应用配置、身份契约、模型工厂、动态 ChatClient、知识入库和引用回查。
- [离线神经网络实验](labs/embedding.html) 可用浏览器打开。调整输入，观察隐藏层、二维向量和检索顺序。GitHub 浏览代码时需在本地打开该文件。
- [接口与复用记录](project_context.md) 列出现有端点、授权和可复用组件。
- [管理台开发](../frontend/README.md) 介绍 Vite 代理、前端目录与联调。
- [2026 年验收摘要](archive/completed-work-2026.md) 记录实测范围与限制。
