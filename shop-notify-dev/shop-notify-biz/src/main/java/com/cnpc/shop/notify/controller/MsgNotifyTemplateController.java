package com.cnpc.shop.notify.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.dto.UserInfo;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.notify.entity.MsgNotifyTemplate;
import com.cnpc.shop.notify.service.MsgNotifyTemplateService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 私有消息通知模板表
 *
 * @author yangmingquan
 * @date 2021-06-21 17:46:37
 */
@RestController
@AllArgsConstructor
@RequestMapping("/msgnotifytemplate" )
@Api(value = "msgnotifytemplate", tags = "私有消息通知模板表管理")
public class MsgNotifyTemplateController {

    private final  MsgNotifyTemplateService msgNotifyTemplateService;

    private final RemoteUserService remoteUserService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param msgNotifyTemplate 私有消息通知模板表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('notify_msgnotifytemplate_list')" )
    public R getMsgNotifyTemplatePage(Page page, MsgNotifyTemplate msgNotifyTemplate) {
		Page resultPage = msgNotifyTemplateService.page(page, Wrappers.<MsgNotifyTemplate>lambdaQuery()
				.like(StrUtil.isNotBlank(msgNotifyTemplate.getTemplateCode()), MsgNotifyTemplate::getTemplateCode, msgNotifyTemplate.getTemplateCode())
				.like(StrUtil.isNotBlank(msgNotifyTemplate.getTitle()), MsgNotifyTemplate::getTitle, msgNotifyTemplate.getTitle())
				.orderByDesc(MsgNotifyTemplate::getCreatedTime));
		List<MsgNotifyTemplate> list = resultPage.getRecords();
		return R.ok(resultPage);
    }


    /**
     * 通过id查询私有消息通知模板表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('notify_msgnotifytemplate_detail')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(msgNotifyTemplateService.getById(id));
    }

    /**
     * 新增私有消息通知模板表
     * @param msgNotifyTemplate 私有消息通知模板表
     * @return R
     */
    @ApiOperation(value = "新增私有消息通知模板表", notes = "新增私有消息通知模板表")
    @SysLog("新增私有消息通知模板表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('notify_msgnotifytemplate_add')" )
    public R save(@RequestBody MsgNotifyTemplate msgNotifyTemplate) {
        return R.ok(msgNotifyTemplateService.save(msgNotifyTemplate));
    }

    /**
     * 修改私有消息通知模板表
     * @param msgNotifyTemplate 私有消息通知模板表
     * @return R
     */
    @ApiOperation(value = "修改私有消息通知模板表", notes = "修改私有消息通知模板表")
    @SysLog("修改私有消息通知模板表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('notify_msgnotifytemplate_edit')" )
    public R updateById(@RequestBody MsgNotifyTemplate msgNotifyTemplate) {
        return R.ok(msgNotifyTemplateService.updateById(msgNotifyTemplate));
    }

    /**
     * 通过id删除私有消息通知模板表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除私有消息通知模板表", notes = "通过id删除私有消息通知模板表")
    @SysLog("通过id删除私有消息通知模板表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('notify_msgnotifytemplate_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(msgNotifyTemplateService.removeById(id));
    }

	/**
	 * 检查消息模板是否唯一
	 *
	 * @param templateCode 模板代码
	 * @return {@link R}
	 */
	@ApiOperation(value = "检查消息模板是否唯一",notes = "检查消息模板是否唯一")
	@GetMapping("/checkTemplateCode")
	public R checkTemplateCode(@RequestParam("templateCode")String templateCode){
		MsgNotifyTemplate msgNotifyTemplate = msgNotifyTemplateService.getOne(Wrappers.<MsgNotifyTemplate>lambdaQuery().eq(MsgNotifyTemplate::getTemplateCode, templateCode));
		return R.ok(ObjectUtil.isEmpty(msgNotifyTemplate));
	}

}
