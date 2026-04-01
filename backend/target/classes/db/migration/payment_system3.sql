/*
 Navicat MySQL Data Transfer

 Source Server         : Mysql5.6
 Source Server Type    : MySQL
 Source Server Version : 50651
 Source Host           : localhost:3306
 Source Schema         : payment_system

 Target Server Type    : MySQL
 Target Server Version : 50651
 File Encoding         : 65001

 Date: 04/02/2026 00:32:34
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for appointment
-- ----------------------------
DROP TABLE IF EXISTS `appointment`;
CREATE TABLE `appointment`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `cashier_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '收费员编号',
  `patient_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '患者姓名',
  `window_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '窗口编号',
  `appointment_time` datetime(0) NOT NULL COMMENT '预约时间',
  `detail_info` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '预约详情（JSON格式存储）',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `cashier_ip_address` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '收费窗口IP地址',
  `display_ip_address` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '显示屏IP地址',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_window_code`(`window_code`) USING BTREE,
  INDEX `idx_cashier_code`(`cashier_code`) USING BTREE,
  INDEX `idx_patient_name`(`patient_name`) USING BTREE,
  INDEX `idx_appointment_time`(`appointment_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 65 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '预约信息表' ROW_FORMAT = Compact;

-- ----------------------------
-- Records of appointment
-- ----------------------------
INSERT INTO `appointment` VALUES (1, 'C001', '张三', 'W001', '2025-12-19 09:00:00', '{\"tests\":[{\"name\":\"血常规\",\"specification\":\"空腹检测\",\"price\":30.00,\"quantity\":1,\"amount\":30.00},{\"name\":\"尿常规\",\"specification\":\"晨尿检测\",\"price\":20.00,\"quantity\":1,\"amount\":20.00},{\"name\":\"肝功能\",\"specification\":\"空腹检测\",\"price\":50.00,\"quantity\":1,\"amount\":50.00}]}', '2025-12-18 23:49:58', '2025-12-18 23:49:58', 'admin', NULL, '常规检查预约', NULL, NULL);
INSERT INTO `appointment` VALUES (2, 'C002', '李四', 'W002', '2025-12-19 10:30:00', '{\"tests\":[{\"name\":\"CT扫描\",\"specification\":\"胸部CT\",\"price\":150.00,\"quantity\":1,\"amount\":150.00},{\"name\":\"X光片\",\"specification\":\"胸部X光\",\"price\":80.00,\"quantity\":1,\"amount\":80.00}]}', '2025-12-18 23:49:58', '2025-12-18 23:49:58', 'admin', NULL, '影像检查预约', NULL, NULL);

-- ----------------------------
-- Table structure for payment_refund
-- ----------------------------
DROP TABLE IF EXISTS `payment_refund`;
CREATE TABLE `payment_refund`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `cashier_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '收费员编号',
  `patient_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '患者姓名',
  `window_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '窗口编号',
  `type` tinyint(4) NOT NULL COMMENT '类型：1-收费详情，2-支付方式明细，3-退费信息明细',
  `total_amount` decimal(10,2) NOT NULL COMMENT '总金额（单位：元）',
  `detail_info` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '详情信息（JSON格式存储）',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `cashier_ip_address` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '收费窗口IP地址',
  `display_ip_address` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '显示屏IP地址',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_window_code`(`window_code`) USING BTREE,
  INDEX `idx_cashier_code`(`cashier_code`) USING BTREE,
  INDEX `idx_patient_name`(`patient_name`) USING BTREE,
  INDEX `idx_type`(`type`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 207 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '缴退费信息表' ROW_FORMAT = Compact;

-- ----------------------------
-- Records of payment_refund
-- ----------------------------
INSERT INTO `payment_refund` VALUES (1, 'C001', '张三', 'W001', 1, 150.00, '{\"medicines\":[{\"name\":\"阿莫西林\",\"specification\":\"0.5g*24粒\",\"price\":25.00,\"quantity\":2,\"amount\":50.00},{\"name\":\"布洛芬\",\"specification\":\"0.2g*20粒\",\"price\":15.00,\"quantity\":2,\"amount\":30.00},{\"name\":\"感冒灵\",\"specification\":\"10g*10袋\",\"price\":7.00,\"quantity\":10,\"amount\":70.00}]}', '2025-12-18 18:15:27', '2025-12-18 18:15:27', 'admin', NULL, '药品收费', NULL, NULL);
INSERT INTO `payment_refund` VALUES (2, 'C002', '李四', 'W002', 2, 80.00, '{\"paymentMethods\":[{\"method\":\"现金\",\"amount\":30.00},{\"method\":\"医保卡\",\"amount\":50.00}]}', '2025-12-18 18:15:27', '2025-12-18 18:15:27', 'admin', NULL, '支付方式明细', NULL, NULL);

-- ----------------------------
-- Table structure for sys_admin
-- ----------------------------
DROP TABLE IF EXISTS `sys_admin`;
CREATE TABLE `sys_admin`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '密码（MD5加密）',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `status` tinyint(4) NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `login_fail_count` int(11) NULL DEFAULT 0 COMMENT '登录失败次数',
  `lock_time` datetime(0) NULL DEFAULT NULL COMMENT '锁定时间',
  `last_login_time` datetime(0) NULL DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '最后登录IP',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人',
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'admin' COMMENT '角色：admin-管理员，user-普通用户',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '管理员账户表' ROW_FORMAT = Compact;

-- ----------------------------
-- Records of sys_admin
-- ----------------------------
INSERT INTO `sys_admin` VALUES (1, 'admin', '0192023a7bbd73250516f069df18b500', '系统管理员', '18566699191', '767849478@qq.com', 1, 1, NULL, '2026-02-03 22:28:01', '0:0:0:0:0:0:0:1', '2025-12-17 17:46:25', '2026-02-03 22:28:18', NULL, NULL, NULL, 'admin');
INSERT INTO `sys_admin` VALUES (2, 'testuser', 'cc03e747a6afbbcbf8be7668acfebee5', '测试用户', '15896321122', '123123@qq.com', 1, 2, NULL, '2025-12-17 22:56:05', '127.0.0.1', '2025-12-17 19:18:49', '2025-12-17 22:57:12', NULL, NULL, NULL, 'user');
INSERT INTO `sys_admin` VALUES (3, 'newuser', '25d55ad283aa400af464c76d713c07ad', 'Updated User', '13900139000', 'updated@example.com', 1, 1, NULL, '2025-12-17 23:31:27', '127.0.0.1', '2025-12-17 21:35:55', '2025-12-18 16:41:32', NULL, NULL, NULL, 'admin');
INSERT INTO `sys_admin` VALUES (4, '测试1', 'e10adc3949ba59abbe56e057f20f883e', '吴雨桐', '18534059979', '11113317@qq.com', 1, 0, NULL, NULL, NULL, '2025-12-17 21:40:25', '2025-12-17 23:08:51', NULL, NULL, NULL, 'user');

-- ----------------------------
-- Table structure for sys_login_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_login_log`;
CREATE TABLE `sys_login_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名',
  `login_ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '登录IP',
  `login_location` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '登录地点',
  `browser` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '浏览器',
  `os` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作系统',
  `status` tinyint(4) NOT NULL COMMENT '登录状态：0-失败，1-成功',
  `message` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '登录消息',
  `login_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '登录时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 112 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '登录日志表' ROW_FORMAT = Compact;

-- ----------------------------
-- Records of sys_login_log
-- ----------------------------
INSERT INTO `sys_login_log` VALUES (1, 'admin', '127.0.0.1', 'IP:127.0.0.1', 'Downloading Tool', 'Unknown', 0, '密码错误', '2025-12-17 18:32:54');
INSERT INTO `sys_login_log` VALUES (2, 'admin', '127.0.0.1', 'IP:127.0.0.1', 'Downloading Tool', 'Unknown', 0, '密码错误', '2025-12-17 18:34:20');
INSERT INTO `sys_login_log` VALUES (111, 'admin', '0:0:0:0:0:0:0:1', 'IP:0:0:0:0:0:0:0:1', 'Chrome 14', 'Windows 10', 1, '登录成功', '2026-02-03 22:28:01');

-- ----------------------------
-- Table structure for window
-- ----------------------------
DROP TABLE IF EXISTS `window`;
CREATE TABLE `window`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `window_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '窗口编号',
  `window_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '窗口名称',
  `location` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '窗口位置',
  `cashier_ip_address` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '收费窗口IP地址',
  `display_ip_address` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '显示屏IP地址',
  `online_status` tinyint(1) NOT NULL DEFAULT 0 COMMENT '窗口在线状态（0：离线，1：在线）',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_window_code`(`window_code`) USING BTREE,
  UNIQUE INDEX `uk_cashier_ip_address`(`cashier_ip_address`) USING BTREE,
  UNIQUE INDEX `uk_display_ip_address`(`display_ip_address`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '窗口信息表' ROW_FORMAT = Compact;

-- ----------------------------
-- Records of window
-- ----------------------------
INSERT INTO `window` VALUES (1, '001阿松大', '00122阿松大', '大厅', '192.168.31.66', '127.0.0.2', 0, '2025-12-18 16:23:24', '2026-02-04 00:31:13', 'admin', 'admin', '0011');
INSERT INTO `window` VALUES (2, '001', '001', '大厅', '127.0.0.1', '192.168.31.63', 1, '2025-12-18 16:47:21', '2026-02-04 00:31:08', 'admin', 'admin', '0011');

SET FOREIGN_KEY_CHECKS = 1;
