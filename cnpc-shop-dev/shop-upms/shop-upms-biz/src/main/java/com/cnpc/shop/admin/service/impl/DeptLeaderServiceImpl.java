package com.cnpc.shop.admin.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.dto.DeptLeaderDTO;
import com.cnpc.shop.admin.api.entity.SysDeptLeader;
import com.cnpc.shop.admin.api.query.DeptLeaderQuery;
import com.cnpc.shop.admin.api.vo.DeptLeaderVO;
import com.cnpc.shop.admin.mapper.SysDeptLeaderMapper;
import com.cnpc.shop.admin.service.DeptLeaderService;
import com.cnpc.shop.common.security.util.SecurityUtils;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.ValidationException;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author shichaochao
 * ClassName:DeptLeaderServiceImpl.java
 * date:2022-12-07 15:46
 * Description: 部门领导管理服务实现
 */
@Service
@AllArgsConstructor
public class DeptLeaderServiceImpl implements DeptLeaderService {

    /**
     * 部门领导部门范围mapper
     */
    private final SysDeptLeaderMapper sysDeptLeaderMapper;


    /**
     * 新增部门领导部门范围信息
     *
     * @param dto 部门领导部门关系信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(DeptLeaderDTO dto) {
        //查询已有部门关系
        int count = sysDeptLeaderMapper.selectCount(Wrappers.<SysDeptLeader>lambdaQuery()
                .eq(SysDeptLeader::getUserId, dto.getUserId()));
        //校验是否已存在关系
        if (count > 0) {
            throw new ValidationException("已存在部门领导信息,不能重复新增");
        }
        //创建实体
        SysDeptLeader SYSDeptLeader = new SysDeptLeader();
        //设置用户id
        SYSDeptLeader.setUserId(dto.getUserId());
        //设置管理范围
        SYSDeptLeader.setDeptIds(dto.getDeptIds());
        //设置创建时间
        SYSDeptLeader.setCreatedTime(LocalDateTime.now());
        //设置创建人
        SYSDeptLeader.setCreatedBy(SecurityUtils.getUser().getUsername());
        //设置租户id
        SYSDeptLeader.setTenantId(SecurityUtils.getUser().getTenantId());
        //插入
        sysDeptLeaderMapper.insert(SYSDeptLeader);
    }

    /**
     * 修改部门领导部门范围信息
     *
     * @param dto 部门领导部门关系信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(DeptLeaderDTO dto) {
        //查询实体
        SysDeptLeader sysDeptLeader = sysDeptLeaderMapper.selectOne(Wrappers.<SysDeptLeader>lambdaQuery().eq(SysDeptLeader::getUserId, dto.getUserId())
                .eq(SysDeptLeader::getTenantId, SecurityUtils.getUser().getTenantId()));
        //非空校验
        if (Objects.isNull(sysDeptLeader)) {
            throw new ValidationException("id无效,无对应部门领导信息");
        }
        //设置部门领导管理部门
        sysDeptLeader.setDeptIds(dto.getDeptIds());
        //设置更新时间
        sysDeptLeader.setUpdatedTime(LocalDateTime.now());
        //设置更新人
        sysDeptLeader.setUpdatedBy(SecurityUtils.getUser().getUsername());
        //更新
        sysDeptLeaderMapper.updateById(sysDeptLeader);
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
        sysDeptLeaderMapper.delete(Wrappers.<SysDeptLeader>lambdaQuery().eq(SysDeptLeader::getUserId, userId));
    }

    /**
     * 分页查询
     *
     * @param pageRequest 分页参数
     * @param query       查询过滤条件
     * @return 列表数据
     */
    @Override
    public IPage<DeptLeaderVO> page(Page<SysDeptLeader> pageRequest, DeptLeaderQuery query) {
        return sysDeptLeaderMapper.page(pageRequest, query);
    }
}
