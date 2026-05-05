-- =============================================
-- 修复文化故事封面图片 - 使用可靠的图片源
-- 图片来源: picsum.photos (稳定可靠)
-- =============================================

USE medicinal_plant_db;

-- 为所有文化故事更新为可靠的图片URL
-- 每个植物对应一个唯一的seed，保证图片不重复

UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/lonicera/800/600' WHERE id = 1;       -- 金银花
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/lycium/800/600' WHERE id = 2;        -- 枸杞子
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/ligusticum/800/600' WHERE id = 3;     -- 川芎
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/astragalus/800/600' WHERE id = 4;     -- 黄芪
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/glycyrrhiza/800/600' WHERE id = 5;    -- 甘草
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/coptis/800/600' WHERE id = 6;         -- 黄连
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/salvia/800/600' WHERE id = 7;         -- 丹参
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/cervus/800/600' WHERE id = 8;        -- 鹿茸
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/codonopsis/800/600' WHERE id = 9;     -- 党参
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/zingiber/800/600' WHERE id = 10;       -- 干姜
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/angelica/800/600' WHERE id = 11;      -- 当归
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/mentha/800/600' WHERE id = 12;        -- 薄荷
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/aconitum/800/600' WHERE id = 13;       -- 附子

-- 补充的新故事也需要更新为可靠图片
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/glycyrrhiza2/800/600' WHERE plant_id = 5 AND id > 13;   -- 甘草故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/forsythia/800/600' WHERE plant_id = 6 AND id > 13;         -- 连翘故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/isatis/800/600' WHERE plant_id = 7 AND id > 13;            -- 板蓝根故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/taraxacum/800/600' WHERE plant_id = 8 AND id > 13;         -- 蒲公英故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/coptis2/800/600' WHERE plant_id = 10 AND id > 13;         -- 黄连故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/codonopsis2/800/600' WHERE plant_id = 12 AND id > 13;       -- 党参故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/rehmannia/800/600' WHERE plant_id = 13 AND id > 13;        -- 熟地黄故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/dioscorea/800/600' WHERE plant_id = 14 AND id > 13;         -- 山药故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/salvia2/800/600' WHERE plant_id = 15 AND id > 13;         -- 丹参故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/carthamus/800/600' WHERE plant_id = 16 AND id > 13;        -- 红花故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/leonurus/800/600' WHERE plant_id = 17 AND id > 13;          -- 益母草故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/platycodon/800/600' WHERE plant_id = 18 AND id > 13;        -- 桔梗故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/prunus/800/600' WHERE plant_id = 19 AND id > 13;            -- 苦杏仁故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/fritillaria/800/600' WHERE plant_id = 20 AND id > 13;      -- 川贝母故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/angelica2/800/600' WHERE plant_id = 21 AND id > 13;         -- 白芷故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/bupleurum/800/600' WHERE plant_id = 22 AND id > 13;        -- 柴胡故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/chrysanthemum/800/600' WHERE plant_id = 23 AND id > 13;     -- 菊花故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/panax/800/600' WHERE plant_id = 24 AND id > 13;            -- 三七故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/typha/800/600' WHERE plant_id = 25 AND id > 13;            -- 蒲黄故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/ziziphus/800/600' WHERE plant_id = 26 AND id > 13;        -- 酸枣仁故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/polygala/800/600' WHERE plant_id = 27 AND id > 13;         -- 远志故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/poria/800/600' WHERE plant_id = 28 AND id > 13;            -- 茯苓故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/coix/800/600' WHERE plant_id = 29 AND id > 13;            -- 薏苡仁故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/plantago/800/600' WHERE plant_id = 30 AND id > 13;         -- 车前子故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/cervus2/800/600' WHERE plant_id = 32 AND id > 13;         -- 鹿茸故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/eucommia/800/600' WHERE plant_id = 33 AND id > 13;          -- 杜仲故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/epimedium/800/600' WHERE plant_id = 34 AND id > 13;          -- 淫羊藿故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/ophiopogon/800/600' WHERE plant_id = 35 AND id > 13;       -- 麦冬故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/lilium/800/600' WHERE plant_id = 36 AND id > 13;            -- 百合故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/dendrobium/800/600' WHERE plant_id = 37 AND id > 13;        -- 石斛故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/crataegus/800/600' WHERE plant_id = 38 AND id > 13;        -- 山楂故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/hordeum/800/600' WHERE plant_id = 39 AND id > 13;          -- 麦芽故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/citrus/800/600' WHERE plant_id = 43 AND id > 13;           -- 陈皮故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/citrus2/800/600' WHERE plant_id = 44 AND id > 13;          -- 枳实故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/angelica3/800/600' WHERE plant_id = 45 AND id > 13;         -- 独活故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/acanthopanax/800/600' WHERE plant_id = 46 AND id > 13;      -- 五加皮故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/schisandra/800/600' WHERE plant_id = 47 AND id > 13;       -- 五味子故事
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/ephedra/800/600' WHERE plant_id = 48 AND id > 13;         -- 麻黄根故事
