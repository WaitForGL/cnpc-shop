package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.entity.CnpcSupplierSku;
import com.cnpc.shop.standardcommodity.query.MdmProductEsQuery;
import com.cnpc.shop.standardcommodity.service.CnpcSupplierSkuService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 标准商品与供应商SKU对应关系
 * @author wq
 * @date 2025-12-24
 */
@RestController
@AllArgsConstructor
@RequestMapping("/cnpcSupplierSku")
@Api(value = "cnpcSupplierSku", tags = "标准商品与供应商SKU对应关系")
public class CnpcSupplierSkuController {

    private final CnpcSupplierSkuService cnpcSupplierSkuService;

    /**
     * 根据CNPC编码查询供应商SKU列表
     * @param page 分页信息
     * @param cnpcCode CNPC编码
     * @return 供应商SKU列表
     */
    @ApiOperation(value = "根据CNPC编码查询供应商SKU列表", notes = "根据CNPC编码查询供应商SKU列表")
    @GetMapping("/listByCnpcCode/{cnpcCode}")
    public R<IPage<CnpcSupplierSku>> listByCnpcCode(Page<CnpcSupplierSku> page, @PathVariable("cnpcCode") String cnpcCode) {
        return R.ok(cnpcSupplierSkuService.listByCnpcCode(page, cnpcCode));
    }

    /**
     * 更新供应商SKU
     * @param cnpcSupplierSku 供应商SKU
     * @return 结果
     */
    @ApiOperation(value = "更新供应商SKU", notes = "更新供应商SKU")
    @PostMapping("/update")
    public R<Object> update(@RequestBody CnpcSupplierSku cnpcSupplierSku){
        cnpcSupplierSkuService.update(cnpcSupplierSku);
        return R.ok();
    }

    /**
     * 删除供应商SKU
     * @param id 主键
     * @return 结果
     */
    @ApiOperation(value = "删除供应商SKU", notes = "删除供应商SKU")
    @PostMapping("/delete/{id}")
    public R<Object> delete(@PathVariable("id") Long id){
        cnpcSupplierSkuService.delete(id);
        return R.ok();
    }

    /**
     * 导入供应商SKU
     * @param file 文件
     * @return 结果
     */
    @ApiOperation(value = "导入供应商SKU", notes = "导入供应商SKU")
    @PostMapping("/import")
    public R<Object> importSku(@RequestParam("file") MultipartFile file) throws IOException {
        cnpcSupplierSkuService.importSku(file);
        return R.ok();
    }

    /**
     * 导出供应商SKU
     * @param query 查询条件
     * @param req 请求
     * @param resp 响应
     * @throws IOException IO异常
     */
    @ApiOperation(value = "导出供应商SKU", notes = "导出供应商SKU")
    @PostMapping("/export")
    public void exportSku(@RequestBody MdmProductEsQuery query, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        cnpcSupplierSkuService.exportSku(query, req, resp);
    }
}
