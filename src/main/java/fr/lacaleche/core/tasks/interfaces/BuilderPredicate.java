package fr.lacaleche.core.tasks.interfaces;

import fr.lacaleche.core.tasks.impl.TaskBuilder;

public interface BuilderPredicate {

    TaskBuilder build(TaskBuilder taskBuilder);

}
