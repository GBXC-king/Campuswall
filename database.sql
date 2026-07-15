-- ============================================================
-- 校园事物墙系统 - 完整数据库脚本
-- 包含：建库、建表、插入测试数据
-- 使用方法：在 MySQL 中执行此脚本
-- ============================================================

-- 1. 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS campus_wall
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- 2. 使用数据库
USE campus_wall;

-- ============================================================
-- 3. 创建数据表
-- ============================================================

-- 用户表 (user)
CREATE TABLE IF NOT EXISTS user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID，主键自增',
    account VARCHAR(50) NOT NULL UNIQUE COMMENT '账号，只能为纯数字',
    password VARCHAR(100) NOT NULL COMMENT '密码，数字和字母组合',
    nickname VARCHAR(50) NOT NULL COMMENT '昵称，注册时默认为账号',
    avatar VARCHAR(255) DEFAULT '/default-avatar.png' COMMENT '头像URL路径',
    create_time DATETIME DEFAULT NOW() COMMENT '注册时间'
) COMMENT='用户表，存储所有注册用户的基本信息';

-- 帖子表 (post)
CREATE TABLE IF NOT EXISTS post (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '帖子ID，主键自增',
    user_id BIGINT NOT NULL COMMENT '发布者用户ID，外键关联user表',
    title VARCHAR(200) NOT NULL COMMENT '帖子标题',
    content TEXT NOT NULL COMMENT '帖子内容',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    collect_count INT DEFAULT 0 COMMENT '被收藏次数',
    create_time DATETIME DEFAULT NOW() COMMENT '发布时间',
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) COMMENT='帖子表，存储用户发布的所有帖子';

-- 评论表 (comment)
CREATE TABLE IF NOT EXISTS comment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '评论ID，主键自增',
    post_id BIGINT NOT NULL COMMENT '所属帖子ID，外键关联post表',
    user_id BIGINT NOT NULL COMMENT '评论者用户ID，外键关联user表',
    content TEXT NOT NULL COMMENT '评论内容',
    create_time DATETIME DEFAULT NOW() COMMENT '评论时间',
    FOREIGN KEY (post_id) REFERENCES post(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) COMMENT='评论表，存储用户对帖子的评论';

-- 用户收藏表 (user_favorite)
CREATE TABLE IF NOT EXISTS user_favorite (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '收藏记录ID，主键自增',
    user_id BIGINT NOT NULL COMMENT '收藏者用户ID，外键关联user表',
    post_id BIGINT NOT NULL COMMENT '被收藏的帖子ID，外键关联post表',
    create_time DATETIME DEFAULT NOW() COMMENT '收藏时间',
    UNIQUE KEY uk_user_post (user_id, post_id),
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (post_id) REFERENCES post(id) ON DELETE CASCADE
) COMMENT='用户收藏表，记录用户收藏的帖子，一个用户不能重复收藏同一帖子';

-- ============================================================
-- 4. 插入测试数据
-- ============================================================

-- 插入测试用户（密码为数字+字母组合）
INSERT INTO user (account, password, nickname, avatar, create_time) VALUES
('2021001', 'abc123456', '小明', '/default-avatar.png', NOW()),
('2021002', 'pass7890', '小红', '/default-avatar.png', NOW()),
('2021003', 'test2024', '阿强', '/default-avatar.png', NOW()),
('2021004', 'hello567', '校园达人', '/default-avatar.png', NOW());

-- 插入测试帖子
INSERT INTO post (user_id, title, content, view_count, collect_count, create_time) VALUES
(1, '图书馆自习室座位预约攻略', '最近很多同学反映图书馆座位紧张，我整理了一份详细的座位预约攻略，包括最佳预约时间、各楼层座位分布图、以及避开高峰的小技巧。希望能帮到大家！', 128, 15, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(2, '学校食堂新品试吃报告', '今天去三食堂尝试了新品麻辣香锅，味道真的很不错！价格也很实惠，人均15元左右。推荐大家可以去试试，记得错峰去哦。', 256, 32, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(3, '寻找一起打篮球的伙伴', '本人大二，喜欢打篮球，想组建一个固定的篮球小队，每周三周五下午活动。有兴趣的同学可以留言或者私信我！', 89, 8, DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(1, '期末复习资料分享', '整理了一些高数和线代的复习资料，包括往年真题和重点笔记。需要的朋友可以私信我，免费分享！', 512, 67, DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(4, '校园摄影大赛作品征集', '学校即将举办春季摄影大赛，主题是"校园的春天"，奖品丰厚，欢迎大家踊跃投稿！详情请关注学校公众号。', 345, 45, DATE_SUB(NOW(), INTERVAL 1 HOUR));

-- 插入测试评论
INSERT INTO comment (post_id, user_id, content, create_time) VALUES
(1, 2, '太及时了，正好需要这个攻略！', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(1, 3, '请问早上几点开始预约比较好？', DATE_SUB(NOW(), INTERVAL 20 HOUR)),
(2, 1, '昨天去吃了，确实不错，推荐加鱼豆腐！', DATE_SUB(NOW(), INTERVAL 12 HOUR)),
(2, 4, '三食堂什么时候人最少？', DATE_SUB(NOW(), INTERVAL 6 HOUR)),
(3, 1, '我想加入！周三下午几点？', DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(4, 2, '求资料！高数快挂了...', DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(5, 3, '已经投稿了，期待结果！', DATE_SUB(NOW(), INTERVAL 30 MINUTE));

-- 插入测试收藏记录
INSERT INTO user_favorite (user_id, post_id, create_time) VALUES
(1, 2, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(1, 5, DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(2, 1, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(2, 4, DATE_SUB(NOW(), INTERVAL 8 HOUR)),
(3, 1, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(4, 2, DATE_SUB(NOW(), INTERVAL 6 HOUR));

-- ============================================================
-- 5. 验证数据
-- ============================================================

SELECT '用户表数据' AS 表名, COUNT(*) AS 记录数 FROM user
UNION ALL
SELECT '帖子表数据', COUNT(*) FROM post
UNION ALL
SELECT '评论表数据', COUNT(*) FROM comment
UNION ALL
SELECT '收藏表数据', COUNT(*) FROM user_favorite;
