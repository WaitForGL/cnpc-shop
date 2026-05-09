package com.cnpc.shop.admin.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.constant.EnumUtils;
import com.cnpc.shop.admin.api.dto.PositionDTO;
import com.cnpc.shop.admin.api.entity.SysPost;
import com.cnpc.shop.admin.api.query.PositionPageQuery;
import com.cnpc.shop.admin.api.vo.PositionInfoVO;
import com.cnpc.shop.admin.mapper.SysPostMapper;
import com.cnpc.shop.admin.service.PositionManagementService;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.common.sequence.sequence.Sequence;
import lombok.AllArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.ValidationException;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author shichaochao
 * ClassName:PositionManagementServiceImpl.java
 * date:2022-12-05 18:40
 * Description:职位管理服务实现
 */
@Service
@AllArgsConstructor
public class PositionManagementServiceImpl implements PositionManagementService {

    /**
     * 职位mapper
     */
    private final SysPostMapper sysPostMapper;

    /**
     * 序列
     */
    private final Sequence sequence;

    /**
     * 新增
     *
     * @param dto 职位信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(PositionDTO dto) {
        //获取租户id
        Integer tenantId = SecurityUtils.getUser().getTenantId();
        //根据职位名称查询已有记录数
        int count = sysPostMapper.selectCount(Wrappers.<SysPost>lambdaQuery()
                .eq(SysPost::getPostName, dto.getPostName())
                .eq(SysPost::getTenantId, tenantId));
        //校验是否存在重名情况
        if (count > 0) {
            throw new ValidationException("该职位名称已存在，请重新输入");
        }
        //创建实体
        SysPost entity = new SysPost();
        //属性复制
        BeanUtils.copyProperties(dto, entity,"id");
        //设置编码
        entity.setPostCode(EnumUtils.TITLE_GW.getCode() + sequence.nextNo());
        //设置创建时间
        entity.setCreatedTime(LocalDateTime.now());
        //设置创建人
        entity.setCreatedBy(SecurityUtils.getUser().getUsername());
        //保存
        sysPostMapper.insert(entity);
    }

    /**
     * 职位信息分页查询
     *
     * @param pageRequest 分页条件
     * @param query       查询过滤条件
     * @return 职位信息列表
     */
    @Override
    public IPage<PositionInfoVO> page(Page<SysPost> pageRequest, PositionPageQuery query) {
        //获取租户id
        Integer tenantId = SecurityUtils.getUser().getTenantId();
        //条件非空校验
        if (Objects.isNull(query)) {
            //分页查询
            Page<SysPost> sysPostPage = sysPostMapper.selectPage(pageRequest, Wrappers.<SysPost>lambdaQuery()
                    .eq(SysPost::getTenantId, tenantId));
            return sysPostPage.convert(this::buildPosition);
        }
        //分页条件查询
        Page<SysPost> sysPostPage = sysPostMapper.selectPage(pageRequest, Wrappers.<SysPost>lambdaQuery()
                .eq(SysPost::getTenantId, tenantId)
                .like(StrUtil.isNotBlank(query.getPostCode()), SysPost::getPostCode, query.getPostCode())
                .like(StrUtil.isNotBlank(query.getPostName()), SysPost::getPostName, query.getPostName())
                .eq(StrUtil.isNotBlank(query.getLevel()), SysPost::getLevel, query.getLevel()));
        return sysPostPage.convert(this::buildPosition);
    }

    /**
     * 修改职位信息
     *
     * @param dto 职位信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(PositionDTO dto) {
        //id非空校验
        if (Objects.isNull(dto.getId())) {
            throw new ValidationException("id不能为空");
        }
        //根据id获取职位信息
        SysPost sysPost = sysPostMapper.selectOne(Wrappers.<SysPost>lambdaQuery().eq(SysPost::getId, dto.getId())
                .eq(SysPost::getTenantId, SecurityUtils.getUser().getTenantId()));
        //非空校验
        if (Objects.isNull(sysPost)) {
            throw new ValidationException("id无效,无对应的职位信息");
        }
        //属性复制
        BeanUtils.copyProperties(dto, sysPost);
        //设置更新时间
        sysPost.setUpdatedTime(LocalDateTime.now());
        //设置更新人
        sysPost.setUpdatedBy(SecurityUtils.getUser().getUsername());
        //更新
        sysPostMapper.updateById(sysPost);
    }

    /**
     * 删除职位信息
     *
     * @param id 职位id
     */
    @Override
    public void delete(Long id) {
        //根据id获取职位信息
        SysPost sysPost = sysPostMapper.selectOne(Wrappers.<SysPost>lambdaQuery().eq(SysPost::getId, id)
                .eq(SysPost::getTenantId, SecurityUtils.getUser().getTenantId()));
        //非空校验
        if (Objects.isNull(sysPost)) {
            throw new ValidationException("id无效,无对应的职位信息");
        }
        //删除
        sysPostMapper.deleteById(id);
    }

    /**
     * 构建职位信息视图对象
     *
     * @param sysPost 实体
     * @return 视图对象
     */
    private PositionInfoVO buildPosition(SysPost sysPost) {
        //创建视图
        PositionInfoVO vo = new PositionInfoVO();
        //属性复制
        BeanUtils.copyProperties(sysPost, vo);
        return vo;
    }
}
