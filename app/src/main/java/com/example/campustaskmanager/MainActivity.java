package com.example.campustaskmanager;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.campustaskmanager.model.Task;
import com.example.campustaskmanager.repository.TaskRepository;
import com.example.campustaskmanager.ui.TaskAdapter;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private TaskRepository repository;
    private TaskAdapter adapter;
    private TextView statText;
    private EditText titleInput;
    private EditText courseInput;
    private EditText deadlineInput;
    private EditText noteInput;
    private EditText searchInput;
    private Spinner prioritySpinner;
    private Spinner filterSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        repository = new TaskRepository(this);
        repository.initSampleDataIfEmpty();
        buildPage();
        loadTasks();
    }

    // 构建主页面：顶部统计区、任务输入区、查询筛选区和任务列表区。
    private void buildPage() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(Color.parseColor("#F5F7FB"));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(20), dp(22), dp(20), dp(20));
        header.setBackgroundResource(R.drawable.bg_header);
        TextView title = new TextView(this);
        title.setText("校园任务管家");
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.WHITE);
        header.addView(title);
        statText = new TextView(this);
        statText.setTextSize(14);
        statText.setTextColor(Color.parseColor("#EAF0FF"));
        statText.setPadding(0, dp(8), 0, 0);
        header.addView(statText);
        page.addView(header, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(110)));

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(14), dp(16), dp(12));
        scroll.addView(content);

        TextView formTitle = sectionTitle("添加学习任务");
        content.addView(formTitle);
        titleInput = input("任务标题，例如：完成实验报告", 1);
        courseInput = input("课程名称，例如：移动终端程序设计", 1);
        deadlineInput = input("截止日期，例如：2026-06-25", 1);
        noteInput = input("备注说明，可为空", 2);
        prioritySpinner = spinner(new String[]{"高", "中", "低"});
        content.addView(titleInput);
        content.addView(courseInput);
        content.addView(deadlineInput);
        content.addView(prioritySpinner);
        content.addView(noteInput);

        Button addBtn = button("保存任务");
        addBtn.setOnClickListener(v -> addTask());
        content.addView(addBtn);

        TextView listTitle = sectionTitle("任务列表");
        content.addView(listTitle);
        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchInput = input("搜索标题/课程/备注", 1);
        filterSpinner = spinner(new String[]{"全部", "未完成", "已完成"});
        searchRow.addView(searchInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 2));
        searchRow.addView(filterSpinner, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        content.addView(searchRow);

        Button queryBtn = button("查询/刷新");
        queryBtn.setOnClickListener(v -> loadTasks());
        content.addView(queryBtn);

        ListView listView = new ListView(this);
        listView.setDividerHeight(dp(8));
        listView.setCacheColorHint(Color.TRANSPARENT);
        listView.setPadding(0, dp(4), 0, dp(12));
        adapter = new TaskAdapter(this);
        listView.setAdapter(adapter);
        listView.setOnItemClickListener(this::onTaskClicked);
        content.addView(listView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(430)));

        page.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(page);
    }

    // 新增任务：校验标题后调用本地后端 Repository 写入 SQLite。
    private void addTask() {
        String title = titleInput.getText().toString().trim();
        if (TextUtils.isEmpty(title)) {
            Toast.makeText(this, "请填写任务标题", Toast.LENGTH_SHORT).show();
            return;
        }
        String course = courseInput.getText().toString().trim();
        String deadline = deadlineInput.getText().toString().trim();
        String note = noteInput.getText().toString().trim();
        String priority = String.valueOf(prioritySpinner.getSelectedItem());
        repository.addTask(title, course, deadline, priority, note);
        titleInput.setText("");
        courseInput.setText("");
        deadlineInput.setText(today());
        noteInput.setText("");
        loadTasks();
        Toast.makeText(this, "任务已保存到 SQLite 数据库", Toast.LENGTH_SHORT).show();
    }

    // 刷新列表：根据筛选条件和关键字查询数据库，并同步更新统计栏。
    private void loadTasks() {
        String filter = String.valueOf(filterSpinner == null ? "全部" : filterSpinner.getSelectedItem());
        String keyword = searchInput == null ? "" : searchInput.getText().toString().trim();
        adapter.setData(repository.loadTasks(filter, keyword));
        statText.setText("共 " + repository.countAll() + " 项 | 未完成 " + repository.countTodo()
                + " 项 | 已完成 " + repository.countDone() + " 项");
    }

    // 点击任务卡片后弹出操作菜单，支持状态切换、编辑和删除。
    private void onTaskClicked(AdapterView<?> parent, View view, int position, long id) {
        Task task = adapter.getItem(position);
        String toggle = task.isDone() ? "标记为未完成" : "标记为已完成";
        new AlertDialog.Builder(this)
                .setTitle(task.getTitle())
                .setItems(new String[]{toggle, "编辑任务", "删除任务"}, (dialog, which) -> {
                    if (which == 0) {
                        repository.switchStatus(task);
                        loadTasks();
                    } else if (which == 1) {
                        showEditDialog(task);
                    } else {
                        confirmDelete(task);
                    }
                })
                .show();
    }

    // 编辑任务弹窗：复用输入控件，保存后更新对应数据库记录。
    private void showEditDialog(Task task) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(8), dp(16), 0);
        EditText title = input("任务标题", 1);
        title.setText(task.getTitle());
        EditText course = input("课程名称", 1);
        course.setText(task.getCourse());
        EditText deadline = input("截止日期", 1);
        deadline.setText(task.getDeadline());
        Spinner priority = spinner(new String[]{"高", "中", "低"});
        priority.setSelection(priorityIndex(task.getPriority()));
        EditText note = input("备注说明", 2);
        note.setText(task.getNote());
        box.addView(title);
        box.addView(course);
        box.addView(deadline);
        box.addView(priority);
        box.addView(note);

        new AlertDialog.Builder(this)
                .setTitle("编辑任务")
                .setView(box)
                .setPositiveButton("保存", (dialog, which) -> {
                    if (TextUtils.isEmpty(title.getText().toString().trim())) {
                        Toast.makeText(this, "标题不能为空", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    task.setTitle(title.getText().toString().trim());
                    task.setCourse(course.getText().toString().trim());
                    task.setDeadline(deadline.getText().toString().trim());
                    task.setPriority(String.valueOf(priority.getSelectedItem()));
                    task.setNote(note.getText().toString().trim());
                    repository.saveTask(task);
                    loadTasks();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void confirmDelete(Task task) {
        new AlertDialog.Builder(this)
                .setTitle("确认删除")
                .setMessage("删除后数据库中的该条任务记录将被移除，确定删除吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    repository.removeTask(task.getId());
                    loadTasks();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private TextView sectionTitle(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(18);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setTextColor(Color.parseColor("#1F2D3D"));
        view.setPadding(0, dp(10), 0, dp(8));
        return view;
    }

    private EditText input(String hint, int lines) {
        EditText editText = new EditText(this);
        editText.setHint(hint);
        editText.setTextSize(14);
        editText.setSingleLine(lines == 1);
        editText.setMinLines(lines);
        editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        editText.setBackgroundResource(R.drawable.bg_input);
        editText.setPadding(dp(10), dp(8), dp(10), dp(8));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(4), 0, dp(6));
        editText.setLayoutParams(params);
        return editText;
    }

    private Spinner spinner(String[] values) {
        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, values);
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(arrayAdapter);
        spinner.setBackgroundResource(R.drawable.bg_input);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(4), dp(6), dp(6));
        spinner.setLayoutParams(params);
        return spinner;
    }

    private Button button(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(Color.WHITE);
        button.setTextSize(15);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setBackgroundResource(R.drawable.bg_button);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(8), 0, dp(8));
        button.setLayoutParams(params);
        return button;
    }

    private int priorityIndex(String value) {
        if ("中".equals(value)) return 1;
        if ("低".equals(value)) return 2;
        return 0;
    }

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(new Date());
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
