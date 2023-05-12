import managers.FileBackedTasksManager;
import managers.Managers;
import tasks.Epic;
import tasks.Subtask;
import tasks.Task;
import tasks.TaskStatus;
import utils.AppConfigValidator;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;

public class Main {

    public static void main(String[] args) {
        Path file = Paths.get("src/resources/results.csv");
        AppConfigValidator.fileExistenceCheck(file);
        FileBackedTasksManager fileBackedTasksManager = Managers.getDefaultFileBackedManager(file);

        fileBackedTasksManager.addNewTask(new Task(1, "Задача 1", "Описание задачи 1", TaskStatus.NEW, Instant.now(), 30));
        fileBackedTasksManager.addNewTask(new Task(2, "Задача 1", "Описание задачи 1", TaskStatus.NEW, Instant.now().plusSeconds(3000), 30));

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


        for (Task task : fileBackedTasksManager.timePriority.getPrioritizedTasks()) {
            System.out.print(task.getStartTime() + "      ");
        }
        String print = "Время завершения 1 задачи в приоритетном списке" + fileBackedTasksManager.getTask(1).getEndTime();
        System.out.printf("%n%s", print);

        //fileBackedTasksManager.removeTask(1);
        //fileBackedTasksManager.removeEpic(3);

        //FileBackedTasksManager fileBackedTasksManager2 = FileBackedTasksManager.load(file);
    }
}
