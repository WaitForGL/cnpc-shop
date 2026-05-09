package com.cnpc.shop.standardcommodity.task;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.mdgcode.api.feign.RemoteAttributiveValueService;
import com.cnpc.shop.mdgcode.entity.AttributiveValue;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestMdgAttr;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestPendingMdgRecord;
import com.cnpc.shop.standardcommodity.enums.PendingMdgRecordStatusEnum;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestMapper;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestMdgAttrMapper;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestPendingMdgRecordMapper;
import com.cnpc.shop.standardcommodity.service.NeedsRequestMdgAttrService;
import com.cnpc.shop.standardcommodity.service.NeedsRequestPendingMdgRecordService;
import com.cnpc.shop.standardcommodity.service.NeedsRequestService;
import com.cnpc.shop.standardcommodity.vo.AttributiveValueMember;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant.MDG_OTHER_STATUS_INDICATORS;

/**
 * @author LXT
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class MdgAttrInitTaskService {
    private final NeedsRequestMapper needsRequestMapper;
    private final NeedsRequestService needsRequestService;
    private final NeedsRequestMdgAttrMapper needsRequestMdgAttrMapper;
    private final NeedsRequestMdgAttrService needsRequestMdgAttrService;
    private final NeedsRequestPendingMdgRecordMapper needsRequestPendingMdgRecordMapper;
    private final NeedsRequestPendingMdgRecordService needsRequestPendingMdgRecordService;
    private final RemoteAttributiveValueService remoteAttributiveValueService;

//    @SneakyThrows
//    @XxlJob("mdgAttrInit")
//    private void mdgAttrInit() {
//        XxlJobHelper.log("mdgAttrInit mdg特性值初始化开始");
//        List<NeedsRequestMdgAttr> attrs = new ArrayList<>();
//        List<NeedsRequest> allNeedRequests = needsRequestMapper.selectList(Wrappers.<NeedsRequest>lambdaQuery()
//        );
//        for (NeedsRequest needsRequest : allNeedRequests) {
//            if (ObjectUtil.isNotEmpty(needsRequest.getMdgCategoryAttributiveJson())) {
//                //JSON转对象
//                List<AttributiveValueMember> members = JSON.parseArray(needsRequest.getMdgCategoryAttributiveJson(), AttributiveValueMember.class);
//                //保留数据完整的json
//                members = members.stream().filter(member ->
//                        !(StringUtils.isBlank(member.getAttrCode()) || null == member.getAttrLevel() || StringUtils.isBlank(member.getAttrValue()))
//                ).collect(Collectors.toList());
//                for (AttributiveValueMember member : members) {
//                    NeedsRequestMdgAttr attr = new NeedsRequestMdgAttr();
//                    BeanUtil.copyProperties(member, attr);
//                    attr.setRevision(0);
//                    attr.setDelFlag(0);
//                    attr.setEnable(needsRequest.getId());
//                    attr.setNeedsRequestId(needsRequest.getId());
//                    attr.setCatCode(needsRequest.getMdgCatCode());
//                    attrs.add(attr);
//                }
//            }
//        }
//        if (!CollectionUtils.isEmpty(attrs)) {
//            needsRequestMdgAttrService.saveBatch(attrs);
//        }
//        XxlJobHelper.log("mdgAttrInit mdg特性值初始化完成.完成商品:{};完成特性值：{}", allNeedRequests.size(), attrs.size());
//    }
//
//    @SneakyThrows
//    @XxlJob("mdgAttrPendingInit")
//    private void mdgAttrPendingInit() {
//        XxlJobHelper.log("mdgAttrPendingInit mdg阈值申请记录表 初始化开始");
//        List<NeedsRequestMdgAttr> attrs = getPendingAttrs();
//        if (!CollectionUtils.isEmpty(attrs)) {
//            List<Long> requestIds = attrs.stream().map(NeedsRequestMdgAttr::getNeedsRequestId).collect(Collectors.toList());
//            List<NeedsRequest> needsRequests = needsRequestMapper.selectBatchIds(requestIds);
//            List<NeedsRequestPendingMdgRecord> records = needsRequestPendingMdgRecordService.getInsertPendingMdgRecordList(needsRequests, attrs, new ArrayList<>());
//            List<NeedsRequestPendingMdgRecord> insertRecords = new ArrayList<>();
//            for (NeedsRequestPendingMdgRecord record : records) {
//                if (ObjectUtils.isEmpty(record.getNeedsRequestId())) {
//                    log.error("needsRequestId为空的：" + record);
//                    XxlJobHelper.log("needsRequestId为空的：" + record);
//                } else {
//                    insertRecords.add(record);
//                }
//            }
//            needsRequestPendingMdgRecordService.saveBatch(insertRecords);
//        }
//        XxlJobHelper.log("mdgAttrPendingInit mdg阈值申请记录表 初始化完成.完成数量:{};", attrs.size());
//    }

    /**
     * 查询库中已有的全部待申请的数据（就是mdg属性有备注的提报商品）
     */
    @SneakyThrows
    @XxlJob("mdgAttrPending")
    private void mdgAttrPending() {
        XxlJobHelper.log("mdg特性值待定数据查询mdg库开始");
        List<NeedsRequestMdgAttr> updateAttrs = new ArrayList<>();
        List<NeedsRequestMdgAttr> updateOriginAttrs = new ArrayList<>();
        Set<Long> updateNeedsRequestIds = new HashSet<>();
        //查询所有待定的数据,且编辑备注的
        List<NeedsRequestMdgAttr> pendingAttrs = getPendingAttrs();
        if (!CollectionUtils.isEmpty(pendingAttrs)) {
            //汇总特性
            Set<String> attrCodeSet = pendingAttrs.stream().map(NeedsRequestMdgAttr::getAttrCode).collect(Collectors.toSet());
            //特性所需的特性值列表
            Map<String, List<AttributiveValue>> attrCodeMap = remoteAttributiveValueService.
                    getAttrValueMapRemote(new ArrayList<>(attrCodeSet), SecurityConstants.FROM_IN).getData();
            //拿到所有的特性值列表进行比对
            if (!CollectionUtils.isEmpty(attrCodeMap)) {
                //遍历待定的数据
                for (NeedsRequestMdgAttr attr : pendingAttrs) {
                    String attrCode = attr.getAttrCode();
                    String mdgOperationRemark = attr.getMdgOperationRemark();
                    List<AttributiveValue> attrValues = attrCodeMap.get(attrCode);
                    if (StringUtils.isBlank(mdgOperationRemark) || attrValues == null) {
                        continue;
                    }
                    //遍历查询到的特性值
                    for (AttributiveValue attrValue : attrValues) {
                        if (mdgOperationRemark.equals(attrValue.getAttrValueDescriptionZh())) {
                            NeedsRequestMdgAttr updateAttr = new NeedsRequestMdgAttr();
                            updateAttr.setId(attr.getId());
                            updateAttr.setAttrValue(attrValue.getAttrValue());
                            updateAttr.setAttrValueDescriptionZh(attrValue.getAttrValueDescriptionZh());
                            updateAttr.setAttrValueDescriptionEn(attrValue.getAttrValueDescriptionEn());
                            //保存待更新数据
                            updateAttrs.add(updateAttr);
                            //保存待更新数据的源数据
                            updateOriginAttrs.add(attr);
                            updateNeedsRequestIds.add(attr.getNeedsRequestId());
                        }

                    }
                }
            }
        }

        if (!CollectionUtils.isEmpty(updateAttrs)) {
            //更新 tb_needs_request_pending_mdg_record 表
            updatePendingMdgRecord(updateOriginAttrs);
            XxlJobHelper.log("更新 tb_needs_request_pending_mdg_record 表结束");
            //更新 tb_needs_request_mdg_attr 表
            needsRequestMdgAttrService.updateBatchById(updateAttrs);
            XxlJobHelper.log("更新 tb_needs_request_mdg_attr 表结束");
            //更新 tb_needs_request 表
            updateNeedRequestJson(updateNeedsRequestIds);
            XxlJobHelper.log("更新 tb_needs_request 表结束");
        }

        XxlJobHelper.log("mdg特性值待定数据查询mdg库结束");
    }

    /**
     * 查询所有待定的数据,且编辑备注的
     */
    public List<NeedsRequestMdgAttr> getPendingAttrs() {
        return needsRequestMdgAttrMapper.selectList(Wrappers.<NeedsRequestMdgAttr>lambdaQuery()
                //待定的数据
                .like(NeedsRequestMdgAttr::getAttrValue, MDG_OTHER_STATUS_INDICATORS)
                //未停用的
                .gt(NeedsRequestMdgAttr::getEnable, 0)
                //不等于null
                .isNotNull(NeedsRequestMdgAttr::getMdgOperationRemark)
                //不等于空字符
                .ne(NeedsRequestMdgAttr::getMdgOperationRemark, "")
        );
    }

    /**
     * 更新流水记录表
     *
     * @param updateAttrs
     */
    public void updatePendingMdgRecord(List<NeedsRequestMdgAttr> updateAttrs) {
        LambdaQueryWrapper<NeedsRequestPendingMdgRecord> queryWrapper = Wrappers.<NeedsRequestPendingMdgRecord>lambdaQuery()
                .select(NeedsRequestPendingMdgRecord::getId);
        for (NeedsRequestMdgAttr attr : updateAttrs) {
            queryWrapper.or(wrapper -> {
                wrapper.eq(NeedsRequestPendingMdgRecord::getNeedsRequestId, attr.getNeedsRequestId())
                        .eq(NeedsRequestPendingMdgRecord::getAttrCode, attr.getAttrCode())
                        .eq(NeedsRequestPendingMdgRecord::getAttrValueDescriptionZh, attr.getMdgOperationRemark());
            });
        }
        List<NeedsRequestPendingMdgRecord> list = needsRequestPendingMdgRecordMapper.selectList(queryWrapper);
        if (!CollectionUtils.isEmpty(list)) {
            needsRequestPendingMdgRecordMapper.update(null, Wrappers.<NeedsRequestPendingMdgRecord>lambdaUpdate()
                    .set(NeedsRequestPendingMdgRecord::getApplyStatus, PendingMdgRecordStatusEnum.PASSED.getCode())
                    .set(NeedsRequestPendingMdgRecord::getRemark, "自动通过")
                    .in(NeedsRequestPendingMdgRecord::getId, list.stream().map(NeedsRequestPendingMdgRecord::getId).collect(Collectors.toList()))
            );
        }


    }

    /**
     * 更新提报表MdgJson字段
     *
     * @param updateNeedsRequestIds
     */
    public void updateNeedRequestJson(Set<Long> updateNeedsRequestIds) {
        List<NeedsRequestMdgAttr> currentAttrs = needsRequestMdgAttrService.list(Wrappers.<NeedsRequestMdgAttr>lambdaQuery()
                .in(NeedsRequestMdgAttr::getNeedsRequestId, updateNeedsRequestIds)
        );
        Map<Long, List<NeedsRequestMdgAttr>> currentAttrMap = currentAttrs.stream().collect(Collectors.groupingBy(NeedsRequestMdgAttr::getNeedsRequestId));

        List<NeedsRequest> updateMdgNeedRequests = new ArrayList<>();
        for (Long requestId : updateNeedsRequestIds) {
            List<NeedsRequestMdgAttr> mdgAttrList = currentAttrMap.get(requestId);
            if (null == mdgAttrList) {
                continue;
            }

            NeedsRequest updateRequest = new NeedsRequest();
            updateRequest.setId(requestId);
            updateRequest.setMdgCategoryAttributiveJson(JSON.toJSONString(mdgAttrList));
            updateMdgNeedRequests.add(updateRequest);
        }
        needsRequestService.updateBatchById(updateMdgNeedRequests,500);
    }


    /**
     * 更新有【待定特性值】的提报json信息
     */
    @SneakyThrows
    @XxlJob("mdgAttrMdgJsonUpdate")
    private void mdgAttrMdgJsonUpdate() {
        XxlJobHelper.log("更新有【待定特性值】的提报json信息开始");
        List<NeedsRequest> updateList = new ArrayList<>();
        //查询所有待定的数据,且编辑备注的
        List<NeedsRequest> list = needsRequestMapper.selectList(Wrappers.<NeedsRequest>lambdaQuery()
                .like(NeedsRequest::getMdgCategoryAttributiveJson, MDG_OTHER_STATUS_INDICATORS)
        );
        if (!CollectionUtils.isEmpty(list)) {
            List<NeedsRequestMdgAttr> attrList = needsRequestMdgAttrMapper.selectList(Wrappers.<NeedsRequestMdgAttr>lambdaQuery()
                    .in(NeedsRequestMdgAttr::getNeedsRequestId, list.stream().map(NeedsRequest::getId).collect(Collectors.toList()))
            );
            //对提报数据进行分组
            Map<Long, List<NeedsRequestMdgAttr>> attrMap = attrList.stream().collect(Collectors.groupingBy(NeedsRequestMdgAttr::getNeedsRequestId));
            Set<Long> noUpdateList = attrList.stream().filter(attr -> attr.getAttrValue().contains(MDG_OTHER_STATUS_INDICATORS)).map(NeedsRequestMdgAttr::getNeedsRequestId)
                    .collect(Collectors.toSet());
            list.forEach(needsRequest -> {
                if (noUpdateList.contains(needsRequest.getId())) {
                    return;
                }
                List<NeedsRequestMdgAttr> attrs = attrMap.get(needsRequest.getId());
                if (null != attrs && !attrs.isEmpty()) {
                    attrs.sort(Comparator.comparing(NeedsRequestMdgAttr::getAttrLevel));

                    NeedsRequest updateRequest = new NeedsRequest();
                    updateRequest.setId(needsRequest.getId());
                    updateRequest.setMdgCategoryAttributiveJson(JSON.toJSONString(attrs));
                    updateList.add(updateRequest);

                }
            });
        }
        needsRequestService.updateBatchById(updateList, 500);
        XxlJobHelper.log("更新有【待定特性值】的提报json信息结束");
    }


}
