package tasks;

import java.util.Objects;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class Task {
    private int id;
    private String name;
    private String description;
    private TaskStatus taskStatus;

    private Instant startTime;
    private int duration;
    private Instant endTime;

    protected TaskType taskType;

    public Task(String name, String description) {
        this.name = name;
        this.description = description;

        taskStatus = TaskStatus.NEW;
        startTime = Instant.now();
        duration = 0;
        this.endTime = startTime.plus(duration, ChronoUnit.MINUTES);

        taskType = TaskType.TASK;
    }

    public Task(int id, String name, String description, TaskStatus taskStatus, Instant startTime, int duration) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.taskStatus = taskStatus;
        this.startTime = startTime;
        this.duration = duration;
        this.endTime = startTime.plus(duration, ChronoUnit.MINUTES);

        taskType = TaskType.TASK;
    }

    public Task(Task task) {
        this.id = task.id;
        this.name = task.name;
        this.description = task.description;
        this.taskStatus = task.taskStatus;
        this.startTime = task.startTime;
        this.duration = task.duration;
        this.endTime = task.getEndTime();
        taskType = TaskType.TASK;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public TaskStatus getStatus() {
        return taskStatus;
    }

    public void setStatus(TaskStatus taskStatus) {
        this.taskStatus = taskStatus;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        byte secondsInOneMinute = 60;
        return startTime.plusSeconds(duration * secondsInOneMinute);
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Task task = (Task) o;
        return Objects.equals(name, task.name) &&
                Objects.equals(description, task.description) &&
                taskStatus == task.taskStatus &&
                taskType == task.taskType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, description, taskStatus, taskType);
    }

    @Override
    public String toString() {
        return id + ","
                + taskType + ","
                + name + ","
                + taskStatus + ","
                + description + ","
                + getStartTime() + ","
                + duration + ","
                + getEndTime();
    }
}