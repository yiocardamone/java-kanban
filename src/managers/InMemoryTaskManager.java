package managers;

import tasks.Epic;
import tasks.Subtask;
import tasks.Task;
import tasks.TaskStatus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryTaskManager implements TaskManager {
    public int identifier = 0;

    protected final Map<Integer, Task> tasks = new HashMap<>();
    protected final Map<Integer, Epic> epics = new HashMap<>();
    protected final Map<Integer, Subtask> subtasks = new HashMap<>();

    public static final HistoryManager historyManager = Managers.getDefaultHistory();

    private int generateId() {
        return ++identifier;
    }

    @Override
    public List<Task> getHistory() {
        return historyManager.getHistory();
    }

    @Override
    public void printHistory() {
        historyManager.getHistory().forEach(System.out::println);
    }

    // Получение всех задач, подзадач, эпиков и подзадач выбранного эпика.
    @Override
    public Map<Integer, Task> getTasks() {
        return tasks;
    }

    @Override
    public Map<Integer, Subtask> getSubtasks() {
        return subtasks;
    }

    @Override
    public Map<Integer, Epic> getEpics() {
        return epics;
    }

    @Override
    public List<Subtask> getEpicSubtasks(int epicId) {
        List<Subtask> subtasksSegment = new ArrayList<>();
        Epic epic = epics.get(epicId);
        if (epic != null) {
            for (int id : epics.get(epicId).getSubtaskIds()) {
                subtasksSegment.add(subtasks.get(id));
            }
            return subtasksSegment;
        }
        return null;
    }

    // Получение одного элемента из множества.
    @Override
    public Task getTask(int id) {
        Task task = tasks.get(id);
        if (task != null) {
            historyManager.add(task);
        }
        return task;
    }

    @Override
    public Subtask getSubtask(int id) {
        Subtask subtask = subtasks.get(id);
        if (subtask != null) {
            historyManager.add(subtask);
        }
        return subtask;
    }

    @Override
    public Epic getEpic(int id) {
        Epic epic = epics.get(id);
        if (epic != null) {
            historyManager.add(epic);
        }
        return epic;
    }

    // Добавление нового элемента в множество.
    @Override
    public void addNewTask(Task task) {
        if (task != null) {
            task.setId(generateId());
            tasks.put(identifier, task);
        }
    }

    @Override
    public void addNewSubtask(Subtask subtask) {
        if (subtask != null) {
            int epicId = subtask.getEpicId();
            if (epics.get(epicId) != null) {
                subtask.setId(generateId());
                epics.get(epicId).addSubtaskIds(identifier);
                subtasks.put(identifier, subtask);
                updateEpicStatus(epicId);
            }
        }
    }

    @Override
    public void addNewEpic(Epic epic) {
        if (epic != null) {
            epic.setId(generateId());
            epics.put(identifier, epic);
        }
    }

    // Обновление одной из задач. Для обновления необходимо использовать второй конструктор - int id, String name, String description, TaskStatus taskStatus
    @Override
    public void updateTask(Task task) {
        if (task != null && tasks.containsKey(task.getId())) {
            tasks.replace(task.getId(), task);
        }
    }

    @Override
    public void updateSubtask(Subtask subtask) {
        if (subtask != null && subtasks.containsKey(subtask.getId())) {
            subtasks.replace(subtask.getId(), subtask);
            updateEpicStatus(subtask.getEpicId());
        }
    }

    @Override
    public void updateEpic(Epic epic) {
        if (epic != null && epics.containsKey(epic.getId())) {
            tasks.replace(epic.getId(), epic);
        }
    }

    @Override
    public void updateEpicStatus(int epicId) {
        int[] arr = new int[2];
        Epic individualEpic = epics.get(epicId);
        List<Integer> list = individualEpic.getSubtaskIds();
        for (int subId : list) {
            TaskStatus status = subtasks.get(subId).getStatus();
            if (status == TaskStatus.NEW) {
                arr[0] += 1;
            } else if (status == TaskStatus.DONE) {
                arr[1] += 1;
            }
        }

        if (arr[0] == list.size()) {
            individualEpic.setStatus(TaskStatus.NEW);
        } else if (arr[1] == list.size()) {
            individualEpic.setStatus(TaskStatus.DONE);
        } else {
            individualEpic.setStatus(TaskStatus.IN_PROGRESS);
        }
    }

    // Удаление задачи из хэш-таблицы и истории по идентификатору.
    @Override
    public void removeTask(int id) {
        tasks.remove(id);
        historyManager.remove(id);
    }

    @Override
    public void removeEpic(int id) {
        if (epics.containsKey(id)) {
            var epic = epics.get(id);

            for (int idSub : epic.getSubtaskIds()) {
                subtasks.remove(idSub);
                historyManager.remove(idSub);
            }

            epics.remove(id);
            historyManager.remove(id);
        }
    }

    @Override
    public void removeSubtask(int id) {
        if (subtasks.containsKey(id)) {
            int epicId = subtasks.get(id).getEpicId();
            epics.get(epicId).getSubtaskIds().remove(Integer.valueOf(id));
            subtasks.remove(id);
            updateEpicStatus(epicId);
            historyManager.remove(id);
        }
    }

    // Удалить все задачи из хэш-таблиц. (здесь непонятно, нужно ли удалять также все задачи из истории)
    @Override
    public void deleteTasks() {
        tasks.clear();
    }

    @Override
    public void deleteEpics() {
        epics.clear();
        subtasks.clear();
    }

    @Override
    public void deleteSubtasks() {
        subtasks.clear();
        for (Epic epic : epics.values()) {
            epic.getSubtaskIds().clear();
            updateEpicStatus(epic.getId());
        }
    }
}
