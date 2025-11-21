package org.example.experience1.controller;

//package com.example.demo.controller;

import org.example.experience1.log.FileLog;
import org.example.experience1.service.RoleService;
import org.example.experience1.service.UserService;
import org.example.experience1.vo.Role;
import org.example.experience1.vo.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

@Controller
public class IndexController {
    @Autowired
    private UserService userService;
    
    @Autowired
    private RoleService roleService;
    // 首页
    @FileLog(module = "系统", description = "访问首页")
    @GetMapping("/")
    public String home() {
        return "index";
    }

    // 登录页
    @FileLog(module = "认证", description = "访问登录页面")
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // 用户页面（需要USER角色）- 显示用户中心页面
    @FileLog(module = "用户", description = "访问用户页面")
    @GetMapping("/user")
    public String user() {
        // 显示用户中心页面
        return "user";
    }

    // 管理员页面（需要ADMIN角色）
    @FileLog(module = "管理员", description = "访问管理员页面")
    @GetMapping("/admin")
    public String admin() {
        // 显示blue-website-template-master前端内容
        return "admin/blue-website-template-master/index";
    }

    // 管理员页面（需要ADMIN角色）
    @GetMapping("/accessDenied")
    public String accessDenied() {
        return "error/403";
    }
    // 处理浏览器对favicon.ico的GET请求
    @GetMapping("/favicon.ico")
    public ResponseEntity<Void> handleFavicon() {
        // 返回204 No Content状态码，告知浏览器无需处理
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // 注册页面
    @FileLog(module = "认证", description = "访问注册页面")
    @GetMapping("/register")
    public String register(Model model) {
        // 获取所有角色列表并传递给前端
        List<Role> roles = roleService.findAll();
        model.addAttribute("roles", roles);
        return "register";
    }

    // 处理注册请求
    @FileLog(module = "认证", description = "处理用户注册", logParameters = true, logResult = true)
    @PostMapping("/register")
    public String handleRegister(@RequestParam String username,
                                @RequestParam String password,
                                @RequestParam String role,
                                Model model) {
        try {
            // 检查用户名是否已存在
            User existingUser = userService.findByUsername(username);
            if (existingUser != null) {
                model.addAttribute("error", "用户名已存在");
                return "register";
            }

            // 创建新用户
            User user = new User();
            user.setUsername(username);
            user.setPassword(new BCryptPasswordEncoder().encode(password));
            user.setEnabled(true);

            // 保存用户
            int userId = userService.saveUser(user);
            
            // 根据角色名称查找角色ID
            Role selectedRole = roleService.findByName(role);
            if (selectedRole != null) {
                // 为用户分配角色
                userService.assignRole(userId, selectedRole.getId());
            } else {
                throw new RuntimeException("角色不存在: " + role);
            }

            model.addAttribute("success", "注册成功！请登录。");
            return "register";
        } catch (Exception e) {
            model.addAttribute("error", "注册失败：" + e.getMessage());
            return "register";
        }
    }
}
