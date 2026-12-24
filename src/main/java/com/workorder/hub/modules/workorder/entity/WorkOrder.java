package com.workorder.hub.modules.workorder.entity;

import java.time.LocalDateTime;

/**
 * 工单领域实体类（DO / Entity），后续接入 MyBatis 时对应数据库工单表。
 *
 * <p>为什么实体类用普通可变 class，而不是 record：
 * 工单在生命周期内是会变化的——主键 id 在保存后由仓储/数据库分配，状态 status 会流转，
 * updatedAt 会随每次变更刷新，且后续 MyBatis/反射框架按属性填充时使用普通 class 更自然。</p>
 *
 * <p>为什么所有字段都要加 private：
 * 不写修饰符时默认为“包级可见”（package-private），同包下的任意类都能绕过 setter
 * 直接改动字段值，破坏封装性；统一加 private 是 Java 实体类的基本规范。</p>
 */
public class WorkOrder {

    // 工单唯一主键 ID，新建时通常为 null，保存后由内存仓储或数据库自增生成
    private Long id;

    // 工单标题，用于列表快速识别问题摘要
    private String title;

    // 工单详细描述，记录问题现象与上下文信息
    private String description;

    // 工单提交人姓名或账号，用于标识问题发起方
    private String reporter;

    // 工单当前所处的生命周期状态，引用 WorkOrderStatus 枚举防止出现非法状态值
    private WorkOrderStatus status;

    // 工单创建时间，使用 Java 8+ 推荐的 LocalDateTime（线程安全、语义清晰）
    private LocalDateTime createdAt;

    // 工单最近一次更新的时间，新建时通常与 createdAt 保持一致
    private LocalDateTime updatedAt;

    // 无参构造方法：注意 Java 的一个常见坑——一旦你手动写了全参构造，编译器就不会再赠送
    // 默认无参构造，因此必须显式保留，供后续 MyBatis / Jackson 等框架通过反射创建对象
    public WorkOrder() {
    }

    // 全参构造方法：便于在 Service 层一次性组装完整的工单实体对象
    // 参数依次对应工单 ID、标题、描述、提交人、状态、创建时间和最近更新时间
    public WorkOrder(
            Long id,
            String title,
            String description,
            String reporter,
            WorkOrderStatus status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.reporter = reporter;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // 获取工单主键 ID
    public Long getId() {
        return id;
    }

    // 设置工单主键 ID（通常由仓储或数据库回填）
    public void setId(Long id) {
        this.id = id;
    }

    // 获取工单标题
    public String getTitle() {
        return title;
    }

    // 设置工单标题
    public void setTitle(String title) {
        this.title = title;
    }

    // 获取工单详细描述
    public String getDescription() {
        return description;
    }

    // 设置工单详细描述
    public void setDescription(String description) {
        this.description = description;
    }

    // 获取工单提交人
    public String getReporter() {
        return reporter;
    }

    // 设置工单提交人
    public void setReporter(String reporter) {
        this.reporter = reporter;
    }

    // 获取工单当前状态
    public WorkOrderStatus getStatus() {
        return status;
    }

    // 设置工单当前状态
    public void setStatus(WorkOrderStatus status) {
        this.status = status;
    }

    // 获取工单创建时间
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // 设置工单创建时间
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // 获取工单最近更新时间
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    // 设置工单最近更新时间
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // 重写 toString 方法，方便调试与日志打印时直观查看工单各字段内容
    @Override
    public String toString() {
        return "WorkOrder{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", reporter='" + reporter + '\'' +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
