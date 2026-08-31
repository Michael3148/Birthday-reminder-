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
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointBackward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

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
            // Constraints to prevent picking future dates
            CalendarConstraints constraints = new CalendarConstraints.Builder()
                    .setValidator(DateValidatorPointBackward.now())
                    .build();

            MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText("Select Birthday")
                    .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                    .setCalendarConstraints(constraints)
                    .build();

            datePicker.addOnPositiveButtonClickListener(selection -> {
                Calendar calendar = Calendar.getInstance();
                calendar.setTimeInMillis(selection);
                
                // Add one day offset if needed (MaterialDatePicker sometimes has UTC offset issues)
                // But for simple birthdays, we just format the selected date
                SimpleDateFormat sdf = new SimpleDateFormat("d/M/yyyy", Locale.US);
                dateEdit.setText(sdf.format(new Date(selection)));
            });

            // Prevent closing by clicking outside
            datePicker.setCancelable(false);
            
            datePicker.show(getParentFragmentManager(), "DATE_PICKER");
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