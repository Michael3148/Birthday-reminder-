package com.example.birthdayreminder;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class BirthdayAdapter extends RecyclerView.Adapter<BirthdayAdapter.ViewHolder> {
    private List<Birthday> birthdayList;

    public BirthdayAdapter(List<Birthday> birthdayList) {
        this.birthdayList = birthdayList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_birthday, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Birthday birthday = birthdayList.get(position);
        holder.name.setText(birthday.getName());
        holder.date.setText(birthday.getDate());
    }

    @Override
    public int getItemCount() {
        return birthdayList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, date;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.textViewName);
            date = itemView.findViewById(R.id.textViewDate);
        }
    }
}