package com.cnpc.shop.admin.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.entity.SysFile;
import com.cnpc.shop.admin.service.SysFileService;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.annotation.Inner;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;

/**
 * 文件管理
 *
 * @author Luckly
 * @date 2019-06-18 17:18:42
 */
@RestController
@AllArgsConstructor
@RequestMapping("/sys-file")
@Api(value = "sys-file", tags = "文件管理")
public class SysFileController {

	private final SysFileService sysFileService;

	/**
	 * 分页查询
	 * @param page 分页对象
	 * @param sysFile 文件管理
	 * @return
	 */
	@ApiOperation(value = "分页查询", notes = "分页查询")
	@GetMapping("/page")
	public R getSysFilePage(Page page, SysFile sysFile) {
		return R.ok(sysFileService.page(page, Wrappers.query(sysFile)));
	}

	/**
	 * 通过id删除文件管理
	 * @param id id
	 * @return R
	 */
	@ApiOperation(value = "通过id删除文件管理", notes = "通过id删除文件管理")
	@SysLog("删除文件管理")
	@DeleteMapping("/{id}")
	@PreAuthorize("@pms.hasPermission('sys_file_del')")
	public R removeById(@PathVariable Long id) {
		return R.ok(sysFileService.deleteFile(id));
	}

	/**
	 * 通过文件名称删除文件
	 * @param fileName 文件名称
	 * @return R
	 */
	@Inner
	@ApiOperation(value = "通过文件名称删除文件", notes = "通过文件名称删除文件")
	@DeleteMapping("/removeFileRemote")
	public R<Boolean> removeFileRemote(@RequestParam("fileName") String fileName) {
		return R.ok(sysFileService.removeFile(fileName));
	}

	/**
	 * 上传文件 文件名采用uuid,避免原始文件名中带"-"符号导致下载的时候解析出现异常
	 * @param file 资源
	 * @return R(/ admin / bucketName / filename)
	 */
	@PostMapping(value = "/upload")
	public R upload(@RequestPart("file") MultipartFile file) {
		return sysFileService.uploadFile(file);
	}

	/**
	 * 获取文件
	 * @param bucket 桶名称
	 * @param fileName 文件空间/名称
	 * @param response
	 * @return
	 */
	@Inner(false)
	@GetMapping("/{bucket}/{fileName}")
	public void file(@PathVariable String bucket, @PathVariable String fileName, HttpServletResponse response) {
		sysFileService.getFile(bucket, fileName, response);
	}

	/**
	 * 获取文件
	 * @param fileUrl 桶名称
	 * @param response
	 * @return
	 */
	@Inner(false)
	@GetMapping("/getFileBlob")
	public void getFileBlob(@RequestParam("fileUrl") String fileUrl, HttpServletResponse response) {
		String[] split = fileUrl.split("/");
		sysFileService.getFileBlob(split[3], split[4], response);
	}

	/**
	 * pdf文件预览
	 *
	 * @param fileUrl  文件的url
	 * @param response 响应
	 */
	@Inner(false)
	@GetMapping("/onlinePreviewFile")
	@CrossOrigin(origins = "*")
	public void onlinePreviewFile(@RequestParam("fileUrl") String fileUrl,HttpServletResponse response){
		String[] split = fileUrl.split("/");
		sysFileService.onlinePreviewFile(split[3], split[4],response);
	}

	/**
	 * 获取文件
	 * @param bucket 桶名称
	 * @param fileName 文件空间/名称
	 * @param response
	 * @return
	 */
	@Inner
	@GetMapping("/getFile/{bucket}/{fileName}")
	public void getFile(@PathVariable("bucket") String bucket, @PathVariable("fileName") String fileName, HttpServletResponse response) {
		sysFileService.getFile(bucket, fileName, response);
	}

    @Inner
    @PostMapping("/client/upload/{userName}")
    public R<SysFile> clientUpload(@RequestPart("file") MultipartFile file, @PathVariable("userName") String userName) {
        return R.ok(sysFileService.upload(file, userName));
    }
}
