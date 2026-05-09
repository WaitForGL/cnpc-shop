package com.cnpc.shop.admin.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.crypto.digest.DigestAlgorithm;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.crypto.digest.Digester;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.admin.api.constant.QrConstant;
import com.cnpc.shop.admin.api.dto.QrAuthorizationDTO;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.vo.QrCodeVO;
import com.cnpc.shop.admin.mapper.SysUserMapper;
import com.cnpc.shop.admin.service.MobileService;
import com.cnpc.shop.common.core.constant.CacheConstants;
import com.cnpc.shop.common.core.constant.CommonConstants;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.constant.enums.LoginTypeEnum;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
/*import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.common.sequence.sequence.Sequence;
import com.cnpc.shop.sms.api.feign.RemoteSmsService;*/
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
//import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author shop
 * @date 2018/11/14
 * <p>
 * 手机登录相关业务实现
 */
@Slf4j
@Service
@AllArgsConstructor
public class MobileServiceImpl implements MobileService {
    @Override
    public R<Boolean> sendSmsCode(String mobile) {
        return null;
    }

    @Override
    public R<Boolean> sendSms(String mobile) {
        return null;
    }

    @Override
    public QrCodeVO generateQrCode() {
        return null;
    }

    @Override
    public QrCodeVO queryQrCode(String qrId) {
        return null;
    }

    @Override
    public void authorization(QrAuthorizationDTO dto) {

    }
    /* *//**
     * 序列
     *//*
    private final Sequence sequence;

    private final RedisTemplate redisTemplate;

    private final SysUserMapper userMapper;

    private final RemoteSmsService remoteSmsService;

    *//**
     * 发送手机验证码
     *
     * @param mobile mobile
     * @return code
     *//*
    @Override
    public R<Boolean> sendSmsCode(String mobile) {
        List<SysUser> userList = userMapper
                .selectList(Wrappers.<SysUser>query().lambda().eq(SysUser::getPhone, mobile));

        if (CollUtil.isEmpty(userList)) {
            log.info("手机号未注册:{}", mobile);
            return R.ok(Boolean.FALSE, "手机号未注册");
        }

        Object codeObj = redisTemplate.opsForValue()
                .get(CacheConstants.DEFAULT_CODE_KEY + LoginTypeEnum.SMS.getType() + StringPool.AT + mobile);

        if (codeObj != null) {
            log.info("手机号验证码未过期:{}，{}", mobile, codeObj);
            return R.ok(Boolean.FALSE, "验证码发送过频繁");
        }

        String code = RandomUtil.randomNumbers(Integer.parseInt(SecurityConstants.CODE_SIZE));

        //发送短信
        R<String> sendResult = remoteSmsService.code(mobile, code, SecurityConstants.FROM_IN);
        if (sendResult.getCode() == CommonConstants.FAIL) {
            //发送失败
            return R.ok(Boolean.FALSE, sendResult.getMsg());
        }
        log.debug("手机号生成验证码成功:{},{}", mobile, code);
        redisTemplate.opsForValue().set(
                CacheConstants.DEFAULT_CODE_KEY + LoginTypeEnum.SMS.getType() + StringPool.AT + mobile, code,
                SecurityConstants.CODE_TIME, TimeUnit.SECONDS);
        return R.ok(Boolean.TRUE, "验证码发送成功");
    }


    *//**
     * 发送手机验证码
     *
     * @param mobile mobile
     * @return code
     *//*
    @Override
    public R<Boolean> sendSms(String mobile) {
        List<SysUser> userList = userMapper
                .selectList(Wrappers.<SysUser>query().lambda().eq(SysUser::getPhone, mobile));

        if (CollUtil.isEmpty(userList)) {
            log.info("手机号未注册:{}", mobile);
            return R.ok(Boolean.FALSE, "手机号未注册");
        }
        Object codeObj = redisTemplate.opsForValue()
                .get(CacheConstants.DEFAULT_CODE_KEY + LoginTypeEnum.SMS.getType() + StringPool.AT + mobile);

        if (codeObj != null) {
            log.info("手机号验证码未过期:{}，{}", mobile, codeObj);
            return R.ok(Boolean.FALSE, "验证码发送过频繁");
        }

        String code = RandomUtil.randomNumbers(Integer.parseInt(SecurityConstants.CODE_SIZE));
        //发送短信
//		R<String> sendResult = remoteSmsService.code(mobile, code, SecurityConstants.FROM_IN);
        R<String> sendResult = null;
        if (sendResult.getCode() == CommonConstants.FAIL) {
            //发送失败
            return R.ok(Boolean.FALSE, sendResult.getMsg());
        }
        log.debug("手机号生成验证码成功:{},{}", mobile, code);
        redisTemplate.opsForValue().set(
                CacheConstants.DEFAULT_CODE_KEY + LoginTypeEnum.SMS.getType() + StringPool.AT + mobile, code,
                SecurityConstants.CODE_TIME, TimeUnit.SECONDS);
        return R.ok(Boolean.TRUE, code);
    }

    *//**
     * 生成二维码信息
     *
     * @return 视图信息
     *//*
    @Override
    public QrCodeVO generateQrCode() {
        //摘要加密
        Digester digester = DigestUtil.digester(DigestAlgorithm.SHA256);
        //生成序列
        String qrId = QrConstant.QR_CODE_ID_PREFIX + digester.digestHex(sequence.nextNo());
        //创建视图对象
        QrCodeVO vo = new QrCodeVO(qrId, QrConstant.STATUS_CREATED, Boolean.FALSE, null);
        //存入redis中 设置60秒过期
        redisTemplate.opsForValue().set(qrId, JSONUtil.toJsonStr(vo), SecurityConstants.CODE_TIME, TimeUnit.SECONDS);
        return vo;
    }

    *//**
     * 查询二维码信息
     *
     * @param qrId 二维码id
     * @return 视图信息
     *//*
    @Override
    public QrCodeVO queryQrCode(String qrId) {
        //获取redis存储信息
        Object obj = redisTemplate.opsForValue().get(qrId);
        //非空校验
        if (ObjectUtil.isNull(obj)) {
            return new QrCodeVO(qrId, QrConstant.STATUS_EXPIRED, Boolean.TRUE, null);
        }
        //解析json
        JSONObject jsonObject = JSONUtil.parseObj(obj);
        //转换视图对象
        return jsonObject.toBean(QrCodeVO.class);
    }

    *//**
     * 授权
     *
     * @param dto {@link QrAuthorizationDTO}
     *//*
    @Override
    public void authorization(QrAuthorizationDTO dto) {
        //获取redis存储信息
        Object obj = redisTemplate.opsForValue().get(dto.getId());
        //非空校验
        if (ObjectUtil.isNull(obj)) {
            throw new ValidateCodeException("二维码已过期");
        }
        //解析json
        JSONObject jsonObject = JSONUtil.parseObj(obj);
        //转换视图对象
        QrCodeVO qrCodeVO = jsonObject.toBean(QrCodeVO.class);
        //更新状态
        updateStatus(dto.getIntention(), qrCodeVO);
        //更新redis存储
        redisTemplate.opsForValue().set(dto.getId(), JSONUtil.toJsonStr(qrCodeVO), SecurityConstants.CODE_TIME, TimeUnit.SECONDS);
    }

    *//**
     * 更新二维码状态
     *
     * @param intention 意图 {@Link com.cnpc.shop.admin.api.dto.QrAuthorizationDTO#intention}
     * @param vo        二维码视图
     * @return 视图信息
     *//*
    private void updateStatus(String intention, QrCodeVO vo) {
        //获取用户账号
        ShopUser user = SecurityUtils.getUser();
        //首次请求,扫码请求
        if (QrConstant.AUTHORIZATION_SCANNED.equals(intention)) {
            //设置已扫码
            vo.setStatus(QrConstant.STATUS_SCANNED);
            //设置关联账户
            vo.setUsername(user.getUsername());
            return;
        }
        //授权请求 同意授权
        if (QrConstant.AUTHORIZATION_AGREE.equals(intention) && user.getUsername().equals(vo.getUsername())) {
            //设置授权成功
            vo.setStatus(QrConstant.STATUS_SUCCESSFUL);
            return;
        }
        //其他情况均视为拒绝授权
        vo.setStatus(QrConstant.STATUS_CANCEL);
        return;
    }*/
}
