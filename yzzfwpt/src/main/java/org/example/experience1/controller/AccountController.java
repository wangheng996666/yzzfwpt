package org.example.experience1.controller;

import org.example.experience1.log.FileLog;
import org.example.experience1.service.AccountService;
import org.example.experience1.vo.Account;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/account")
public class AccountController {

    @Autowired
    private AccountService accountService;

    @GetMapping("/info")
    @FileLog(module = "账户管理", description = "查看账户信息", logParameters = true, logResult = true)
    public String accountInfo(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        Account account = accountService.getAccountByUserId(userId);
        model.addAttribute("account", account);
        return "account/info";
    }
}