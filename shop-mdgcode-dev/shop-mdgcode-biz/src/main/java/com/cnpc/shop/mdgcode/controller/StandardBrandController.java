package com.cnpc.shop.mdgcode.controller;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.mdgcode.common.FileUtils;
import com.cnpc.shop.mdgcode.dto.StandardBrandDTO;
import com.cnpc.shop.mdgcode.dto.importparam.StandardBrandImport;
import com.cnpc.shop.mdgcode.entity.StandardBrand;
import com.cnpc.shop.mdgcode.query.StandardBrandExportQuery;
import com.cnpc.shop.mdgcode.query.StandardBrandQuery;
import com.cnpc.shop.mdgcode.service.StandardBrandService;
import com.cnpc.shop.mdgcode.vo.StandardBrandExportVO;
import com.cnpc.shop.mdgcode.vo.StandardBrandVO;
import org.apache.poi.ss.usermodel.Workbook;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;


/**
 * 标准库品牌编码
 *
 * @author yangmingquan
 * @date 2024-12-28 17:42:47
 */
@RestController
@AllArgsConstructor
@RequestMapping("/standardbrand" )
@Api(value = "standardbrand", tags = "标准库品牌编码管理")
public class StandardBrandController {

    private final  StandardBrandService standardBrandService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param standardBrandQuery 搜索条件
     * @return IPage<StandardBrand>
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    public R<IPage<StandardBrandVO>> getStandardBrandPage(Page<StandardBrand> page, StandardBrandQuery standardBrandQuery) {
        return R.ok(standardBrandService.pageList(page, standardBrandQuery));
    }

    /**
     * 列表查询
     * @param standardBrandQuery 搜索条件
     * @return List<StandardBrand>
     */
    @ApiOperation(value = "列表查询", notes = "列表查询")
    @PostMapping("/getList" )
    public R<List<StandardBrandVO>> getList(@RequestBody StandardBrandQuery standardBrandQuery) {
        return R.ok(standardBrandService.getList(standardBrandQuery));
    }

    /**
     * 通过品牌名查询列表
     * @param brandName 品牌名称
     * @return List<StandardBrand>
     */
    @ApiOperation(value = "通过品牌名查询列表", notes = "通过品牌名查询列表")
    @GetMapping("/getListByName" )
    public R<List<StandardBrandVO>> getListByName(@RequestParam("brandName") String brandName) {
        return R.ok(standardBrandService.getListByName(brandName));
    }


    /**
     * 通过id查询标准库品牌编码
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/getById/{id}" )
    public R<StandardBrandVO> getById(@PathVariable("id" ) Long id) {
        return R.ok(standardBrandService.getStandardBrandById(id));
    }

    /**
     * 新增标准库品牌编码
     * @param standardBrandDTO 标准库品牌编码
     * @return R
     */
    @ApiOperation(value = "新增标准库品牌编码", notes = "新增标准库品牌编码")
    @SysLog("新增标准库品牌编码" )
    @PostMapping("/save")
    public R<Boolean> save(@RequestBody StandardBrandDTO standardBrandDTO) {
        return R.ok(standardBrandService.saveStandardBrand(standardBrandDTO));
    }

    /**
     * 修改标准库品牌编码
     * @param standardBrandDTO 标准库品牌编码
     * @return R
     */
    @ApiOperation(value = "修改标准库品牌编码", notes = "修改标准库品牌编码")
    @SysLog("修改标准库品牌编码" )
    @PostMapping("/update")
    public R<Boolean> updateById(@RequestBody StandardBrandDTO standardBrandDTO) {
        return R.ok(standardBrandService.updateStandardBrandById(standardBrandDTO));
    }

    /**
     * 通过id删除标准库品牌编码
     * @param standardBrandDTO id
     * @return R
     */
    @ApiOperation(value = "通过id删除标准库品牌编码", notes = "通过id删除标准库品牌编码")
    @SysLog("通过id删除标准库品牌编码" )
    @PostMapping("/remove" )
    public R<Boolean> removeById(@RequestBody StandardBrandDTO standardBrandDTO) {
        return R.ok(standardBrandService.removeById(standardBrandDTO.getId()));
    }

    /**
     * 品牌编码导入
     * @param upload 上传的文件
     * @return R
     */
    @ApiOperation(value = "品牌编码导入", notes = "品牌编码导入")
    @PostMapping("/importBrand")
    public R<Boolean> importBrand(@RequestParam("file") MultipartFile upload){
        try {
            //导入参数
            ImportParams importParams = new ImportParams();
            //校验设置
            importParams.setNeedVerify(true);
            //读取excel数据
            ExcelImportResult<StandardBrandImport> result = ExcelImportUtil.importExcelMore(upload.getInputStream(), StandardBrandImport.class, importParams);
            //导入
            List<StandardBrandImport> list = result.getList();
            if (ObjectUtil.isEmpty(list)){
                return R.failed();
            }
            return R.ok(standardBrandService.importBrand(list));
        }catch (Exception e){
            return R.failed(e.getMessage());
        }
    }

    /**
     * 导出品牌编码
     *
     * @param standardBrandExportQuery 要导出的id列表
     * @throws IOException IO异常
     */
    @ApiOperation(value = "导出品牌编码", notes = "导出品牌编码")
    @PostMapping("/export")
    public void export(@RequestBody StandardBrandExportQuery standardBrandExportQuery, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resp, "品牌编码明细" + ".xlsx");
        List<StandardBrandExportVO> list = standardBrandService.getExportList(standardBrandExportQuery);
        //导出到excel
        Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("品牌编码明细", "数据"),
                StandardBrandExportVO.class, list);
        //写入信息
        workbook.write(outputStream);
    }

}
