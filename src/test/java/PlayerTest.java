import org.example.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.BlockingQueue;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    private BlockingQueue<String> queueA;
    private BlockingQueue<String> queueB;

    @BeforeEach
    void setUp() {
        queueA = new LinkedBlockingQueue<>();
        queueB = new LinkedBlockingQueue<>();
    }

    @Test
    void testConstructorAndInitiator() {
        Player player = new Player("Alice", true);
        assertTrue(player.isInitiator());
    }

    @Test
    void testReceiveMessage() {
        Player player = new Player("Bob", false);
        player.receiveMessage("Hello");
        assertFalse(player.isFinished());
    }

    @Test
    void testSendMessage() {
        Player sender = new Player("Alice", true);
        Player receiver = new Player("Bob", false);

        String input = "Hello\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        sender.sendMessage(receiver);
            assertEquals(false, sender.isFinished());
    }

    @Test
    void testReceiveMessageMT() throws InterruptedException {
        Player player = new Player("Bob", queueA, queueB, false);
        queueB.put("Hello");

        boolean result = player.receiveMessageMT();

        assertTrue(result);
        assertFalse(player.isFinishedMT());
    }

    @Test
    void testReceiveQuitSignal() throws InterruptedException {
        Player player = new Player("Bob", queueA, queueB, false);
        queueB.put("QUIT");

        boolean result = player.receiveMessageMT();

        assertFalse(result);
    }

    @Test
    void testIsFinished() {
        Player player = new Player("Alice", false);

        for(int i = 0; i < 10; i++) {
            player.receiveMessage("Hi");

            String input = "Reply\n";
            System.setIn(new ByteArrayInputStream(input.getBytes()));
            player.sendMessage(new Player("Bob", false));
        }

        assertTrue(player.isFinished());
    }
}