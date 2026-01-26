package com.example.quizapp.data;

import com.example.quizapp.model.Questions;

import java.util.ArrayList;

public interface AnswerListAsyncResponse {
    void processFinished(ArrayList<Questions> questionArrayList);
}
