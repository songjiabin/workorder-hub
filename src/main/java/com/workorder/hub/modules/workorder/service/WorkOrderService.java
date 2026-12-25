package com.workorder.hub.modules.workorder.service;

import com.workorder.hub.modules.workorder.dto.CreateWorkOrderRequest;
import com.workorder.hub.modules.workorder.vo.WorkOrderVO;

import java.util.List;

/**
 * 工单业务服务接口，定义工单模块对外提供的核心业务用例契约。
 *
 * <p>Service 层在三层架构中的定位：
 * 它是项目的“业务大脑”，承上启下连接 Controller（接口层）与 Repository（数据访问层）。
 * 业务规则判断、初始状态设置、时间戳填充、日志记录以及未来的事务边界（@Transactional）
 * 都应该放在 Service 层，而不是堆进 Controller 里。</p>
 *
 * <p>为什么方法边界坚持“入参收 DTO、出参返 VO”：
 * 绝不把内部数据库实体 WorkOrder 直接透传给 Controller 或前端，
 * 让外部契约与内部表结构彻底解耦，后续表字段调整时不容易牵一发动全身。</p>
 */
public interface WorkOrderService {

    // 创建一条新的待受理工单：接收创建请求 DTO，返回创建完成后的工单视图 VO
    // 注：接口方法默认就是 public abstract，省略冗余 public 保持代码简洁一致
    WorkOrderVO create(CreateWorkOrderRequest request);

    // 根据工单主键 ID 查询单条工单详情；目标工单不存在时由实现类抛出业务异常
    WorkOrderVO getById(Long id);

    // 查询全部工单列表（按主键 ID 倒序排列），返回转换后的 VO 集合
    List<WorkOrderVO> listAll();
}
