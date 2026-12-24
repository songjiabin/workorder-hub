package com.workorder.hub.modules.workorder.repository;

import com.workorder.hub.modules.workorder.entity.WorkOrder;

import java.util.List;
import java.util.Optional;

/**
 * 工单仓储接口，负责定义工单数据的存取契约。
 *
 * <p>为什么先定义接口再写实现类（依赖倒置原则）：
 * 上层 Service 只依赖这个接口，不关心数据到底存在内存还是数据库里。
 * v0.1 我们用内存 Map 实现，先保证无外部依赖即可跑通业务；
 * v0.2 接入 MySQL + MyBatis 时只需新增数据库实现类替换即可，Service 层几乎不用大改。</p>
 */
public interface WorkOrderRepository {

    // 保存新工单并为其分配唯一主键 ID，返回已回填 ID 的工单实体
    // 注意：Java 接口中的抽象方法默认就是 public abstract，因此无需冗余写 public
    WorkOrder save(WorkOrder workOrder);

    // 根据工单主键 ID 查询单条记录
    //
    // 【关于 Optional<WorkOrder> 的教学说明】
    // 1. 是什么：可以理解为一个“可能有值、也可能为空的包装盒”（Java 8 引入）。
    // 2. 为什么不用直接返回 WorkOrder：直接返回 null 时，调用方容易漏写 if (order == null) 而爆空指针（NPE）；
    //    返回 Optional 能在方法签名上明确提醒“查不到很正常”，逼着调用方先拆盒处理。
    // 3. 最常用的 4 个方法：
    //    - Optional.ofNullable(x)：装盒（允许 x 为 null，查不到就返回空盒子）
    //    - .orElse(默认值)：空盒时返回兜底默认值
    //    - .orElseThrow(() -> 异常)：空盒时直接抛业务异常（Service 层按 ID 查询最常用）
    //    - .map(转换函数)：有值才执行转换，空盒直接跳过
    // 4. 常见坑点：
    //    - 不要直接调用 .get()（空盒会抛 NoSuchElementException，失去使用 Optional 的意义）
    //    - 只建议作为方法返回值，不要用作类字段或方法参数（不利于 JSON 序列化与调用方传参）
    Optional<WorkOrder> findById(Long id);

    // 查询全部工单列表，并按主键 ID 倒序排列（最新创建的工单排在最前面）
    List<WorkOrder> findAllOrderByIdDesc();
}
