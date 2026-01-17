package bhuban.springframework.springairagexpert.controllers;


import bhuban.springframework.springairagexpert.model.Answer;
import bhuban.springframework.springairagexpert.model.Question;
import bhuban.springframework.springairagexpert.services.OpenAIService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
public class QuestionController {

    private final OpenAIService openAIService;

    @PostMapping("/ask")
    public Answer askQuestion(@RequestBody Question question) {
        return openAIService.getAnswer(question);
    }

}
