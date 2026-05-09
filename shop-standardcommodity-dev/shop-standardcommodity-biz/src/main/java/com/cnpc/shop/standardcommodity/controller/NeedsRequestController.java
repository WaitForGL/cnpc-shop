package com.cnpc.shop.standardcommodity.controller;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.annotation.Inner;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.common.FileUtils;
import com.cnpc.shop.standardcommodity.dto.CategoryNeedsRequestDTO;
import com.cnpc.shop.standardcommodity.dto.alphacoderecord.AlphaCodeRecordUpdateDTO;
import com.cnpc.shop.standardcommodity.dto.needsrequest.MdgShortDescriptionDTO;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestAddDTO;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestAlphaQueryDTO;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestQueryDTO;
import com.cnpc.shop.standardcommodity.dto.needsrequestimport.ImportNeedsRequestAddResult;
import com.cnpc.shop.standardcommodity.dto.needsrequestimport.ImportNeedsRequestError;
import com.cnpc.shop.standardcommodity.dto.needsrequestimport.NeedsRequestErrorDTO;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestAlphaCodeRecord;
import com.cnpc.shop.standardcommodity.enums.NeedRequestAuditEnum;
import com.cnpc.shop.standardcommodity.query.CategoryNeedsRequestQuery;
import com.cnpc.shop.standardcommodity.query.MdgCategoryExportQuery;
import com.cnpc.shop.standardcommodity.service.NeedsRequestAlphaCodeRecordService;
import com.cnpc.shop.standardcommodity.service.NeedsRequestImportService;
import com.cnpc.shop.standardcommodity.service.NeedsRequestService;
import com.cnpc.shop.standardcommodity.vo.ProductInMdmInfoVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestVO;
import com.cnpc.shop.standardcommodity.vo.needsrequestlog.RequestEditInfoVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


/**
 * 采购需求管理-需求申请
 *
 * @author liuxingtao
 * @date 2024-11-15 10:22:23
 */
@RestController
@AllArgsConstructor
@RequestMapping("/needsRequest")
@Api(value = "needsRequest", tags = "采购需求管理-需求申请")
public class NeedsRequestController {


    private final NeedsRequestService needsRequestService;

    private final NeedsRequestImportService needsRequestImportService;
    private final NeedsRequestAlphaCodeRecordService needsRequestAlphaCodeRecordService;

    /**
     * 分页查询
     *
     * @param page         分页对象
     * @param needsRequest 采购申请表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    public R<IPage<NeedsRequestListVO>> getNeedsRequestPage(Page<NeedsRequestListVO> page, @Validated NeedsRequestQueryDTO needsRequest) {
        return R.ok(needsRequestService.getNeedsRequestPage(page, needsRequest));
    }

    /**
     * 查询业务人员暂存商品数量
     *
     * @return
     */
    @ApiOperation(value = "查询业务人员暂存商品数量", notes = "查询业务人员暂存商品数量")
    @GetMapping("/selectCountTemp")
    public R<Integer> selectCountTemp() {
        Integer num = needsRequestService.count(Wrappers.lambdaQuery(NeedsRequest.class)
                .eq(NeedsRequest::getCreatedBy, SecurityUtils.getUser().getUsername())
                .eq(NeedsRequest::getSubmitState, NeedRequestAuditEnum.STATE_UNCOMMITTED.getCode()));
        return R.ok(num);
    }

    /**
     * 通过id查询详情
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询详情", notes = "通过id查询详情")
    @GetMapping("/getById")
    public R<NeedsRequestVO> getById(@RequestParam Long id) {
        return R.ok(needsRequestService.getNeedsRequestById(id));
    }

    /**
     * 采购申请信息导出
     *
     * @param query
     * @param req
     * @param resp
     * @throws IOException
     */
    @ApiOperation(value = "采购申请信息导出", notes = "采购申请信息导出")
    @SysLog("采购申请信息导出")
    @PostMapping("/export")
    public void export(@RequestBody NeedsRequestQueryDTO query, HttpServletRequest req, HttpServletResponse resp) throws Exception {
        needsRequestService.export(query, req, resp);
    }

    /**
     * 新增
     *
     * @param dto
     * @return R
     */
    @ApiOperation(value = "新增", notes = "新增")
    @SysLog("新增")
    @PostMapping("/save")
    public R<Object> save(@RequestBody NeedsRequestAddDTO dto) {
        return R.ok(needsRequestService.add(dto));
    }

    /**
     * 修改
     *
     * @return R
     */
    @ApiOperation(value = "修改", notes = "修改")
    @SysLog("修改")
    @PostMapping("update")
    public R<Object> updateById(@RequestBody NeedsRequestAddDTO dto) {
        return R.ok(needsRequestService.updateNeedsRequestById(dto));
    }

    /**
     * 生成短描述
     *
     * @return R
     */
    @ApiOperation(value = "生成短描述", notes = "生成短描述")
    @SysLog("生成短描述")
    @PostMapping("generateShortDescription")
    public R<String> generateShortDescription(@RequestBody @Validated MdgShortDescriptionDTO dto) {
        return needsRequestService.generateShortDescription(dto);
    }

    /**
     * 查询A码
     *
     * @return R
     */
    @ApiOperation(value = "查询A码", notes = "查询A码")
    @SysLog("查询A码")
    @PostMapping("getAlphaCode")
    public R<String> getAlphaCode(@RequestBody @Validated NeedsRequestAlphaQueryDTO dto) {
        return needsRequestService.getAlphaCode(dto);
    }

    /**
     * 查询提报单号是否在RPA队列
     *
     * @return R
     */
    @ApiOperation(value = "查询提报单号是否在RPA队列", notes = "查询提报单号是否在RPA队列")
    @SysLog("查询提报单号是否在RPA队列")
    @GetMapping("getAlphaCodeInQueue")
    public R<Integer> getAlphaCodeInQueue(Long id) {
        NeedsRequestAlphaCodeRecord needsRequestAlphaCodeRecord = needsRequestAlphaCodeRecordService.getOne(Wrappers.<NeedsRequestAlphaCodeRecord>lambdaQuery()
                .eq(NeedsRequestAlphaCodeRecord::getNeedsRequestId, id)
                .eq(NeedsRequestAlphaCodeRecord::getStatus, "0")
                .last("limit 1")
        );
        if (needsRequestAlphaCodeRecord == null) {
            R.ok("");
        }
        int num = needsRequestAlphaCodeRecordService.count(Wrappers.<NeedsRequestAlphaCodeRecord>lambdaQuery()
                .le(NeedsRequestAlphaCodeRecord::getStartTime, needsRequestAlphaCodeRecord.getStartTime())
                .eq(NeedsRequestAlphaCodeRecord::getStatus, "0")
                .ne(NeedsRequestAlphaCodeRecord::getId, needsRequestAlphaCodeRecord.getId())
        );
        return R.ok(num + 1);
    }

    /**
     * 修改
     *
     * @return R
     */
    @ApiOperation(value = "修改mdg特性值", notes = "修改mdg特性值")
    @SysLog("修改mdg特性值")
    @PostMapping("updateMdgCategoryAttributive")
    public R<Object> updateMdgCategoryAttributive(@RequestBody NeedsRequestAddDTO dto) {
        if (null == dto.getId()) {
            return R.failed("id不能为空");
        }
        if (null == dto.getMdgAttributiveValueMemberList() || dto.getMdgAttributiveValueMemberList().isEmpty()) {
            return R.failed("mdg信息不能为空!");
        }
        return R.ok(needsRequestService.updateMdgCategoryAttributive(dto));
    }

    /**
     * 修改A码
     *
     * @return R
     */
    @ApiOperation(value = "修改A码", notes = "修改A码")
    @SysLog("修改A码")
    @Inner(value = false)
    @PostMapping("updateAlphaCode")
    public R<Boolean> updateAlphaCode(@RequestBody AlphaCodeRecordUpdateDTO dto) {
        return needsRequestAlphaCodeRecordService.updateAlphaCode(dto);
    }

    /**
     * 提交审核
     *
     * @param ids
     * @return
     */
    @ApiOperation(value = "提交审核", notes = "提交审核")
    @SysLog("提交审核")
    @PostMapping("/submit")
    public R<List<ProductInMdmInfoVO>> submit(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return R.failed();
        }
        return needsRequestService.submit(ids);
    }

    /**
     * 取消采购
     *
     * @param requestIds
     * @return R
     */
    @ApiOperation(value = "取消采购", notes = "取消采购")
    @SysLog("取消采购")
    @PostMapping("/cancel")
    public R<Boolean> cancel(@Validated @RequestBody @NotNull @Size(min = 1) List<Long> requestIds) {
        List<NeedsRequest> needsRequests = needsRequestService.list(Wrappers.<NeedsRequest>lambdaQuery()
                .eq(NeedsRequest::getSubmitState, NeedRequestAuditEnum.STATE_UNCOMMITTED.getCode())
                .in(NeedsRequest::getId, requestIds)
        );
        if (needsRequests.size() != requestIds.size()) {
            return R.failed("数据不存在或已过期，请刷新后重试");
        }
        LambdaUpdateWrapper<NeedsRequest> wrapper = Wrappers.<NeedsRequest>lambdaUpdate()
                .in(NeedsRequest::getId, requestIds)
                .eq(NeedsRequest::getSubmitState, NeedRequestAuditEnum.STATE_UNCOMMITTED.getCode())
                //取消后状态
                .set(NeedsRequest::getSubmitState, NeedRequestAuditEnum.STATE_CANCELLED.getCode())
                //更新时间
                .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
                //更新人
                .set(NeedsRequest::getUpdatedBy, SecurityUtils.getUser().getUsername());
        return R.ok(needsRequestService.update(wrapper));
    }

    /**
     * 保存并提交
     *
     * @param dto 提报id
     * @return R
     */
    @ApiOperation(value = "保存并提交", notes = "保存并提交")
    @SysLog("保存并提交")
    @PostMapping("/saveAndSubmit")
    public R<List<String>> saveAndSubmit(@RequestBody @Validated NeedsRequestAddDTO dto) {
        return needsRequestService.saveAndSubmit(dto);
    }

    /**
     * 电商采购申请查看变更信息
     *
     * @param id
     * @return R
     */
    @ApiOperation(value = "电商采购申请查看变更信息", notes = "电商采购申请查看变更信息")
    @SysLog("电商采购申请查看变更信息")
    @GetMapping("/queryBusinessChangeInfoById")
    public R<List<RequestEditInfoVO>> queryBusinessChangeInfoById(@RequestParam("needRequestId") Long id) {
        List<RequestEditInfoVO> editListVOS = needsRequestService.queryBusinessChangeInfoById(id);
        return R.ok(editListVOS);
    }

    /**
     * 远程接口-通过第三方分类，MDM分类，MDG三者中的两者确定是否有相关提报及其状态
     *
     * @param query 查询条件
     * @return R<List < CategoryNeedsRequestDTO>>
     */
    @Inner
    @ApiOperation(value = "远程接口-通过第三方分类，MDM分类，MDG三者中的两者确定是否有相关提报及其状态", notes = "远程接口-通过第三方分类，MDM分类，MDG三者中的两者确定是否有相关提报及其状态")
    @PostMapping("/getNeedsRequestListByCategoryRemote")
    public R<List<CategoryNeedsRequestDTO>> getNeedsRequestListByCategoryRemote(@RequestBody CategoryNeedsRequestQuery query) {
        return R.ok(needsRequestService.getNeedsRequestListByCategoryRemote(query));
    }

    /**
     * 按照MDG分类情况导出
     *
     * @param query 导出查询条件
     * @param req   Request
     * @param resp  Response
     * @throws IOException
     */
    @ApiOperation(value = "按照MDG分类情况导出", notes = "按照MDG分类情况导出")
    @SysLog("按照MDG分类情况导出")
    @PostMapping("/exportMdg")
    public void exportMdg(@RequestBody MdgCategoryExportQuery query, HttpServletRequest req, HttpServletResponse resp) {
        needsRequestService.exportMdg(query, req, resp);
    }

    @ApiOperation(value = "更新基准价", notes = "更新基准价")
    @SysLog("更新基准价")
    @PostMapping("/updateBasePriceById")
    public R<Boolean> updateBasePriceById(@RequestBody NeedsRequest needsRequest) {
        if (needsRequest.getId() == null || ObjectUtils.isEmpty(needsRequest.getBasePrice())) {
            return R.failed("价格不能为空！");
        }
        NeedsRequest update = new NeedsRequest();
        update.setId(needsRequest.getId());
        update.setBasePrice(needsRequest.getBasePrice());
        needsRequestService.updateById(update);
        return R.ok(Boolean.TRUE);
    }

    /**
     * 查看最终主数据信息
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "查看最终主数据信息", notes = "查看最终主数据信息")
    @GetMapping("/getFinalMainById")
    public R<NeedsRequestVO> getFinalMainById(@RequestParam Long id) {
        return R.ok(needsRequestService.getFinalMainById(id));
    }

    @ApiOperation(value = "池外商品导入", notes = "池外商品导入")
    @SysLog("池外商品导入")
    @PostMapping("/importNoGoodsProduct")
    public R<ImportNeedsRequestAddResult> importNoGoodsProduct(@RequestPart("fileName") String fileName, @RequestPart("file") MultipartFile upload) throws Exception {
        ImportNeedsRequestAddResult result = needsRequestImportService.importNoGoodsProduct(upload, fileName);
        return R.ok(result);
    }


    /**
     * 池外商品导入错误信息导出
     *
     * @param dto  错误信息dto
     * @param req  请求
     * @param resp 响应
     * @throws IOException
     */
    @ApiOperation(value = "池外商品导入错误信息导出", notes = "池外商品导入错误信息导出")
    @PostMapping("/errorExport")
    @SysLog("池外商品导入错误信息导出")
    public void errorExport(@RequestBody NeedsRequestErrorDTO dto, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resp, "池外商品导入错误信息表" + ".xlsx");
        //初始化
        if (ObjectUtil.isNull(dto.getErrorList())) {
            dto.setErrorList(new ArrayList<>());
        }
        //导出到excel
        ExportParams exportParams = new ExportParams();
        exportParams.setSheetName("数据");
        Workbook workbook = ExcelExportUtil.exportExcel(exportParams,
                ImportNeedsRequestError.class, dto.getErrorList());
        //写入信息
        workbook.write(outputStream);
    }

    /**
     * 远程接口-处理A码冻结状态
     *
     * @param aCodes a码List
     * @return R<Void>
     */
    @Inner(value = false)
    @ApiOperation(value = "远程接口-处理A码冻结状态", notes = "远程接口-处理A码冻结状态")
    @PostMapping("/aCodeFrozenStatusHandler")
    public R<Void> aCodeFrozenStatusHandler(@RequestBody List<String> aCodes) {
        needsRequestService.aCodeFrozenStatusHandler(aCodes);
        return R.ok();
    }
}
