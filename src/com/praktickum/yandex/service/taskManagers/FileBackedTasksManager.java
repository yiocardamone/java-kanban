package com.praktickum.yandex.service.taskManagers;

import com.praktickum.yandex.model.Epic;
import com.praktickum.yandex.model.Subtask;
import com.praktickum.yandex.model.Task;
import com.praktickum.yandex.model.enums.TaskType;
import com.praktickum.yandex.service.Managers;
import com.praktickum.yandex.service.taskManagers.exceptions.ManagerSaveException;
import com.praktickum.yandex.utils.Formatter;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

/*
    Данный класс реализует TaskManager с учетом сохранения информации в файл.
    Чтобы избежать дублирования кода из InMemoryTaskManager, данный класс расширяет его и переопределяет методы.
 */
public class FileBackedTasksManager extends InMemoryTaskManager {
    private static Path filePath;

    public FileBackedTasksManager(Path filePathDefinition) {
        filePath = filePathDefinition;
    }

    private static Path fileExistenceCheck(Path filePathDefinition) {
        try {
            Files.createFile(filePathDefinition);
        } catch (IOException ignored) {

        }
        return filePathDefinition;
    }

    public static void main(String[] args) {
        Path file = Paths.get("src/resources/results.csv");
        TaskManager fileBackedTasksManager = load(fileExistenceCheck(file));

        fileBackedTasksManager.addNewTask(new Task("Задача 1", "Описание задачи 1"));
        fileBackedTasksManager.addNewTask(new Task("Задача 2", "Описание задачи 2"));

        fileBackedTasksManager.addNewEpic(new Epic("Эпик 1", "Описание эпика 1"));
        fileBackedTasksManager.addNewSubtask(new Subtask("Подзадача 1", "Описание подзадачи 1", 3));
        fileBackedTasksManager.addNewSubtask(new Subtask("Подзадача 2", "Описание подзадачи 2", 3));
        fileBackedTasksManager.addNewSubtask(new Subtask("Подзадача 3", "Описание подзадачи 3", 3));

        fileBackedTasksManager.addNewEpic(new Epic("Эпик 2", "Эпик без подзадач"));

        fileBackedTasksManager.getTask(1);
        fileBackedTasksManager.getTask(2);
        fileBackedTasksManager.getTask(1);
        fileBackedTasksManager.getTask(1);
        fileBackedTasksManager.getTask(1);
        fileBackedTasksManager.getTask(2);
        fileBackedTasksManager.getEpic(3);
        fileBackedTasksManager.getSubtask(4);
        fileBackedTasksManager.getSubtask(5);
        fileBackedTasksManager.getSubtask(6);
        fileBackedTasksManager.getEpic(7);

        fileBackedTasksManager.removeTask(1);
        fileBackedTasksManager.removeEpic(3);
    }

    // сохранение в файл
    private void save() {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath.toFile()));
             BufferedWriter bw = new BufferedWriter(new FileWriter(filePath.toFile()))) {

            if (br.readLine() == null) {
                String header = "id,type,name,status,description,epic" + "\n";
                bw.write(header);
            }

            String values = Formatter.tasksToString(this)
                    + "\n";

            if (Formatter.historyToString(historyManager).isBlank()) {
                values += "end";
            } else {
                values += Formatter.historyToString(historyManager);
            }
            bw.write(values);

        } catch (IOException e) {
            throw new ManagerSaveException("Ошибка записи в файл");
        }
    }

    // выгрузить объекты из файла
    public static FileBackedTasksManager load(Path filePathDefinition) {
        FileBackedTasksManager fileBackedTasksManager = Managers.getDefaultFileBackedManager(filePathDefinition);

        try { // то есть полю filePath было присвоено значение в момент создания объекта класса FileBackedTasksManager в классе Managers.
            String fileName = Files.readString(filePath);
            String[] lines = fileName.split("\n");

            final int FIRST_TASK = 1;
            final int LAST_TASK = lines.length - 2;
            String[] SAVED_HISTORY = lines[lines.length - 1].split(",");

            if (fileName.isBlank() | fileName.isEmpty()) {
                Writer fileWriter = new FileWriter(String.valueOf(filePath)); // без параметра true пересоздаст файл.
                fileWriter.close();
                return fileBackedTasksManager;
            }

            for (int i = FIRST_TASK; i < LAST_TASK; i++) {
                Task task = Formatter.tasksFromString(lines[i]);

                TaskType type = TaskType.valueOf(lines[i].split(",")[1]);

                switch (type) {
                    case TASK:
                        fileBackedTasksManager.addNewTask(task);
                        break;
                    case SUBTASK:
                        fileBackedTasksManager.addNewSubtask((Subtask) task);
                        break;
                    case EPIC:
                        fileBackedTasksManager.addNewEpic((Epic) task);
                        break;
                }
            }

            if (!SAVED_HISTORY[0].equals("end")) {
                for (String line : SAVED_HISTORY) {
                    int id = Integer.parseInt(line);
                    Map<Integer, Task> tasks = fileBackedTasksManager.getTasks();
                    Map<Integer, Subtask> subtasks = fileBackedTasksManager.getSubtasks();
                    Map<Integer, Epic> epic = fileBackedTasksManager.getEpics();

                    if (tasks.containsKey(id)) {
                        historyManager.add(tasks.get(id));
                    } else if (subtasks.containsKey(id)) {
                        historyManager.add(subtasks.get(id));
                    } else if (epic.containsKey(id)) {
                        historyManager.add(epic.get(id));
                    }
                }
            } else if (Formatter.historyToString(historyManager).length() == 0) {
                String[] copyFile = Files.readString(filePath).split("end");
                Writer fileWriter = new FileWriter(String.valueOf(filePath));
                fileWriter.write(copyFile[0]);
                fileWriter.close();
            }


        } catch (IOException e) {
            throw new ManagerSaveException("Ошибка загрузки из файла");
        }

        return fileBackedTasksManager;
    }

    @Override
    public Task getTask(int id) {
        Task task = super.getTask(id);
        save();
        return task;
    }

    @Override
    public Subtask getSubtask(int id) {
        Subtask subtask = super.getSubtask(id);
        save();
        return subtask;
    }

    @Override
    public Epic getEpic(int id) {
        Epic epic = super.getEpic(id);
        save();
        return epic;
    }

    @Override
    public void addNewTask(Task task) {
        super.addNewTask(task);
        save();
    }

    @Override
    public void addNewEpic(Epic epic) {
        super.addNewEpic(epic);
        save();
    }

    @Override
    public void addNewSubtask(Subtask subtask) {
        super.addNewSubtask(subtask);
        save();
    }

    @Override
    public void updateTask(int id, Task task) {
        super.updateTask(id, task);
        save();
    }

    @Override
    public void updateEpic(int id, Epic epic) {
        super.updateTask(id, epic);
        save();
    }

    @Override
    public void updateSubtask(int id, Subtask subtask) {
        super.updateTask(id, subtask);
        save();
    }

    @Override
    public void removeTask(int id) {
        super.removeTask(id);
        save();
    }

    @Override
    public void removeEpic(int id) {
        super.removeEpic(id);
        save();
    }

    @Override
    public void removeSubtask(int id) {
        super.removeSubtask(id);
        save();
    }

    @Override
    public void deleteTasks() {
        super.deleteTasks();
        save();
    }

    @Override
    public void deleteEpics() {
        super.deleteEpics();
        save();
    }

    @Override
    public void deleteSubtasks() {
        super.deleteSubtasks();
        save();
    }
}
