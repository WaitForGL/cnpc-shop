package com.cnpc.shop.admin.mapper;

import com.cnpc.shop.admin.api.entity.SysFile;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 文件管理
 *
 * @author Luckly
 * @date 2019-06-18 17:18:42
 */
@Mapper
public interface SysFileMapper extends ShopBaseMapper<SysFile> {
	/**
	 * 获取文件url
	 *
	 * @param fileNames 文件名称
	 * @return 文件明细
	 */
	List<SysFile> queryUrls(@Param("fileNames") List<String> fileNames);

	SysFile queryOneUrls(@Param("fileName") String fileName);
}
