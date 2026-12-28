package com.example.databank;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.databank.databinding.ActivityExpectedSpendingsBinding;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ExpectedSpendingActivity extends AppCompatActivity implements ExpectedSpendingAdapter.OnSpendingDeleteListener {
    private DatabaseHelper db;
    private List<ExpectedSpending> spendings;
    private ExpectedSpendingAdapter adapter;
    private TextView totalSpendingText;

    @SuppressLint("NotifyDataSetChanged")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityExpectedSpendingsBinding binding = ActivityExpectedSpendingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = new DatabaseHelper(this);
        spendings = new ArrayList<>();

        totalSpendingText = binding.totalSpendingsText;

        loadSpending();

        RecyclerView recyclerView = binding.spendingsRecyclerView;
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExpectedSpendingAdapter(this, spendings, this);
        recyclerView.setAdapter(adapter);

        updateTotalSum();

        TextInputLayout nameLayout = binding.textInputSpendingName;
        TextInputLayout amountLayout = binding.textInputSpendingAmount;
        TextInputLayout dateLayout = binding.textInputSpendingDate;

        TextInputEditText nameInput = binding.spendingNameInput;
        TextInputEditText amountInput = binding.spendingAmountInput;
        TextInputEditText dateInput = binding.spendingDateInput;
        Button addButton = binding.addSpendingButton;

        amountInput.setText(getString(R.string.default_currency));

        amountInput.addTextChangedListener(new TextWatcher() {
            private String current = "";

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (!s.toString().equals(current)) {
                    amountInput.removeTextChangedListener(this);

                    String cleanString = s.toString().replaceAll("[$,.]", "");

                    if (!cleanString.isEmpty()) {
                        int amountInCents;

                        try {
                            amountInCents = Integer.parseInt(cleanString);
                        } catch (NumberFormatException e) {
                            amountInput.setText(current);
                            amountInput.setSelection(current.length());
                            amountInput.addTextChangedListener(this);
                            return;
                        }

                        BigDecimal amount = new BigDecimal(BigInteger.valueOf(amountInCents)).movePointLeft(2);
                        String formatted = NumberFormat.getCurrencyInstance(Locale.US).format(amount);
                        current = formatted;
                        amountInput.setText(formatted);
                        amountInput.setSelection(formatted.length());
                    } else {
                        current = getString(R.string.default_currency);
                        amountInput.setText(current);
                        amountInput.setSelection(current.length());
                    }

                    amountInput.addTextChangedListener(this);
                }
            }
        });

        addButton.setOnClickListener(v -> {
            if (nameInput.getText() == null || amountInput.getText() == null || dateInput.getText() == null) return;
            String name = nameInput.getText().toString().trim();
            String amountStr = amountInput.getText().toString().trim().replaceAll("[$,.]", "");
            String dayStr = dateInput.getText().toString().trim();

            if (name.isEmpty()) {
                nameLayout.setError(getString(R.string.enter_name));
                return;
            }
            nameLayout.setError(null);

            if (amountStr.isEmpty()) {
                amountLayout.setError(getString(R.string.enter_amount));
                return;
            }
            amountLayout.setError(null);

            if (dayStr.isEmpty()) {
                dateLayout.setError(getString(R.string.enter_day));
                return;
            }
            dateLayout.setError(null);

            int amount;
            int day;
            try {
                amount = Integer.parseInt(amountStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, R.string.invalid_amount, Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                day = Integer.parseInt(dayStr);
                if (day < 1 || day > 31) {
                    dateLayout.setError(getString(R.string.day_must_be_between));
                    return;
                }
            } catch (NumberFormatException e) {
                dateLayout.setError(getString(R.string.invalid_day_number));
                return;
            }
            dateLayout.setError(null);

            long id = db.addExpectedSpending(name, amount, day);
            if (id != -1) {
                loadSpending();
                int position = -1;

                for (int i = 0; i < spendings.size(); i++) {
                    if (spendings.get(i).getId() == (int) id) {
                        position = i;
                        break;
                    }
                }

                if (position != -1) {
                    adapter.notifyItemInserted(position);
                } else {
                    @SuppressLint("NotifyDataSetChanged")
                    boolean unused = true;
                    adapter.notifyDataSetChanged();
                }
                updateTotalSum();

                nameInput.setText("");
                amountInput.setText(getString(R.string.default_currency));
                dateInput.setText("");
                Toast.makeText(this, R.string.added_expected_spending, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadSpending() {
        spendings.clear();
        spendings.addAll(db.getAllExpectedSpending());
    }

    private void updateTotalSum() {
        int total = 0;

        for (ExpectedSpending s : spendings) {
            total += s.getAmount();
        }

        BigDecimal totalDecimal = BigDecimal.valueOf(total).movePointLeft(2);
        String formattedTotal = NumberFormat.getCurrencyInstance(Locale.US).format(totalDecimal);
        String displayText = getString(R.string.total_expected_spending) + " " + formattedTotal;
        totalSpendingText.setText(displayText);
    }

    @Override
    public void onSpendingDelete(int position, int spendingId) {
        db.deleteExpectedSpending(spendingId);
        spendings.remove(position);
        adapter.notifyItemRemoved(position);
        updateTotalSum();
        Toast.makeText(this, R.string.deleted_expected_spending, Toast.LENGTH_SHORT).show();
    }
}
