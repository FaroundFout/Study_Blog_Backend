-- 为关于页增加可扩展的结构化内容配置。
-- 执行前请先选择 study_blog 数据库；本迁移只增加字段并为现有站点配置填充默认内容。

ALTER TABLE `site_config`
  ADD COLUMN `about_page_json` LONGTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL
  COMMENT '关于页结构化内容 JSON'
  AFTER `about_me_md`;

UPDATE `site_config`
SET `about_page_json` = JSON_OBJECT(
  'profileSectionTitle', '站长档案',
  'profileTitle', '一个把学习、项目与\n写作慢慢织在一起的人',
  'profileBio', '我相信，记录与输出是最好的复盘。把每天一点点的思考、实践与灵感，慢慢种在这里。',
  'location', '中国 · 杭州',
  'timezone', 'UTC+8',
  'status', '持续学习中 / Building',
  'noteTitle', '关于本站的一些话',
  'focusTitle', '最近关注',
  'timelineTitle', '成长轨迹',
  'contactTitle', '联系与交流',
  'quote', 'Keep learning\nKeep growing',
  'contactNote', '真诚交流，互相成长。',
  'contactEmptyText', '联系方式尚未在站点配置中公开。',
  'githubNote', '项目、代码与开源',
  'bilibiliNote', '学习分享与实况',
  'xiaohongshuNote', '日常记录与灵感',
  'focusItems', JSON_ARRAY(
    JSON_OBJECT('title', '后端工程化', 'note', 'Spring Boot、模块化、可观测性与高可用实践'),
    JSON_OBJECT('title', '前端学习', 'note', 'TypeScript、React、现代化前端工程'),
    JSON_OBJECT('title', '提示词工程', 'note', 'Prompt 设计、上下文策略与工具链'),
    JSON_OBJECT('title', '独立游戏开发', 'note', '玩法设计、交互原型与系统实现')
  ),
  'milestones', JSON_ARRAY(
    JSON_OBJECT('date', '2024.04', 'text', '创建「我的学习日记」，开始系统记录与输出'),
    JSON_OBJECT('date', '2024.07', 'text', '发布第一个 Spring Boot 项目实践系列'),
    JSON_OBJECT('date', '2024.10', 'text', '开始前端系统学习，实践 TypeScript 与 React'),
    JSON_OBJECT('date', '2025.06', 'text', '启动独立游戏开发练习，完成第一个小原型'),
    JSON_OBJECT('date', '2026.01', 'text', '搭建知识库与笔记体系，沉淀方法论与模板')
  )
)
WHERE `about_page_json` IS NULL OR TRIM(`about_page_json`) = '';
