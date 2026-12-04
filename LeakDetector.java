import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LeakDetector {

    // Stores recent memory-usage percentages
    private final List<Double> memoryHistory =
            new ArrayList<>();

    // Maximum number of samples to keep
    private static final int MAX_HISTORY = 60;
    private int totalSamples = 0;

    // =========================
    // ADD MEMORY USAGE
    // =========================

    public void addMemoryUsage(double usage) {

    memoryHistory.add(usage);

    totalSamples++;

    if (memoryHistory.size() > MAX_HISTORY) {
        memoryHistory.remove(0);
    }
}

    // =========================
    // MEMORY HISTORY
    // =========================

    public List<Double> getMemoryHistory() {

        return Collections.unmodifiableList(
                memoryHistory
        );
    }

    // =========================
    // CLEAR HISTORY
    // =========================

    public void clearHistory() {

    memoryHistory.clear();

    totalSamples = 0;
}
 // =========================
// SAMPLE COUNT
// =========================

public int getSampleCount() {

    return totalSamples;
}

    // =========================
    // RISK LEVEL
    // =========================

    public String getRiskLevel() {

        int size = memoryHistory.size();

        if (size < 5) {
            return "ANALYZING";
        }

        double current =
                memoryHistory.get(size - 1);

        double oldest =
                memoryHistory.get(
                        Math.max(0, size - 10)
                );

        double increase =
                current - oldest;

        // Critical:
        // Memory is extremely high and
        // continues increasing.
        if (current >= 90 && increase >= 5) {
            return "CRITICAL";
        }

        // High:
        // Sustained increase in memory.
        if (increase >= 8) {
            return "HIGH";
        }

        // Medium:
        // Memory is high or increasing.
        if (current >= 75 || increase >= 4) {
            return "MEDIUM";
        }

        // Low:
        // Memory usage appears stable.
        return "LOW";
    }

    // =========================
    // ANALYSIS
    // =========================

    public String getAnalysis() {

        int size = memoryHistory.size();

        if (size < 5) {

            return
                    "Collecting sufficient memory data..."
                            + "\n\n"
                            + "LeakWatch needs more samples "
                            + "before performing trend analysis.";
        }

        double current =
                memoryHistory.get(size - 1);

        double previous =
                memoryHistory.get(
                        Math.max(0, size - 10)
                );

        double increase =
                current - previous;

        StringBuilder analysis =
                new StringBuilder();

        analysis.append(
                "Memory Trend Analysis\n"
        );

        analysis.append(
                "---------------------\n"
        );

        analysis.append(
                String.format(
                        "Current usage: %.2f%%%n",
                        current
                )
        );

        analysis.append(
                String.format(
                        "Recent change: %+.2f%%%n",
                        increase
                )
        );

        if (increase >= 8) {

            analysis.append(
                    "\nWARNING:\n"
            );

            analysis.append(
                    "Memory usage shows a sustained "
                            + "upward trend.\n"
            );

            analysis.append(
                    "Possible memory leak detected."
            );

        } else if (current >= 75) {

            analysis.append(
                    "\nCAUTION:\n"
            );

            analysis.append(
                    "Memory usage is relatively high.\n"
            );

            analysis.append(
                    "Continue monitoring the application."
            );

        } else {

            analysis.append(
                    "\nSTATUS:\n"
            );

            analysis.append(
                    "Memory usage appears stable.\n"
            );

            analysis.append(
                    "No strong leak pattern detected."
            );
        }

        return analysis.toString();
    }
}