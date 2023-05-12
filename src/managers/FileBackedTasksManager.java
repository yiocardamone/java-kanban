package managers;

import tasks.Task;
import tasks.Subtask;
import tasks.Epic;
import utils.Formatter;
import exceptions.ManagerSaveException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class FileBackedTasksManager extends InMemoryTasksManager {
    private static Path filePath;

    public FileBackedTasksManager(Path filePathDefinition) {
        filePath = filePathDefinition;
    }

    // сохранение в файл
    private void save() {
        File file = filePath.toFile();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file));
             BufferedReader br = new BufferedReader(new FileReader(file))) {

            if (br.readLine() == null) {
                String header = "id,type,name,status,description, startTime, duration, endTime, epic" + "\n";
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

        try {
            String fileName = Files.readString(filePath);
            String[] lines = fileName.split("\n");

            final int FIRST_TASK = 1;
            final int LAST_TASK = lines.length - 2;
            final String[] SAVED_HISTORY = lines[lines.length - 1].split(",");

            if (fileName.isBlank()) {
                return fileBackedTasksManager;
            }

            int maxId = 0;
            for (int i = FIRST_TASK; i < LAST_TASK; i++) {
                Task task = Formatter.taskFromString(lines[i]);
                int ids = Integer.parseInt(lines[i].split(",")[0]);

                if (ids > maxId) {
                    maxId = ids;
                }

                fileBackedTasksManager.addTaskToHashMap(task);
            }
            fileBackedTasksManager.identifier = maxId;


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
            }

        } catch (IOException e) {
            throw new ManagerSaveException("Ошибка загрузки из файла");
        }

        return fileBackedTasksManager;
    }

    // данный метод участвует только в загрузке задач из файла в оперативную память.
    private void addTaskToHashMap(Task indefiniteTask) {
        if (indefiniteTask != null) {

            if (indefiniteTask.getClass() == Task.class) {

                tasks.put(indefiniteTask.getId(), indefiniteTask);

            } else if (indefiniteTask.getClass() == Subtask.class) {

                Subtask oldTask = (Subtask) indefiniteTask;
                int epicId = oldTask.getEpicId();
                epics.get(epicId).addSubtaskIds(oldTask.getId());
                subtasks.put(oldTask.getId(), oldTask);

            } else if (indefiniteTask.getClass() == Epic.class) {

                Epic oldTask = (Epic) indefiniteTask;
                epics.put(oldTask.getId(), oldTask);
            }
        }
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
    public Task addNewTask(Task task) {
        super.addNewTask(task);
        save();
        return task;
    }

    @Override
    public Subtask addNewSubtask(Subtask subtask) {
        super.addNewSubtask(subtask);
        save();
        return subtask;
    }

    @Override
    public Epic addNewEpic(Epic epic) {
        super.addNewEpic(epic);
        save();
        return epic;
    }

    @Override
    public void updateTask(Task task) {
        super.updateTask(task);
        save();
    }

    @Override
    public void updateSubtask(Subtask subtask) {
        super.updateTask(subtask);
        save();
    }

    @Override
    public void updateEpic(Epic epic) {
        super.updateTask(epic);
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

