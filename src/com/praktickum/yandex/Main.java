package com.praktickum.yandex;

public class Main {

    public static void main(String[] args) {
        Manager manager = new Manager();

        manager.addNewTask(new Task("Задача 1", "Описание задачи 1", Status.NEW));
        manager.addNewTask(new Task("Задача 2", "Описание задачи 2", Status.NEW));

        manager.addNewEpic(new Epic("Эпик 1", "Описание эпика 1", Status.NEW));
        manager.addNewSubtask(new Subtask("Подзадача 1", "Описание подзадачи 1", Status.NEW, 1));
        manager.addNewSubtask(new Subtask("Подзадача 2", "Описание подзадачи 2", Status.NEW, 1));

        manager.addNewEpic(new Epic("Эпик 2", "Описание эпика 2", Status.NEW));
        manager.addNewSubtask(new Subtask("Подзадача 1", "Описание подзадачи 1", Status.NEW, 2));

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

        manager.updateTask(1, new Task("Задача 1", "Описание задачи 1", Status.IN_PROGRESS));
        manager.updateTask(2, new Task("Задача 2", "Описание задачи 2", Status.DONE));

        System.out.println();
        for (Task task : manager.getTasks()) {
            System.out.println("Список задач:" + task);
        }

        manager.updateSubtask(1, new Subtask("Подзадача 1", "Описание подзадачи 1", Status.IN_PROGRESS, 1));
        manager.updateSubtask(2, new Subtask("Подзадача 2", "Описание подзадачи 2", Status.DONE, 1));

        System.out.println();
        for (Subtask subtask : manager.getSubtasks()) {
            System.out.println("Список подзадач:" + subtask);
        }

        System.out.println();
        for (Epic epic : manager.getEpics()) {
            System.out.println("Список эпиков:" + epic);
        }

        manager.removeEpic(1);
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
