package com.cnpc.shop.purchaseorder.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.purchaseorder.annotation.PreventDuplicateSubmit;
import com.cnpc.shop.purchaseorder.dto.retrievemoney.AllocationRetrieveMoneyDTO;
import com.cnpc.shop.purchaseorder.dto.retrievemoney.RetrieveMoneyAddDTO;
import com.cnpc.shop.purchaseorder.entity.SeRetrieveMoney;
import com.cnpc.shop.purchaseorder.query.retrievemoney.RetrieveMoneyQuery;
import com.cnpc.shop.purchaseorder.service.SeRetrieveMoneyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


/**
 * 回款单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@RestController
@AllArgsConstructor
@RequestMapping("/seRetrieveMoney")
@Api(value = "seRetrieveMoney", tags = "回款单管理")
public class SeRetrieveMoneyController {

    private final SeRetrieveMoneyService seRetrieveMoneyService;

    /**
     * 分页查询
     *
     * @param page  分页对象
     * @param query 回款单
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    public R<IPage<SeRetrieveMoney>> getSeRetrieveMoneyPage(Page<SeRetrieveMoney> page, RetrieveMoneyQuery query) {
        return R.ok(seRetrieveMoneyService.getSeRetrieveMoneyPage(page, query));
    }


    /**
     * 通过id查询回款单
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/getById/{id}")
    public R<SeRetrieveMoney> getRetrieveById(@PathVariable("id") Long id) {
        return R.ok(seRetrieveMoneyService.getRetrieveById(id));
    }

    /**
     * 新增回款单
     *
     * @param dto 回款单入参
     * @return R
     */
    @ApiOperation(value = "新增回款单", notes = "新增回款单")
    @SysLog("新增回款单")
    @PostMapping("save")
    @PreventDuplicateSubmit(prefix = "/purchaseOrder/seRetrieveMoney/save")
    public R<Boolean> saveRetrieveMoney(@RequestBody @Validated RetrieveMoneyAddDTO dto) {
        return R.ok(seRetrieveMoneyService.saveRetrieveMoney(dto));
    }

    /**
     * 修改回款单
     *
     * @param seRetrieveMoney 回款单
     * @return R
     */
    @ApiOperation(value = "修改回款单", notes = "修改回款单")
    @SysLog("修改回款单")
    @PostMapping("update")
    @PreventDuplicateSubmit(prefix = "/purchaseOrder/seRetrieveMoney/update")
    public R<Boolean> updateById(@RequestBody SeRetrieveMoney seRetrieveMoney) {
        return R.ok(seRetrieveMoneyService.updateRetrieveById(seRetrieveMoney));
    }

    /**
     * 通过id删除回款单
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除回款单", notes = "通过id删除回款单")
    @SysLog("通过id删除回款单")
    @DeleteMapping("/deleteById/{id}")
    @PreventDuplicateSubmit(prefix = "/purchaseOrder/seRetrieveMoney/deleteById")
    public R<Boolean> deleteById(@PathVariable Long id) {
        return R.ok(seRetrieveMoneyService.deleteById(id));
    }

    /**
     * 分配回款
     *
     * @param dto 回款单
     * @return R
     */
    @ApiOperation(value = "分配回款", notes = "分配回款")
    @SysLog("分配回款")
    @PostMapping("allocationRetrieveMoney")
    @PreventDuplicateSubmit(prefix = "/purchaseOrder/seRetrieveMoney/allocationRetrieveMoney")
    public R<Boolean> allocationRetrieveMoney(@RequestBody @Validated AllocationRetrieveMoneyDTO dto) {
        return R.ok(seRetrieveMoneyService.allocationRetrieveMoney(dto));
    }

}
