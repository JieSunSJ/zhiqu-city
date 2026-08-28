# -*- coding: utf-8 -*-
import pymysql

conn = pymysql.connect(
    host="127.0.0.1",
    port=3306,
    user="root",
    password="123456",
    database="zhiqusocial",
    charset="utf8mb4",
)
cur = conn.cursor()

cur.execute(
    """
CREATE TABLE IF NOT EXISTS activity_participant (
    id BIGINT NOT NULL AUTO_INCREMENT,
    activity_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1已报名 0已取消',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_activity_user (activity_id, user_id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
"""
)

# 纠正被重复点击刷高的人数：按种子初始值重置，并清空旧报名痕迹
reset_counts = {
    1: 3, 2: 2, 3: 4, 4: 5, 5: 2,
    6: 6, 7: 3, 8: 2, 9: 8, 10: 4,
}
for aid, cnt in reset_counts.items():
    cur.execute(
        "UPDATE activity SET current_participants=%s WHERE id=%s",
        (cnt, aid),
    )

cur.execute("TRUNCATE TABLE activity_participant")
conn.commit()
cur.execute("SHOW TABLES LIKE 'activity_participant'")
print("table:", cur.fetchone())
cur.execute("SELECT id, title, current_participants FROM activity WHERE id=1")
print("activity1:", cur.fetchone())
conn.close()
print("OK")
