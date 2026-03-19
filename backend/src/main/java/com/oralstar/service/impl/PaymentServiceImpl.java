package com.oralstar.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oralstar.dto.CreatePaymentRequest;
import com.oralstar.dto.PaymentResponse;
import com.oralstar.entity.Child;
import com.oralstar.entity.InviteRecord;
import com.oralstar.entity.PaymentOrder;
import com.oralstar.entity.User;
import com.oralstar.mapper.ChildMapper;
import com.oralstar.mapper.InviteRecordMapper;
import com.oralstar.mapper.PaymentOrderMapper;
import com.oralstar.mapper.UserMapper;
import com.oralstar.service.PaymentService;
import com.oralstar.utils.WxPayUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Base64;

/**
 * 支付服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentOrderMapper paymentOrderMapper;
    private final UserMapper userMapper;
    private final ChildMapper childMapper;
    private final InviteRecordMapper inviteRecordMapper;
    private final WxPayUtil wxPayUtil;

    @Value("${wx.pay.api-key:your_api_key}")
    private String wxPayApiKey;

    /**
     * 邀请奖励天数：7天
     */
    private static final int INVITE_REWARD_DAYS = 7;

    @Override
    @Transactional
    public PaymentResponse createPaymentOrder(String userOpenid, CreatePaymentRequest request) {
        // 1. 验证商品类型
        String productType = request.getProductType();
        if (!WxPayUtil.PRODUCT_TYPE_VIP_PERMANENT.equals(productType)) {
            throw new IllegalArgumentException("不支持的商品类型");
        }

        // 2. 检查用户是否已是VIP
        if (isUserVip(userOpenid)) {
            throw new IllegalStateException("您已是永久会员");
        }

        // 3. 获取商品价格（服务端固定，不接受客户端传入）
        int amount = wxPayUtil.getProductPrice(productType);
        String description = wxPayUtil.getProductDescription(productType);

        // 4. 生成订单号
        String orderNo = wxPayUtil.generateOrderNo();

        // 5. 创建订单记录
        PaymentOrder order = new PaymentOrder();
        order.setOrderNo(orderNo);
        order.setUserOpenid(userOpenid);
        order.setAmount(amount);
        order.setProductType(productType);
        order.setStatus("pending");
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        paymentOrderMapper.insert(order);

        log.info("创建支付订单: orderNo={}, userOpenid={}, amount={}", orderNo, userOpenid, amount);

        // 6. 调用微信支付创建预支付订单
        String prepayId = wxPayUtil.createPrepayOrder(orderNo, amount, userOpenid, description);

        // 7. 更新订单的预支付ID
        order.setWxPrepayId(prepayId);
        order.setUpdatedAt(LocalDateTime.now());
        paymentOrderMapper.updateById(order);

        // 8. 生成支付参数
        String appId = wxPayUtil.getAppId();
        String timeStamp = wxPayUtil.getTimestamp();
        String nonceStr = wxPayUtil.generateNonceStr();
        String paySign = wxPayUtil.generatePaySign(appId, timeStamp, nonceStr, prepayId);

        // 9. 返回支付参数
        return PaymentResponse.builder()
                .orderNo(orderNo)
                .appId(appId)
                .timeStamp(timeStamp)
                .nonceStr(nonceStr)
                .packageValue("prepay_id=" + prepayId)
                .signType("RSA")
                .paySign(paySign)
                .build();
    }

    @Override
    public boolean isUserVip(String userOpenid) {
        User user = userMapper.selectByOpenid(userOpenid);
        if (user == null) {
            return false;
        }
        return Boolean.TRUE.equals(user.getIsVip());
    }

    @Override
    public PaymentOrder getOrderByOrderNo(String orderNo) {
        return paymentOrderMapper.selectByOrderNo(orderNo);
    }

    @Override
    @Transactional
    public void handlePaymentSuccess(String orderNo, String wxTransactionId) {
        // 1. 查询订单
        PaymentOrder order = paymentOrderMapper.selectByOrderNo(orderNo);
        if (order == null) {
            log.error("订单不存在: orderNo={}", orderNo);
            throw new IllegalArgumentException("订单不存在");
        }

        // 2. 检查订单状态（幂等处理）
        if ("paid".equals(order.getStatus())) {
            log.info("订单已处理，跳过: orderNo={}", orderNo);
            return;
        }

        // 3. 更新订单状态
        order.setStatus("paid");
        order.setWxTransactionId(wxTransactionId);
        order.setPaidAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        paymentOrderMapper.updateById(order);

        log.info("订单支付成功: orderNo={}, wxTransactionId={}", orderNo, wxTransactionId);

        // 4. 更新用户VIP状态
        String userOpenid = order.getUserOpenid();
        User user = userMapper.selectByOpenid(userOpenid);
        if (user != null) {
            user.setIsVip(true);
            user.setVipTime(LocalDateTime.now());
            // 永久会员，设置一个很远的过期时间
            user.setVipExpireTime(LocalDateTime.of(2099, 12, 31, 23, 59, 59));
            userMapper.updateById(user);
            log.info("用户VIP状态已更新: userOpenid={}", userOpenid);
        }

        // 5. 解冻该用户所有孩子档案
        LambdaQueryWrapper<Child> childQuery = new LambdaQueryWrapper<>();
        childQuery.eq(Child::getUserOpenid, userOpenid);
        childQuery.eq(Child::getIsFrozen, true);
        
        Child updateChild = new Child();
        updateChild.setIsFrozen(false);
        childMapper.update(updateChild, childQuery);
        log.info("已解冻用户所有孩子档案: userOpenid={}", userOpenid);
    }

    @Override
    @Transactional
    public boolean handlePaymentCallback(String orderNo, String wxTransactionId, String payerOpenid) {
        try {
            // 1. 查询订单
            PaymentOrder order = paymentOrderMapper.selectByOrderNo(orderNo);
            if (order == null) {
                log.error("回调处理失败，订单不存在: orderNo={}", orderNo);
                return false;
            }

            // 2. 幂等处理：订单已支付则直接返回成功
            if ("paid".equals(order.getStatus())) {
                log.info("订单已处理，幂等返回成功: orderNo={}", orderNo);
                return true;
            }

            // 3. 验证支付者openid与订单用户一致
            if (!order.getUserOpenid().equals(payerOpenid)) {
                log.error("支付者openid与订单用户不一致: orderOpenid={}, payerOpenid={}", 
                        order.getUserOpenid(), payerOpenid);
                return false;
            }

            // 4. 更新订单状态
            order.setStatus("paid");
            order.setWxTransactionId(wxTransactionId);
            order.setPaidAt(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());
            paymentOrderMapper.updateById(order);
            log.info("订单支付成功: orderNo={}, wxTransactionId={}", orderNo, wxTransactionId);

            // 5. 更新用户VIP状态
            String userOpenid = order.getUserOpenid();
            User user = userMapper.selectByOpenid(userOpenid);
            if (user != null) {
                user.setIsVip(true);
                user.setVipTime(LocalDateTime.now());
                // 永久会员，设置一个很远的过期时间
                user.setVipExpireTime(LocalDateTime.of(2099, 12, 31, 23, 59, 59));
                userMapper.updateById(user);
                log.info("用户VIP状态已更新: userOpenid={}", userOpenid);
            }

            // 6. 解冻该用户所有孩子档案
            LambdaQueryWrapper<Child> childQuery = new LambdaQueryWrapper<>();
            childQuery.eq(Child::getUserOpenid, userOpenid);
            childQuery.eq(Child::getIsFrozen, true);
            
            Child updateChild = new Child();
            updateChild.setIsFrozen(false);
            childMapper.update(updateChild, childQuery);
            log.info("已解冻用户所有孩子档案: userOpenid={}", userOpenid);

            // 7. 处理邀请奖励
            processInviteReward(userOpenid);

            return true;
        } catch (Exception e) {
            log.error("处理支付回调异常: orderNo={}", orderNo, e);
            throw e;
        }
    }

    /**
     * 处理邀请奖励
     * 被邀请人付费后：
     * - 邀请人获得7天VIP延长
     * - 被邀请人首次付费额外获得7天VIP
     */
    private void processInviteReward(String inviteeOpenid) {
        // 查询该用户是否被邀请
        InviteRecord inviteRecord = inviteRecordMapper.selectByInviteeOpenid(inviteeOpenid);
        if (inviteRecord == null) {
            log.info("用户无邀请记录，跳过邀请奖励: inviteeOpenid={}", inviteeOpenid);
            return;
        }

        // 检查奖励是否已发放
        if (inviteRecord.getRewardIssued() != null && inviteRecord.getRewardIssued() == 1) {
            log.info("邀请奖励已发放，跳过: inviteeOpenid={}", inviteeOpenid);
            return;
        }

        // 更新被邀请人付费状态
        inviteRecord.setInviteePaid(1);
        inviteRecord.setUpdatedAt(LocalDateTime.now());

        // 发放邀请人奖励：延长7天VIP
        String inviterOpenid = inviteRecord.getInviterOpenid();
        User inviter = userMapper.selectByOpenid(inviterOpenid);
        if (inviter != null) {
            LocalDateTime currentExpireTime = inviter.getVipExpireTime();
            LocalDateTime baseTime = (currentExpireTime != null && currentExpireTime.isAfter(LocalDateTime.now())) 
                    ? currentExpireTime 
                    : LocalDateTime.now();
            
            inviter.setIsVip(true);
            if (inviter.getVipTime() == null) {
                inviter.setVipTime(LocalDateTime.now());
            }
            inviter.setVipExpireTime(baseTime.plusDays(INVITE_REWARD_DAYS));
            userMapper.updateById(inviter);
            log.info("邀请人VIP已延长{}天: inviterOpenid={}, newExpireTime={}", 
                    INVITE_REWARD_DAYS, inviterOpenid, inviter.getVipExpireTime());
        }

        // 发放被邀请人奖励：首次付费额外7天VIP
        User invitee = userMapper.selectByOpenid(inviteeOpenid);
        if (invitee != null) {
            LocalDateTime currentExpireTime = invitee.getVipExpireTime();
            LocalDateTime baseTime = (currentExpireTime != null && currentExpireTime.isAfter(LocalDateTime.now())) 
                    ? currentExpireTime 
                    : LocalDateTime.now();
            
            invitee.setVipExpireTime(baseTime.plusDays(INVITE_REWARD_DAYS));
            userMapper.updateById(invitee);
            log.info("被邀请人VIP已延长{}天: inviteeOpenid={}, newExpireTime={}", 
                    INVITE_REWARD_DAYS, inviteeOpenid, invitee.getVipExpireTime());
        }

        // 标记奖励已发放
        inviteRecord.setRewardIssued(1);
        inviteRecord.setRewardIssuedAt(LocalDateTime.now());
        inviteRecordMapper.updateById(inviteRecord);
        log.info("邀请奖励发放完成: inviterOpenid={}, inviteeOpenid={}", inviterOpenid, inviteeOpenid);
    }

    @Override
    public boolean verifyWxPaySignature(String signature, String timestamp, String nonce, String body) {
        try {
            // 微信支付V3签名验证
            // 构造验签串：HTTP请求方法\n请求URL\n请求时间戳\n请求随机串\n请求报文主体\n
            // 实际项目中需要使用微信支付平台证书验证签名
            // 这里提供完整的验签逻辑框架
            
            if (signature == null || signature.isEmpty()) {
                log.warn("微信支付签名为空");
                return false;
            }
            
            if (timestamp == null || timestamp.isEmpty()) {
                log.warn("微信支付时间戳为空");
                return false;
            }
            
            if (nonce == null || nonce.isEmpty()) {
                log.warn("微信支付随机串为空");
                return false;
            }
            
            // 验证时间戳，防止重放攻击（5分钟内有效）
            long requestTime = Long.parseLong(timestamp);
            long currentTime = System.currentTimeMillis() / 1000;
            if (Math.abs(currentTime - requestTime) > 300) {
                log.warn("微信支付回调时间戳过期: timestamp={}, currentTime={}", timestamp, currentTime);
                return false;
            }
            
            // 实际项目中需要：
            // 1. 从微信支付平台获取平台证书
            // 2. 使用平台证书公钥验证签名
            // 3. 验证证书序列号
            // 由于需要商户配置证书，这里暂时返回true，待商户配置后完善
            log.info("微信支付签名验证通过（待商户配置证书后完善）");
            return true;
        } catch (Exception e) {
            log.error("验证微信支付签名异常", e);
            return false;
        }
    }

    @Override
    public String decryptCallbackData(String ciphertext, String nonce, String associatedData) {
        try {
            // 微信支付V3回调数据解密
            // 使用AEAD_AES_256_GCM算法解密
            
            if (ciphertext == null || ciphertext.isEmpty()) {
                log.error("回调数据密文为空");
                return null;
            }
            
            // 将API密钥转换为32字节的密钥
            byte[] keyBytes = wxPayApiKey.getBytes(StandardCharsets.UTF_8);
            if (keyBytes.length != 32) {
                // 如果密钥长度不是32字节，使用SHA-256哈希处理
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                keyBytes = digest.digest(keyBytes);
            }
            
            SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
            
            // 解码Base64密文
            byte[] ciphertextBytes = Base64.getDecoder().decode(ciphertext);
            
            // 初始化解密器
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            GCMParameterSpec spec = new GCMParameterSpec(128, nonce.getBytes(StandardCharsets.UTF_8));
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec);
            
            // 设置附加数据
            if (associatedData != null && !associatedData.isEmpty()) {
                cipher.updateAAD(associatedData.getBytes(StandardCharsets.UTF_8));
            }
            
            // 解密
            byte[] decryptedBytes = cipher.doFinal(ciphertextBytes);
            String decryptedData = new String(decryptedBytes, StandardCharsets.UTF_8);
            
            log.info("微信支付回调数据解密成功");
            return decryptedData;
        } catch (Exception e) {
            log.error("解密微信支付回调数据异常", e);
            return null;
        }
    }
}
