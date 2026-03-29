package com.example.memoryflipcardgame;

import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private GridLayout gridLayout;
    private TextView movesTextView;
    private Button resetButton;

    private List<Integer> cardImages;
    private ImageButton firstCard, secondCard;
    private int firstCardIndex, secondCardIndex;
    private boolean isBusy = false;
    private int moves = 0;
    private int pairsFound = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        gridLayout = findViewById(R.id.gridLayout);
        movesTextView = findViewById(R.id.movesTextView);
        resetButton = findViewById(R.id.resetButton);

        // Wait until layout is drawn to get GridLayout width
        gridLayout.getViewTreeObserver().addOnGlobalLayoutListener(
                new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        gridLayout.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                        setupGame();
                    }
                });

        resetButton.setOnClickListener(v -> setupGame());
    }

    private void setupGame() {
        moves = 0;
        pairsFound = 0;
        movesTextView.setText("Moves: 0");
        gridLayout.removeAllViews();

        // Initialize card images (8 pairs for 4x4)
        cardImages = new ArrayList<>();
        cardImages.add(R.drawable.image1);
        cardImages.add(R.drawable.image2);
        cardImages.add(R.drawable.image3);
        cardImages.add(R.drawable.image4);
        cardImages.add(R.drawable.image5);
        cardImages.add(R.drawable.image6);
        cardImages.add(R.drawable.image7);
        cardImages.add(R.drawable.image8);

        cardImages.addAll(new ArrayList<>(cardImages)); // duplicate for pairs
        Collections.shuffle(cardImages);

        int totalCards = cardImages.size();
        int gridWidth = gridLayout.getWidth();
        int margin = 12; // spacing in pixels
        int cardSize = (gridWidth - (margin * 2 * 4)) / 4;

        for (int i = 0; i < totalCards; i++) {
            ImageButton card = new ImageButton(this);
            card.setId(View.generateViewId());
            card.setBackgroundResource(R.drawable.card_back); // rounded drawable
            card.setScaleType(ImageButton.ScaleType.CENTER_CROP);
            card.setAdjustViewBounds(true);
            card.setClipToOutline(true); // works with rounded background

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = cardSize;
            params.height = cardSize;
            params.setMargins(margin, margin, margin, margin);
            card.setLayoutParams(params);

            final int index = i;
            card.setOnClickListener(v -> onCardClicked(card, index));

            gridLayout.addView(card);
        }
    }

    private void onCardClicked(ImageButton card, int index) {
        if (isBusy || card == firstCard || card.getVisibility() != View.VISIBLE) return;

        // Flip card instantly (no animation)
        card.setBackgroundResource(cardImages.get(index));

        if (firstCard == null) {
            firstCard = card;
            firstCardIndex = index;
        } else {
            secondCard = card;
            secondCardIndex = index;
            moves++;
            movesTextView.setText("Moves: " + moves);
            isBusy = true;

            new Handler().postDelayed(this::checkMatch, 800);
        }
    }

    private void checkMatch() {
        if (cardImages.get(firstCardIndex).equals(cardImages.get(secondCardIndex))) {
            firstCard.setVisibility(View.INVISIBLE);
            secondCard.setVisibility(View.INVISIBLE);
            pairsFound++;
            if (pairsFound == cardImages.size() / 2) {
                Toast.makeText(this, "You Win! Moves: " + moves, Toast.LENGTH_LONG).show();
            }
        } else {
            firstCard.setBackgroundResource(R.drawable.card_back);
            secondCard.setBackgroundResource(R.drawable.card_back);
        }

        firstCard = null;
        secondCard = null;
        isBusy = false;
    }
}