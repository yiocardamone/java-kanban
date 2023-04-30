package com.praktickum.yandex.model;

import com.praktickum.yandex.model.enums.Status;
import com.praktickum.yandex.model.enums.TaskType;

public class Subtask extends Task {

    private final int epicId;

    public Subtask(String name, String description, Status status, int epicId) {
        super(name, description, status);
        this.epicId = epicId;
    }

    @Override
    public TaskType getType() {
        return TaskType.SUBTASK;
    }

    public int getEpicId() {
        return epicId;
    }

    // Метод toString переопределен для корректной работы этого метода в классе FileBackedTasksManager.
    @Override
    public String toString() {
        return super.toString() + ","
                + epicId;
    }
}
