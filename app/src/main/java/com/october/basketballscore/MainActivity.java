package com.october.basketballscore;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "BasketBallScore";
    private static final String KEY_POINTS = "points";
    private static final String KEY_NORTH_SCORE = "northScore";
    private static final String KEY_SOUTH_SCORE = "southScore";
    private static final String KEY_LAST_MATCH = "lastMatch";

    private int points = 2;
    private int northScore = 0;
    private int southScore = 0;

    private SharedPreferences prefs;
    private TextView scoreTextView;
    private TextView pointsTextView;
    private Button pointsButton;
    private TextView lastMatchTextView;

    private final ActivityResultLauncher<Intent> resultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    northScore = 0;
                    southScore = 0;
                    points = 2;
                    updateScore();
                    updatePointsButton();
                    showLastMatch();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        scoreTextView = findViewById(R.id.textLabel);
        pointsTextView = findViewById(R.id.scoreText);
        pointsButton = findViewById(R.id.scoreChangeButton);
        lastMatchTextView = findViewById(R.id.lastMatchText);

        if (savedInstanceState != null) {
            northScore = savedInstanceState.getInt(KEY_NORTH_SCORE, 0);
            southScore = savedInstanceState.getInt(KEY_SOUTH_SCORE, 0);
            points = savedInstanceState.getInt(KEY_POINTS, 2);
        } else {
            points = 2;
            northScore = 0;
            southScore = 0;
        }

        updateScore();
        updatePointsButton();
        showLastMatch();

        findViewById(R.id.scoreNorth).setOnClickListener(v -> {
            northScore += points;
            updateScore();
        });

        findViewById(R.id.scoreSouth).setOnClickListener(v -> {
            southScore += points;
            updateScore();
        });

        pointsButton.setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(MainActivity.this, v);
            menu.getMenu().add(0, 1, 0, getString(R.string.point_1));
            menu.getMenu().add(0, 2, 1, getString(R.string.point_2));
            menu.getMenu().add(0, 3, 2, getString(R.string.point_3));

            menu.setOnMenuItemClickListener(item -> {
                points = item.getItemId();
                updatePointsButton();
                return true;
            });

            menu.show();
        });

        findViewById(R.id.finishButton).setOnClickListener(v -> {
            if (northScore == southScore) {
                Toast.makeText(MainActivity.this, R.string.play_until_next, Toast.LENGTH_SHORT).show();
                return;
            }

            new AlertDialog.Builder(MainActivity.this)
                    .setTitle(R.string.finish_title)
                    .setMessage(R.string.finish_message)
                    .setPositiveButton(R.string.yes, (dialog, which) -> finishMatch())
                    .setNegativeButton(R.string.no, (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }

    private void finishMatch() {
        String winner;
        if (northScore > southScore) {
            winner = getString(R.string.north);
        } else {
            winner = getString(R.string.south);
        }
        int diff = Math.abs(northScore - southScore);
        String lastMatch = winner + " " + northScore + ":" + southScore + " (" + diff + ")";

        prefs.edit()
                .putString(KEY_LAST_MATCH, lastMatch)
                .apply();

        Intent intent = new Intent(MainActivity.this, SecondActivity.class);
        intent.putExtra(KEY_NORTH_SCORE, northScore);
        intent.putExtra(KEY_SOUTH_SCORE, southScore);
        resultLauncher.launch(intent);
    }

    private void updateScore() {
        String text = northScore + ":" + southScore;
        scoreTextView.setText(text);
    }

    private void updatePointsButton() {
        pointsButton.setText(String.valueOf(points));
    }

    private void showLastMatch() {
        String lastMatch = prefs.getString(KEY_LAST_MATCH, null);
        if (lastMatch == null || lastMatch.isEmpty()) {
            lastMatchTextView.setText(R.string.no_last_match);
        } else {
            lastMatchTextView.setText(getString(R.string.last_match, lastMatch));
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_NORTH_SCORE, northScore);
        outState.putInt(KEY_SOUTH_SCORE, southScore);
        outState.putInt(KEY_POINTS, points);
    }
}
