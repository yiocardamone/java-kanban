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

    boolean updateTask(Task task);

    boolean updateSubtask(Subtask subtask);

    boolean updateEpic(Epic epic);

    void updateEpicStatus(int epicId);

    void updateEpicTime(int epicId);

    boolean removeTask(int id);

    boolean removeSubtask(int id);

    boolean removeEpic(int id);

    void deleteTasks();

    void deleteSubtasks();

    void deleteEpics();
}
