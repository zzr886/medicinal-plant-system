package com.medicinal.plant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.medicinal.plant.entity.CultureStory;
import com.medicinal.plant.entity.MedicinalPlant;
import com.medicinal.plant.mapper.CultureStoryMapper;
import com.medicinal.plant.service.CultureStoryService;
import com.medicinal.plant.service.MedicinalPlantService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CultureStoryServiceImpl extends ServiceImpl<CultureStoryMapper, CultureStory> implements CultureStoryService {

    private static final Logger log = LoggerFactory.getLogger(CultureStoryServiceImpl.class);

    @Autowired
    private MedicinalPlantService plantService;

    @Override
    public Page<CultureStory> getStoryPage(Integer pageNum, Integer pageSize, Long plantId, String sortField, String sortOrder) {
        Page<CultureStory> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CultureStory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CultureStory::getDeleted, 0)
               .eq(plantId != null, CultureStory::getPlantId, plantId);

        if ("desc".equalsIgnoreCase(sortOrder)) {
            if ("id".equals(sortField)) {
                wrapper.orderByDesc(CultureStory::getId);
            } else if ("createTime".equals(sortField)) {
                wrapper.orderByDesc(CultureStory::getCreateTime);
            } else {
                wrapper.orderByDesc(CultureStory::getId);
            }
        } else {
            if ("id".equals(sortField)) {
                wrapper.orderByAsc(CultureStory::getId);
            } else if ("createTime".equals(sortField)) {
                wrapper.orderByAsc(CultureStory::getCreateTime);
            } else {
                wrapper.orderByAsc(CultureStory::getId);
            }
        }
        return this.page(page, wrapper);
    }

    @Override
    public CultureStory getStoryDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public List<CultureStory> getHomeRecommendStories() {
        log.info("=== getHomeRecommendStories called ===");
        Page<CultureStory> page = new Page<>(1, 8);
        LambdaQueryWrapper<CultureStory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CultureStory::getDeleted, 0)
               .orderByDesc(CultureStory::getCreateTime);
        log.info("Querying culture stories with deleted=0, order by createTime desc, limit 4");
        Page<CultureStory> result = this.page(page, wrapper);
        log.info("Query returned {} records", result.getRecords().size());
        List<CultureStory> stories = result.getRecords();
        for (CultureStory story : stories) {
            if (story.getPlantId() != null) {
                MedicinalPlant plant = plantService.getById(story.getPlantId());
                if (plant != null) {
                    story.setPlantName(plant.getName());
                }
            }
        }
        return stories;
    }
}
