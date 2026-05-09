import com.cnpc.shop.standardcommodity.ShopStandardcommodityApplication;
import com.cnpc.shop.standardcommodity.dto.EsCombinationField;
import com.cnpc.shop.standardcommodity.mapper.es.EsCnpcProductMapper;
import com.cnpc.shop.standardcommodity.mapper.es.EsCnpcProductPriceMapper;
import com.cnpc.shop.standardcommodity.mapper.es.EsCnpcProductSupplierBiddingMapper;
import com.cnpc.shop.standardcommodity.mapper.es.EsRejectedProductMapper;
import com.cnpc.shop.standardcommodity.service.EsCommonQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

@AutoConfigureMockMvc
@SpringBootTest(classes = {ShopStandardcommodityApplication.class})
public class MyTest {

    @Autowired
    public EsCnpcProductMapper esCnpcProductMapper;
    @Autowired
    public EsCnpcProductPriceMapper esCnpcProductPriceMapper;
    @Autowired
    public EsCnpcProductSupplierBiddingMapper esCnpcProductSupplierBiddingMapper;
    @Autowired
    public EsRejectedProductMapper esRejectedProductMapper;
    @Autowired
    public EsCommonQueryService esCommonQueryService;

    @Test
    public void test01() {
//        // 获取索引信息
//        GetIndexResponse getIndex();
//        // 获取指定索引信息
//        GetIndexResponse getIndex(String indexName);
//        // 是否存在索引
//        Boolean existsIndex(String indexName);
//        // 根据实体及自定义注解一键创建索引
//        Boolean createIndex();
//        // 创建索引
//        Boolean createIndex(LambdaEsIndexWrapper<T> wrapper);
//        // 更新索引
//        Boolean updateIndex(LambdaEsIndexWrapper<T> wrapper);
//        // 删除指定索引
//        Boolean deleteIndex(String indexName);
//        Boolean index1 = esCnpcProductMapper.createIndex();
//        Boolean index2 = esCnpcProductPriceMapper.createIndex();
//        Boolean index = esRejectedProductMapper.createIndex();
//        Boolean index3 = esCnpcProductSupplierBiddingMapper.createIndex();

        List<List<EsCombinationField>> param = new ArrayList<>();
        List<EsCombinationField> list = new ArrayList<EsCombinationField>() {{
            EsCombinationField field1 = new EsCombinationField();
            field1.setFieldName("id");
            field1.setFieldValue("001");
            field1.setWhetherMatch(Boolean.FALSE);
            add(field1);
            EsCombinationField field2 = new EsCombinationField();
            field2.setFieldName("batchCode");
            field2.setFieldValue("第一批");
            add(field2);
            EsCombinationField field3 = new EsCombinationField();
            field3.setFieldName("prodInfoColor");
            field3.setFieldValue("白色");
            add(field3);
        }};
        List<EsCombinationField> list1 = new ArrayList<EsCombinationField>() {{
            EsCombinationField field1 = new EsCombinationField();
            field1.setFieldName("id");
            field1.setFieldValue("002");
            field1.setWhetherMatch(Boolean.FALSE);
            add(field1);
            EsCombinationField field2 = new EsCombinationField();
            field2.setFieldName("batchCode");
            field2.setFieldValue("第一批");
            add(field2);
            EsCombinationField field3 = new EsCombinationField();
            field3.setFieldName("prodInfoColor");
            field3.setFieldValue("冷白");
            add(field3);
        }};
        param.add(list);
        param.add(list1);
        List<List<EsCombinationField>> cnpcMdmProduct = esCommonQueryService.queryMultiFieldCombinationExists("cnpc_mdm_product", param);
        System.out.println("cnpcMdmProduct = " + cnpcMdmProduct);
    }
}
