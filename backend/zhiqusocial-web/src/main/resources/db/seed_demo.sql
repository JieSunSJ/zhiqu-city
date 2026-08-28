-- 志趣同城演示数据（帖子20 + 活动10 = 30条主数据，并附带点赞/评论）
SET NAMES utf8mb4;
USE zhiqusocial;

-- 修正已有用户昵称/城市（避免乱码）
UPDATE `user` SET nickname='张三', city='北京', intro='喜欢徒步和咖啡' WHERE id=1;
UPDATE `user` SET nickname='李四', city='上海', intro='周末摄影师' WHERE id=2;
UPDATE `user` SET nickname='王五', city='广州', intro='羽毛球爱好者' WHERE id=3;
UPDATE `user` SET nickname='赵六', city='深圳', intro='读书会组织者' WHERE id=4;
UPDATE `user` SET nickname='小七', city='北京', intro='城市探索达人' WHERE id=5;
UPDATE `user` SET nickname='小八', city='杭州', intro='骑行与露营' WHERE id=6;

-- ========== 20 条帖子 ==========
INSERT INTO `post` (`user_id`, `title`, `content`, `images`, `cover_image`, `city`, `view_count`, `like_count`, `comment_count`, `deleted`, `create_time`) VALUES
(1, '周末香山徒步搭子招募', '这周六早上8点香山北门集合，走鬼见愁路线，预计中午下山吃饭。欢迎同城徒步爱好者一起，最好有一点基础。', NULL, NULL, '北京', 128, 3, 2, 0, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(2, '外滩夜景拍照交流', '最近在练夜景长曝光，想找几个同样喜欢城市摄影的朋友周末去外滩交流构图和参数。带三脚架更佳。', NULL, NULL, '上海', 86, 2, 1, 0, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3, '天河羽毛球局 差2人', '今晚8点天河体育中心，半场约打，水平业余中级。AA费用，球馆已订好，差2人，有兴趣私聊。', NULL, NULL, '广州', 64, 1, 1, 0, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(4, '南山图书馆读书分享', '正在读《人类简史》，想约几位同城书友线下聊聊第一章到第三章的观点，地点南山图书馆咖啡区。', NULL, NULL, '深圳', 45, 2, 0, 0, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(5, '朝阳公园野餐+飞盘', '周日下午天气不错，打算在朝阳公园草地野餐，顺便玩飞盘。自带垫子和零食，飞盘我有两个。', NULL, NULL, '北京', 112, 4, 2, 0, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(6, '西湖骑行环线打卡', '计划绕西湖骑一圈，从断桥出发，中途断桥/苏堤拍照。骑行速度不求快，重在风景。', NULL, NULL, '杭州', 97, 2, 1, 0, DATE_SUB(NOW(), INTERVAL 6 DAY)),
(1, '故宫周边咖啡店推荐', '在景山附近发现几家很适合坐一下午的咖啡店，环境安静，适合办公或写东西。有同好可以一起探店。', NULL, NULL, '北京', 156, 3, 1, 0, DATE_SUB(NOW(), INTERVAL 7 DAY)),
(2, '陆家嘴晨跑小队', '工作日早上6:40陆家嘴环线慢跑5公里，配速轻松。坚持两周了，欢迎加入，互相监督。', NULL, NULL, '上海', 73, 1, 0, 0, DATE_SUB(NOW(), INTERVAL 8 DAY)),
(3, '广州塔夜景散步', '想找人一起从花城广场走到广州塔，边走边聊，拍点夜景。不赶时间，适合下班后放松。', NULL, NULL, '广州', 58, 2, 1, 0, DATE_SUB(NOW(), INTERVAL 9 DAY)),
(4, '深圳湾滑板入门局', '我自己也是新手，想找几个同城新手一起练基础动作。安全第一，自备护具。', NULL, NULL, '深圳', 41, 1, 0, 0, DATE_SUB(NOW(), INTERVAL 10 DAY)),
(5, '798艺术区一日逛展', '本周末打算逛798，重点看几个当代艺术展。有懂艺术的朋友欢迎带路讲解，一起吃饭。', NULL, NULL, '北京', 89, 2, 1, 0, DATE_SUB(NOW(), INTERVAL 11 DAY)),
(6, '灵隐寺周边徒步', '从法云安缦附近走上山，路线不长但景色不错。适合周末半日活动，结束后喝茶聊天。', NULL, NULL, '杭州', 67, 1, 0, 0, DATE_SUB(NOW(), INTERVAL 12 DAY)),
(1, '五道口桌游夜', '狼人杀/阿瓦隆/卡坦岛都可以，找6-8人凑桌。地点五道口附近桌游吧，费用AA。', NULL, NULL, '北京', 134, 3, 2, 0, DATE_SUB(NOW(), INTERVAL 13 DAY)),
(2, '徐汇区密室逃脱组队', '想玩一个4人恐怖本，还差2人。有经验最好，新手也行，别太容易吓到就行哈哈。', NULL, NULL, '上海', 52, 1, 1, 0, DATE_SUB(NOW(), INTERVAL 14 DAY)),
(3, '珠江夜游约伴', '周五晚珠江夜游船，想找同城朋友一起，顺便拍广州夜景。票我可以先帮忙查。', NULL, NULL, '广州', 77, 2, 0, 0, DATE_SUB(NOW(), INTERVAL 15 DAY)),
(4, '科技园羽毛球混双', '科技园附近球馆，混双友好局，重在娱乐。每周二固定，欢迎常驻球友。', NULL, NULL, '深圳', 39, 0, 0, 0, DATE_SUB(NOW(), INTERVAL 16 DAY)),
(5, '鼓楼胡同探店地图', '整理了一份鼓楼周边小店清单：咖啡馆、独立书店、小馆子。欢迎补充你们的私藏店。', NULL, NULL, '北京', 201, 5, 3, 0, DATE_SUB(NOW(), INTERVAL 17 DAY)),
(6, '西溪湿地观鸟', '清晨观鸟，带望远镜的朋友优先。路线轻松，适合喜欢自然摄影的人。', NULL, NULL, '杭州', 48, 1, 0, 0, DATE_SUB(NOW(), INTERVAL 18 DAY)),
(1, '三里屯英语角', '每周日晚上英语口语角，主题自由聊天。英语水平不限，关键是敢开口。', NULL, NULL, '北京', 93, 2, 1, 0, DATE_SUB(NOW(), INTERVAL 19 DAY)),
(2, '静安寺周边brunch', '想找人一起试一家新开的brunch店，偏轻食。周末上午11点左右，有人拼桌吗？', NULL, NULL, '上海', 61, 1, 1, 0, DATE_SUB(NOW(), INTERVAL 20 DAY));

-- ========== 10 条活动 ==========
INSERT INTO `activity` (`user_id`, `title`, `description`, `cover_image`, `city`, `address`, `start_time`, `end_time`, `max_participants`, `current_participants`, `status`, `deleted`, `create_time`) VALUES
(1, '北京香山秋季徒步', '集体徒步香山，统一集合、统一下山，结束后聚餐。请穿运动鞋并自备饮水。', NULL, '北京', '香山公园北门', DATE_ADD(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 3 DAY) + INTERVAL 5 HOUR, 20, 3, 1, 0, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(2, '上海外滩摄影沙龙', '夜景摄影主题沙龙，现场互相点评作品，分享后期小技巧。', NULL, '上海', '外滩观景平台', DATE_ADD(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 5 DAY) + INTERVAL 3 HOUR, 15, 2, 1, 0, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(3, '广州羽毛球友谊赛', '业余友谊赛，男女不限，现场分组。请自备球拍。', NULL, '广州', '天河体育中心羽毛球馆', DATE_ADD(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 2 DAY) + INTERVAL 3 HOUR, 16, 4, 1, 0, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(4, '深圳湾海风骑行', '深圳湾公园骑行约15公里，速度适中，适合入门骑友。', NULL, '深圳', '深圳湾公园一号门', DATE_ADD(NOW(), INTERVAL 4 DAY), DATE_ADD(NOW(), INTERVAL 4 DAY) + INTERVAL 4 HOUR, 25, 5, 1, 0, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(5, '798艺术漫步', '一起逛展+自由讨论，结束后798附近咖啡复盘观展感受。', NULL, '北京', '798艺术区南门', DATE_ADD(NOW(), INTERVAL 6 DAY), DATE_ADD(NOW(), INTERVAL 6 DAY) + INTERVAL 4 HOUR, 12, 2, 1, 0, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(6, '西湖晨跑挑战', '环湖慢跑约8公里，配速自选，终点断桥集合打卡。', NULL, '杭州', '断桥残雪', DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 1 DAY) + INTERVAL 2 HOUR, 30, 6, 1, 0, DATE_SUB(NOW(), INTERVAL 6 DAY)),
(1, '五道口桌游之夜', '狼人杀/阿瓦隆专场，新手友好，店员可教学。', NULL, '北京', '五道口华清嘉园桌游吧', DATE_ADD(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 7 DAY) + INTERVAL 4 HOUR, 10, 3, 1, 0, DATE_SUB(NOW(), INTERVAL 7 DAY)),
(2, '徐汇密室组队活动', '4人本恐怖密室，统一购票，结束后复盘剧情。', NULL, '上海', '徐家汇某密室馆', DATE_ADD(NOW(), INTERVAL 8 DAY), DATE_ADD(NOW(), INTERVAL 8 DAY) + INTERVAL 2 HOUR, 4, 2, 1, 0, DATE_SUB(NOW(), INTERVAL 8 DAY)),
(3, '珠江夜游联谊', '珠江夜游船票团购，船上破冰小游戏，认识同城新朋友。', NULL, '广州', '天字码头', DATE_ADD(NOW(), INTERVAL 9 DAY), DATE_ADD(NOW(), INTERVAL 9 DAY) + INTERVAL 2 HOUR, 40, 8, 1, 0, DATE_SUB(NOW(), INTERVAL 9 DAY)),
(4, '南山读书分享会', '主题：非虚构阅读。每人分享一本最近在读的书，限时8分钟。', NULL, '深圳', '南山图书馆一楼咖啡区', DATE_ADD(NOW(), INTERVAL 10 DAY), DATE_ADD(NOW(), INTERVAL 10 DAY) + INTERVAL 2 HOUR, 18, 4, 1, 0, DATE_SUB(NOW(), INTERVAL 10 DAY));

-- ========== 点赞（与部分帖子 like_count 对齐） ==========
INSERT INTO `post_like` (`post_id`, `user_id`, `create_time`) VALUES
(1, 2, DATE_SUB(NOW(), INTERVAL 20 HOUR)),
(1, 3, DATE_SUB(NOW(), INTERVAL 18 HOUR)),
(1, 5, DATE_SUB(NOW(), INTERVAL 10 HOUR)),
(2, 1, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(2, 4, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(3, 6, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(4, 1, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(4, 5, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(5, 1, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(5, 2, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(5, 3, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(5, 6, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(6, 1, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(6, 2, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(7, 2, DATE_SUB(NOW(), INTERVAL 6 DAY)),
(7, 3, DATE_SUB(NOW(), INTERVAL 6 DAY)),
(7, 4, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(8, 5, DATE_SUB(NOW(), INTERVAL 7 DAY)),
(9, 1, DATE_SUB(NOW(), INTERVAL 8 DAY)),
(9, 4, DATE_SUB(NOW(), INTERVAL 8 DAY)),
(10, 3, DATE_SUB(NOW(), INTERVAL 9 DAY)),
(11, 1, DATE_SUB(NOW(), INTERVAL 10 DAY)),
(11, 6, DATE_SUB(NOW(), INTERVAL 10 DAY)),
(12, 2, DATE_SUB(NOW(), INTERVAL 11 DAY)),
(13, 2, DATE_SUB(NOW(), INTERVAL 12 DAY)),
(13, 3, DATE_SUB(NOW(), INTERVAL 12 DAY)),
(13, 4, DATE_SUB(NOW(), INTERVAL 11 DAY)),
(14, 5, DATE_SUB(NOW(), INTERVAL 13 DAY)),
(15, 1, DATE_SUB(NOW(), INTERVAL 14 DAY)),
(15, 2, DATE_SUB(NOW(), INTERVAL 14 DAY)),
(17, 1, DATE_SUB(NOW(), INTERVAL 16 DAY)),
(17, 2, DATE_SUB(NOW(), INTERVAL 16 DAY)),
(17, 3, DATE_SUB(NOW(), INTERVAL 15 DAY)),
(17, 4, DATE_SUB(NOW(), INTERVAL 15 DAY)),
(17, 6, DATE_SUB(NOW(), INTERVAL 14 DAY)),
(18, 5, DATE_SUB(NOW(), INTERVAL 17 DAY)),
(19, 2, DATE_SUB(NOW(), INTERVAL 18 DAY)),
(19, 3, DATE_SUB(NOW(), INTERVAL 18 DAY)),
(20, 1, DATE_SUB(NOW(), INTERVAL 19 DAY));

-- ========== 评论（与部分帖子 comment_count 对齐） ==========
INSERT INTO `comment` (`post_id`, `user_id`, `content`, `deleted`, `create_time`) VALUES
(1, 2, '我可以参加，周六早上刚好有空！', 0, DATE_SUB(NOW(), INTERVAL 20 HOUR)),
(1, 5, '鬼见愁我走过，风景真的不错。', 0, DATE_SUB(NOW(), INTERVAL 15 HOUR)),
(2, 1, '我也想练夜景，算我一个。', 0, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(3, 4, '水平一般可以吗？求带。', 0, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(5, 2, '飞盘我也想玩，周日见！', 0, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(5, 3, '我带水果和饮料。', 0, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(6, 1, '杭州骑行环境真好，羡慕。', 0, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(7, 6, '求店名坐标！', 0, DATE_SUB(NOW(), INTERVAL 6 DAY)),
(9, 2, '花城广场晚上人不少，注意安全。', 0, DATE_SUB(NOW(), INTERVAL 8 DAY)),
(11, 3, '798这周末有个挺好看的展。', 0, DATE_SUB(NOW(), INTERVAL 10 DAY)),
(13, 4, '我可以当法官，阿瓦隆很熟。', 0, DATE_SUB(NOW(), INTERVAL 12 DAY)),
(13, 6, '狼人杀也可以，我带朋友。', 0, DATE_SUB(NOW(), INTERVAL 11 DAY)),
(14, 1, '差人的话说一声，我周六有空。', 0, DATE_SUB(NOW(), INTERVAL 13 DAY)),
(17, 2, '鼓楼那家独立书店我也去过，氛围很好。', 0, DATE_SUB(NOW(), INTERVAL 16 DAY)),
(17, 3, '求完整清单，收藏了。', 0, DATE_SUB(NOW(), INTERVAL 15 DAY)),
(17, 4, '可以加一家胡同里的小面馆。', 0, DATE_SUB(NOW(), INTERVAL 15 DAY)),
(19, 5, '英语角听起来不错，下周去看看。', 0, DATE_SUB(NOW(), INTERVAL 18 DAY)),
(20, 3, 'brunch我最爱，求店名。', 0, DATE_SUB(NOW(), INTERVAL 19 DAY));

-- 校验
SELECT 'post' AS t, COUNT(*) AS c FROM post
UNION ALL SELECT 'activity', COUNT(*) FROM activity
UNION ALL SELECT 'post_like', COUNT(*) FROM post_like
UNION ALL SELECT 'comment', COUNT(*) FROM comment
UNION ALL SELECT 'user', COUNT(*) FROM user;
