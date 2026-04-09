package com.toolbox.service.impl;

import com.toolbox.common.Constants;
import com.toolbox.config.PayConfig;
import com.toolbox.entity.SysUser;
import com.toolbox.entity.VipOrder;
import com.toolbox.mapper.SysUserMapper;
import com.toolbox.mapper.VipOrderMapper;
import com.toolbox.service.PayService;
import com.toolbox.util.OrderNoUtil;
import com.toolbox.util.PaySignUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class PayServiceImpl implements PayService {

    private static final Logger log = LoggerFactory.getLogger(PayServiceImpl.class);

    @Autowired
    private VipOrderMapper vipOrderMapper;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private PayConfig payConfig;

    @Override
    public Map<String, Object> createOrder(Long userId, int planType, int payType) {
        BigDecimal amount = BigDecimal.valueOf(planType == Constants.PlanType.MONTHLY ? Constants.Amount.MONTHLY : Constants.Amount.YEARLY);
        String orderNo = OrderNoUtil.generate(userId);

        VipOrder order = new VipOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setPlanType(planType);
        order.setAmount(amount);
        order.setPayType(payType);
        order.setPayStatus(Constants.PayStatus.PENDING);
        vipOrderMapper.insert(order);

        Map<String, Object> result = new HashMap<>();
        result.put("orderNo", orderNo);
        result.put("amount", amount);
        // 实际项目中这里调用微信/支付宝预下单接口返回paymentParams
        result.put("paymentParams", new HashMap<>());
        return result;
    }

    @Override
    @Transactional
    public void handleWxCallback(Map<String, String> params) {
        if (!PaySignUtil.verifyWxSign(params, payConfig.getWechat().getApikey())) {
            log.warn("微信回调验签失败: {}", params);
            return;
        }
        String orderNo = params.get("out_trade_no");
        String transactionId = params.get("transaction_id");
        processCallback(orderNo, transactionId, new BigDecimal(params.getOrDefault("total_fee", "0")).divide(new BigDecimal(100)));
    }

    @Override
    @Transactional
    public void handleAliCallback(Map<String, String> params) {
        if (!PaySignUtil.verifyAliSign(params, payConfig.getAlipay().getPublicKey())) {
            log.warn("支付宝回调验签失败: {}", params);
            return;
        }
        String orderNo = params.get("out_trade_no");
        String transactionId = params.get("trade_no");
        processCallback(orderNo, transactionId, new BigDecimal(params.getOrDefault("total_amount", "0")));
    }

    private void processCallback(String orderNo, String transactionId, BigDecimal paidAmount) {
        VipOrder order = vipOrderMapper.selectByOrderNo(orderNo);
        if (order == null) {
            log.warn("订单不存在: {}", orderNo);
            return;
        }
        if (order.getPayStatus() != Constants.PayStatus.PENDING) {
            log.info("订单已处理，跳过: {} status={}", orderNo, order.getPayStatus());
            return;
        }
        if (paidAmount.compareTo(order.getAmount()) != 0) {
            log.warn("金额不匹配: orderNo={} expected={} actual={}", orderNo, order.getAmount(), paidAmount);
            return;
        }
        vipOrderMapper.updatePayStatus(orderNo, Constants.PayStatus.PAID, transactionId, LocalDateTime.now());

        LocalDateTime expireTime;
        if (order.getPlanType() == Constants.PlanType.MONTHLY) {
            expireTime = LocalDateTime.now().plusMonths(1);
        } else {
            expireTime = LocalDateTime.now().plusYears(1);
        }
        sysUserMapper.updateVipStatus(order.getUserId(), 1, expireTime);
        log.info("VIP激活成功: userId={} expireTime={}", order.getUserId(), expireTime);
    }
}
