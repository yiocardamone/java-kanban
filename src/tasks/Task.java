package tasks;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class Task {
    private int id;
    private String name;
    private String description;
    private TaskStatus taskStatus;
    private Instant startTime;
    private int duration; // минуты.
    private Instant endTime;

    protected TaskType taskType;

    // Конструктор необходимый при первоначальном создании объекта задачи.
    public Task(String name, String description) {
        this.name = name;
        this.description = description;
        duration = 0;

        taskStatus = TaskStatus.NEW;
        startTime = Instant.now();
        taskType = TaskType.TASK; // меняется в наследниках.
    }

    // Конструктор используемый при обновлении уже существующей задачи. (24:27 вебинар)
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
        final byte SECONDS_IN_ONE_MINUTE = 60;
        return startTime.plusSeconds(duration * SECONDS_IN_ONE_MINUTE);
    }

    public void setEndTime(Instant endTime) {
        this.endTime = startTime;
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