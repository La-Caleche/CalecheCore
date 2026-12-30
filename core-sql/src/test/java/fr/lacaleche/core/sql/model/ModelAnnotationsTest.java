package fr.lacaleche.core.sql.model;

import fr.lacaleche.core.sql.fixture.Owner;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ModelAnnotationsTest {

    @Test
    void findsTheTableOnAnInterface() {
        assertEquals("owners", ModelAnnotations.table(Owner.class));
    }

    @Test
    void saysWhatToWriteOnAModelWithoutATable() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> ModelAnnotations.table(Nameless.class));

        assertEquals(Nameless.class.getName() + " has no table: write @Entity(\"its_table\") on it", exception.getMessage());
    }

    private static final class Nameless extends SqlModel {
    }
}
