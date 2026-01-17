package bhuban.springframework.springairagexpert.services;


import bhuban.springframework.springairagexpert.model.Answer;
import bhuban.springframework.springairagexpert.model.Question;

public interface OpenAIService {

    Answer getAnswer(Question question);
}
