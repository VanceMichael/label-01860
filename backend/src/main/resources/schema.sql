SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;
SET character_set_connection = utf8mb4;

CREATE DATABASE IF NOT EXISTS mc_server DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE mc_server;

-- ----------------------------
-- 用户表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `email` VARCHAR(100) NOT NULL UNIQUE,
    `password` VARCHAR(128) NOT NULL,
    `avatar` VARCHAR(255) DEFAULT NULL,
    `role` TINYINT DEFAULT 0 COMMENT '0=user,1=admin',
    `status` TINYINT DEFAULT 1 COMMENT '0=disabled,1=active',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_username` (`username`),
    INDEX `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------
-- 公告表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `announcement` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `title` VARCHAR(200) NOT NULL,
    `content` TEXT NOT NULL,
    `status` TINYINT DEFAULT 0 COMMENT '0=draft,1=published',
    `author_id` BIGINT DEFAULT NULL,
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------
-- FAQ表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `faq` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `question` VARCHAR(500) NOT NULL,
    `answer` TEXT NOT NULL,
    `category` VARCHAR(50) NOT NULL,
    `sort_order` INT DEFAULT 0,
    `status` TINYINT DEFAULT 1 COMMENT '0=hidden,1=visible',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------
-- 服务器状态表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `server_status` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `server_ip` VARCHAR(100) DEFAULT NULL,
    `online_players` INT DEFAULT 0,
    `max_players` INT DEFAULT 100,
    `is_online` TINYINT(1) DEFAULT 0,
    `version` VARCHAR(20) DEFAULT NULL,
    `motd` VARCHAR(255) DEFAULT NULL,
    `checked_at` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------
-- 玩家统计表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `player_stat` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `player_name` VARCHAR(50) NOT NULL,
    `uuid` VARCHAR(64) DEFAULT NULL,
    `play_time_minutes` BIGINT DEFAULT 0,
    `achievements` INT DEFAULT 0,
    `blocks_placed` INT DEFAULT 0,
    `mobs_killed` INT DEFAULT 0,
    `last_online` DATETIME DEFAULT NULL,
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_player_name` (`player_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------
-- 玩家留言表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `feedback` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `content` TEXT NOT NULL,
    `contact` VARCHAR(200) DEFAULT NULL COMMENT '联系方式',
    `status` TINYINT DEFAULT 0 COMMENT '0=待处理,1=已处理,2=已忽略',
    `reply` TEXT DEFAULT NULL COMMENT '管理员回复',
    `reply_admin_id` BIGINT DEFAULT NULL,
    `reply_at` DATETIME DEFAULT NULL,
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_status` (`status`),
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------
-- 操作日志表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `operation_log` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT DEFAULT NULL,
    `action` VARCHAR(50) DEFAULT NULL,
    `module` VARCHAR(50) DEFAULT NULL,
    `ip` VARCHAR(50) DEFAULT NULL,
    `detail` VARCHAR(500) DEFAULT NULL,
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_module` (`module`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 初始数据
-- ============================================================

-- ----------------------------
-- 用户数据 (5条+) 密码均为 Admin123 / User1234
-- admin 密码: Admin123
-- 普通用户密码: User1234
-- ----------------------------
INSERT INTO `user` (`username`, `email`, `password`, `role`, `status`, `created_at`) VALUES
('admin',       'admin@mcserver.com',       '3b612c75a7b5048a435fb6ec81e52ff92d6d795a8b5a9c17070f6a63c97a53b2', 1, 1, '2024-01-01 10:00:00'),
('Steve_Pro',   'steve@mcserver.com',       'bd5cf8347e036cabe6cd37323186a02ef6c3589d19daaee31eeb2ae3b1507ebe', 0, 1, '2024-01-15 14:30:00'),
('Alex_Builder','alex@mcserver.com',        'bd5cf8347e036cabe6cd37323186a02ef6c3589d19daaee31eeb2ae3b1507ebe', 0, 1, '2024-02-10 09:20:00'),
('CreeperSlayer','creeper@mcserver.com',    'bd5cf8347e036cabe6cd37323186a02ef6c3589d19daaee31eeb2ae3b1507ebe', 0, 1, '2024-03-05 16:45:00'),
('DiamondQueen','diamond@mcserver.com',     'bd5cf8347e036cabe6cd37323186a02ef6c3589d19daaee31eeb2ae3b1507ebe', 0, 1, '2024-03-20 11:10:00'),
('RedstoneKing','redstone@mcserver.com',    'bd5cf8347e036cabe6cd37323186a02ef6c3589d19daaee31eeb2ae3b1507ebe', 0, 1, '2024-04-08 08:00:00'),
('EnderDragon99','ender@mcserver.com',      'bd5cf8347e036cabe6cd37323186a02ef6c3589d19daaee31eeb2ae3b1507ebe', 0, 0, '2024-04-15 20:30:00');

-- ----------------------------
-- 服务器状态 (1条即可，单例)
-- ----------------------------
INSERT INTO `server_status` (`server_ip`, `online_players`, `max_players`, `is_online`, `version`, `motd`, `checked_at`) VALUES
('play.mcserver.com', 42, 100, 1, '1.20.4', '欢迎来到 CraftWorld 服务器！畅享无限创造乐趣', NOW());

-- ----------------------------
-- 公告数据 (7条)
-- ----------------------------
INSERT INTO `announcement` (`title`, `content`, `status`, `author_id`, `created_at`) VALUES
('CraftWorld 服务器正式开服公告',
 '各位玩家大家好！CraftWorld 服务器现已正式开放，欢迎大家加入我们的大家庭。\n\n服务器版本为 1.20.4，支持生存、创造、冒险三种游戏模式。\n\n服务器地址：play.mcserver.com\n\n我们致力于为每一位玩家提供最优质的游戏体验，期待与你在方块世界中相遇！',
 1, 1, '2024-01-01 12:00:00'),

('春节限时活动：龙年大吉',
 '龙年春节活动正式开启！活动时间：2月9日-2月25日\n\n活动内容：\n1. 每日登录领取新春红包，内含钻石和稀有材料\n2. 完成春节专属任务链，获得限定称号「龙年之星」\n3. 建筑大赛：以「新春」为主题，优秀作品将获得丰厚奖励\n4. 限时商店上架春节皮肤和烟花道具\n\n祝大家新春快乐，游戏愉快！',
 1, 1, '2024-02-08 10:00:00'),

('服务器维护通知 - 3月例行维护',
 '服务器将于3月16日（周六）凌晨2:00-6:00进行例行维护。\n\n维护内容：\n1. 服务器硬件升级，提升运行性能\n2. 修复已知的区块加载延迟问题\n3. 更新反作弊系统至最新版本\n4. 数据库优化，提升查询速度\n\n维护期间将无法登录服务器，请各位玩家提前做好准备。维护完成后将第一时间通知。',
 1, 1, '2024-03-14 18:00:00'),

('新版本更新：冒险模式2.0上线',
 '经过两个月的精心开发，冒险模式2.0正式上线！\n\n更新内容：\n1. 全新地下城副本「暗影深渊」，包含5个Boss关卡\n2. 新增冒险者等级系统，最高可达50级\n3. 30+全新装备和武器，打造你的专属战斗风格\n4. 组队系统优化，支持最多6人组队挑战\n5. 新增成就系统，收集所有成就解锁隐藏奖励\n\n快来体验全新的冒险之旅吧！',
 1, 1, '2024-04-01 09:00:00'),

('首届建筑大赛获奖名单公布',
 '首届CraftWorld建筑大赛圆满结束！感谢所有参赛选手的精彩作品。\n\n获奖名单：\n🥇 金奖：Alex_Builder「空中花园」\n🥈 银奖：RedstoneKing「红石计算机」\n🥉 铜奖：Steve_Pro「中世纪城堡」\n\n优秀奖：DiamondQueen「水下宫殿」、CreeperSlayer「像素画廊」\n\n所有获奖作品已在服务器展览区永久展示，欢迎前往参观！奖品将在3个工作日内发放。',
 1, 1, '2024-05-15 14:00:00'),

('暑期活动预告：夏日冒险季',
 '暑期即将来临，CraftWorld准备了丰富的夏日活动！\n\n活动预告：\n1. 7月1日-8月31日：每周末双倍经验活动\n2. 7月15日：全新夏日主题地图开放\n3. 8月1日：PVP锦标赛开启报名\n4. 全程参与可获得限定称号「夏日勇者」\n\n更多详情将在活动开始前公布，敬请期待！',
 1, 1, '2024-06-20 10:00:00'),

('社区规范更新通知',
 '为了维护良好的游戏环境，我们对社区规范进行了更新：\n\n主要变更：\n1. 明确了聊天频道的使用规范\n2. 新增了交易保护机制说明\n3. 更新了举报流程和处理时效\n4. 增加了建筑保护区域的申请方式\n\n请所有玩家仔细阅读新版规范，共同维护我们的游戏社区。违规行为将按照规范进行处理。',
 1, 1, '2024-06-28 16:00:00');

-- ----------------------------
-- FAQ数据 (10条，覆盖多个分类)
-- ----------------------------
INSERT INTO `faq` (`question`, `answer`, `category`, `sort_order`, `status`) VALUES
('如何加入CraftWorld服务器？',
 '打开 Minecraft Java Edition 1.20.4 版本，点击「多人游戏」->「添加服务器」，在服务器地址栏输入 play.mcserver.com，点击完成后即可加入服务器。首次加入需要在官网注册账号。',
 '入门指南', 1, 1),

('服务器支持哪些Minecraft版本？',
 '目前服务器仅支持 Minecraft Java Edition 1.20.4 版本。请确保你的游戏客户端版本正确，使用其他版本可能无法正常连接。我们会在Minecraft发布重大更新后评估是否升级服务器版本。',
 '入门指南', 2, 1),

('新手入服后应该做什么？',
 '欢迎新玩家！建议按以下步骤开始：\n1. 使用 /spawn 命令前往主城\n2. 在主城公告牌了解服务器规则\n3. 使用 /kit starter 领取新手礼包\n4. 选择一个喜欢的方向出发，开始你的冒险\n5. 使用 /sethome 设置你的家\n\n遇到问题可以在聊天频道向其他玩家求助！',
 '入门指南', 3, 1),

('如何注册和登录官网账号？',
 '点击官网右上角的「注册」按钮，填写用户名、邮箱和密码即可完成注册。密码需要包含大小写字母和数字，长度至少6位。注册成功后使用用户名和密码登录。如果忘记密码，可以通过注册邮箱找回。',
 '账号相关', 4, 1),

('如何申请成为服务器管理员？',
 '管理员招募条件：\n1. 在服务器游戏时长超过200小时\n2. 无任何违规记录\n3. 积极参与社区活动和帮助新玩家\n4. 年满16周岁\n\n满足条件后，请联系现有管理员提交申请，我们会进行审核和面试。',
 '账号相关', 5, 1),

('遇到游戏Bug或问题怎么办？',
 '遇到Bug请按以下方式反馈：\n1. 游戏内使用 /report 命令提交Bug报告\n2. 在官网Q&A页面搜索是否有相关解答\n3. 加入我们的QQ群（123456789）联系管理员\n4. 发送邮件至 admin@mcserver.com\n\n请尽量详细描述Bug出现的情况和复现步骤，方便我们快速定位和修复。',
 '技术支持', 6, 1),

('服务器卡顿或无法连接怎么办？',
 '如果遇到连接问题，请尝试以下步骤：\n1. 检查你的网络连接是否正常\n2. 确认服务器地址是否正确：play.mcserver.com\n3. 查看官网首页的服务器状态是否显示在线\n4. 尝试重启Minecraft客户端\n5. 如果持续无法连接，可能是服务器正在维护，请关注公告\n\n如果以上方法都无法解决，请联系管理员。',
 '技术支持', 7, 1),

('服务器会定期重置地图吗？',
 '服务器不会定期重置主世界地图，玩家的建筑和物品是安全的。但以下情况可能会进行重置：\n1. Minecraft重大版本更新需要新地形时（会提前一个月通知）\n2. 末地和下界可能每季度重置一次以刷新资源\n3. 冒险模式的副本地图会定期更新\n\n任何重置操作都会提前在官网发布公告。',
 '服务器规则', 8, 1),

('服务器有哪些禁止行为？',
 '以下行为在服务器中被严格禁止：\n1. 使用任何形式的作弊工具或外挂\n2. 恶意破坏其他玩家的建筑\n3. 在聊天频道发布不当言论或广告\n4. 利用Bug进行刷物品等不正当操作\n5. 冒充管理员或进行诈骗\n\n违规者将根据情节严重程度给予警告、临时封禁或永久封禁处理。',
 '服务器规则', 9, 1),

('如何保护自己的建筑不被破坏？',
 '服务器提供完善的建筑保护机制：\n1. 使用木斧选择区域，输入 /claim 即可圈地保护\n2. 每位玩家初始拥有1000格圈地额度，游戏时长越长额度越多\n3. 使用 /trust 玩家名 可以授权其他玩家在你的领地内操作\n4. 使用 /untrust 玩家名 取消授权\n5. 主城周围500格范围为公共区域，不可圈地\n\n建议在开始大型建筑前先圈好地！',
 '服务器规则', 10, 1);

-- ----------------------------
-- 玩家统计数据 (10条)
-- ----------------------------
INSERT INTO `player_stat` (`player_name`, `uuid`, `play_time_minutes`, `achievements`, `blocks_placed`, `mobs_killed`, `last_online`, `created_at`) VALUES
('Steve_Pro',       'a1b2c3d4-e5f6-7890-abcd-ef1234567890', 15000, 85, 250000, 12000, '2024-06-28 22:30:00', '2024-01-15 14:30:00'),
('Alex_Builder',    'b2c3d4e5-f6a7-8901-bcde-f12345678901', 12500, 72, 380000,  8000, '2024-06-29 18:15:00', '2024-02-10 09:20:00'),
('CreeperSlayer',   'c3d4e5f6-a7b8-9012-cdef-123456789012', 10200, 68, 120000, 25000, '2024-06-29 21:00:00', '2024-03-05 16:45:00'),
('DiamondQueen',    'd4e5f6a7-b8c9-0123-defa-234567890123',  9800, 55,  95000,  6500, '2024-06-28 15:40:00', '2024-03-20 11:10:00'),
('RedstoneKing',    'e5f6a7b8-c9d0-1234-efab-345678901234',  8500, 90, 200000,  3000, '2024-06-29 20:00:00', '2024-04-08 08:00:00'),
('EnderDragon99',   'f6a7b8c9-d0e1-2345-fabc-456789012345',  7200, 48,  85000, 18000, '2024-06-27 12:00:00', '2024-04-15 20:30:00'),
('NetherWalker',    'a7b8c9d0-e1f2-3456-abcd-567890123456',  6800, 62, 110000, 15000, '2024-06-29 19:30:00', '2024-04-20 10:00:00'),
('PixelArtist',     'b8c9d0e1-f2a3-4567-bcde-678901234567',  5500, 35, 420000,  1200, '2024-06-28 20:00:00', '2024-05-01 14:00:00'),
('FarmMaster',      'c9d0e1f2-a3b4-5678-cdef-789012345678',  4800, 42, 180000,  4500, '2024-06-29 16:00:00', '2024-05-10 09:00:00'),
('SkyWarrior',      'd0e1f2a3-b4c5-6789-defa-890123456789',  3200, 28,  60000, 22000, '2024-06-29 23:00:00', '2024-06-01 18:00:00');

-- ----------------------------
-- 玩家留言数据 (5条)
-- ----------------------------
INSERT INTO `feedback` (`user_id`, `content`, `contact`, `status`, `reply`, `reply_admin_id`, `reply_at`, `created_at`) VALUES
(2, '服务器太棒了！希望能增加更多的小游戏模式，比如起床战争和空岛战争。游戏体验非常流畅，继续加油！', 'steve@mcserver.com', 1, '感谢您的支持！我们正在考虑新增小游戏模式，请继续关注我们的公告。', 1, '2024-06-20 10:00:00', '2024-06-18 14:30:00'),
(3, '建议增加领地传送功能，每次跑图太费时间了。另外，希望能优化一下服务器的TPS，有时候会卡。', NULL, 0, NULL, NULL, NULL, '2024-06-25 09:15:00'),
(4, '请问什么时候会更新到1.21版本？很期待新版本的内容！', 'creeper@qq.com', 1, '我们会在Mojang发布稳定版后尽快评估更新，请耐心等待。', 1, '2024-06-26 14:00:00', '2024-06-26 11:20:00'),
(5, '希望能增加玩家商店系统，方便玩家之间交易物品。现在只能靠喊话交易太不方便了。', NULL, 0, NULL, NULL, NULL, '2024-06-27 16:45:00'),
(6, '举报有玩家使用外挂，ID：Hacker123，在生存区恶意破坏别人建筑，请管理员处理。', NULL, 2, '已处理，该玩家已被封禁。', 1, '2024-06-28 09:00:00', '2024-06-28 08:30:00'),
(7, '建议增加每日签到奖励系统，鼓励玩家每天上线。另外，节日活动能不能多搞一些？', 'nether@mc.com', 0, NULL, NULL, NULL, '2024-06-29 12:00:00');

-- ----------------------------
-- 操作日志数据 (8条)
-- ----------------------------
INSERT INTO `operation_log` (`user_id`, `action`, `module`, `ip`, `detail`, `created_at`) VALUES
(1, '登录',   '认证',       '192.168.1.100', '管理员登录系统',                    '2024-06-28 09:00:00'),
(1, '创建',   '公告管理',   '192.168.1.100', '创建公告：社区规范更新通知',          '2024-06-28 09:15:00'),
(1, '更新状态','用户管理',   '192.168.1.100', '禁用用户：EnderDragon99',            '2024-06-28 09:30:00'),
(1, '创建',   'FAQ管理',    '192.168.1.100', '创建FAQ：如何保护自己的建筑不被破坏', '2024-06-28 10:00:00'),
(1, '更新状态','服务器管理', '192.168.1.100', '更新服务器状态：在线人数42',          '2024-06-28 10:30:00'),
(1, '登录',   '认证',       '10.0.0.50',     '管理员登录系统',                    '2024-06-29 08:00:00'),
(1, '更新',   '公告管理',   '10.0.0.50',     '更新公告：暑期活动预告',             '2024-06-29 08:30:00'),
(1, '创建',   'FAQ管理',    '10.0.0.50',     '创建FAQ：新手入服后应该做什么',       '2024-06-29 09:00:00');
