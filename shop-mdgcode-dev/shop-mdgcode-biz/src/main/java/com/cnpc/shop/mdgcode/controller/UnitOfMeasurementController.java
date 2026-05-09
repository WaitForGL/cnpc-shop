package com.cnpc.shop.mdgcode.controller;

import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.mdgcode.dto.UnitOfMeasurementDTO;
import com.cnpc.shop.mdgcode.dto.importparam.UnitOfMeasurementImport;
import com.cnpc.shop.mdgcode.entity.UnitOfMeasurement;
import com.cnpc.shop.mdgcode.query.UnitOfMeasurementQuery;
import com.cnpc.shop.mdgcode.service.UnitOfMeasurementService;
import com.cnpc.shop.mdgcode.vo.UnitOfMeasurementVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


/**
 * 计量单位信息表
 *
 * @author yangmingquan
 * @date 2024-12-26 15:13:45
 */
@RestController
@AllArgsConstructor
@RequestMapping("/unitOfMeasurement" )
@Api(value = "unitOfMeasurement", tags = "计量单位信息表管理")
public class UnitOfMeasurementController {

    private final  UnitOfMeasurementService unitOfMeasurementService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param unitOfMeasurementQuery 查询条件
     * @return IPage<UnitOfMeasurementVO>
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    public R<IPage<UnitOfMeasurementVO>> getUnitOfMeasurementPage(Page<UnitOfMeasurement> page, UnitOfMeasurementQuery unitOfMeasurementQuery) {
        return R.ok(unitOfMeasurementService.pageList(page, unitOfMeasurementQuery));
    }


    /**
     * 通过id查询计量单位信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/getById/{id}" )
    public R<UnitOfMeasurementVO> getById(@PathVariable("id" ) Long id) {
        return R.ok(unitOfMeasurementService.getUnitById(id));
    }

    /**
     * 获取计量单位列表
     * @param unitOfMeasurementQuery 查询条件
     * @return R
     */
    @ApiOperation(value = "获取计量单位列表", notes = "获取计量单位列表")
    @PostMapping("/getList" )
    public R<List<UnitOfMeasurementVO>> getList(@RequestBody UnitOfMeasurementQuery unitOfMeasurementQuery) {
        return R.ok(unitOfMeasurementService.getList(unitOfMeasurementQuery));
    }

    /**
     * 通过描述获取计量单位列表
     * @param description 计量单位描述
     * @return List<UnitOfMeasurementVO>
     */
    @ApiOperation(value = "通过描述获取计量单位列表", notes = "通过描述获取计量单位列表")
    @GetMapping("/getListByName" )
    public R<List<UnitOfMeasurementVO>> getListByName(@RequestParam("description") String description) {
        return R.ok(unitOfMeasurementService.getListByName(description));
    }

    /**
     * 新增计量单位信息表
     * @param unitOfMeasurementDTO 计量单位信息表
     * @return R
     */
    @ApiOperation(value = "新增计量单位信息表", notes = "新增计量单位信息表")
    @SysLog("新增计量单位信息表" )
    @PostMapping("/save")
    public R<Boolean> save(@RequestBody UnitOfMeasurementDTO unitOfMeasurementDTO) {
        return R.ok(unitOfMeasurementService.saveUnitOfMeasurement(unitOfMeasurementDTO));
    }

    /**
     * 修改计量单位信息表
     * @param unitOfMeasurementDTO 计量单位信息表
     * @return R
     */
    @ApiOperation(value = "修改计量单位信息表", notes = "修改计量单位信息表")
    @SysLog("修改计量单位信息表" )
    @PostMapping("/update")
    public R<Boolean> updateById(@RequestBody UnitOfMeasurementDTO unitOfMeasurementDTO) {
        return R.ok(unitOfMeasurementService.updateUnitOfMeasurement(unitOfMeasurementDTO));
    }

    /**
     * 通过id删除计量单位信息表
     * @param unitOfMeasurementDTO id
     * @return R
     */
    @ApiOperation(value = "通过id删除计量单位信息表", notes = "通过id删除计量单位信息表")
    @SysLog("通过id删除计量单位信息表" )
    @PostMapping("/remove" )
    public R<Boolean> removeById(@RequestBody UnitOfMeasurementDTO unitOfMeasurementDTO) {
        return R.ok(unitOfMeasurementService.removeUnitOfMeasurement(unitOfMeasurementDTO));
    }

    /**
     * 计量单位导入
     * @param upload 导入的文件
     * @return R
     */
    @ApiOperation(value = "计量单位导入", notes = "计量单位导入")
    @PostMapping("/importUnit")
    public R<Boolean> importUnit(@RequestParam("file") MultipartFile upload){
        try {
            //导入参数
            ImportParams importParams = new ImportParams();
            //校验设置
            importParams.setNeedVerify(true);
            //读取excel数据
            ExcelImportResult<UnitOfMeasurementImport> result = ExcelImportUtil.importExcelMore(upload.getInputStream(), UnitOfMeasurementImport.class, importParams);
            //导入
            List<UnitOfMeasurementImport> list = result.getList();
            if (ObjectUtil.isEmpty(list)){
                return R.failed();
            }
            return R.ok(unitOfMeasurementService.importUnit(list));
        }catch (Exception e){
            return R.failed(e.getMessage());
        }
    }
}
