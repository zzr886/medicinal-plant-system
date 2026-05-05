-- Fix plant_category: add id column to VALUES
INSERT INTO plant_category (id, name, description, icon, sort) VALUES
(6, '止血药', '具有止血凝血功效的药材，用于各种出血症', 'icon-zhixue', 6),
(7, '安神药', '具有镇静安神功效的药材，用于失眠心悸', 'icon-anshen', 7),
(8, '利水渗湿药', '具有利尿消肿功效的药材，用于水肿小便不利', 'icon-lishui', 8),
(9, '补阳药', '具有温补肾阳功效的药材，用于阳虚畏寒', 'icon-buyang', 9),
(10, '补阴药', '具有滋阴润燥功效的药材，用于阴虚内热', 'icon-buyin', 10),
(11, '消食药', '具有消食化积功效的药材，用于食积不化', 'icon-xiaoshi', 11),
(12, '温里药', '具有温中散寒功效的药材，用于脾胃虚寒', 'icon-wenli', 12),
(13, '理气药', '具有行气解郁功效的药材，用于气滞胀痛', 'icon-liqi', 13),
(14, '祛风湿药', '具有祛风除湿功效的药材，用于风湿痹痛', 'icon-qufengshi', 14),
(15, '收涩药', '具有收敛固涩功效的药材，用于自汗盗汗', 'icon-shouse', 15);

-- Fix sys_user: insert users that don't already exist
INSERT IGNORE INTO sys_user (username, password, nickname, email, role) VALUES
('zhangsan', '123456', '张三', 'zhangsan@example.com', 'user'),
('lisi', '123456', '李四', 'lisi@example.com', 'user'),
('wangwu', '123456', '王五', 'wangwu@example.com', 'user'),
('zhaoliu', '123456', '赵六', 'zhaoliu@example.com', 'user'),
('sunqi', '123456', '孙七', 'sunqi@example.com', 'user'),
('zhouba', '123456', '周八', 'zhouba@example.com', 'user');
