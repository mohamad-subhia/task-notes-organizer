package com.taskmanager.adapters;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.taskmanager.models.Task;
import com.taskmanager.utils.DateFormatter;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private Context context;
    private List<Task> tasks;
    private OnTaskListener listener;

    // Theme colors
    private int primaryColor;
    private int secondaryColor;
    private int backgroundColor;

    public interface OnTaskListener {
        void onTaskClick(Task task);
        void onTaskLongClick(Task task);
        void onTaskChecked(Task task, boolean isChecked);
    }

    public TaskAdapter(Context context, List<Task> tasks, OnTaskListener listener,
                       int primaryColor, int secondaryColor, int backgroundColor) {
        this.context = context;
        this.tasks = tasks;
        this.listener = listener;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        this.backgroundColor = backgroundColor;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(
                getResId("item_task", "layout"), parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = tasks.get(position);

        holder.tvTitle.setText(task.getTitle());
        holder.tvDescription.setText(task.getDescription() != null ?
                task.getDescription() : "");
        holder.tvDescription.setVisibility(task.getDescription() != null &&
                !task.getDescription().isEmpty() ? View.VISIBLE : View.GONE);

        // Priority badge - keep original colors for semantic meaning
        holder.tvPriority.setText(task.getPriorityText(holder.itemView.getContext()));
        com.taskmanager.utils.UiUtils.pill(holder.tvPriority, task.getPriorityColor());
        View strip = holder.itemView.findViewById(holder.itemView.getResources().getIdentifier("v_priority", "id", holder.itemView.getContext().getPackageName()));
        if (strip != null) {
            com.taskmanager.utils.UiUtils.rounded(strip, task.isDone() ? 0xFFCBD5E1 : task.getPriorityColor(), 2);
        }

        // Due date
        if (task.getDueDate() != null && !task.getDueDate().isEmpty()) {
            holder.tvDueDate.setText(DateFormatter.formatDateTime(task.getDueDate()));
            holder.tvDueDate.setVisibility(View.VISIBLE);

            if (task.isOverdue() && !task.isDone()) {
                holder.tvDueDate.setTextColor(0xFFDC2626); // Red for overdue
            } else {
                holder.tvDueDate.setTextColor(0xFF6B7280); // Gray for normal
            }
        } else {
            holder.tvDueDate.setVisibility(View.GONE);
        }

        // Checkbox - apply theme color
        holder.checkBox.setChecked(task.isDone());
        holder.checkBox.setOnCheckedChangeListener(null);

        // Apply theme color to checkbox
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            // Round checkbox drawable carries its own colours
        }

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) {
                listener.onTaskChecked(task, isChecked);
            }
        });

        // Strike through if completed
        if (task.isDone()) {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTitle.setAlpha(0.6f);
            holder.tvDescription.setPaintFlags(holder.tvDescription.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvDescription.setAlpha(0.6f);
        } else {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.tvTitle.setAlpha(1.0f);
            holder.tvDescription.setPaintFlags(holder.tvDescription.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.tvDescription.setAlpha(1.0f);
        }

        // Apply theme color to card background with subtle tint
        holder.cardView.setCardBackgroundColor(0xFFFFFFFF); // Keep cards white for readability

        // Apply subtle theme color to card border/elevation
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            holder.cardView.setCardElevation(0f);
        }

        // Click listeners
        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTaskClick(task);
            }
        });

        holder.cardView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onTaskLongClick(task);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    public void updateTasks(List<Task> newTasks) {
        this.tasks = newTasks;
        notifyDataSetChanged();
    }

    /**
     * Update theme colors dynamically when theme changes
     */
    public void updateThemeColors(int primaryColor, int secondaryColor, int backgroundColor) {
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        this.backgroundColor = backgroundColor;
        notifyDataSetChanged(); // Refresh all items with new colors
    }

    private int getResId(String name, String type) {
        return context.getResources().getIdentifier(name, type, context.getPackageName());
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        CheckBox checkBox;
        TextView tvTitle, tvDescription, tvPriority, tvDueDate;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(getResId(itemView.getContext(), "card_task", "id"));
            checkBox = itemView.findViewById(getResId(itemView.getContext(), "checkbox", "id"));
            tvTitle = itemView.findViewById(getResId(itemView.getContext(), "tv_title", "id"));
            tvDescription = itemView.findViewById(getResId(itemView.getContext(), "tv_description", "id"));
            tvPriority = itemView.findViewById(getResId(itemView.getContext(), "tv_priority", "id"));
            tvDueDate = itemView.findViewById(getResId(itemView.getContext(), "tv_due_date", "id"));
        }

        private static int getResId(Context context, String name, String type) {
            return context.getResources().getIdentifier(name, type, context.getPackageName());
        }
    }
}