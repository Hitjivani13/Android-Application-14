package com.example.project.adapter;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.project.R;
import com.example.project.data.StudentEntity;

import java.util.List;

public class StudentAdapter extends ListAdapter<StudentEntity, StudentAdapter.StudentViewHolder> {

    public interface OnStudentClickListener {
        void onStudentClick(StudentEntity student);
    }

    public interface OnStudentDeleteListener {
        void onStudentDelete(StudentEntity student);
    }

    public interface OnDownloadClickListener {
        void onDownloadClick(StudentEntity student);
    }

    private OnStudentClickListener clickListener;
    private OnStudentDeleteListener deleteListener;
    private OnDownloadClickListener downloadListener;

    private static final DiffUtil.ItemCallback<StudentEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<StudentEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull StudentEntity oldItem, @NonNull StudentEntity newItem) {
                    return oldItem.id == newItem.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull StudentEntity oldItem, @NonNull StudentEntity newItem) {
                    return oldItem.name.equals(newItem.name) &&
                            oldItem.rollNumber.equals(newItem.rollNumber) &&
                            oldItem.course.equals(newItem.course);
                }
            };

    public StudentAdapter() {
        super(DIFF_CALLBACK);
    }

    public void setOnStudentClickListener(OnStudentClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnStudentDeleteListener(OnStudentDeleteListener listener) {
        this.deleteListener = listener;
    }

    public void setOnDownloadClickListener(OnDownloadClickListener listener) {
        this.downloadListener = listener;
    }

    public StudentEntity getStudentAt(int position) {
        return getItem(position);
    }

    // Call this on the RecyclerView to enable swipe-to-delete
    public ItemTouchHelper createSwipeHelper() {
        return new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                StudentEntity student = getItem(position);
                if (deleteListener != null) {
                    deleteListener.onStudentDelete(student);
                }
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView,
                                    @NonNull RecyclerView.ViewHolder viewHolder,
                                    float dX, float dY, int actionState, boolean isCurrentlyActive) {
                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE) {
                    View itemView = viewHolder.itemView;
                    Paint paint = new Paint();
                    paint.setColor(0xFFE53935); // Red background
                    RectF background = new RectF(
                            itemView.getRight() + dX,
                            itemView.getTop() + 8,
                            itemView.getRight(),
                            itemView.getBottom() - 8
                    );
                    c.drawRoundRect(background, 16, 16, paint);
                }
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }
        });
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        StudentEntity student = getItem(position);
        holder.bind(student);
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) clickListener.onStudentClick(student);
        });
        if (holder.tvFileName != null) {
            holder.tvFileName.setOnClickListener(v -> {
                if (downloadListener != null) downloadListener.onDownloadClick(student);
            });
        }
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvAvatar;
        private final TextView tvName;
        private final TextView tvRollNumber;
        private final TextView tvCourse;
        private final TextView tvPhone;
        private final TextView tvFileName;

        StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAvatar = itemView.findViewById(R.id.tv_avatar);
            tvName = itemView.findViewById(R.id.tv_name);
            tvRollNumber = itemView.findViewById(R.id.tv_roll_number);
            tvCourse = itemView.findViewById(R.id.tv_course);
            tvPhone = itemView.findViewById(R.id.tv_phone);
            tvFileName = itemView.findViewById(R.id.tv_file_name);
        }

        void bind(StudentEntity student) {
            tvName.setText(student.name);
            tvRollNumber.setText("Roll: " + student.rollNumber);
            tvCourse.setText(student.course);
            tvPhone.setText(student.phone);

            if (tvFileName != null) {
                if (student.fileName != null && !student.fileName.isEmpty()) {
                    tvFileName.setText(student.fileName);
                    tvFileName.setVisibility(View.VISIBLE);
                } else {
                    tvFileName.setVisibility(View.GONE);
                }
            }
            // Set avatar initials
            if (student.name != null && !student.name.isEmpty()) {
                String initials = String.valueOf(student.name.charAt(0)).toUpperCase();
                if (student.name.contains(" ")) {
                    String[] parts = student.name.split(" ");
                    if (parts.length > 1 && !parts[1].isEmpty()) {
                        initials += String.valueOf(parts[1].charAt(0)).toUpperCase();
                    }
                }
                tvAvatar.setText(initials);
            } else {
                tvAvatar.setText("?");
            }
        }
    }
}
