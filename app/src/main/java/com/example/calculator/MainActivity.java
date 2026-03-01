package com.example.calculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView textDisplay, resultDisplay;
    private String currentInput = "";
    private Double firstOperand = null;
    private String operator = null;
    private boolean isOperatorClicked = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        textDisplay = findViewById(R.id.text_display);
        resultDisplay = findViewById(R.id.result_display);

        setDigitListeners();
        setOperatorListeners();

        findViewById(R.id.button_clear).setOnClickListener(v -> clear());
        findViewById(R.id.button_equal).setOnClickListener(v -> calculate());
    }

    private void setDigitListeners() {
        int[] digitIds = {
                R.id.button_0, R.id.button_1, R.id.button_2, R.id.button_3, R.id.button_4,
                R.id.button_5, R.id.button_6, R.id.button_7, R.id.button_8, R.id.button_9
        };

        View.OnClickListener listener = v -> {
            Button b = (Button) v;
            if (isOperatorClicked) {
                currentInput = "";
                isOperatorClicked = false;
            }
            currentInput += b.getText().toString();
            updateDisplay();
        };

        for (int id : digitIds) {
            findViewById(id).setOnClickListener(listener);
        }
    }

    private void setOperatorListeners() {
        int[] operatorIds = {
                R.id.button_plus, R.id.button_minus, R.id.button_mul, R.id.button_div
        };

        View.OnClickListener listener = v -> {
            Button b = (Button) v;
            if (!currentInput.isEmpty()) {
                if (firstOperand != null && operator != null) {
                    // Chaining operation if operator is clicked again before equal
                    performCalculation();
                } else {
                    firstOperand = Double.parseDouble(currentInput);
                }
                operator = b.getText().toString();
                isOperatorClicked = true;
                updateDisplay();
            }
        };

        for (int id : operatorIds) {
            findViewById(id).setOnClickListener(listener);
        }
    }

    private void calculate() {
        if (firstOperand != null && operator != null && !currentInput.isEmpty()) {
            performCalculation();
            firstOperand = null;
            operator = null;
        }
    }

    private void performCalculation() {
        double secondOperand = Double.parseDouble(currentInput);
        double result = 0;

        switch (operator) {
            case "+": result = firstOperand + secondOperand; break;
            case "-": result = firstOperand - secondOperand; break;
            case "*": result = firstOperand * secondOperand; break;
            case "/":
                if (secondOperand != 0) {
                    result = firstOperand / secondOperand;
                } else {
                    resultDisplay.setText("Error");
                    return;
                }
                break;
        }

        String resultStr = formatNumber(result);
        resultDisplay.setText(resultStr);
        currentInput = resultStr; // Keep for possible chaining
        firstOperand = result;
    }

    private void clear() {
        currentInput = "";
        firstOperand = null;
        operator = null;
        isOperatorClicked = false;
        textDisplay.setText("0");
        resultDisplay.setText("");
    }

    private void updateDisplay() {
        StringBuilder expression = new StringBuilder();
        if (firstOperand != null && operator != null) {
            expression.append(formatNumber(firstOperand)).append(" ").append(operator).append(" ");
        }
        expression.append(currentInput);
        textDisplay.setText(expression.toString().isEmpty() ? "0" : expression.toString());
    }

    private String formatNumber(double number) {
        if (number == (long) number) {
            return String.format(Locale.US, "%d", (long) number);
        } else {
            return String.valueOf(number);
        }
    }
}
