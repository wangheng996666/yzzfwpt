package org.example.experience1.controller;

import org.example.experience1.service.RabbitMQProducer;
import org.example.experience1.service.RabbitMQConsumer;
import org.example.experience1.vo.PaymentRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@RestController
@ConditionalOnProperty(name = "app.rabbit.enabled", havingValue = "true")
@RequestMapping("/api/rabbitmq")
public class RabbitMQDemoController {

    @Autowired
    private RabbitMQProducer rabbitMQProducer;

    @Autowired
    private RabbitMQConsumer rabbitMQConsumer;

    private final Random random = new Random();

    // ==================== 基础功能演示 ====================

    /**
     * 发送支付消息演示
     */
    @PostMapping("/demo/payment")
    public Map<String, Object> demoPaymentMessage() {
        PaymentRecord paymentRecord = new PaymentRecord();
        paymentRecord.setId((int)(System.currentTimeMillis() % Integer.MAX_VALUE));
        paymentRecord.setOrderNo("ORDER-" + System.currentTimeMillis());
        paymentRecord.setAmount(BigDecimal.valueOf(random.nextDouble() * 1000 + 10));
        paymentRecord.setStatus(random.nextBoolean() ? 1 : 2); // 1=成功, 2=失败
        paymentRecord.setCreateTime(new Date());

        rabbitMQProducer.sendPaymentMessage(paymentRecord);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "支付消息发送成功");
        result.put("data", paymentRecord);
        return result;
    }

    /**
     * 发送通知消息演示
     */
    @PostMapping("/demo/notification")
    public Map<String, Object> demoNotificationMessage(@RequestParam(defaultValue = "这是一条测试通知") String message) {
        rabbitMQProducer.sendNotificationMessage(message);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "通知消息发送成功");
        result.put("data", message);
        return result;
    }

    // ==================== 延迟队列演示 ====================

    /**
     * 发送延迟消息演示
     */
    @PostMapping("/demo/delay")
    public Map<String, Object> demoDelayMessage(
            @RequestParam(defaultValue = "1") int delayMinutes,
            @RequestParam(required = false) String orderNo) {
        
        if (orderNo == null) {
            orderNo = "ORDER-DELAY-" + System.currentTimeMillis();
        }

        rabbitMQProducer.sendOrderTimeoutMessage(orderNo, delayMinutes);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "延迟消息发送成功，将在 " + delayMinutes + " 分钟后处理");
        result.put("orderNo", orderNo);
        result.put("delayMinutes", delayMinutes);
        return result;
    }

    // ==================== Topic交换机演示 ====================

    /**
     * 发送订单创建消息演示
     */
    @PostMapping("/demo/order/created")
    public Map<String, Object> demoOrderCreated(
            @RequestParam(required = false) String orderNo,
            @RequestParam(defaultValue = "USER001") String userId,
            @RequestParam(defaultValue = "99.99") double amount) {
        
        if (orderNo == null) {
            orderNo = "ORDER-CREATE-" + System.currentTimeMillis();
        }

        rabbitMQProducer.sendOrderCreatedMessage(orderNo, userId, amount);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "订单创建消息发送成功");
        result.put("orderNo", orderNo);
        result.put("userId", userId);
        result.put("amount", amount);
        return result;
    }

    /**
     * 发送订单支付消息演示
     */
    @PostMapping("/demo/order/paid")
    public Map<String, Object> demoOrderPaid(
            @RequestParam(required = false) String orderNo,
            @RequestParam(defaultValue = "支付宝") String paymentMethod) {
        
        if (orderNo == null) {
            orderNo = "ORDER-PAY-" + System.currentTimeMillis();
        }

        rabbitMQProducer.sendOrderPaidMessage(orderNo, paymentMethod);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "订单支付消息发送成功");
        result.put("orderNo", orderNo);
        result.put("paymentMethod", paymentMethod);
        return result;
    }

    /**
     * 发送订单取消消息演示
     */
    @PostMapping("/demo/order/cancelled")
    public Map<String, Object> demoOrderCancelled(
            @RequestParam(required = false) String orderNo,
            @RequestParam(defaultValue = "用户主动取消") String reason) {
        
        if (orderNo == null) {
            orderNo = "ORDER-CANCEL-" + System.currentTimeMillis();
        }

        rabbitMQProducer.sendOrderCancelledMessage(orderNo, reason);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "订单取消消息发送成功");
        result.put("orderNo", orderNo);
        result.put("reason", reason);
        return result;
    }

    // ==================== 优先级队列演示 ====================

    /**
     * 发送VIP订单消息演示
     */
    @PostMapping("/demo/vip-order")
    public Map<String, Object> demoVipOrder() {
        PaymentRecord paymentRecord = new PaymentRecord();
        paymentRecord.setId((int)(System.currentTimeMillis() % Integer.MAX_VALUE));
        paymentRecord.setOrderNo("VIP-ORDER-" + System.currentTimeMillis());
        paymentRecord.setAmount(BigDecimal.valueOf(random.nextDouble() * 5000 + 1000)); // VIP订单金额较高
        paymentRecord.setStatus(1); // 1表示成功
        paymentRecord.setCreateTime(new Date());

        rabbitMQProducer.sendVipOrderMessage(paymentRecord);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "VIP订单消息发送成功（高优先级）");
        result.put("data", paymentRecord);
        return result;
    }

    /**
     * 发送普通订单消息演示
     */
    @PostMapping("/demo/normal-order")
    public Map<String, Object> demoNormalOrder() {
        PaymentRecord paymentRecord = new PaymentRecord();
        paymentRecord.setId((int)(System.currentTimeMillis() % Integer.MAX_VALUE));
        paymentRecord.setOrderNo("NORMAL-ORDER-" + System.currentTimeMillis());
        paymentRecord.setAmount(BigDecimal.valueOf(random.nextDouble() * 500 + 10)); // 普通订单金额较低
        paymentRecord.setStatus(1); // 1表示成功
        paymentRecord.setCreateTime(new Date());

        rabbitMQProducer.sendNormalOrderMessage(paymentRecord);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "普通订单消息发送成功（普通优先级）");
        result.put("data", paymentRecord);
        return result;
    }

    // ==================== 批量测试演示 ====================

    /**
     * 批量发送各种类型消息演示
     */
    @PostMapping("/demo/batch")
    public Map<String, Object> demoBatchMessages(@RequestParam(defaultValue = "5") int count) {
        Map<String, Object> result = new HashMap<>();
        
        for (int i = 0; i < count; i++) {
            // 发送支付消息
            demoPaymentMessage();
            
            // 发送通知消息
            demoNotificationMessage("批量测试通知 #" + (i + 1));
            
            // 发送订单创建消息
            demoOrderCreated(null, "USER" + String.format("%03d", i + 1), random.nextDouble() * 200 + 50);
            
            // 随机发送VIP或普通订单
            if (random.nextBoolean()) {
                demoVipOrder();
            } else {
                demoNormalOrder();
            }
            
            // 偶尔发送延迟消息
            if (i % 3 == 0) {
                demoDelayMessage(1, null);
            }
            
            try {
                Thread.sleep(100); // 避免发送过快
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        result.put("success", true);
        result.put("message", "批量消息发送完成");
        result.put("count", count);
        result.put("types", "支付、通知、订单创建、VIP/普通订单、延迟消息");
        return result;
    }

    // ==================== 统计信息 ====================

    /**
     * 获取消息统计信息
     */
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", rabbitMQConsumer.getDetailedStats());
        return result;
    }

    /**
     * 重置统计信息
     */
    @PostMapping("/stats/reset")
    public Map<String, Object> resetStats() {
        rabbitMQConsumer.resetStats();
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "统计信息已重置");
        return result;
    }

    // ==================== 压力测试 ====================

    /**
     * 压力测试 - 快速发送大量消息
     */
    @PostMapping("/demo/stress-test")
    public Map<String, Object> stressTest(@RequestParam(defaultValue = "100") int messageCount) {
        long startTime = System.currentTimeMillis();
        
        for (int i = 0; i < messageCount; i++) {
            // 随机选择消息类型
            int messageType = random.nextInt(4);
            switch (messageType) {
                case 0:
                    demoPaymentMessage();
                    break;
                case 1:
                    demoNotificationMessage("压力测试消息 #" + (i + 1));
                    break;
                case 2:
                    demoVipOrder();
                    break;
                case 3:
                    demoNormalOrder();
                    break;
            }
        }
        
        long endTime = System.currentTimeMillis();
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "压力测试完成");
        result.put("messageCount", messageCount);
        result.put("duration", endTime - startTime + "ms");
        result.put("avgSpeed", String.format("%.2f msg/s", messageCount * 1000.0 / (endTime - startTime)));
        return result;
    }
}
