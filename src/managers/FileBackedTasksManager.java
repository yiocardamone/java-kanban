package managers;

import tasks.Task;
import tasks.Subtask;
import tasks.Epic;
import utils.Formatter;
import exceptions.ManagerSaveException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;

public class FileBackedTasksManager extends InMemoryTasksManager {
    private static String filePath;

    public FileBackedTasksManager(String filePathDefinition) {
        filePath = filePathDefinition;
    }

    protected void save() {
        File file = Paths.get(filePath).toFile();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file));
             BufferedReader br = new BufferedReader(new FileReader(file))) {

            if (br.readLine() == null) {
                String header = "id, type, name, status, description, startTime, duration, endTime, epic" + "\n";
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
            throw new ManagerSaveException("Ошибка записи в файл.");
        }
    }

    public static FileBackedTasksManager load(String filePathDefinition) {
        FileBackedTasksManager fileBackedTasksManager = Managers.getDefaultFileBackedManager(filePathDefinition);
        try {
            String fileName = Files.readString(Paths.get(filePath));

            String[] lines = fileName.split("\n");

            int firstTask = 1;
            int lastTask = lines.length - 2;
            String[] savedHistory = lines[lines.length - 1].split(",");

            if (fileName.isBlank()) {
                return fileBackedTasksManager;
            }

            int maxId = 0;
            for (int i = firstTask; i < lastTask; i++) {
                Task task = Formatter.taskFromString(lines[i]);
                int ids = Integer.parseInt(lines[i].split(",")[0]);

                if (ids > maxId) {
                    maxId = ids;
                }

                fileBackedTasksManager.addTaskToHashMap(task);
            }
            fileBackedTasksManager.identifier = maxId;


            if (!savedHistory[0].equals("end")) {
                for (String line : savedHistory) {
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

            return fileBackedTasksManager;
        } catch (IOException e) {
            throw new ManagerSaveException("Ошибка загрузки из файла.");
        }
    }

        private void addTaskToHashMap (Task indefiniteTask){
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
        public Task getTask ( int id){
            Task task = super.getTask(id);
            save();
            return task;
        }

        @Override
        public Subtask getSubtask ( int id){
            Subtask subtask = super.getSubtask(id);
            save();
            return subtask;
        }

        @Override
        public Epic getEpic ( int id){
            Epic epic = super.getEpic(id);
            save();
            return epic;
        }

        @Override
        public Task addNewTask (Task task){
            super.addNewTask(task);
            save();
            return task;
        }

        @Override
        public Subtask addNewSubtask (Subtask subtask){
            super.addNewSubtask(subtask);
            save();
            return subtask;
        }

        @Override
        public Epic addNewEpic (Epic epic){
            super.addNewEpic(epic);
            save();
            return epic;
        }

        @Override
        public boolean updateTask (Task task){
            boolean success = super.updateTask(task);
            save();
            return success;
        }

        @Override
        public boolean updateSubtask (Subtask subtask){
            boolean success = super.updateSubtask(subtask);
            save();
            return success;
        }

        @Override
        public boolean updateEpic (Epic epic){
            boolean success = super.updateEpic(epic);
            save();
            return success;
        }

        @Override
        public boolean removeTask ( int id){
            boolean success = super.removeTask(id);
            save();
            return success;
        }

        @Override
        public boolean removeSubtask ( int id){
            boolean success = super.removeSubtask(id);
            save();
            return success;
        }

        @Override
        public boolean removeEpic ( int id){
            boolean success = super.removeEpic(id);
            save();
            return success;
        }

        @Override
        public void deleteTasks () {
            super.deleteTasks();
            save();
        }

        @Override
        public void deleteSubtasks () {
            super.deleteSubtasks();
            save();
        }

        @Override
        public void deleteEpics () {
            super.deleteEpics();
            save();
        }
    }

