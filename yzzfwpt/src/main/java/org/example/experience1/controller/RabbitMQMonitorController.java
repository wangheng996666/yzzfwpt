package org.example.experience1.controller;

import org.example.experience1.service.RabbitMQConsumer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Controller
@ConditionalOnProperty(name = "app.rabbit.enabled", havingValue = "true")
@RequestMapping("/rabbitmq")
public class RabbitMQMonitorController {

    @Autowired
    private RabbitMQConsumer rabbitMQConsumer;

    /**
     * RabbitMQ监控页面
     */
    @GetMapping("/monitor")
    public String monitorPage(Model model) {
        // 获取消息统计信息
        ConcurrentHashMap<String, Object> stats = rabbitMQConsumer.getMessageStats();
        
        model.addAttribute("paymentMessageCount", rabbitMQConsumer.getPaymentMessageCount());
        model.addAttribute("notificationMessageCount", rabbitMQConsumer.getNotificationMessageCount());
        model.addAttribute("stats", stats);
        
        return "rabbitmq-monitor";
    }

    /**
     * 获取实时统计信息（API接口）
     */
    @GetMapping("/stats")
    @ResponseBody
    public Map<String, Object> getStats() {
        ConcurrentHashMap<String, Object> stats = rabbitMQConsumer.getMessageStats();
        
        ConcurrentHashMap<String, Object> result = new ConcurrentHashMap<>();
        result.put("paymentMessageCount", rabbitMQConsumer.getPaymentMessageCount());
        result.put("notificationMessageCount", rabbitMQConsumer.getNotificationMessageCount());
        result.put("stats", stats);
        result.put("timestamp", System.currentTimeMillis());
        
        return result;
    }
}
