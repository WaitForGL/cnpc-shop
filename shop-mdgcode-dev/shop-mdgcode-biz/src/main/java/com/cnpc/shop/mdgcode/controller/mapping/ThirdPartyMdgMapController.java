package com.cnpc.shop.mdgcode.controller.mapping;

import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.mdgcode.dto.mapping.MdgThirdPartyMapDTO;
import com.cnpc.shop.mdgcode.dto.mapping.ThirdPartyMdgMapDTO;
import com.cnpc.shop.mdgcode.entity.mapping.ThirdPartyMdgMap;
import com.cnpc.shop.mdgcode.query.mapping.MdgCategoryTreeQuery;
import com.cnpc.shop.mdgcode.query.mapping.MdmCategoryTreeQuery;
import com.cnpc.shop.mdgcode.query.mapping.ThirdPartyCategoryTreeQuery;
import com.cnpc.shop.mdgcode.service.mapping.ThirdPartyMdgMapService;
import com.cnpc.shop.mdgcode.vo.mapping.MdgCategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdgMapMdmCatVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.mapping.ThirdPartyCategoryTreeVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 
 *
 * @author yangmingquan
 * @date 2024-12-24 08:32:23
 */
@RestController
@AllArgsConstructor
@RequestMapping("/thirdPartyMdgMap" )
@Api(value = "thirdPartyMdgMap", tags = "第三方商品与MDG映射管理")
public class ThirdPartyMdgMapController {

    private final ThirdPartyMdgMapService thirdPartyMdgMapService;

    /**
     * 查询第三方商品树结构
     * @param thirdPartyCategoryTreeQuery 查询对象
     * @return List<ThirdPartyCategoryTreeVO>
     */
    @ApiOperation(value = "查询第三方商品树结构", notes = "查询第三方商品树结构")
    @GetMapping("/getThirdPartyTree" )
    public R<List<ThirdPartyCategoryTreeVO>> getThirdPartyTree(ThirdPartyCategoryTreeQuery thirdPartyCategoryTreeQuery) {
        return R.ok(thirdPartyMdgMapService.getThirdPartyTree(thirdPartyCategoryTreeQuery));
    }

    /**
     * 查询MDG分类树
     * @param mdgCategoryTreeQuery 查询条件
     * @return List<MdgCategoryTreeVO>
     */
    @ApiOperation(value = "查询MDG分类树", notes = "查询MDG分类树")
    @GetMapping("/getMdgCategoryTree" )
    public R<List<MdgCategoryTreeVO>> getMdgCategoryTree(MdgCategoryTreeQuery mdgCategoryTreeQuery) {
        return R.ok(thirdPartyMdgMapService.getMdgCategoryTree(mdgCategoryTreeQuery));
    }

    /**
     * 通过第三方商品分类查询MDM分类树
     * @param mdmCategoryTreeQuery 查询条件
     * @return List<getMdmCategoryTree>
     */
    @ApiOperation(value = "通过第三方商品分类查询MDM分类树", notes = "通过第三方商品分类查询MDM分类树")
    @GetMapping("/getMdmCategoryTree" )
    public R<List<MdmCategoryTreeVO>> getMdmCategoryTree(MdmCategoryTreeQuery mdmCategoryTreeQuery) {
        return R.ok(thirdPartyMdgMapService.getMdmCategoryTree(mdmCategoryTreeQuery));
    }

    /**
     * 通过第三方商品分类查询具有关联关系的Mdg和Mdm，只取一条
     * @param mdmCategoryTreeQuery 查询条件
     * @return MdgMapMdmCatVO
     */
    @ApiOperation(value = "通过第三方商品分类查询具有关联关系的Mdg和Mdm，只取一条", notes = "通过第三方商品分类查询具有关联关系的Mdg和Mdm，只取一条")
    @GetMapping("/getDefaultOne")
    public R<MdgMapMdmCatVO> getDefaultOne(MdmCategoryTreeQuery mdmCategoryTreeQuery) {
        return R.ok(thirdPartyMdgMapService.getDefaultOne(mdmCategoryTreeQuery));
    }

    /**
     * 新增品类与第三方映射
     * @param thirdPartyMdgMapDTO 品类与第三方映射
     * @return R
     */
    @ApiOperation(value = "新增品类与第三方映射", notes = "新增品类与第三方映射")
    @SysLog("新增品类与京东第三方映射" )
    @PostMapping("/save")
    public R<Boolean> save(@RequestBody ThirdPartyMdgMapDTO thirdPartyMdgMapDTO) {
        return R.ok(thirdPartyMdgMapService.saveDetails(thirdPartyMdgMapDTO.getThirdPartyMdgMapDetailList(), thirdPartyMdgMapDTO.getMdgCode(), thirdPartyMdgMapDTO.getMdgName()));
    }

    /**
     * 删除关联关系
     * @param thirdPartyMdgMap 要删除的关联关系
     * @return R
     */
    @ApiOperation(value = "删除关联关系", notes = "删除关联关系")
    @SysLog("删除关联关系" )
    @PostMapping("/remove" )
    public R<Boolean> remove(@RequestBody ThirdPartyMdgMap thirdPartyMdgMap) {
        return R.ok(thirdPartyMdgMapService.removeConnection(thirdPartyMdgMap));
    }

    /**
     * 获取与给定MDG分类关联的第三方分类列表
     * @param thirdPartyCategoryTreeQuery 查询条件
     * @return R
     */
    @ApiOperation(value = "获取与给定MDG分类关联的第三方分类列表", notes = "获取与给定MDG分类关联的第三方分类列表")
    @GetMapping("/getThirdPartyCategoryList" )
    public R<List<ThirdPartyCategoryTreeVO>> getMdmCategoryList(ThirdPartyCategoryTreeQuery thirdPartyCategoryTreeQuery) {
        return R.ok(thirdPartyMdgMapService.getThirdPartyCategoryList(thirdPartyCategoryTreeQuery));
    }

    /**
     * 查询未有关联关系的三方分类数据
     * @return R
     */
    @ApiOperation(value = "查询未有关联关系的三方分类数据", notes = "查询未有关联关系的三方分类数据")
    @GetMapping("/getThirdPartyUnMapList" )
    public R<List<ThirdPartyCategoryTreeVO>> getThirdPartyUnMapList(MdmCategoryTreeQuery mdmCategoryTreeQuery) {
        return R.ok(thirdPartyMdgMapService.getThirdPartyUnMapList(mdmCategoryTreeQuery));
    }

    /**
     * 新增未关联第三方MDG映射
     * @param mdgThirdPartyMapDTO 第三方与MDG映射
     * @return R
     */
    @ApiOperation(value = "新增未关联第三方MDG映射", notes = "新增未关联第三方MDG映射")
    @SysLog("新增未关联第三方MDG映射" )
    @PostMapping("/saveThirdPartyMdgMap")
    public R<Boolean> saveThirdPartyMdgMap(@RequestBody MdgThirdPartyMapDTO mdgThirdPartyMapDTO) {
        return R.ok(thirdPartyMdgMapService.saveThirdPartyMdgMap(mdgThirdPartyMapDTO));
    }

    /**
     * 查询未关联第三方分类数
     * @return R
     */
    @ApiOperation(value = "查询未关联第三方分类数", notes = "查询未关联第三方分类数")
    @GetMapping("/getUnMapNumber")
    public R<Integer> getUnMapNumber() {
        return R.ok(thirdPartyMdgMapService.getUnMapNumber());
    }

}
