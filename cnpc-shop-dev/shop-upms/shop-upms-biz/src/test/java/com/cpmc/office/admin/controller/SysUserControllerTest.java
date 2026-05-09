package com.cnpc.shop.admin.controller;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.cnpc.shop.admin.api.dto.MobileUpdateUserDTO;
import com.cnpc.shop.admin.api.dto.UserDTO;
import com.cnpc.shop.admin.api.dto.UserInfoDTO;
import com.cnpc.shop.common.core.constant.CommonConstants;
import com.cnpc.shop.common.core.constant.SecurityConstants;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @author Created by liu2yuan
 * @description 用户单元测试
 * @date Created in 2022/9/13 14:26
 * @modified by ***
 */
@SpringBootTest
public class SysUserControllerTest {

    private MockMvc mvc;

    @Autowired
    private WebApplicationContext applicationContext;

    @BeforeEach
    public void setUp() {
        this.mvc = MockMvcBuilders.webAppContextSetup(applicationContext).build();
    }

    @Test
    @SneakyThrows
    @WithMockOAuth2User(username = "admin", password = "test@123456QQ")
    public void should_success_when_name_given_page() {
        MvcResult mvcResult = mvc.perform(get("/user/pageMobile")
//                .queryParam("deptId", "77")
//                .queryParam("fullName", "左")
                .queryParam("fullName", "孔卫")
                .queryParam("size", "10")
                .queryParam("current", "0").with(token())).andExpect(status().isOk()).andReturn();
        String body = mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8);
        //序列化json
        R r = JSONUtil.toBean(body, R.class);
        Assertions.assertEquals(CommonConstants.SUCCESS, r.getCode());
        System.out.println(r);
    }

    @Test
    @SneakyThrows
    @WithMockOAuth2User(username = "admin", password = "test@123456QQ")
    public void should_success_when_not_name_given_page() {
        MvcResult mvcResult = mvc.perform(get("/user/pageMobile")
                .queryParam("deptId", "77")
                .queryParam("size", "10")
                .queryParam("current", "0").with(token())).andExpect(status().isOk()).andReturn();
        String body = mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8);
        //序列化json
        R r = JSONUtil.toBean(body, R.class);
        Assertions.assertEquals(CommonConstants.SUCCESS, r.getCode());
        System.out.println(r);
    }

    @Test
    @SneakyThrows
    @WithMockOAuth2User(username = "admin", password = "test@123456QQ")
    public void should_success_when_id_given_getInfoById() {
        MvcResult mvcResult = mvc.perform(get("/user/getInfoById/85")
                .with(token())).andExpect(status().isOk()).andReturn();
        String body = mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8);
        //序列化json
        R r = JSONUtil.toBean(body, R.class);
        Assertions.assertEquals(CommonConstants.SUCCESS, r.getCode());
        System.out.println(r);
    }

    @Test
    @SneakyThrows
    @WithMockOAuth2User(username = "wuzhenyong", password = "123456")
    public void should_success_when_newPassword_given_updatePassword() {
        UserInfoDTO dto = new UserInfoDTO();
        dto.setOldPassword("123456");
        dto.setNewPassword("123456");
        dto.setAckPassword("123456");
        MvcResult mvcResult = mvc.perform(put("/user/updatePassword")
                        .content(JSON.toJSONString(dto))
                .contentType(MediaType.APPLICATION_JSON)
                .with(token())).andExpect(status().isOk()).andReturn();
        String body = mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8);
        //序列化json
        R r = JSONUtil.toBean(body, R.class);
        Assertions.assertEquals(CommonConstants.SUCCESS, r.getCode());
        System.out.println(r);
    }

    @Test
    @SneakyThrows
    @WithMockOAuth2User(username = "wuzhenyong", password = "123456")
    public void should_success_when_updateUserInfo_given_mobileUpdateUser() {
        MobileUpdateUserDTO dto = new MobileUpdateUserDTO();
        dto.setFullname("吴振勇1");
        dto.setEmail("22@qq.com");
        dto.setPhone("15939350137");
        MvcResult mvcResult = mvc.perform(put("/user/mobileUpdateUser")
                .content(JSON.toJSONString(dto))
                .contentType(MediaType.APPLICATION_JSON)
                .with(token())).andExpect(status().isOk()).andReturn();
        String body = mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8);
        //序列化json
        R r = JSONUtil.toBean(body, R.class);
        Assertions.assertEquals(CommonConstants.SUCCESS, r.getCode());
        System.out.println(r);
    }

    @Test
    @SneakyThrows
    @WithMockOAuth2User(username = "wuzhenyong", password = "123456")
    public void should_success_when_notUpdate_given_mobileUpdateUser() {
        MobileUpdateUserDTO dto = new MobileUpdateUserDTO();
        dto.setFullname("吴振勇");
        MvcResult mvcResult = mvc.perform(put("/user/mobileUpdateUser")
                .content(JSON.toJSONString(dto))
                .contentType(MediaType.APPLICATION_JSON)
                .with(token())).andExpect(status().isOk()).andReturn();
        String body = mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8);
        //序列化json
        R r = JSONUtil.toBean(body, R.class);
        Assertions.assertEquals(CommonConstants.SUCCESS, r.getCode());
        System.out.println(r);
    }


    @Test
    @SneakyThrows
    @WithMockOAuth2User(username = "admin", password = "test@123456QQ")
    public void should_success_when_get_user_by_usernames() {
        MvcResult mvcResult = mvc.perform(get("/user/getUserByUsernames")
                .param("usernames","admin,cypeng")
                .param("tenantId","1")
                .header(SecurityConstants.FROM,SecurityConstants.FROM_IN)
                .with(token())).andExpect(status().isOk()).andReturn();
        String result = mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8);
        //序列化json
        R r = JSONUtil.toBean(result, R.class);
        Assertions.assertEquals(CommonConstants.SUCCESS, r.getCode());
        System.out.println(r);
    }
}
