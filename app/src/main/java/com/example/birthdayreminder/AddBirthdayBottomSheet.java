package com.example.birthdayreminder;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.textfield.TextInputEditText;

public class AddBirthdayBottomSheet extends BottomSheetDialogFragment {

    public interface OnBirthdaySavedListener {
        void onBirthdaySaved(String name, String date);
    }

    private OnBirthdaySavedListener listener;

    public void setOnBirthdaySavedListener(OnBirthdaySavedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottom_sheet_add_birthday, container, false);

        TextInputEditText nameEdit = view.findViewById(R.id.nameEditText);
        TextInputEditText dateEdit = view.findViewById(R.id.dateEditText);
        Button saveBtn = view.findViewById(R.id.saveButton);

        dateEdit.setOnClickListener(v -> {
            android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(getContext(),
                    (view1, year, month, dayOfMonth) -> {
                        dateEdit.setText(dayOfMonth + "/" + (month + 1) + "/" + year);
                    }, 2026, 7, 25);
            datePickerDialog.show();
        });

        saveBtn.setOnClickListener(v -> {
            String name = nameEdit.getText().toString();
            String date = dateEdit.getText().toString();
            if (!name.isEmpty() && !date.isEmpty()) {
                if (listener != null) {
                    listener.onBirthdaySaved(name, date);
                }
                Toast.makeText(getContext(), "Birthday for " + name + " saved!", Toast.LENGTH_SHORT).show();
                dismiss();
            } else {
                if (name.isEmpty()) nameEdit.setError("Name is required");
                if (date.isEmpty()) dateEdit.setError("Date is required");
            }
        });

        return view;
    }
}