package com.cnpc.shop.admin.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.dto.InChargeOfDTO;
import com.cnpc.shop.admin.api.entity.SysInChargeOf;
import com.cnpc.shop.admin.api.query.InChargeOfQuery;
import com.cnpc.shop.admin.api.vo.InChargeOfVO;
import com.cnpc.shop.admin.mapper.SysInChargeOfMapper;
import com.cnpc.shop.admin.service.InChargeOfService;
import com.cnpc.shop.common.security.util.SecurityUtils;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.ValidationException;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author shichaochao
 * ClassName:InChargeOfServiceImpl.java
 * date:2022-12-06 17:21
 * Description: 分管领导管理服务实现
 */
@Service
@AllArgsConstructor
public class InChargeOfServiceImpl implements InChargeOfService {

    /**
     * 分管领导部门范围mapper
     */
    private final SysInChargeOfMapper sysInChargeOfMapper;


    /**
     * 新增分管领导部门范围信息
     *
     * @param dto 分管领导部门关系信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(InChargeOfDTO dto) {
        //查询已有部门关系
        int count = sysInChargeOfMapper.selectCount(Wrappers.<SysInChargeOf>lambdaQuery()
                .eq(SysInChargeOf::getUserId, dto.getUserId()));
        //校验是否已存在关系
        if (count > 0) {
            throw new ValidationException("已存在分管领导信息,不能重复新增");
        }
        //创建实体
        SysInChargeOf sysInChargeOf = new SysInChargeOf();
        //设置用户id
        sysInChargeOf.setUserId(dto.getUserId());
        //设置管理范围
        sysInChargeOf.setDeptIds(dto.getDeptIds());
        //设置创建时间
        sysInChargeOf.setCreatedTime(LocalDateTime.now());
        //设置创建人
        sysInChargeOf.setCreatedBy(SecurityUtils.getUser().getUsername());
        //设置租户id
        sysInChargeOf.setTenantId(SecurityUtils.getUser().getTenantId());
        //插入
        sysInChargeOfMapper.insert(sysInChargeOf);
    }

    /**
     * 修改分管领导部门范围信息
     *
     * @param dto 分管领导部门关系信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(InChargeOfDTO dto) {
        //查询实体
        SysInChargeOf sysInChargeOf = sysInChargeOfMapper.selectOne(Wrappers.<SysInChargeOf>lambdaQuery().eq(SysInChargeOf::getUserId, dto.getUserId())
                .eq(SysInChargeOf::getTenantId, SecurityUtils.getUser().getTenantId()));
        //非空校验
        if (Objects.isNull(sysInChargeOf)) {
            throw new ValidationException("id无效,无对应分管领导信息");
        }
        //设置分管领导管理部门
        sysInChargeOf.setDeptIds(dto.getDeptIds());
        //设置更新时间
        sysInChargeOf.setUpdatedTime(LocalDateTime.now());
        //设置更新人
        sysInChargeOf.setUpdatedBy(SecurityUtils.getUser().getUsername());
        //更新
        sysInChargeOfMapper.updateById(sysInChargeOf);
    }

    /**
     * 删除
     *
     * @param userId 用户id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId) {
        //删除
        sysInChargeOfMapper.delete(Wrappers.<SysInChargeOf>lambdaQuery().eq(SysInChargeOf::getUserId, userId));
    }

    /**
     * 分页查询
     *
     * @param pageRequest 分页参数
     * @param query       查询过滤条件
     * @return 列表数据
     */
    @Override
    public IPage<InChargeOfVO> page(Page<SysInChargeOf> pageRequest, InChargeOfQuery query) {
        return sysInChargeOfMapper.page(pageRequest, query);
    }
}
