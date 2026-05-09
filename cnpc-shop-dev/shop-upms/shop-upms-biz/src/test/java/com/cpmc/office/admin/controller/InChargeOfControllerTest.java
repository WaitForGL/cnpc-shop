package com.cnpc.shop.admin.controller;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.cnpc.shop.admin.api.dto.InChargeOfDTO;
import com.cnpc.shop.common.core.constant.CommonConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.test.annotation.WithMockOAuth2User;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.nio.charset.StandardCharsets;

import static com.cnpc.shop.test.kit.OAuthKit.token;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @author shichaochao
 * ClassName:InChargeOfControllerTest.java
 * date:2022-12-06 19:32
 * Description: 分管领导管理单元测试
 */
@SpringBootTest
public class InChargeOfControllerTest {
    /**
     * mvc
     */
    private MockMvc mvc;

    /**
     * 上下文
     */
    @Autowired
    private WebApplicationContext applicationContext;

    /**
     * 构建mock环境
     */
    @BeforeEach
    public void setUp() {
        this.mvc = MockMvcBuilders.webAppContextSetup(applicationContext).build();
    }

    @Test
    @SneakyThrows
    @WithMockOAuth2User(username = "admin", password = "test@123456QQ")
    public void should_success_when_given_save() {
        InChargeOfDTO dto = new InChargeOfDTO();
        dto.setUserId(2);
        dto.setDeptIds("1,11,13");
        MvcResult mvcResult = mvc.perform(post("/inChargeOf")
                .content(JSON.toJSONString(dto))
                .contentType(MediaType.APPLICATION_JSON)
                .with(token())).andExpect(status().isOk()).andReturn();
        String body = mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8);
        System.out.println(body);
        //序列化json
        R r = JSONUtil.toBean(body, R.class);
        Assertions.assertEquals(CommonConstants.SUCCESS, r.getCode());
    }

    @Test
    @SneakyThrows
    @WithMockOAuth2User(username = "admin", password = "test@123456QQ")
    public void should_success_when_given_update() {
        InChargeOfDTO dto = new InChargeOfDTO();
        dto.setUserId(2);
        dto.setDeptIds("1,11,14");
        MvcResult mvcResult = mvc.perform(put("/inChargeOf")
                .content(JSON.toJSONString(dto))
                .contentType(MediaType.APPLICATION_JSON)
                .with(token())).andExpect(status().isOk()).andReturn();
        String body = mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8);
        System.out.println(body);
        //序列化json
        R r = JSONUtil.toBean(body, R.class);
        Assertions.assertEquals(CommonConstants.SUCCESS, r.getCode());
    }

    @Test
    @SneakyThrows
    @WithMockOAuth2User(username = "admin", password = "test@123456QQ")
    public void should_success_when_given_delete() {
        MvcResult mvcResult = mvc.perform(delete("/inChargeOf/2")
                .with(token())).andExpect(status().isOk()).andReturn();
        String body = mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8);
        System.out.println(body);
        //序列化json
        R r = JSONUtil.toBean(body, R.class);
        Assertions.assertEquals(CommonConstants.SUCCESS, r.getCode());
    }

    @Test
    @SneakyThrows
    @WithMockOAuth2User(username = "admin", password = "test@123456QQ")
    public void should_success_when_full_name_given_page() {
        MvcResult mvcResult = mvc.perform(get("/inChargeOf/page")
//                .queryParam("fullName", "管理")
                .queryParam("size", "10")
                .queryParam("current", "1").with(token())).andExpect(status().isOk()).andReturn();
        String body = mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8);
        System.out.println(body);
        //序列化json
        R r = JSONUtil.toBean(body, R.class);
        Assertions.assertEquals(CommonConstants.SUCCESS, r.getCode());
    }
}
