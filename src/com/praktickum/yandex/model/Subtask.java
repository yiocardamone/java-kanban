package com.praktickum.yandex.model;

import com.praktickum.yandex.Status;

public class Subtask extends Task {

    private final int epicId;

    public Subtask(String name, String description, Status stage, int epicId) {
        super(name, description, stage);
        this.epicId = epicId;
    }

    public int getEpicId() {
        return epicId;
    }

}
