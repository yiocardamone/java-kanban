package com.praktickum.yandex.model;

import com.praktickum.yandex.model.enums.Status;
import com.praktickum.yandex.model.enums.TaskType;

import java.util.List;
import java.util.ArrayList;

public class Epic extends Task {

    private final List<Integer> subtaskIds = new ArrayList<>();

    public Epic(String name, String description, Status status) {
        super(name, description, status);
    }

    @Override
    public TaskType getType() {
        return TaskType.EPIC;
    }

    public List<Integer> getSubtaskIds() {
        return subtaskIds;
    }

    public void addSubtaskIds(int id) {
        subtaskIds.add(id);
    }
}
