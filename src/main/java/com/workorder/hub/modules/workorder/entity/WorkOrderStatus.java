package com.workorder.hub.modules.workorder.entity;

/**
 * 工单状态枚举，定义工单从创建到完结的生命周期阶段。
 *
 * <p>为什么用枚举而不是 String（如 "open"、"closed"）：
 * 枚举能在编译期就把非法状态拦截掉，避免因为拼写错误（比如少字母或大小写不一致）
 * 导致线上状态判断失效；后续数据库表和接口返回也都能保持统一约定。</p>
 *
 * <p>为什么放在 modules.workorder.entity 包下：
 * 企业项目常按“业务模块垂直分包”，工单相关的实体、DTO、VO、Service、Controller
 * 都集中放在 modules/workorder/ 下，后续新增用户、通知等模块时互不干扰、更好找代码。</p>
 */
public enum WorkOrderStatus {

    // 工单刚创建、等待处理人受理的初始状态
    OPEN("待受理"),
    // 已有处理人接单并正在跟进处理
    IN_PROGRESS("处理中"),
    // 问题已处理完成，等待提交人确认
    RESOLVED("已解决"),
    // 工单确认完结并归档关闭
    CLOSED("已关闭");

    // 面向前端展示与日志打印的中文状态说明；使用 final 保证枚举初始化后不可修改
    private final String label;

    // 枚举构造方法：Java 规定枚举构造器只能是私有，省略 private 关键字时编译器也会默认按 private 处理
    // label 为当前状态对应的中文描述文案
    WorkOrderStatus(String label) {
        this.label = label;
    }

    // 获取当前工单状态对应的中文描述文案
    public String getLabel() {
        return label;
    }
}
