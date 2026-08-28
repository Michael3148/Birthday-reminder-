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

import java.util.Calendar;

public class AddBirthdayBottomSheet extends BottomSheetDialogFragment {

    private String editName;
    private String editDate;

    public interface OnBirthdaySavedListener {
        void onBirthdaySaved(String name, String date);
    }

    private OnBirthdaySavedListener listener;

    public static AddBirthdayBottomSheet newInstance(String name, String date) {
        AddBirthdayBottomSheet fragment = new AddBirthdayBottomSheet();
        Bundle args = new Bundle();
        args.putString("edit_name", name);
        args.putString("edit_date", date);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            editName = getArguments().getString("edit_name");
            editDate = getArguments().getString("edit_date");
        }
    }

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

        if (editName != null) nameEdit.setText(editName);
        if (editDate != null) dateEdit.setText(editDate);

        dateEdit.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(getContext(),
                    (view1, year, month, dayOfMonth) -> {
                        dateEdit.setText(dayOfMonth + "/" + (month + 1) + "/" + year);
                    }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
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