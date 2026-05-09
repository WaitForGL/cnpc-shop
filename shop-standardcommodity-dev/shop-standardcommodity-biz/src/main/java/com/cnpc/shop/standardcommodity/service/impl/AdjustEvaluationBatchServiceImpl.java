package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.dto.adjustevaluationreview.AdjustManagementGroupBatchPageQueryDTO;
import com.cnpc.shop.standardcommodity.entity.AdjustEvaluationBatch;
import com.cnpc.shop.standardcommodity.mapper.AdjustEvaluationBatchMapper;
import com.cnpc.shop.standardcommodity.service.AdjustEvaluationBatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 调价-评审批次表
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
@Service
@RequiredArgsConstructor
public class AdjustEvaluationBatchServiceImpl extends ServiceImpl<AdjustEvaluationBatchMapper, AdjustEvaluationBatch> implements AdjustEvaluationBatchService {
    private final RemoteUserService remoteUserService;

    @Override
    public List<AdjustEvaluationBatch> getListOnAdjustBatchs(List<String> adjustBatchCodes) {
        return baseMapper.getListOnAdjustBatchs(adjustBatchCodes);
    }

    @Override
    public IPage<AdjustEvaluationBatch> getManagementGroupBatchPage(Page<AdjustEvaluationBatch> page, AdjustManagementGroupBatchPageQueryDTO dto, String userName) {

        IPage<AdjustEvaluationBatch> result = baseMapper.getManagementGroupBatchPage(page, dto, userName);

        //获取创建人姓名
        String userNames = result.getRecords().stream().map(AdjustEvaluationBatch::getCreatedBy).distinct().collect(Collectors.joining(StrUtil.COMMA));
        Map<String, SysUser> sysUserMap = remoteUserService.getUserByUsernames(userNames, SecurityUtils.getUser().getTenantId().toString(), SecurityConstants.FROM_IN).getData();

        return result.convert(s -> {
            s.setCreatedByName(sysUserMap.get(s.getCreatedBy()).getFullname());
            return s;
        });
    }
}
