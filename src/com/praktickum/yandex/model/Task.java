package com.praktickum.yandex.model;

import com.praktickum.yandex.Status;

public class Task {
    private int id;

    private String name;
    private String description;
    private Status status;

    public Task(String name, String description) {
        this.name = name;
        this.description = description;
        this.status = Status.NEW;
    }


    /*
        Сделал поле id статическим, и проверил, что метод увеличивает его значение,
        после этого список просмотренных задач стал заполняться некорректно.
        Подскажите, может я не учел чего-то?

    private int generateId() {
        return ++id;
    }
    */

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", stage=" + status +
                '}';
    }
}
