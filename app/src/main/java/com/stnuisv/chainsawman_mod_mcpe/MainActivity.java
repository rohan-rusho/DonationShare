package com.stnuisv.chainsawman_mod_mcpe;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText editTextDonation, editTextCauses;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textDonationShareResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextDonation = findViewById(R.id.editTextDonation);
        editTextCauses = findViewById(R.id.editTextCauses);
        btnCalculate = findViewById(R.id.btnCalculateDonationShare);
        btnCopy = findViewById(R.id.btnCopyDonationShare);
        btnShare = findViewById(R.id.btnShareDonationShare);
        btnReset = findViewById(R.id.btnResetDonationShare);
        resultCard = findViewById(R.id.resultCardDonationShare);
        textDonationShareResult = findViewById(R.id.textDonationShareResult);

        resultCard.setVisibility(View.VISIBLE);
        textDonationShareResult.setText("Amount per cause will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateDonationShare();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateDonationShare() {
        String donationStr = editTextDonation.getText().toString().trim();
        String causesStr = editTextCauses.getText().toString().trim();

        if (donationStr.isEmpty() || causesStr.isEmpty()) {
            Toast.makeText(this, "Enter donation and number of causes.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double donation = Double.parseDouble(donationStr);
            int causes = Integer.parseInt(causesStr);

            if (donation < 0 || causes <= 0) {
                resultText = "Donation must be ≥ 0 and causes > 0.";
                btnCopy.setVisibility(View.GONE);
                btnShare.setVisibility(View.GONE);
            } else {
                double amountPerCause = donation / causes;
                resultText = "Amount per Cause: " + String.format("%.2f", amountPerCause);
                btnCopy.setVisibility(View.VISIBLE);
                btnShare.setVisibility(View.VISIBLE);
            }

            textDonationShareResult.setText(resultText);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input! Use numbers only.", Toast.LENGTH_SHORT).show();
            textDonationShareResult.setText("Amount per cause will appear here.");
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("DonationShare Result", resultText);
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
        editTextDonation.setText("");
        editTextCauses.setText("");
        resultText = "";
        textDonationShareResult.setText("Amount per cause will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}