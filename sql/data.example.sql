/*
 Navicat Premium Dump SQL

 Source Server         : localhost
 Source Server Type    : MySQL
 Source Server Version : 80042 (8.0.42)
 Source Host           : localhost:3306
 Source Schema         : study_blog

 Target Server Type    : MySQL
 Target Server Version : 80042 (8.0.42)
 File Encoding         : 65001

 Date: 18/04/2026 18:45:47
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Records of article
-- ----------------------------
INSERT INTO `article` VALUES (1, '从 0 到 1 搭建个人学习博客后端', 'build-study-blog-backend', '记录如何使用 Spring Boot 3、MyBatis-Plus、JWT 搭出一个适合个人二次开发的博客后端。', NULL, '# 从 0 到 1 搭建个人学习博客后端\n\n这篇文章记录项目初始化、鉴权、统一响应结构、分页与后台管理设计。\n\n## 关键点\n- Spring Boot 3 + Java 17\n- JWT + Redis 黑名单\n- MyBatis-Plus 分页与逻辑删除', NULL, 1, 1, 'published', 1, 129, 83, 1, '2026-04-01 20:00:00', '2026-04-01 19:30:00', '2026-04-15 00:34:05', 0);
INSERT INTO `article` VALUES (2, 'MySQL 索引设计学习笔记', 'mysql-index-notes', '整理常见索引失效场景、联合索引设计原则，以及个人项目里最常用的索引策略。', NULL, '# MySQL 索引设计学习笔记\n\n最近在整理博客系统的表结构，顺手复习了索引。\n\n## 联合索引\n- 最左前缀匹配\n- 覆盖索引优先\n- 根据高频筛选字段建索引', NULL, 1, 2, 'published', 0, 77, 69, 2, '2026-04-05 21:15:00', '2026-04-05 20:30:00', '2026-04-14 20:18:26', 0);
INSERT INTO `article` VALUES (3, 'Redis 在退出登录场景中的实践', 'redis-token-blacklist', '用 Redis 存 JWT 黑名单，做一个足够稳的后台退出登录方案。', NULL, '# Redis 在退出登录场景中的实践\n\n退出登录时，将 token 的 jti 存入 Redis，TTL 与 token 剩余生命周期保持一致。', NULL, 1, 1, 'draft', 0, 12, 48, 3, NULL, '2026-04-08 20:00:00', '2026-04-08 20:00:00', 0);

-- ----------------------------
-- Records of article_category
-- ----------------------------
INSERT INTO `article_category` VALUES (1, 'Java 后端', 'java-backend', 1, 'Spring Boot、接口设计、工程化实践', '2026-04-01 10:00:00', '2026-04-01 10:00:00', 0);
INSERT INTO `article_category` VALUES (2, '数据库设计', 'database-design', 2, 'MySQL 表设计、索引、SQL 优化', '2026-04-01 10:00:00', '2026-04-01 10:00:00', 0);
INSERT INTO `article_category` VALUES (3, '项目复盘', 'project-review', 3, '项目搭建、重构与复盘记录', '2026-04-01 10:00:00', '2026-04-01 10:00:00', 0);

-- ----------------------------
-- Records of article_tag
-- ----------------------------
INSERT INTO `article_tag` VALUES (1, 'Spring Boot', 'spring-boot', '2026-04-01 10:00:00', '2026-04-01 10:00:00', 0);
INSERT INTO `article_tag` VALUES (2, 'MySQL', 'mysql', '2026-04-01 10:00:00', '2026-04-01 10:00:00', 0);
INSERT INTO `article_tag` VALUES (3, 'Redis', 'redis', '2026-04-01 10:00:00', '2026-04-01 10:00:00', 0);
INSERT INTO `article_tag` VALUES (4, 'JWT', 'jwt', '2026-04-01 10:00:00', '2026-04-01 10:00:00', 0);
INSERT INTO `article_tag` VALUES (5, 'MyBatis-Plus', 'mybatis-plus', '2026-04-01 10:00:00', '2026-04-01 10:00:00', 0);

-- ----------------------------
-- Records of article_tag_rel
-- ----------------------------
INSERT INTO `article_tag_rel` VALUES (1, 1, 1, '2026-04-01 20:00:00', '2026-04-01 20:00:00', 0);
INSERT INTO `article_tag_rel` VALUES (2, 1, 4, '2026-04-01 20:00:00', '2026-04-01 20:00:00', 0);
INSERT INTO `article_tag_rel` VALUES (3, 1, 5, '2026-04-01 20:00:00', '2026-04-01 20:00:00', 0);
INSERT INTO `article_tag_rel` VALUES (4, 2, 2, '2026-04-05 21:15:00', '2026-04-05 21:15:00', 0);
INSERT INTO `article_tag_rel` VALUES (5, 3, 3, '2026-04-08 20:00:00', '2026-04-08 20:00:00', 0);
INSERT INTO `article_tag_rel` VALUES (6, 3, 4, '2026-04-08 20:00:00', '2026-04-08 20:00:00', 0);

-- ----------------------------
-- Records of friend_link
-- ----------------------------
INSERT INTO `friend_link` VALUES (1, '代码札记', 'https://example.com/code-notes', NULL, '记录后端学习与源码阅读的个人博客。', 'approved', 1, '2026-04-01 13:00:00', '2026-04-01 13:00:00', 0);
INSERT INTO `friend_link` VALUES (2, '数据库小册', 'https://example.com/db-handbook', NULL, '偏数据库与 SQL 优化方向的技术站点。', 'approved', 2, '2026-04-01 13:10:00', '2026-04-01 13:10:00', 0);
INSERT INTO `friend_link` VALUES (3, '前端实验室', 'https://example.com/frontend-lab', NULL, '准备联动做前后端分离练习。', 'pending', 3, '2026-04-01 13:20:00', '2026-04-01 13:20:00', 0);

-- ----------------------------
-- Records of project_info
-- ----------------------------
INSERT INTO `project_info` VALUES (1, 'Study Blog API', 'study-blog-api', '个人学习博客后端 MVP，支持文章、日记、项目、资源和后台管理。', '# Study Blog API\n\n一个适合个人二次开发的博客后端。', 'Java 17, Spring Boot 3, MyBatis-Plus, MySQL, Redis', 'https://github.com/example/study-blog-api', NULL, NULL, '2026-03-20', '2026-04-10', 'completed', 1, 1, '2026-04-01 18:00:00', '2026-04-10 18:00:00', 0);
INSERT INTO `project_info` VALUES (2, 'Daily Study Dashboard', 'daily-study-dashboard', '计划中的学习数据看板，未来会展示周报、月报和学习热力图。', '# Daily Study Dashboard\n\n用于把学习日记沉淀成可视化数据。', 'Vue 3, TypeScript, ECharts, Spring Boot', 'https://github.com/example/daily-study-dashboard', 'https://demo.example.com/study-dashboard', NULL, '2026-04-01', NULL, 'ongoing', 2, 1, '2026-04-02 18:00:00', '2026-04-10 18:00:00', 0);
INSERT INTO `project_info` VALUES (3, 'Redis Playground', 'redis-playground', '用来实验缓存、限流、黑名单、延迟队列等 Redis 场景。', '# Redis Playground\n\n一个偏实验性质的小项目。', 'Java, Redis, Docker', 'https://github.com/example/redis-playground', NULL, NULL, '2026-04-10', NULL, 'planning', 3, 0, '2026-04-10 18:00:00', '2026-04-10 18:00:00', 0);

-- ----------------------------
-- Records of resource_collection
-- ----------------------------
INSERT INTO `resource_collection` VALUES (1, '后端学习路线', 'backend-roadmap', '整理后端学习中最常回看的文章、教程和文档。', 1, '2026-04-01 12:00:00', '2026-04-01 12:00:00', 0);
INSERT INTO `resource_collection` VALUES (2, '效率工具箱', 'dev-tools', '平时写代码、画图、管理任务常用的工具集合。', 2, '2026-04-01 12:00:00', '2026-04-01 12:00:00', 0);

-- ----------------------------
-- Records of resource_item
-- ----------------------------
INSERT INTO `resource_item` VALUES (1, 1, 'Spring Boot 官方文档', 'Spring Boot 3 官方参考文档，查配置和自动装配很好用。', 'https://spring.io/projects/spring-boot', NULL, 'Spring', 'Spring Boot,官方文档', 1, '2026-04-01 12:10:00', '2026-04-01 12:10:00', 0);
INSERT INTO `resource_item` VALUES (2, 1, 'MyBatis-Plus 指南', 'MyBatis-Plus 官方快速入门与分页、逻辑删除文档。', 'https://baomidou.com/', NULL, 'MyBatis-Plus', 'ORM,分页', 2, '2026-04-01 12:10:00', '2026-04-01 12:10:00', 0);
INSERT INTO `resource_item` VALUES (3, 2, 'draw.io', '常用来画接口流程和数据库关系图。', 'https://app.diagrams.net/', NULL, 'draw.io', '画图,工具', 1, '2026-04-01 12:20:00', '2026-04-01 12:20:00', 0);
INSERT INTO `resource_item` VALUES (4, 2, 'Apifox', '调试接口和整理接口文档时很好用。', 'https://apifox.com/', NULL, 'Apifox', '接口调试,API', 2, '2026-04-01 12:20:00', '2026-04-01 12:20:00', 0);

-- ----------------------------
-- Records of site_config
-- ----------------------------
INSERT INTO `site_config` VALUES (1, '我的学习日记', '记录学习、项目和成长过程', '学习小屋', '一个持续学习的开发者', NULL, NULL, 'https://github.com/your-username', NULL, NULL, 'your-email@example.com', '一名后端开发学习者，享受构建应用的乐趣。', '保持好奇，持续学习', '2026-04-01 11:00:00', '2026-04-18 01:24:54', 0);

-- ----------------------------
-- Records of study_diary
-- ----------------------------
INSERT INTO `study_diary` VALUES (1, '2026-04-06', '补完博客后端的鉴权链路', '今天把登录、拦截器、Redis 黑名单和当前用户信息获取全部串起来了。', '专注', 3.50, 'JWT,Redis,后端', 'public', '2026-04-06 22:00:00', '2026-04-06 22:00:00', 0);
INSERT INTO `study_diary` VALUES (2, '2026-04-07', '整理文章、标签和分类关系', '把文章分类、标签、文章标签关联都重新梳理了一遍，顺便验证了公开查询接口。', '平稳', 2.00, 'MyBatis-Plus,博客', 'public', '2026-04-07 21:00:00', '2026-04-16 22:44:41', 1);
INSERT INTO `study_diary` VALUES (3, '2026-04-08', '私有复盘：第一版还欠哪些能力', '记录了评论、草稿自动保存、访问分析、SEO 等后续功能规划。', '思考', 1.50, '规划,复盘', 'private', '2026-04-08 22:10:00', '2026-04-08 22:10:00', 0);
INSERT INTO `study_diary` VALUES (4, '2026-04-16', 'ai并非万能', '幸好懂一点后端，不然真搓不出来这个网站', 'tired', 0.00, NULL, 'public', '2026-04-16 22:44:20', '2026-04-16 22:44:20', 0);

-- ----------------------------
-- Records of sys_user
-- 默认密码: Admin123!
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', '$2a$10$UzUiSSmpnSKt38.XIdtZpeDste61Ud9Z97qkhzoQkdA8r7nM.NEsG', '站长', 'ADMIN', NULL, 1, '2026-04-01 10:00:00', '2026-04-01 10:00:00', 0);


-- ----------------------------
-- Records of uploaded_file
-- 以下为示例数据，使用示例 OSS URL
-- ----------------------------
INSERT INTO `uploaded_file` VALUES (1, 'avatar.jpg', 'demo-avatar.jpg', 'blog/upload/2026/04/17/demo-avatar.jpg', 'https://example-bucket.oss-cn-example.aliyuncs.com/blog/upload/2026/04/17/demo-avatar.jpg', 45358, 'image/jpeg', '2026-04-17 15:46:37', '2026-04-17 15:46:37', 0);

SET FOREIGN_KEY_CHECKS = 1;
