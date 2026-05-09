package com.cnpc.shop.manager.manager.service;

import com.cnpc.shop.manager.model.TxServer;
import com.cnpc.shop.manager.model.TxState;

/**
 * @author LCN on 2017/11/11
 */
public interface MicroService {

	String TMKEY = "tx-manager";

	TxServer getServer();

	TxState getState();

}
