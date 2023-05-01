package com.praktickum.yandex.model;

import com.praktickum.yandex.model.enums.Status;
import com.praktickum.yandex.model.enums.TaskType;

public class Subtask extends Task {

    private final int epicId;

    public Subtask(String name, String description, int epicId) {
        super(name, description);
        taskType = TaskType.SUBTASK;
        this.epicId = epicId;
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
