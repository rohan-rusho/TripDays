package com.ultrapromini.tripdays;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.Date;
import java.text.ParseException;

public class MainActivity extends AppCompatActivity {

    private EditText editTextStartDate, editTextEndDate;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textTripDaysResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextStartDate = findViewById(R.id.editTextStartDate);
        editTextEndDate = findViewById(R.id.editTextEndDate);
        btnCalculate = findViewById(R.id.btnCalculateTripDays);
        btnCopy = findViewById(R.id.btnCopyTripDays);
        btnShare = findViewById(R.id.btnShareTripDays);
        btnReset = findViewById(R.id.btnResetTripDays);
        resultCard = findViewById(R.id.resultCardTripDays);
        textTripDaysResult = findViewById(R.id.textTripDaysResult);

        resultCard.setVisibility(View.VISIBLE);
        textTripDaysResult.setText("Total days will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateTripDays();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateTripDays() {
        String startStr = editTextStartDate.getText().toString().trim();
        String endStr = editTextEndDate.getText().toString().trim();

        if (startStr.isEmpty() || endStr.isEmpty()) {
            Toast.makeText(this, "Enter both start and end dates.", Toast.LENGTH_SHORT).show();
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        try {
            Date start = sdf.parse(startStr);
            Date end = sdf.parse(endStr);

            if (start == null || end == null) throw new ParseException("", 0);

            long startMillis = start.getTime();
            long endMillis = end.getTime();

            if (endMillis < startMillis) {
                resultText = "End date must be after start date.";
            } else {
                // Add 1 so both endpoints included (e.g. 2024-06-01 to 2024-06-02 = 2 days)
                long diffMillis = endMillis - startMillis;
                long days = (diffMillis / (24 * 60 * 60 * 1000)) + 1;
                resultText = "Trip length: " + days + (days == 1 ? " day" : " days");
            }
            textTripDaysResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (ParseException e) {
            Toast.makeText(this, "Date format must be yyyy-MM-dd (e.g. 2024-06-01)", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("TripDays Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextStartDate.setText("");
        editTextEndDate.setText("");
        resultText = "";
        textTripDaysResult.setText("Total days will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}