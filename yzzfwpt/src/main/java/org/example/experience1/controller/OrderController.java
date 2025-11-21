package org.example.experience1.controller;

import org.example.experience1.log.FileLog;
import org.example.experience1.service.OrderService;
import org.example.experience1.service.PaymentRecordService;
import org.example.experience1.service.PaymentService;
import org.example.experience1.service.ResourceService;
import org.example.experience1.vo.Order;
import org.example.experience1.vo.PaymentRecord;
import org.example.experience1.vo.Resource;
import org.example.experience1.vo.param.PaymentRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ResourceService resourceService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private PaymentRecordService paymentRecordService;

    @GetMapping("/list")
    @FileLog(module = "订单管理", description = "查看订单列表", logParameters = true, logResult = true)
    public String listOrders(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        List<Order> buyerOrders = orderService.getOrdersByBuyerId(userId);
        List<Order> sellerOrders = orderService.getOrdersBySellerId(userId);
        
        model.addAttribute("buyerOrders", buyerOrders);
        model.addAttribute("sellerOrders", sellerOrders);
        return "order/list";
    }

    @PostMapping("/create")
    @FileLog(module = "订单管理", description = "创建订单", logParameters = true, logResult = true)
    public String createOrder(HttpSession session, @RequestParam Integer resourceId) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        Resource resource = resourceService.getResourceById(resourceId);
        if (resource == null) {
            return "redirect:/resource/list";
        }
        
        // 不能购买自己的资源
        if (resource.getUserId().equals(userId)) {
            return "redirect:/resource/list";
        }
        
        Order order = new Order();
        order.setBuyerId(userId);
        order.setSellerId(resource.getUserId());
        order.setResourceId(resourceId);
        order.setAmount(resource.getPrice());
        
        orderService.createOrder(order);
        return "redirect:/order/list";
    }

    @GetMapping("/pay/{orderNo}")
    @FileLog(module = "订单管理", description = "访问支付页面", logParameters = true, logResult = true)
    public String payOrderPage(@PathVariable String orderNo, HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        Order order = orderService.getOrderByOrderNo(orderNo);
        if (order == null || !order.getBuyerId().equals(userId)) {
            return "redirect:/order/list";
        }
        
        model.addAttribute("order", order);
        return "order/pay";
    }

    @PostMapping("/pay")
    @FileLog(module = "订单管理", description = "支付订单", logParameters = true, logResult = true)
    public String payOrder(HttpSession session, @ModelAttribute PaymentRequest paymentRequest, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        // 检查用户选择的支付结果
        if ("failure".equals(paymentRequest.getPaymentResult())) {
            // 用户选择支付失败，直接重定向到失败页面
            String errorMsg = paymentRequest.getFailureReason();
            if ("其他原因".equals(errorMsg) && paymentRequest.getCustomReason() != null && !paymentRequest.getCustomReason().trim().isEmpty()) {
                errorMsg = paymentRequest.getCustomReason();
            }
            
            // 处理支付失败
            paymentService.processPayment(paymentRequest);
            
            // 对错误信息进行URL编码，避免特殊字符导致重定向失败
            try {
                String encodedErrorMessage = java.net.URLEncoder.encode(errorMsg, "UTF-8");
                return "redirect:/order/payment-result?orderNo=" + paymentRequest.getOrderNo() + "&status=failure&error=" + encodedErrorMessage;
            } catch (java.io.UnsupportedEncodingException encodingException) {
                // 如果编码失败，使用原始错误信息
                return "redirect:/order/payment-result?orderNo=" + paymentRequest.getOrderNo() + "&status=failure&error=" + errorMsg;
            }
        } else {
            // 用户选择支付成功
            try {
                paymentService.processPayment(paymentRequest);
                // 支付成功，重定向到支付结果页面
                return "redirect:/order/payment-result?orderNo=" + paymentRequest.getOrderNo() + "&status=success";
            } catch (Exception e) {
                // 系统异常情况，重定向到支付结果页面
                String errorMessage = e.getMessage();
                if (errorMessage == null || errorMessage.trim().isEmpty()) {
                    errorMessage = "支付处理过程中出现未知错误";
                }
                // 对错误信息进行URL编码，避免特殊字符导致重定向失败
                try {
                    String encodedErrorMessage = java.net.URLEncoder.encode(errorMessage, "UTF-8");
                    return "redirect:/order/payment-result?orderNo=" + paymentRequest.getOrderNo() + "&status=failure&error=" + encodedErrorMessage;
                } catch (java.io.UnsupportedEncodingException encodingException) {
                    // 如果编码失败，使用原始错误信息
                    return "redirect:/order/payment-result?orderNo=" + paymentRequest.getOrderNo() + "&status=failure&error=" + errorMessage;
                }
            }
        }
    }

    @GetMapping("/payment-result")
    @FileLog(module = "订单管理", description = "查看支付结果", logParameters = true, logResult = true)
    public String paymentResult(HttpSession session, @RequestParam String orderNo, @RequestParam String status, @RequestParam(required = false) String error, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        Order order = orderService.getOrderByOrderNo(orderNo);
        if (order == null || !order.getBuyerId().equals(userId)) {
            return "redirect:/order/list";
        }
        
        model.addAttribute("order", order);
        model.addAttribute("status", status);
        model.addAttribute("error", error);
        
        return "order/payment-result";
    }

    @GetMapping("/payment-records")
    @FileLog(module = "订单管理", description = "查看支付记录", logParameters = true, logResult = true)
    public String paymentRecords(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        // 获取用户的所有支付记录
        List<PaymentRecord> paymentRecords = paymentRecordService.getUserPaymentRecords(userId);
        
        model.addAttribute("paymentRecords", paymentRecords);
        return "order/payment-records";
    }
}