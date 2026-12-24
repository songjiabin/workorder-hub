package com.workorder.hub.modules.workorder.dto;

/**
 * 创建工单请求 DTO（Data Transfer Object，数据传输对象）。
 *
 * <p>为什么不直接用 WorkOrder 实体类接收前端 JSON：
 * 如果直接接收 WorkOrder，调用方理论上可以在请求体里偷塞 id、status、createdAt 等
 * 本应由后端控制的字段，造成越权或脏数据风险。单独建 DTO 只开放允许前端传入的 3 个字段。</p>
 *
 * <p>为什么放在 com.workorder.hub.modules.workorder.dto 包下：
 * 1. 必须位于启动类根包 com.workorder.hub 之内，保持工程结构统一；
 * 2. 归拢到工单业务模块 modules/workorder 下，按业务垂直分包更易维护。</p>
 *
 * <p>为什么这里推荐用 Java 21 record 而不是普通 class：
 * 请求 DTO 只是“进来后就只读消费”的数据载体，不需要在代码里来回 set 修改字段。
 * 用 record 一行声明就能自动生成全参构造、title()/description()/reporter() 读取器、
 * equals/hashCode/toString，Spring Boot 自带的 Jackson 也能直接把 JSON 反序列化为 record，
 * 省掉一大堆样板 getter/setter 代码。</p>
 *
 * @param title       工单标题，由提交人填写的简洁问题摘要
 * @param description 工单详细描述，记录具体现象与复现信息
 * @param reporter    工单提交人姓名或账号
 */
public record CreateWorkOrderRequest(
        // 工单标题，用于在列表中快速识别问题摘要（校验注解将在 Step 3 统一补充）
        String title,
        // 工单详细描述，用于给处理人提供排查上下文
        String description,
        // 工单提交人姓名或账号标识
        String reporter
) {
}
