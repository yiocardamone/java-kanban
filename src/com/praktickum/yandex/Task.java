package com.praktickum.yandex;

public class Task {
    private int id;

    String name;
    String description;
    Status stage;

    public Task(String name, String description, Status stage) {
        this.name = name;
        this.description = description;
        this.stage = stage;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Status getStage() {
        return stage;
    }

    public void setStage(Status stage) {
        this.stage = stage;
    }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", stage=" + stage +
                '}';
    }
}
