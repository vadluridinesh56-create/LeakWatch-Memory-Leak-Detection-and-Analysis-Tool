import java.util.ArrayList;
import java.util.List;

public class LeakTest {

    public static void main(String[] args) {

        List<byte[]> memoryLeak = new ArrayList<>();

        System.out.println("Starting memory leak simulation...");

        while (true) {

            // Allocate approximately 5 MB
            memoryLeak.add(new byte[5 * 1024 * 1024]);

            System.out.println(
                    "Allocated: "
                            + memoryLeak.size() * 5
                            + " MB"
            );

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}