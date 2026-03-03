/*
 Navicat Premium Data Transfer

 Source Server         : JDBCconnect
 Source Server Type    : MySQL
 Source Server Version : 80039
 Source Host           : localhost:3306
 Source Schema         : study4092

 Target Server Type    : MySQL
 Target Server Version : 80039
 File Encoding         : 65001

 Date: 12/06/2025 19:43:31
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for student4092
-- ----------------------------
DROP TABLE IF EXISTS `student4092`;
CREATE TABLE `student4092`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `sex` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `age` int NULL DEFAULT NULL,
  `dept` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `email` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `remark` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of student4092
-- ----------------------------
INSERT INTO `student4092` VALUES (1, '丽丽', '女', 20, '信息系', NULL, NULL, NULL);
INSERT INTO `student4092` VALUES (4, '华华', '女', 21, '计算机学院', '3345', NULL, '无');
INSERT INTO `student4092` VALUES (5, '兰兰', '女', 19, '管理学院', '0805', NULL, '无');
INSERT INTO `student4092` VALUES (6, '苏苏', '女', 24, '信息学院', '3367', NULL, '无');
INSERT INTO `student4092` VALUES (7, '卡卡', '男', 25, '管理学院', '9980', '5678@qq.com', '无');

SET FOREIGN_KEY_CHECKS = 1;
