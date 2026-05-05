package com.medicinal.plant.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicinal.plant.common.PageResult;
import com.medicinal.plant.common.Result;
import com.medicinal.plant.entity.Question;
import com.medicinal.plant.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/question")
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    @GetMapping("/list")
    public Result<PageResult<Question>> getQuestionPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Question> page = questionService.getQuestionPage(pageNum, pageSize);
        return Result.success(PageResult.of(page.getTotal(), page.getRecords()));
    }

    @GetMapping("/{id}")
    public Result<Question> getQuestionDetail(@PathVariable Long id) {
        Question question = questionService.getQuestionDetail(id);
        if (question == null) {
            return Result.error("问题不存在");
        }
        return Result.success(question);
    }

    @PostMapping
    public Result<Question> publishQuestion(@RequestBody Question question) {
        Question newQuestion = questionService.publishQuestion(question);
        return Result.success("发布成功", newQuestion);
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteQuestion(@PathVariable Long id) {
        questionService.removeById(id);
        return Result.success("删除成功");
    }
}
