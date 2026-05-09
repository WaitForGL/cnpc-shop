package com.cnpc.shop.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.admin.api.entity.SysDictItem;
import com.cnpc.shop.common.core.util.R;

/**
 * 字典项
 *
 * @author shop
 * @date 2019/03/19
 */
public interface SysDictItemService extends IService<SysDictItem> {

	/**
	 * 删除字典项
	 * @param id 字典项ID
	 * @return
	 */
	R removeDictItem(Integer id);

	/**
	 * 更新字典项
	 * @param item 字典项
	 * @return
	 */
	R updateDictItem(SysDictItem item);

}
