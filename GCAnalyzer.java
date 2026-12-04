import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.List;

public class GCAnalyzer {

    private final List<GarbageCollectorMXBean> garbageCollectors;

    public GCAnalyzer() {
        garbageCollectors =
                ManagementFactory.getGarbageCollectorMXBeans();
    }

    public long getCollectionCount() {

        long totalCount = 0;

        for (GarbageCollectorMXBean gc : garbageCollectors) {

            long count = gc.getCollectionCount();

            if (count != -1) {
                totalCount += count;
            }
        }

        return totalCount;
    }

    public long getCollectionTime() {

        long totalTime = 0;

        for (GarbageCollectorMXBean gc : garbageCollectors) {

            long time = gc.getCollectionTime();

            if (time != -1) {
                totalTime += time;
            }
        }

        return totalTime;
    }

    public String getGCStatus() {

        long count = getCollectionCount();

        if (count > 1000) {
            return "HIGH GC ACTIVITY";
        } else if (count > 500) {
            return "MEDIUM GC ACTIVITY";
        } else {
            return "NORMAL";
        }
    }
}