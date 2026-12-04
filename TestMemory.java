public class TestMemory {

    public static void main(String[] args) {

        MemoryMonitor monitor = new MemoryMonitor();

        System.out.println("===== LeakWatch Memory Test =====");

        System.out.println("Used Memory: "
                + monitor.toMB(monitor.getUsedMemory()) + " MB");

        System.out.println("Free Memory: "
                + monitor.toMB(monitor.getFreeMemory()) + " MB");

        System.out.println("Total Memory: "
                + monitor.toMB(monitor.getTotalMemory()) + " MB");

        System.out.println("Maximum Memory: "
                + monitor.toMB(monitor.getMaxMemory()) + " MB");

        System.out.printf("Memory Usage: %.2f%%%n",
                monitor.getMemoryUsagePercentage());

        System.out.println("Status: "
                + monitor.getMemoryStatus());
    }
}