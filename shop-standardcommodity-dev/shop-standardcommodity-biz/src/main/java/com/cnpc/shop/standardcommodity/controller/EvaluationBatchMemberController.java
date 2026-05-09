package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.entity.EvaluationBatchMember;
import com.cnpc.shop.standardcommodity.service.EvaluationBatchMemberService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 评审批次成员表
 *
 * @author yangmingquan
 * @date 2025-02-19 08:45:35
 */
@RestController
@AllArgsConstructor
@RequestMapping("/evaluationbatchmember" )
@Api(value = "evaluationbatchmember", tags = "评审批次成员表管理")
public class EvaluationBatchMemberController {

    private final EvaluationBatchMemberService evaluationBatchMemberService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param evaluationBatchMember 评审批次成员表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    public R<Page<EvaluationBatchMember>> getEvaluationBatchMemberPage(Page<EvaluationBatchMember> page, EvaluationBatchMember evaluationBatchMember) {
        return R.ok(evaluationBatchMemberService.page(page, Wrappers.query(evaluationBatchMember)));
    }

    /**
     * 查看专家意见
     *
     * @param batchCode 评审批次号
     * @return R<Boolean>
     */
    @ApiOperation(value = "查看专家意见", notes = "查看专家意见")
    @GetMapping("/getBatchSuggestion")
    public R<List<EvaluationBatchMember>> getBatchSuggestion(String batchCode) {
        return R.ok(evaluationBatchMemberService.list(Wrappers.<EvaluationBatchMember>lambdaQuery()
                .eq(EvaluationBatchMember::getEvaluationBatchCode, batchCode))
        );
    }

    /**
     * 查看登陆人自己的-专家意见
     *
     * @param batchCode 评审批次号
     * @return R<Boolean>
     */
    @ApiOperation(value = "查看登陆人自己的-专家意见", notes = "查看登陆人自己的-专家意见")
    @GetMapping("/getSelfBatchSuggestion")
    public R<EvaluationBatchMember> getSelfBatchSuggestion(String batchCode) {
        return R.ok(evaluationBatchMemberService.getOne(Wrappers.<EvaluationBatchMember>lambdaQuery()
                .eq(EvaluationBatchMember::getUserName, SecurityUtils.getUser().getUsername())
                .eq(EvaluationBatchMember::getEvaluationBatchCode, batchCode)
                .last(" limit 1 "))
        );
    }

    /**
     * 通过id查询评审批次成员表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    public R<EvaluationBatchMember> getById(@PathVariable("id" ) Long id) {
        return R.ok(evaluationBatchMemberService.getById(id));
    }

    /**
     * 新增评审批次成员表
     * @param evaluationBatchMember 评审批次成员表
     * @return R
     */
    @ApiOperation(value = "新增评审批次成员表", notes = "新增评审批次成员表")
    @SysLog("新增评审批次成员表" )
    @PostMapping
    public R<Object> save(@RequestBody EvaluationBatchMember evaluationBatchMember) {
        return R.ok(evaluationBatchMemberService.save(evaluationBatchMember));
    }

    /**
     * 修改评审批次成员表
     * @param evaluationBatchMember 评审批次成员表
     * @return R
     */
    @ApiOperation(value = "修改评审批次成员表", notes = "修改评审批次成员表")
    @SysLog("修改评审批次成员表" )
    @PutMapping
    public R<Object> updateById(@RequestBody EvaluationBatchMember evaluationBatchMember) {
        return R.ok(evaluationBatchMemberService.updateById(evaluationBatchMember));
    }

    /**
     * 通过id删除评审批次成员表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除评审批次成员表", notes = "通过id删除评审批次成员表")
    @SysLog("通过id删除评审批次成员表" )
    @DeleteMapping("/{id}" )
    public R<Object> removeById(@PathVariable Long id) {
        return R.ok(evaluationBatchMemberService.removeById(id));
    }

}
