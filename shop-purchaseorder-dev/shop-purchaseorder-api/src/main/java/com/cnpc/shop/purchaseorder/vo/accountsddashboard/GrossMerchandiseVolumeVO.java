package com.cnpc.shop.purchaseorder.vo.accountsddashboard;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author liu2Yuan
 * @date 2026/1/7 9:07
 * @description: 商品交易额统计VO
 */
@Getter
@Setter
@ToString
public class GrossMerchandiseVolumeVO {

    @ApiModelProperty(value = "物资编码")
    private String materialCode;

    @ApiModelProperty(value = "物料描述")
    private String materialDescription;

    @ApiModelProperty(value = "上月交易额（元）")
    private BigDecimal currentVolume;

    @ApiModelProperty(value = "累计交易额（元）")
    private BigDecimal sumVolume;

    @ApiModelProperty(value = "订单数据来源")
    private String dataSource;

    @ApiModelProperty(value = "说明")
    private String description;
}
