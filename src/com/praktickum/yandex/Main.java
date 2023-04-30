package com.praktickum.yandex;

import com.praktickum.yandex.model.Epic;
import com.praktickum.yandex.model.Subtask;
import com.praktickum.yandex.model.Task;
import com.praktickum.yandex.model.enums.Status;
import com.praktickum.yandex.service.taskManagers.TaskManager;
import com.praktickum.yandex.service.Managers;

public class Main {

    public static void main(String[] args) {
        TaskManager inMemoryTaskManager = Managers.getDefault();

        inMemoryTaskManager.addNewTask(new Task("Задача 1", "Описание задачи 1", Status.NEW));
        inMemoryTaskManager.addNewTask(new Task("Задача 2", "Описание задачи 2", Status.NEW));

        inMemoryTaskManager.addNewEpic(new Epic("Эпик 1", "Описание эпика 1", Status.NEW));
        inMemoryTaskManager.addNewSubtask(new Subtask("Подзадача 1", "Описание подзадачи 1", Status.NEW,3));
        inMemoryTaskManager.addNewSubtask(new Subtask("Подзадача 2", "Описание подзадачи 2", Status.NEW,3));
        inMemoryTaskManager.addNewSubtask(new Subtask("Подзадача 3", "Описание подзадачи 3", Status.NEW,3));

        inMemoryTaskManager.addNewEpic(new Epic("Эпик 2", "Эпик без подзадач", Status.NEW));

        inMemoryTaskManager.getTask(1);
        inMemoryTaskManager.getTask(2);
        inMemoryTaskManager.getTask(1);
        inMemoryTaskManager.getTask(1);
        inMemoryTaskManager.getTask(1);
        inMemoryTaskManager.getTask(2);
        inMemoryTaskManager.getEpic(3);
        inMemoryTaskManager.getSubtask(4);
        inMemoryTaskManager.getSubtask(5);
        inMemoryTaskManager.getSubtask(6);
        inMemoryTaskManager.getEpic(7);

        inMemoryTaskManager.printHistory();

        inMemoryTaskManager.removeTask(1);
        inMemoryTaskManager.removeEpic(3);

        //System.out.println(inMemoryTaskManager.getSubtasks());

        inMemoryTaskManager.printHistory();

    }
}
