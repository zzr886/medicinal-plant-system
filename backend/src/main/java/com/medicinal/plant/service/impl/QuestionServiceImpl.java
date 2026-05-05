package com.medicinal.plant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.medicinal.plant.entity.Question;
import com.medicinal.plant.mapper.QuestionMapper;
import com.medicinal.plant.service.QuestionService;
import org.springframework.stereotype.Service;

@Service
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {

    @Override
    public Page<Question> getQuestionPage(Integer pageNum, Integer pageSize) {
        Page<Question> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Question::getDeleted, 0)
               .orderByDesc(Question::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public Question getQuestionDetail(Long id) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Question::getDeleted, 0).eq(Question::getId, id);
        return this.getOne(wrapper);
    }

    @Override
    public Question publishQuestion(Question question) {
        question.setStatus("open");
        this.save(question);
        return question;
    }
}
