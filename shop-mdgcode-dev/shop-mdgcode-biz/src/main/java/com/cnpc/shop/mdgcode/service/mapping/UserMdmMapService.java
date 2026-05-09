package com.cnpc.shop.mdgcode.service.mapping;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.mdgcode.dto.mapping.UserMdmMapDTO;
import com.cnpc.shop.mdgcode.entity.mapping.UserMdmMap;
import com.cnpc.shop.mdgcode.query.mapping.MdmCategoryTreeQuery;
import com.cnpc.shop.mdgcode.query.mapping.UserQuery;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCatVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.mapping.SysUserVO;
import com.cnpc.shop.mdgcode.vo.mapping.UserMdmMapBatchDelVO;

import java.util.List;
import java.util.Map;

/**
 * 电商运营专员与MDM分类映射管理表
 *
 * @author yangmingquan
 * @date 2024-12-26 15:12:20
 */
public interface UserMdmMapService extends IService<UserMdmMap> {

    /**
     * 查询电商运营专员列表
     * @param userQuery 查询对象
     * @return List<SysUserVO>
     */
    List<SysUserVO> getUserList(UserQuery userQuery);

    /**
     * 获取MDM分类树
     * @param mdmCategoryTreeQuery 查询对象，用户id
     * @return List<MdmCategoryTreeVO>
     */
    List<MdmCategoryTreeVO> getMdmTree(MdmCategoryTreeQuery mdmCategoryTreeQuery);

    /**
     * 远程接口通过用户id获取MDM分类列表
     * @param userId 用户id
     * @return List<MdmCatVO>
     */
    List<MdmCatVO> getListByUserId(Integer userId);

    /**
     * 新增用户/MDM关联
     * @param userMdmMapDTO 用户id
     * @return Boolean
     */
    Boolean saveMap(UserMdmMapDTO userMdmMapDTO);

    /**
     * 远程接口通过用户id列表获取MDM分类Map
     * @param userIds 用户id列表
     * @return Map<Integer, List<MdmCatVO>>
     */
    Map<Integer, List<UserMdmMap>> getMapByUserIds(List<Integer> userIds);

    /**
     * 批量删除用户管理的品类
     * @param userMdmMapBatchDelVO 删除一句
     * @return 成功标识
     */
    Boolean removeBatch(UserMdmMapBatchDelVO userMdmMapBatchDelVO);
}
