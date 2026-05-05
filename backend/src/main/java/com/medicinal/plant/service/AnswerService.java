package com.medicinal.plant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.medicinal.plant.entity.Answer;

import java.util.List;

public interface AnswerService extends IService<Answer> {
    List<Answer> getAnswersByQuestionId(Long questionId);
    Answer publishAnswer(Answer answer);
}
