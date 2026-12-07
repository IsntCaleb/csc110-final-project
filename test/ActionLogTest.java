import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

// Checks the action log rules (F14): newest message first, only the last 5 kept.
public class ActionLogTest {
    @Test
    void newestMessageComesFirst() {
        ActionLog log = new ActionLog();
        log.addMessage("first");
        log.addMessage("second");
        assertEquals("second", log.getMessages().get(0));
        assertEquals("first", log.getMessages().get(1));
    }

    @Test
    void keepsOnlyTheLastFive() {
        ActionLog log = new ActionLog();
        for (int i = 1; i <= 7; i++) {
            log.addMessage("message " + i);
        }
        assertEquals(5, log.getMessages().size());
        assertEquals("message 7", log.getMessages().get(0));
        assertEquals("message 3", log.getMessages().get(4));
    }
}
