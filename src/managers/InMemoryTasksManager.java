package managers;

import tasks.Epic;
import tasks.Subtask;
import tasks.Task;
import tasks.TaskStatus;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

public class InMemoryTasksManager implements TaskManager {
    protected int identifier = 0;

    protected final Map<Integer, Task> tasks = new HashMap<>();
    protected final Map<Integer, Epic> epics = new HashMap<>();
    protected final Map<Integer, Subtask> subtasks = new HashMap<>();

    public static final HistoryManager historyManager = Managers.getDefaultHistory();
    public final TimePriority timePriority = new TimePriority();

    private int generateId() {
        return ++identifier;
    }

    @Override
    public List<Task> getPrioritizedTasks() {
        return timePriority.getPrioritizedTasks();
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
    public Task addNewTask(Task task) {
        if (task != null && timePriority.validateTask(task)) {
            task.setId(generateId());
            tasks.put(identifier, task);
            timePriority.addPrioritizedTasks(task);
        }
        return task;
    }

    @Override
    public Subtask addNewSubtask(Subtask subtask) {
        if (subtask != null && timePriority.validateTask(subtask)) {
            int epicId = subtask.getEpicId();
            Epic epic = epics.get(epicId);

            if (epic != null) {

                subtask.setId(generateId());
                epic.addSubtaskIds(identifier);
                subtasks.put(identifier, subtask);
                updateEpicFromSubtasks(epicId);
                timePriority.addPrioritizedTasks(subtask);
            }
        }
        return subtask;
    }

    @Override
    public Epic addNewEpic(Epic epic) {
        if (epic != null) {
            epic.setId(generateId());
            epics.put(identifier, epic);
        }
        return epic;
    }

    //обновляет задачу, если задача с таким id есть и если новые временнЫе параметры позволяют.
    @Override
    public void updateTask(Task task) {
        if (task != null && tasks.containsKey(task.getId())) {

            Task outdatedTask = tasks.get(task.getId());

            timePriority.removeTask(outdatedTask);

            if (timePriority.validateTask(task)) {
                tasks.replace(task.getId(), task);
                timePriority.addPrioritizedTasks(task);
            } else {
                timePriority.addPrioritizedTasks(outdatedTask);
            }
        }
    }

    @Override
    public void updateSubtask(Subtask subtask) {
        if (subtask != null && subtasks.containsKey(subtask.getId())) {
            Task outdatedTask = subtasks.get(subtask.getId());

            timePriority.removeTask(outdatedTask);

            if (timePriority.validateTask(subtask)) {

                int epicId = subtask.getEpicId();
                subtasks.replace(subtask.getId(), subtask);
                updateEpicFromSubtasks(epicId);
                timePriority.addPrioritizedTasks(subtask);

            } else {
                timePriority.addPrioritizedTasks(outdatedTask);
            }
        }
    }

    @Override
    public void updateEpic(Epic epic) {
        if (epic != null && epics.containsKey(epic.getId())) {
            Epic saved = epics.get(epic.getId());
            saved.setName(epic.getName());
            saved.setDescription(epic.getDescription());
        }
    }

    protected void updateEpicFromSubtasks(int epicId) {
        updateEpicStatus(epicId);
        updateEpicTime(epicId);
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

    @Override
    public void updateEpicTime(int epicId) {
        // (подзадача с несуществующим id не добавится, из-за встроенной проверки)
        Epic currentEpic = epics.get(epicId); // получение null исключено, из-за встроенных проверок в вызывающих методах.

        List<Subtask> validSubtasks = currentEpic.getSubtaskIds().stream()
                .map(subtasks::get)
                .collect(Collectors.toList());
        Optional<Instant> startTime = validSubtasks.stream()
                .map(Subtask::getStartTime)
                .filter(Objects::nonNull)
                .min(Instant::compareTo);
        Optional<Instant> endTime = validSubtasks.stream()
                .map(Subtask::getEndTime)
                .filter(Objects::nonNull)
                .max(Instant::compareTo);
        int duration = validSubtasks.stream()
                .mapToInt(Subtask::getDuration)
                .sum();

        currentEpic.setStartTime(startTime.orElse(Instant.MIN)); // исправлена ошибка в методе toString, в Formatter, из-за вызова метода getEndTime;
        currentEpic.setEndTime(endTime.orElse(Instant.MIN));
        currentEpic.setDuration(duration);
    }

    // Удаление задачи из хэш-таблицы и истории по идентификатору.
    @Override
    public void removeTask(int id) {
        timePriority.removeTask(tasks.get(id));
        tasks.remove(id);
        historyManager.remove(id);
    }

    @Override
    public void removeSubtask(int id) {
        if (subtasks.containsKey(id)) {
            int epicId = subtasks.get(id).getEpicId();
            epics.get(epicId).getSubtaskIds().remove(Integer.valueOf(id));

            timePriority.removeTask(subtasks.get(id));
            subtasks.remove(id);
            updateEpicFromSubtasks(epicId);
            historyManager.remove(id); // если я не вызывал метод getSubtask, подзадачи не будет в истории.
        }
    }

    @Override
    public void removeEpic(int id) {
        if (epics.containsKey(id)) {
            Epic epic = epics.get(id);

            for (int idSub : epic.getSubtaskIds()) {
                subtasks.remove(idSub);
                historyManager.remove(idSub);
                timePriority.removeTask(subtasks.get(idSub));
            }

            epics.remove(id);
            historyManager.remove(id);
        }
    }

    // Удалить все задачи из хэш-таблиц.
    @Override
    public void deleteTasks() {
        for (Task task : tasks.values()) {
            timePriority.removeTask(task);
        }

        clearTasksFromMap(tasks);
    }

    @Override
    public void deleteSubtasks() {
        for (Subtask subtask : subtasks.values()) {
            timePriority.removeTask(subtask);
        }

        clearTasksFromMap(subtasks);

        for (Epic epic : epics.values()) {
            epic.getSubtaskIds().clear();
            updateEpicFromSubtasks(epic.getId());
        }
    }

    @Override
    public void deleteEpics() {
        for (Subtask subtask : subtasks.values()) {
            timePriority.removeTask(subtask);
        }

        clearTasksFromMap(subtasks);
        clearTasksFromMap(epics);
    }

    private <V extends Task> void clearTasksFromMap(Map<Integer, V> map) {
        for (Integer id : map.keySet()) {
            historyManager.remove(id);
        }
        map.clear();
    }
}
