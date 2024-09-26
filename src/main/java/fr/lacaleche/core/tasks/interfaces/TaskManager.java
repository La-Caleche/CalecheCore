package fr.lacaleche.core.tasks.interfaces;

import fr.lacaleche.core.tasks.events.TickEvent;
import fr.lacaleche.core.tasks.impl.TaskBuilder;

import java.util.Map;

public interface TaskManager {

    void start();

    void stop();

    void update(TickEvent event);

    boolean isRunning();

    Task newTask(BuilderPredicate builderPredicate);

    Task newTask(String name, TaskBuilder taskBuilder);

    Task newTask(TaskBuilder taskBuilder);

    Task get(String name);

    boolean exist(String name);

    Map<String, Task> getCallbacks();

    long getTick();

    void tick();

}
