public class MemoryMonitor 
{

    private final Runtime runtime;

    public MemoryMonitor() {
        runtime = Runtime.getRuntime();
    }

    public long getUsedMemory() {
        return runtime.totalMemory() - runtime.freeMemory();
    }

    public long getFreeMemory() {
        return runtime.freeMemory();
    }

    public long getTotalMemory() {
        return runtime.totalMemory();
    }

    public long getMaxMemory() {
        return runtime.maxMemory();
    }

    public double getMemoryUsagePercentage() {
        long used = getUsedMemory();
        long max = getMaxMemory();

        if (max == 0) {
            return 0;
        }

        return ((double) used / max) * 100;
    }

    public String getMemoryStatus() {
        double usage = getMemoryUsagePercentage();

        if (usage >= 90) {
            return "CRITICAL";
        } else if (usage >= 75) {
            return "HIGH";
        } else if (usage >= 50) {
            return "MEDIUM";
        } else {
            return "LOW";
        }
    }

    public long toMB(long bytes) {
        return bytes / (1024 * 1024);
    }
}