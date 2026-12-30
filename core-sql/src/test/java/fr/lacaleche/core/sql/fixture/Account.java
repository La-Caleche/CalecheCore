package fr.lacaleche.core.sql.fixture;

import fr.lacaleche.core.sql.model.annotation.Entity;

/** Carries the table for who implements it. */
@Entity("owners")
public interface Account {

    String getName();
}
