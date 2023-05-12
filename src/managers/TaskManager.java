package managers;

import tasks.Task;
import tasks.Subtask;
import tasks.Epic;

import java.util.List;
import java.util.Map;

public interface TaskManager {

    List<Task> getPrioritizedTasks();

    List<Task> getHistory();

    void printHistory();

    Map<Integer, Task> getTasks();

    Map<Integer, Subtask> getSubtasks();

    Map<Integer, Epic> getEpics();

    List<Subtask> getEpicSubtasks(int epicId);

    Task getTask(int id);

    Subtask getSubtask(int id);

    Epic getEpic(int id);

    Task addNewTask(Task task);

    Subtask addNewSubtask(Subtask subtask);

    Epic addNewEpic(Epic epic);

    void updateTask(Task task);

    void updateEpic(Epic epic);

    void updateSubtask(Subtask subtask);

    void updateEpicStatus(int epicId);

    void updateEpicTime(int epicId);

    void removeTask(int id);

    void removeEpic(int id);

    void removeSubtask(int id);

    void deleteTasks();

    void deleteEpics();

    void deleteSubtasks();
}
