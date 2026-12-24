package com.workorder.hub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 工单协同平台后端应用启动入口。
 *
 * <p>为什么必须放在根包 com.workorder.hub 下：
 * 因为 @SpringBootApplication 默认只会扫描“当前类所在包及其子包”，
 * 放在根包才能自动扫描到后续新增的 common.*、modules.* 等所有业务组件。</p>
 */
// 核心组合注解，等价于同时开启以下三个能力：
// 1. @SpringBootConfiguration：标识当前类是一个 Spring 配置类
// 2. @EnableAutoConfiguration：根据 pom 依赖自动装配 Web、Tomcat、Jackson 等默认组件
// 3. @ComponentScan：自动扫描当前包及子包下的 @RestController、@Service、@Repository 等 Bean
@SpringBootApplication
public class WorkOrderHubApplication {

    // 应用主入口方法：创建 Spring IoC 容器、执行自动配置并启动内嵌 Tomcat 服务
    // args 为外部命令行启动参数，例如 --server.port=8081 或 --spring.profiles.active=prod
    public static void main(String[] args) {
        SpringApplication.run(WorkOrderHubApplication.class, args);
    }
}
