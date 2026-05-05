-- =============================================
-- 所有图片URL更新（plant_upload + culture_story）
-- 图片来源: Wikimedia Commons (CC BY-SA)
-- =============================================

-- plant_upload 图片（按 id）
UPDATE plant_upload SET image = 'https://upload.wikimedia.org/wikipedia/commons/a/ab/Dendrobium_nobile%2C_Kaziranga_National_Orchid_Park%2C_Assam.jpg' WHERE id = 1;
UPDATE plant_upload SET image = 'https://upload.wikimedia.org/wikipedia/commons/b/b4/Cistanche_deserticola_%281%29.jpg' WHERE id = 2;
UPDATE plant_upload SET image = 'https://upload.wikimedia.org/wikipedia/commons/8/87/Gastrodia_elata_1.JPG' WHERE id = 3;
UPDATE plant_upload SET image = 'https://upload.wikimedia.org/wikipedia/commons/b/b8/Panax_quinquefolius.jpg' WHERE id = 4;
UPDATE plant_upload SET image = 'https://upload.wikimedia.org/wikipedia/commons/8/81/Ganoderma_lucidum_01.jpg' WHERE id = 5;
UPDATE plant_upload SET image = 'https://upload.wikimedia.org/wikipedia/commons/1/1f/Fallopia_multiflora_leaf.jpg' WHERE id = 6;

-- culture_story 封面图（按 id）
UPDATE culture_story SET cover_image = 'https://upload.wikimedia.org/wikipedia/commons/7/7a/Lonicera_japonica_3.jpg' WHERE id = 1;
UPDATE culture_story SET cover_image = 'https://upload.wikimedia.org/wikipedia/commons/f/f2/Lycium-barbarum-fruits.JPG' WHERE id = 2;
UPDATE culture_story SET cover_image = 'https://upload.wikimedia.org/wikipedia/commons/0/09/Ligusticum_sinense_%27Chuanxiong%27_slices.jpg' WHERE id = 3;
UPDATE culture_story SET cover_image = 'https://upload.wikimedia.org/wikipedia/commons/0/0f/Astragalus_membranaceus.jpg' WHERE id = 4;
UPDATE culture_story SET cover_image = 'https://upload.wikimedia.org/wikipedia/commons/5/51/Coptis_japonica_5026696.jpg' WHERE id = 5;
UPDATE culture_story SET cover_image = 'https://upload.wikimedia.org/wikipedia/commons/4/44/Panax_notoginseng.png' WHERE id = 6;
UPDATE culture_story SET cover_image = 'https://upload.wikimedia.org/wikipedia/commons/f/f2/Lycium-barbarum-fruits.JPG' WHERE id = 7;
UPDATE culture_story SET cover_image = 'https://upload.wikimedia.org/wikipedia/commons/7/75/Cervus_elaphus_Luc_Viatour_3.jpg' WHERE id = 8;
UPDATE culture_story SET cover_image = 'https://upload.wikimedia.org/wikipedia/commons/5/55/Codonopsis_pilosula_flowers.jpg' WHERE id = 9;
UPDATE culture_story SET cover_image = 'https://upload.wikimedia.org/wikipedia/commons/c/c7/Ginger_%28Zingiber_officinale%29.jpg' WHERE id = 10;
UPDATE culture_story SET cover_image = 'https://upload.wikimedia.org/wikipedia/commons/2/24/Danggui_Angelica_sinensis.jpg' WHERE id = 11;
UPDATE culture_story SET cover_image = 'https://upload.wikimedia.org/wikipedia/commons/f/f1/Peppermint_Plant.jpg' WHERE id = 12;
UPDATE culture_story SET cover_image = 'https://upload.wikimedia.org/wikipedia/commons/c/c1/Aconitum_carmichaelii_Tojad_Carmichaela_2023-10-30_01.jpg' WHERE id = 13;
