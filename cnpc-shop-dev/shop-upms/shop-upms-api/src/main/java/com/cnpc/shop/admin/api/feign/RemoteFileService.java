package com.cnpc.shop.admin.api.feign;

import com.cnpc.shop.admin.api.entity.SysFile;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.constant.ServiceNameConstants;
import com.cnpc.shop.common.core.util.R;
import feign.Response;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author wanghailong
 * @ClassName RemoteFileService.java
 * @date 2021/1/7
 * @Description 文件
 */
@FeignClient(contextId = "remoteFileService", value = ServiceNameConstants.UPMS_SERVICE)
public interface RemoteFileService {
	/**
	 * 获取文件
	 * @param bucket 桶名称
	 * @param fileName 文件空间/名称
	 * @param
	 * @return
	 */
	@GetMapping("/sys-file/getFile/{bucket}/{fileName}")
	Response getFile(@PathVariable("bucket") String bucket, @PathVariable("fileName") String fileName, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 通过文件名称删除文件
	 * @param fileName 文件名称
	 * @return R
	 */
	@DeleteMapping("/sys-file/removeFileRemote")
	R<Boolean> removeFileRemote(@RequestParam("fileName") String fileName, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 上传文件
     * @param file
     * @param from
     * @return
     */
    @PostMapping(value = "/sys-file/client/upload/{userName}",  produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    R<SysFile> clientUpload(@RequestPart("file") MultipartFile file, @PathVariable("userName") String userName, @RequestHeader(SecurityConstants.FROM) String from);
    }
