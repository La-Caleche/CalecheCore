package fr.lacaleche.core.debug;

import org.junit.jupiter.api.Test;
import org.slf4j.event.Level;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DebugModeTest {

    @Test
    void aDeveloperReadsTheDetailsWhileItIsOn() {
        DebugMode debug = new DebugMode(true);
        assertEquals(Level.INFO, debug.level());
        assertEquals(Level.DEBUG, debug.detailLevel());

        debug.set(true);
        assertTrue(debug.showsDetails());
        assertEquals(Level.INFO, debug.detailLevel());

        debug.set(false);
        assertFalse(debug.showsDetails());
        assertEquals(Level.DEBUG, debug.detailLevel());
    }

    @Test
    void aProductionServerNeverShowsMore() {
        DebugMode debug = new DebugMode(false);

        debug.set(true);

        assertTrue(debug.isOn());
        assertFalse(debug.showsDetails());
        assertEquals(Level.DEBUG, debug.level());
        assertEquals(Level.DEBUG, debug.detailLevel());
    }
}
