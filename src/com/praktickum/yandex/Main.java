package com.praktickum.yandex;

import com.praktickum.yandex.model.Epic;
import com.praktickum.yandex.model.Subtask;
import com.praktickum.yandex.model.Task;
import com.praktickum.yandex.service.Manager;

public class Main {

    public static void main(String[] args) {
        Manager manager = new Manager();

        manager.addNewTask(new Task("Задача 1", "Описание задачи 1", Status.NEW));
        manager.addNewTask(new Task("Задача 2", "Описание задачи 2", Status.NEW));

        manager.addNewEpic(new Epic("Эпик 1", "Описание эпика 1", Status.NEW));
        manager.addNewSubtask(new Subtask("Подзадача 1", "Описание подзадачи 1", Status.NEW, 3));
        manager.addNewSubtask(new Subtask("Подзадача 2", "Описание подзадачи 2", Status.NEW, 3));

        manager.addNewEpic(new Epic("Эпик 2", "Описание эпика 2", Status.NEW));
        manager.addNewSubtask(new Subtask("Подзадача 1", "Описание подзадачи 1", Status.NEW, 6));

        for (Task task : manager.getTasks()) {
            System.out.println("Список задач:" + task);
        }

        System.out.println();
        for (Epic epic : manager.getEpics()) {
            System.out.println("Список эпиков:" + epic);
        }

        System.out.println();
        for (Subtask subtask : manager.getSubtasks()) {
            System.out.println("Список подзадач:" + subtask);
        }

        Task taskOne = manager.getTask(1);
        taskOne.setStatus(Status.IN_PROGRESS);
        manager.updateTask(1, taskOne);

        Task taskTwo = manager.getTask(2);
        taskTwo.setStatus(Status.DONE);
        manager.updateTask(2, taskTwo);

        System.out.println();
        for (Task task : manager.getTasks()) {
            System.out.println("Список задач:" + task);
        }


        Subtask subtaskOne = manager.getSubtask(4);
        subtaskOne.setStatus(Status.IN_PROGRESS);
        manager.updateSubtask(4, subtaskOne);
        Subtask subtaskTwo = manager.getSubtask(5);
        subtaskTwo.setStatus(Status.DONE);
        manager.updateSubtask(5, subtaskTwo);

        System.out.println();
        for (Subtask subtask : manager.getSubtasks()) {
            System.out.println("Список подзадач:" + subtask);
        }

        System.out.println();
        for (Epic epic : manager.getEpics()) {
            System.out.println("Список эпиков:" + epic);
        }

        manager.removeEpic(3);
        manager.removeTask(1);

        System.out.println();
        for (Epic epic : manager.getEpics()) {
            System.out.println("Список эпиков:" + epic);
        }

        System.out.println();
        for (Task task : manager.getTasks()) {
            System.out.println("Список задач:" + task);
        }
    }
}
