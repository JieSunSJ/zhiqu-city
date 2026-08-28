# -*- coding: utf-8 -*-
"""填充演示数据：20帖子 + 10活动 + 点赞/评论"""
import pymysql
from datetime import datetime, timedelta

conn = pymysql.connect(
    host="127.0.0.1",
    port=3306,
    user="root",
    password="123456",
    database="zhiqusocial",
    charset="utf8mb4",
)
cur = conn.cursor()
now = datetime.now()

# 清空业务数据并重置自增
cur.execute("SET FOREIGN_KEY_CHECKS=0")
for table in ("post_like", "comment", "post", "activity"):
    cur.execute(f"TRUNCATE TABLE `{table}`")
cur.execute("SET FOREIGN_KEY_CHECKS=1")

# 修正用户
users = [
    (1, "张三", "北京", "喜欢徒步和咖啡"),
    (2, "李四", "上海", "周末摄影师"),
    (3, "王五", "广州", "羽毛球爱好者"),
    (4, "赵六", "深圳", "读书会组织者"),
    (5, "小七", "北京", "城市探索达人"),
    (6, "小八", "杭州", "骑行与露营"),
]
for uid, nick, city, intro in users:
    cur.execute(
        "UPDATE `user` SET nickname=%s, city=%s, intro=%s WHERE id=%s",
        (nick, city, intro, uid),
    )

posts = [
    (1, "周末香山徒步搭子招募", "这周六早上8点香山北门集合，走鬼见愁路线，预计中午下山吃饭。欢迎同城徒步爱好者一起，最好有一点基础。", "北京", 128, 3, 2, 1),
    (2, "外滩夜景拍照交流", "最近在练夜景长曝光，想找几个同样喜欢城市摄影的朋友周末去外滩交流构图和参数。带三脚架更佳。", "上海", 86, 2, 1, 2),
    (3, "天河羽毛球局 差2人", "今晚8点天河体育中心，半场约打，水平业余中级。AA费用，球馆已订好，差2人，有兴趣私聊。", "广州", 64, 1, 1, 3),
    (4, "南山图书馆读书分享", "正在读《人类简史》，想约几位同城书友线下聊聊第一章到第三章的观点，地点南山图书馆咖啡区。", "深圳", 45, 2, 0, 4),
    (5, "朝阳公园野餐+飞盘", "周日下午天气不错，打算在朝阳公园草地野餐，顺便玩飞盘。自带垫子和零食，飞盘我有两个。", "北京", 112, 4, 2, 5),
    (6, "西湖骑行环线打卡", "计划绕西湖骑一圈，从断桥出发，中途断桥/苏堤拍照。骑行速度不求快，重在风景。", "杭州", 97, 2, 1, 6),
    (1, "故宫周边咖啡店推荐", "在景山附近发现几家很适合坐一下午的咖啡店，环境安静，适合办公或写东西。有同好可以一起探店。", "北京", 156, 3, 1, 7),
    (2, "陆家嘴晨跑小队", "工作日早上6:40陆家嘴环线慢跑5公里，配速轻松。坚持两周了，欢迎加入，互相监督。", "上海", 73, 1, 0, 8),
    (3, "广州塔夜景散步", "想找人一起从花城广场走到广州塔，边走边聊，拍点夜景。不赶时间，适合下班后放松。", "广州", 58, 2, 1, 9),
    (4, "深圳湾滑板入门局", "我自己也是新手，想找几个同城新手一起练基础动作。安全第一，自备护具。", "深圳", 41, 1, 0, 10),
    (5, "798艺术区一日逛展", "本周末打算逛798，重点看几个当代艺术展。有懂艺术的朋友欢迎带路讲解，一起吃饭。", "北京", 89, 2, 1, 11),
    (6, "灵隐寺周边徒步", "从法云安缦附近走上山，路线不长但景色不错。适合周末半日活动，结束后喝茶聊天。", "杭州", 67, 1, 0, 12),
    (1, "五道口桌游夜", "狼人杀/阿瓦隆/卡坦岛都可以，找6-8人凑桌。地点五道口附近桌游吧，费用AA。", "北京", 134, 3, 2, 13),
    (2, "徐汇区密室逃脱组队", "想玩一个4人恐怖本，还差2人。有经验最好，新手也行，别太容易吓到就行哈哈。", "上海", 52, 1, 1, 14),
    (3, "珠江夜游约伴", "周五晚珠江夜游船，想找同城朋友一起，顺便拍广州夜景。票我可以先帮忙查。", "广州", 77, 2, 0, 15),
    (4, "科技园羽毛球混双", "科技园附近球馆，混双友好局，重在娱乐。每周二固定，欢迎常驻球友。", "深圳", 39, 0, 0, 16),
    (5, "鼓楼胡同探店地图", "整理了一份鼓楼周边小店清单：咖啡馆、独立书店、小馆子。欢迎补充你们的私藏店。", "北京", 201, 5, 3, 17),
    (6, "西溪湿地观鸟", "清晨观鸟，带望远镜的朋友优先。路线轻松，适合喜欢自然摄影的人。", "杭州", 48, 1, 0, 18),
    (1, "三里屯英语角", "每周日晚上英语口语角，主题自由聊天。英语水平不限，关键是敢开口。", "北京", 93, 2, 1, 19),
    (2, "静安寺周边brunch", "想找人一起试一家新开的brunch店，偏轻食。周末上午11点左右，有人拼桌吗？", "上海", 61, 1, 1, 20),
]

for user_id, title, content, city, views, likes, comments, days_ago in posts:
    cur.execute(
        """INSERT INTO post (user_id, title, content, images, cover_image, city,
           view_count, like_count, comment_count, deleted, create_time)
           VALUES (%s,%s,%s,NULL,NULL,%s,%s,%s,%s,0,%s)""",
        (user_id, title, content, city, views, likes, comments, now - timedelta(days=days_ago)),
    )

activities = [
    (1, "北京香山秋季徒步", "集体徒步香山，统一集合、统一下山，结束后聚餐。请穿运动鞋并自备饮水。", "北京", "香山公园北门", 3, 5, 20, 3, 2),
    (2, "上海外滩摄影沙龙", "夜景摄影主题沙龙，现场互相点评作品，分享后期小技巧。", "上海", "外滩观景平台", 5, 3, 15, 2, 3),
    (3, "广州羽毛球友谊赛", "业余友谊赛，男女不限，现场分组。请自备球拍。", "广州", "天河体育中心羽毛球馆", 2, 3, 16, 4, 1),
    (4, "深圳湾海风骑行", "深圳湾公园骑行约15公里，速度适中，适合入门骑友。", "深圳", "深圳湾公园一号门", 4, 4, 25, 5, 4),
    (5, "798艺术漫步", "一起逛展+自由讨论，结束后798附近咖啡复盘观展感受。", "北京", "798艺术区南门", 6, 4, 12, 2, 5),
    (6, "西湖晨跑挑战", "环湖慢跑约8公里，配速自选，终点断桥集合打卡。", "杭州", "断桥残雪", 1, 2, 30, 6, 6),
    (1, "五道口桌游之夜", "狼人杀/阿瓦隆专场，新手友好，店员可教学。", "北京", "五道口华清嘉园桌游吧", 7, 4, 10, 3, 7),
    (2, "徐汇密室组队活动", "4人本恐怖密室，统一购票，结束后复盘剧情。", "上海", "徐家汇某密室馆", 8, 2, 4, 2, 8),
    (3, "珠江夜游联谊", "珠江夜游船票团购，船上破冰小游戏，认识同城新朋友。", "广州", "天字码头", 9, 2, 40, 8, 9),
    (4, "南山读书分享会", "主题：非虚构阅读。每人分享一本最近在读的书，限时8分钟。", "深圳", "南山图书馆一楼咖啡区", 10, 2, 18, 4, 10),
]

for user_id, title, desc, city, address, start_in, hours, max_p, cur_p, days_ago in activities:
    start = now + timedelta(days=start_in)
    end = start + timedelta(hours=hours)
    cur.execute(
        """INSERT INTO activity (user_id, title, description, cover_image, city, address,
           start_time, end_time, max_participants, current_participants, status, deleted, create_time)
           VALUES (%s,%s,%s,NULL,%s,%s,%s,%s,%s,%s,1,0,%s)""",
        (user_id, title, desc, city, address, start, end, max_p, cur_p, now - timedelta(days=days_ago)),
    )

likes = [
    (1, 2), (1, 3), (1, 5), (2, 1), (2, 4), (3, 6), (4, 1), (4, 5),
    (5, 1), (5, 2), (5, 3), (5, 6), (6, 1), (6, 2), (7, 2), (7, 3), (7, 4),
    (8, 5), (9, 1), (9, 4), (10, 3), (11, 1), (11, 6), (12, 2),
    (13, 2), (13, 3), (13, 4), (14, 5), (15, 1), (15, 2),
    (17, 1), (17, 2), (17, 3), (17, 4), (17, 6), (18, 5), (19, 2), (19, 3), (20, 1),
]
for post_id, user_id in likes:
    cur.execute(
        "INSERT INTO post_like (post_id, user_id, create_time) VALUES (%s,%s,%s)",
        (post_id, user_id, now - timedelta(hours=post_id + user_id)),
    )

comments = [
    (1, 2, "我可以参加，周六早上刚好有空！"),
    (1, 5, "鬼见愁我走过，风景真的不错。"),
    (2, 1, "我也想练夜景，算我一个。"),
    (3, 4, "水平一般可以吗？求带。"),
    (5, 2, "飞盘我也想玩，周日见！"),
    (5, 3, "我带水果和饮料。"),
    (6, 1, "杭州骑行环境真好，羡慕。"),
    (7, 6, "求店名坐标！"),
    (9, 2, "花城广场晚上人不少，注意安全。"),
    (11, 3, "798这周末有个挺好看的展。"),
    (13, 4, "我可以当法官，阿瓦隆很熟。"),
    (13, 6, "狼人杀也可以，我带朋友。"),
    (14, 1, "差人的话说一声，我周六有空。"),
    (17, 2, "鼓楼那家独立书店我也去过，氛围很好。"),
    (17, 3, "求完整清单，收藏了。"),
    (17, 4, "可以加一家胡同里的小面馆。"),
    (19, 5, "英语角听起来不错，下周去看看。"),
    (20, 3, "brunch我最爱，求店名。"),
]
for post_id, user_id, content in comments:
    cur.execute(
        "INSERT INTO comment (post_id, user_id, content, deleted, create_time) VALUES (%s,%s,%s,0,%s)",
        (post_id, user_id, content, now - timedelta(hours=post_id * 2)),
    )

conn.commit()

cur.execute("SELECT COUNT(*) FROM post")
pc = cur.fetchone()[0]
cur.execute("SELECT COUNT(*) FROM activity")
ac = cur.fetchone()[0]
cur.execute("SELECT id, nickname, city FROM user")
print("users:", cur.fetchall())
cur.execute("SELECT id, title, city FROM post ORDER BY id LIMIT 3")
print("posts sample:", cur.fetchall())
cur.execute("SELECT id, title, city FROM activity ORDER BY id LIMIT 2")
print("acts sample:", cur.fetchall())
print(f"OK post={pc} activity={ac} total_main={pc + ac}")
conn.close()
