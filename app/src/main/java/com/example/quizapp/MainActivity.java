package com.example.quizapp;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.example.quizapp.data.Repository;
import com.example.quizapp.databinding.ActivityMainBinding;
import com.example.quizapp.model.Questions;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private List<Questions> questionList;
    private ActivityMainBinding binding;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private boolean isAnswered = false;
    private Boolean selectedAnswer = null; // true for OptionA, false for OptionB

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main);

        new Repository().getQuestions(questionArrayList -> {
            if (questionArrayList != null && !questionArrayList.isEmpty()) {
                questionList = questionArrayList;
                updateQuestion();
            }
        });

        binding.optionA.setOnClickListener(v -> {
            if (!isAnswered) {
                selectedAnswer = true;
                binding.optionA.setCardBackgroundColor(Color.LTGRAY);
                binding.optionB.setCardBackgroundColor(Color.WHITE);
            }
        });

        binding.optionB.setOnClickListener(v -> {
            if (!isAnswered) {
                selectedAnswer = false;
                binding.optionB.setCardBackgroundColor(Color.LTGRAY);
                binding.optionA.setCardBackgroundColor(Color.WHITE);
            }
        });

        binding.btnSubmit.setOnClickListener(v -> {
            if (selectedAnswer != null && !isAnswered) {
                checkAnswer();
            } else {
                Snackbar.make(binding.getRoot(), "Please select an answer", Snackbar.LENGTH_SHORT).show();
            }
        });

        binding.btnBack.setOnClickListener(v -> {
            if (currentQuestionIndex > 0) {
                currentQuestionIndex--;
                updateQuestion();
            }
        });
    }

    private void checkAnswer() {
        isAnswered = true;

        boolean correctAnswer = questionList.get(currentQuestionIndex).isAnswerTrue();
        int snackMessageId;

        if (selectedAnswer == correctAnswer) {
            score++;
            snackMessageId = R.string.correct_answer;
            fadeAnimation();
        } else {
            snackMessageId = R.string.incorrect;
            shakeAnimation();
        }

        highlightAnswers(correctAnswer);
        Snackbar.make(binding.getRoot(), snackMessageId, Snackbar.LENGTH_SHORT).show();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            currentQuestionIndex++;
            if (currentQuestionIndex < questionList.size()) {
                updateQuestion();
            } else {
                showFinalScore();
            }
        }, 1000);
    }

    private void updateQuestion() {
        isAnswered = false;
        selectedAnswer = null;
        resetOptionViews();

        if (questionList != null && !questionList.isEmpty()) {
            String question = questionList.get(currentQuestionIndex).getAnswer();
            binding.questionTextview.setText(question);
            binding.tvOptionA.setText(R.string.true_button);
            binding.tvOptionB.setText(R.string.false_button);
            updateCounter();
        }
    }

    private void updateCounter() {
        binding.tvProgress.setText(String.format(getString(R.string.text_formatted),
                currentQuestionIndex + 1, questionList.size()));
        binding.progressBar.setMax(questionList.size());
        binding.progressBar.setProgress(currentQuestionIndex + 1);
    }

    private void showFinalScore() {
        // Hide all quiz elements
        binding.topBar.setVisibility(View.GONE);
        binding.questionTextview.setVisibility(View.GONE);
        binding.optionsContainer.setVisibility(View.GONE);
        binding.btnSubmit.setVisibility(View.GONE);
        binding.btnBack.setVisibility(View.GONE);

        // Show the final score in the dedicated TextView
        binding.resultTextView.setVisibility(View.VISIBLE);
        binding.resultTextView.setText(String.format("\t\t Quiz Finished!\nYou scored %d out of %d", score, questionList.size()));
    }

    private void resetOptionViews() {
        binding.optionA.setCardBackgroundColor(Color.WHITE);
        binding.optionB.setCardBackgroundColor(Color.WHITE);
    }

    private void highlightAnswers(boolean correctAnswer) {
        if (correctAnswer) {
            binding.optionA.setCardBackgroundColor(Color.GREEN);
            if (selectedAnswer != null && !selectedAnswer) {
                binding.optionB.setCardBackgroundColor(Color.RED);
            }
        } else {
            binding.optionB.setCardBackgroundColor(Color.GREEN);
            if (selectedAnswer != null && selectedAnswer) {
                binding.optionA.setCardBackgroundColor(Color.RED);
            }
        }
    }

    private void shakeAnimation() {
        Animation shake = AnimationUtils.loadAnimation(MainActivity.this,
                R.anim.shake_animation);
        shake.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {
                binding.questionTextview.setTextColor(Color.RED);

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                binding.questionTextview.setTextColor(Color.BLACK);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
        binding.questionTextview.startAnimation(shake);
    }

    private void fadeAnimation() {
        AlphaAnimation alphaAnimation = new AlphaAnimation(1.0f, 0.0f);
        alphaAnimation.setDuration(300);
        alphaAnimation.setRepeatCount(1);
        alphaAnimation.setRepeatMode(Animation.REVERSE);
        alphaAnimation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {
                binding.questionTextview.setTextColor(Color.GREEN);
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                binding.questionTextview.setTextColor(Color.BLACK);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
        binding.questionTextview.startAnimation(alphaAnimation);
    }
}
