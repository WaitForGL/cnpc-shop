package com.cnpc.shop.mdgcode.controller.mapping;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.annotation.Inner;
import com.cnpc.shop.mdgcode.dto.mapping.UserMdmMapDTO;
import com.cnpc.shop.mdgcode.entity.mapping.UserMdmMap;
import com.cnpc.shop.mdgcode.query.mapping.MdmCategoryTreeQuery;
import com.cnpc.shop.mdgcode.query.mapping.UserQuery;
import com.cnpc.shop.mdgcode.service.mapping.UserMdmMapService;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCatVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.mapping.SysUserVO;
import com.cnpc.shop.mdgcode.vo.mapping.UserMdmMapBatchDelVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


/**
 * 电商运营专员与MDM分类映射管理表
 *
 * @author yangmingquan
 * @date 2024-12-26 15:12:20
 */
@RestController
@AllArgsConstructor
@RequestMapping("/userMdmMap" )
@Api(value = "userMdmMap", tags = "电商运营专员与MDM分类映射管理表管理")
public class UserMdmMapController {

    private final UserMdmMapService userMdmMapService;

    /**
     * 查询电商运营专员列表
     * @param userQuery 查询对象
     * @return List<SysUserVO>
     */
    @ApiOperation(value = "查询电商运营专员列表", notes = "查询电商运营专员列表")
    @GetMapping("/getUserList" )
    public R<List<SysUserVO>> getUserList(UserQuery userQuery) {
        return R.ok(userMdmMapService.getUserList(userQuery));
    }

    /**
     * 获取MDM分类树
     * @param mdmCategoryTreeQuery 查询对象，用户id
     * @return List<MdmCategoryTreeVO>
     */
    @ApiOperation(value = "获取MDM分类树", notes = "获取MDM分类树")
    @GetMapping("/getMdmTree" )
    public R<List<MdmCategoryTreeVO>> getMdmTree(MdmCategoryTreeQuery mdmCategoryTreeQuery) {
        return R.ok(userMdmMapService.getMdmTree(mdmCategoryTreeQuery));
    }

    /**
     * 远程接口通过用户id获取MDM分类列表
     * @param userId 用户id
     * @return List<MdmCatVO>
     */
    @ApiOperation(value = "远程接口通过用户id获取MDM分类列表", notes = "远程接口通过用户id获取MDM分类列表")
    @Inner
    @GetMapping("/getListByUserId" )
    public R<List<MdmCatVO>> getListByUserId(@RequestParam("userId") Integer userId) {
        return R.ok(userMdmMapService.getListByUserId(userId));
    }

    /**
     * 远程接口通过用户id列表获取MDM分类Map
     * @param userIds 用户id列表
     * @return Map<Integer, List<MdmCatVO>>
     */
    @ApiOperation(value = "远程接口通过用户id列表获取MDM分类Map", notes = "远程接口通过用户id列表获取MDM分类Map")
    @Inner
    @GetMapping("/getMapByUserIds" )
    public R<Map<Integer, List<UserMdmMap>>> getMapByUserIds(@RequestParam("userIds") List<Integer> userIds) {
        return R.ok(userMdmMapService.getMapByUserIds(userIds));
    }

    /**
     * 新增用户/MDM关联
     * @param userMdmMapDTO 用户id
     * @return Boolean
     */
    @ApiOperation(value = "新增用户/MDM关联", notes = "新增用户/MDM关联")
    @SysLog("新增用户/MDM关联")
    @PostMapping("/save" )
    public R<Boolean> saveMap(@RequestBody UserMdmMapDTO userMdmMapDTO) {
        return R.ok(userMdmMapService.saveMap(userMdmMapDTO));
    }

    /**
     * 删除用户/MDM关联
     * @param userMdmMap 要删除的对象
     * @return Boolean
     */
    @ApiOperation(value = "删除用户/MDM关联", notes = "删除用户/MDM关联")
    @SysLog("删除用户/MDM关联")
    @PostMapping("/remove" )
    public R<Boolean> removeMap(@RequestBody UserMdmMap userMdmMap) {
        return R.ok(userMdmMapService.remove(Wrappers.<UserMdmMap>lambdaQuery()
                .eq(UserMdmMap::getUserId, userMdmMap.getUserId())
                .eq(UserMdmMap::getMdmCode, userMdmMap.getMdmCode())));
    }

    /**
     * 批量删除用户/MDM关联
     * @param userMdmMapBatchDelVO 删除条件
     * @return Boolean
     */
    @ApiOperation(value = "批量删除用户/MDM关联", notes = "批量删除用户/MDM关联")
    @SysLog("批量删除用户/MDM关联")
    @PostMapping("/removeBatch" )
    public R<Boolean> removeMapBatch(@RequestBody UserMdmMapBatchDelVO userMdmMapBatchDelVO) {
        return R.ok(userMdmMapService.removeBatch(userMdmMapBatchDelVO));
    }

}
