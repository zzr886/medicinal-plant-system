package com.medicinal.plant.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.medicinal.plant.entity.CultureStory;
import java.util.List;

public interface CultureStoryService extends IService<CultureStory> {
    Page<CultureStory> getStoryPage(Integer pageNum, Integer pageSize, Long plantId, String sortField, String sortOrder);
    CultureStory getStoryDetail(Long id);
    List<CultureStory> getHomeRecommendStories();
}
