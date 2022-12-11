package com.praktickum.yandex;

import com.praktickum.yandex.model.Epic;
import com.praktickum.yandex.model.Subtask;
import com.praktickum.yandex.model.Task;
import com.praktickum.yandex.service.HistoryManager;
import com.praktickum.yandex.service.TaskManager;
import com.praktickum.yandex.service.Managers;

public class Main {

    public static void main(String[] args) {
        TaskManager inMemoryTaskManager = Managers.getDefault();
        HistoryManager inMemoryHistoryManager = Managers.getDefaultHistory();

        inMemoryTaskManager.addNewTask(new Task("Задача 1", "Описание задачи 1", Status.NEW));
        inMemoryTaskManager.addNewTask(new Task("Этот элемент сдвигается", "Описание задачи 2", Status.NEW));

        inMemoryTaskManager.addNewEpic(new Epic("Эпик 1", "Описание эпика 1", Status.NEW));
        inMemoryTaskManager.addNewSubtask(new Subtask("Подзадача 1", "Описание подзадачи 1", Status.NEW, 3));
        inMemoryTaskManager.addNewSubtask(new Subtask("Подзадача 2", "Описание подзадачи 2", Status.NEW, 3));

        inMemoryTaskManager.addNewEpic(new Epic("Эпик 2", "Описание эпика 2", Status.NEW));
        inMemoryTaskManager.addNewSubtask(new Subtask("Подзадача 1", "Описание подзадачи 1", Status.NEW, 6));

        inMemoryTaskManager.getTask(1);
        inMemoryTaskManager.getTask(2);
        inMemoryTaskManager.getTask(1);
        inMemoryTaskManager.getTask(1);
        inMemoryTaskManager.getTask(1);
        inMemoryTaskManager.getEpic(3);
        inMemoryTaskManager.getSubtask(4);
        inMemoryTaskManager.getSubtask(5);
        inMemoryTaskManager.getEpic(6);
        inMemoryTaskManager.getSubtask(7);
        inMemoryTaskManager.getEpic(3);

        System.out.println(inMemoryHistoryManager.getHistory());

    }
}
