package com.cty.campusshop.service;

import com.cty.campusshop.entity.ShopOrder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {
    private final JavaMailSender mailSender;
    private final String from;

    public MailService(JavaMailSender mailSender, @Value("${shop.mail.from:}") String from) {
        this.mailSender = mailSender;
        this.from = from;
    }

    // AI 辅助生成：SMTP 发货通知；授权码只从环境变量读取。
    public void sendShippingEmail(ShopOrder order) {
        if (from == null || from.isBlank()) {
            throw new IllegalStateException("尚未配置发件邮箱，请先设置 MAIL_FROM 和 MAIL_USERNAME");
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(order.getUser().getEmail());
        message.setSubject("【校园文创商城】订单已发货：" + order.getOrderNo());
        message.setText("亲爱的 " + order.getUser().getUsername() + "：\n\n"
                + "您的订单 " + order.getOrderNo() + " 已发货。\n"
                + "收货人：" + order.getReceiverName() + "\n"
                + "收货地址：" + order.getAddress() + "\n"
                + "订单金额：￥" + order.getTotalAmount() + "\n\n"
                + "请登录校园文创商城查看订单，收到商品后请点击确认收货。\n"
                + "本邮件由课程实验系统自动发送，支付过程为模拟支付。");
        try {
            mailSender.send(message);
        } catch (MailException ex) {
            throw new IllegalStateException("发货邮件发送失败，订单状态未修改：" + ex.getMessage(), ex);
        }
    }
}
