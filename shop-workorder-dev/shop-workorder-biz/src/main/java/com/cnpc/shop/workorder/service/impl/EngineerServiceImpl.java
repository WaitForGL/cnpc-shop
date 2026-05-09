package com.cnpc.shop.workorder.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.dto.UserListByRolePageDTO;
import com.cnpc.shop.admin.api.entity.SysDictItem;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.feign.RemoteDictService;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.admin.api.vo.SysUserPageVO;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.workorder.constant.WorkOrderConstant;
import com.cnpc.shop.workorder.dto.ResponsibleCategoryConfigDTO;
import com.cnpc.shop.workorder.entity.Engineer;
import com.cnpc.shop.workorder.entity.WorkOrder;
import com.cnpc.shop.workorder.entity.WorkOrderType;
import com.cnpc.shop.workorder.enums.WorkOrderStatusEnum;
import com.cnpc.shop.workorder.mapper.EngineerMapper;
import com.cnpc.shop.workorder.mapper.WorkOrderMapper;
import com.cnpc.shop.workorder.mapper.WorkOrderTypeMapper;
import com.cnpc.shop.workorder.query.EngineerQuery;
import com.cnpc.shop.workorder.service.EngineerService;
import com.cnpc.shop.workorder.vo.EngineerVO;
import com.cnpc.shop.workorder.vo.WorkOrderTypeVO;
import lombok.AllArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 工程师表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@Service
@AllArgsConstructor
public class EngineerServiceImpl extends ServiceImpl<EngineerMapper, Engineer> implements EngineerService {

    /**
     * 远程获取用户信息
     */
    private final RemoteUserService remoteUserService;

    /**
     * 工单数
     */
    private WorkOrderMapper workOrderMapper;

    /**
     * 工程师
     */
    private final EngineerMapper engineerMapper;

    /**
     * 工单类型Mapper
     */
    private final WorkOrderTypeMapper workOrderTypeMapper;

    private final RemoteDictService remoteDictService;

    /**
     * 分页查询
     * @param page      分页对象
     * @param query     查询条件
     * @return          工程师分页
     */
    @Override
    public IPage<EngineerVO> getEngineerPage(Page<Engineer> page, EngineerQuery query) {
        // 组装查询参数
        UserListByRolePageDTO userListByRolePageDTO = new UserListByRolePageDTO();
        userListByRolePageDTO.setCurrent(page.getCurrent());
        userListByRolePageDTO.setSize(page.getSize());
        userListByRolePageDTO.setFullName(query.getFullname());
        userListByRolePageDTO.setRoleCode("CUSTOMER_SERVICE");
        // 远程调用获取用户列表
        SysUserPageVO sysUserPageVO = remoteUserService.getUserListByRolePage(userListByRolePageDTO, SecurityConstants.FROM_IN).getData();
        List<SysUser> records = sysUserPageVO.getSysUserList();
        // 如果记录为空，直接返回空分页结果
        if (CollectionUtils.isEmpty(records)) {
            return new Page<>(sysUserPageVO.getCurrent(), sysUserPageVO.getSize(), sysUserPageVO.getTotal());
        }

        // 提取工程师用户名
        List<String> engineerUsernames = records.stream().map(SysUser::getUsername).collect(Collectors.toList());

        // 查询相关工单
        List<WorkOrder> workOrders = workOrderMapper.selectList(new LambdaQueryWrapper<WorkOrder>()
                .in(WorkOrder::getEngineerUsername, engineerUsernames));

        // 统计每个工程师的工单数量和完成工单数量
        Map<String, Integer> totalWorkOrderCountMap = workOrders.stream()
                .collect(Collectors.groupingBy(WorkOrder::getEngineerUsername, Collectors.summingInt(wo -> 1)));
        Map<String, Integer> completedWorkOrderCountMap = workOrders.stream()
                .filter(wo -> WorkOrderStatusEnum.COMPLETED.getCode().equals(wo.getWorkOrderStatus()))
                .collect(Collectors.groupingBy(WorkOrder::getEngineerUsername, Collectors.summingInt(wo -> 1)));

        // 查询每个工程师负责的工单类型
        Map<String, List<WorkOrderTypeVO>> engineerTypeMap = getEngineerTypeMap(records);

        // 查询客服名称
        Map<String, String> customerNameMap = new HashMap<>();
        List<Engineer> engineerList = engineerMapper.selectList(Wrappers.<Engineer>lambdaQuery().in(Engineer::getUsername, engineerUsernames).select(Engineer::getUsername, Engineer::getCustomerServiceName));
        if (CollectionUtils.isNotEmpty(engineerList)) {
            customerNameMap = engineerList.stream().collect(Collectors.toMap(Engineer::getUsername, o->StringUtils.isNotBlank(o.getCustomerServiceName()) ? o.getCustomerServiceName() : "", (o1, o2) -> o1));
        }

        // 组装结果
        Map<String, String> finalCustomerNameMap = customerNameMap;
        List<EngineerVO> engineers = records.stream()
                .map(user -> {
                    EngineerVO engineerVO = new EngineerVO();
                    engineerVO.setUsername(user.getUsername());
                    engineerVO.setUsernumber(user.getUsernumber());
                    engineerVO.setFullname(user.getFullname());
                    engineerVO.setPhone(user.getPhone());
                    engineerVO.setTotalWorkOrderCount(totalWorkOrderCountMap.getOrDefault(user.getUsername(), 0));
                    engineerVO.setCompletedWorkOrderCount(completedWorkOrderCountMap.getOrDefault(user.getUsername(), 0));
                    engineerVO.setResponsibleTypes(engineerTypeMap.getOrDefault(user.getUsername(), Collections.emptyList()));
                    engineerVO.setCustomerServiceName(finalCustomerNameMap.getOrDefault(user.getUsername(), ""));
                    return engineerVO;
                })
                .collect(Collectors.toList());

        // 封装分页结果
        Page<EngineerVO> resultPage = new Page<>(sysUserPageVO.getCurrent(), sysUserPageVO.getSize(), sysUserPageVO.getTotal());
        resultPage.setRecords(engineers);
        return resultPage;
    }

    /**
     * 处理工程师的工单类别
     * @param records       工程师列表
     * @return              按用户名分组的工单类型列表
     */
    private Map<String, List<WorkOrderTypeVO>> getEngineerTypeMap(List<SysUser> records) {
        // 提取所有工程师用户名
        List<String> usernames = records.stream()
                .map(SysUser::getUsername)
                .collect(Collectors.toList());

        // 查询工程师信息（包含工单类型ID字符串）
        List<Engineer> engineerList = engineerMapper.selectList(
                new LambdaQueryWrapper<Engineer>()
                        .in(Engineer::getUsername, usernames));

        if (CollectionUtils.isEmpty(engineerList)) {
            return Collections.emptyMap();
        }

        // 收集所有工单类型ID（去重）
        Set<String> allTypeIds = engineerList.stream()
                .map(Engineer::getWorkOrderCategoryId)
                .filter(Objects::nonNull)
                .flatMap(ids -> Arrays.stream(ids.split(",")))
                .collect(Collectors.toSet());

        if (allTypeIds.isEmpty()) {
            return engineerList.stream()
                    .collect(Collectors.toMap(Engineer::getUsername, e -> Collections.emptyList()));
        }

        // 查询有效的工单类型（状态为启用）
        Map<Long, WorkOrderTypeVO> typeIdToVoMap = workOrderTypeMapper.selectList(
                new LambdaQueryWrapper<WorkOrderType>()
                        .in(WorkOrderType::getId, allTypeIds)
                        .eq(WorkOrderType::getStatus, "1"))
                .stream()
                .collect(Collectors.toMap(
                        WorkOrderType::getId,
                        type -> {
                            WorkOrderTypeVO vo = new WorkOrderTypeVO();
                            BeanUtils.copyProperties(type, vo);
                            vo.setId(type.getId());
                            vo.setStatus(type.getStatus());
                            return vo;
                        }));

        // 构建工程师用户名到工单类型VO列表的映射
        Map<String, List<WorkOrderTypeVO>> resultMap = new HashMap<>(16);

        for (Engineer engineer : engineerList) {
            String username = engineer.getUsername();
            String categoryIds = engineer.getWorkOrderCategoryId();

            if (StringUtils.isBlank(categoryIds)) {
                resultMap.put(username, Collections.emptyList());
                continue;
            }

            // 分割工单类型ID并过滤有效类型
            List<WorkOrderTypeVO> validTypes = Arrays.stream(categoryIds.split(","))
                    .map(String::trim)
                    .filter(idStr -> !idStr.isEmpty())
                    .map(idStr -> {
                        try {
                            return Long.parseLong(idStr);
                        } catch (NumberFormatException e) {
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .filter(typeIdToVoMap::containsKey)
                    .map(typeIdToVoMap::get)
                    .collect(Collectors.toList());

            resultMap.put(username, validTypes);
        }

        return resultMap;
    }

    /**
     * 配置工程师负责类别
     * @param responsibleCategoryConfigDTO      配置工程师负责类别
     * @return                                  Boolean
     */
    @Override
    public Boolean responsibleCategoryConfig(ResponsibleCategoryConfigDTO responsibleCategoryConfigDTO) {
        //校验
        if (StringUtils.isBlank(responsibleCategoryConfigDTO.getUsername())){
            throw new ValidateCodeException("请先选择用户");
        }
        if (CollUtil.isEmpty(responsibleCategoryConfigDTO.getUseWorkOrderTypeIds())){
            throw new ValidateCodeException("请选择配置的工单类型");
        }
        // 根据用户名查询用户信息
        Engineer engineer = engineerMapper.selectOne(new LambdaQueryWrapper<Engineer>()
                .eq(Engineer::getUsername, responsibleCategoryConfigDTO.getUsername()));

//        // 过滤类别中的第一类，只保留第二类
//        List<Long> typeIds = responsibleCategoryConfigDTO.getUseWorkOrderTypeIds().stream().map(Long::parseLong).collect(Collectors.toList());

        List<WorkOrderType> workOrderTypes = workOrderTypeMapper.selectList(Wrappers.<WorkOrderType>lambdaQuery()
                .in(WorkOrderType::getId, responsibleCategoryConfigDTO.getUseWorkOrderTypeIds())
                .eq(WorkOrderType::getStatus, "1")
        );
        // 过滤出在数据字典中配置的类别
        List<SysDictItem> data = remoteDictService.getDictByTypeFromIn(WorkOrderConstant.SERVICE_ORDER_TYPE_DICT, SecurityConstants.FROM_IN).getData();
        if (CollectionUtils.isEmpty(data)) {
            throw new ValidateCodeException("数据字典配置有误！");
        }
        Set<String> typeNames = data.stream().map(SysDictItem::getLabel).collect(Collectors.toSet());
        workOrderTypes = workOrderTypes.stream().filter(o->typeNames.contains(o.getTypeName())).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(workOrderTypes)) {
            throw new ValidateCodeException("，选择的工单类型，必须存在启用状态的二级分类，请选择正确的配置的工单类型！");
        }
        String ids = workOrderTypes.stream().map(WorkOrderType::getId).map(String::valueOf).collect(Collectors.joining(","));

        // 处理客服名称
        if (StringUtils.isNotBlank(responsibleCategoryConfigDTO.getCustomerServiceName())) {
            // 构建查询条件：查询相同客服名称的工程师
            LambdaQueryWrapper<Engineer> queryWrapper = Wrappers.<Engineer>lambdaQuery()
                    .eq(Engineer::getCustomerServiceName, responsibleCategoryConfigDTO.getCustomerServiceName());

            // 仅当engineer不为null且ID不为null时，排除当前工程师（编辑场景）
            if (engineer != null && engineer.getId() != null) {
                queryWrapper.ne(Engineer::getId, engineer.getId());
            }

            // 执行查询，统计数量
            Integer count = engineerMapper.selectCount(queryWrapper);

            // 若存在相同名称，抛出异常
            if (count > 0) {
                throw new ValidateCodeException("保存失败，客服名称已存在！");
            }
        }
        if (engineer == null) {
            // 工程师不存在，创建新的工程师记录
            Engineer newEngineer = new Engineer();
            newEngineer.setUsername(responsibleCategoryConfigDTO.getUsername());
            newEngineer.setWorkOrderCategoryId(ids);
            newEngineer.setCustomerServiceName(responsibleCategoryConfigDTO.getCustomerServiceName());
            return engineerMapper.insert(newEngineer) > 0;
        } else {
            // 工程师存在，更新工程师的工单类别信息
            engineer.setWorkOrderCategoryId(ids);
            engineer.setCustomerServiceName(responsibleCategoryConfigDTO.getCustomerServiceName());
            return engineerMapper.updateById(engineer) > 0;
        }
    }

    @Override
    public List<EngineerVO> getEngineerList(String workOrderCategoryId) {
        List<EngineerVO> resultList = new ArrayList<>();
        List<Engineer> engineers = engineerMapper.getEngineerListOnOrderCategoryId(workOrderCategoryId);
        if (CollectionUtils.isEmpty(engineers)) {
            return Collections.emptyList();
        }
        String username = SecurityUtils.getUser().getUsername();
        String userNames = engineers.stream().map(Engineer::getUsername).filter(o ->!username.equals(o)).collect(Collectors.joining(","));
        Map<String, SysUser> userByUsernames = remoteUserService.getUserByUsernames(userNames, "1", SecurityConstants.FROM_IN).getData();
        // 组装结果
        for (Engineer engineer : engineers) {
            SysUser user = userByUsernames.get(engineer.getUsername());
            if (ObjectUtils.isNotEmpty(user)) {
                EngineerVO engineerVO = new EngineerVO();
                engineerVO.setUsername(user.getUsername());
                engineerVO.setUsernumber(user.getUsernumber());
                engineerVO.setFullname(user.getFullname());
                engineerVO.setPhone(user.getPhone());
                resultList.add(engineerVO);
            }
        }
        return resultList;
    }

    @Override
    public String getCustomerServiceNameByUserName(String userName) {
        if (StringUtils.isBlank(userName)){
            return "";
        }
        Engineer engineer = engineerMapper.selectOne(Wrappers.<Engineer>lambdaQuery()
                .eq(Engineer::getUsername, userName)
                .last("limit 1")
                .select(Engineer::getCustomerServiceName)
        );
        if (ObjectUtils.isEmpty(engineer)) {
            return "";
        }
        return StringUtils.isNotBlank(engineer.getCustomerServiceName()) ? engineer.getCustomerServiceName() : "";
    }

    @Override
    public Map<String, String> getCustomerServiceNamesByUserNames(List<String> userNames) {
        if (CollectionUtils.isEmpty(userNames)) {
            return Collections.emptyMap();
        }
        List<Engineer> engineers = engineerMapper.selectList(Wrappers.<Engineer>lambdaQuery()
                .in(Engineer::getUsername, userNames)
                .select(Engineer::getUsername, Engineer::getCustomerServiceName)
        );
        if (CollectionUtils.isEmpty(engineers)) {
            return Collections.emptyMap();
        }
        return engineers.stream().collect(Collectors.toMap(Engineer::getUsername, o->StringUtils.isNotBlank(o.getCustomerServiceName()) ? o.getCustomerServiceName() : ""));
    }
}
