package com.oralstar.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oralstar.entity.PaymentOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 支付订单Mapper接口
 */
@Mapper
public interface PaymentOrderMapper extends BaseMapper<PaymentOrder> {

    /**
     * 根据订单号查询订单
     */
    @Select("SELECT * FROM payment_order WHERE order_no = #{orderNo}")
    PaymentOrder selectByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 根据用户openid查询最近的待支付订单
     */
    @Select("SELECT * FROM payment_order WHERE user_openid = #{userOpenid} AND status = 'pending' ORDER BY created_at DESC LIMIT 1")
    PaymentOrder selectLatestPendingByUserOpenid(@Param("userOpenid") String userOpenid);

    /**
     * 根据微信交易号查询订单
     */
    @Select("SELECT * FROM payment_order WHERE wx_transaction_id = #{wxTransactionId}")
    PaymentOrder selectByWxTransactionId(@Param("wxTransactionId") String wxTransactionId);
}
