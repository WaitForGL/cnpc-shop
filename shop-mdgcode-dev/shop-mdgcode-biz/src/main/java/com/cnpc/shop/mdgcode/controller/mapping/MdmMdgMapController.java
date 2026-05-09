package com.cnpc.shop.mdgcode.controller.mapping;

import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.mdgcode.dto.mapping.MdmMdgMapDTO;
import com.cnpc.shop.mdgcode.entity.mapping.MdmMdgMap;
import com.cnpc.shop.mdgcode.query.mapping.MdgCategoryTreeQuery;
import com.cnpc.shop.mdgcode.query.mapping.MdmCategoryTreeQuery;
import com.cnpc.shop.mdgcode.service.mapping.MdmMdgMapService;
import com.cnpc.shop.mdgcode.vo.mapping.MdgCategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCategoryTreeVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * MDG分类与MDM分类映射
 *
 * @author yangmingquan
 * @date 2024-11-14 09:56:41
 */
@RestController
@AllArgsConstructor
@RequestMapping("/mdmMdgMap" )
@Api(value = "mdmMdgMap", tags = "MDG分类与MDM分类映射")
public class MdmMdgMapController {

    private final MdmMdgMapService mdmMdgMapService;

    /**
     * 新增MDG与MDM映射
     * @param mdmMdgMapDTO 新增MDG与MDM映射
     * @return R
     */
    @ApiOperation(value = "新增MDG与MDM映射", notes = "新增MDG与MDM映射")
    @SysLog("新增MDG与MDM映射" )
    @PostMapping("/save")
    public R<Boolean> saveDetails(@RequestBody MdmMdgMapDTO mdmMdgMapDTO) {
        return R.ok(mdmMdgMapService.saveDetails(mdmMdgMapDTO));
    }

    /**
     * 查询MDG分类树
     * @param mdgCategoryTreeQuery 查询对象
     * @return List<ThirdPartyCategoryTreeVO> 第三方商品结构树
     */
    @ApiOperation(value = "查询MDG分类树", notes = "查询MDG分类树")
    @GetMapping("/getMdgCategoryTree" )
    public R<List<MdgCategoryTreeVO>> getMdgCategoryTree(MdgCategoryTreeQuery mdgCategoryTreeQuery) {
        return R.ok(mdmMdgMapService.getMdgCategoryTree(mdgCategoryTreeQuery));
    }

    /**
     * 查询MDM分类树
     * @param mdmCategoryTreeQuery 查询对象
     * @return List<MdmCategoryTreeVO> MDM分类结构树
     */
    @ApiOperation(value = "查询MDM分类树", notes = "查询MDM分类树")
    @GetMapping("/getMdmCategoryTree" )
    public R<List<MdmCategoryTreeVO>> getThirdPartyTree(MdmCategoryTreeQuery mdmCategoryTreeQuery) {
        return R.ok(mdmMdgMapService.getMdmCategoryTree(mdmCategoryTreeQuery));
    }

    /**
     * 查询MDG分类树-用于搜索条件
     * @param mdgCategoryTreeQuery 查询对象
     * @return List<ThirdPartyCategoryTreeVO> 第三方商品结构树
     */
    @ApiOperation(value = "查询MDG分类树-用于搜索条件", notes = "查询MDG分类树-用于搜索条件")
    @GetMapping("/getMdgCategoryTreeForSearch" )
    public R<List<MdgCategoryTreeVO>> getMdgCategoryTreeForSearch(MdgCategoryTreeQuery mdgCategoryTreeQuery) {
        return R.ok(mdmMdgMapService.getMdgCategoryTreeForSearch(mdgCategoryTreeQuery));
    }

    /**
     * 查询MDM分类树-用于搜索条件
     * @param mdmCategoryTreeQuery 查询对象
     * @return List<MdmCategoryTreeVO> MDM分类结构树
     */
    @ApiOperation(value = "查询MDM分类树-用于搜索条件", notes = "查询MDM分类树-用于搜索条件")
    @GetMapping("/getMdmCategoryTreeForSearch" )
    public R<List<MdmCategoryTreeVO>> getThirdPartyTreeForSearch(MdmCategoryTreeQuery mdmCategoryTreeQuery) {
        return R.ok(mdmMdgMapService.getMdmCategoryTreeForSearch(mdmCategoryTreeQuery));
    }

    /**
     * 删除关联关系
     * @param mdmMdgMap 关联对象
     * @return R
     */
    @ApiOperation(value = "删除关联关系", notes = "删除关联关系")
    @SysLog("删除关联关系" )
    @PostMapping("/removeByMdmCode" )
    public R<Boolean> removeConnection(@RequestBody MdmMdgMap mdmMdgMap) {
        return R.ok(mdmMdgMapService.removeConnection(mdmMdgMap));
    }

    /**
     * 获取与给定MDM分类关联的MDG分类列表
     * @param mdgCategoryTreeQuery 查询条件
     * @return R
     */
    @ApiOperation(value = "获取与给定MDM关联的MDG分类列表", notes = "获取与给定MDM关联的MDG分类列表")
    @GetMapping("/getMdgCategoryList" )
    public R<List<MdgCategoryTreeVO>> getMdgCategoryList(MdgCategoryTreeQuery mdgCategoryTreeQuery) {
        return R.ok(mdmMdgMapService.getMdgCategoryList(mdgCategoryTreeQuery));
    }

}
