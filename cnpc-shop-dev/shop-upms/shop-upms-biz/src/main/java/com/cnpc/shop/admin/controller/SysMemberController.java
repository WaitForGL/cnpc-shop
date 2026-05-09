package com.cnpc.shop.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.dto.GroupDeptDTO;
import com.cnpc.shop.admin.api.dto.SaveSysMemberDTO;
import com.cnpc.shop.admin.api.dto.SysMemberDTO;
import com.cnpc.shop.admin.api.entity.SysMember;
import com.cnpc.shop.admin.api.vo.GroupDeptOrUserVO;
import com.cnpc.shop.admin.api.vo.SysMemberVO;
import com.cnpc.shop.admin.service.SysMemberService;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 用户组成员表
 *
 * @author yangmingquan
 * @date 2023-07-20 16:47:56
 */
@RestController
@AllArgsConstructor
@RequestMapping("/sysmember" )
@Api(value = "sysmember", tags = "用户组成员表管理")
public class SysMemberController {

    private final  SysMemberService sysMemberService;


    /**
     * 通过id获得用户组信息
     * @param page  分页参数
     * @param sysMemberDTO 用户组DTO
     * @return R
     */
    @ApiOperation(value = "通过id获得用户组信息", notes = "通过id获得用户组信息")
    @SysLog("通过id获得用户组信息" )
    @GetMapping("/getGroupUserOrDept" )
    public R<IPage<SysMember>> getGroup(Page<SysMember> page , SysMemberDTO sysMemberDTO) {
        return R.ok(sysMemberService.getGroup(page,sysMemberDTO));
    }

    /**
     * 删除用户组用户或者部门
     * @param ids  用户组内id
     * @return R
     */
    @ApiOperation(value = "删除用户组用户或者部门", notes = "删除用户组用户或者部门")
    @SysLog("删除用户组用户或者部门" )
    @PostMapping("/deleteUserOrUpdate" )
    public R<Boolean> deleteUserOrUpdate(@RequestBody List<String> ids) {
        return R.ok(sysMemberService.deleteUserOrUpdate(ids));
    }

    /**
     * 通过id获得用户组内部门集合
     * @param id  用户组id
     * @return R
     */
    @ApiOperation(value = "通过id获得用户组内部门集合", notes = "通过id获得用户组内部门集合")
    @SysLog("通过id获得用户组内部门集合" )
    @GetMapping("/getGroupDeptList/{id}" )
    public R<List<GroupDeptDTO>> getGroupDeptList(@PathVariable String id) {
        return R.ok(sysMemberService.getGroupDeptList(id));
    }

    /**
     * 通过id查询用户组内成员信息
     * @param id  用户组id
     * @return R
     */
    @ApiOperation(value = "通过id查询用户组内成员信息", notes = "通过id查询用户组内成员信息")
    @SysLog("通过id获得用户组信息" )
    @GetMapping("/getSysMemberById/{id}" )
    public R<SysMemberVO> getSysMemberById(@PathVariable String id) {
        return R.ok(sysMemberService.getSysMemberById(id));
    }

    /**
     * 新增用户组成员
     * @param saveSysMemberDTO  用户组成员DTO
     * @return R
     */
    @ApiOperation(value = "新增用户组成员", notes = "新增用户组成员")
    @SysLog("新增用户组成员" )
    @PostMapping("/saveGroupUserOrDept" )
    public R<Boolean> saveGroupUserOrDept(@RequestBody SaveSysMemberDTO saveSysMemberDTO) {
        return R.ok(sysMemberService.saveGroupUserOrDept(saveSysMemberDTO));
    }

    /**
     * 统计用户组内部门人数和部门数
     * @param id  用户组id
     * @return R
     */
    @ApiOperation(value = "统计用户组内部门人数和部门数", notes = "统计用户组内部门人数和部门数")
    @SysLog("通过id获得用户组信息" )
    @GetMapping("/statisticsDeptOrUser/{id}" )
    public R<GroupDeptOrUserVO> statisticsDeptOrUser(@PathVariable String id) {
        return R.ok(sysMemberService.statisticsDeptOrUser(id));
    }

}
