package tasks;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Epic extends Task {

    private final List<Integer> subtaskIds = new ArrayList<>();

    public Epic(String name, String description) {
        super(name, description);
        taskType = TaskType.EPIC;
    }

    // данный конструктор используется только при обновлении объекта.
    public Epic(int id, String name, String description) {
        super(name, description);
        taskType = TaskType.EPIC;
        this.setId(id);
    }

    // здесь может быть много ошибок из-за полей startTime, duration, endTime. Для поля taskStatus придется в вызов метода создания нового эпика,
    // добавить вызов метода определения актуального статуса.
    public Epic(Epic epic) {
        super(epic);
        taskType = TaskType.EPIC;
        this.subtaskIds.addAll(epic.subtaskIds);
    }

    public List<Integer> getSubtaskIds() {
        return subtaskIds;
    }

    public void addSubtaskIds(int id) {
        subtaskIds.add(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Epic epic = (Epic) o;
        return Objects.equals(subtaskIds, epic.subtaskIds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), subtaskIds);
    }
}