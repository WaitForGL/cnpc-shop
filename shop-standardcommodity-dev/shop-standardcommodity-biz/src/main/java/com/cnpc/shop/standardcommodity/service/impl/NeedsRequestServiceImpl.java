package com.cnpc.shop.standardcommodity.service.impl;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.constant.DeptConstant;
import com.cnpc.shop.admin.api.entity.SysDept;
import com.cnpc.shop.admin.api.feign.RemoteDeptService;
import com.cnpc.shop.admin.api.feign.RemoteRoleService;
import com.cnpc.shop.common.core.constant.CommonConstants;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.mdgcode.api.feign.RemoteAlphaCodeService;
import com.cnpc.shop.mdgcode.api.feign.RemoteCategoryService;
import com.cnpc.shop.mdgcode.api.feign.RemoteMdmCategoryService;
import com.cnpc.shop.mdgcode.entity.AlphaCodeLibrary;
import com.cnpc.shop.mdgcode.entity.Attributive;
import com.cnpc.shop.mdgcode.entity.AttributiveValue;
import com.cnpc.shop.mdgcode.vo.CategoryVO;
import com.cnpc.shop.standardcommodity.common.FileUtils;
import com.cnpc.shop.standardcommodity.constant.MqConstant;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.dto.CategoryNeedsRequestDTO;
import com.cnpc.shop.standardcommodity.dto.needsrequest.*;
import com.cnpc.shop.standardcommodity.entity.*;
import com.cnpc.shop.standardcommodity.entity.es.CnpcMdmProduct;
import com.cnpc.shop.standardcommodity.enums.*;
import com.cnpc.shop.standardcommodity.mapper.*;
import com.cnpc.shop.standardcommodity.mapper.es.EsCnpcMdmProductMapper;
import com.cnpc.shop.standardcommodity.query.CategoryNeedsRequestQuery;
import com.cnpc.shop.standardcommodity.query.MdgCategoryExportQuery;
import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import com.cnpc.shop.standardcommodity.service.*;
import com.cnpc.shop.standardcommodity.util.*;
import com.cnpc.shop.standardcommodity.vo.AttributiveValueMember;
import com.cnpc.shop.standardcommodity.vo.EvaluationReviewRecordVO;
import com.cnpc.shop.standardcommodity.vo.ProductInMdmInfoVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.*;
import com.cnpc.shop.standardcommodity.vo.needsrequestlog.RequestEditInfoVO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.dromara.easyes.core.kernel.EsWrappers;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant.MDG_OTHER_STATUS_INDICATORS;

/**
 * 采购申请表
 *
 * @author yangmingquan
 * @date 2024-11-15 10:22:23
 */
@Service
@RequiredArgsConstructor
public class NeedsRequestServiceImpl extends ServiceImpl<NeedsRequestMapper, NeedsRequest> implements NeedsRequestService {
    private final RemoteRoleService remoteRoleService;

    private final OperationAuditMapper operationAuditMapper;

    private final NeedsRequestThirdProductMapper needsRequestThirdProductMapper;

    private final ProcessAuditRecordMapper processAuditRecordMapper;

    private final NeedsRequestSummaryConfigMapper needsRequestSummaryConfigMapper;

    private final ProcessAuditRecordService processAuditRecordService;

    private final CnpcProductService cnpcProductService;

    private final RemoteDeptService remoteDeptService;

    private final RemoteCategoryService remoteCategoryService;

    private final RemoteMdmCategoryService remoteMdmCategoryService;

    private final NeedsRequestMapper needsRequestMapper;

    private final NeedsRequestEditLogService needsRequestEditLogService;

    private final NeedsRequestMergeMapper needsRequestMergeMapper;

    private final AuditReferencePriceMapper auditReferencePriceMapper;
    private final PricingFormulaTemplateService pricingFormulaTemplateService;
    private final RegulationsDivisionConfigMapper regulationsDivisionConfigMapper;
    private final RemoteAlphaCodeService remoteAlphaCodeService;
    private final NeedsRequestMdgAttrMapper needsRequestMdgAttrMapper;
    private final NeedsRequestAlphaCodeRecordMapper needsRequestAlphaCodeRecordMapper;
    private final RabbitTemplate rabbitTemplate;
    private final UserRoleService userRoleService;
    private final NeedsRequestPendingMdgRecordService needsRequestPendingMdgRecordService;
    private final CategoryReviewTeamMdgCatMapper categoryReviewTeamMdgCatMapper;
    private final ReferencePriceEditLogMapper referencePriceEditLogMapper;
    private final RegulationsDivisionPreConfigMapper regulationsDivisionPreConfigMapper;
    private final RegulationsDivisionPreConfigService regulationsDivisionPreConfigService;
    private final EsCnpcMdmProductMapper esCnpcMdmProductMapper;


    @Override
    public IPage getNeedsRequestPage(Page<NeedsRequestListVO> page, NeedsRequestQueryDTO query) {
        Page<NeedsRequestListVO> needsRequestPage = getNeedsRequest(page, query);
        List<Long> preIds = needsRequestPage.getRecords().stream().map(NeedsRequestListVO::getId).collect(Collectors.toList());
        Map<Long, NeedsRequestThirdProduct> map = new HashMap<>();
        if (!preIds.isEmpty()) {
            List<NeedsRequestThirdProduct> products = needsRequestThirdProductMapper.selectList(Wrappers.<NeedsRequestThirdProduct>lambdaQuery()
                    .in(NeedsRequestThirdProduct::getNeedsRequestId, preIds));
            if (!products.isEmpty()) {
                map = products.stream().collect(Collectors.toMap(NeedsRequestThirdProduct::getNeedsRequestId, Function.identity()));
            }
        }
        Map<Long, NeedsRequestThirdProduct> productMap = map;
        //处理
        return needsRequestPage.convert(e -> {
            if (productMap.get(e.getId()) != null) {//设置商品属性
                NeedsRequestThirdProductListVO productListVO = new NeedsRequestThirdProductListVO();
                BeanUtil.copyProperties(productMap.get(e.getId()), productListVO);
                e.setNeedsRequestThirdProductListVO(productListVO);
            }
            return e;
        });
    }

    public Page<NeedsRequestListVO> getNeedsRequest(Page<NeedsRequestListVO> page, NeedsRequestQueryDTO query) {
        if (ObjectUtil.isNull(query.getDeptId())) {
            //设置部门id
            query.setDeptId(SecurityUtils.getUser().getDeptId());
        }
        query.setCreatedBy(SecurityUtils.getUser().getUsername());
        String[] status;
        switch (query.getPageType()) {
            case "0":
                // 未提交(电商采购专员未提交)
                query.setStatus(NeedRequestAuditEnum.STATE_UNCOMMITTED.getCode());
                break;
            case "1":
                // 已提交
                status = new String[]{NeedRequestAuditEnum.STATE_PENDING.getCode(), NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode(),
                        NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_UN_PASS.getCode(),

                        NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS.getCode(),
                        NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode(), NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(),

                        NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getCode(), NeedRequestAuditEnum.HEADQUARTERS_STATE_REVIEW_FAILED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_PASS.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode(),

                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode(),
                };
                query.setEqStatuses(Arrays.asList(status));
                break;
            case "2":
                // 2已通过(电商运营专员通过)
                query.setStatus(NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode());
                break;
            case "3":
                // 3未通过(电商采购管理员驳回、电商运营专员拒绝、电商运营专员驳回)
                status = new String[]{
                        NeedRequestAuditEnum.ENTERPRISE_STATE_LEVEL_REJECT.getCode(), NeedRequestAuditEnum.ENTERPRISE_STATE_PRE_LEVEL_RETURN.getCode(),
                        NeedRequestAuditEnum.ENTERPRISE_STATE_REJECT.getCode(),

                        NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_RETURN.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_REJECT.getCode(),
                        NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_RETURN.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_REJECT.getCode(),

                        NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REJECT.getCode(),
                        NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK_PRE.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode(),

                        NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode(),

                        NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_FAILED.getCode(),
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode(), NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode()
                };
                query.setEqStatuses(Arrays.asList(status));
                break;
            case "-2":
                // 已取消(电商采购专员已取消)
                query.setStatus(NeedRequestAuditEnum.STATE_CANCELLED.getCode());
                break;
            default:
                throw new ValidateCodeException("分页类型参数不能为空！");
        }
        //查询商品信息
        return baseMapper.getUnGroupPage(page, query);
    }

    @Override
    public NeedsRequestVO getNeedsRequestById(Long id) {
        NeedsRequest current = this.getById(id);
        if (current == null) {
            return null;
        }
        NeedsRequestVO requestVO = new NeedsRequestVO();
        BeanUtil.copyProperties(current, requestVO);
        //补充审核记录
        getAuditRecordInfo(requestVO);
        //扩展表，补充导出批次号
        OperationAudit operationAudit = operationAuditMapper.selectOne(Wrappers.<OperationAudit>lambdaQuery()
                .eq(OperationAudit::getNeedsRequestId, id).last("limit 1"));
        if (operationAudit != null) {
            //运营人员备注
            requestVO.setOperationRemark(operationAudit.getOperationRemark());
        }
        //展示特征属性列表
        List<NeedsRequestMdgAttr> attrs = needsRequestMdgAttrMapper.selectList(Wrappers.<NeedsRequestMdgAttr>lambdaQuery()
                .eq(NeedsRequestMdgAttr::getNeedsRequestId, id)
                .orderByAsc(NeedsRequestMdgAttr::getAttrLevel)
        );
        requestVO.setMdgAttributiveValueMemberList(attrs);
        //参考价格列表
        List<AuditReferencePrice> auditReferencePrices = auditReferencePriceMapper.selectList(Wrappers.<AuditReferencePrice>lambdaQuery()
                .eq(AuditReferencePrice::getNeedRequestId, id)
                .orderByAsc(AuditReferencePrice::getSort)
        );
        requestVO.setAuditReferencePrices(auditReferencePrices);
        return requestVO;
    }


    public void getAuditRecordInfo(NeedsRequestVO requestVO) {
        //查询审核记录
        String[] codeArr = new String[]{NeedRequestAuditEnum.STATE_UNCOMMITTED.getCode(), NeedRequestAuditEnum.STATE_PENDING.getCode(), NeedRequestAuditEnum.STATE_CANCELLED.getCode()};
        LambdaQueryWrapper<ProcessAuditRecord> queryWrapper = Wrappers.<ProcessAuditRecord>lambdaQuery()
                .eq(ProcessAuditRecord::getBusinessId, requestVO.getId())
                .notIn(ProcessAuditRecord::getAuditStatus, Arrays.asList(codeArr));
        List<ProcessAuditRecord> list = processAuditRecordMapper.selectList(queryWrapper);
        if (!list.isEmpty()) {
            //查询所有部门
            List<Integer> deptIdList = list.stream().map(ProcessAuditRecord::getDeptId).filter(Objects::nonNull).collect(Collectors.toList());
            if (!deptIdList.isEmpty()) {
                Map<Integer, String> topDeptMap = remoteDeptService.selectTopDeptName(deptIdList, SecurityConstants.FROM_IN).getData();
                list.forEach(record -> {
                    record.setAuditCompanyName(topDeptMap.get(record.getDeptId()));
                });
            }
        }
        requestVO.setProcessAuditRecords(list);
    }

    @Override
    public void getAuditRecordInfo(List<NeedsRequestListVO> list) {
        //查询审核记录
        if (!list.isEmpty()) {
            //查询所有部门
            List<Integer> deptIdList = list.stream().map(NeedsRequestListVO::getRecordAuditDeptId).filter(Objects::nonNull).collect(Collectors.toList());
            if (!deptIdList.isEmpty()) {
                Map<Integer, String> topDeptMap = remoteDeptService.selectTopDeptName(deptIdList, SecurityConstants.FROM_IN).getData();
                list.forEach(needsRequestListVO -> {
                    needsRequestListVO.setAuditCompanyName(topDeptMap.get(needsRequestListVO.getRecordAuditDeptId()));
                });
            }
        }
    }


    @Override
    public NeedsRequestVO getFinalMainById(Long id) {
        Long queryId = id;
        List<NeedsRequestMerge> merges = needsRequestMergeMapper.getFinalMainById(id);
        if (!merges.isEmpty()) {
            queryId = merges.get(0).getMainNeedRequestId();
        }
        return getNeedsRequestById(queryId);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean add(NeedsRequestAddDTO dto) {
        return addRequest(dto);
    }

    public Boolean addRequest(NeedsRequestAddDTO dto) {
        //对商品链接进行解码、校验商品价格、校验【商品属性：分类编码】
        decodeReferenceGoodsLink(dto);
        //复制属性
        NeedsRequest add = new NeedsRequest();
        setJson(dto);
        FillRequestDTOUtil.convertNullToEmptyString(dto);
        BeanUtil.copyProperties(dto, add);
        NeedsRequestThirdProduct addProduct = new NeedsRequestThirdProduct();
        //有商品填报
        if (SubmissionTypeEnum.HAVA_GOODS_SUBMISSION.getCode().equals(add.getSubmissionType())) {
            //校验商品是否已经添加，且处于可用状态
            checkThirdProductExist(dto.getThirdPartyProductId());
            //前端传来的商品信息
            NeedsRequestThirdProductAddDTO productFromPage = dto.getNeedsProduct();
            BeanUtil.copyProperties(productFromPage, addProduct);
            addProduct.setThirdPartyProductId(dto.getThirdPartyProductId());
            needsRequestThirdProductMapper.insert(addProduct);
            //采购信息表补充字段【第三方商品来源、插入后生成的商品id、价格、平台、第三方商品品牌】
            add.setThirdPartyProductSource(addProduct.getSource());
            add.setNeedsRequestThirdProductId(addProduct.getId());
            add.setReferenceGoodsPrice(addProduct.getPrice());
            add.setReferenceGoodsPlatform(addProduct.getSource());
            add.setThirdPartyProductBrand(addProduct.getBrandName());
        }
        //设置部门全路径
        R<String> result = remoteDeptService.getDeptFullPath(SecurityUtils.getUser().getDeptId(), SecurityConstants.FROM_IN);
        if (CommonConstants.FAIL.equals(result.getCode())) {
            throw new ValidateCodeException("部门数据有问题，请联系技术人员!");
        }
        add.setId(null);
        //采购信息表补充字段【提报人全名、提报部门、提报人联系方式、采购商品流水号、mdg mdm信息】、商品描述
        add.setCreateUserFullName(SecurityUtils.getUser().getFullname());
        add.setCreateUserDeptName(result.getData());
        add.setCreateUserPhone(SecurityUtils.getUser().getPhone());
        getMdmAndMdgInfo(add);
        add.setProdInfoDescription(ProdInfoUtils.getProdInfoDescription(add));
        this.save(add);
        //把提报id设置到三方商品表
        if (SubmissionTypeEnum.HAVA_GOODS_SUBMISSION.getCode().equals(add.getSubmissionType())) {
            addProduct.setNeedsRequestId(add.getId());
            needsRequestThirdProductMapper.updateById(addProduct);
        }
        updateNeedsRequestMdgAttr(dto, add.getId());
        //【保存并提交】操作时使用，请勿移除
        dto.setId(add.getId());
        return Boolean.TRUE;
    }

    public void updateNeedsRequestMdgAttr(NeedsRequestAddDTO dto, Long needsRequestId) {
        //删除已经保存mdg信息
        needsRequestMdgAttrMapper.delete(Wrappers.<NeedsRequestMdgAttr>lambdaQuery()
                .eq(NeedsRequestMdgAttr::getNeedsRequestId, needsRequestId)
        );
        //保存mdg信息到新表
        if (ObjectUtil.isNotEmpty(dto.getMdgAttributiveValueMemberList())) {
            List<NeedsRequestMdgAttr> attrs = new ArrayList<>();
            for (AttributiveValueMember member : dto.getMdgAttributiveValueMemberList()) {
                NeedsRequestMdgAttr attr = new NeedsRequestMdgAttr();
                BeanUtil.copyProperties(member, attr);
                attr.setRevision(0);
                attr.setDelFlag(0);
                attr.setEnable(needsRequestId);
                attr.setNeedsRequestId(needsRequestId);
                attr.setCatCode(dto.getMdgCatCode());
                attrs.add(attr);
            }
            needsRequestMdgAttrMapper.insertBatchSomeColumn(attrs);
        }
    }

    public void generatePurchaseRecord(List<NeedsRequest> needsRequestList) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(new Date());
        String pre = StandardCommodityConstant.PURCHASE_PRE + dateStr;
        Integer maxRecord = needsRequestMapper.selectMaxPurchaseRecord(pre);
        if (null == maxRecord) {
            maxRecord = 0;
        }
        for (int i = 0; i < needsRequestList.size(); i++) {
            NeedsRequest needsRequest = needsRequestList.get(i);
            needsRequest.setPurchaseRecord(pre + ProducerNumUtil.getIntCode(6, maxRecord + i + 1));
        }
    }

    public void checkThirdProductExist(String thirdProductId) {
        //取消  电商运营专员拒绝   组长单位初审拒绝 评审未通过 公示未通过
        String[] codeArr = new String[]{NeedRequestAuditEnum.STATE_CANCELLED.getCode(), NeedRequestAuditEnum.HEADQUARTERS_STATE_REVIEW_FAILED.getCode(),
                NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REJECT.getCode(),
        };
        //查询用户所有的提报信息，如果三方商品处于可用状态，则不允许新增。
        int productNum = baseMapper.selectCount(Wrappers.<NeedsRequest>lambdaQuery()
                .eq(NeedsRequest::getThirdPartyProductId, thirdProductId)
                .eq(NeedsRequest::getCreatedBy, SecurityUtils.getUser().getUsername())
                .notIn(NeedsRequest::getSubmitState, Arrays.asList(codeArr))
        );
        if (productNum > 0) {
            throw new ValidateCodeException("该商品已被采购过，请确认后再进行采购");
        }
    }

    public static void main(String[] args) throws IOException {
        File desktopDir = new File("C:\\Users\\LXT\\Desktop");
        if (desktopDir.exists() && desktopDir.isDirectory()) {
            File file = new File(desktopDir, "阿萨的阿萨的阿萨的阿萨的阿萨的阿萨的阿萨的阿萨的阿萨的阿萨的阿萨的阿萨的阿萨的test.txt".getBytes() + "");
            file.createNewFile();
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateNeedsRequestById(NeedsRequestAddDTO dto) {
        return updateRequest(dto);
    }

    public Boolean updateRequest(NeedsRequestAddDTO dto) {
        //对商品链接进行解码
        decodeReferenceGoodsLink(dto);
        NeedsRequest current = this.baseMapper.selectById(dto.getId());
        if (current == null) {
            throw new ValidateCodeException("数据不存在！");
        }
        List<String> roleCodes = userRoleService.getRoleCodes();
        //是否是电商运营人员
        boolean isOperationClerk = roleCodes.contains(StandardCommodityConstant.ROLE_OPERATION_CLERK);
        //电商运营人员 + 【品类组通过\运营复审驳回\组长单位初审已驳回\组长单位会审驳回】
        boolean flag = isOperationClerk && (NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode().equals(current.getSubmitState())
                || NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode().equals(current.getSubmitState())
                || NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode().equals(current.getSubmitState())
        );
        //品类组人员 + 【电商采购管理员提交\运营专员驳回\品类复核驳回\品类备审驳回\运营复核驳回\组长单位驳回\物装部评审驳回\物装部会审驳回】
        boolean preFlag = roleCodes.contains(StandardCommodityConstant.ROLE_OPERATION_PRE) && (
                NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode().equals(current.getSubmitState())
                        || NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode().equals(current.getSubmitState())
                        || NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_RETURN.getCode().equals(current.getSubmitState())
                        || NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_REJECT.getCode().equals(current.getSubmitState())
                        || NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK_PRE.getCode().equals(current.getSubmitState())
                        || NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode().equals(current.getSubmitState())
                        || NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode().equals(current.getSubmitState())
                        || NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode().equals(current.getSubmitState())
        );
        //采购人员+【采购人员未提交\采购管理员驳回】    采购管理员+【采购人员已提交\品类组驳回】   以上组合才可修改
        if (!((roleCodes.contains(StandardCommodityConstant.ROLE_DEMAND_REPORTER) && (
                NeedRequestAuditEnum.STATE_UNCOMMITTED.getCode().equals(current.getSubmitState())
                        || NeedRequestAuditEnum.ENTERPRISE_STATE_REJECT.getCode().equals(current.getSubmitState())
                        || NeedRequestAuditEnum.ENTERPRISE_STATE_LEVEL_REJECT.getCode().equals(current.getSubmitState())
                        || NeedRequestAuditEnum.ENTERPRISE_STATE_PRE_LEVEL_RETURN.getCode().equals(current.getSubmitState()))
        )
                || (roleCodes.contains(StandardCommodityConstant.ROLE_ENTERPRISE_EC_ADMIN) && (
                NeedRequestAuditEnum.STATE_PENDING.getCode().equals(current.getSubmitState())
                        || NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_RETURN.getCode().equals(current.getSubmitState()))
        )
                || flag || preFlag
        )) {//校验不通过不允许修改
            throw new ValidateCodeException("当前商品采购无法修改");
        }
        NeedsRequest update = new NeedsRequest();
        setJson(dto);
        FillRequestDTOUtil.convertNullToEmptyString(dto);
        BeanUtil.copyProperties(dto, update);
        //设置短描述
        update.setProdInfoDescription(ProdInfoUtils.getProdInfoDescription(update));
        //设置更新人
        update.setUpdatedBy(SecurityUtils.getUser().getUsername());
        update.setRevision(current.getRevision());
        update.setModelBasePrice(dto.getModelBasePrice());
        update.setBasePrice(dto.getBasePrice());
        getMdmAndMdgInfo(update);
        int num = baseMapper.updateUncheckBusinessFields(update);
        if (num == 0) {
            throw new ValidateCodeException("数据已过期，请刷新后重试!");
        }
        // 保存定价链接
        if (!CollectionUtils.isEmpty(dto.getAuditReferencePrices())) {
            pricingFormulaTemplateService.saveAuditReferencePriceList(update.getId(), dto.getAuditReferencePrices());
        } else {
            auditReferencePriceMapper.delete(Wrappers.<AuditReferencePrice>lambdaQuery().eq(AuditReferencePrice::getNeedRequestId, update.getId()));
        }
        //修改运营人员审核备注
        if (isOperationClerk || preFlag) {
            operationAuditMapper.update(null, Wrappers.<OperationAudit>lambdaUpdate()
                    .set(OperationAudit::getOperationRemark, dto.getOperationRemark())
                    .eq(OperationAudit::getNeedsRequestId, dto.getId()));
        }
        //更新mdg特性信息
        updateNeedsRequestMdgAttr(dto, update.getId());
        editLog(roleCodes, dto.getId());
        return Boolean.TRUE;
    }

    @Override
    public void checkDataIntegrity(NeedsRequest needsRequest) {
        if (simpleCheckDataIntegrity(needsRequest)) {
            throw new ValidateCodeException("采购信息必填项有空值");
        }
        String errorMsg = customValidation(needsRequest);
        if (StringUtils.isNotBlank(errorMsg)) {
            throw new ValidateCodeException(errorMsg);
        }
        checkMdgInfo(needsRequest);
    }

    @Override
    public void checkDataIntegrity(List<NeedsRequest> needsRequests) {
        List<String> list = new ArrayList<>();
        for (NeedsRequest needsRequest : needsRequests) {
            if (simpleCheckDataIntegrity(needsRequest)) {
                list.add(needsRequest.getPurchaseRecord());
            }
            String errorMsg = customValidation(needsRequest);
            if (StringUtils.isNotBlank(errorMsg)) {
                throw new ValidateCodeException(errorMsg);
            }
        }
        if (!list.isEmpty()) {
            throw new ValidateCodeException("以上采购信息必填项有空值:" + CollUtil.join(list, ","));
        }
        List<String> errorList = checkMdgInfo(needsRequests);
        if (!errorList.isEmpty()) {
            throw new ValidateCodeException("以上采购信息mdg特性值有问题:" + CollUtil.join(errorList, ","));
        }
    }


    @Override
    public void checkDataIntegrityAndFullMdg(List<NeedsRequest> needsRequests) {
        List<String> list = new ArrayList<>();
        for (NeedsRequest needsRequest : needsRequests) {
            if (simpleCheckDataIntegrity(needsRequest)) {
                list.add(needsRequest.getPurchaseRecord());
            }
            String errorMsg = customValidation(needsRequest);
            if (StringUtils.isNotBlank(errorMsg)) {
                throw new ValidateCodeException(errorMsg);
            }
        }
        if (!list.isEmpty()) {
            throw new ValidateCodeException("以上采购信息必填项有空值:" + CollUtil.join(list, ","));
        }
    }

    @Override
    public void checkDataMoney(List<NeedsRequest> needsRequests) {
        List<String> errorMoneyList = checkMoney(needsRequests);
        if (!errorMoneyList.isEmpty()) {
            throw new ValidateCodeException("以上采购信息基准价有问题:" + CollUtil.join(errorMoneyList, ","));
        }
        checkBasePriceSelect(needsRequests);
    }


    public List<String> checkMoney(List<NeedsRequest> needsRequests) {
        List<String> list = new ArrayList<>();
        for (NeedsRequest needsRequest : needsRequests) {
            if (null == needsRequest.getBasePrice() || null == needsRequest.getModelBasePrice()) {
                list.add(needsRequest.getPurchaseRecord());
            }
        }
        return list;
    }

    /**
     * 判断运营机构是否选中基准价链接
     *
     * @param needsRequests
     */
    @Override
    public void checkBasePriceSelect(List<NeedsRequest> needsRequests) {
        List<Long> needRequestIds = needsRequests.stream().map(NeedsRequest::getId).collect(Collectors.toList());
        List<AuditReferencePrice> prices = auditReferencePriceMapper.selectList(Wrappers.lambdaQuery(AuditReferencePrice.class)
                .in(AuditReferencePrice::getNeedRequestId, needRequestIds)
        );
        List<String> errorSelectList = new ArrayList<>();
        //过滤未上传图片的基准价商品
//        Set<Long> needRequestIdSet = prices.stream().filter(price-> StringUtils.isBlank(price.getFileUrl())).map(AuditReferencePrice::getNeedRequestId).collect(Collectors.toSet());
//        for (NeedsRequest needsRequest : needsRequests) {
//            if (needRequestIdSet.contains(needsRequest.getId())) {
//                errorSelectList.add(needsRequest.getPurchaseRecord());
//            }
//        }
//        if (!errorSelectList.isEmpty()) {
//            throw new ValidateCodeException("以上基准价商品未增加截图:" + CollUtil.join(errorSelectList, ","));
//        }
        Set<Long> needRequestIdSet = new HashSet<>();
        for (AuditReferencePrice price : prices) {
            if (null == price.getProductPrice() || StringUtils.isBlank(price.getProductUnit()) ||
                    StringUtils.isBlank(price.getFileUrl()) || StringUtils.isBlank(price.getThirdPartySource()) || StringUtils.isBlank(price.getPricingUrl())) {
                needRequestIdSet.add(price.getNeedRequestId());
            }
        }
        for (NeedsRequest needsRequest : needsRequests) {
            if (needRequestIdSet.contains(needsRequest.getId())) {
                errorSelectList.add(needsRequest.getPurchaseRecord());
            }
        }
        if (!errorSelectList.isEmpty()) {
            throw new ValidateCodeException("以上基准价商品必填信息不能为空:" + CollUtil.join(errorSelectList, ","));
        }
        //过滤选中的基准价商品
        needRequestIdSet = prices.stream().filter(price -> WhetherEnum.YES.getCode().equals(price.getTeamLeaderSelected())).map(AuditReferencePrice::getNeedRequestId).collect(Collectors.toSet());
        for (NeedsRequest needsRequest : needsRequests) {
            if (!needRequestIdSet.contains(needsRequest.getId())) {
                errorSelectList.add(needsRequest.getPurchaseRecord());
            }
        }
        if (!errorSelectList.isEmpty()) {
            throw new ValidateCodeException("以上基准价链接未选中:" + CollUtil.join(errorSelectList, ","));
        }
    }

    public boolean simpleCheckDataIntegrity(NeedsRequest needsRequest) {
        //必填项校验
        return (
                StringUtils.isBlank(needsRequest.getProdInfoGoodsType()) ||
                        StringUtils.isBlank(needsRequest.getMdgCatCode()) ||
                        StringUtils.isBlank(needsRequest.getMdgCatName()) ||
                        StringUtils.isBlank(needsRequest.getProdInfoName()) ||
                        StringUtils.isBlank(needsRequest.getProdInfoBrand()) ||
                        StringUtils.isBlank(needsRequest.getProdInfoUnit()) ||
                        //无商品填报必填项校验
                        (SubmissionTypeEnum.NO_GOODS_SUBMISSION.getCode().equals(needsRequest.getSubmissionType()) &&
                                (StringUtils.isBlank(needsRequest.getReferenceGoodsLink()) || StringUtils.isBlank(needsRequest.getReferenceGoodsPlatform()) || (null == needsRequest.getReferenceGoodsPrice())))
        );
    }

    public String customValidation(NeedsRequest needsRequest) {
        String errorMsg = "";
        if (StringUtils.isBlank(needsRequest.getWhetherViolateTenderBan()) || !WhetherEnum.NO.getCode().equals(needsRequest.getWhetherViolateTenderBan())) {
            errorMsg = "该商品以品牌指定等方式违反招标六项禁令，禁止提交！";
        }
        return errorMsg;
    }

    public void checkMdgInfo(NeedsRequest needsRequest) {
        List<AttributiveValueMember> memberAfter = JSON.parseArray(needsRequest.getMdgCategoryAttributiveJson(), AttributiveValueMember.class);
        if (memberAfter == null || memberAfter.isEmpty()) {
            throw new ValidateCodeException("mdg特性值为空，请填写");
        }

        CategoryVO categoryVO = remoteCategoryService.getDetailRemote(needsRequest.getMdgCatCode(), SecurityConstants.FROM_IN).getData();
        if (categoryVO == null || categoryVO.getId() == null) {
            throw new ValidateCodeException("查询mdg分类数据为空，请联系管理员");
        }

        List<Attributive> attributiveList = categoryVO.getAttributiveList();
        if (attributiveList.isEmpty() || attributiveList.size() != memberAfter.size()) {
            throw new ValidateCodeException("查询mdg特性有未填值");
        }

        Map<String, List<AttributiveValue>> attributiveValueListMap = attributiveList.stream()
                .collect(Collectors.toMap(Attributive::getAttrCode, Attributive::getAttributiveValueList));

        for (AttributiveValueMember member : memberAfter) {
            validateMember(member, attributiveValueListMap);
        }
    }

    private void validateMember(AttributiveValueMember member, Map<String, List<AttributiveValue>> attributiveValueListMap) {
        if (StringUtils.isBlank(member.getAttrValue()) || StringUtils.isBlank(member.getAttrCode())) {
            throw new ValidateCodeException("查询mdg特性有未填值");
        }

        List<AttributiveValue> attributiveValueList = attributiveValueListMap.get(member.getAttrCode());
        if (attributiveValueList == null || attributiveValueList.isEmpty()) {
            throw new ValidateCodeException("mdg特性无效，请联系管理员");
        }

        Set<String> attrValueSet = attributiveValueList.stream()
                .map(AttributiveValue::getAttrValue)
                .collect(Collectors.toSet());

        if (!attrValueSet.contains(member.getAttrValue())) {
            throw new ValidateCodeException("mdg特性值无效，请联系管理员");
        }
    }

    public List<String> checkMdgInfo(List<NeedsRequest> needsRequests) {
        List<String> invalidRecords = new ArrayList<>();
        // 批量获取mdg分类信息
        Map<String, CategoryVO> categoryMap = remoteCategoryService.getDetailBatchRemote(
                needsRequests.stream().map(NeedsRequest::getMdgCatCode).collect(Collectors.toList()),
                SecurityConstants.FROM_IN
        ).getData();

        for (NeedsRequest needsRequest : needsRequests) {
            if (isMdgInfoInvalid(needsRequest, categoryMap)) {
                invalidRecords.add(needsRequest.getPurchaseRecord());
            }
        }

        return invalidRecords;
    }

    private boolean isMdgInfoInvalid(NeedsRequest needsRequest, Map<String, CategoryVO> categoryMap) {
        List<AttributiveValueMember> members = JSON.parseArray(needsRequest.getMdgCategoryAttributiveJson(), AttributiveValueMember.class);
        // 检查特性成员列表是否为空
        if (CollectionUtils.isEmpty(members)) {
            return true;
        }

        CategoryVO categoryVO = categoryMap.get(needsRequest.getMdgCatCode());
        // 检查分类信息是否存在
        if (categoryVO == null || categoryVO.getId() == null) {
            return true;
        }

        List<Attributive> attributives = categoryVO.getAttributiveList();
        // 检查特性列表和特性成员数量是否匹配
        if (CollectionUtils.isEmpty(attributives) || attributives.size() != members.size()) {
            return true;
        }

        Map<String, List<AttributiveValue>> valueMap = attributives.stream()
                .collect(Collectors.toMap(Attributive::getAttrCode, Attributive::getAttributiveValueList));

        for (AttributiveValueMember member : members) {
            // 检查特性成员的属性值和属性代码是否为空
            if (StringUtils.isBlank(member.getAttrValue()) || StringUtils.isBlank(member.getAttrCode())) {
                return true;
            }

            List<AttributiveValue> values = valueMap.get(member.getAttrCode());
            // 检查特性的属性值列表是否为空
            if (CollectionUtils.isEmpty(values)) {
                return true;
            }

            Set<String> valueSet = values.stream().map(AttributiveValue::getAttrValue).collect(Collectors.toSet());
            // 检查特性成员的属性值是否在属性值列表中
            if (!valueSet.contains(member.getAttrValue())) {
                return true;
            }
        }
        return false;
    }


    public void editLog(List<String> roleCodes, Long id) {
        NeedsRequest current = this.baseMapper.selectById(id);
        List<NeedsRequest> needsRequests = new ArrayList<>();
        needsRequests.add(current);
        if (roleCodes.contains(StandardCommodityConstant.ROLE_ENTERPRISE_EC_ADMIN)) {
            needsRequestEditLogService.insertRequestList(needsRequests, NeedsRequestEditUserType.ENTERPRISE_EC_ADMIN.getCode());
        } else if (roleCodes.contains(StandardCommodityConstant.ROLE_OPERATION_CLERK)) {
            needsRequestEditLogService.insertRequestList(needsRequests, NeedsRequestEditUserType.ROLE_OPERATION_CLERK.getCode());
        } else if (roleCodes.contains(StandardCommodityConstant.ROLE_LEADER_UNIT)) {
            needsRequestEditLogService.insertRequestList(needsRequests, NeedsRequestEditUserType.LEADER_UNIT.getCode());
        } else if (roleCodes.contains(StandardCommodityConstant.ROLE_OPERATION_PRE)) {
            needsRequestEditLogService.insertRequestList(needsRequests, NeedsRequestEditUserType.ROLE_OPERATION_PRE.getCode());
        }
    }

    public void getMdmAndMdgInfo(NeedsRequest needsRequest) {
        if (StringUtils.isNotBlank(needsRequest.getMdgCatCode())) {
            String mdgInfo = remoteCategoryService.getCompleteDescription(needsRequest.getMdgCatCode(), SecurityConstants.FROM_IN).getData();
            //mdg全路径信息
            needsRequest.setMdgInfo(mdgInfo);
            //设置mdg大类信息
            String mdgCatCodeTop = MdgUtils.getFirstCode(mdgInfo);
            needsRequest.setMdgCatCodeTop(mdgCatCodeTop);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<List<String>> saveAndSubmit(NeedsRequestAddDTO dto) {
        NeedsRequest current = new NeedsRequest();
        BeanUtil.copyProperties(dto, current);
        //校验商品在商品库存在
        List<String> msg = cnpcProductService.checkInMdmProduct(current);
        if (!msg.isEmpty()) {
            R<List<String>> result = R.failed(msg, "您目前提交的采购需求在第三方超市已经存在相关商品，商品26码如下：");
            result.setCode(StandardCommodityConstant.MDM_INFO_CODE);
            return result;
        }
        //校验商品在拒绝库存在
        cnpcProductService.checkInRejectedProduct(current);
        if (null == dto.getId()) {
            addRequest(dto);
        } else {
            updateRequest(dto);
        }
        submitSimple(dto.getId());
        return R.ok();
    }

    /**
     * 电商采购专员可提交状态
     */
    private static final String[] REPORTER_AUDIT_STATUS = new String[]{NeedRequestAuditEnum.STATE_UNCOMMITTED.getCode(), NeedRequestAuditEnum.ENTERPRISE_STATE_REJECT.getCode(),
            NeedRequestAuditEnum.ENTERPRISE_STATE_LEVEL_REJECT.getCode(), NeedRequestAuditEnum.ENTERPRISE_STATE_PRE_LEVEL_RETURN.getCode(),
    };

    public void submitSimple(Long id) {
        //查询全量数据
        List<NeedsRequest> needsRequests = getRequest(Collections.singletonList(id), REPORTER_AUDIT_STATUS);
        submit(needsRequests, REPORTER_AUDIT_STATUS);
    }

    public void submit(List<NeedsRequest> needsRequests, String[] codeArr) {
        for (NeedsRequest needsRequest : needsRequests) {
            if (simpleCheckDataIntegrity(needsRequest)) {
                throw new ValidateCodeException("采购信息必填项有空值,请补充后再提交!");
            }
            String errorMsg = customValidation(needsRequest);
            if (StringUtils.isNotBlank(errorMsg)) {
                throw new ValidateCodeException(errorMsg);
            }
        }
        List<Long> ids = needsRequests.stream().map(NeedsRequest::getId).collect(Collectors.toList());
        LambdaUpdateWrapper<NeedsRequest> updateWrapper = Wrappers.lambdaUpdate(NeedsRequest.class);
        updateWrapper.in(NeedsRequest::getId, ids)
                .in(NeedsRequest::getSubmitState, Arrays.asList(codeArr))
                .set(NeedsRequest::getSubmitState, NeedRequestAuditEnum.STATE_PENDING.getCode())
                .set(NeedsRequest::getReporterSubmitDate, LocalDateTime.now())
                .set(NeedsRequest::getUpdatedTime, LocalDateTime.now());
        //查询局级单位管理员的下级审核部门
        Integer auditDeptId = needAdminPreLevelAudit();
        if (auditDeptId != null) {
            updateWrapper.set(NeedsRequest::getEnterprisePreReviewState, NeedRequestLevelAuditEnum.UNAUDITED.getCode());
            updateWrapper.set(NeedsRequest::getEnterprisePreReviewPendingDeptId, auditDeptId);
            updateWrapper.set(NeedsRequest::getEnterprisePreReviewTime, LocalDateTime.now());
            updateWrapper.set(NeedsRequest::getWhetherEnterprisePreReview, WhetherEnum.YES.getCode());
        } else {
            updateWrapper.set(NeedsRequest::getEnterprisePreReviewState, NeedRequestLevelAuditEnum.PASSED.getCode());
            updateWrapper.set(NeedsRequest::getEnterprisePreReviewTime, LocalDateTime.now());
            updateWrapper.set(NeedsRequest::getWhetherEnterprisePreReview, WhetherEnum.NO.getCode());
        }
        int updateNum = baseMapper.update(null, updateWrapper);
        if (updateNum != ids.size()) {
            throw new ValidateCodeException("采购申请信息已变更，请刷新后重试!");
        } else {
            //更新提报号
            updatePurchaseRecord(needsRequests);
            LambdaQueryWrapper<OperationAudit> queryWrapper = Wrappers.lambdaQuery(OperationAudit.class).in(OperationAudit::getNeedsRequestId, ids);
            operationAuditMapper.delete(queryWrapper);
            //保存初版提交信息
            needsRequestEditLogService.insertRequestList(needsRequests, NeedsRequestEditUserType.DEMAND_REPORTER.getCode());
            //设置审核记录
            processAuditRecordService.insertAuditRecordList(ids, NeedsRequestEditUserType.DEMAND_REPORTER.getDesc(),
                    ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), "",
                    NeedRequestAuditEnum.STATE_PENDING.getCode(), NeedRequestAuditEnum.STATE_PENDING.getDesc());
        }
    }

    public List<NeedsRequest> getRequest(List<Long> ids, String[] codeArr) {
        //查询全量数据
        List<NeedsRequest> needsRequests = baseMapper.selectList(Wrappers.lambdaQuery(NeedsRequest.class)
                .in(NeedsRequest::getId, ids)
                .in(NeedsRequest::getSubmitState, Arrays.asList(codeArr)));
        //校验数据信息
        if (needsRequests.isEmpty()) {
            throw new ValidateCodeException("采购申请信息不存在或状态已变更，请刷新后重试!");
        } else if (needsRequests.size() != ids.size()) {
            throw new ValidateCodeException("采购申请信息已变更，请刷新后重试!");
        }
        return needsRequests;
    }

    public void updatePurchaseRecord(List<NeedsRequest> needsRequests) {
        List<NeedsRequest> noPurchaseRecordList = needsRequests.stream()
                .filter(needsRequest -> StringUtils.isBlank(needsRequest.getPurchaseRecord()))
                .map(needsRequest -> {
                    NeedsRequest c = new NeedsRequest();
                    c.setId(needsRequest.getId());
                    return c;
                })
                .collect(Collectors.toList());
        if (!noPurchaseRecordList.isEmpty()) {
            try {
                generatePurchaseRecord(noPurchaseRecordList);
                this.updateBatchById(noPurchaseRecordList);
            } catch (DuplicateKeyException e) {
                log.error(e.getMessage(), e);
                throw new ValidateCodeException("网络延迟请重试!");
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                throw new ValidateCodeException("系统异常，请刷新后重试!");
            }
        }
    }

    public Integer needAdminPreLevelAudit() {
        return regulationsDivisionPreConfigService.getSuperiorReviewDept(SecurityUtils.getUser().getDeptId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<List<ProductInMdmInfoVO>> submit(List<Long> ids) {
        return submitBatch(ids);
    }

    public R<List<ProductInMdmInfoVO>> submitBatch(List<Long> ids) {
        //查询全量数据
        List<NeedsRequest> needsRequests = getRequest(ids, REPORTER_AUDIT_STATUS);
        R<List<ProductInMdmInfoVO>> requestHaveAudit = cnpcProductService.checkNeedsRequestHaveAudit(needsRequests);
        if (CommonConstants.SUCCESS != requestHaveAudit.getCode()) {
            return requestHaveAudit;
        }
        //提交
        submit(needsRequests, REPORTER_AUDIT_STATUS);
        return R.ok();
    }

    public void checkAttrs(List<NeedsRequest> needsRequests) {
        List<NeedsRequestMdgAttr> attrs = needsRequestMdgAttrMapper.selectList(Wrappers.lambdaQuery(NeedsRequestMdgAttr.class)
                .in(NeedsRequestMdgAttr::getNeedsRequestId, needsRequests.stream().map(NeedsRequest::getId).collect(Collectors.toList()))
        );
        Map<Long, List<NeedsRequestMdgAttr>> map = attrs.stream().collect(Collectors.groupingBy(NeedsRequestMdgAttr::getNeedsRequestId));

        List<NeedsRequest> needCheck = new ArrayList<>();
        for (NeedsRequest needsRequest : needsRequests) {
            if (map.containsKey(needsRequest.getId())) {
                needCheck.add(needsRequest);
            }
        }
        if (!needCheck.isEmpty()) {
            //只有特性值填写时，才校验特性值是否填写完整
            List<String> errorList = checkMdgInfo(needCheck);
            if (!errorList.isEmpty()) {
                throw new ValidateCodeException("以上采购信息mdg特性值未填写完整:" + String.join(",", errorList));
            }
        }
    }


    public void setJson(NeedsRequestAddDTO dto) {
        //拼装MDG属性json
        if (ObjectUtil.isNotEmpty(dto.getMdgAttributiveValueMemberList())) {
            List<AttributiveValueMember> mdgAttributiveValueMemberList = dto.getMdgAttributiveValueMemberList();
            //保留数据完整的json
            mdgAttributiveValueMemberList = mdgAttributiveValueMemberList.stream().filter(member ->
                    !(StringUtils.isBlank(member.getAttrCode()) || null == member.getAttrLevel() || StringUtils.isBlank(member.getAttrValue()))
            ).collect(Collectors.toList());
            dto.setMdgAttributiveValueMemberList(mdgAttributiveValueMemberList);
            com.alibaba.fastjson.JSONArray jsonArrayMdg = (com.alibaba.fastjson.JSONArray) JSON.toJSON(mdgAttributiveValueMemberList);
            dto.setMdgCategoryAttributiveJson(jsonArrayMdg.toJSONString());
        }
    }

    @Override
    public IPage<NeedsRequestAdminListVO> getAdminUnauditedPage(Page<NeedsRequestAdminListVO> page, NeedsRequestAdminUnauditedQueryDTO query) {
        //设置要分组的字段
        setSummaryConfig(query);
        List<SysDept> deptList = getDept();
        List<Integer> deptIds = deptList.stream().map(SysDept::getDeptId).collect(Collectors.toList());
        //设置要查询的所有部门
        query.setDeptIds(deptIds);
        //未提交(电商采购专员已提交)
        query.setStatus(NeedRequestAuditEnum.STATE_PENDING.getCode());
        //处理
        Page<NeedsRequestAdminListVO> groupPage = baseMapper.getGroupPage(page, query);
        groupPage.getRecords().forEach(group -> {
            if (group.getRequestNumber() != 1) {
                group.setId(null);
                group.setSubmitUnit(null);
            }
        });
        return groupPage;
    }

    /**
     * 设置全局配置项
     *
     * @param query
     */
    public void setSummaryConfig(NeedsRequestAdminUnauditedQueryDTO query) {
        LambdaQueryWrapper<NeedsRequestSummaryConfig> querySummaryConfig = Wrappers.<NeedsRequestSummaryConfig>lambdaQuery()
                .eq(NeedsRequestSummaryConfig::getStatus, WhetherEnum.YES.getCode())
                .orderByAsc(NeedsRequestSummaryConfig::getId);
        List<NeedsRequestSummaryConfig> configs = needsRequestSummaryConfigMapper.selectList(querySummaryConfig);
        if (configs.isEmpty()) {
            throw new ValidateCodeException("请管理员配置商品汇总信息！");
        }
        //设置汇总项
        query.setFieldList(configs.stream().map(NeedsRequestSummaryConfig::getField).collect(Collectors.toList()));
    }


    @Override
    public IPage<NeedsRequestListVO> getAdminPage(Page<NeedsRequestListVO> page, NeedsRequestQueryDTO query) {
        Page<NeedsRequestListVO> needsRequestPage = getAdminNeedsRequest(page, query);
        //查询商品信息
        List<Long> preIds = needsRequestPage.getRecords().stream().map(NeedsRequestListVO::getId).collect(Collectors.toList());
        Map<Long, NeedsRequestThirdProduct> map = new HashMap<>();
        if (!preIds.isEmpty()) {
            List<NeedsRequestThirdProduct> products = needsRequestThirdProductMapper.selectList(Wrappers.<NeedsRequestThirdProduct>lambdaQuery()
                    .in(NeedsRequestThirdProduct::getNeedsRequestId, preIds));
            if (!products.isEmpty()) {
                map = products.stream().collect(Collectors.toMap(NeedsRequestThirdProduct::getNeedsRequestId, Function.identity()));
            }
        }
        Map<Long, NeedsRequestThirdProduct> productMap = map;
        //处理
        return needsRequestPage.convert(e -> {
            if (productMap.get(e.getId()) != null) {
                //设置商品属性
                NeedsRequestThirdProductListVO productListVO = new NeedsRequestThirdProductListVO();
                BeanUtil.copyProperties(productMap.get(e.getId()), productListVO);
                e.setNeedsRequestThirdProductListVO(productListVO);
            }
            return e;
        });
    }

    @Override
    public Page<NeedsRequestListVO> getAdminNeedsRequest(Page<NeedsRequestListVO> page, NeedsRequestQueryDTO query) {
        List<SysDept> deptList = getDept();
        List<Integer> deptIds = deptList.stream().map(SysDept::getDeptId).collect(Collectors.toList());
        //设置要查询的所有部门
        query.setDeptIds(deptIds);
        //电商管理员合并
        query.setMergeLevel(MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode());
        //是否查询合并
        query.setQueryMerge(WhetherEnum.YES.getCode());
        Page<NeedsRequestListVO> needsRequestPage = null;
        //0.未提交，1.已提交，2.已取消
        String[] status;
        switch (query.getPageType()) {
            case "0":
                // 未提交(电商采购专员已提交)
                query.setStatus(NeedRequestAuditEnum.STATE_PENDING.getCode());
                needsRequestPage = baseMapper.getUnauditedUnGroupPage(page, query);
                updateState(needsRequestPage.getRecords());
                break;
            case "1":
                // 已提交(电商采购管理员已提交、电商运营专员同意、电商运营专员拒绝、电商运营专员驳回)
                status = new String[]{NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode(),
                        NeedRequestAuditEnum.ENTERPRISE_STATE_LEVEL_REJECT.getCode(),

                        NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode(),
                        NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_REJECT.getCode(),
                        NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_RETURN.getCode(),
                        NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_REJECT.getCode(),
                        NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_UN_PASS.getCode(),

                        NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS.getCode(),
                        NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REJECT.getCode(),
                        NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode(),

                        NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode(),
                        NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK_PRE.getCode(),
                        NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode(),

                        NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(),
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode(),
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getCode(),
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode(),

                        NeedRequestAuditEnum.HEADQUARTERS_STATE_REVIEW_FAILED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_PASS.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_FAILED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode(),

                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(),
                };
                //审核状态为空
                if (StringUtils.isBlank(query.getStatus())) {
                    query.setEqStatuses(Arrays.asList(status));
                } else {
                    Set<String> set = new HashSet<>(Arrays.asList(status));
                    //前台传来的审核状态错误
                    if (!set.contains(query.getStatus())) {
                        needsRequestPage = new Page<>();
                    }
                }
                break;
            case "2":
                // 已取消(电商采购管理员驳回)
                query.setStatus(NeedRequestAuditEnum.ENTERPRISE_STATE_REJECT.getCode());
                break;
            case "3":
                // 采购品类初审驳回
                status = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_RETURN.getCode()};
                query.setEqStatuses(Arrays.asList(status));
                break;
            default:
                throw new ValidateCodeException("分页类型参数不能为空！");
        }
        if (needsRequestPage == null) {
            needsRequestPage = baseMapper.getAdminUnGroupPage(page, query);
        }
        return needsRequestPage;
    }


    public void updateState(List<NeedsRequestListVO> needsRequests) {
        for (NeedsRequestListVO needsRequest : needsRequests) {
            if (StringUtils.isNotBlank(needsRequest.getRecordAuditState()) && !needsRequest.getRecordAuditState().equals(needsRequest.getSubmitState())) {
                needsRequest.setSubmitState(needsRequest.getRecordAuditState());
            }
        }
    }

    @Override
    public void adminExport(NeedsRequestQueryDTO query, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Page<NeedsRequestListVO> queryPage = new Page<>(-1, -1);
        IPage<NeedsRequestListVO> page = getAdminNeedsRequest(queryPage, query);
        List<NeedsRequestListVO> list = page.getRecords();
        List<NeedsRequestExportVO> exportList = new ArrayList<>();
        if (!list.isEmpty()) {
            list.forEach(needsRequestListVO -> {
                NeedsRequestExportVO exportVO = new NeedsRequestExportVO();
                BeanUtil.copyProperties(needsRequestListVO, exportVO);
                exportVO.setSubmitState(NeedRequestAuditEnum.fromCode(needsRequestListVO.getSubmitState()).getDesc());//审核状态
                exportList.add(exportVO);
            });
        }
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resp, "采购申请表" + ".xlsx");
        //导出到excel
        Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("采购申请表", "数据"),
                NeedsRequestExportVO.class, exportList);
        //写入信息
        workbook.write(outputStream);
    }

    /**
     * 电商采购管理可审核状态
     */
    private static final String[] ADMIN_AUDIT_STATUS = new String[]{NeedRequestAuditEnum.STATE_PENDING.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_RETURN.getCode()};

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<List<ProductInMdmInfoVO>> adminSubmit(NeedsRequestAdminAuditDTO dto) {
        List<Long> ids = dto.getNeedsRequestIds();
        List<NeedsRequest> needsRequests = baseMapper.selectList(Wrappers.lambdaQuery(NeedsRequest.class)
                .in(NeedsRequest::getId, ids)
                .in(NeedsRequest::getSubmitState, Arrays.asList(ADMIN_AUDIT_STATUS)));
        if (needsRequests.isEmpty()) {
            throw new ValidateCodeException("无采购信息可提交!");
        }
        //校验mdg编码是否存在
        checkMdgCodeExist(needsRequests);
        //校验商品在商品库、限制库存在
        R<List<ProductInMdmInfoVO>> result = cnpcProductService.checkNeedsRequestHaveAudit(needsRequests);
        if (CommonConstants.SUCCESS != result.getCode()) {
            return result;
        }
        // 校验【是否存在以品牌指定等方式违反招标六项禁令】
        for (NeedsRequest needsRequest : needsRequests) {
            String errorMsg = customValidation(needsRequest);
            if (StringUtils.isNotBlank(errorMsg)) {
                throw new ValidateCodeException(errorMsg);
            }
        }
        //查询【局级单位】所有的合并
        List<Long> allIds = new ArrayList<>(dto.getNeedsRequestIds());
        List<Long> mergeIds = getMergeRequestIds(dto.getNeedsRequestIds(), MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE);
        allIds.addAll(mergeIds);
        int num = baseMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
                .set(NeedsRequest::getSubmitState, NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode())
                .set(NeedsRequest::getUpdatedBy, SecurityUtils.getUser().getUsername())
                .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
                .set(NeedsRequest::getEnterpriseSubmitDate, LocalDateTime.now())
                .set(NeedsRequest::getEnterpriseAuditRemark, dto.getAuditRemark())
                .set(NeedsRequest::getEnterpriseSubmitUser, SecurityUtils.getUser().getUsername())
                .set(NeedsRequest::getEnterpriseSubmitUserFullName, SecurityUtils.getUser().getFullname())
                .in(NeedsRequest::getId, allIds)
                .in(NeedsRequest::getSubmitState, Arrays.asList(ADMIN_AUDIT_STATUS))
        );
        //提交成功，插入数据
        if (num == allIds.size()) {
            //插入字段拓展表
            List<OperationAudit> auditList = operationAuditMapper.selectList(Wrappers.lambdaQuery(OperationAudit.class)
                    .in(OperationAudit::getNeedsRequestId, dto.getNeedsRequestIds()));
            List<Long> requestIds = auditList.stream().map(OperationAudit::getNeedsRequestId).collect(Collectors.toList());
            //是否需要多级审核
            String needLevelAudit = needLevelAudit();
            //排除audit表中已经有的提报
            List<Long> insertIds = new ArrayList<>(ids);
            insertIds.removeAll(requestIds);
            //新增数据库数据
            List<OperationAudit> auditsInsert = new ArrayList<>();
            for (Long id : insertIds) {
                OperationAudit operationAudit = fillOperationAudit(needLevelAudit);
                operationAudit.setNeedsRequestId(id);
                operationAudit.setRevision(0);
                operationAudit.setDelFlag(0);
                operationAudit.setDeduplicationCompleted(WhetherEnum.NO.getCode());
                auditsInsert.add(operationAudit);
            }
            if (!auditsInsert.isEmpty()) {
                operationAuditMapper.insertBatchSomeColumn(auditsInsert);
            }
            //有的更新
            if (!auditList.isEmpty()) {
                OperationAudit operationAudit = fillOperationAudit(needLevelAudit);
                List<Long> auditIds = auditList.stream().map(OperationAudit::getId).collect(Collectors.toList());
                operationAuditMapper.update(operationAudit, Wrappers.<OperationAudit>lambdaUpdate()
                        .in(OperationAudit::getId, auditIds)
                );
            }
            //保存审核记录
            processAuditRecordService.insertAuditRecordList(allIds, NeedsRequestEditUserType.ENTERPRISE_EC_ADMIN.getDesc(), ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                    NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode(), NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getDesc());
        } else {
            throw new ValidateCodeException("商品状态已变更，请刷新后操作!");
        }
        return R.ok();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean cancel(NeedsRequestAdminAuditDTO dto) {
        LambdaUpdateWrapper<NeedsRequest> wrapper = new LambdaUpdateWrapper<>();
        //查询自己合并的提报id
        List<NeedsRequestMerge> merges = needsRequestMergeMapper.selectList(Wrappers.<NeedsRequestMerge>lambdaQuery()
                .eq(NeedsRequestMerge::getMergeLevel, MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode())
                .in(NeedsRequestMerge::getMainNeedRequestId, dto.getNeedsRequestIds()));
        List<Long> requestIds = merges.stream().map(NeedsRequestMerge::getMergedNeedRequestId).collect(Collectors.toList());
        List<Long> allRequestId = new ArrayList<>(dto.getNeedsRequestIds());
        allRequestId.addAll(requestIds);
        wrapper.in(NeedsRequest::getId, allRequestId)
                .in(NeedsRequest::getSubmitState, Arrays.asList(ADMIN_AUDIT_STATUS))
                //设置审核状态
                .set(NeedsRequest::getSubmitState, NeedRequestAuditEnum.ENTERPRISE_STATE_REJECT.getCode())
                //设置审核时间
                .set(NeedsRequest::getEnterpriseSubmitDate, LocalDateTime.now())
                //设置电商管理员审核人简称
                .set(NeedsRequest::getEnterpriseSubmitUser, SecurityUtils.getUser().getUsername())
                //设置电商管理员审核人全名
                .set(NeedsRequest::getEnterpriseSubmitUserFullName, SecurityUtils.getUser().getFullname())
                .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
        ;
        int num = baseMapper.update(null, wrapper);
        if (num != allRequestId.size()) {
            throw new ValidateCodeException("数据已过期，请刷新后重试!");
        }
        //删除电商采购管理员合并记录
        needsRequestMergeMapper.delete(Wrappers.<NeedsRequestMerge>lambdaQuery()
                .eq(NeedsRequestMerge::getMergeLevel, MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode())
                .in(NeedsRequestMerge::getMainNeedRequestId, dto.getNeedsRequestIds()));
        //保存审核记录
        processAuditRecordService.insertAuditRecordList(allRequestId, NeedsRequestEditUserType.ENTERPRISE_EC_ADMIN.getDesc(), ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                NeedRequestAuditEnum.ENTERPRISE_STATE_REJECT.getCode(), NeedRequestAuditEnum.ENTERPRISE_STATE_REJECT.getDesc());
        return Boolean.TRUE;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<List<ProductInMdmInfoVO>> mergeSubmit(NeedsRequestAdminMergeAuditDTO dto) {
        String[] status = new String[]{NeedRequestAuditEnum.STATE_PENDING.getCode()};
        List<Long> allRequestIds = new ArrayList<>(dto.getNeedsRequestIds());
        allRequestIds.add(dto.getMainNeedsRequestId());
        List<NeedsRequest> needsRequests = baseMapper.selectList(Wrappers.lambdaQuery(NeedsRequest.class)
                .in(NeedsRequest::getId, allRequestIds)
                .in(NeedsRequest::getSubmitState, Arrays.asList(status)));
        if (needsRequests.isEmpty() || allRequestIds.size() != needsRequests.size()) {
            throw new ValidateCodeException("商品提报信息不存在，请刷新后重试！");
        }
        //将数据分组
        Map<Long, NeedsRequest> map = needsRequests.stream().collect(Collectors.toMap(NeedsRequest::getId, Function.identity()));
        NeedsRequest mainNeedsRequest = map.get(dto.getMainNeedsRequestId());
        //校验mdg编码是否存在
        checkMdgCodeExist(Collections.singletonList(mainNeedsRequest));
        //校验商品在商品库、限制库存在
        R<List<ProductInMdmInfoVO>> result = cnpcProductService.checkNeedsRequestHaveAudit(mainNeedsRequest);
        if (CommonConstants.SUCCESS != result.getCode()) {
            return result;
        }
        // 校验【是否存在以品牌指定等方式违反招标六项禁令】
        for (NeedsRequest needsRequest : needsRequests) {
            String errorMsg = customValidation(needsRequest);
            if (StringUtils.isNotBlank(errorMsg)) {
                throw new ValidateCodeException(errorMsg);
            }
        }
        int num = baseMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
                .set(NeedsRequest::getSubmitState, NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode())
                .set(NeedsRequest::getUpdatedBy, SecurityUtils.getUser().getUsername())
                .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
                .set(NeedsRequest::getEnterpriseSubmitDate, LocalDateTime.now())
                .set(NeedsRequest::getEnterpriseAuditRemark, dto.getAuditRemark())
                .set(NeedsRequest::getEnterpriseSubmitUser, SecurityUtils.getUser().getUsername())
                .set(NeedsRequest::getEnterpriseSubmitUserFullName, SecurityUtils.getUser().getFullname())
                .in(NeedsRequest::getId, allRequestIds)
                .in(NeedsRequest::getSubmitState, Arrays.asList(status))
        );
        //提交成功，插入数据
        if (num == allRequestIds.size()) {
            //插入合并记录表
            List<NeedsRequestMerge> mergeInsert = new ArrayList<>();
            for (int i = 0; i < dto.getNeedsRequestIds().size(); i++) {
                NeedsRequestMerge needsRequestMerge = new NeedsRequestMerge();
                //设置被合并id
                needsRequestMerge.setMergedNeedRequestId(dto.getNeedsRequestIds().get(i));
                //设置提报主数据id
                needsRequestMerge.setMainNeedRequestId(dto.getMainNeedsRequestId());
                //合并级别
                needsRequestMerge.setMergeLevel(MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode());
                needsRequestMerge.setRevision(0);
                needsRequestMerge.setDelFlag(0);
                mergeInsert.add(needsRequestMerge);
            }
            needsRequestMergeMapper.insertBatchSomeColumn(mergeInsert);
            //插入字段拓展表
            OperationAudit currentAudit = operationAuditMapper.selectOne(Wrappers.lambdaQuery(OperationAudit.class)
                    .eq(OperationAudit::getNeedsRequestId, dto.getMainNeedsRequestId()));
            //是否需要多级审核
            String needLevelAudit = needLevelAudit();
            OperationAudit operationAudit = fillOperationAudit(needLevelAudit);
            if (currentAudit == null) {
                operationAudit.setNeedsRequestId(mainNeedsRequest.getId());
                operationAuditMapper.insert(operationAudit);
            } else {
                operationAudit.setId(currentAudit.getId());
                operationAuditMapper.updateById(operationAudit);
            }
            //保存审核记录
            processAuditRecordService.insertAuditRecordList(allRequestIds, NeedsRequestEditUserType.ENTERPRISE_EC_ADMIN.getDesc(), ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                    NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode(), NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getDesc());
        } else {
            throw new ValidateCodeException("商品状态已变更，请刷新后操作!");
        }
        return R.ok();
    }

    public OperationAudit fillOperationAudit(String needLevelAudit) {
        OperationAudit operationAudit = new OperationAudit();
        operationAudit.setAuditTime(LocalDateTime.now());
        operationAudit.setWhetherRegulationsReview(needLevelAudit);
        operationAudit.setUndertakerPreReviewLevel(1);
        if (WhetherEnum.YES.getCode().equals(needLevelAudit)) {
            operationAudit.setRegulationsReviewLevel(2);
            operationAudit.setRegulationsReviewTime(LocalDateTime.now());
            operationAudit.setRegulationsReviewState(NeedRequestLevelAuditEnum.UNAUDITED.getCode());
        } else {
            operationAudit.setRegulationsReviewState(NeedRequestLevelAuditEnum.PASSED.getCode());
        }
        return operationAudit;
    }

    @Override
    public R<Page<NeedsRequestListVO>> mergeList(Page<NeedsRequestListVO> page, NeedsRequestMergeQueryDTO dto) {
        Integer[] status;
        switch (MergeLevelEnum.fromCode(dto.getMergeLevel())) {
            case PURCHASE_MANAGER_MERGE_STATE:
                // 电商采购管理员合并
                status = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode()};
                break;
            case ONLINE_RETAILERS_MERGE_STATE_FIRST:
                // 电商运营专员初次合并
                status = new Integer[]{MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode()};
                break;
            case ONLINE_RETAILERS_MERGE_STATE_APPLY:
                // 电商运营专员二次合并
                status = new Integer[]{MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode()};
                break;
            default:
                throw new ValidateCodeException("合并级别参数有误，请联系技术人员！");
        }
        dto.setMergeLevelList(Arrays.asList(status));
        List<NeedsRequestMerge> merges = needsRequestMergeMapper.selectList(Wrappers.<NeedsRequestMerge>lambdaQuery()
                .select(NeedsRequestMerge::getMergedNeedRequestId)
                .eq(NeedsRequestMerge::getMainNeedRequestId, dto.getNeedsRequestId())
                .eq(NeedsRequestMerge::getMergeLevel, dto.getMergeLevel())
        );
        if (merges.isEmpty()) {
            return R.ok();
        }
        //查询被合并数据
        NeedsRequestQueryDTO query = new NeedsRequestQueryDTO();
        List<Long> ids = merges.stream().map(NeedsRequestMerge::getMergedNeedRequestId).collect(Collectors.toList());
        query.setIds(ids);
        Page<NeedsRequestListVO> needsRequestPage = baseMapper.getUnGroupPage(page, query);
        //查询商品信息
        List<Long> preIds = needsRequestPage.getRecords().stream().map(NeedsRequestListVO::getId).collect(Collectors.toList());
        Map<Long, NeedsRequestThirdProduct> map = new HashMap<>();
        if (!preIds.isEmpty()) {
            List<NeedsRequestThirdProduct> products = needsRequestThirdProductMapper.selectList(Wrappers.<NeedsRequestThirdProduct>lambdaQuery()
                    .in(NeedsRequestThirdProduct::getNeedsRequestId, preIds));
            if (!products.isEmpty()) {
                map = products.stream().collect(Collectors.toMap(NeedsRequestThirdProduct::getNeedsRequestId, Function.identity()));
            }
        }
        Map<Long, NeedsRequestThirdProduct> productMap = map;
        //处理
        needsRequestPage.convert(e -> {
            if (productMap.get(e.getId()) != null) {//设置商品属性
                NeedsRequestThirdProductListVO productListVO = new NeedsRequestThirdProductListVO();
                BeanUtil.copyProperties(productMap.get(e.getId()), productListVO);
                e.setNeedsRequestThirdProductListVO(productListVO);
            }
            return e;
        });
        return R.ok(needsRequestPage);
    }

    @Override
    public void exportMdg(MdgCategoryExportQuery query, HttpServletRequest req, HttpServletResponse resp) {
        List<NeedsRequest> needsRequestList = needsRequestMapper.selectList(Wrappers.<NeedsRequest>lambdaQuery()
                .eq(NeedsRequest::getMdgCatCode, query.getMdgCatCode())
                .in(NeedsRequest::getId, query.getRequestIds()));
        CategoryVO category = remoteCategoryService.getDetailRemote(query.getMdgCatCode(), SecurityConstants.FROM_IN).getData();
        //拼接表头
        List<String> heads = buildHeads(category);
        //拼接物料描述
        List<List<String>> data = new ArrayList<>();
        data.add(heads);
        data.addAll(buildData(needsRequestList, heads));

        //填写Excel
        try (ExcelWriter excelWriter = EasyExcelFactory.write(resp.getOutputStream()).build()) {
            //构建sheet页
            WriteSheet writeSheet = EasyExcelFactory.writerSheet("公示商品列表").build();
            excelWriter.write(data, writeSheet);
        } catch (IOException e) {
            log.error("公示商品列表excel打印报错", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateMdgCategoryAttributive(NeedsRequestAddDTO dto) {
        NeedsRequest needsRequest = baseMapper.selectById(dto.getId());
        if (needsRequest == null) {
            throw new ValidateCodeException("数据不存在!");
        }
        setJson(dto);
        NeedsRequest update = new NeedsRequest();
        update.setId(needsRequest.getId());
        update.setMdgCatCode(needsRequest.getMdgCatCode());
        update.setMdgCategoryAttributiveJson(dto.getMdgCategoryAttributiveJson());
        //校验mdg特性值属性
        checkMdgInfo(update);
        int num = baseMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
                .set(NeedsRequest::getAlphaCode, dto.getAlphaCode())
                .set(NeedsRequest::getMdgCategoryAttributiveJson, dto.getMdgCategoryAttributiveJson())
                //更新条件
                .eq(NeedsRequest::getId, needsRequest.getId())
                .eq(NeedsRequest::getRevision, needsRequest.getRevision())
        );
        if (num == 0) {
            throw new ValidateCodeException("请刷新重试!");
        }
        //修改mdg特性值
        updateNeedsRequestMdgAttr(dto, dto.getId());
        //插入待申请特性值记录
        needsRequestPendingMdgRecordService.addBatchByRequest(Collections.singletonList(needsRequest));
        //记录商品属性修改记录
        editLog(userRoleService.getRoleCodes(), dto.getId());
        return Boolean.TRUE;
    }

    private List<List<String>> buildData(List<NeedsRequest> needsRequestList, List<String> heads) {
        List<List<String>> data = new ArrayList<>();
        int num = 1;
        for (NeedsRequest needsRequest : needsRequestList) {
            List<String> row = new ArrayList<>(Collections.nCopies(heads.size(), ""));
            //物料描述为商品名称+品牌+型号+产品规格+计量单位+颜色+包装规格
            String materialDescription = ProdInfoUtils.getProdInfoDescription(needsRequest);
            row.set(0, String.valueOf(num));
            num++;
            row.set(1, materialDescription);
            row.set(2, needsRequest.getMdgCatCode());
            row.set(3, needsRequest.getMdgCatName());

            JSONArray attributeJson = JSON.parseArray(needsRequest.getMdgCategoryAttributiveJson());
            for (JSONObject attribute : attributeJson.toJavaList(JSONObject.class)) {
                int attrLevel = attribute.getInteger("attrLevel");
                int rowCount = 3 + attrLevel;
                row.set(rowCount, attribute.getString("attrValueDescriptionZh"));
            }
            data.add(row);
        }
        return data;
    }


    private List<String> buildHeads(CategoryVO category) {
        List<Attributive> attributiveList = category.getAttributiveList();
        attributiveList.sort(Comparator.comparing(Attributive::getAttrLevel));
        List<String> heads = new ArrayList<>();
        heads.add("序号");
        heads.add("物料描述");
        heads.add("分类编码");
        heads.add("分类名称");
        for (Attributive attributive : attributiveList) {
            heads.add(attributive.getAttrCode() + "-" + attributive.getAttrName());
        }
        return heads;
    }


    @Override
    public void export(NeedsRequestQueryDTO query, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Page<NeedsRequestListVO> queryPage = new Page<>(-1, -1);
        IPage<NeedsRequestListVO> page = getNeedsRequest(queryPage, query);
        List<NeedsRequestListVO> list = page.getRecords();
        List<NeedsRequestExportVO> exportList = new ArrayList<>();
        if (!list.isEmpty()) {
            list.forEach(needsRequestListVO -> {
                NeedsRequestExportVO exportVO = new NeedsRequestExportVO();
                BeanUtil.copyProperties(needsRequestListVO, exportVO);
                exportVO.setSubmitState(NeedRequestAuditEnum.fromCode(needsRequestListVO.getSubmitState()).getDesc());//审核状态
                exportList.add(exportVO);
            });
        }
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resp, "采购申请表" + ".xlsx");
        //导出到excel
        Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("采购申请表", "数据"),
                NeedsRequestExportVO.class, exportList);
        //写入信息
        workbook.write(outputStream);
    }

    @Override
    public List<RequestEditInfoVO> queryBusinessChangeInfoById(Long id) {
        LambdaQueryWrapper<NeedsRequestEditLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(NeedsRequestEditLog::getNeedsRequestId, id).orderByDesc(NeedsRequestEditLog::getEditDate);
        List<NeedsRequestEditLog> logs = needsRequestEditLogService.list(queryWrapper);
        List<RequestEditInfoVO> editInfoVos = new ArrayList<>();
        try {
            editInfoVos = CompareEdit.compareMultipleChangeRecords(logs);
        } catch (IllegalAccessException e) {
            log.error("系统异常: {}", e);
            throw new ValidateCodeException("系统异常,请联系管理员");
        }
        return editInfoVos;
    }

    @Override
    public List<CategoryNeedsRequestDTO> getNeedsRequestListByCategoryRemote(CategoryNeedsRequestQuery query) {
        return needsRequestMapper.getNeedsRequestListByCategoryRemote(query);
    }

    @Override
    public List<SysDept> getDept() {
        R<List<SysDept>> deptResult = remoteDeptService.getBelongBureauDeptBranchDept(SecurityUtils.getUser().getDeptId(), SecurityConstants.FROM_IN);
        if (deptResult == null || CommonConstants.FAIL.equals(deptResult.getCode())) {
            throw new ValidateCodeException("部门数据有问题!");
        }
        List<SysDept> deptList = deptResult.getData();
        if (deptList.isEmpty()) {
            throw new ValidateCodeException("部门数据为空!");
        }
        return deptResult.getData();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<String> getAlphaCode(NeedsRequestAlphaQueryDTO queryDTO) {
        //校验提报单号在数据库是否存在
        NeedsRequest current = checkNeedsRequest(queryDTO.getId());
        //对待更新对象进行赋值
        NeedsRequest update = new NeedsRequest();
        NeedsRequestAddDTO dto = new NeedsRequestAddDTO();
        BeanUtil.copyProperties(queryDTO, dto);
        setJson(dto);
        //待更新字段
        update.setId(dto.getId());
        update.setMdgCatCode(dto.getMdgCatCode());
        update.setMdgCategoryAttributiveJson(dto.getMdgCategoryAttributiveJson());
        getMdmAndMdgInfo(update);
        //校验商品必填项
        if (StringUtils.isNotBlank(dto.getMdgCatCode()) && StringUtils.isNotBlank(dto.getMdgCategoryAttributiveJson()) && !dto.getMdgCategoryAttributiveJson().contains(MDG_OTHER_STATUS_INDICATORS)) {
            // 批量获取mdg分类信息
            Map<String, CategoryVO> categoryMap = remoteCategoryService.getDetailBatchRemote(Collections.singletonList(dto.getMdgCatCode()), SecurityConstants.FROM_IN).getData();
            if (!isMdgInfoInvalid(update, categoryMap)) {
                //拼接短描述
                String description = queryDTO.getMdgShortDescription();
                //更新mdg特性信息
                updateNeedsRequestMdgAttr(dto, current.getId());
                Map<String, AlphaCodeLibrary> alphaMap = remoteAlphaCodeService.getAlphaCodeByDescription(Collections.singletonList(description), SecurityConstants.FROM_IN).getData();
                AlphaCodeLibrary alphaCodeLibrary = alphaMap.get(description);
                if (alphaCodeLibrary != null) {
                    //更新A码和短描述
                    baseMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
                            .set(NeedsRequest::getMdgShortDescription, description)
                            .set(NeedsRequest::getAlphaCode, alphaCodeLibrary.getAlphaCode())
                            .set(NeedsRequest::getAlphaWhetherFreeze, alphaCodeLibrary.getWhetherFreeze())
                            .set(NeedsRequest::getMdgCatCode, dto.getMdgCatCode())
                            .set(NeedsRequest::getMdgCatName, dto.getMdgCatName())
                            .set(NeedsRequest::getMdgCategoryAttributiveJson, dto.getMdgCategoryAttributiveJson())
                            .set(NeedsRequest::getMdgCategoryId, dto.getMdgCategoryId())
                            .set(NeedsRequest::getMdgUnit, dto.getMdgUnit())
                            .set(NeedsRequest::getMdgUnitCode, dto.getMdgUnitCode())
                            .set(NeedsRequest::getMdgInfo, update.getMdgInfo())
                            .set(NeedsRequest::getMdgCatCodeTop, update.getMdgCatCodeTop())
                            //更新条件
                            .eq(NeedsRequest::getId, dto.getId())
                    );
                    if ("1".equals(alphaCodeLibrary.getWhetherFreeze())) {
                        return R.failed(alphaCodeLibrary.getAlphaCode(), "当前A码已冻结！");
                    }
                    return R.ok(alphaCodeLibrary.getAlphaCode());
                } else {
                    //校验提报单号在RPA队列中是否存在，存在则不入队
                    checkAlphaCodeRecord(queryDTO.getId());
                    //更新短描述
                    baseMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
                            .set(NeedsRequest::getAlphaCode, null)
                            .set(NeedsRequest::getMdgShortDescription, description)
                            .set(NeedsRequest::getMdgCatCode, dto.getMdgCatCode())
                            .set(NeedsRequest::getMdgCatName, dto.getMdgCatName())
                            .set(NeedsRequest::getMdgCategoryAttributiveJson, dto.getMdgCategoryAttributiveJson())
                            .set(NeedsRequest::getMdgCategoryId, dto.getMdgCategoryId())
                            .set(NeedsRequest::getMdgUnit, dto.getMdgUnit())
                            .set(NeedsRequest::getMdgUnitCode, dto.getMdgUnitCode())
                            .set(NeedsRequest::getMdgInfo, update.getMdgInfo())
                            .set(NeedsRequest::getMdgCatCodeTop, update.getMdgCatCodeTop())
                            //更新条件
                            .eq(NeedsRequest::getId, dto.getId())
                    );
                    //插入rpa查询记录
                    NeedsRequestAlphaCodeRecord requestAlphaCodeRecord = new NeedsRequestAlphaCodeRecord();
                    requestAlphaCodeRecord.setNeedsRequestId(update.getId());
                    requestAlphaCodeRecord.setPurchaseRecord(current.getPurchaseRecord());
                    requestAlphaCodeRecord.setStartTime(LocalDateTime.now());
                    requestAlphaCodeRecord.setProdInfoDescription(description);
                    requestAlphaCodeRecord.setStatus("0");
                    needsRequestAlphaCodeRecordMapper.insert(requestAlphaCodeRecord);

                    JSONObject jsonObject = (JSONObject) JSON.toJSON(requestAlphaCodeRecord);
                    jsonObject.put("id", requestAlphaCodeRecord.getId() + "");
                    rabbitTemplate.convertAndSend(MqConstant.RPA_QUERY_ALPHA_QUEUE, jsonObject.toJSONString());
                    return R.failed("A码库未查到，rpa排队查询中！");
                }
            } else {
                return R.failed("mdg特性值有误！");
            }
        }
        return R.failed("mdg未选择,或mdg特性值选择了其他，请确认！");
    }

    @Override
    public R<String> generateShortDescription(MdgShortDescriptionDTO queryDTO) {
        //对待更新对象进行赋值
        NeedsRequest update = new NeedsRequest();
        NeedsRequestAddDTO dto = new NeedsRequestAddDTO();
        BeanUtil.copyProperties(queryDTO, dto);
        setJson(dto);
        //校验所需字段
        update.setMdgCatCode(dto.getMdgCatCode());
        update.setMdgCategoryAttributiveJson(dto.getMdgCategoryAttributiveJson());
        //校验商品必填项
        if (StringUtils.isNotBlank(dto.getMdgCatCode()) && StringUtils.isNotBlank(dto.getMdgCategoryAttributiveJson()) && !dto.getMdgCategoryAttributiveJson().contains(MDG_OTHER_STATUS_INDICATORS)) {
            // 批量获取mdg分类信息
            Map<String, CategoryVO> categoryMap = remoteCategoryService.getDetailBatchRemote(Collections.singletonList(dto.getMdgCatCode()), SecurityConstants.FROM_IN).getData();
            if (!isMdgInfoInvalid(update, categoryMap)) {
                CategoryVO categoryVO = categoryMap.get(dto.getMdgCatCode());
                //拼接短描述
                String description = joinMdgAttr(categoryVO, dto.getMdgAttributiveValueMemberList());
                return R.ok(description);
            } else {
                return R.failed("mdg特性值有误！");
            }
        }
        return R.failed("mdg未选择,或mdg特性值选择了其他，请确认！");
    }

    public void checkAlphaCodeRecord(Long needRequestId) {
        NeedsRequestAlphaCodeRecord needsRequestAlphaCodeRecord = needsRequestAlphaCodeRecordMapper.selectOne(Wrappers.<NeedsRequestAlphaCodeRecord>lambdaQuery()
                .eq(NeedsRequestAlphaCodeRecord::getNeedsRequestId, needRequestId)
                .eq(NeedsRequestAlphaCodeRecord::getStatus, "0")
                .last("limit 1")
        );
        if (needsRequestAlphaCodeRecord != null) {
            throw new ValidateCodeException("该提报单号在RPA查询队列已存在");
        }
    }

    public String joinMdgAttr(CategoryVO categoryVO, List<AttributiveValueMember> mdgAttributiveValueMemberList) {
        //规则字符串
        String attrRule = MyStringUtils.characterEscapeReplace(categoryVO.getCategoryAttributeRules());
        //替换特殊字符0
        attrRule = attrRule.replace(" ", ", ,");
        attrRule = attrRule.replace("-", ",-,");
        attrRule = attrRule.replace("*", ",*,");
        attrRule = attrRule.replace("&", ",&,");
        attrRule = attrRule.replace("~", ",~,");
        attrRule = attrRule.replace("/", ",/,");
        //分割规则对象
        String[] ruleStrList = attrRule.split(StrUtil.COMMA);
        //前端mdg数据处理
        Map<String, AttributiveValueMember> attrGroupMap = mdgAttributiveValueMemberList.stream().collect(Collectors.toMap(
                s -> String.valueOf(s.getAttrLevel()), Function.identity()));
        //短描述初始化
        StringBuilder description = new StringBuilder();
        //遍历组装
        for (String s : ruleStrList) {
            if ("0".equals(s)) {
                description.append(categoryVO.getCatName());
                continue;
            }
            AttributiveValueMember ab = attrGroupMap.get(s);
            if (ObjectUtil.isNotNull(ab)) {
                description.append(ab.getAttrValueDescriptionZh());
            } else {
                description.append(s);
            }
        }
        return description.toString();
    }


    public NeedsRequest checkNeedsRequest(Long needRequestId) {
        NeedsRequest current = this.baseMapper.selectById(needRequestId);
        if (current == null) {
            throw new ValidateCodeException("数据不存在！");
        }
        return current;
    }


    public List<Long> getMergeRequestIds(List<Long> requestIds, MergeLevelEnum mergeLevelEnum) {
        List<NeedsRequestMerge> mergeList = getMergeRequest(requestIds, mergeLevelEnum);
        List<Long> mergeRequestIds = new ArrayList<>();
        if (!mergeList.isEmpty()) {
            mergeRequestIds = mergeList.stream().map(NeedsRequestMerge::getMergedNeedRequestId).collect(Collectors.toList());
        }
        return mergeRequestIds;
    }

    public List<NeedsRequestMerge> getMergeRequest(List<Long> requestIds, MergeLevelEnum mergeLevelEnum) {
        //查询以前局级单位合并的所有数据
        Integer[] mergerLevel = null;
        switch (mergeLevelEnum) {
            case PURCHASE_MANAGER_MERGE_STATE:
                mergerLevel = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode()};
                break;
            case ONLINE_RETAILERS_MERGE_STATE_APPLY:
                mergerLevel = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(),
                        MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode(),
                        MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode()};
                break;
            default:
                throw new ValidateCodeException("未设置要查询的合并级别");
        }
        return needsRequestMergeMapper.selectAllMergedId(requestIds, Arrays.asList(mergerLevel));
    }

    /**
     * 是否需要多级审核
     *
     * @return
     */
    public String needLevelAudit() {
        List<SysDept> deptList = getDept();
        Integer regulationsDeptId = getRegulationsDeptId(deptList);
        List<RegulationsDivisionConfig> list = regulationsDivisionConfigMapper.selectList(Wrappers.<RegulationsDivisionConfig>lambdaQuery()
                .eq(RegulationsDivisionConfig::getRegulationsDeptId, regulationsDeptId)
        );
        if (list.isEmpty()) {
            return WhetherEnum.NO.getCode();
        }
        return WhetherEnum.YES.getCode();
    }

    public Integer getRegulationsDeptId(List<SysDept> deptList) {
        Integer regulationsDeptId = deptList.stream().filter(s -> DeptConstant.DEPT_TYPE_SECONDARY_UNIT.equals(s.getDeptType())).map(SysDept::getDeptId).findFirst().orElse(null);
        if (regulationsDeptId == null) {
            throw new ValidateCodeException("当前用户部门无二级单位，请检查配置!");
        }
        return regulationsDeptId;
    }

    /**
     * 对商品链接进行解码
     *
     * @param dto
     * @return
     */
    public void decodeReferenceGoodsLink(NeedsRequestAddDTO dto) {
        if (ObjectUtils.isEmpty(dto.getReferenceGoodsPrice())) {
            throw new ValidateCodeException("商品价格为空，该商品不可售！");
        }
        if (StringUtils.isBlank(dto.getProdInfoGoodsType())) {
            throw new ValidateCodeException("物资分类不能为空！");
        }
        if (StringUtils.isBlank(dto.getMdgCatCode())) {
            throw new ValidateCodeException("MDG编码不能为空！");
        }
        if (StringUtils.isNotBlank(dto.getReferenceGoodsLink())) {
            try {
                String value = Base64.decodeStr(dto.getReferenceGoodsLink());
                dto.setReferenceGoodsLink(value);
            } catch (Exception e) {
                R.failed(dto.getReferenceGoodsLink() + ": base64解码失败！");
            }
        }
    }


    /**
     * 校验mdg编码是否填写
     *
     * @param needsRequests 提报信息
     */
    public void checkMdgCodeExist(List<NeedsRequest> needsRequests) {
        List<String> purchaseRecords = new ArrayList<>();
        for (NeedsRequest needsRequest : needsRequests) {
            if (StringUtils.isBlank(needsRequest.getMdgCatCode())) {
                //提报单号为空，直接报错
                if (StringUtils.isBlank(needsRequest.getPurchaseRecord())) {
                    throw new ValidateCodeException("MDG编码不能为空！");
                }
                //提报单号不为空，提示提报单号
                else {
                    purchaseRecords.add(needsRequest.getPurchaseRecord());
                }
            }
        }
        if (!purchaseRecords.isEmpty()) {
            throw new ValidateCodeException("MDG编码不能为空!提报单号为：" + StringUtils.join(purchaseRecords, ","));
        }

    }

    @Override
    public void importStartPublicityUpdate(List<NeedsRequest> needsRequests) {
        saveOrUpdateBatch(needsRequests);
    }

    @Override
    public List<EvaluationReviewRecordVO> selectReviewRecord(OperationProductQuery query) {
        return baseMapper.selectReviewRecord(query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void aCodeFrozenStatusHandler(List<String> aCodes) {
        // 1.更新mdm标准商品库
        esCnpcMdmProductMapper.update(null, EsWrappers.lambdaUpdate(CnpcMdmProduct.class)
                .in(CnpcMdmProduct::getMdgSku, aCodes)
                .set(CnpcMdmProduct::getAlphaWhetherFreeze, "1")
        );
        // 2.处理未完结的业务数据
        needsRequestMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
                .notIn(NeedsRequest::getSubmitState, NeedRequestAuditEnum.HEADQUARTERS_STATE_CONFIRM)
                .in(NeedsRequest::getAlphaCode, aCodes)
                .set(NeedsRequest::getAlphaWhetherFreeze, "1")
        );
    }

    /**
     * 查询 管理小组，以及武装部所有的信息
     *
     * @param query
     * @return
     */
    @Override
    public List<EvaluationReviewRecordVO> selectArmedForcesReviewRecord(OperationProductQuery query) {
        return baseMapper.selectArmedForcesReviewRecord(query);
    }
}
