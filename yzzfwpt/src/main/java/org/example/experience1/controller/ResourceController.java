package org.example.experience1.controller;

import org.example.experience1.log.FileLog;
import org.example.experience1.service.ResourceService;
import org.example.experience1.vo.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/resource")
public class ResourceController {

    @Autowired
    private ResourceService resourceService;

    @GetMapping("/list")
    @FileLog(module = "资源管理", description = "查看资源列表", logParameters = true, logResult = true)
    public String listResources(Model model) {
        List<Resource> resources = resourceService.getAllResources();
        model.addAttribute("resources", resources);
        return "resource/list";
    }

    @GetMapping("/my")
    @FileLog(module = "资源管理", description = "查看我的资源", logParameters = true, logResult = true)
    public String myResources(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        List<Resource> resources = resourceService.getResourcesByUserId(userId);
        model.addAttribute("resources", resources);
        return "resource/my";
    }

    @GetMapping("/add")
    @FileLog(module = "资源管理", description = "访问添加资源页面", logParameters = true, logResult = true)
    public String addResourcePage() {
        return "resource/add";
    }

    @PostMapping("/add")
    @FileLog(module = "资源管理", description = "添加资源", logParameters = true, logResult = true)
    public String addResource(HttpSession session, @ModelAttribute Resource resource) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        resource.setUserId(userId);
        resourceService.addResource(resource);
        return "redirect:/resource/my";
    }

    @GetMapping("/edit/{id}")
    @FileLog(module = "资源管理", description = "访问编辑资源页面", logParameters = true, logResult = true)
    public String editResourcePage(@PathVariable Integer id, HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        Resource resource = resourceService.getResourceById(id);
        if (resource == null || !resource.getUserId().equals(userId)) {
            return "redirect:/resource/my";
        }
        model.addAttribute("resource", resource);
        return "resource/edit";
    }

    @PostMapping("/edit/{id}")
    @FileLog(module = "资源管理", description = "编辑资源", logParameters = true, logResult = true)
    public String editResource(@PathVariable Integer id, HttpSession session, @ModelAttribute Resource resource) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        Resource existingResource = resourceService.getResourceById(id);
        if (existingResource == null || !existingResource.getUserId().equals(userId)) {
            return "redirect:/resource/my";
        }
        resource.setId(id);
        resource.setUserId(userId);
        resourceService.updateResource(resource);
        return "redirect:/resource/my";
    }

    @PostMapping("/delete/{id}")
    @FileLog(module = "资源管理", description = "删除资源", logParameters = true, logResult = true)
    public String deleteResource(@PathVariable Integer id, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        Resource resource = resourceService.getResourceById(id);
        if (resource != null && resource.getUserId().equals(userId)) {
            resourceService.deleteResource(id);
        }
        return "redirect:/resource/my";
    }
}