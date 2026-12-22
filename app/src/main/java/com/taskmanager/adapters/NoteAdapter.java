package com.taskmanager.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.taskmanager.models.Note;
import com.taskmanager.utils.DateFormatter;

import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    private Context context;
    private List<Note> notes;
    private OnNoteListener listener;

    // Theme colors
    private int primaryColor;
    private int secondaryColor;
    private int backgroundColor;

    public interface OnNoteListener {
        void onNoteClick(Note note);
        void onNoteLongClick(Note note);
    }

    public NoteAdapter(Context context, List<Note> notes, OnNoteListener listener,
                       int primaryColor, int secondaryColor, int backgroundColor) {
        this.context = context;
        this.notes = notes;
        this.listener = listener;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        this.backgroundColor = backgroundColor;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(
                getResId("item_note", "layout"), parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = notes.get(position);

        holder.tvNoteText.setText(note.getNoteText());

        // Tag - keep original color generation for variety, but we can apply theme to the style
        if (note.getTag() != null && !note.getTag().isEmpty()) {
            holder.tvTag.setText(note.getTag());
            holder.tvTag.setVisibility(View.VISIBLE);

            try {
                // Use original tag color for visual variety
                com.taskmanager.utils.UiUtils.pill(holder.tvTag, Color.parseColor(note.getTagColor()));
            } catch (Exception e) {
                // Fallback to theme secondary color if parsing fails
                com.taskmanager.utils.UiUtils.pill(holder.tvTag, secondaryColor);
            }
        } else {
            holder.tvTag.setVisibility(View.GONE);
        }

        // Date - apply theme color for consistency
        holder.tvDate.setText(DateFormatter.getRelativeTime(holder.itemView.getContext(), note.getCreatedAt()));
        holder.tvDate.setTextColor(0xFF6B7280);

        // Apply theme to card background
        int paper;
        try {
            paper = com.taskmanager.utils.UiUtils.lighten(Color.parseColor(note.getTagColor()), 0.86f);
        } catch (Exception e) {
            paper = 0xFFFEF3C7;
        }
        holder.cardView.setCardBackgroundColor(paper);
        // A slight tilt, alternating, makes the grid read like notes pinned to a board
        holder.cardView.setRotation(position % 3 == 0 ? -1.2f : position % 3 == 1 ? 0.9f : -0.4f);

        // Apply subtle theme color to card elevation
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            holder.cardView.setCardElevation(com.taskmanager.utils.UiUtils.dp(holder.cardView, 2));
        }

        // Click listeners
        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onNoteClick(note);
            }
        });

        holder.cardView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onNoteLongClick(note);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    public void updateNotes(List<Note> newNotes) {
        this.notes = newNotes;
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

    private int adjustColorAlpha(int color, float factor) {
        int alpha = Math.round(Color.alpha(color) * factor);
        int red = Color.red(color);
        int green = Color.green(color);
        int blue = Color.blue(color);
        return Color.argb(alpha, red, green, blue);
    }

    private int getResId(String name, String type) {
        return context.getResources().getIdentifier(name, type, context.getPackageName());
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvNoteText, tvTag, tvDate;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(getResId(itemView.getContext(), "card_note", "id"));
            tvNoteText = itemView.findViewById(getResId(itemView.getContext(), "tv_note_text", "id"));
            tvTag = itemView.findViewById(getResId(itemView.getContext(), "tv_tag", "id"));
            tvDate = itemView.findViewById(getResId(itemView.getContext(), "tv_date", "id"));
        }

        private static int getResId(Context context, String name, String type) {
            return context.getResources().getIdentifier(name, type, context.getPackageName());
        }
    }
}