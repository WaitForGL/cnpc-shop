package com.cnpc.shop.standardcommodity.controller;

import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.purchaseorder.vo.SeReconciliationOrderImportVO;
import com.cnpc.shop.standardcommodity.dto.EquipmentApprovedDTO;
import com.cnpc.shop.standardcommodity.listener.ExcelBatchReadListener;
import com.cnpc.shop.standardcommodity.query.EquipmentApprovedQuery;
import com.cnpc.shop.standardcommodity.service.EquipmentApprovedService;
import com.cnpc.shop.standardcommodity.vo.EquipmentApprovedExportVO;
import com.cnpc.shop.standardcommodity.vo.EquipmentApprovedVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

/**
 * @author gongzhenhuan
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/equipmentApproved")
@Api(value = "equipmentApproved", tags = "物装部通过")
public class EquipmentApprovedController {

    private EquipmentApprovedService equipmentApprovedService;

    /**
     * 分页查询
     * @param page           分页对象
     * @param equipmentApprovedQuery 查询条件
     * @return 分页结果
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @PostMapping("/page")
    public R<IPage<EquipmentApprovedVO>> pageList(Page<EquipmentApprovedVO> page, EquipmentApprovedQuery equipmentApprovedQuery) {
        return R.ok(equipmentApprovedService.pageList(page, equipmentApprovedQuery));
    }

    /**
     * 批量通过
     * @param equipmentApprovedDTO 通过对象
     * @return 成功标识
     */
    @ApiOperation(value = "批量通过", notes = "批量通过")
    @PostMapping("/approveBatch")
    public R<Boolean> approveBatch(@RequestBody EquipmentApprovedDTO equipmentApprovedDTO) {
        return R.ok(equipmentApprovedService.approveBatch(equipmentApprovedDTO));
    }

    /**
     * 导出
     * @param query 查询条件
     * @param resp response
     */
    @ApiOperation(value = "导出", notes = "导出")
    @PostMapping("/export")
    public void export(@RequestBody @Validated EquipmentApprovedQuery query, HttpServletResponse resp) {
        equipmentApprovedService.export(query, resp);
    }

    @SneakyThrows
    @ApiOperation(value = "导入", notes = "导入")
    @PostMapping("/import")
    public R<Boolean> importFile(@RequestParam("file") MultipartFile file) {
        try {
//            //导入参数
//            ImportParams importParams = new ImportParams();
//            //校验设置
//            importParams.setNeedVerify(true);
//            //读取excel数据
//            ExcelImportResult<EquipmentApprovedExportVO> result = ExcelImportUtil.importExcelMore(file.getInputStream(), EquipmentApprovedExportVO.class, importParams);
//            //导入
//            List<EquipmentApprovedExportVO> list = result.getList();
            List<EquipmentApprovedExportVO> list = new ArrayList<>();
            // 读取excel文件数据
                EasyExcelFactory.read(file.getInputStream(), EquipmentApprovedExportVO.class, new ExcelBatchReadListener<EquipmentApprovedExportVO>(list::addAll))
                        .ignoreEmptyRow(true)     // 跳过空行
                        .useScientificFormat(false)// 禁用科学计数法
                        .headRowNumber(1)      // 标题行位置
                        .sheet(0)         // 读取第一个sheet
                        .doRead();

            if (ObjectUtil.isEmpty(list)) {
                return R.failed("无导入成功的数据！");
            }
            return R.ok(equipmentApprovedService.importFile(list));
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return R.failed(e.getMessage());
        }
    }
}
