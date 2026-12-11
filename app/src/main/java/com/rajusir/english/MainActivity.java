package com.rajusir.english;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.speech.tts.TextToSpeech;
import android.widget.*;
import android.view.*;
import java.util.Locale;

public class MainActivity extends Activity {

    LinearLayout layout;
    SharedPreferences prefs;
    TextToSpeech tts;
    boolean voiceReady = false;
    int score = 0;
    int question = 0;

    String[][] lessons = {
        {"Personal Pronouns", "I", "আমি", "I am a student."},
        {"Personal Pronouns", "We", "আমরা", "We are friends."},
        {"Personal Pronouns", "You", "তুমি", "You are kind."},
        {"Personal Pronouns", "He", "সে (ছেলে)", "He is my brother."},
        {"Personal Pronouns", "She", "সে (মেয়ে)", "She is my sister."},
        {"Personal Pronouns", "They", "তারা", "They are students."},
        {"Personal Pronouns", "It", "এটি", "It is a book."},
        {"Am, Is, Are", "Am", "I-এর সঙ্গে বসে", "I am happy."},
        {"Am, Is, Are", "Is", "He, She, It-এর সঙ্গে বসে", "He is happy."},
        {"Am, Is, Are", "Are", "We, You, They-এর সঙ্গে বসে", "We are happy."}
    };

    String[][] questions = {
        {"I-এর বাংলা অর্থ কী?", "আমি", "তুমি", "সে", "0"},
        {"We-এর বাংলা অর্থ কী?", "তারা", "আমরা", "আমি", "1"},
        {"He-এর অর্থ কী?", "আমি", "তুমি", "সে (ছেলে)", "2"},
        {"She-এর অর্থ কী?", "সে (মেয়ে)", "আমরা", "তারা", "0"},
        {"They-এর অর্থ কী?", "আমি", "তারা", "তুমি", "1"},
        {"I ___ a student.", "is", "are", "am", "2"},
        {"He ___ happy.", "is", "am", "are", "0"},
        {"We ___ friends.", "am", "are", "is", "1"},
        {"She ___ my sister.", "are", "am", "is", "2"},
        {"You ___ kind.", "are", "is", "am", "0"}
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("RajuEnglish", MODE_PRIVATE);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = tts.setLanguage(new Locale("en", "IN"));
                voiceReady = result >= 0;
                tts.setSpeechRate(0.85f);
            }
        });

        if (prefs.getString("name", "").isEmpty()) {
            registration();
        } else {
            home();
        }
    }

    int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    void screen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setFitsSystemWindows(true);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(20), dp(24), dp(20), dp(24));
        layout.setBackgroundColor(Color.parseColor("#F0F5FF"));

        scroll.addView(layout);
        setContentView(scroll);
    }

    void text(String value, int size, String color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(Color.parseColor(color));
        view.setPadding(dp(4), dp(10), dp(4), dp(10));

        if (size >= 22) {
            view.setTypeface(null, Typeface.BOLD);
        }

        layout.addView(view);
    }

    void button(String title, Runnable action) {
        Button b = new Button(this);
        b.setText(title);
        b.setTextSize(16);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#3157D5"));
        bg.setCornerRadius(dp(15));
        b.setBackground(bg);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);

        params.setMargins(0, dp(7), 0, dp(7));
        b.setPadding(dp(12), dp(15), dp(12), dp(15));

        layout.addView(b, params);
        b.setOnClickListener(v -> action.run());
    }

    void speak(String value) {
        if (voiceReady) {
            tts.speak(value, TextToSpeech.QUEUE_FLUSH,
                null, "lesson");
        } else {
            Toast.makeText(this,
                "Indian English voice is unavailable.",
                Toast.LENGTH_SHORT).show();
        }
    }

    void registration() {
        screen();

        text("English with Raju Sir", 28, "#173477");
        text("Learn • Practise • Unlock", 17, "#3157D5");
        text("Student Registration", 23, "#173477");

        EditText name = new EditText(this);
        name.setHint("Enter your name");
        name.setSingleLine(true);
        layout.addView(name);

        Spinner cls = new Spinner(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_item,
            new String[]{"Class V", "Class VI", "Class VII"}
        );

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item);

        cls.setAdapter(adapter);
        layout.addView(cls);

        button("Start Learning", () -> {

            String student = name.getText().toString().trim();

            if (student.isEmpty()) {
                name.setError("Enter your name");
                return;
            }

            prefs.edit()
                .putString("name", student)
                .putString("class",
                    cls.getSelectedItem().toString())
                .apply();

            home();
        });
    }

    void home() {
        screen();

        text("English with Raju Sir", 28, "#173477");

        text("Hello, " + prefs.getString("name", ""),
            24, "#3157D5");

        text(prefs.getString("class", ""), 16, "#555555");

        text("Your Learning Journey", 22, "#173477");

        int completed = 0;

        for (int i = 0; i < lessons.length; i++) {
            if (prefs.getBoolean("lesson" + i, false)) {
                completed++;
            }
        }

        text("Lessons completed: " + completed
            + "/" + lessons.length, 17, "#173477");

        ProgressBar progress = new ProgressBar(
            this, null,
            android.R.attr.progressBarStyleHorizontal);

        progress.setMax(lessons.length);
        progress.setProgress(completed);
        layout.addView(progress);

        button("Level 1 - English Fundamentals",
            () -> lessonList());

        boolean passed = prefs.getBoolean("passed", false);

        if (passed) {
            text("Level 1 Passed!", 20, "#16803C");

            button("Level 2 - Unlocked", () -> {
                screen();
                text("Level 2 - Basic Vocabulary",
                    25, "#173477");
                text("New lessons coming soon.",
                    18, "#555555");
                button("Back to Home", () -> home());
            });

        } else {
            text("Level 2 - Locked", 20, "#777777");
            text("Pass Level 1 to unlock Level 2.",
                16, "#555555");
        }

        text("Best test score: "
            + prefs.getInt("best", 0)
            + "/10", 18, "#173477");

        text("Free • Offline Lessons • No Ads",
            14, "#555555");
    }

    void lessonList() {
        screen();

        text("Level 1", 28, "#173477");
        text("English Fundamentals", 22, "#3157D5");

        boolean allDone = true;

        for (int i = 0; i < lessons.length; i++) {
            final int index = i;

            boolean done =
                prefs.getBoolean("lesson" + i, false);

            if (!done) allDone = false;

            button((done ? "✓ " : "") +
                (i + 1) + ". " + lessons[i][1],
                () -> lesson(index));
        }

        if (allDone) {
            button("Take Level Test", () -> {
                score = 0;
                question = 0;
                quiz();
            });
        } else {
            text("Complete all lessons to unlock the test.",
                16, "#555555");
        }

        button("Back to Home", () -> home());
    }

    void lesson(int index) {
        screen();

        String[] item = lessons[index];

        text(item[0], 23, "#173477");
        text(item[1], 36, "#3157D5");
        text("বাংলা অর্থ: " + item[2], 22, "#173477");
        text("Example: " + item[3], 22, "#173477");

        button("Listen to Pronunciation",
            () -> speak(item[1]));

        button("Listen to Sentence",
            () -> speak(item[3]));

        button("Mark as Completed", () -> {
            prefs.edit()
                .putBoolean("lesson" + index, true)
                .apply();

            if (index + 1 < lessons.length) {
                lesson(index + 1);
            } else {
                lessonList();
            }
        });

        button("Back to Lessons", () -> lessonList());
    }

    void quiz() {
        screen();

        text("Level 1 Examination", 25, "#173477");

        text("Question " + (question + 1)
            + " of " + questions.length,
            17, "#3157D5");

        String[] q = questions[question];

        text(q[0], 23, "#173477");

        for (int i = 0; i < 3; i++) {
            final int answer = i;

            button(q[i + 1], () -> {

                if (answer == Integer.parseInt(q[4])) {
                    score++;
                }

                question++;

                if (question < questions.length) {
                    quiz();
                } else {
                    result();
                }
            });
        }
    }

    void result() {
        screen();

        int best = prefs.getInt("best", 0);

        if (score > best) {
            prefs.edit().putInt("best", score).apply();
        }

        text("Your Test Result", 28, "#173477");

        text(score + " / " + questions.length,
            36, "#3157D5");

        text("Percentage: " +
            (score * 100 / questions.length) + "%",
            22, "#173477");

        if (score >= 8) {
            prefs.edit()
                .putBoolean("passed", true).apply();

            text("Congratulations! You Passed!",
                25, "#16803C");

            text("Level 2 has been unlocked.",
                18, "#173477");

        } else {
            text("Keep Practising!", 25, "#D97706");

            text("You need 80% to pass.",
                18, "#555555");

            button("Study Again", () -> lessonList());

            button("Retake Test", () -> {
                score = 0;
                question = 0;
                quiz();
            });
        }

        button("Back to Home", () -> home());
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }

        super.onDestroy();
    }
}
