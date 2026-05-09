package com.cnpc.shop.manager.api.service.impl;

import com.cnpc.shop.manager.api.service.ApiModelService;
import com.cnpc.shop.manager.manager.ModelInfoManager;
import com.cnpc.shop.manager.model.ModelInfo;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author LCN on 2017/11/13
 * @author LCN
 */
@Service
public class ApiModelServiceImpl implements ApiModelService {

	@Override
	public List<ModelInfo> onlines() {
		return ModelInfoManager.getInstance().getOnlines();
	}

}
