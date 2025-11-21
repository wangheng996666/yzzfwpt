package org.example.experience1.controller;

import org.example.experience1.log.FileLog;
import org.example.experience1.service.MenuService;
import org.example.experience1.vo.Menu;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/menu")
public class MenuController {

    @Autowired
    private MenuService menuService;

    /**
     * 菜单列表页面
     */
    @FileLog(module = "菜单管理", description = "访问菜单列表页面")
    @GetMapping("/page")
    public String list(Model model) {
        // 获取菜单树
        List<Menu> menuTree = menuService.getMenuTree();
        model.addAttribute("menuTree", menuTree);
        return "admin/menu_list";
    }

    /**
     * 获取所有菜单数据（API接口）
     */
    @FileLog(module = "菜单管理", description = "获取所有菜单数据")
    @GetMapping("/list")
    @ResponseBody
    public ResponseEntity<List<Menu>> getAllMenus() {
        List<Menu> menus = menuService.findAll();
        return ResponseEntity.ok(menus);
    }

    /**
     * 获取菜单树数据（API接口）
     */
    @FileLog(module = "菜单管理", description = "获取菜单树数据")
    @GetMapping("/tree")
    @ResponseBody
    public ResponseEntity<List<Menu>> getMenuTree() {
        List<Menu> menuTree = menuService.getMenuTree();
        return ResponseEntity.ok(menuTree);
    }

    /**
     * 根据ID获取菜单（API接口）
     */
    @FileLog(module = "菜单管理", description = "根据ID获取菜单", logParameters = true)
    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<Menu> getMenuById(@PathVariable Integer id) {
        Menu menu = menuService.findById(id);
        if (menu != null) {
            return ResponseEntity.ok(menu);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 添加菜单（API接口）
     */
    @FileLog(module = "菜单管理", description = "添加菜单", logParameters = true, logResult = true)
    @PostMapping("/add")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addMenu(@RequestBody Menu menu) {
        Map<String, Object> result = new HashMap<>();
        try {
            Integer menuId = menuService.saveMenu(menu);
            result.put("code", 200);
            result.put("msg", "菜单添加成功");
            result.put("menuId", menuId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "菜单添加失败：" + e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 更新菜单（API接口）
     */
    @FileLog(module = "菜单管理", description = "更新菜单", logParameters = true, logResult = true)
    @PutMapping("/update")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateMenu(@RequestBody Menu menu) {
        Map<String, Object> result = new HashMap<>();
        try {
            menuService.updateMenu(menu);
            result.put("code", 200);
            result.put("msg", "菜单更新成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "菜单更新失败：" + e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 删除菜单（API接口）
     */
    @FileLog(module = "菜单管理", description = "删除菜单", logParameters = true, logResult = true)
    @DeleteMapping("/delete/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteMenu(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            menuService.deleteMenu(id);
            result.put("code", 200);
            result.put("msg", "菜单删除成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "菜单删除失败：" + e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 批量删除菜单（API接口）
     */
    @DeleteMapping("/delete")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteMenus(@RequestBody List<Integer> ids) {
        Map<String, Object> result = new HashMap<>();
        try {
            for (Integer id : ids) {
                menuService.deleteMenu(id);
            }
            result.put("code", 200);
            result.put("msg", "菜单删除成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "菜单删除失败：" + e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 为角色分配菜单权限（API接口）
     */
    @PostMapping("/assign")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> assignMenuToRole(@RequestParam Integer roleId, @RequestParam Integer menuId) {
        Map<String, Object> result = new HashMap<>();
        try {
            menuService.assignMenuToRole(roleId, menuId);
            result.put("code", 200);
            result.put("msg", "菜单权限分配成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "菜单权限分配失败：" + e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 移除角色的菜单权限（API接口）
     */
    @DeleteMapping("/remove")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> removeMenuFromRole(@RequestParam Integer roleId, @RequestParam Integer menuId) {
        Map<String, Object> result = new HashMap<>();
        try {
            menuService.removeMenuFromRole(roleId, menuId);
            result.put("code", 200);
            result.put("msg", "菜单权限移除成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "菜单权限移除失败：" + e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }
}