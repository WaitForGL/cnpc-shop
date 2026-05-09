package com.cnpc.shop.thirdparty;

import com.cnpc.shop.common.feign.annotation.EnableShopFeignClients;
import com.cnpc.shop.common.job.annotation.EnableShopXxlJob;
import com.cnpc.shop.common.security.annotation.EnableShopResourceServer;
import com.cnpc.shop.common.swagger.annotation.EnableShopSwagger2;
import org.dromara.easyes.starter.register.EsMapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;


/**
 * 阿米巴
 *
 * @author wuhaokang
 * @date 2024/06/25
 */
@EnableShopXxlJob
@EnableShopSwagger2
@EnableShopFeignClients
@EnableShopResourceServer
@EnableDiscoveryClient
@SpringBootApplication
@EsMapperScan("com.cnpc.shop.thirdparty.mapper.es")
public class ShopThirdpartyApplication {
    /**
     * 程序入口
     * @param args 启动参数
     */
    public static void main(String[] args) {
        //启动boot程序
        SpringApplication.run(ShopThirdpartyApplication.class, args);
    }
}
