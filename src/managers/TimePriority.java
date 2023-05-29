package managers;

import java.util.List;
import java.util.ArrayList;
import java.util.TreeSet;
import java.time.Instant;

import tasks.Task;

public class TimePriority {
    private final TreeSet<Task> prioritizedTasks = new TreeSet<>((task1, task2) -> {
        Instant startTimeFirst = task1.getStartTime();
        Instant startTimeSecond = task2.getStartTime();

        return startTimeFirst.compareTo(startTimeSecond);
    });

    public List<Task> getPrioritizedTasks() {
        return new ArrayList<>(prioritizedTasks);
    }

    public void addPrioritizedTasks(Task task) {
        prioritizedTasks.add(task);
    }

    public void removeTask(Task outdatedTask) {
        prioritizedTasks.remove(outdatedTask);
    }


    public boolean validateTask(Task task) {
        if (this.getPrioritizedTasks().size() == 0) {
            return true;
        }

        Task nextTask = prioritizedTasks.stream()
                .filter((presentTask) -> task.getStartTime().isBefore(presentTask.getStartTime()))
                .findFirst()
                .orElse(null);

        if (nextTask == null) {
            nextTask = prioritizedTasks.last();
            return searchCrossing(nextTask.getEndTime(), task.getStartTime());
        }

        Task previousTask = prioritizedTasks.lower(nextTask);

        if (previousTask == null) {
            return searchCrossing(task.getEndTime(), nextTask.getStartTime());
        }

        return searchCrossing(previousTask.getEndTime(), task.getStartTime()) && searchCrossing(task.getEndTime(), nextTask.getStartTime());
    }

    private boolean searchCrossing(Instant leftBorder, Instant rightBorder) {
        return leftBorder.isBefore(rightBorder);
    }
}
