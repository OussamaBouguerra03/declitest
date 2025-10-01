package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.dto.AnswerMessage;
import com.decliquiz.decliquiz.entity.Answer;

import java.util.List;

public interface AnswerService {
    Answer saveAnswer(AnswerMessage message);
    List<Answer> getAnswersByQuestion(String quizCode, Integer questionIndex);
}
