package com.example.myapplication;

import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EditText editTextTask;
    private Button buttonAdd;
    private RecyclerView recyclerViewTasks;
    private LinearLayout layoutEmpty;
    private ArrayList<TaskItem> taskList;
    private TaskAdapter adapter;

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

        initViews();
        setupRecyclerView();
        setupClickListeners();
    }

    private void initViews() {
        editTextTask = findViewById(R.id.editTextTask);
        buttonAdd = findViewById(R.id.buttonAdd);
        recyclerViewTasks = findViewById(R.id.recyclerViewTasks);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        taskList = new ArrayList<>();
    }

    private void setupRecyclerView() {
        recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter();
        recyclerViewTasks.setAdapter(adapter);
        updateEmptyState();
    }

    private void setupClickListeners() {
        buttonAdd.setOnClickListener(v -> addTask());

        editTextTask.setOnEditorActionListener((v, actionId, event) -> {
            addTask();
            return true;
        });
    }

    private void addTask() {
        String taskText = editTextTask.getText().toString().trim();
        if (!taskText.isEmpty()) {
            TaskItem newTask = new TaskItem(taskText, false);
            taskList.add(0, newTask); // Добавляем в начало
            adapter.notifyItemInserted(0);
            editTextTask.setText("");
            updateEmptyState();
            showToast("Задача добавлена");
        } else {
            showToast("Введите задачу");
        }
    }

    private void removeTask(int position) {
        taskList.remove(position);
        adapter.notifyItemRemoved(position);
        updateEmptyState();
        showToast("Задача удалена");
    }

    private void updateEmptyState() {
        if (taskList.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            recyclerViewTasks.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            recyclerViewTasks.setVisibility(View.VISIBLE);
        }
    }

    private void showEditDialog(int position) {
        TaskItem task = taskList.get(position);

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Редактировать задачу");

        final EditText input = new EditText(this);
        input.setText(task.text);
        builder.setView(input);

        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String newTaskText = input.getText().toString().trim();
            if (!newTaskText.isEmpty()) {
                task.text = newTaskText;
                adapter.notifyItemChanged(position);
                showToast("Задача обновлена");
            }
        });

        builder.setNegativeButton("Отмена", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    // Класс для элемента задачи
    class TaskItem {
        String text;
        boolean isCompleted;

        TaskItem(String text, boolean isCompleted) {
            this.text = text;
            this.isCompleted = isCompleted;
        }
    }

    // Адаптер для RecyclerView
    class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

        class TaskViewHolder extends RecyclerView.ViewHolder {
            TextView textViewTask;
            CheckBox checkBoxTask;
            ImageButton buttonDelete;

            TaskViewHolder(View itemView) {
                super(itemView);
                textViewTask = itemView.findViewById(R.id.textViewTask);
                checkBoxTask = itemView.findViewById(R.id.checkBoxTask);
                buttonDelete = itemView.findViewById(R.id.buttonDelete);
            }
        }

        @Override
        public TaskViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = getLayoutInflater().inflate(R.layout.item_task, parent, false);
            return new TaskViewHolder(view);
        }

        @Override
        public void onBindViewHolder(TaskViewHolder holder, int position) {
            TaskItem task = taskList.get(position);

            holder.textViewTask.setText(task.text);
            holder.checkBoxTask.setChecked(task.isCompleted);

            // Обновляем стиль текста
            if (task.isCompleted) {
                holder.textViewTask.setPaintFlags(holder.textViewTask.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                holder.textViewTask.setAlpha(0.6f);
            } else {
                holder.textViewTask.setPaintFlags(holder.textViewTask.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                holder.textViewTask.setAlpha(1.0f);
            }

            // Обработчик чекбокса
            holder.checkBoxTask.setOnCheckedChangeListener((buttonView, isChecked) -> {
                task.isCompleted = isChecked;
                notifyItemChanged(position);
            });

            // Обработчик удаления
            holder.buttonDelete.setOnClickListener(v -> {
                removeTask(position);
            });

            // Долгое нажатие для редактирования
            holder.itemView.setOnLongClickListener(v -> {
                showEditDialog(position);
                return true;
            });
        }

        @Override
        public int getItemCount() {
            return taskList.size();
        }
    }
}