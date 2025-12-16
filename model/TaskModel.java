package model;

import java.time.LocalDateTime;

public class TaskModel {
    private int taskId;
    private String title;
    private String description;
    private LocalDateTime dueTime;
    private int deskId;         // main assigned desk
    private Integer helperDeskId; // optional helper
    private boolean status;
    private LocalDateTime createdAt;

    public TaskModel() {
        this.createdAt = LocalDateTime.now();
    }

    public TaskModel(int taskId, String title, String description, LocalDateTime dueTime, int deskId, boolean status) {
        this.taskId = taskId;
        this.title = title;
        this.description = description;
        this.dueTime = dueTime;
        this.deskId = deskId;
        this.createdAt = LocalDateTime.now();
        this.helperDeskId = null;
        this.status= status;
    }

    public boolean isStatus(){
        return status;
    }

    public void setStatus(boolean status){
        this.status = status;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDueTime() {
        return dueTime;
    }

    public void setDueTime(LocalDateTime dueTime) {
        this.dueTime = dueTime;
    }

    public int getDeskId() {
        return deskId;
    }

    public void setDeskId(int deskId) {
        this.deskId = deskId;
    }

    public Integer getHelperDeskId() {
        return helperDeskId;
    }

    public void setHelperDeskId(Integer helperDeskId) {
        this.helperDeskId = helperDeskId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "TaskModel{" +
                "taskId=" + taskId +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", dueTime=" + dueTime +
                ", deskId=" + deskId +
                ", helperDeskId=" + helperDeskId +
                ", createdAt=" + createdAt +
                '}';
    }
}
