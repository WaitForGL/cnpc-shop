package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.dto.alphacoderecord.AlphaCodeRecordUpdateDTO;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestAlphaCodeRecord;
import com.cnpc.shop.standardcommodity.enums.AlphaCodeRecordStatusEnum;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestAlphaCodeRecordMapper;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestMapper;
import com.cnpc.shop.standardcommodity.query.alphacoderecord.AlphaCodeRecordQuery;
import com.cnpc.shop.standardcommodity.service.NeedsRequestAlphaCodeRecordService;
import com.cnpc.shop.standardcommodity.service.UserRoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * rpa系统A码查询记录表
 *
 * @author yangmingquan
 * @date 2025-06-25 16:51:15
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NeedsRequestAlphaCodeRecordServiceImpl extends ServiceImpl<NeedsRequestAlphaCodeRecordMapper, NeedsRequestAlphaCodeRecord> implements NeedsRequestAlphaCodeRecordService {
    @Value("${secretKey}")
    private String secretKey;
    private final NeedsRequestAlphaCodeRecordMapper needsRequestAlphaCodeRecordMapper;
    private final NeedsRequestMapper needsRequestMapper;
    private final UserRoleService userRoleService;

    /**
     * 校验用户权限
     *
     */
    public String userCheck() {
        List<String> roleCodes = userRoleService.getRoleCodes();
        //电商运营管理员
        if (roleCodes.contains(StandardCommodityConstant.ROLE_OPERATION_MANAGER)) {
            return null;
        }
        //电商运营专员(目前是除了运营管理员外的其他人员)
        else {
            return SecurityUtils.getUser().getUsername();
        }
    }


    @Override
    public Page<NeedsRequestAlphaCodeRecord> getRecordPage(Page<NeedsRequestAlphaCodeRecord> page, AlphaCodeRecordQuery query) {
        //设置创建人
        query.setCreatedBy(userCheck());
        //查询所有的A码查询记录
        return needsRequestAlphaCodeRecordMapper.getRecordPage(page, query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Boolean> updateAlphaCode(@RequestBody AlphaCodeRecordUpdateDTO dto) {
        if (!secretKey.equals(dto.getPassKey())) {
            throw new ValidateCodeException("无调用权限");
        }
        if (StringUtils.isBlank(dto.getPurchaseRecord())) {
            return R.failed("提报单号不能为空");
        }
        NeedsRequest current = needsRequestMapper.selectOne(Wrappers.lambdaQuery(NeedsRequest.class)
                .eq(NeedsRequest::getPurchaseRecord, dto.getPurchaseRecord())
                .last("limit 1")
        );
        if (null == current) {
            return R.failed("提报商品不存在！");
        }
        NeedsRequestAlphaCodeRecord needsRequestAlphaCodeRecord = baseMapper.selectById(dto.getId());
        if (null == needsRequestAlphaCodeRecord) {
            return R.failed("rpa查询记录不存在！");
        }

        //查询到A码 并且商品中的短描述和rpa查询中的相同
        if (AlphaCodeRecordStatusEnum.GRABBED_SUCCESS.getCode().equals(dto.getStatus()) && needsRequestAlphaCodeRecord.getProdInfoDescription().equals(current.getMdgShortDescription()) ) {
            NeedsRequest updateNeedsRequest = new NeedsRequest();
            updateNeedsRequest.setId(current.getId());
            updateNeedsRequest.setAlphaCode(dto.getAlphaCode());
            needsRequestMapper.updateById(updateNeedsRequest);
        }
        NeedsRequestAlphaCodeRecord update = new NeedsRequestAlphaCodeRecord();
        BeanUtil.copyProperties(dto, update);
        update.setPurchaseRecord(null);
        baseMapper.updateById(update);
        return R.ok(Boolean.TRUE);
    }
}
