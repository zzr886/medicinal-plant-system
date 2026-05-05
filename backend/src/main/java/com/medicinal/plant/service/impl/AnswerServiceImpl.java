package com.medicinal.plant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.medicinal.plant.entity.Answer;
import com.medicinal.plant.mapper.AnswerMapper;
import com.medicinal.plant.service.AnswerService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnswerServiceImpl extends ServiceImpl<AnswerMapper, Answer> implements AnswerService {

    @Override
    public List<Answer> getAnswersByQuestionId(Long questionId) {
        LambdaQueryWrapper<Answer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Answer::getQuestionId, questionId)
               .eq(Answer::getDeleted, 0)
               .orderByAsc(Answer::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    public Answer publishAnswer(Answer answer) {
        this.save(answer);
        return answer;
    }
}
