package tasks;

import java.time.Instant;
import java.util.Objects;

public class Subtask extends Task {

    private final int epicId;

    public Subtask(String name, String description, int epicId) {
        super(name, description);
        taskType = TaskType.SUBTASK;
        this.epicId = epicId;
    }

    public Subtask(int id, String name, String description, TaskStatus taskStatus, int epicId, Instant startTime, int duration) {
        super(id, name, description, taskStatus, startTime, duration);
        taskType = TaskType.SUBTASK;
        this.epicId = epicId;
    }

    public Subtask(Task subtask, int epicId) {
        super(subtask);
        taskType = TaskType.SUBTASK;

        this.epicId = epicId;
    }

    public int getEpicId() {
        return epicId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Subtask subtask = (Subtask) o;
        return epicId == subtask.epicId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), epicId);
    }

    @Override
    public String toString() {
        return super.toString() + ","
                + epicId;
    }
}