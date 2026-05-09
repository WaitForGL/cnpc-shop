package com.cnpc.shop.admin.controller;

import com.cnpc.shop.admin.api.dto.UserGroupDTO;
import com.cnpc.shop.admin.api.dto.UserNumberDTO;
import com.cnpc.shop.admin.api.entity.SysUserGroup;
import com.cnpc.shop.admin.api.vo.GroupVO;
import com.cnpc.shop.admin.api.vo.UserNumberVO;
import com.cnpc.shop.admin.service.SysUserGroupService;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.annotation.Inner;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 用户组表
 *
 * @author yangmingquan
 * @date 2023-07-20 16:47:56
 */
@RestController
@AllArgsConstructor
@RequestMapping("/sysusergroup" )
@Api(value = "sysusergroup", tags = "用户组表管理")
public class SysUserGroupController {

    private final  SysUserGroupService sysUserGroupService;

    /**
     * 查询可用用户组集合
     * @param groupName     用户组名称
     * @return              用户组列表
     */
    @ApiOperation(value = "查询", notes = "分页查询")
    @GetMapping("/userGroup/availableList" )
    public R<List<SysUserGroup>> availableList(String groupName) {
        return R.ok(sysUserGroupService.availableList(groupName));
    }

    /**
     * 查询用户组集合
     * @param groupName     用户组名称
     * @return              用户组列表
     */
    @ApiOperation(value = "查询", notes = "分页查询")
    @GetMapping("/userGroup/list" )
    public R<List<SysUserGroup>> getSysUserGroupPage(String groupName) {
        return R.ok(sysUserGroupService.listUserGroup(groupName));
    }

    /**
     * 新增用户组表
     * @param userGroupDTO 用户组DTO
     * @return R
     */
    @ApiOperation(value = "新增用户组表", notes = "新增用户组表")
    @SysLog("新增用户组表" )
    @PostMapping("/saveGroup")
    public R<Boolean> saveGroup(@RequestBody UserGroupDTO userGroupDTO) {
        return R.ok(sysUserGroupService.saveGroup(userGroupDTO));
    }

    /**
     * 修改用户组表
     * @param userGroupDTO 用户组表
     * @return R
     */
    @ApiOperation(value = "修改用户组表", notes = "修改用户组表")
    @SysLog("修改用户组表" )
    @PutMapping("/updateGroup")
    public R<Boolean> updateGroupById(@RequestBody UserGroupDTO userGroupDTO) {
        return R.ok(sysUserGroupService.updateGroupById(userGroupDTO));
    }

    /**
     * 通过id删除用户组表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除用户组表", notes = "通过id删除用户组表")
    @SysLog("通过id删除用户组表" )
    @DeleteMapping("/deleteGroup/{id}" )
    public R<Boolean> deleteGroupById(@PathVariable String id) {
        return R.ok(sysUserGroupService.deleteGroupById(id));
    }

    /**
     * 通过id查询用户组表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询用户组表", notes = "通过id查询用户组表")
    @SysLog("通过id查询用户组表" )
    @GetMapping("/getGroup/{id}" )
    public R<GroupVO> getGroupById(@PathVariable String id) {
        return R.ok(sysUserGroupService.getGroupById(id));
    }

    /**
     * 通过ids查询用户组内用户人数
     * @param userNumberDTO 根据不同情况查询用户数DTO
     * @return R            用户人数
     */
    @ApiOperation(value = "通过id查询用户组表", notes = "通过id查询用户组表")
    @SysLog("通过id查询用户组表" )
    @GetMapping("/getGroupUserNumByIds" )
    public R<UserNumberVO> getGroupUserNumByIds(@Validated UserNumberDTO userNumberDTO) {
        return R.ok(sysUserGroupService.getGroupUserNumByIds(userNumberDTO));
    }

    /**
     * 通过ids查询用户组内用户人数(内部调用)
     * @param userNumberDTO 根据不同情况查询用户数DTO
     * @return R            用户人数
     */
    @Inner(value = false)
    @PostMapping("/getGroupUserByIdsFeign" )
    public R<UserNumberVO> getGroupUserByIdsFeign(@RequestBody UserNumberDTO userNumberDTO) {
        return R.ok(sysUserGroupService.getGroupUserNumByIds(userNumberDTO));
    }
}
