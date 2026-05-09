package com.cnpc.shop.admin.api.feign;

import com.cnpc.shop.admin.api.dto.UserNumberDTO;
import com.cnpc.shop.admin.api.vo.UserNumberVO;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.constant.ServiceNameConstants;
import com.cnpc.shop.common.core.util.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;


/**
 * @author wangyangyang
 * ClassName:RemoteUserDeviceService.java
 * date:2023-8-17 10:32
 * Description:
 */
@FeignClient(contextId = "remoteUserGroupService", value = ServiceNameConstants.UPMS_SERVICE)
public interface RemoteUserGroupService {


    /**
     * 通过ids查询用户组内用户信息(内部调用)
     * @param userNumberDTO 参数
     * @param from          远程调用标识
     * @return              用户信息
     */
    @ApiOperation(value = "通过ids查询用户组内用户信息(内部调用)", notes = "通过ids查询用户组内用户信息(内部调用)")
    @PostMapping("/sysusergroup/getGroupUserByIdsFeign")
    R<UserNumberVO> getGroupUserByIdsFeign(@RequestBody UserNumberDTO userNumberDTO, @RequestHeader(SecurityConstants.FROM) String from);

}
