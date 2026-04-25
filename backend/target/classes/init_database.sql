-- ============================================================
-- 数字医疗系统数据库初始化脚本
-- 适用于 MySQL 8.0+
-- ============================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS medical_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE medical_system;

-- ============================================================
-- 表结构创建
-- ============================================================

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名/工号',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `name` VARCHAR(50) NOT NULL COMMENT '姓名',
    `phone` VARCHAR(20) COMMENT '手机号',
    `email` VARCHAR(100) COMMENT '邮箱',
    `avatar` VARCHAR(255) COMMENT '头像URL',
    `role` INT NOT NULL DEFAULT 3 COMMENT '角色: 1-管理员 2-医生 3-患者',
    `status` INT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `id_card` VARCHAR(18) COMMENT '身份证号',
    `hospital_id` INT COMMENT '所属医院ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (`username`),
    INDEX idx_role (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 登录日志表
CREATE TABLE IF NOT EXISTS `login_log` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `user_id` INT COMMENT '用户ID',
    `username` VARCHAR(50) COMMENT '用户名',
    `ip` VARCHAR(50) COMMENT 'IP地址',
    `device` VARCHAR(100) COMMENT '设备信息',
    `status` VARCHAR(20) COMMENT '登录状态',
    `login_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

-- 科室表
CREATE TABLE IF NOT EXISTS `department` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(50) NOT NULL COMMENT '科室名称',
    `parent_id` INT DEFAULT 0 COMMENT '父科室ID',
    `description` TEXT COMMENT '科室描述',
    `image` VARCHAR(500) COMMENT '科室图片',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` INT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_parent_id (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科室表';

-- 患者表
CREATE TABLE IF NOT EXISTS `patient` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `user_id` INT NOT NULL COMMENT '用户ID',
    `id_card` VARCHAR(18) COMMENT '身份证号',
    `age` INT COMMENT '年龄',
    `gender` VARCHAR(10) COMMENT '性别',
    `address` VARCHAR(200) COMMENT '地址',
    `emergency_contact` VARCHAR(50) COMMENT '紧急联系人',
    `emergency_phone` VARCHAR(20) COMMENT '紧急联系电话',
    `medical_history` TEXT COMMENT '既往病史',
    `allergy_history` TEXT COMMENT '过敏史',
    `family_history` TEXT COMMENT '家族病史',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    INDEX idx_user_id (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='患者表';

-- 医生表
CREATE TABLE IF NOT EXISTS `doctor` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `user_id` INT NOT NULL COMMENT '用户ID',
    `department_id` INT COMMENT '科室ID',
    `department` VARCHAR(50) COMMENT '科室名称',
    `title` VARCHAR(50) COMMENT '职称',
    `specialty` VARCHAR(100) COMMENT '专长',
    `description` TEXT COMMENT '简介',
    `status` INT NOT NULL DEFAULT 1 COMMENT '状态: 0-待审核 1-正常 2-禁用',
    `online_status` INT DEFAULT 0 COMMENT '在线状态: 0-离线 1-在线',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    INDEX idx_user_id (`user_id`),
    INDEX idx_department (`department`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医生表';

-- 排班表
CREATE TABLE IF NOT EXISTS `schedule` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `doctor_id` INT NOT NULL COMMENT '医生ID',
    `schedule_date` DATE NOT NULL COMMENT '排班日期',
    `time_slot` VARCHAR(50) NOT NULL COMMENT '时段',
    `total_slots` INT NOT NULL DEFAULT 20 COMMENT '总号源',
    `used_slots` INT DEFAULT 0 COMMENT '已用号源',
    `status` INT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`doctor_id`) REFERENCES `doctor`(`id`) ON DELETE CASCADE,
    INDEX idx_doctor_id (`doctor_id`),
    INDEX idx_schedule_date (`schedule_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排班表';

-- 预约挂号表
CREATE TABLE IF NOT EXISTS `appointment` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `patient_id` INT NOT NULL COMMENT '患者ID',
    `doctor_id` INT NOT NULL COMMENT '医生ID',
    `schedule_id` INT COMMENT '排班ID',
    `appointment_time` DATETIME NOT NULL COMMENT '预约时间',
    `status` VARCHAR(10) NOT NULL DEFAULT '0' COMMENT '状态: 0-待确认 1-已确认 2-已完成 3-已取消 4-已过期',
    `reason` TEXT COMMENT '预约原因',
    `fee` DECIMAL(10,2) DEFAULT 50.00 COMMENT '挂号费',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`patient_id`) REFERENCES `patient`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`doctor_id`) REFERENCES `doctor`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`schedule_id`) REFERENCES `schedule`(`id`) ON DELETE SET NULL,
    INDEX idx_patient_id (`patient_id`),
    INDEX idx_doctor_id (`doctor_id`),
    INDEX idx_status (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约挂号表';

-- 电子病历表
CREATE TABLE IF NOT EXISTS `medical_record` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `patient_id` INT NOT NULL COMMENT '患者ID',
    `doctor_id` INT NOT NULL COMMENT '医生ID',
    `appointment_id` INT COMMENT '预约ID',
    `chief_complaint` TEXT COMMENT '主诉',
    `present_illness` TEXT COMMENT '现病史',
    `past_history` TEXT COMMENT '既往史',
    `physical_exam` TEXT COMMENT '体格检查',
    `diagnosis` TEXT COMMENT '诊断',
    `treatment` TEXT COMMENT '治疗方案',
    `advice` TEXT COMMENT '医嘱',
    `status` INT DEFAULT 1 COMMENT '状态: 0-草稿 1-已完成 2-已提交',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`patient_id`) REFERENCES `patient`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`doctor_id`) REFERENCES `doctor`(`id`) ON DELETE CASCADE,
    INDEX idx_patient_id (`patient_id`),
    INDEX idx_doctor_id (`doctor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电子病历表';

-- 药品表
CREATE TABLE IF NOT EXISTS `medicine` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `code` VARCHAR(50) NOT NULL UNIQUE COMMENT '药品编码',
    `name` VARCHAR(100) NOT NULL COMMENT '药品名称',
    `image` VARCHAR(500) COMMENT '药品图片',
    `specification` VARCHAR(100) COMMENT '规格',
    `unit` VARCHAR(20) COMMENT '单位',
    `price` DECIMAL(10,2) COMMENT '单价',
    `stock` INT DEFAULT 0 COMMENT '库存',
    `warning_stock` INT DEFAULT 10 COMMENT '预警库存',
    `type` VARCHAR(50) COMMENT '药品类型',
    `supplier` VARCHAR(100) COMMENT '供应商',
    `expiry_date` DATE COMMENT '有效期',
    `status` INT DEFAULT 1 COMMENT '状态: 0-下架 1-正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_code (`code`),
    INDEX idx_name (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品表';

-- 处方表
CREATE TABLE IF NOT EXISTS `prescription` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `prescription_no` VARCHAR(50) NOT NULL UNIQUE COMMENT '处方编号',
    `patient_id` INT NOT NULL COMMENT '患者ID',
    `doctor_id` INT NOT NULL COMMENT '医生ID',
    `medical_record_id` INT COMMENT '病历ID',
    `diagnosis` TEXT COMMENT '诊断',
    `medicines` TEXT COMMENT '药品明细(JSON)',
    `usage` VARCHAR(500) COMMENT '用法用量',
    `remark` VARCHAR(500) COMMENT '备注',
    `status` INT DEFAULT 1 COMMENT '状态: 0-已删除 1-草稿 2-待审核 3-已完成',
    `review_status` INT DEFAULT 0 COMMENT '审核状态: 0-待审核 1-通过 2-驳回',
    `review_remark` VARCHAR(500) COMMENT '审核备注',
    `reviewer_id` INT COMMENT '审核人ID',
    `review_time` DATETIME COMMENT '审核时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`patient_id`) REFERENCES `patient`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`doctor_id`) REFERENCES `doctor`(`id`) ON DELETE CASCADE,
    INDEX idx_prescription_no (`prescription_no`),
    INDEX idx_patient_id (`patient_id`),
    INDEX idx_doctor_id (`doctor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='处方表';

-- 在线问诊表
CREATE TABLE IF NOT EXISTS `consultation` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `patient_id` INT NOT NULL COMMENT '患者ID',
    `doctor_id` INT NOT NULL COMMENT '医生ID',
    `status` VARCHAR(10) NOT NULL DEFAULT '0' COMMENT '状态: 0-待接诊 1-进行中 2-已完成 3-已取消',
    `symptoms` TEXT COMMENT '症状描述',
    `diagnosis` TEXT COMMENT '诊断',
    `prescription` TEXT COMMENT '处方',
    `rating` INT COMMENT '评分',
    `comment` TEXT COMMENT '评价',
    `start_time` DATETIME COMMENT '开始时间',
    `end_time` DATETIME COMMENT '结束时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`patient_id`) REFERENCES `patient`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`doctor_id`) REFERENCES `doctor`(`id`) ON DELETE CASCADE,
    INDEX idx_patient_id (`patient_id`),
    INDEX idx_doctor_id (`doctor_id`),
    INDEX idx_status (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='在线问诊表';

-- 问诊消息表
CREATE TABLE IF NOT EXISTS `consultation_message` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `consultation_id` INT NOT NULL COMMENT '问诊ID',
    `sender_id` INT NOT NULL COMMENT '发送者ID',
    `sender_role` INT NOT NULL COMMENT '发送者角色',
    `message_type` VARCHAR(20) DEFAULT 'text' COMMENT '消息类型: text/image/file',
    `content` TEXT COMMENT '消息内容',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`consultation_id`) REFERENCES `consultation`(`id`) ON DELETE CASCADE,
    INDEX idx_consultation_id (`consultation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='问诊消息表';

-- 供应商表
CREATE TABLE IF NOT EXISTS `supplier` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '供应商ID',
    `name` VARCHAR(100) NOT NULL COMMENT '供应商名称',
    `address` VARCHAR(200) COMMENT '供应商地址',
    `latitude` DOUBLE COMMENT '纬度',
    `longitude` DOUBLE COMMENT '经度',
    `contact` VARCHAR(50) COMMENT '联系人',
    `phone` VARCHAR(20) COMMENT '联系电话',
    `status` INT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_name (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

-- 系统配置表
CREATE TABLE IF NOT EXISTS `system_config` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `config_key` VARCHAR(50) NOT NULL UNIQUE COMMENT '配置键',
    `config_value` VARCHAR(500) COMMENT '配置值',
    `description` VARCHAR(200) COMMENT '描述',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_config_key (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- ============================================================
-- 初始测试数据
-- ============================================================

-- 管理员账号 (用户名: admin, 密码: admin123)
INSERT INTO `user` (`username`, `password`, `name`, `phone`, `role`, `status`) VALUES
('admin', 'admin123', '系统管理员', '13800138001', 1, 1);

-- 医生账号 (密码: doctor123)
INSERT INTO `user` (`username`, `password`, `name`, `phone`, `role`, `status`) VALUES
('doctor1', 'doctor123', '张医生', '13800138002', 2, 1),
('doctor2', 'doctor123', '李医生', '13800138003', 2, 1),
('doctor3', 'doctor123', '王医生', '13800138004', 2, 1);

-- 科室数据
INSERT INTO `department` (`name`, `parent_id`, `description`, `sort_order`, `status`) VALUES
('内科', 0, '内科综合门诊', 1, 1),
('外科', 0, '外科综合门诊', 2, 1),
('儿科', 0, '儿科门诊', 3, 1),
('妇产科', 0, '妇产科门诊', 4, 1),
('骨科', 0, '骨科门诊', 5, 1),
('心内科', 1, '心血管内科', 1, 1),
('神经内科', 1, '神经内科', 2, 1),
('消化内科', 1, '消化内科', 3, 1);

-- 医生详细信息
INSERT INTO `doctor` (`user_id`, `department_id`, `department`, `title`, `specialty`, `description`, `status`) VALUES
(2, 6, '心内科', '主任医师', '高血压、冠心病、心律失常', '从事心血管内科临床工作20年，擅长高血压、冠心病、心律失常等疾病的诊治。', 1),
(3, 2, '外科', '副主任医师', '普外科、腔镜手术', '从事外科临床工作15年，擅长普外科常见疾病的诊治及腹腔镜手术。', 1),
(4, 3, '儿科', '主治医师', '儿童常见病、呼吸系统疾病', '从事儿科临床工作10年，擅长儿童常见病、多发病的诊治。', 1);

-- 患者账号 (密码: patient123)
INSERT INTO `user` (`username`, `password`, `name`, `phone`, `role`, `status`) VALUES
('patient1', 'patient123', '张三', '13800138005', 3, 1),
('patient2', 'patient123', '李四', '13800138006', 3, 1),
('patient3', 'patient123', '王五', '13800138007', 3, 1);

-- 患者详细信息
INSERT INTO `patient` (`user_id`, `id_card`, `age`, `gender`, `address`, `emergency_contact`, `emergency_phone`) VALUES
(5, '110101199001011234', 34, '男', '北京市朝阳区', '张父', '13900139001'),
(6, '110101199205055678', 32, '女', '北京市海淀区', '李母', '13900139002'),
(7, '110101198810109012', 36, '男', '北京市西城区', '王妻', '13900139003');

-- 排班数据
INSERT INTO `schedule` (`doctor_id`, `schedule_date`, `time_slot`, `total_slots`, `used_slots`, `status`) VALUES
(1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '上午 8:00-12:00', 20, 5, 1),
(1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '下午 14:00-18:00', 20, 3, 1),
(1, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '上午 8:00-12:00', 20, 8, 1),
(2, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '上午 8:00-12:00', 15, 2, 1),
(2, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '下午 14:00-18:00', 15, 6, 1),
(3, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '上午 8:00-12:00', 20, 10, 1),
(3, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '下午 14:00-18:00', 20, 4, 1);

-- 预约挂号数据
INSERT INTO `appointment` (`patient_id`, `doctor_id`, `appointment_time`, `status`, `reason`, `fee`) VALUES
(1, 1, DATE_ADD(NOW(), INTERVAL 1 DAY), '1', '头痛头晕', 50.00),
(2, 2, DATE_ADD(NOW(), INTERVAL 2 DAY), '0', '腹痛', 50.00),
(2, 1, DATE_ADD(NOW(), INTERVAL 3 DAY), '2', '高血压复查', 50.00);

-- 在线问诊数据
INSERT INTO `consultation` (`patient_id`, `doctor_id`, `status`, `symptoms`, `diagnosis`, `prescription`, `rating`, `comment`, `start_time`, `end_time`) VALUES
(1, 1, '0', '头痛、头晕', '待诊断', NULL, NULL, NULL, DATE_ADD(NOW(), INTERVAL -1 DAY), NULL),
(1, 1, '2', '咳嗽、流涕', '上呼吸道感染', '感冒灵颗粒 1盒', 5, '医生很专业，回复很快', DATE_ADD(NOW(), INTERVAL -3 DAY), DATE_ADD(NOW(), INTERVAL -3 DAY)),
(2, 1, '1', '胸闷、气短', '待诊断', NULL, NULL, NULL, DATE_ADD(NOW(), INTERVAL -1 DAY), NULL),
(2, 2, '0', '腹痛', '待诊断', NULL, NULL, NULL, DATE_ADD(NOW(), INTERVAL -2 DAY), NULL);

-- 电子病历数据
INSERT INTO `medical_record` (`patient_id`, `doctor_id`, `chief_complaint`, `present_illness`, `diagnosis`, `treatment`, `advice`, `status`) VALUES
(1, 1, '头痛头晕3天', '患者3天前受凉后出现头痛，伴有头晕，无恶心呕吐', '高血压', '硝苯地平缓释片 10mg 每日2次', '低盐低脂饮食，规律作息，定期复查血压', 2),
(2, 1, '咳嗽流涕2天', '患者2天前受凉后出现咳嗽，咳白色粘痰，伴有流涕', '上呼吸道感染', '感冒灵颗粒 1袋 每日3次', '多喝水，注意休息，避免受凉', 2);

-- 药品数据
INSERT INTO `medicine` (`code`, `name`, `specification`, `unit`, `price`, `stock`, `warning_stock`, `type`, `supplier`, `status`) VALUES
('MED001', '硝苯地平缓释片', '10mg*30片', '盒', 25.50, 100, 20, '处方药', '国药集团', 1),
('MED002', '感冒灵颗粒', '10g*9袋', '盒', 12.00, 200, 30, 'OTC', '白云山制药', 1),
('MED003', '阿莫西林胶囊', '0.5g*24粒', '盒', 18.00, 80, 15, '处方药', '华北制药', 1),
('MED004', '布洛芬缓释胶囊', '0.3g*20粒', '盒', 15.00, 150, 25, 'OTC', '中美史克', 1),
('MED005', '复方甘草片', '100片', '瓶', 8.00, 120, 20, 'OTC', '太极集团', 1),
('MED006', '维生素C片', '0.1g*100片', '瓶', 5.00, 300, 50, 'OTC', '华中药业', 1),
('MED007', '蒙脱石散', '3g*10袋', '盒', 20.00, 90, 20, 'OTC', '博福益普生', 1),
('MED008', '头孢克肟分散片', '0.1g*10片', '盒', 35.00, 60, 10, '处方药', '石药集团', 1);

-- 处方数据
INSERT INTO `prescription` (`prescription_no`, `patient_id`, `doctor_id`, `diagnosis`, `medicines`, `usage`, `remark`, `status`, `review_status`, `create_time`) VALUES
('RX20240301001', 1, 1, '高血压', '硝苯地平缓释片 10mg*1盒', '口服 每日2次 每次1片', '定期复查血压', 3, 1, DATE_ADD(NOW(), INTERVAL -2 DAY)),
('RX20240301002', 2, 1, '上呼吸道感染', '感冒灵颗粒 1盒', '口服 每日3次 每次1袋', '多喝水注意休息', 3, 1, DATE_ADD(NOW(), INTERVAL -3 DAY)),
('RX20240301003', 1, 2, '腹痛待查', '阿莫西林胶囊 0.5g*1盒', '口服 每日3次 每次2粒', '需进一步检查', 2, 0, DATE_ADD(NOW(), INTERVAL -1 DAY)),
('RX20240301004', 2, 3, '儿童感冒', '布洛芬混悬液 1瓶', '口服 每日3次 每次5ml', '体温超过38.5度时服用', 3, 1, DATE_ADD(NOW(), INTERVAL -4 DAY)),
('RX20240301005', 1, 1, '高血压复诊', '硝苯地平缓释片 10mg*2盒', '口服 每日2次 每次1片', '继续监测血压', 3, 2, DATE_ADD(NOW(), INTERVAL -5 DAY));

-- 供应商数据
INSERT INTO `supplier` (`name`, `address`, `latitude`, `longitude`, `contact`, `phone`, `status`) VALUES
('国药集团', '北京市朝阳区建国路88号', 39.9042, 116.4074, '李经理', '010-12345678', 1),
('华润医药', '上海市浦东新区世纪大道1000号', 31.2304, 121.4737, '张经理', '021-87654321', 1),
('上药控股', '上海市静安区北京西路1400号', 31.2287, 121.4605, '王经理', '021-12345678', 1);

-- 系统配置数据
INSERT INTO `system_config` (`config_key`, `config_value`, `description`) VALUES
('hospital_name', '数字医疗中心', '医院名称'),
('appointment_rule', '{"max_days": 30, "min_advance_hours": 2}', '预约规则'),
('consultation_timeout', '30', '问诊超时时间(分钟)'),
('medicine_warning_days', '90', '药品过期预警天数');

-- ============================================================
-- 执行完成
-- ============================================================
