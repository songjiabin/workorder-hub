package com.workorder.hub.modules.workorder.repository;

import com.workorder.hub.modules.workorder.entity.WorkOrder;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 基于内存的工单仓储实现类（v0.1 临时存储方案）。
 *
 * <p>为什么先用内存实现：
 * 保证项目不需要先安装/启动 MySQL 就能跑通完整业务链路与自动化测试；
 * 等 v0.2 接入 MyBatis 时，再新增数据库实现类替换它即可，上层 Service 几乎不用改动。</p>
 *
 * <p>为什么不能用普通 HashMap 和 long id++：
 * Spring 管理的 Bean 默认是“单例”，Tomcat 处理请求是“多线程并发”。
 * 多个请求同时创建工单时，普通 long++ 会出现重复 ID，普通 HashMap 甚至可能出现数据覆盖或并发异常，
 * 所以必须使用线程安全的 AtomicLong 和 ConcurrentHashMap。</p>
 */
// @Repository 是 Spring 专门标注“数据访问层/仓储层”组件的注解：
// 1. 告诉 Spring 启动时扫描并把它注册成容器里的 Bean（实现 WorkOrderRepository 接口）
// 2. 相比普通 @Component，语义更清晰，且后续接数据库时 Spring 还能自动转换底层持久层异常
@Repository
public class InMemoryWorkOrderRepository implements WorkOrderRepository {

    // 线程安全的自增主键生成器，从 1 开始，模拟数据库表的 AUTO_INCREMENT 自增主键
    private final AtomicLong idGenerator = new AtomicLong(1L);

    // 线程安全的内存工单存储表：Key 是工单 ID，Value 是工单实体对象
    private final Map<Long, WorkOrder> storage = new ConcurrentHashMap<>();

    // 保存新工单：先分配唯一自增 ID，回填给实体后再存入内存 Map
    @Override
    public WorkOrder save(WorkOrder workOrder) {
        // getAndIncrement() 是线程安全版的“先取值、再加 1”：
        // 第 1 次调用返回 1 并把内部值改为 2，第 2 次调用返回 2 并改为 3，多线程下不会撞号
        long assignedId = idGenerator.getAndIncrement();
        // 把分配好的主键 ID 回填到工单实体上，让调用方保存后能拿到真实 ID
        workOrder.setId(assignedId);
        // 以主键 ID 为 Key 存入内存 Map，方便后续按 ID 精确查询
        storage.put(assignedId, workOrder);
        return workOrder;
    }

    // 按工单主键 ID 查询单条记录，查不到时返回空的 Optional 包装盒，绝不直接把 null 抛出去
    @Override
    public Optional<WorkOrder> findById(Long id) {
        // 从内存 Map 中按键取值；若不存在该 ID，storage.get(id) 会返回 null
        WorkOrder workOrder = storage.get(id);
        // Optional.ofNullable(...) 允许传入 null：有值就装盒返回，为 null 就返回 Optional.empty()
        return Optional.ofNullable(workOrder);
    }

    // 查询全部工单并按主键 ID 倒序排列（最新创建的工单排在列表最前面）
    @Override
    public List<WorkOrder> findAllOrderByIdDesc() {
        // 把 Map 里所有工单放到 Stream“数据传送带”上依次加工：
        // 1. storage.values()：取出所有 WorkOrder 对象组成的集合
        // 2. .stream()：开启流式处理，不改动原 Map 的存储顺序
        // 3. .sorted(...)：指定排序规则
        //    - Comparator.comparing(WorkOrder::getId)：按工单 ID 从小到大排序；
        //      其中 WorkOrder::getId 是“方法引用”，等价于 Lambda 写法 order -> order.getId()
        //    - .reversed()：把排序规则反转，变成按工单 ID 从大到小（倒序）
        // 4. .toList()（Java 16+ 语法）：把处理后的元素收集成 List
        //    常见坑点：.toList() 返回的是“不可变列表”，调用方不能再对它做 add/remove，否则会报错
        List<WorkOrder> workOrders = storage.values()
                .stream()
                .sorted(Comparator.comparing(WorkOrder::getId).reversed())
                .toList();
        return workOrders;
    }
}
