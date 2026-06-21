package com.example.campustaskmanager.model;

public class Task {
    private long id;
    private String title;
    private String course;
    private String deadline;
    private String priority;
    private int status;
    private String note;
    private long createdAt;

    public Task() { }

    public Task(String title, String course, String deadline, String priority, int status, String note) {
        this.title = title;
        this.course = course;
        this.deadline = deadline;
        this.priority = priority;
        this.status = status;
        this.note = note;
        this.createdAt = System.currentTimeMillis();
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public boolean isDone() { return status == 1; }
}
