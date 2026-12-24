# WorkOrder Hub — 从零手写工单协同平台后端

这是一个面向企业级实战的 **Java 21 + Spring Boot 3.5.4** 持续演进项目。当前已清空预写代码，只保留最干净的可运行空壳，你可以按下面的清单一步步亲手写完每一个类。

## 当前保留的空壳

- `pom.xml`：Spring Boot 3.5.4 + Java 21 + Web / Validation / Test 依赖
- `src/main/java/com/workorder/hub/WorkOrderHubApplication.java`：应用启动入口
- `src/main/resources/application.yml`：最小启动配置（应用名 + 端口 8080）

## v0.1 从零手写清单

- [x] **Step 1：统一响应体与健康检查**
  - `common/api/ErrorCode`（错误码枚举）
  - `common/api/Result<T>`（统一返回结构，先含 `code`、`message`、`data`）
  - `common/web/HealthController`（`GET /api/v1/health` 返回 `Result.ok("UP")`）
- [ ] **Step 2：工单最小三层垂直切片**
  - `modules/workorder/entity/WorkOrderStatus`、`WorkOrder`
  - `modules/workorder/dto/CreateWorkOrderRequest`、`vo/WorkOrderVO`
  - `modules/workorder/repository/WorkOrderRepository`、`InMemoryWorkOrderRepository`
  - `modules/workorder/service/WorkOrderService`、`WorkOrderServiceImpl`
  - `modules/workorder/controller/WorkOrderController`
- [ ] **Step 3：参数校验与全局异常处理**
  - 给 `CreateWorkOrderRequest` 加 Jakarta Bean Validation 注解并在 Controller 启用 `@Valid`
  - `common/exception/BizException`、`GlobalExceptionHandler`
- [ ] **Step 4：链路追踪日志与多环境配置**
  - `common/web/TraceIdFilter`（MDC + `X-Trace-Id` 响应头，并在 `Result` 中补充 `traceId`）
  - 拆分 `application-dev.yml`、`application-prod.yml` 并配置日志输出格式
- [ ] **Step 5：集成测试**
  - `WorkOrderControllerTest`（使用 `MockMvc` 覆盖正常创建/查询、400 校验拦截、404 资源不存在）

## 后续演进路线

- [ ] **v0.2 落库与事务**：接入 MySQL + Flyway 自动建表 + MyBatis 动态 SQL + 工单流转状态机与 `@Transactional`
- [ ] **v0.3 安全与权限**：Spring Security + JWT 双 Token + Redis 登出黑名单 + RBAC 接口权限
- [ ] **v0.4 性能与交付**：Redis 缓存与防重复提交 + 线程池异步通知 + OpenAPI 文档 + Docker Compose 一键启动
