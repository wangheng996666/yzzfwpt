package org.example.experience1.controller;

import org.example.experience1.service.RedisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis管理控制器
 * 提供Redis操作的Web接口
 */
@Controller
@RequestMapping("/redis")
public class RedisController {
    private static final Logger logger = LoggerFactory.getLogger(RedisController.class);

    @Autowired
    private RedisService redisService;

    /**
     * Redis监控页面
     */
    @GetMapping("/monitor")
    public String redisMonitor(Model model) {
        model.addAttribute("title", "Redis监控管理");
        
        // 检查Redis连接状态
        boolean isConnected = false;
        try {
            isConnected = redisService.testConnection();
        } catch (Exception e) {
            logger.warn("检查Redis连接时发生错误: {}", e.getMessage());
        }
        model.addAttribute("redisConnected", isConnected);
        
        return "redis/monitor";
    }

    /**
     * 测试Redis连接
     */
    @PostMapping("/test-connection")
    @ResponseBody
    public Map<String, Object> testConnection() {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean connected = redisService.testConnection();
            result.put("success", connected);
            result.put("message", connected ? "Redis连接正常" : "Redis连接失败");
            logger.info("Redis connection test result: {}", connected);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "连接测试异常: " + e.getMessage());
            logger.warn("Redis connection test error: {}", e.getMessage());
        }
        return result;
    }

    /**
     * 获取Redis信息
     */
    @GetMapping("/info")
    @ResponseBody
    public Map<String, Object> getRedisInfo() {
        Map<String, Object> result = new HashMap<>();
        try {
            String info = redisService.getRedisInfo();
            result.put("success", true);
            result.put("info", info);
            logger.info("Redis INFO:\n{}", info);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取Redis信息失败: " + e.getMessage());
            logger.warn("Get Redis INFO failed: {}", e.getMessage());
        }
        return result;
    }

    /**
     * 设置字符串缓存
     */
    @PostMapping("/set-string")
    @ResponseBody
    public Map<String, Object> setString(@RequestParam String key, 
                                       @RequestParam String value,
                                       @RequestParam(required = false) Long expireSeconds) {
        Map<String, Object> result = new HashMap<>();
        try {
            if (expireSeconds != null && expireSeconds > 0) {
                redisService.setString(key, value, expireSeconds, TimeUnit.SECONDS);
            } else {
                redisService.setString(key, value);
            }
            result.put("success", true);
            result.put("message", "设置成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "设置失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 获取字符串缓存
     */
    @GetMapping("/get-string")
    @ResponseBody
    public Map<String, Object> getString(@RequestParam String key) {
        Map<String, Object> result = new HashMap<>();
        try {
            String value = redisService.getString(key);
            result.put("success", true);
            result.put("value", value);
            result.put("exists", value != null);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 删除缓存
     */
    @PostMapping("/delete")
    @ResponseBody
    public Map<String, Object> delete(@RequestParam String key) {
        Map<String, Object> result = new HashMap<>();
        try {
            Boolean deleted = redisService.delete(key);
            result.put("success", true);
            result.put("deleted", deleted);
            result.put("message", deleted ? "删除成功" : "Key不存在");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 检查Key是否存在
     */
    @GetMapping("/exists")
    @ResponseBody
    public Map<String, Object> exists(@RequestParam String key) {
        Map<String, Object> result = new HashMap<>();
        try {
            Boolean exists = redisService.hasKey(key);
            result.put("success", true);
            result.put("exists", exists);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "检查失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 获取Key的过期时间
     */
    @GetMapping("/expire-time")
    @ResponseBody
    public Map<String, Object> getExpireTime(@RequestParam String key) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long expireTime = redisService.getExpire(key);
            result.put("success", true);
            result.put("expireTime", expireTime);
            result.put("message", expireTime == -1 ? "永不过期" : 
                                 expireTime == -2 ? "Key不存在" : 
                                 expireTime + "秒后过期");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取过期时间失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 设置Key的过期时间
     */
    @PostMapping("/set-expire")
    @ResponseBody
    public Map<String, Object> setExpire(@RequestParam String key, 
                                       @RequestParam Long seconds) {
        Map<String, Object> result = new HashMap<>();
        try {
            Boolean success = redisService.expire(key, seconds, TimeUnit.SECONDS);
            result.put("success", success);
            result.put("message", success ? "设置过期时间成功" : "Key不存在或设置失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "设置过期时间失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 获取所有匹配的Key
     */
    @GetMapping("/keys")
    @ResponseBody
    public Map<String, Object> getKeys(@RequestParam(defaultValue = "*") String pattern) {
        Map<String, Object> result = new HashMap<>();
        try {
            Set<String> keys = redisService.keys(pattern);
            result.put("success", true);
            result.put("keys", keys);
            result.put("count", keys.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取Keys失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * Hash操作 - 设置
     */
    @PostMapping("/hash/set")
    @ResponseBody
    public Map<String, Object> hSet(@RequestParam String key,
                                  @RequestParam String field,
                                  @RequestParam String value) {
        Map<String, Object> result = new HashMap<>();
        try {
            redisService.hSet(key, field, value);
            result.put("success", true);
            result.put("message", "Hash设置成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Hash设置失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * Hash操作 - 获取
     */
    @GetMapping("/hash/get")
    @ResponseBody
    public Map<String, Object> hGet(@RequestParam String key,
                                  @RequestParam String field) {
        Map<String, Object> result = new HashMap<>();
        try {
            Object value = redisService.hGet(key, field);
            result.put("success", true);
            result.put("value", value);
            result.put("exists", value != null);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Hash获取失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * Hash操作 - 获取所有
     */
    @GetMapping("/hash/get-all")
    @ResponseBody
    public Map<String, Object> hGetAll(@RequestParam String key) {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<Object, Object> hash = redisService.hGetAll(key);
            result.put("success", true);
            result.put("hash", hash);
            result.put("size", hash.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Hash获取失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * List操作 - 左侧添加
     */
    @PostMapping("/list/lpush")
    @ResponseBody
    public Map<String, Object> lPush(@RequestParam String key,
                                   @RequestParam String value) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long size = redisService.lPush(key, value);
            result.put("success", true);
            result.put("size", size);
            result.put("message", "List添加成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "List添加失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * List操作 - 获取范围
     */
    @GetMapping("/list/range")
    @ResponseBody
    public Map<String, Object> lRange(@RequestParam String key,
                                    @RequestParam(defaultValue = "0") Long start,
                                    @RequestParam(defaultValue = "-1") Long end) {
        Map<String, Object> result = new HashMap<>();
        try {
            result.put("success", true);
            result.put("list", redisService.lRange(key, start, end));
            result.put("size", redisService.lSize(key));
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "List获取失败: " + e.getMessage());
        }
        return result;
    }
}
