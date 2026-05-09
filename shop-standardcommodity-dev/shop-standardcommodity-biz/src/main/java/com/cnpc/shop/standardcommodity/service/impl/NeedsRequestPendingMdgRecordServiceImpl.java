package com.cnpc.shop.standardcommodity.service.impl;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.common.FileUtils;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestMdgAttr;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestPendingMdgRecord;
import com.cnpc.shop.standardcommodity.enums.PendingMdgRecordStatusEnum;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestMdgAttrMapper;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestPendingMdgRecordMapper;
import com.cnpc.shop.standardcommodity.query.pendingmdgrecord.NeedsRequestPendingMdgRecordListQuery;
import com.cnpc.shop.standardcommodity.service.NeedsRequestPendingMdgRecordService;
import com.cnpc.shop.standardcommodity.service.UserRoleService;
import com.cnpc.shop.standardcommodity.vo.pendingmdgrecord.NeedsRequestPendingMdgRecordExportVO;
import com.cnpc.shop.standardcommodity.vo.pendingmdgrecord.NeedsRequestPendingMdgRecordListVO;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant.MDG_OTHER_STATUS_INDICATORS;

/**
 * 商品mdg特性值待申请记录表
 *
 * @author yangmingquan
 * @date 2025-06-30 15:45:42
 */
@Service
@AllArgsConstructor
public class NeedsRequestPendingMdgRecordServiceImpl extends ServiceImpl<NeedsRequestPendingMdgRecordMapper, NeedsRequestPendingMdgRecord> implements NeedsRequestPendingMdgRecordService {
    private final UserRoleService userRoleService;
    private final NeedsRequestMdgAttrMapper needsRequestMdgAttrMapper;

    /**
     * 校验用户权限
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
    public Page<NeedsRequestPendingMdgRecordListVO> getPage(Page<NeedsRequestPendingMdgRecordListVO> page, NeedsRequestPendingMdgRecordListQuery query) {
        query.setCreatedBy(userCheck());
        page = baseMapper.getPage(page, query);
        return page;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addBatchByRequest(List<NeedsRequest> needsRequests) {
        try {
            List<Long> needRequestIds = needsRequests.stream().map(NeedsRequest::getId).collect(Collectors.toList());
            //1.查待定特性
            List<NeedsRequestMdgAttr> attrs = needsRequestMdgAttrMapper.selectList(Wrappers.<NeedsRequestMdgAttr>lambdaQuery()
                    .in(NeedsRequestMdgAttr::getNeedsRequestId, needRequestIds)
                    .like(NeedsRequestMdgAttr::getAttrValue, MDG_OTHER_STATUS_INDICATORS)
            );
            //待定特性为空，直接结束方法
            if (attrs.isEmpty()) {
                return;
            }
            //2.按提报单号查询所有的流水
            List<NeedsRequestPendingMdgRecord> records = baseMapper.selectList(Wrappers.<NeedsRequestPendingMdgRecord>lambdaQuery()
                    .in(NeedsRequestPendingMdgRecord::getNeedsRequestId, needRequestIds)
            );

            List<NeedsRequestPendingMdgRecord> inserts = getInsertPendingMdgRecordList(needsRequests,attrs,records);
            // 在保存前先将历史数据删去
            if (ObjectUtil.isNotEmpty(needRequestIds)) {
                baseMapper.physicalDelete(needRequestIds);
            }
            saveOrUpdateBatch(inserts);
        }catch (Exception e) {
            log.error("mdg待申请阈值 新增失败，报错信息如下",e);
        }

    }

    /**
     * 生成mdg待申请阈值记录
     * @param needsRequests
     * @param attrs
     * @param records
     * @return
     */
    @Override
    public List<NeedsRequestPendingMdgRecord> getInsertPendingMdgRecordList(List<NeedsRequest> needsRequests, List<NeedsRequestMdgAttr> attrs,
                                                                            List<NeedsRequestPendingMdgRecord> records) {
        List<NeedsRequestPendingMdgRecord> inserts = new ArrayList<>();
        //待定特性按提报Id分组
        Map<Long, List<NeedsRequestMdgAttr>> attrMap = attrs.stream().collect(Collectors.groupingBy(NeedsRequestMdgAttr::getNeedsRequestId));
        Map<Long, List<NeedsRequestPendingMdgRecord>> currentRecordMap = records.stream().collect(Collectors.groupingBy(NeedsRequestPendingMdgRecord::getNeedsRequestId));
        //3.遍历提报
        for (NeedsRequest needsRequest : needsRequests) {
            String mdgInfo = needsRequest.getMdgInfo();
            List<NeedsRequestMdgAttr> simpleAttrList = attrMap.get(needsRequest.getId());
            //mdginfo为空，待定列表为空。不处理相应提报
            if (StringUtils.isBlank(mdgInfo) || simpleAttrList == null) {
                continue;
            }
            //处理数据库中存在的待定特性值记录
            List<NeedsRequestPendingMdgRecord> simpleRecordList = currentRecordMap.get(needsRequest.getId());
            if (simpleRecordList == null) {
                simpleRecordList = new ArrayList<>();
            }
            Map<String, Long> simpleRecordMap = simpleRecordList.stream().collect(Collectors.toMap(NeedsRequestPendingMdgRecord::getAttrCode, NeedsRequestPendingMdgRecord::getId,
                    (existing, replacement) -> existing));
            NeedsRequestPendingMdgRecord baseInsert = new NeedsRequestPendingMdgRecord();
            String[] arr = mdgInfo.split("-(?=A\\d+)");
            if (arr.length >= 4) {
                setTop(baseInsert, arr[0]);
                setMiddle(baseInsert, arr[1]);
                setSubClass(baseInsert, arr[2]);
                baseInsert.setCatCode(needsRequest.getMdgCatCode());
                baseInsert.setCatName(needsRequest.getMdgCatName());
                baseInsert.setNeedsRequestId(needsRequest.getId());
                baseInsert.setPurchaseRecord(needsRequest.getPurchaseRecord());
                baseInsert.setApplyStatus("0");
                for (NeedsRequestMdgAttr attr : simpleAttrList) {
                    //mdg 特性值为空时，不加入流水记录表
                    if (StringUtils.isBlank(attr.getMdgOperationRemark())) {
                        continue;
                    }
                    NeedsRequestPendingMdgRecord clonedRecord = ObjectUtil.cloneByStream(baseInsert);
                    clonedRecord.setId(simpleRecordMap.get(attr.getAttrCode()));
                    clonedRecord.setAttrCode(attr.getAttrCode());
                    clonedRecord.setAttrName(attr.getAttrName());
                    clonedRecord.setAttrValueDescriptionZh(attr.getMdgOperationRemark());
                    clonedRecord.setAttrLevel(attr.getAttrLevel());
                    inserts.add(clonedRecord);
                }
            }
        }
        return inserts;
    }


    public void setTop(NeedsRequestPendingMdgRecord insert, String codeAndName) {
        String[] codeAndNameArr = getCodeName(codeAndName);
        insert.setTopCatCode(codeAndNameArr[0]);
        insert.setTopCatName(codeAndNameArr[1]);
    }

    public void setMiddle(NeedsRequestPendingMdgRecord insert, String codeAndName) {
        String[] codeAndNameArr = getCodeName(codeAndName);
        insert.setMiddleCatCode(codeAndNameArr[0]);
        insert.setMiddleCatName(codeAndNameArr[1]);
    }

    public void setSubClass(NeedsRequestPendingMdgRecord insert, String codeAndName) {
        String[] codeAndNameArr = getCodeName(codeAndName);
        insert.setSubclassCatCode(codeAndNameArr[0]);
        insert.setSubclassCatName(codeAndNameArr[1]);
    }


    public static String[] getCodeName(String codeAndName) {
        String[] codeAndNameArr = new String[]{"", ""};
        // 使用正则表达式查找最后一个数字
        Pattern pattern = Pattern.compile("\\d");
        Matcher matcher = pattern.matcher(codeAndName);

        int lastDigitIndex = -1;
        while (matcher.find()) {
            lastDigitIndex = matcher.start();
        }
        if (lastDigitIndex != -1) {
            // 切分字符串
            String part1 = codeAndName.substring(0, lastDigitIndex + 1);
            String part2 = codeAndName.substring(lastDigitIndex + 1);
            codeAndNameArr = new String[]{part1, part2};
        }
        return codeAndNameArr;
    }

    @Override
    public void exprot(HttpServletRequest req, HttpServletResponse resp, NeedsRequestPendingMdgRecordListQuery query) throws IOException {
        query.setCreatedBy(userCheck());
        List<NeedsRequestPendingMdgRecordListVO> list = baseMapper.export(query);
        List<NeedsRequestPendingMdgRecordExportVO> exportList = new ArrayList<>();
        if (!list.isEmpty()) {
            list.forEach(recordListVO -> {
                NeedsRequestPendingMdgRecordExportVO exportVO = new NeedsRequestPendingMdgRecordExportVO();
                BeanUtil.copyProperties(recordListVO, exportVO);
                exportVO.setApplyStatus(PendingMdgRecordStatusEnum.getDesByCode(exportVO.getApplyStatus()));
                exportList.add(exportVO);
            });
        }
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resp, "特性阈值申请" + ".xlsx");
        //导出到excel
        Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("特性阈值申请", "数据"),
                NeedsRequestPendingMdgRecordExportVO.class, exportList);
        //写入信息
        workbook.write(outputStream);
    }
}
