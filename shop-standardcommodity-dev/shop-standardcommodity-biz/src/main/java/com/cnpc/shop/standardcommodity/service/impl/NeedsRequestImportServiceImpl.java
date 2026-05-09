package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.cnpc.shop.admin.api.feign.RemoteDeptService;
import com.cnpc.shop.admin.api.feign.RemoteRoleService;
import com.cnpc.shop.common.core.constant.CommonConstants;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.mdgcode.api.feign.RemoteCategoryService;
import com.cnpc.shop.mdgcode.entity.Category;
import com.cnpc.shop.mdgcode.query.CategoryRemoteQuery;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.dto.needsrequestimport.ImportNeedsRequestAdd;
import com.cnpc.shop.standardcommodity.dto.needsrequestimport.ImportNeedsRequestAddResult;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.enums.SubmissionTypeEnum;
import com.cnpc.shop.standardcommodity.enums.WhetherEnum;
import com.cnpc.shop.standardcommodity.listener.ExcelBatchReadPlusListener;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestMapper;
import com.cnpc.shop.standardcommodity.service.DictService;
import com.cnpc.shop.standardcommodity.service.NeedsRequestImportService;
import com.cnpc.shop.standardcommodity.service.NeedsRequestService;
import com.cnpc.shop.standardcommodity.util.FillRequestDTOUtil;
import com.cnpc.shop.standardcommodity.util.MdgUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 采购申请表
 *
 * @author yangmingquan
 * @date 2024-11-15 10:22:23
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NeedsRequestImportServiceImpl implements NeedsRequestImportService {
    private final NeedsRequestService needsRequestService;
    private final NeedsRequestMapper needsRequestMapper;
    private final DictService dictService;
    private final RemoteRoleService remoteRoleService;
    private final RemoteDeptService remoteDeptService;
    private final RemoteCategoryService remoteCategoryService;

    @Override
    public ImportNeedsRequestAddResult importNoGoodsProduct(MultipartFile upload, String fileName) throws Exception {

        //获取项目信息
        List<ImportNeedsRequestAdd> successlist = new ArrayList<>();

        ExcelBatchReadPlusListener<ImportNeedsRequestAdd> readListener = new ExcelBatchReadPlusListener<>(successlist::addAll);
        try (InputStream inputStream = upload.getInputStream()) {
            EasyExcelFactory.read(inputStream, ImportNeedsRequestAdd.class, readListener).sheet().doRead();
        } catch (Exception e) {
            log.info(e.getMessage(), e);
            throw e;
        }
        //校验失败记录
        List<ImportNeedsRequestAdd> failList = readListener.getErrorDataList();
        return processData(successlist, failList);
    }

    /**
     * 处理数据
     *
     * @param successlist
     * @param failList
     * @return
     * @throws Exception
     */
    public ImportNeedsRequestAddResult processData(List<ImportNeedsRequestAdd> successlist, List<ImportNeedsRequestAdd> failList) {
        //导入结果
        ImportNeedsRequestAddResult importResult = new ImportNeedsRequestAddResult();
        //设置部门全路径
        R<String> deptResult = remoteDeptService.getDeptFullPath(SecurityUtils.getUser().getDeptId(), SecurityConstants.FROM_IN);
        if (CommonConstants.FAIL.equals(deptResult.getCode())) {
            throw new ValidateCodeException("部门数据有问题，请联系技术人员!");
        }
        List<NeedsRequest> addList = new ArrayList<>();
        //mdm信息
        Map<String, String> mdgFullMap = new HashMap<>();
        Map<String, Category> mdgMap = new HashMap<>();
        Set<String> mdgSet = successlist.stream().map(ImportNeedsRequestAdd::getMdgCatCode).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        if (!mdgSet.isEmpty()) {
            mdgFullMap = remoteCategoryService.getManyCompleteDescription(mdgSet, SecurityConstants.FROM_IN).getData();
            CategoryRemoteQuery query = new CategoryRemoteQuery();
            query.setCatCodes(new ArrayList<>(mdgSet));
            mdgMap = remoteCategoryService.getCategoryMapRemote(query, SecurityConstants.FROM_IN).getData();
        }
        //获取dict数据
        Map<String, String> dictMap = dictService.getDictMap(StandardCommodityConstant.DICT_PROD_INFO_GOODS_TYPE);
        Map<String, String> platformDictMap = dictService.getDictLabelMap(StandardCommodityConstant.DICT_REFERENCE_GOODS_PLATFORM);
        //组装数据
        for (ImportNeedsRequestAdd importNeedsRequestAdd : successlist) {
            Category mdgCategory = mdgMap.get(importNeedsRequestAdd.getMdgCatCode());
            //判断是否可以新增
            boolean canAdd = canAdd(mdgCategory, importNeedsRequestAdd, failList, dictMap);
            if (!canAdd) {
                continue;
            }
            NeedsRequest add = new NeedsRequest();
            FillRequestDTOUtil.convertNullToEmptyString(importNeedsRequestAdd);
            BeanUtil.copyProperties(importNeedsRequestAdd, add);
            add.setId(null);
            //采购信息表补充字段【提报人全名、无商品提报、提报部门、提报人联系方式、mdm编码、mdg mdm信息、mdg大类信息、商品来源】
            add.setCreateUserFullName(SecurityUtils.getUser().getFullname());
            add.setSubmissionType(SubmissionTypeEnum.NO_GOODS_SUBMISSION.getCode());
            add.setCreateUserDeptName(deptResult.getData());
            add.setCreateUserPhone(SecurityUtils.getUser().getPhone());
            add.setMdgInfo(StringUtils.isNotBlank(add.getMdgCatCode()) ? mdgFullMap.get(add.getMdgCatCode()) : null);
            add.setMdgCatCodeTop(MdgUtils.getFirstCode(add.getMdgInfo()));
            add.setProdInfoBarCode("");
            add.setMdgUnit(mdgCategory.getUnit());
            add.setMdgCategoryId(Long.parseLong(mdgCategory.getId()));
            add.setReferenceGoodsPlatform(platformDictMap.get(importNeedsRequestAdd.getReferenceGoodsPlatform()));
            add.setWhetherMarketGenerality(WhetherEnum.getCodeByDesc(importNeedsRequestAdd.getWhetherMarketGenerality()));
            add.setWhetherViolateTenderBan(WhetherEnum.getCodeByDesc(importNeedsRequestAdd.getWhetherViolateTenderBan()));
            addList.add(add);
        }
//        int size = 1000;
//        for (int i = 0; i <= addList.size() / size; i++) {
//            List<NeedsRequest> subList = addList.subList(i * size, Math.min((i + 1) * size, addList.size()));
//            if (!subList.isEmpty()) {
//                needsRequestService.saveBatch(subList);
//            }
//        }
        if (!failList.isEmpty()) {
            importResult.setFailSize(failList.size());
            importResult.setErrorList(failList);
            importResult.setSuccessSize(0);
        } else if (!addList.isEmpty()) {
            needsRequestService.saveBatch(addList);
            importResult.setFailSize(0);
            importResult.setSuccessSize(addList.size());
        }
        return importResult;
    }


    public boolean canAdd(Category mdgCategory, ImportNeedsRequestAdd importNeedsRequestAdd, List<ImportNeedsRequestAdd> failList, Map<String, String> dictMap) {
        boolean canAdd = true;
        String errMsg = "";
        if (!dictMap.containsValue(importNeedsRequestAdd.getProdInfoGoodsType())) {
            errMsg = "物资分类有误，请参考模板！";
            canAdd = false;
        }
        if (mdgCategory == null) {
            errMsg = "分类编码有误！";
            canAdd = false;
        }
//        else if (!importNeedsRequestAdd.getProdInfoGoodsType().equals(mdmCategory.getMaterialClassification())) {
//            errMsg = "物资分类与分类编码不匹配！";
//            canAdd = false;
//        }
        else if (!mdgCategory.getCatName().equals(importNeedsRequestAdd.getMdgCatName())) {
            errMsg = "分类名称有误！";
            canAdd = false;
        }
        if (!canAdd) {
            importNeedsRequestAdd.setErrorMsg(errMsg);
            failList.add(importNeedsRequestAdd);
        }
        return canAdd;
    }

}
