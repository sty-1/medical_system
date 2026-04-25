package com.ez.medical.controller;

import com.ez.medical.common.Result;
import com.ez.medical.entity.LoginLog;
import com.ez.medical.entity.User;
import com.ez.medical.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        try {
            String username = params.get("username");
            String password = params.get("password");
            Map<String, Object> result = userService.login(username, password);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/info")
    public Result<?> getUserInfo(HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            return Result.success(userService.getUserInfo(userId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Integer id) {
        try {
            return Result.success(userService.getUserInfo(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/logout")
    public Result<?> logout(HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            userService.logout(userId);
            return Result.success("退出成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/create")
    public Result<User> createUser(@RequestBody User user) {
        try {
            userService.createUser(user);
            User newUser = userService.getUserByUsername(user.getUsername());
            return Result.success("创建成功", newUser);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody Map<String, Object> params) {
        try {
            Map<String, Object> result = userService.register(params);
            return Result.success("注册成功", result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/update")
    public Result<?> updateUser(@RequestBody User user) {
        try {
            userService.updateUser(user);
            return Result.success("更新成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/password")
    public Result<?> updatePassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            String oldPassword = params.get("oldPassword");
            String newPassword = params.get("newPassword");
            userService.updatePassword(userId, oldPassword, newPassword);
            return Result.success("密码修改成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/login-logs")
    public Result<List<LoginLog>> getLoginLogs(HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            Integer role = (Integer) request.getAttribute("role");
            Integer limit = 30;
            if (role == 1) {
                return Result.success(userService.getLoginLogs(null, limit));
            }
            return Result.success(userService.getLoginLogs(userId, limit));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<List<User>> getAllUsers() {
        try {
            return Result.success(userService.getAllUsers());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteUser(@PathVariable Integer id) {
        try {
            userService.deleteUser(id);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
