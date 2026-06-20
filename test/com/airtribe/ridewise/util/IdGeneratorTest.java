package com.airtribe.ridewise.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class IdGeneratorTest {
    @Test
    void generatesReadableSequentialIdsPerPrefix() {
        IdGenerator idGenerator = new IdGenerator();

        assertEquals("RIDER-1", idGenerator.generateId("rider"));
        assertEquals("RIDER-2", idGenerator.generateId(" RIDER "));
        assertEquals("DRIVER-1", idGenerator.generateId("driver"));
    }

    @Test
    void rejectsBlankPrefix() {
        IdGenerator idGenerator = new IdGenerator();

        assertThrows(IllegalArgumentException.class, () -> idGenerator.generateId(""));
        assertThrows(IllegalArgumentException.class, () -> idGenerator.generateId(" "));
        assertThrows(IllegalArgumentException.class, () -> idGenerator.generateId(null));
    }
}
