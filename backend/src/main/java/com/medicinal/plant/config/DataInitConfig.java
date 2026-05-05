package com.medicinal.plant.config;

import com.medicinal.plant.entity.CultureStory;
import com.medicinal.plant.entity.MedicinalPlant;
import com.medicinal.plant.entity.PlantCategory;
import com.medicinal.plant.entity.User;
import com.medicinal.plant.service.CultureStoryService;
import com.medicinal.plant.service.MedicinalPlantService;
import com.medicinal.plant.service.PlantCategoryService;
import com.medicinal.plant.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class DataInitConfig implements CommandLineRunner {

    private final PlantCategoryService categoryService;
    private final MedicinalPlantService plantService;
    private final UserService userService;
    private final CultureStoryService cultureStoryService;

    public DataInitConfig(PlantCategoryService categoryService,
                          MedicinalPlantService plantService,
                          UserService userService,
                          CultureStoryService cultureStoryService) {
        this.categoryService = categoryService;
        this.plantService = plantService;
        this.userService = userService;
        this.cultureStoryService = cultureStoryService;
    }

    @Override
    public void run(String... args) {
        initUsers();
        initCategories();
        initPlants();
        initCultureStories();
    }

    private void initUsers() {
        if (userService.count() == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("admin123");
            admin.setNickname("管理员");
            admin.setRole("admin");
            userService.save(admin);

            User user = new User();
            user.setUsername("user");
            user.setPassword("user123");
            user.setNickname("普通用户");
            user.setRole("user");
            userService.save(user);
        }
    }

    private void initCategories() {
        if (categoryService.count() == 0) {
            List<PlantCategory> categories = Arrays.asList(
                createCategory("清热解毒类", "具有清除体内热毒的作用，常用于发热、咽喉肿痛等症"),
                createCategory("补益类", "滋补气血、增强体质，适用于虚症调理"),
                createCategory("活血化瘀类", "促进血液循环，消除瘀血，用于跌打损伤等"),
                createCategory("止咳平喘类", "缓解咳嗽、哮喘症状，润肺理气"),
                createCategory("利水渗湿类", "利尿消肿，祛除体内湿气"),
                createCategory("祛风湿类", "祛除风湿，缓解关节疼痛")
            );
            categoryService.saveBatch(categories);
        }
    }

    private PlantCategory createCategory(String name, String description) {
        PlantCategory c = new PlantCategory();
        c.setName(name);
        c.setDescription(description);
        return c;
    }

    private void initPlants() {
        if (plantService.count() == 0) {
            List<PlantCategory> categories = categoryService.list();
            if (categories.isEmpty()) return;

            Long 清热解毒Id = categories.stream().filter(c -> c.getName().contains("清热")).findFirst().map(c -> c.getId()).orElse(null);
            Long 补益Id = categories.stream().filter(c -> c.getName().contains("补益")).findFirst().map(c -> c.getId()).orElse(null);
            Long 活血Id = categories.stream().filter(c -> c.getName().contains("活血")).findFirst().map(c -> c.getId()).orElse(null);
            Long 止咳Id = categories.stream().filter(c -> c.getName().contains("止咳")).findFirst().map(c -> c.getId()).orElse(null);

            List<MedicinalPlant> plants = Arrays.asList(
                createPlant("金银花", "Lonicera japonica", "忍冬、双花", "花蕾呈棒状，上粗下细，表面黄白色或绿白色，气清香", "花蕾", "清热解毒，疏散风热", "煎服或泡茶饮用", "脾胃虚寒者慎用", 清热解毒Id, "https://img.freepik.com/free-photo/honeysuckle-flower_1339-1605.jpg?w=400"),
                createPlant("人参", "Panax ginseng", "棒槌、山参", "主根粗壮，圆柱形，表面灰黄色，有纵纹和横纹", "根", "大补元气，补脾益肺", "炖服、泡酒或研末", "不宜与萝卜同食", 补益Id, "https://img.freepik.com/free-photo/ginseng-root_7761-3215.jpg?w=400"),
                createPlant("丹参", "Salvia miltiorrhiza", "红根、紫丹参", "根粗壮，外皮红色，内部黄白色，质地坚实", "根", "活血调经，祛瘀止痛", "煎服或泡酒", "孕妇慎用", 活血Id, "https://img.freepik.com/free-photo/salvia-miltiorrhiza_782186.jpg?w=400"),
                createPlant("川贝母", "Fritillaria cirrhosa", "川贝、京夏草", "鳞茎呈圆锥形或近球形，表面类白色或淡黄棕色", "鳞茎", "清热润肺，止咳化痰", "研末冲服或炖梨", "不宜与乌头同用", 止咳Id, "https://img.freepik.com/free-photo/pearl-onion-garlic_772-639.jpg?w=400"),
                createPlant("枸杞子", "Lycium barbarum", "枸杞、狗奶子", "果实呈纺锤形，表面红色或暗红色，皱缩", "果实", "滋补肝肾，益精明目", "泡茶、炖汤或直接食用", "外感实热者慎用", 补益Id, "https://img.freepik.com/free-photo/goji-berries_74190-4826.jpg?w=400"),
                createPlant("黄芪", "Astragalus membranaceus", "绵黄芪、耆", "根圆柱形，表面淡棕黄色，有纵皱纹", "根", "补气升阳，固表止汗", "煎服、炖汤或泡茶", "阴虚火旺者慎用", 补益Id, "https://img.freepik.com/free-photo/astragalus-root_789725.jpg?w=400"),
                createPlant("板蓝根", "Isatis indigotica", "大青根、蓝靛", "根圆柱形，表面灰黄色，有纵纹", "根", "清热解毒，凉血利咽", "煎服或制成中成药", "脾胃虚寒者慎用", 清热解毒Id, "https://img.freepik.com/free-photo/dried-herbs_25541-13939.jpg?w=400"),
                createPlant("三七", "Panax notoginseng", "田七、金不换", "根不规则，表面灰褐色，有瘤状突起", "根", "散瘀止血，消肿定痛", "研末冲服或泡酒", "孕妇慎用", 活血Id, "https://img.freepik.com/free-photo/asian-ginseng-root_7870-1090.jpg?w=400"),
                createPlant("甘草", "Glycyrrhiza uralensis", "甜草、国老", "根呈圆柱形，表面红棕色，断面黄白色", "根及根茎", "补脾益气，清热解毒", "煎服或泡茶", "不宜与大戟同用", 补益Id, "https://img.freepik.com/free-photo/licorice-root_1339-1606.jpg?w=400"),
                createPlant("薄荷", "Mentha haplocalyx", "野薄荷、夜息香", "茎四棱形，叶对生，卵形，边缘有锯齿", "全草", "疏散风热，清利头目", "煎服、泡茶或外用", "阴虚血燥者慎用", 清热解毒Id, "https://img.freepik.com/free-photo/green-mint-leaves_1339-1493.jpg?w=400"),
                createPlant("当归", "Angelica sinensis", "秦归、云归", "根粗壮，表面黄褐色，有香气", "根", "补血活血，调经止痛", "煎服、炖汤或泡酒", "湿盛中满者慎用", 活血Id, "https://img.freepik.com/free-photo/angelica-sinensis_1339-1649.jpg?w=400"),
                createPlant("桔梗", "Platycodon grandiflorus", "包袱花、铃铛花", "根粗壮，圆柱形，表面淡黄白色", "根", "宣肺祛痰，利咽排脓", "煎服或炖汤", "阴虚久咳者慎用", 止咳Id, "https://img.freepik.com/free-photo/balloon-flower_1339-1509.jpg?w=400")
            );
            plantService.saveBatch(plants);
        }
    }

    private void initCultureStories() {
        if (cultureStoryService.count() == 0) {
            List<MedicinalPlant> plants = plantService.list();
            if (plants.isEmpty()) return;

            // 为每种植物创建文化故事
            plants.forEach(plant -> {
                CultureStory story = new CultureStory();
                story.setPlantId(plant.getId());

                // 根据植物名称设置不同的文化故事
                switch (plant.getName()) {
                    case "金银花":
                        story.setTitle("金银花的传说");
                        story.setSummary("金银花，又名忍冬，自古被誉为清热解毒的良药。传说唐代药王孙思邈曾用它救治瘟疫中的百姓。");
                        story.setContent("金银花，别名忍冬，因其花初开时为白色，后转为黄色而得名。在中医药学中，金银花具有清热解毒、疏散风热的功效，是治疗温病的常用药材。\n\n据民间传说，唐代著名药王孙思邈在一次游历中发现了一个瘟疫横行的村庄。他看到村民们高烧不退、咽喉肿痛，便采集了大量的忍冬花，煎汤让村民服用，很快疫情就得到了控制。从此，金银花便被视为祛病救人的仙草。\n\n在传统文化中，金银花还寓意着成双成对、忠贞不渝的爱情，因其一根两蒂、花开并蒂的特性，常被用于表达美好的情感。");
                        story.setSource("《本草纲目》、民间传说");
                        break;
                    case "人参":
                        story.setTitle("人参的传奇故事");
                        story.setSummary("人参被称为\"百草之王\"，在民间传说中，人参常以红衣孩童的形象出现，被认为是山神的化身。");
                        story.setContent("人参是举世闻名的滋补药材，由于其根部形似人形，被古人赋予了许多神秘的传说。\n\n在长白山地区，流传着人参娃娃的美丽传说。相传很久以前，一个名叫王五的采药人救了一只受伤的小鹿。一天晚上，小鹿化作一个身穿红兜肚的小孩来找王五，带他找到了一株千年老参。王五用这株人参换来的钱娶妻生子，过上了幸福的生活。\n\n人参在古代被视为延年益寿的仙草，据说吃了人参可以成仙。《神农本草经》将人参列为上品，称其\"主补五脏，安精神，定魂魄，止惊悸，除邪气，明目，开心益智\"。");
                        story.setSource("《神农本草经》、东北民间传说");
                        break;
                    case "枸杞子":
                        story.setTitle("枸杞的千年传承");
                        story.setSummary("枸杞子在我国有悠久的栽培历史，被誉为\"却老子\"，寓意延年益寿。");
                        story.setContent("枸杞子色泽红润，晶莹剔透，是传统的药食同源佳品。枸杞的名称来源于《诗经》，其中有多处记载。\n\n关于枸杞还有一个有趣的传说：相传在很久以前，有一位书生的父亲患有严重的眼疾，看了许多医生都不见好。后来，书生听说枸杞可以明目，便每日用枸杞煎汤给父亲服用。三个月后，父亲的眼睛竟然奇迹般地康复了。\n\n在道家养生文化中，枸杞被视为延年益寿的圣品。据说古代的道士们常常服用枸杞，以求长生不老。虽然这只是一种美好的愿望，但枸杞确实具有滋补肝肾、益精明目的功效。");
                        story.setSource("《本草纲目》、《诗经》");
                        break;
                    case "黄芪":
                        story.setTitle("黄芪与长寿老人");
                        story.setSummary("黄芪被誉为\"补气之长\"，在民间有许多关于它神奇功效的传说。");
                        story.setContent("黄芪是一种重要的补气药材，其名称的由来有一个民间故事。\n\n相传古时候有一位老中医，他医术高超但十分谦逊，常说自己只是\"黄耆\"（指黄色的老年人）而已。有一天，他给一位气虚体弱的老人开了一副黄芪为主的药方。老人服用后身体逐渐康复，一直活到百岁高龄。\n\n后来，人们为了纪念这位老中医，便把他常用的这味药叫做\"黄芪\"。\"芪\"其实是\"耆\"的谐音，古时\"耆\"指六十岁以上的老人，寓意这味药能像老人一样稳重可靠。\n\n黄芪至今仍是中医临床最常用的药物之一，素有\"补气之长\"的美誉。");
                        story.setSource("中医药典籍、民间传说");
                        break;
                    case "当归":
                        story.setTitle("当归的美丽传说");
                        story.setSummary("当归被誉为\"妇科圣药\"，其名称寓意着丈夫归来，寄托了闺中女子的思念之情。");
                        story.setContent("当归是中医常用的补血药，尤其在妇科应用中具有重要地位。它的名称背后有一个美丽的传说。\n\n相传在古代，有一对恩爱的夫妻。丈夫被抓去服徭役，妻子在家中日夜思念。每当春天来临，妻子都会到山上采药，希望能为丈夫调理身体。她常用的一种药就是当归。\n\n后来，丈夫终于回家，看到妻子憔悴的面容十分心疼。妻子用当归炖汤给丈夫喝，丈夫的身体很快恢复了健康。丈夫感激地说：\"这药真是当归啊！\"从此，当归便有了\"应当归来\"的美好寓意。\n\n当归性温味甘辛，具有补血活血、调经止痛的功效，是治疗血虚症和妇科病的要药。");
                        story.setSource("《本草纲目》、民间传说");
                        break;
                    case "薄荷":
                        story.setTitle("薄荷与月光仙子");
                        story.setSummary("薄荷清凉芳香，传说与月亮女神有关，在希腊神话中也有它的身影。");
                        story.setContent("薄荷是一种常见的香草，其清凉的特性让人联想到宁静与清新。在希腊神话中，薄荷与冥王哈迪斯的妻子珀耳塞福涅有关。\n\n传说冥王哈迪斯爱上了水泽女神明塔，引起了妻子的嫉妒。妻子将明塔变成了路边不起眼的薄荷草。但哈迪斯依然深爱着明塔，让薄荷一年四季都保持着清凉的香气和翠绿的颜色。\n\n在中国，薄荷很早就被用于医药和日常用途。《神农本草经》记载薄荷能\"疏风散热，清利头目\"。古人还常用薄荷泡茶，以消暑解渴、提神醒脑。\n\n薄荷的清凉感来自其含有的薄荷醇，这种成分能刺激皮肤的冷觉感受器，让人产生清凉的感觉。");
                        story.setSource("《神农本草经》、希腊神话");
                        break;
                    default:
                        story.setTitle(plant.getName() + "的文化与历史");
                        story.setSummary("作为传统中药材，" + plant.getName() + "在中医药学中有着悠久的应用历史和丰富的文化内涵。");
                        story.setContent(plant.getName() + "是中医药学中的重要药材之一。\n\n在中医药发展的漫长历史中，" + plant.getName() + "因其独特的药用价值而被广泛应用。根据中医理论，" + (plant.getEfficacy() != null ? plant.getEfficacy() : "具有多种保健功效") + "。\n\n古代医家对" + plant.getName() + "的记载颇多，认为它具有" + (plant.getEfficacy() != null ? plant.getEfficacy() : "调理身体的功效") + "。在民间，人们也积累了许多使用" + plant.getName() + "的传统方法。\n\n这些传统知识代代相传，构成了中医药文化的重要组成部分。" + plant.getName() + "不仅是治病的药材，更是中华传统文化的载体。");
                        story.setSource("中医药典籍、民间传统");
                        break;
                }

                story.setCoverImage("https://img.freepik.com/free-photo/traditional-chinese-medicine_782186.jpg?w=400");
                cultureStoryService.save(story);
            });
        }
    }

    private MedicinalPlant createPlant(String name, String latinName, String alias,
            String morphology, String medicinalParts, String efficacy,
            String usageMethod, String attention, Long categoryId, String image) {
        MedicinalPlant p = new MedicinalPlant();
        p.setName(name);
        p.setLatinName(latinName);
        p.setAlias(alias);
        p.setMorphology(morphology);
        p.setMedicinalParts(medicinalParts);
        p.setEfficacy(efficacy);
        p.setUsageMethod(usageMethod);
        p.setAttention(attention);
        p.setCategoryId(categoryId);
        p.setImage(image);
        p.setViewCount(0);
        p.setDeleted(0);
        return p;
    }
}
