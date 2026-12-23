package com.workorder.hub.common.web;

import com.workorder.hub.common.api.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 服务健康检查控制器，供本地联调、监控探针或负载均衡确认服务是否存活。
 */
// @RestController 等价于 @Controller + @ResponseBody，
// 表示当前类是 HTTP 接口控制器，且方法返回值会由 Jackson 直接序列化为 JSON 响应体
@RestController
public class HealthController {

    // 服务正常运行状态标识常量，遵循健康检查约定，避免在方法内直接硬编码魔法字符串
    private static final String STATUS_UP = "UP";

    // 健康检查接口：映射 GET /api/v1/health，返回泛型明确的统一响应 Result<String>
    @GetMapping("/api/v1/health")
    public Result<String> health() {
        return Result.ok(STATUS_UP);
    }
}
