package com.medicinal.plant.controller;

import com.medicinal.plant.common.Result;
import com.medicinal.plant.entity.Answer;
import com.medicinal.plant.service.AnswerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/answer")
public class AnswerController {

    @Autowired
    private AnswerService answerService;

    @GetMapping("/list/{questionId}")
    public Result<List<Answer>> getAnswersByQuestionId(@PathVariable Long questionId) {
        List<Answer> answers = answerService.getAnswersByQuestionId(questionId);
        return Result.success(answers);
    }

    @PostMapping
    public Result<Answer> publishAnswer(@RequestBody Answer answer) {
        Answer newAnswer = answerService.publishAnswer(answer);
        return Result.success("回答发布成功", newAnswer);
    }
}
