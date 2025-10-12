package com.example.flashcardquizapp;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    TextView questionText, answerText;
    Button showAnswerBtn, nextBtn, prevBtn, addBtn, editBtn, deleteBtn;

    final ArrayList<Flashcard> flashcards = new ArrayList<>();
    int currentIndex = 0;
    boolean showingAnswer = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        questionText = findViewById(R.id.questionText);
        answerText = findViewById(R.id.answerText);
        showAnswerBtn = findViewById(R.id.showAnswerBtn);
        nextBtn = findViewById(R.id.nextBtn);
        prevBtn = findViewById(R.id.prevBtn);
        addBtn = findViewById(R.id.addBtn);
        editBtn = findViewById(R.id.editBtn);
        deleteBtn = findViewById(R.id.deleteBtn);

        // Sample data
        flashcards.add(new Flashcard("What is the capital of France?", "Paris"));
        flashcards.add(new Flashcard("Who developed Java?", "James Gosling"));
        flashcards.add(new Flashcard("Android is developed by?", "Google"));

        showFlashcard();

        showAnswerBtn.setOnClickListener(v -> toggleAnswer());
        nextBtn.setOnClickListener(v -> nextFlashcard());
        prevBtn.setOnClickListener(v -> previousFlashcard());
        addBtn.setOnClickListener(v -> showAddDialog());
        editBtn.setOnClickListener(v -> showEditDialog());
        deleteBtn.setOnClickListener(v -> deleteFlashcard());
    }

    @SuppressLint("SetTextI18n")
    void showFlashcard() {
        if (flashcards.isEmpty()) {
            questionText.setText("No flashcards available");
            answerText.setText("");
            showAnswerBtn.setEnabled(false);
            editBtn.setEnabled(false);
            deleteBtn.setEnabled(false);
        } else {
            Flashcard card = flashcards.get(currentIndex);
            questionText.setText(card.question);
            answerText.setText(card.answer);
            answerText.setVisibility(View.GONE);
            showingAnswer = false;
            showAnswerBtn.setEnabled(true);
            editBtn.setEnabled(true);
            deleteBtn.setEnabled(true);
        }
    }

    void toggleAnswer() {
        showingAnswer = !showingAnswer;
        answerText.setVisibility(showingAnswer ? View.VISIBLE : View.GONE);
        showAnswerBtn.setText(showingAnswer ? "Hide Answer" : "Show Answer");
    }

    void nextFlashcard() {
        if (!flashcards.isEmpty()) {
            currentIndex = (currentIndex + 1) % flashcards.size();
            showFlashcard();
        }
    }

    void previousFlashcard() {
        if (!flashcards.isEmpty()) {
            currentIndex = (currentIndex - 1 + flashcards.size()) % flashcards.size();
            showFlashcard();
        }
    }

    void showAddDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_edit, null);
        EditText questionInput = dialogView.findViewById(R.id.questionInput);
        EditText answerInput = dialogView.findViewById(R.id.answerInput);

        new AlertDialog.Builder(this)
                .setTitle("Add Flashcard")
                .setView(dialogView)
                .setPositiveButton("Add", (dialog, which) -> {
                    String q = questionInput.getText().toString().trim();
                    String a = answerInput.getText().toString().trim();
                    if (!q.isEmpty() && !a.isEmpty()) {
                        flashcards.add(new Flashcard(q, a));
                        currentIndex = flashcards.size() - 1;
                        showFlashcard();
                    } else {
                        Toast.makeText(this, "Please enter both question and answer", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    void showEditDialog() {
        if (flashcards.isEmpty()) return;

        Flashcard currentCard = flashcards.get(currentIndex);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_edit, null);
        EditText questionInput = dialogView.findViewById(R.id.questionInput);
        EditText answerInput = dialogView.findViewById(R.id.answerInput);

        questionInput.setText(currentCard.question);
        answerInput.setText(currentCard.answer);

        new AlertDialog.Builder(this)
                .setTitle("Edit Flashcard")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    currentCard.question = questionInput.getText().toString().trim();
                    currentCard.answer = answerInput.getText().toString().trim();
                    showFlashcard();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    void deleteFlashcard() {
        if (flashcards.isEmpty()) return;
        new AlertDialog.Builder(this)
                .setTitle("Delete Flashcard")
                .setMessage("Are you sure you want to delete this flashcard?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    flashcards.remove(currentIndex);
                    if (currentIndex >= flashcards.size()) currentIndex = 0;
                    showFlashcard();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    static class Flashcard {
        String question, answer;
        Flashcard(String q, String a) {
            question = q;
            answer = a;
        }
    }
}
