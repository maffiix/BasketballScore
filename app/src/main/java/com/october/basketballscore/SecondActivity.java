package com.october.basketballscore;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SecondActivity extends AppCompatActivity {

    private static final String KEY_NORTH_SCORE = "northScore";
    private static final String KEY_SOUTH_SCORE = "southScore";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);

        int northScore = getIntent().getIntExtra(KEY_NORTH_SCORE, 0);
        int southScore = getIntent().getIntExtra(KEY_SOUTH_SCORE, 0);

        TextView winnerText = findViewById(R.id.winnerText);
        TextView finalScoreText = findViewById(R.id.finalScoreText);
        TextView diffText = findViewById(R.id.diffText);

        String winner;
        if (northScore > southScore) {
            winner = getString(R.string.north);
        } else {
            winner = getString(R.string.south);
        }

        int diff = Math.abs(northScore - southScore);

        winnerText.setText(getString(R.string.winner_team, winner));
        finalScoreText.setText(getString(R.string.final_score, northScore, southScore));
        diffText.setText(getString(R.string.score_diff, diff));

        findViewById(R.id.newMatchButton).setOnClickListener(v -> {
            setResult(RESULT_OK);
            finish();
        });
    }
}
