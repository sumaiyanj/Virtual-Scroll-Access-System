package vsas.service;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class IdGeneratorTest {

    @Test
    void generatesIdWithPrefixAndLength() {
        String id = new IdGenerator().generate("S", 6, candidate -> false);
        assertTrue(id.startsWith("S"));
        assertEquals(7, id.length());
        assertTrue(id.matches("S\\d{6}"));
    }

    @Test
    void regeneratesWhenIdAlreadyExists() {
        AtomicInteger calls = new AtomicInteger();
        String id = new IdGenerator().generate("S", 6, candidate -> calls.incrementAndGet() == 1);
        assertEquals(2, calls.get());
        assertNotNull(id);
    }
}