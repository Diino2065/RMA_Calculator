package com.example.calculator;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText display;
    private String currentNumber ="";
    private String pendingOperator= null; // operator koji je unesen ali jos nije izvrsen
    private Double firstOperand = null; // prvi operand koji se koristi u operaciji
    private boolean justEvaluated =false; // tek kalkulisani rezultat  da se sljedece broj unese kao novi broj a ne da se nastavi sa trenutnim rezultatom

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        display= findViewById(R.id.display);
        display.setText("0"); // ma da ima i hint ali nek se vidi da je display tu

        setupNumberButtons();
        setupOperatorButtons();
        setupActionButtons();
    }


    private void setupNumberButtons() {

        int[] numberButtonIds = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9}; // id-evi dugmadi za brojeve
        for (int id : numberButtonIds) {
            Button button = findViewById(id);
            button.setOnClickListener(v -> appendDigit(button.getText().toString()));
        }
        Button dot = findViewById(R.id.btnDot);
        dot.setOnClickListener(v -> appendDot());

    }// mtd

    private void setupOperatorButtons(){

        findViewById(R.id.btnAdd).setOnClickListener(v -> setOperator("+"));
        findViewById(R.id.btnSub).setOnClickListener(v -> setOperator("-"));
        findViewById(R.id.btnMul).setOnClickListener(v -> setOperator("*"));
        findViewById(R.id.btnDiv).setOnClickListener(v -> setOperator("/"));

    }
    private void setupActionButtons() {
        findViewById(R.id.btnC).setOnClickListener(v -> clearAll());
        findViewById(R.id.btnEq).setOnClickListener(v -> evaluate());
    }

    private void appendDigit(String digit) {
        if (justEvaluated && pendingOperator == null) {
            currentNumber = "";
            justEvaluated = false;
        }

        if ("0".equals(currentNumber)) {
            currentNumber = digit;
        } else {
            currentNumber += digit;
        }

        display.setText(currentNumber);
    }
    private void appendDot() {
        if (justEvaluated && pendingOperator == null) {
            currentNumber = "";
            justEvaluated = false;
        }

        if (currentNumber.isEmpty()) {
            currentNumber = "0.";
        } else if (!currentNumber.contains(".")) {
            currentNumber += ".";
        }

        display.setText(currentNumber);
    }

    private void setOperator(String operator) {
        if (!currentNumber.isEmpty()) {
            double value = Double.parseDouble(currentNumber);

            if (firstOperand == null) {
                firstOperand = value;
            } else if (pendingOperator != null) {
                firstOperand = performOperation(firstOperand, value, pendingOperator);
            }
            currentNumber = "";
        } else if (firstOperand == null) {
            firstOperand = 0.0;
        }

        pendingOperator = operator;
        justEvaluated = false;
        display.setText(formatNumber(firstOperand) + " " + pendingOperator);
    }

    private void evaluate() {
        if (firstOperand == null || pendingOperator == null || currentNumber.isEmpty()) {
            return;
        }

        double secondOperand = Double.parseDouble(currentNumber);

        if ("/".equals(pendingOperator) && secondOperand == 0.0) {
            display.setText("Error");
            clearStateAfterError();
            return;
        }

        double result = performOperation(firstOperand, secondOperand, pendingOperator);
        String formatted = formatNumber(result);

        display.setText(formatted);
        currentNumber = formatted;
        firstOperand = null;
        pendingOperator = null;
        justEvaluated = true;
    }

    private double performOperation(double first, double second, String operator) {
        switch (operator) {
            case "+":
                return first + second;
            case "-":
                return first - second;
            case "*":
                return first * second;
            case "/":
                return first / second;
            default:
                return second;
        }
    }

    private void clearAll() {
        currentNumber = "";
        firstOperand = null;
        pendingOperator = null;
        justEvaluated = false;
        display.setText("0");
    }

    private void clearStateAfterError() {
        currentNumber = "";
        firstOperand = null;
        pendingOperator = null;
        justEvaluated = false;
    }

    private String formatNumber(double value) {
        DecimalFormat format = new DecimalFormat("0.##########"); // decimal format je ne mote %.2f
        return format.format(value);
    }


}