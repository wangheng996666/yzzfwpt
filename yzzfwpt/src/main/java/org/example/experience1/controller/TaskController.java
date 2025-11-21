package org.example.experience1.controller;

import jakarta.validation.Valid;
import org.example.experience1.log.FileLog;
import org.example.experience1.service.TaskService;
import org.example.experience1.vo.Task;
import org.example.experience1.vo.dto.PageResult;
import org.example.experience1.vo.param.PageParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/task")
public class TaskController {


    @Autowired
    private TaskService taskService;

    @FileLog(module = "任务管理", description = "访问任务列表页面")
    @GetMapping("/list")
    public String list(PageParam pageParam, Model model) {
        // 获取分页结果
        PageResult<Task> pageResult = taskService.getTasksByPage(pageParam);

        // 添加分页结果到模型
        model.addAttribute("pageResult", pageResult);
        model.addAttribute("pageParam", pageParam);

        List<Task> tasks = pageResult.getList();
        model.addAttribute("tasks", tasks);
        return "task/TaskList";
    }

    @FileLog(module = "任务管理", description = "查看任务详情", logParameters = true)
    @GetMapping("/{id}")
    public String view(@PathVariable Integer id, Model model) {
        Task task = taskService.getTaskById(id);
        model.addAttribute("task", task);
        return "task/TaskAdd";
    }

    @FileLog(module = "任务管理", description = "访问新建任务页面")
    @GetMapping("/new")
    public String showTaskForm(Model model) {
        model.addAttribute("task", new Task());
        return "Task/TaskAdd";
    }

//    @PostMapping
//    public String saveTask(@Valid @ModelAttribute Task task,
//                           BindingResult bindingResult,
//                           Model model) {
//        if (bindingResult.hasErrors()) {
//            model.addAttribute("validationErrors", bindingResult.getFieldErrors());
//            return "Task/TaskAdd";
//        }
//        try {
//            taskService.saveTask(task);
//            return "redirect:/task/list";
//        }catch(Exception e) {
//            model.addAttribute("Error", "保存任务失败："+e.getMessage());
//            return "Task/TaskAdd";
//        }
//
//    }

    @FileLog(module = "任务管理", description = "访问编辑任务页面", logParameters = true)
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Integer id, Model model) {
        Task task = taskService.getTaskById(id);
        model.addAttribute("task", task);
        return "task-form";
    }

//    @PostMapping("/update/{id}")
//    public String updateTask(@PathVariable Integer id, @ModelAttribute Task task) {
//        task.setId(id);
//        taskService.updateTask(task);
//        return "redirect:/task/list";
//    }

    @FileLog(module = "任务管理", description = "删除任务", logParameters = true, logResult = true)
    @GetMapping("/delete/{id}")
    public String deleteTask(@PathVariable Integer id) {
        taskService.deleteTask(id);
        return "redirect:/task/list";
    }

    @FileLog(module = "任务管理", description = "保存任务", logParameters = true, logResult = true)
    @PostMapping
    public String saveTask(@Valid @ModelAttribute Task task,
                           BindingResult bindingResult,
                           Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("validationErrors", bindingResult.getFieldErrors());
            return "Task/TaskAdd";
        }
        taskService.saveTask(task);
        return "redirect:/task/list";
    }

    @FileLog(module = "任务管理", description = "更新任务", logParameters = true, logResult = true)
    @PostMapping("/update/{id}")
    public String updateTask(@PathVariable Integer id, @Valid @ModelAttribute Task task, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("validationErrors", bindingResult.getFieldErrors());
            return "task-form"; // 注意：这里返回的视图是"task-form"，我们需要确保这个视图存在，或者统一为"Task/TaskAdd"
        }
        task.setId(id);
        taskService.updateTask(task);
        return "redirect:/task/list";
    }
}
