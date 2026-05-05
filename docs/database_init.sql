-- =============================================
-- 药用植物文化科普系统数据库初始化脚本
-- =============================================

CREATE DATABASE IF NOT EXISTS medicinal_plant_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE medicinal_plant_db;

-- =============================================
-- 1. 用户表
-- =============================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    avatar VARCHAR(255) DEFAULT NULL COMMENT '头像',
    role VARCHAR(20) DEFAULT 'user' COMMENT '角色：user/admin',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    INDEX idx_username (username),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- =============================================
-- 2. 植物分类表
-- =============================================
DROP TABLE IF EXISTS plant_category;
CREATE TABLE plant_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    description VARCHAR(255) DEFAULT NULL COMMENT '分类描述',
    icon VARCHAR(255) DEFAULT NULL COMMENT '分类图标',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='植物分类表';

-- =============================================
-- 3. 药用植物表
-- =============================================
DROP TABLE IF EXISTS medicinal_plant;
CREATE TABLE medicinal_plant (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '植物ID',
    name VARCHAR(100) NOT NULL COMMENT '中文名称',
    latin_name VARCHAR(150) DEFAULT NULL COMMENT '拉丁学名',
    alias VARCHAR(255) DEFAULT NULL COMMENT '别名',
    category_id BIGINT DEFAULT NULL COMMENT '分类ID',
    image VARCHAR(255) DEFAULT NULL COMMENT '植物图片',
    morphology TEXT COMMENT '形态特征',
    medicinal_parts VARCHAR(255) COMMENT '药用部位',
    efficacy TEXT COMMENT '功效作用',
    usage_method TEXT COMMENT '使用方法',
    attention TEXT COMMENT '注意事项',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    INDEX idx_category (category_id),
    INDEX idx_name (name),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药用植物表';

-- =============================================
-- 4. 文化故事表
-- =============================================
DROP TABLE IF EXISTS culture_story;
CREATE TABLE culture_story (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '故事ID',
    title VARCHAR(150) NOT NULL COMMENT '故事标题',
    cover_image VARCHAR(255) DEFAULT NULL COMMENT '封面图片',
    summary VARCHAR(500) DEFAULT NULL COMMENT '故事摘要',
    content TEXT NOT NULL COMMENT '故事内容',
    plant_id BIGINT DEFAULT NULL COMMENT '关联植物ID',
    source VARCHAR(255) DEFAULT NULL COMMENT '来源',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    INDEX idx_plant (plant_id),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文化故事表';

-- =============================================
-- 5. 问答问题表
-- =============================================
DROP TABLE IF EXISTS qa_question;
CREATE TABLE qa_question (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '问题ID',
    title VARCHAR(200) NOT NULL COMMENT '问题标题',
    content TEXT NOT NULL COMMENT '问题详情',
    user_id BIGINT DEFAULT NULL COMMENT '提问用户ID',
    status VARCHAR(20) DEFAULT 'open' COMMENT '状态：open/closed',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    INDEX idx_user (user_id),
    INDEX idx_status (status),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='问答问题表';

-- =============================================
-- 6. 问答回答表
-- =============================================
DROP TABLE IF EXISTS qa_answer;
CREATE TABLE qa_answer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '回答ID',
    question_id BIGINT NOT NULL COMMENT '问题ID',
    content TEXT NOT NULL COMMENT '回答内容',
    user_id BIGINT DEFAULT NULL COMMENT '回答用户ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    INDEX idx_question (question_id),
    INDEX idx_user (user_id),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='问答回答表';

-- =============================================
-- 初始化管理员账号
-- =============================================
INSERT INTO sys_user (username, password, nickname, role) VALUES
('admin', 'admin123', '系统管理员', 'admin'),
('user', 'user123', '普通用户', 'user');

-- =============================================
-- 初始化植物分类数据
-- =============================================
INSERT INTO plant_category (name, description, icon, sort) VALUES
('清热药', '具有清热降火、凉血解毒功效的药材', 'icon-qingre', 1),
('补益药', '具有滋补强身、调理气血功效的药材', 'icon-buyi', 2),
('活血化瘀药', '具有活血通经、化瘀止痛功效的药材', 'icon-huoxue', 3),
('止咳平喘药', '具有止咳化痰、平喘下气功效的药材', 'icon-zhike', 4),
('解表药', '具有发散表邪、解除表证功效的药材', 'icon-jiebiao', 5);

-- =============================================
-- 初始化药用植物示例数据
-- =============================================
INSERT INTO medicinal_plant (name, latin_name, alias, category_id, image, morphology, medicinal_parts, efficacy, usage_method, attention, view_count) VALUES
('金银花', 'Lonicera japonica Thunb.', '忍冬花、双花', 1,
'https://img.freepik.com/free-photo/honey-suckle-flower_1101-1536.jpg',
'忍冬科多年生半常绿缠绕灌木。小枝细长，中空，藤为褐色至赤褐色。卵形叶子对生，枝叶均密生柔毛和腺毛。花初开时为白色，后变为黄色。',
'花蕾',
'清热解毒，疏散风热。用于痈肿疔疮，喉痹，丹毒，热毒血痢，风热感冒，温病发热。',
'煎服，6-15g。',
'脾胃虚寒及气虚疮疡脓清者忌用。',
1520),

('枸杞子', 'Lycium barbarum L.', '枸杞、枸杞果', 2,
'https://img.freepik.com/free-photo/goji-berry_1339-1343.jpg',
'茄科落叶灌木。枝条细弱，淡灰色，有纵条纹，具棘刺。单叶互生或簇生，卵形或卵状披针形。花淡紫色。浆果红色，卵圆形。',
'成熟果实',
'滋补肝肾，益精明目。用于虚劳精亏，腰膝酸痛，眩晕耳鸣，阳痿遗精，内热消渴，血虚萎黄，目昏不明。',
'煎服，6-12g。',
'脾虚便溏者不宜使用。',
2380),

('川芎', 'Ligusticum chuanxiong Hort.', '芎藭、抚芎', 3,
'https://img.freepik.com/free-photo/medicinal-root_1308-11118.jpg',
'伞形科多年生草本。根茎发达，形成不规则结节状拳形团块。茎直立，圆柱形，中空，表面有纵直沟纹。羽状复叶互生，小叶3-5对。',
'根茎',
'活血行气，祛风止痛。用于胸痹心痛，胸胁刺痛，跌扑肿痛，月经不调，经闭痛经，癥瘕腹痛，头痛，风湿痹痛。',
'煎服，3-10g。',
'阴虚火旺、月经过多及孕妇慎用。',
1865),

('甘草', 'Glycyrrhiza uralensis Fisch.', '国老、甜草', 5,
'https://img.freepik.com/free-photo/licorice-root_1339-1331.jpg',
'豆科多年生草本。根与根状茎粗壮，外皮红棕色或灰棕色。茎直立，多分枝，被白色短毛。羽状复叶互生，小叶7-17对。',
'根和根茎',
'补脾益气，清热解毒，祛痰止咳，缓急止痛，调和诸药。用于脾胃虚弱，倦怠乏力，心悸气短，咳嗽痰多，脘腹疼痛。',
'煎服，2-10g。',
'不宜与海藻、京大戟、红大戟、甘遂、芫花同用。长期大量服用可引起浮肿。',
3150),

('黄芪', 'Astragalus membranaceus (Fisch.) Bunge', '绵芪、绵黄芪', 2,
'https://img.freepik.com/free-photo/medicinal-herbs-roots_1339-1332.jpg',
'豆科多年生草本。根粗壮，直伸，圆柱形，表面灰棕或淡棕褐色。茎直立，上部多分枝，被白色柔毛。羽状复叶互生，小叶21-31枚。',
'根',
'补气升阳，固表止汗，利水消肿，生津养血，行滞通痹，托毒排脓，敛疮生肌。用于气虚乏力，食少便溏，中气下陷，久泻脱肛。',
'煎服，9-30g。',
'表实邪盛、气滞湿阻、食积内停、阴虚阳亢者慎用。',
2890);

-- =============================================
-- 初始化文化故事示例数据
-- =============================================
INSERT INTO culture_story (title, cover_image, summary, content, plant_id, source) VALUES
('金银花的故事',
'https://img.freepik.com/free-photo/honey-suckle-flower_1101-1536.jpg',
'讲述了金银花名字的由来以及古代名医华佗用它治病救人的传说。',
'从前，在一个小山村里，住着一对善良的夫妻。他们生了一对双胞胎女儿，金花和银花。两姐妹长得一模一样，连父母都难以分辨。\n\n有一年春天，村里突然爆发了一种奇怪的疫病，村里很多人高烧不退，浑身长满红疹。村里的郎中们都束手无策。\n\n两姐妹看着乡亲们痛苦的样子，心里十分着急。她们听说远处的山上住着一位神医，便决定一起去求医问药。\n\n经过千辛万苦，她们终于找到了神医。神医被她们的诚心感动，告诉她们要用一种特殊的草药才能治好乡亲们的病。\n\n姐妹俩按照神医的指引，找到了这种草药，并成功治好了乡亲们。但两姐妹却因为劳累过度，不幸染病身亡。\n\n第二年春天，姐妹俩的坟上长出了一种奇特的植物，开出了金黄色和银白色的花朵。人们为了纪念这对姐妹，便把这种花叫做"金银花"。\n\n金银花性寒味甘，具有清热解毒的功效，是治疗风热感冒的常用药材。',
1,
'民间传说整理'),

('枸杞的千年养生传奇',
'https://img.freepik.com/free-photo/goji-berry_1339-1343.jpg',
'介绍枸杞从古至今在养生保健中的应用，以及它与中华养生文化的渊源。',
'枸杞子，又名枸杞，是我国传统的名贵中药材，有着悠久的药用历史。\n\n据《神农本草经》记载："枸杞久服能坚筋骨、耐寒暑，轻身不老，乃神仙之药。"可见古人对枸杞养生功效的推崇。\n\n相传在唐代年间，有一位名叫李三的老人，常年服用枸杞，活到了一百多岁，仍然耳聪目明、精神矍铄。当地人都称他为"枸杞翁"。\n\n枸杞的文化内涵还体现在诗词歌赋中。唐代诗人刘禹锡在《枸杞井》中写道："僧房药树依寒井，井有清泉药有灵。翠黛叶生笼石甃，殷红子熟照铜瓶。"\n\n在民间，枸杞也被视为吉祥之物。逢年过节，人们常将枸杞作为礼物送给长辈，寓意健康长寿。\n\n现代研究表明，枸杞含有丰富的枸杞多糖、胡萝卜素、维生素等营养成分，具有增强免疫、延缓衰老、保护肝脏等功效。\n\n枸杞的食用方法多样，可以泡茶、煮粥、炖汤，也可以直接食用。它是药食同源的典范，深受人们喜爱。',
2,
'中医药文化研究'),

('川芎与诸葛亮的传说',
'https://img.freepik.com/free-photo/medicinal-root_1308-11118.jpg',
'讲述川芎在古代中医药中的重要地位，以及它与历史人物的故事。',
'川芎是四川的道地药材，具有活血行气、祛风止痛的功效。\n\n关于川芎的来历，民间流传着一个传说。相传在三国时期，蜀国丞相诸葛亮在六出祁山的征途中，将士们因长年征战、风餐露宿，很多人都患上了头痛和风湿的毛病。\n\n诸葛亮心急如焚，四处寻医问药。有一次，他在行军途中发现一种开着白色小花的草药，将士们服用后，头痛和风湿的症状明显减轻。\n\n诸葛亮大喜，便询问这种草药的名字。当地老农告诉他，这种草药生长在四川的山里，所以叫"川芎"。\n\n诸葛亮立刻下令大量采集川芎，分发给将士们使用。果然，将士们的病痛大大缓解，战斗力也得到了恢复。\n\n从此，川芎的名声大振，成为治疗头痛、活血化瘀的要药。至今，川芎仍是中医药中不可或缺的一味良药。\n\n现代医学研究表明，川芎含有川芎嗪、阿魏酸等活性成分，具有扩张血管、改善微循环、抗血小板聚集等作用。',
3,
'中医药典故汇编');

-- =============================================
-- 初始化问答示例数据
-- =============================================
INSERT INTO qa_question (title, content, user_id, status) VALUES
('金银花和忍冬是同一种植物吗？',
'我在网上看到有人把金银花叫做忍冬，想问一下这两个名字是同一种植物吗？有什么区别？', 2, 'open'),
('枸杞子泡水喝有什么好处？',
'我最近开始养生，想知道用枸杞子泡水喝具体有哪些好处，每天喝多少合适？', 2, 'open'),
('孕妇可以吃川芎吗？',
'我怀孕了，想问一下孕妇可以吃川芎吗？会不会对胎儿有影响？', 2, 'closed');

INSERT INTO qa_answer (question_id, content, user_id) VALUES
(1, '金银花和忍冬确实是同一种植物。金银花是忍冬科忍冬属的植物，拉丁学名是Lonicera japonica。\n\n"忍冬"是这种植物的正式中文名称，因为它是一种半常绿藤本植物，冬天也不落叶，所以叫做"忍冬"，意为"忍耐寒冬"。\n\n"金银花"则是根据它的花朵特征命名的。金银花初开时为白色，后变为黄色，由于花期先后不一，经常可以看到白色和金色的花同时存在，所以得名"金银花"。\n\n在药用价值上，两者完全相同，都具有清热解毒的功效。', 1),
(2, '枸杞子泡水喝有以下好处：\n\n1. 滋补肝肾：枸杞子入肝、肾经，适合肝肾阴虚的人群。\n\n2. 明目养眼：枸杞子含有丰富的胡萝卜素，对眼睛健康有益。\n\n3. 增强免疫：枸杞多糖可以提高人体免疫力。\n\n4. 延缓衰老：枸杞含有抗氧化成分，可以清除自由基。\n\n建议用量：每天10-15克左右，用温水冲泡即可。可以反复冲泡，最后把枸杞一起吃掉效果更好。\n\n注意事项：脾虚便溏者不宜多食。', 1);
