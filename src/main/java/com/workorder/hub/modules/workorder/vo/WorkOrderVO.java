package com.workorder.hub.modules.workorder.vo;

import com.workorder.hub.modules.workorder.entity.WorkOrder;
import com.workorder.hub.modules.workorder.entity.WorkOrderStatus;

import java.time.LocalDateTime;

/**
 * 工单对外响应视图对象（VO，Value Object / View Object）。
 *
 * <p>为什么返回接口时也要单独建 VO，而不是直接返回 WorkOrder 实体：
 * 1. 安全边界：以后数据库实体可能会增加内部备注、逻辑删除标记、审计字段等，
 *    VO 只暴露允许前端看到的字段，避免敏感或内部信息意外泄露。
 * 2. 展示友好：例如工单状态在库里存的是枚举 OPEN，VO 可以顺手多带一个 statusLabel（"待受理"），
 *    前端拿到 JSON 就能直接渲染，不必自己再维护一套状态中文映射。</p>
 *
 * <p>这里继续使用 Java 21 record：返回对象组装完成后就不再修改，天然不可变，
 * 也能直接被 Jackson 序列化为标准 JSON。</p>
 *
 * @param id          工单唯一主键 ID
 * @param title       工单标题
 * @param description 工单详细描述
 * @param reporter    工单提交人
 * @param status      工单当前状态枚举
 * @param statusLabel 工单状态对应的中文展示文案
 * @param createdAt   工单创建时间
 * @param updatedAt   工单最近更新时间
 */
public record WorkOrderVO(
        // 工单唯一主键 ID
        Long id,
        // 工单标题
        String title,
        // 工单详细描述
        String description,
        // 工单提交人姓名或账号
        String reporter,
        // 工单当前状态枚举值（供前端做状态判断、筛选或标签配色）
        WorkOrderStatus status,
        // 工单状态中文说明（供前端直接展示，减少重复枚举文案维护）
        String statusLabel,
        // 工单创建时间
        LocalDateTime createdAt,
        // 工单最近一次更新时间
        LocalDateTime updatedAt
) {

    // 静态转换方法：将内部领域实体 WorkOrder 转换为对外展示的 WorkOrderVO
    // entity 为内部工单实体对象（注意参数类型是 WorkOrder，而不是 WorkOrderVO）
    public static WorkOrderVO from(WorkOrder entity) {
        // 读取状态中文文案；先判空是为了避免异常数据导致 entity.getStatus().getLabel() 抛出空指针异常
        String statusLabel = entity.getStatus() != null ? entity.getStatus().getLabel() : null;
        return new WorkOrderVO(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getReporter(),
                entity.getStatus(),
                statusLabel,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
