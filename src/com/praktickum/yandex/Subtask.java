package com.praktickum.yandex;

public class Subtask extends Task {

    private int epicId;

    public Subtask(String name, String description, Status stage, int epicId) {
        super(name, description, stage);
        this.epicId = epicId;
    }

    public int getEpicId() {
        return epicId;
    }

    public void setEpicId(int epicId) {
        this.epicId = epicId;
    }
}
