package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EditText editTextTask;
    private Button buttonAdd;
    private ListView listViewTasks;
    private ArrayList<String> taskList;
    private BaseAdapter adapter;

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
        setupListView();
        setupClickListeners();
    }

    private void initViews() {
        editTextTask = findViewById(R.id.editTextTask);
        buttonAdd = findViewById(R.id.buttonAdd);
        listViewTasks = findViewById(R.id.listViewTasks);
        taskList = new ArrayList<>();
    }

    private void setupListView() {
        adapter = new BaseAdapter() {
            @Override
            public int getCount() {
                return taskList.size();
            }

            @Override
            public Object getItem(int position) {
                return taskList.get(position);
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = convertView;
                ViewHolder holder;

                if (view == null) {
                    view = getLayoutInflater().inflate(R.layout.list_item_task, parent, false);
                    holder = new ViewHolder();
                    holder.textViewTask = view.findViewById(R.id.textViewTask);
                    holder.checkBoxTask = view.findViewById(R.id.checkBoxTask);
                    holder.buttonDelete = view.findViewById(R.id.buttonDelete);
                    view.setTag(holder);
                } else {
                    holder = (ViewHolder) view.getTag();
                }

                String task = taskList.get(position);
                holder.textViewTask.setText(task);

                // Сбрасываем состояние
                holder.checkBoxTask.setOnCheckedChangeListener(null);
                holder.checkBoxTask.setChecked(false);
                holder.textViewTask.setPaintFlags(holder.textViewTask.getPaintFlags() & ~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);

                // Обработчик для чекбокса
                holder.checkBoxTask.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (isChecked) {
                        holder.textViewTask.setPaintFlags(holder.textViewTask.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
                    } else {
                        holder.textViewTask.setPaintFlags(holder.textViewTask.getPaintFlags() & ~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
                    }
                });

                // Обработчик для кнопки удаления
                holder.buttonDelete.setOnClickListener(v -> {
                    taskList.remove(position);
                    notifyDataSetChanged();
                    showToast("Задача удалена");
                });

                return view;
            }

            class ViewHolder {
                TextView textViewTask;
                CheckBox checkBoxTask;
                ImageButton buttonDelete;
            }
        };

        listViewTasks.setAdapter(adapter);

        listViewTasks.setOnItemLongClickListener((parent, view, position, id) -> {
            showEditDialog(position);
            return true;
        });
    }

    private void setupClickListeners() {
        buttonAdd.setOnClickListener(v -> addTask());

        editTextTask.setOnEditorActionListener((v, actionId, event) -> {
            addTask();
            return true;
        });
    }

    private void addTask() {
        String task = editTextTask.getText().toString().trim();
        if (!task.isEmpty()) {
            taskList.add(task);
            adapter.notifyDataSetChanged();
            editTextTask.setText("");
            showToast("Задача добавлена");
        } else {
            showToast("Введите задачу");
        }
    }

    private void showEditDialog(int position) {
        String currentTask = taskList.get(position);

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Редактировать задачу");

        final EditText input = new EditText(this);
        input.setText(currentTask);
        builder.setView(input);

        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String newTask = input.getText().toString().trim();
            if (!newTask.isEmpty()) {
                taskList.set(position, newTask);
                adapter.notifyDataSetChanged();
                showToast("Задача обновлена");
            }
        });

        builder.setNegativeButton("Отмена", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}