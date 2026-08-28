package com.example.birthdayreminder;

import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class BirthdayAdapter extends RecyclerView.Adapter<BirthdayAdapter.ViewHolder> {
    private List<Birthday> birthdayList;

    public interface OnBirthdayActionListener {
        void onEdit(Birthday birthday, int position);
        void onDelete(int position);
    }

    private OnBirthdayActionListener actionListener;

    public BirthdayAdapter(List<Birthday> birthdayList, OnBirthdayActionListener actionListener) {
        this.birthdayList = birthdayList;
        this.actionListener = actionListener;
    }

    public void updateList(List<Birthday> newList) {
        this.birthdayList = newList;
        notifyDataSetChanged();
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
        
        String formattedDate = DateUtils.getFormattedDate(birthday.getDate());
        long daysLeft = DateUtils.getDaysUntilBirthday(birthday.getDate());
        
        String daysLeftText = (daysLeft == 0) ? "Today! 🎉" : daysLeft + " days left";
        holder.date.setText(formattedDate + " (" + daysLeftText + ")");

        if (daysLeft <= 10) {
            holder.date.setTextColor(Color.RED);
        } else {
            holder.date.setTextColor(Color.BLACK);
        }

        holder.menuButton.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(v.getContext(), v);
            popup.inflate(R.menu.birthday_item_menu);
            popup.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.action_edit) {
                    if (actionListener != null) {
                        actionListener.onEdit(birthday, position);
                    }
                    return true;
                } else if (itemId == R.id.action_delete) {
                    if (actionListener != null) {
                        actionListener.onDelete(position);
                    }
                    return true;
                }
                return false;
            });
            popup.show();
        });

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), BirthdayDetailActivity.class);
            intent.putExtra("name", birthday.getName());
            intent.putExtra("date", birthday.getDate());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return birthdayList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, date;
        ImageButton menuButton;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.textViewName);
            date = itemView.findViewById(R.id.textViewDate);
            menuButton = itemView.findViewById(R.id.buttonMenu);
        }
    }
}