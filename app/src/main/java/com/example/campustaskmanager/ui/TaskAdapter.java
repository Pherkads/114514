package com.example.campustaskmanager.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.campustaskmanager.R;
import com.example.campustaskmanager.model.Task;

import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends BaseAdapter {
    private final Context context;
    private final List<Task> data = new ArrayList<>();

    public TaskAdapter(Context context) {
        this.context = context;
    }

    public void setData(List<Task> tasks) {
        data.clear();
        if (tasks != null) data.addAll(tasks);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() { return data.size(); }

    @Override
    public Task getItem(int position) { return data.get(position); }

    @Override
    public long getItemId(int position) { return data.get(position).getId(); }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Task task = getItem(position);
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14), dp(10), dp(14), dp(10));
        root.setBackgroundResource(R.drawable.bg_card);

        LinearLayout titleRow = new LinearLayout(context);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView title = new TextView(context);
        title.setText(task.getTitle());
        title.setTextColor(Color.parseColor("#202124"));
        title.setTextSize(17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        titleRow.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView status = tag(task.isDone() ? "已完成" : "未完成", task.isDone());
        titleRow.addView(status);
        root.addView(titleRow);

        TextView info = new TextView(context);
        info.setText("课程：" + safe(task.getCourse()) + "    截止：" + safe(task.getDeadline()) + "    优先级：" + safe(task.getPriority()));
        info.setTextSize(13);
        info.setTextColor(Color.parseColor("#5F6368"));
        info.setPadding(0, dp(8), 0, dp(4));
        root.addView(info);

        TextView note = new TextView(context);
        note.setText("备注：" + (safe(task.getNote()).isEmpty() ? "无" : safe(task.getNote())));
        note.setTextSize(13);
        note.setTextColor(Color.parseColor("#6D7482"));
        root.addView(note);

        root.setLayoutParams(new android.widget.AbsListView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return root;
    }

    private TextView tag(String text, boolean done) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(12);
        view.setTextColor(done ? Color.parseColor("#2E7D32") : Color.parseColor("#B26A00"));
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(10), dp(3), dp(10), dp(3));
        view.setBackgroundResource(done ? R.drawable.bg_status_done : R.drawable.bg_status_todo);
        return view;
    }

    private String safe(String value) { return value == null ? "" : value; }
    private int dp(int value) { return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f); }
}
