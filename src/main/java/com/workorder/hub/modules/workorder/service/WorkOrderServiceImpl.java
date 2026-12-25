package com.workorder.hub.modules.workorder.service;

import com.workorder.hub.modules.workorder.dto.CreateWorkOrderRequest;
import com.workorder.hub.modules.workorder.entity.WorkOrder;
import com.workorder.hub.modules.workorder.entity.WorkOrderStatus;
import com.workorder.hub.modules.workorder.repository.WorkOrderRepository;
import com.workorder.hub.modules.workorder.vo.WorkOrderVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 工单业务服务实现类，负责工单创建的默认值填充、查询拆盒、实体转 VO 与业务日志打印。
 */
// @Service 是 Spring 专门标注“业务逻辑层”组件的注解：
// 启动时 Spring 会自动创建该类的单例 Bean，并注册为 WorkOrderService 接口的实现类
@Service
public class WorkOrderServiceImpl implements WorkOrderService {

    // SLF4J 日志记录器：企业项目严禁使用 System.out.println 打印日志，
    // 统一通过 log.info / log.warn / log.error 输出，后续还能自动带出日志级别、时间与 traceId
    private static final Logger log = LoggerFactory.getLogger(WorkOrderServiceImpl.class);

    // 仓储接口依赖，声明为 private final 保证注入后不可被篡改
    // 注意：不能在 final 字段上贴 @Autowired，因为 Java 规定 final 字段必须在声明时或构造方法里赋值
    private final WorkOrderRepository workOrderRepository;

    // 构造器注入：当类只有一个构造方法时，Spring 会自动把容器里的 WorkOrderRepository 实现类传进来，
    // 连 @Autowired 注解都可以省略；这样既满足 final 不可变，也方便后续单元测试直接 new
    public WorkOrderServiceImpl(WorkOrderRepository workOrderRepository) {
        this.workOrderRepository = workOrderRepository;
    }

    // 创建新工单：组装领域实体、设定初始状态与时间戳、持久化保存后转为 VO 返回
    @Override
    public WorkOrderVO create(CreateWorkOrderRequest request) {
        // 统一取一次当前时间，确保新建工单的 createdAt 与初始 updatedAt 完全一致
        LocalDateTime now = LocalDateTime.now();

        // 将请求 DTO 组装为内部领域实体 WorkOrder：
        // id 传 null，由仓储层 save 时统一分配自增主键；状态强制初始化为 OPEN，不允许前端决定
        WorkOrder workOrder = new WorkOrder(
                null,
                trimSafely(request.title()),
                trimSafely(request.description()),
                trimSafely(request.reporter()),
                WorkOrderStatus.OPEN,
                now,
                now
        );

        // 调用仓储保存工单，接收已回填自增 ID 的实体对象
        WorkOrder saved = workOrderRepository.save(workOrder);

        // 使用 SLF4J 占位符 {} 记录关键业务日志，避免字符串拼接开销
        log.info("创建工单成功: id={}, reporter={}, title={}", saved.getId(), saved.getReporter(), saved.getTitle());

        // 将内部实体转换为对外安全展示的 VO 对象
        return WorkOrderVO.from(saved);
    }

    // 根据主键 ID 查询工单详情；未查到时显式抛出异常（Step 3 将升级为自定义 BizException）
    @Override
    public WorkOrderVO getById(Long id) {
        // 使用 Optional.orElseThrow 拆盒：有值直接取出 WorkOrder，为空盒则立即抛异常
        WorkOrder workOrder = workOrderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("工单不存在，id=" + id));

        // 同样在 Service 层完成 Entity -> VO 的转换
        return WorkOrderVO.from(workOrder);
    }

    // 查询全部工单并批量转换为 VO 列表返回
    @Override
    public List<WorkOrderVO> listAll() {
        // Stream 加工：把每个 WorkOrder 实体通过方法引用 WorkOrderVO::from 映射为 WorkOrderVO
        // 等价于 Lambda 写法 order -> WorkOrderVO.from(order)
        List<WorkOrderVO> workOrders = workOrderRepository.findAllOrderByIdDesc()
                .stream()
                .map(WorkOrderVO::from)
                .toList();
        return workOrders;
    }

    // 安全的去除首尾空白工具方法：在 Step 3 接入 @Valid 校验之前，先防止前端传 null 导致 .trim() 报空指针
    private String trimSafely(String value) {
        return value == null ? null : value.trim();
    }
}
