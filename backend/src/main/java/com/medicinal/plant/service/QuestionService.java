package com.medicinal.plant.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.medicinal.plant.entity.Question;

public interface QuestionService extends IService<Question> {
    Page<Question> getQuestionPage(Integer pageNum, Integer pageSize);
    Question getQuestionDetail(Long id);
    Question publishQuestion(Question question);
}
