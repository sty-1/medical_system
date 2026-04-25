package com.ez.medical.service;

import com.ez.medical.entity.*;
import com.ez.medical.mapper.*;
import com.ez.medical.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private LoginLogMapper loginLogMapper;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private PatientMapper patientMapper;

    private static final int MAX_LOGIN_ATTEMPTS = 3;
    private static final int LOCK_DURATION_MINUTES = 10;

    public Map<String, Object> login(String username, String password) {
        String lockKey = "login:lock:" + username;
        Boolean isLocked = redisTemplate.hasKey(lockKey);
        if (Boolean.TRUE.equals(isLocked)) {
            throw new RuntimeException("账号已被锁定，请10分钟后再试");
        }

        String attemptsKey = "login:attempts:" + username;
        Integer attempts = (Integer) redisTemplate.opsForValue().get(attemptsKey);
        if (attempts == null) {
            attempts = 0;
        }

        User user = userMapper.findByUsername(username);
        if (user == null) {
            recordLoginAttempt(username, "failed", "用户不存在");
            throw new RuntimeException("用户不存在");
        }

        if (!user.getPassword().equals(password)) {
            attempts++;
            redisTemplate.opsForValue().set(attemptsKey, attempts, 30, TimeUnit.MINUTES);

            if (attempts >= MAX_LOGIN_ATTEMPTS) {
                redisTemplate.opsForValue().set(lockKey, "locked", LOCK_DURATION_MINUTES, TimeUnit.MINUTES);
                redisTemplate.delete(attemptsKey);
                recordLoginAttempt(username, "locked", "连续" + MAX_LOGIN_ATTEMPTS + "次密码错误");
                throw new RuntimeException("密码连续错误" + MAX_LOGIN_ATTEMPTS + "次，账号已锁定" + LOCK_DURATION_MINUTES + "分钟");
            }
            recordLoginAttempt(username, "failed", "密码错误，剩余尝试次数：" + (MAX_LOGIN_ATTEMPTS - attempts));
            throw new RuntimeException("密码错误，剩余尝试次数：" + (MAX_LOGIN_ATTEMPTS - attempts));
        }

        if (user.getStatus() == 0) {
            recordLoginAttempt(username, "failed", "账号已被禁用");
            throw new RuntimeException("账号已被禁用");
        }

        redisTemplate.delete(attemptsKey);

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        redisTemplate.opsForValue().set("token:" + user.getId(), token, 24, TimeUnit.HOURS);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);

        recordLoginAttempt(username, "success", "登录成功");
        return result;
    }

    private void recordLoginAttempt(String username, String status, String message) {
        try {
            LoginLog loginLog = new LoginLog();
            loginLog.setUsername(username);
            loginLog.setStatus(status);
            loginLog.setLoginTime(LocalDateTime.now());
            loginLog.setIp("127.0.0.1");
            loginLog.setDevice("PC");
            loginLogMapper.insert(loginLog);
        } catch (Exception e) {
            // 记录日志失败不影响登录
        }
    }

    public User getUserInfo(Integer userId) {
        return userMapper.findById(userId);
    }

    public User getUserByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    public void logout(Integer userId) {
        redisTemplate.delete("token:" + userId);
    }

    public void createUser(User user) {
        User existUser = userMapper.findByUsername(user.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setStatus(1);
        userMapper.insert(user);
    }

    @Transactional
    public Map<String, Object> register(Map<String, Object> params) {
        String username = (String) params.get("username");
        String password = (String) params.get("password");
        String name = (String) params.get("name");
        String phone = (String) params.get("phone");
        Integer role = (Integer) params.get("role");

        User existUser = userMapper.findByUsername(username);
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setName(name);
        user.setPhone(phone);
        user.setRole(role);
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.insert(user);

        if (role == 2) {
            Doctor doctor = new Doctor();
            doctor.setUserId(user.getId());
            doctor.setDepartment((String) params.get("department"));
            doctor.setTitle((String) params.get("title"));
            doctor.setSpecialty((String) params.get("specialty"));
            doctor.setDescription((String) params.get("description"));
            doctor.setStatus(1);
            doctor.setOnlineStatus(0);
            doctor.setCreateTime(LocalDateTime.now());
            doctor.setUpdateTime(LocalDateTime.now());
            doctorMapper.insert(doctor);
        } else if (role == 3) {
            Patient patient = new Patient();
            patient.setUserId(user.getId());
            patient.setIdCard((String) params.get("idCard"));
            patient.setAge((Integer) params.get("age"));
            patient.setGender((String) params.get("gender"));
            patient.setAddress((String) params.get("address"));
            patient.setEmergencyContact((String) params.get("emergencyContact"));
            patient.setEmergencyPhone((String) params.get("emergencyPhone"));
            patient.setCreateTime(LocalDateTime.now());
            patient.setUpdateTime(LocalDateTime.now());
            patientMapper.insert(patient);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        return result;
    }

    public void updateUser(User user) {
        user.setUpdateTime(LocalDateTime.now());
        userMapper.update(user);
    }

    public void updatePassword(Integer userId, String oldPassword, String newPassword) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!user.getPassword().equals(oldPassword)) {
            throw new RuntimeException("原密码错误");
        }
        user.setPassword(newPassword);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updatePassword(userId, newPassword);
    }

    public List<LoginLog> getLoginLogs(Integer userId, Integer limit) {
        return loginLogMapper.findByUserId(userId, limit);
    }

    public List<User> getAllUsers() {
        return userMapper.findAll();
    }

    public void deleteUser(Integer id) {
        userMapper.deleteById(id);
    }
}
