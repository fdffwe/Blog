-- =============================================
-- 博客系统 - 测试数据
-- =============================================

USE blog_system;

-- =============================================
-- 用户测试数据
-- =============================================
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `email`, `avatar`, `status`) VALUES
(1, 'admin',    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '管理员小明', 'admin@blog.com',   'https://example.com/avatars/admin.png',   1),
(2, 'zhangsan', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '张三',       'zhangsan@blog.com', 'https://example.com/avatars/zhangsan.png', 1),
(3, 'lisi',     '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '李四',       'lisi@blog.com',     'https://example.com/avatars/lisi.png',     1),
(4, 'wangwu',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '王五',       'wangwu@blog.com',   'https://example.com/avatars/wangwu.png',   1);

-- =============================================
-- 分类测试数据
-- =============================================
INSERT INTO `category` (`id`, `name`, `description`, `sort_order`) VALUES
(1, '后端开发', 'Java、Go、Python 等后端技术文章',      1),
(2, '前端开发', 'Vue、React、CSS 等前端技术文章',        2),
(3, '数据库',   'MySQL、Redis、MongoDB 等数据库相关',    3),
(4, ' DevOps',  'CI/CD、Docker、K8s 等运维相关',         4),
(5, '杂谈',     '技术之外的闲谈与思考',                   5);

-- =============================================
-- 标签测试数据
-- =============================================
INSERT INTO `tag` (`id`, `name`, `color`) VALUES
(1, 'Java',      '#E74C3C'),
(2, 'Spring',    '#27AE60'),
(3, 'Vue',       '#3498DB'),
(4, 'MySQL',     '#E67E22'),
(5, 'Docker',    '#1ABC9C'),
(6, 'Redis',     '#9B59B6'),
(7, 'Go',        '#00ADD8'),
(8, '算法',      '#F39C12'),
(9, '设计模式',  '#E91E63'),
(10,'最佳实践',  '#2ECC71');

-- =============================================
-- 文章测试数据
-- =============================================
INSERT INTO `article` (`id`, `title`, `summary`, `content`, `author_id`, `category_id`, `status`, `view_count`, `is_top`, `is_deleted`) VALUES
(1,
 'Spring Boot 3 快速入门指南',
 '本文介绍 Spring Boot 3 的核心特性与快速搭建项目的方法。',
 '# Spring Boot 3 快速入门\n\nSpring Boot 3 基于 Spring Framework 6，需要 Java 17+。\n\n## 核心特性\n- 原生镜像支持\n- 可观测性增强\n- Jakarta EE 9 迁移\n\n## 快速开始\n```bash\nspring init --boot-version=3.0.0 my-app\n```',
 1, 1, 1, 1280, 1, 0),

(2,
 'Vue 3 Composition API 实战',
 '深入理解 Vue 3 Composition API 的使用场景与最佳实践。',
 '# Vue 3 Composition API\n\n## setup() 函数\n\nComposition API 的核心是 setup 函数...\n\n## ref vs reactive\n\n- `ref`：用于基本类型\n- `reactive`：用于对象类型',
 2, 2, 1, 960, 0, 0),

(3,
 'MySQL 索引优化实践',
 '分享 MySQL 索引优化的 10 条实用建议，助你写出高性能 SQL。',
 '# MySQL 索引优化\n\n## 最左前缀原则\n\n联合索引必须遵循最左前缀匹配...\n\n## 覆盖索引\n\n使用覆盖索引避免回表查询...',
 3, 3, 1, 2100, 0, 0),

(4,
 'Docker Compose 编排微服务',
 '使用 Docker Compose 一键启动开发环境中的所有服务。',
 '# Docker Compose 微服务编排\n\n```yaml\nversion: "3.8"\nservices:\n  mysql:\n    image: mysql:8.0\n  redis:\n    image: redis:7\n```',
 1, 4, 1, 756, 0, 0),

(5,
 'Redis 缓存实战：从入门到精通',
 '全面介绍 Redis 的数据结构、持久化方案以及常见问题的解决方案。',
 '# Redis 缓存实战\n\n## 五种基本数据类型\n\n1. String\n2. Hash\n3. List\n4. Set\n5. ZSet\n\n## 缓存穿透解决方案\n\n- 布隆过滤器\n- 缓存空值',
 2, 3, 1, 1530, 1, 0),

(6,
 'Go 语言并发编程模式',
 'Go 的 goroutine 和 channel 让并发编程变得简单，本文总结常见并发模式。',
 '# Go 并发编程\n\n## Goroutine\n\n```go\ngo func() {\n    // 并发执行\n}()\n```\n\n## Channel\n\n```go\nch := make(chan int, 10)\n```',
 4, 1, 1, 830, 0, 0),

(7,
 '关于技术写作的一些思考',
 '聊聊我为什么开始写博客，以及技术写作带给我的收获。',
 '# 关于技术写作\n\n技术写作不仅是知识的输出，更是学习的深化。\n\n费曼学习法告诉我们：能把复杂概念讲清楚，才是真正的理解。',
 1, 5, 1, 420, 0, 0),

-- 一篇草稿状态的文章
(8,
 '设计模式：单例模式的 N 种写法',
 '深入探讨单例模式的各种实现方式及其优缺点。',
 '# 单例模式\n\n## 饿汉式\n## 懒汉式\n## 双重检查锁\n## 静态内部类\n## 枚举',
 3, 1, 0, 0, 0, 0),

-- 一篇已删除的文章
(9,
 '已废弃的旧版部署方案',
 '此文章已废弃。',
 '旧版内容...',
 1, 4, 1, 50, 0, 1);

-- =============================================
-- 文章-标签关联测试数据
-- =============================================
INSERT INTO `article_tag` (`id`, `article_id`, `tag_id`) VALUES
(1,  1, 1),    -- Spring Boot 3 → Java
(2,  1, 2),    -- Spring Boot 3 → Spring
(3,  1, 10),   -- Spring Boot 3 → 最佳实践
(4,  2, 3),    -- Vue 3 → Vue
(5,  3, 4),    -- MySQL 索引 → MySQL
(6,  3, 10),   -- MySQL 索引 → 最佳实践
(7,  4, 5),    -- Docker Compose → Docker
(8,  5, 6),    -- Redis 缓存 → Redis
(9,  6, 7),    -- Go 并发 → Go
(10, 6, 8),    -- Go 并发 → 算法
(11, 7, 10),   -- 技术写作 → 最佳实践
(12, 8, 1),    -- 设计模式 → Java
(13, 8, 9);    -- 设计模式 → 设计模式

-- =============================================
-- 评论测试数据
-- =============================================
INSERT INTO `comment` (`id`, `article_id`, `user_id`, `parent_id`, `reply_to_user_id`, `content`, `status`) VALUES
-- 文章1的评论
(1,  1, 2, NULL, NULL, '这篇文章写得真好，Spring Boot 3 的新特性总结得很全面！', 1),
(2,  1, 3, 1,    2,    '同意，特别是原生镜像那部分，对生产部署很有帮助。', 1),
(3,  1, 4, 1,    2,    '请问有没有关于 AOT 编译的更详细介绍？', 1),
(4,  1, 1, 3,    4,    '后续会单独出一篇 AOT 编译的专题文章。', 1),

-- 文章3的评论
(5,  3, 1, NULL, NULL, '最左前缀原则讲得很透彻，收藏了！', 1),
(6,  3, 2, 5,    1,    '覆盖索引那里能再展开讲讲吗？', 1),

-- 文章5的评论
(7,  5, 3, NULL, NULL, '缓存穿透的解决方案非常实用，感谢分享。', 1),
(8,  5, 4, NULL, NULL, '补充一点：也可以使用互斥锁来防止缓存击穿。', 1);
