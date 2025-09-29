package com.example.project30; // <- change to your package

import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import java.math.BigInteger;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText inputEditText;
    private Spinner baseSpinner;
    private Button clearButton;
    private TextView tvBin, tvDec, tvOct, tvHex;

    // mapping spinner positions -> base
    private final int[] bases = {2, 10, 8, 16};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputEditText = findViewById(R.id.inputNumber);
        baseSpinner = findViewById(R.id.spinnerBase);
        clearButton = findViewById(R.id.btnClear);
        tvBin = findViewById(R.id.tvBinaryVal);
        tvDec = findViewById(R.id.tvDecimalVal);
        tvOct = findViewById(R.id.tvOctalVal);
        tvHex = findViewById(R.id.tvHexVal);

        String[] options = {"Binary (BIN)", "Decimal (DEC)", "Octal (OCT)", "Hexadecimal (HEX)"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        baseSpinner.setAdapter(adapter);
        baseSpinner.setSelection(1); // default = Decimal

        // when spinner changes, update hint/input filter and recalc
        baseSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                int base = bases[position];
                updateHint(base);
                inputEditText.setFilters(new InputFilter[]{ new BaseInputFilter(base) });
                convert(); // recalc with new base
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });

        // live conversion while typing
        inputEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) { convert(); }
        });

        clearButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                inputEditText.setText("");
                tvBin.setText("-");
                tvDec.setText("-");
                tvOct.setText("-");
                tvHex.setText("-");
                inputEditText.setError(null);
            }
        });
    }

    private void updateHint(int base) {
        switch (base) {
            case 2: inputEditText.setHint("Enter binary number.."); break;
            case 8: inputEditText.setHint("Enter octal number.."); break;
            case 10: inputEditText.setHint("Enter decimal number.."); break;
            case 16: inputEditText.setHint("Enter hexadecimal number.."); break;
            default: inputEditText.setHint("Enter number..");
        }
    }

    private void convert() {
        String s = inputEditText.getText() == null ? "" : inputEditText.getText().toString().trim();
        if (s.isEmpty()) {
            tvBin.setText("-");
            tvDec.setText("-");
            tvOct.setText("-");
            tvHex.setText("-");
            inputEditText.setError(null);
            return;
        }

        int position = baseSpinner.getSelectedItemPosition();
        int base = bases[position];

        try {
            // BigInteger handles large integers and negative sign
            BigInteger value = new BigInteger(s, base);

            tvBin.setText(value.toString(2));
            tvDec.setText(value.toString(10));
            tvOct.setText(value.toString(8));
            tvHex.setText(value.toString(16).toUpperCase());

            inputEditText.setError(null);
        } catch (NumberFormatException e) {
            tvBin.setText("-");
            tvDec.setText("-");
            tvOct.setText("-");
            tvHex.setText("-");
            inputEditText.setError("Invalid number for base " + base);
        }
    }

    // InputFilter that only allows characters valid for a given base (plus optional leading '-')
    private static class BaseInputFilter implements InputFilter {
        private final String allowed;
        private final int base;

        BaseInputFilter(int base) {
            this.base = base;
            switch (base) {
                case 2: allowed = "01-"; break;
                case 8: allowed = "01234567-"; break;
                case 10: allowed = "0123456789-"; break;
                case 16: allowed = "0123456789ABCDEFabcdef-"; break;
                default: allowed = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz-";
            }
        }

        @Override
        public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
            for (int i = start; i < end; i++) {
                char c = source.charAt(i);

                // Allow single leading '-' only
                if (c == '-') {
                    if (dstart != 0 || dest.toString().contains("-")) {
                        return "";
                    } else {
                        continue;
                    }
                }

                if (allowed.indexOf(c) == -1) {
                    return "";
                }
            }
            return null; // accept original
        }
    }
}
