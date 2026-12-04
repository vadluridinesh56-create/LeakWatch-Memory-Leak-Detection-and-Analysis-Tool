import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalTime;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

public class LeakWatchGUI extends JFrame {

    // =========================
    // CORE COMPONENTS
    // =========================

    private final MemoryMonitor memoryMonitor;
    private final GCAnalyzer gcAnalyzer;
    private final LeakDetector leakDetector;

    // =========================
    // LABELS
    // =========================

    private JLabel usedMemoryLabel;
    private JLabel freeMemoryLabel;
    private JLabel totalMemoryLabel;
    private JLabel maxMemoryLabel;
    private JLabel usageLabel;
    private JLabel statusLabel;
    private JLabel riskLabel;
    private JLabel gcCountLabel;
    private JLabel overallStatusLabel;
    private JLabel gcTimeLabel;
    private JLabel sampleCountLabel;

    // =========================
    // GUI COMPONENTS
    // =========================

    private JTextArea analysisArea;
    private MemoryGraphPanel graphPanel;

    private JTable historyTable;
    private DefaultTableModel historyModel;

    // =========================
    // TIMERS
    // =========================

    private Timer timer;
    private Timer leakTestTimer;
    private boolean leakAlertShown = false;

    // =========================
    // MEMORY LEAK TEST DATA
    // =========================

    private final List<byte[]> testMemory =
            new java.util.ArrayList<>();
            private static final int MAX_LEAK_TEST_BLOCKS = 50;

    // =========================
    // CONSTRUCTOR
    // =========================

    public LeakWatchGUI() {

        memoryMonitor = new MemoryMonitor();
        gcAnalyzer = new GCAnalyzer();
        leakDetector = new LeakDetector();

        createGUI();

        updateData();

        startMonitoring();
    }

    // =========================
    // CREATE GUI
    // =========================

    private void createGUI() {

        setTitle(
                "LeakWatch - Memory Leak Detection and Analysis Tool"
        );

        setSize(1150, 800);

        setMinimumSize(
                new Dimension(950, 650)
        );

        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        setLocationRelativeTo(null);

        JPanel mainPanel =
                new JPanel(
                        new BorderLayout(10, 10)
                );

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 12, 12, 12
                )
        );

        // =========================
        // TITLE
        // =========================

        JLabel titleLabel =
                new JLabel(
                        "LeakWatch - Memory Leak Detection and Analysis Tool",
                        SwingConstants.CENTER
                );

        titleLabel.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        24
                )
        );

        mainPanel.add(
                titleLabel,
                BorderLayout.NORTH
        );

        // =========================
        // MEMORY CARDS
        // =========================

        JPanel memoryPanel =
                new JPanel(
        new GridLayout(
        3,
        1,
        5,
        5
)
                );

        memoryPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Memory Monitoring"
                )
        );

        usedMemoryLabel = createValueLabel();
        freeMemoryLabel = createValueLabel();
        totalMemoryLabel = createValueLabel();
        maxMemoryLabel = createValueLabel();
        usageLabel = createValueLabel();
        statusLabel = createValueLabel();
        riskLabel = createValueLabel();
        gcCountLabel = createValueLabel();
        overallStatusLabel = createValueLabel();
        sampleCountLabel = createValueLabel();

        memoryPanel.add(
                createInfoPanel(
                        "Used Memory",
                        usedMemoryLabel
                )
        );

        memoryPanel.add(
                createInfoPanel(
                        "Free Memory",
                        freeMemoryLabel
                )
        );

        memoryPanel.add(
                createInfoPanel(
                        "Total Memory",
                        totalMemoryLabel
                )
        );

        memoryPanel.add(
                createInfoPanel(
                        "Maximum Memory",
                        maxMemoryLabel
                )
        );

        memoryPanel.add(
                createInfoPanel(
                        "Memory Usage",
                        usageLabel
                )
        );

        memoryPanel.add(
                createInfoPanel(
                        "Memory Status",
                        statusLabel
                )
        );

        memoryPanel.add(
                createInfoPanel(
                        "Leak Risk",
                        riskLabel
                )
        );
        memoryPanel.add(
        createInfoPanel(
                "Overall Status",
                overallStatusLabel
        )
);

        memoryPanel.add(
                createInfoPanel(
                        "GC Count",
                        gcCountLabel
                )
        );

        // =========================
        // CENTER PANEL
        // =========================

        JPanel centerPanel =
                new JPanel(
                        new BorderLayout(
                                10,
                                10
                        )
                );

        centerPanel.add(
                memoryPanel,
                BorderLayout.NORTH
        );

        // =========================
        // GRAPH
        // =========================

        graphPanel =
                new MemoryGraphPanel();

        graphPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Live Memory Usage Graph"
                )
        );

        graphPanel.setPreferredSize(
                new Dimension(
                        600,
                        250
                )
        );

        // =========================
        // HISTORY TABLE
        // =========================

        String[] columns = {
                "Time",
                "Used Memory",
                "Usage",
                "GC Count",
                "Status",
                "Risk"
        };

        historyModel =
                new DefaultTableModel(
                        columns,
                        0
                ) {

                    @Override
                    public boolean isCellEditable(
                            int row,
                            int column
                    ) {
                        return false;
                    }
                };

        historyTable =
                new JTable(historyModel);

        historyTable.setRowHeight(24);

        JScrollPane historyScrollPane =
                new JScrollPane(
                        historyTable
                );

        historyScrollPane.setBorder(
                BorderFactory.createTitledBorder(
                        "Monitoring History"
                )
        );

        historyScrollPane.setPreferredSize(
                new Dimension(
                        700,
                        180
                )
        );

        // =========================
        // GRAPH + HISTORY
        // =========================

        JPanel graphHistoryPanel =
                new JPanel(
                        new BorderLayout(
                                5,
                                5
                        )
                );

        graphHistoryPanel.add(
                graphPanel,
                BorderLayout.CENTER
        );

        graphHistoryPanel.add(
                historyScrollPane,
                BorderLayout.SOUTH
        );

        centerPanel.add(
                graphHistoryPanel,
                BorderLayout.CENTER
        );

        // =========================
        // RIGHT PANEL
        // =========================

        JPanel informationPanel =
                new JPanel(
                        new BorderLayout(
                                8,
                                8
                        )
                );

        informationPanel.setPreferredSize(
                new Dimension(
                        300,
                        300
                )
        );

        // =========================
        // GC PANEL
        // =========================

        JPanel gcPanel =
                new JPanel(
        new GridLayout(
        2,
        1,
        5,
        5
)            );

        gcPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Garbage Collection"
                )
        );

        gcTimeLabel =
                createValueLabel();
        sampleCountLabel =
        createValueLabel();

        gcPanel.add(
                createInfoPanel(
                        "GC Count",
                        gcCountLabel
                )
        );
        gcPanel.add(
        createInfoPanel(
                "Samples",
                sampleCountLabel
        )
);

        gcPanel.add(
                createInfoPanel(
                        "GC Time",
                        gcTimeLabel
                )
        );

        informationPanel.add(
                gcPanel,
                BorderLayout.NORTH
        );

        // =========================
        // ANALYSIS
        // =========================

        analysisArea =
                new JTextArea();

        analysisArea.setEditable(false);

        analysisArea.setLineWrap(true);

        analysisArea.setWrapStyleWord(true);

        analysisArea.setFont(
                new Font(
                        "Arial",
                        Font.PLAIN,
                        14
                )
        );

        JScrollPane analysisScroll =
                new JScrollPane(
                        analysisArea
                );

        analysisScroll.setBorder(
                BorderFactory.createTitledBorder(
                        "Leak Analysis"
                )
        );

        informationPanel.add(
                analysisScroll,
                BorderLayout.CENTER
        );

        centerPanel.add(
                informationPanel,
                BorderLayout.EAST
        );

        mainPanel.add(
                centerPanel,
                BorderLayout.CENTER
        );

        // =========================
        // BUTTON PANEL
        // =========================

        JPanel buttonPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                8,
                                5
                        )
                );

        JButton startButton =
                new JButton(
                        "Start Monitoring"
                );

        JButton stopButton =
                new JButton(
                        "Stop Monitoring"
                );

        JButton gcButton =
                new JButton(
                        "Run Garbage Collection"
                );

        JButton saveButton =
                new JButton(
                        "Save Log"
                );
                JButton reportButton =
        new JButton(
                "Export Report"
        );
        JButton csvButton =
        new JButton(
                "Export CSV"
        );

        JButton leakTestButton =
                new JButton(
                        "Test Memory Leak"
                );

        JButton stopLeakButton =
                new JButton(
                        "Stop Leak Test"
                );

        JButton resetButton =
                new JButton(
                        "Reset"
                );

        buttonPanel.add(startButton);
        buttonPanel.add(stopButton);
        buttonPanel.add(gcButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(reportButton);
        buttonPanel.add(csvButton);
        buttonPanel.add(leakTestButton);
        buttonPanel.add(stopLeakButton);
        buttonPanel.add(resetButton);

        mainPanel.add(
                buttonPanel,
                BorderLayout.SOUTH
        );

        // =========================
        // BUTTON EVENTS
        // =========================

        startButton.addActionListener(
                e -> startMonitoring()
        );

        stopButton.addActionListener(
                e -> stopMonitoring()
        );

        gcButton.addActionListener(
                e -> {

                    System.gc();

                    updateData();
                }
        );

        saveButton.addActionListener(
                e -> saveLog()
        );
        reportButton.addActionListener(
        e -> exportReport()
);
        csvButton.addActionListener(
        e -> exportCSV()
);

        leakTestButton.addActionListener(
                e -> startLeakTest()
        );

        stopLeakButton.addActionListener(
                e -> stopLeakTest()
        );

        resetButton.addActionListener(
                e -> resetMonitoring()
        );

        setContentPane(mainPanel);
    }

    // =========================
    // VALUE LABEL
    // =========================

    private JLabel createValueLabel() {

        JLabel label =
                new JLabel(
                        "Loading...",
                        SwingConstants.CENTER
                );

        label.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        16
                )
        );

        return label;
    }

    // =========================
    // INFORMATION PANEL
    // =========================

    private JPanel createInfoPanel(
            String title,
            JLabel valueLabel
    ) {

        JPanel panel =
                new JPanel(
                        new BorderLayout()
                );

        panel.setBorder(
                BorderFactory.createLineBorder(
                        Color.LIGHT_GRAY
                )
        );

        JLabel titleLabel =
                new JLabel(
                        title,
                        SwingConstants.CENTER
                );

        titleLabel.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        12
                )
        );

        panel.add(
                titleLabel,
                BorderLayout.NORTH
        );

        panel.add(
                valueLabel,
                BorderLayout.CENTER
        );

        return panel;
    }

    // =========================
    // START MONITORING
    // =========================

    private void startMonitoring() {

        if (timer != null &&
                timer.isRunning()) {

            return;
        }

        timer =
                new Timer(
                        1000,
                        e -> updateData()
                );

        timer.start();

        analysisArea.setText(
                "Monitoring started.\n\n"
                        + "LeakWatch is continuously "
                        + "checking JVM memory usage."
        );
    }

    // =========================
    // STOP MONITORING
    // =========================

    private void stopMonitoring() {

        if (timer != null) {
            timer.stop();
        }

        analysisArea.setText(
                "Monitoring stopped.\n\n"
                        + "Click Start Monitoring "
                        + "to continue."
        );
    }

    // =========================
    // UPDATE DATA
    // =========================

    private void updateData() {

        long used =
                memoryMonitor.getUsedMemory();

        long free =
                memoryMonitor.getFreeMemory();

        long total =
                memoryMonitor.getTotalMemory();

        long max =
                memoryMonitor.getMaxMemory();

        double usage =
                memoryMonitor
                        .getMemoryUsagePercentage();

        String status =
                memoryMonitor
                        .getMemoryStatus();

        leakDetector.addMemoryUsage(
                usage
        );

        String risk =
        leakDetector.getRiskLevel();

checkLeakAlert(risk);

updateRiskDisplay(
        risk,
        status
);

updateOverallStatus(
        risk,
        status
);

// =========================
// UPDATE MEMORY LABELS
// =========================

usedMemoryLabel.setText(
        memoryMonitor.toMB(used)
                + " MB"
);

freeMemoryLabel.setText(
        memoryMonitor.toMB(free)
                + " MB"
);

totalMemoryLabel.setText(
        memoryMonitor.toMB(total)
                + " MB"
);

maxMemoryLabel.setText(
        memoryMonitor.toMB(max)
                + " MB"
);

usageLabel.setText(
        String.format(
                "%.2f%%",
                usage
        )
);

statusLabel.setText(
        status
);

riskLabel.setText(
        risk
);

// =========================
// GC DATA
// =========================

long gcCount =
        gcAnalyzer.getCollectionCount();

long gcTime =
        gcAnalyzer.getCollectionTime();

gcCountLabel.setText(
        String.valueOf(gcCount)
);

gcTimeLabel.setText(
        gcTime + " ms"
);
sampleCountLabel.setText(
        String.valueOf(
                leakDetector.getSampleCount()
        )
);

// =========================
// ANALYSIS
// =========================

analysisArea.setText(
        leakDetector.getAnalysis()
                + "\n\n"
                + "Current memory usage: "
                + String.format(
                        "%.2f%%",
                        usage
                )
                + "\nMemory status: "
                + status
                + "\nLeak risk: "
                + risk
);

// =========================
// GRAPH
// =========================

graphPanel.setData(
        leakDetector.getMemoryHistory()
);

// =========================
// HISTORY
// =========================

addHistoryRow(
        used,
        usage,
        gcCount,
        status,
        risk
);

}
// =========================
// UPDATE OVERALL STATUS
// =========================



private void updateOverallStatus(
        String risk,
        String status
) {
        overallStatusLabel.setFont(
        new Font(
                "Arial",
                Font.BOLD,
                16
        )
);

    if (risk.equals("CRITICAL")) {

        overallStatusLabel.setText(
                "CRITICAL"
        );

        overallStatusLabel.setForeground(
                Color.RED
        );

    } else if (risk.equals("HIGH")) {

        overallStatusLabel.setText(
                "MEMORY LEAK DETECTED"
        );

        overallStatusLabel.setForeground(
                Color.RED
        );

    } else if (risk.equals("MEDIUM")) {

        overallStatusLabel.setText(
                "WARNING"
        );

        overallStatusLabel.setForeground(
                Color.ORANGE
        );

    } else if (risk.equals("LOW")) {

        overallStatusLabel.setText(
                "SYSTEM NORMAL"
        );

        overallStatusLabel.setForeground(
                Color.GREEN
        );

    } else {

        overallStatusLabel.setText(
                "ANALYZING"
        );

        overallStatusLabel.setForeground(
                Color.GRAY
        );
    }
}
     // =========================
// LEAK ALERT
// =========================

private void checkLeakAlert(String risk) {

    if ((risk.equals("HIGH")
            || risk.equals("CRITICAL"))
            && !leakAlertShown) {

        leakAlertShown = true;

        JOptionPane.showMessageDialog(
                this,
                "Possible memory leak detected!\n\n"
                        + "LeakWatch detected a sustained "
                        + "increase in memory usage.\n\n"
                        + "Risk Level: " + risk,
                "LeakWatch Alert",
                JOptionPane.WARNING_MESSAGE
        );
    }
}

// =========================
// UPDATE RISK COLORS
// =========================

private void updateRiskDisplay(
        String risk,
        String status
) {

    if (risk.equals("CRITICAL")) {

        riskLabel.setForeground(
                Color.RED
        );

    } else if (risk.equals("HIGH")) {

        riskLabel.setForeground(
                Color.ORANGE
        );

    } else if (risk.equals("MEDIUM")) {

        riskLabel.setForeground(
                Color.ORANGE
        );

    } else if (risk.equals("LOW")) {

        riskLabel.setForeground(
                Color.GREEN
        );

    } else {

        riskLabel.setForeground(
                Color.GRAY
        );
    }

    // Status display
    if (status.equalsIgnoreCase("CRITICAL")) {

        statusLabel.setForeground(
                Color.RED
        );

    } else if (
            status.equalsIgnoreCase("WARNING")
    ) {

        statusLabel.setForeground(
                Color.ORANGE
        );

    } else {

        statusLabel.setForeground(
                Color.GREEN
        );
    }
}

    // =========================
    // ADD HISTORY ROW
    // =========================

    private void addHistoryRow(
            long used,
            double usage,
            long gcCount,
            String status,
            String risk
    ) {

        if (historyModel == null) {
            return;
        }

        String time =
                LocalTime.now()
                        .withNano(0)
                        .toString();

        historyModel.addRow(
                new Object[]{
                        time,
                        memoryMonitor.toMB(used)
                                + " MB",
                        String.format(
                                "%.2f%%",
                                usage
                        ),
                        gcCount,
                        status,
                        risk
                }
        );

        // Keep latest 30 rows
        if (historyModel.getRowCount() > 30) {

            historyModel.removeRow(0);
        }

        int lastRow =
                historyTable.getRowCount() - 1;

        if (lastRow >= 0) {

            historyTable.scrollRectToVisible(
                    historyTable.getCellRect(
                            lastRow,
                            0,
                            true
                    )
            );
        }
    }

    // =========================
    // MEMORY LEAK TEST
    // =========================

    private void startLeakTest() {

        if (leakTestTimer != null &&
                leakTestTimer.isRunning()) {

            return;
        }

        analysisArea.setText(
                "Memory leak simulation started.\n\n"
                        + "LeakWatch is intentionally "
                        + "allocating memory.\n\n"
                        + "Watch the memory graph and "
                        + "leak-risk value."
        );

        leakTestTimer =
                new Timer(
                        1000,
                        e -> {

                           try {

    // Stop after approximately 100 MB
    // of test memory allocation.
    if (testMemory.size() >=
            MAX_LEAK_TEST_BLOCKS) {

        leakTestTimer.stop();

        analysisArea.setText(
                "Memory leak simulation completed.\n\n"
                        + "Maximum test allocation reached.\n\n"
                        + "Click Reset or Stop Leak Test "
                        + "to release test memory."
        );

        return;
    }

    // Allocate 2 MB
    // and intentionally keep the reference.
    testMemory.add(
            new byte[
                    2 * 1024 * 1024
            ]
    );

    updateData();

                            } catch (
                                    OutOfMemoryError error
                            ) {

                                leakTestTimer.stop();

                                testMemory.clear();

                                analysisArea.setText(
                                        "Memory limit reached.\n\n"
                                                + "The test was "
                                                + "stopped safely."
                                );
                            }
                        }
                );

        leakTestTimer.start();
    }

    // =========================
    // STOP LEAK TEST
    // =========================

    private void stopLeakTest() {

        if (leakTestTimer != null) {

            leakTestTimer.stop();
        }

        testMemory.clear();

        analysisArea.setText(
                "Memory leak simulation stopped.\n\n"
                        + "Test memory has been released."
        );

        updateData();
    }

    // =========================
    // RESET
    // =========================

    private void resetMonitoring() {

        leakAlertShown = false;

        if (leakTestTimer != null) {

            leakTestTimer.stop();
        }

        testMemory.clear();

        leakDetector.clearHistory();

        if (historyModel != null) {

            historyModel.setRowCount(0);
        }

        analysisArea.setText(
                "LeakWatch has been reset.\n\n"
                        + "Ready for a new monitoring session."
        );

        updateData();
    }

    // =========================
    // SAVE LOG
    // =========================

    private void saveLog() {

        File logDirectory =
                new File("../logs");

        if (!logDirectory.exists()) {

            logDirectory.mkdirs();
        }

        File logFile =
                new File(
                        logDirectory,
                        "leakwatch_log.txt"
                );

        try (
                FileWriter writer =
                        new FileWriter(
                                logFile,
                                true
                        )
        ) {

            writer.write(
                    "==============================\n"
            );

            writer.write(
                    "LeakWatch Monitoring Log\n"
            );

            writer.write(
                    "==============================\n"
            );

            writer.write(
                    "Used Memory: "
                            + usedMemoryLabel.getText()
                            + "\n"
            );

            writer.write(
                    "Memory Usage: "
                            + usageLabel.getText()
                            + "\n"
            );

            writer.write(
                    "Memory Status: "
                            + statusLabel.getText()
                            + "\n"
            );

            writer.write(
                    "Leak Risk: "
                            + riskLabel.getText()
                            + "\n"
            );

            writer.write(
                    "GC Count: "
                            + gcCountLabel.getText()
                            + "\n"
            );

            writer.write(
                    "GC Time: "
                            + gcTimeLabel.getText()
                            + "\n"
            );

            writer.write(
                    "Analysis: "
                            + analysisArea.getText()
                            + "\n\n"
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Log saved successfully!"
            );

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error saving log:\n"
                            + ex.getMessage()
            );
        }
    }
    // =========================
// EXPORT REPORT
// =========================

private void exportReport() {

    File reportDirectory =
            new File("../reports");

    if (!reportDirectory.exists()) {

        reportDirectory.mkdirs();
    }

    String fileName =
            "LeakWatch_Report_"
                    + LocalTime.now()
                            .toString()
                            .replace(":", "-")
                    + ".txt";

    File reportFile =
            new File(
                    reportDirectory,
                    fileName
            );

    try (
            FileWriter writer =
                    new FileWriter(reportFile)
    ) {

        writer.write(
                "====================================\n"
        );

        writer.write(
                "       LEAKWATCH MEMORY REPORT\n"
        );

        writer.write(
                "====================================\n\n"
        );

        writer.write(
                "Generated Time: "
                        + LocalTime.now()
                        + "\n\n"
        );

        writer.write(
                "MEMORY INFORMATION\n"
        );

        writer.write(
                "------------------------------------\n"
        );

        writer.write(
                "Used Memory: "
                        + usedMemoryLabel.getText()
                        + "\n"
        );

        writer.write(
                "Free Memory: "
                        + freeMemoryLabel.getText()
                        + "\n"
        );

        writer.write(
                "Total Memory: "
                        + totalMemoryLabel.getText()
                        + "\n"
        );

        writer.write(
                "Maximum Memory: "
                        + maxMemoryLabel.getText()
                        + "\n"
        );

        writer.write(
                "Memory Usage: "
                        + usageLabel.getText()
                        + "\n"
        );

        writer.write(
                "Memory Status: "
                        + statusLabel.getText()
                        + "\n"
        );

        writer.write(
                "Leak Risk: "
                        + riskLabel.getText()
                        + "\n\n"
        );

        writer.write(
                "GARBAGE COLLECTION\n"
        );

        writer.write(
                "------------------------------------\n"
        );

        writer.write(
                "GC Count: "
                        + gcCountLabel.getText()
                        + "\n"
        );

        writer.write(
                "GC Time: "
                        + gcTimeLabel.getText()
                        + "\n\n"
        );

        writer.write(
                "LEAK ANALYSIS\n"
        );

        writer.write(
                "------------------------------------\n"
        );

        writer.write(
                analysisArea.getText()
                        + "\n\n"
        );

        writer.write(
                "====================================\n"
        );

        writer.write(
                "End of LeakWatch Report\n"
        );

        writer.write(
                "====================================\n"
        );

        JOptionPane.showMessageDialog(
                this,
                "Report exported successfully!\n\n"
                        + reportFile.getAbsolutePath()
        );

    } catch (IOException ex) {

        JOptionPane.showMessageDialog(
                this,
                "Error exporting report:\n"
                        + ex.getMessage()
        );
    }
}
// =========================
// EXPORT CSV
// =========================

private void exportCSV() {

    File csvDirectory =
            new File("../reports");

    if (!csvDirectory.exists()) {
        csvDirectory.mkdirs();
    }

    File csvFile =
            new File(
                    csvDirectory,
                    "LeakWatch_History.csv"
            );

    try (
            FileWriter writer =
                    new FileWriter(csvFile)
    ) {

        // CSV header
        writer.write(
                "Time,Used Memory,Usage,GC Count,Status,Risk\n"
        );

        // Write table rows
        for (
                int row = 0;
                row < historyModel.getRowCount();
                row++
        ) {

            for (
                    int column = 0;
                    column < historyModel.getColumnCount();
                    column++
            ) {

                Object value =
                        historyModel.getValueAt(
                                row,
                                column
                        );

                String text =
                        value == null
                                ? ""
                                : value.toString();

                // Remove commas so CSV remains valid
                text = text.replace(",", " ");

                writer.write(text);

                if (
                        column <
                                historyModel.getColumnCount() - 1
                ) {
                    writer.write(",");
                }
            }

            writer.write("\n");
        }

        JOptionPane.showMessageDialog(
                this,
                "CSV exported successfully!\n\n"
                        + csvFile.getAbsolutePath()
        );

    } catch (IOException ex) {

        JOptionPane.showMessageDialog(
                this,
                "Error exporting CSV:\n"
                        + ex.getMessage()
        );
    }
}

    // =========================
    // MEMORY GRAPH
    // =========================

    private static class MemoryGraphPanel
            extends JPanel {

        private List<Double> data;

        public MemoryGraphPanel() {

            data = List.of();

            setBackground(
                    Color.WHITE
            );
        }

        public void setData(
                List<Double> data
        ) {

            this.data = data;

            repaint();
        }

        @Override
        protected void paintComponent(
                Graphics g
        ) {

            super.paintComponent(g);

            Graphics2D g2 =
                    (Graphics2D) g.create();

            int width =
                    getWidth();

            int height =
                    getHeight();

            int left = 50;
            int right = 20;
            int top = 30;
            int bottom = 40;

            int graphWidth =
                    width - left - right;

            int graphHeight =
                    height - top - bottom;
                g2.setFont(
        new Font(
                "Arial",
                Font.BOLD,
                12
        )
);

g2.drawString(
        "Memory Usage (%)",
        left + 10,
        18
);

            // =========================
            // AXES
            // =========================

            g2.drawLine(
                    left,
                    top,
                    left,
                    height - bottom
            );

            g2.drawLine(
                    left,
                    height - bottom,
                    width - right,
                    height - bottom
            );
            // =========================
// GRID LINES
// =========================

g2.setColor(Color.LIGHT_GRAY);

for (int i = 0; i <= 4; i++) {

    int y =
            top
                    + (i * graphHeight / 4);

    g2.drawLine(
            left,
            y,
            width - right,
            y
    );
}

g2.setColor(Color.BLACK);

            // =========================
            // Y LABELS
            // =========================

            g2.drawString(
                    "100%",
                    5,
                    top + 5
            );

            g2.drawString(
                    "75%",
                    10,
                    top + graphHeight / 4
            );

            g2.drawString(
                    "50%",
                    10,
                    top + graphHeight / 2
            );

            g2.drawString(
                    "25%",
                    10,
                    top + (3 * graphHeight) / 4
            );

            g2.drawString(
                    "0%",
                    15,
                    height - bottom
            );

            // =========================
            // NO DATA
            // =========================

            if (data.size() < 2) {

                g2.drawString(
                        "Collecting memory data...",
                        left + 20,
                        height / 2
                );

                g2.dispose();

                return;
            }

            // =========================
            // GRAPH
            // =========================

            int count =
                    data.size();

            double xStep =
                    (double) graphWidth
                            / (count - 1);

            int previousX =
                    left;

            double firstValue =
                    Math.max(
                            0,
                            Math.min(
                                    100,
                                    data.get(0)
                            )
                    );

            int previousY =
                    height
                            - bottom
                            - (int) (
                            (firstValue / 100.0)
                                    * graphHeight
                    );

            for (
                    int i = 1;
                    i < count;
                    i++
            ) {

                double value =
                        Math.max(
                                0,
                                Math.min(
                                        100,
                                        data.get(i)
                                )
                        );

                int x =
                        left
                                + (int) (
                                i * xStep
                        );

                int y =
                        height
                                - bottom
                                - (int) (
                                (value / 100.0)
                                        * graphHeight
                        );

                g2.drawLine(
                        previousX,
                        previousY,
                        x,
                        y
                );

                previousX = x;

                previousY = y;
            }

            g2.dispose();
        }
    }

    // =========================
    // MAIN
    // =========================

    public static void main(
            String[] args
    ) {

        SwingUtilities.invokeLater(
                () -> {

                    LeakWatchGUI gui =
                            new LeakWatchGUI();

                    gui.setVisible(true);
                }
        );
    }
}

