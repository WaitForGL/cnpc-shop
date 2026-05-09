package com.cnpc.shop.mdgcode.api.feign.mapping;

import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.mdgcode.entity.mapping.UserMdmMap;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCatVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;


/**
 * @author gongzhenhuan
 */
@FeignClient(contextId = "remoteUserMdmMapService", value = "shop-mdgcode-biz")
public interface RemoteUserMdmMapService {
    /**
     * 通过用户id获取MDM分类列表
     * @param userId 用户id
     * @param from 远程接口标识
     * @return List<MdmCatVO>
     */
    @GetMapping("/userMdmMap/getListByUserId" )
    R<List<MdmCatVO>> getListByUserId(@RequestParam("userId") Integer userId, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 通过用户id列表获取MDM分类列表与id对应关系
     * @param userIds 用户id列表
     * @param from 远程接口标识
     * @return Map<Integer, List<UserMdmMap>>
     */
    @GetMapping("/userMdmMap/getMapByUserIds" )
    R<Map<Integer, List<UserMdmMap>>> getMapByUserIds(@RequestParam("userIds") List<Integer> userIds, @RequestHeader(SecurityConstants.FROM) String from);

}
