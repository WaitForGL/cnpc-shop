package com.cnpc.shop.mdgcode.controller;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.annotation.Inner;
import com.cnpc.shop.mdgcode.common.FileUtils;
import com.cnpc.shop.mdgcode.dto.alphacode.AlphaCodeLibraryAddDTO;
import com.cnpc.shop.mdgcode.entity.AlphaCodeLibrary;
import com.cnpc.shop.mdgcode.query.alphacode.AlphaCodeLibraryExportQuery;
import com.cnpc.shop.mdgcode.query.alphacode.AlphaCodeLibraryQuery;
import com.cnpc.shop.mdgcode.service.AlphaCodeLibraryService;
import com.cnpc.shop.mdgcode.util.MyStringUtils;
import com.cnpc.shop.mdgcode.vo.alphacode.AlphaCodeAttrValueVO;
import com.cnpc.shop.mdgcode.vo.alphacode.AlphaCodeLibraryExportVO;
import com.cnpc.shop.mdgcode.vo.alphacode.ImportAlphaCodeLibraryResult;
import com.cnpc.shop.standardcommodity.dto.needsrequestimport.ImportNeedsRequestError;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.Value;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.Size;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * A码库
 *
 * @author yangmingquan
 * @date 2025-06-23 11:17:15
 */
@RestController
@AllArgsConstructor
@RequestMapping("/alphaCodeLibrary")
@Api(value = "alphaCodeLibrary", tags = "A码库管理")
public class AlphaCodeLibraryController {

    private final AlphaCodeLibraryService alphaCodeLibraryService;

    /**
     * 分页查询
     *
     * @param page  分页对象
     * @param query A码库
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    public R getAlphaCodePage(Page<AlphaCodeLibrary> page, AlphaCodeLibraryQuery query) {
        return R.ok(alphaCodeLibraryService.getAlphaCodePage(page, query));
    }


    /**
     * 通过id查询A码库
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/getById/{id}")
    public R<AlphaCodeLibrary> getById(@PathVariable("id") Long id) {
        return R.ok(alphaCodeLibraryService.getById(id));
    }

    /**
     * 通过短描述查询A码库
     *
     * @param descriptionList id
     * @return R
     */
    @ApiOperation(value = "通过短描述查询A码库", notes = "通过短描述查询A码库")
    @PostMapping("/getAlphaCodeByDescription")
    @Inner
    public R<Map<String, AlphaCodeLibrary>> getAlphaCodeByDescription(@RequestBody List<String> descriptionList) {
        if (descriptionList == null || descriptionList.isEmpty()) {
            return R.ok(new HashMap<>());
        }
        List<String> queryDescriptionList = new ArrayList<>();
        for (String description : descriptionList) {
            queryDescriptionList.add(MyStringUtils.characterEscapeReplace(description));
        }
        List<AlphaCodeLibrary> alphaCodeLibraries = alphaCodeLibraryService.list(Wrappers.lambdaQuery(AlphaCodeLibrary.class)
                .in(AlphaCodeLibrary::getAlphaDescription, queryDescriptionList)
        );
        Map<String, AlphaCodeLibrary> map = alphaCodeLibraries.stream().collect(
                Collectors.toMap(AlphaCodeLibrary::getAlphaDescription, Function.identity(),
                        //只保留一个
                        (existing, replacement) -> existing));
        return R.ok(map);
    }

    /**
     * 新增A码库
     *
     * @param dto A码库
     * @return R
     */
    @ApiOperation(value = "新增A码库", notes = "新增A码库")
    @SysLog("新增A码库")
    @PostMapping("add")
    public R<Boolean> save(@RequestBody @Validated AlphaCodeLibraryAddDTO dto) {

        return R.ok(alphaCodeLibraryService.add(dto));
    }

    /**
     * 修改A码库
     *
     * @param dto A码库
     * @return R
     */
    @ApiOperation(value = "修改A码库", notes = "修改A码库")
    @SysLog("修改A码库")
    @PutMapping("update")
    public R<Boolean> updateById(@RequestBody @Validated AlphaCodeLibraryAddDTO dto) {
        AlphaCodeLibrary current = alphaCodeLibraryService.getById(dto.getId());
        if (current == null) {
            throw new ValidateCodeException("A码不存在!");
        }
        AlphaCodeLibrary update = new AlphaCodeLibrary();
        BeanUtil.copyProperties(dto, update);
        return R.ok(alphaCodeLibraryService.updateById(update));
    }

    /**
     * 通过id删除A码库
     *
     * @param ids id
     * @return R
     */
    @ApiOperation(value = "通过id删除A码库", notes = "通过id删除A码库")
    @SysLog("通过id删除A码库")
    @DeleteMapping("/delete")
    public R<Boolean> removeById(@RequestBody @Validated @Size(min = 1, message = "id集合不能为空!") List<Long> ids) {
        return R.ok(alphaCodeLibraryService.removeByIds(ids));
    }


    //    @ApiOperation(value = "池外商品导入", notes = "池外商品导入")
//    @SysLog("池外商品导入")
//    @PostMapping("/importNoGoodsProduct")
//    public R<ImportNeedsRequestAddResult> importNoGoodsProduct(@RequestPart("fileName")String fileName, @RequestPart("file") MultipartFile upload) throws Exception {
//        ImportNeedsRequestAddResult result = needsRequestImportService.importNoGoodsProduct(upload,fileName);
//        return R.ok(result);
//    }
//    /**
//     * A码库导出
//     * @param dto  错误信息dto
//     * @param req  请求
//     * @param resp  响应
//     * @throws IOException
//     */
//    @ApiOperation(value = "A码库导出", notes = "A码库导出")
//    @PostMapping("/errorExport")
//    @SysLog("池外商品导入错误信息导出")
//    public void errorExport(@RequestBody NeedsRequestErrorDTO dto, HttpServletRequest req, HttpServletResponse resp) throws IOException{
//        //初始化文件下载
//        OutputStream outputStream = FileUtils.initDownload(req, resp, "池外商品导入错误信息表" + ".xlsx");
//        //初始化
//        if(ObjectUtil.isNull(dto.getErrorList())){
//            dto.setErrorList(new ArrayList<>());
//        }
//        //导出到excel
//        ExportParams exportParams = new ExportParams();
//        exportParams.setSheetName("数据");
//        Workbook workbook = ExcelExportUtil.exportExcel(exportParams,
//                ImportNeedsRequestError.class, dto.getErrorList());
//        //写入信息
//        workbook.write(outputStream);
//    }
//
    @ApiOperation(value = "A码库导入", notes = "A码库导入")
    @SysLog("A码库导入")
    @PostMapping("/import")
    public R<ImportAlphaCodeLibraryResult> importAlphaCodeLibrary(@RequestPart("file") MultipartFile upload) throws Exception {
        String fileName = upload.getOriginalFilename();
        ImportAlphaCodeLibraryResult result = alphaCodeLibraryService.importAlphaCodeLibrary(upload, fileName);
        return R.ok(result);
    }


    /**
     * A码库导出
     *
     * @param query 查询参数
     * @param req   请求
     * @param resp  响应
     * @throws IOException
     */
    @ApiOperation(value = "A码库导出", notes = "A码库导出")
    @PostMapping("/export")
    @SysLog("池外商品导入错误信息导出")
    public void errorExport(@RequestBody AlphaCodeLibraryExportQuery query, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resp, "A码库" + ".xlsx");

        List<AlphaCodeLibraryExportVO> exports = alphaCodeLibraryService.getAlphaCodeSimpleMdg(query);

        //导出到excel
        ExportParams exportParams = new ExportParams();
        exportParams.setSheetName("数据");
        Workbook workbook = ExcelExportUtil.exportExcel(exportParams, AlphaCodeLibraryExportVO.class, exports);
        //写入信息
        workbook.write(outputStream);
    }

    @ApiOperation(value = "根据A码获取特性明细", notes = "根据A码获取特性明细")
    @GetMapping("/getAlphaCodeAttrValue")
    public R<AlphaCodeAttrValueVO> getAlphaCodeAttrValue(String alphaCode){
        AlphaCodeAttrValueVO valueVo = null;
        try{
            valueVo = alphaCodeLibraryService.getAlphaCodeAttrValue(alphaCode);
        }catch (Exception e){
            return R.ok(null);
        }
        return R.ok(valueVo);
    }
}
