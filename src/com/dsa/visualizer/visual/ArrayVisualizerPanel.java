package com.dsa. visualizer.visual;

import com.dsa.visualizer.core.Array;
import com.dsa. visualizer.core.Array.SwapOperation;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Enhanced Array sorting visualization panel with better animations
 */
public class ArrayVisualizerPanel extends JPanel {

    private Array array;
    private Array originalArray; // Store original for reset
    private List<SwapOperation> operations;
    private int currentOpIndex = 0;
    private boolean isSorting = false;
    private boolean isPaused = false;

    private int compareIdx1 = -1;
    private int compareIdx2 = -1;
    private int sortedUpTo = -1; // For visualizing sorted portion

    private final int barWidth = 12;
    private final int arrayOffsetX = 250;
    private final int arrayOffsetY = 100;

    private JPanel controlPanel;
    private JLabel statusLabel;
    private JLabel algorithmDescLabel;
    private JSlider speedSlider;
    private JSlider sizeSlider;

    private Timer animationTimer;
    private int animationDelay = 50; // ms

    private enum SortAlgorithm {
        BUBBLE("Bubble Sort", "O(n²) - Compares adjacent elements"),
        SELECTION("Selection Sort", "O(n²) - Finds minimum element"),
        INSERTION("Insertion Sort", "O(n²) - Builds sorted array"),
        QUICK("Quick Sort", "O(n log n) - Divide and conquer"),
        MERGE("Merge Sort", "O(n log n) - Divide and merge");

        private final String name;
        private final String description;

        SortAlgorithm(String name, String description) {
            this.name = name;
            this.description = description;
        }

        public String getName() { return name; }
        public String getDescription() { return description; }
    }

    private SortAlgorithm currentAlgorithm = SortAlgorithm.BUBBLE;

    public ArrayVisualizerPanel() {
        array = Array.random(50, 5, 100);
        originalArray = new Array(array.getData());

        setLayout(new BorderLayout());
        setBackground(Colors.BACKGROUND);

        setupUI();

        animationTimer = new Timer(animationDelay, e -> updateAnimation());
        animationTimer.start();
    }

    private void setupUI() {
        controlPanel = new JPanel();
        controlPanel.setPreferredSize(new Dimension(200, getHeight()));
        controlPanel.setBackground(Colors.BACKGROUND);
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout. Y_AXIS));
        controlPanel.setBorder(BorderFactory. createEmptyBorder(10, 10, 10, 10));

        // Title
        addLabel("Sorting Algorithms", true, 16);
        controlPanel.add(Box.createVerticalStrut(10));

        // Algorithm buttons with enhanced styling
        for (SortAlgorithm algo : SortAlgorithm. values()) {
            addAlgorithmButton(algo);
        }

        controlPanel.add(Box.createVerticalStrut(20));
        addSeparator();

        // Controls section
        addLabel("Controls", true, 14);
        controlPanel.add(Box.createVerticalStrut(10));

        JButton sortBtn = createStyledButton("▶ Sort", Colors.GREEN);
        sortBtn.addActionListener(e -> {
            if (! isSorting) {
                startSort();
            } else if (isPaused) {
                resumeSort();
            }
        });
        controlPanel. add(sortBtn);

        JButton pauseBtn = createStyledButton("⏸ Pause", Colors.AMBER);
        pauseBtn.addActionListener(e -> pauseSort());
        controlPanel. add(pauseBtn);

        JButton stopBtn = createStyledButton("⏹ Stop", Colors.RED);
        stopBtn.addActionListener(e -> stopSort());
        controlPanel.add(stopBtn);

        JButton randomBtn = createStyledButton("🎲 Randomize", Colors.BUTTON_NORMAL);
        randomBtn.addActionListener(e -> randomize());
        controlPanel.add(randomBtn);

        JButton resetBtn = createStyledButton("↻ Reset", Colors.BUTTON_NORMAL);
        resetBtn.addActionListener(e -> reset());
        controlPanel.add(resetBtn);

        controlPanel.add(Box.createVerticalStrut(20));
        addSeparator();

        // Speed control
        addLabel("Animation Speed", true, 12);
        speedSlider = new JSlider(1, 100, 50);
        speedSlider.setBackground(Colors.BACKGROUND);
        speedSlider.addChangeListener(e -> {
            int value = speedSlider.getValue();
            animationDelay = 101 - value; // Inverse:  higher value = faster
            animationTimer.setDelay(animationDelay);
        });
        controlPanel.add(speedSlider);

        JPanel speedLabels = new JPanel(new BorderLayout());
        speedLabels. setBackground(Colors.BACKGROUND);
        speedLabels.add(new JLabel("Slow"), BorderLayout.WEST);
        speedLabels.add(new JLabel("Fast"), BorderLayout.EAST);
        controlPanel.add(speedLabels);

        controlPanel.add(Box.createVerticalStrut(15));

        // Array size control
        addLabel("Array Size", true, 12);
        sizeSlider = new JSlider(10, 100, 50);
        sizeSlider.setBackground(Colors.BACKGROUND);
        sizeSlider.addChangeListener(e -> {
            if (! isSorting) {
                int size = sizeSlider.getValue();
                array = Array.random(size, 5, 100);
                originalArray = new Array(array.getData());
                repaint();
            }
        });
        controlPanel.add(sizeSlider);

        JLabel sizeLabel = new JLabel("50 elements", SwingConstants.CENTER);
        sizeLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        sizeSlider.addChangeListener(e ->
                sizeLabel.setText(sizeSlider.getValue() + " elements"));
        controlPanel.add(sizeLabel);

        controlPanel.add(Box.createVerticalStrut(20));
        addSeparator();

        // Status
        addLabel("Status", true, 12);
        statusLabel = new JLabel("<html>Ready<br>Comparisons: 0<br>Swaps: 0</html>");
        statusLabel.setFont(new Font("Arial", Font. PLAIN, 11));
        statusLabel.setForeground(Colors.TEXT_DARK);
        controlPanel.add(statusLabel);

        controlPanel.add(Box.createVerticalStrut(15));

        // Algorithm description
        algorithmDescLabel = new JLabel();
        algorithmDescLabel.setFont(new Font("Arial", Font.ITALIC, 10));
        algorithmDescLabel.setForeground(Colors. GRAY);
        updateAlgorithmDescription();
        controlPanel.add(algorithmDescLabel);

        add(controlPanel, BorderLayout.WEST);
    }

    private void addLabel(String text, boolean bold, int size) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(Colors. DARK_BLUE);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.add(label);
    }

    private void addSeparator() {
        JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        separator.setForeground(Colors.GRAY);
        controlPanel.add(separator);
        controlPanel.add(Box.createVerticalStrut(10));
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(180, 40));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setBackground(color);
        button.setForeground(Colors.TEXT_LIGHT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(new Font("Arial", Font. BOLD, 13));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            Color originalColor = color;

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button. setBackground(originalColor);
            }
        });

        controlPanel.add(button);
        controlPanel.add(Box.createVerticalStrut(8));
        return button;
    }

    private void addAlgorithmButton(SortAlgorithm algo) {
        JButton button = new JButton(algo.getName());
        button.setMaximumSize(new Dimension(180, 35));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font. PLAIN, 12));

        // Style based on selection
        updateButtonStyle(button, algo == currentAlgorithm);

        button.addActionListener(e -> {
            if (!isSorting) {
                currentAlgorithm = algo;
                updateAlgorithmDescription();
                updateAllAlgorithmButtons();
            }
        });

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (currentAlgorithm != algo && !isSorting) {
                    button.setBackground(Colors.BUTTON_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                updateButtonStyle(button, currentAlgorithm == algo);
            }
        });

        controlPanel.add(button);
        controlPanel.add(Box.createVerticalStrut(5));
    }

    private void updateButtonStyle(JButton button, boolean selected) {
        if (selected) {
            button. setBackground(Colors.BUTTON_ACTIVE);
            button.setForeground(Colors.TEXT_LIGHT);
            button.setBorder(BorderFactory.createLineBorder(Colors.DARK_BLUE, 2));
        } else {
            button.setBackground(Colors.BUTTON_NORMAL);
            button. setForeground(Colors.TEXT_LIGHT);
            button.setBorder(BorderFactory.createEmptyBorder());
        }
    }

    private void updateAllAlgorithmButtons() {
        Component[] components = controlPanel.getComponents();
        int algoIndex = 0;
        for (Component comp : components) {
            if (comp instanceof JButton) {
                JButton btn = (JButton) comp;
                if (algoIndex < SortAlgorithm.values().length) {
                    SortAlgorithm algo = SortAlgorithm.values()[algoIndex];
                    if (btn.getText().equals(algo.getName())) {
                        updateButtonStyle(btn, currentAlgorithm == algo);
                        algoIndex++;
                    }
                }
            }
        }
    }

    private void updateAlgorithmDescription() {
        algorithmDescLabel.setText("<html><div style='width: 160px'>" +
                currentAlgorithm.getDescription() + "</div></html>");
    }

    private void startSort() {
        if (isSorting) return;

        // Create a copy to sort
        Array sortArray = new Array(array.getData());

        switch (currentAlgorithm) {
            case BUBBLE:
                operations = sortArray.bubbleSort();
                break;
            case SELECTION:
                operations = sortArray.selectionSort();
                break;
            case INSERTION:
                operations = sortArray.insertionSort();
                break;
            case QUICK:
                operations = sortArray.quickSort();
                break;
            case MERGE:
                operations = sortArray.bubbleSort(); // Fallback
                break;
        }

        array = sortArray;
        currentOpIndex = 0;
        isSorting = true;
        isPaused = false;
        sortedUpTo = -1;
        updateStatus();
    }

    private void pauseSort() {
        isPaused = true;
    }

    private void resumeSort() {
        isPaused = false;
    }

    private void stopSort() {
        isSorting = false;
        isPaused = false;
        compareIdx1 = -1;
        compareIdx2 = -1;
        sortedUpTo = -1;
        operations = null;
        currentOpIndex = 0;
        updateStatus();
        repaint();
    }

    private void updateAnimation() {
        if (!isSorting || isPaused || operations == null) return;

        if (currentOpIndex < operations.size()) {
            SwapOperation op = operations.get(currentOpIndex);

            compareIdx1 = op.index1;
            compareIdx2 = op.index2;

            // Track sorted portion for bubble sort
            if (currentAlgorithm == SortAlgorithm.BUBBLE) {
                if (op.type == SwapOperation.Type.SWAP && op.index2 == array.size() - 1) {
                    sortedUpTo = Math.max(sortedUpTo, op.index2);
                }
            }

            currentOpIndex++;
            updateStatus();
            repaint();
        } else {
            // Sorting complete
            isSorting = false;
            compareIdx1 = -1;
            compareIdx2 = -1;
            sortedUpTo = array.size();
            updateStatus();

            // Victory animation
            animateSortComplete();
        }
    }

    private void animateSortComplete() {
        Timer victoryTimer = new Timer(50, null);
        final int[] currentBar = {0};

        victoryTimer.addActionListener(e -> {
            if (currentBar[0] < array.size()) {
                sortedUpTo = currentBar[0];
                currentBar[0]++;
                repaint();
            } else {
                victoryTimer.stop();
            }
        });

        victoryTimer.start();
    }

    private void randomize() {
        if (! isSorting) {
            int size = sizeSlider.getValue();
            array = Array.random(size, 5, 100);
            originalArray = new Array(array. getData());
            operations = null;
            currentOpIndex = 0;
            compareIdx1 = -1;
            compareIdx2 = -1;
            sortedUpTo = -1;
            updateStatus();
            repaint();
        }
    }

    private void reset() {
        if (!isSorting) {
            array = new Array(originalArray.getData());
            operations = null;
            currentOpIndex = 0;
            compareIdx1 = -1;
            compareIdx2 = -1;
            sortedUpTo = -1;
            updateStatus();
            repaint();
        }
    }

    private void updateStatus() {
        int comparisons = 0;
        int swaps = 0;

        if (operations != null) {
            for (int i = 0; i < currentOpIndex && i < operations.size(); i++) {
                SwapOperation op = operations.get(i);
                if (op.type == SwapOperation.Type.COMPARE) {
                    comparisons++;
                } else {
                    swaps++;
                }
            }
        }

        String status = isSorting ? (isPaused ? "Paused" : "Sorting... ") :
                (operations != null && currentOpIndex >= operations.size() ? "Complete!" : "Ready");

        statusLabel. setText(String.format(
                "<html><b>%s</b><br>Comparisons: %d<br>Swaps: %d<br>Progress: %d%%</html>",
                status, comparisons, swaps,
                operations != null ? (currentOpIndex * 100 / Math.max(1, operations.size())) : 0
        ));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints. KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw title
        g2d.setColor(Colors.DARK_BLUE);
        g2d.setFont(new Font("Arial", Font.BOLD, 24));
        g2d.drawString("Array Sorting Visualization", arrayOffsetX, 40);

        // Draw current algorithm
        g2d.setFont(new Font("Arial", Font. PLAIN, 14));
        g2d.setColor(Colors.GRAY);
        g2d.drawString("Algorithm: " + currentAlgorithm.getName(), arrayOffsetX, 65);

        drawBars(g2d);
        drawLegend(g2d);
    }

    private void drawBars(Graphics2D g2d) {
        if (array. isEmpty()) return;

        int maxVal = 0;
        for (int i = 0; i < array.size(); i++) {
            maxVal = Math.max(maxVal, array.get(i));
        }

        int displayHeight = getHeight() - arrayOffsetY - 120;
        int displayWidth = getWidth() - arrayOffsetX - 50;
        int actualBarWidth = Math.min(barWidth, displayWidth / array.size() - 2);

        for (int i = 0; i < array.size(); i++) {
            int barHeight = (int) ((double) array.get(i) / maxVal * displayHeight);
            int x = arrayOffsetX + i * (actualBarWidth + 2);
            int y = arrayOffsetY + displayHeight - barHeight;

            // Determine color
            Color barColor;
            if (sortedUpTo >= 0 && i > sortedUpTo) {
                barColor = Colors.GREEN; // Sorted
            } else if (i == compareIdx1 || i == compareIdx2) {
                barColor = i == compareIdx1 ? Colors. RED : Colors.YELLOW; // Being compared
            } else if (isSorting) {
                barColor = Colors. CYAN; // Unsorted during sort
            } else {
                barColor = Colors.DARK_BLUE; // Default
            }

            // Draw bar with gradient
            GradientPaint gradient = new GradientPaint(
                    x, y, barColor,
                    x, y + barHeight, barColor. darker()
            );
            g2d.setPaint(gradient);
            g2d.fillRect(x, y, actualBarWidth, barHeight);

            // Draw outline
            g2d.setColor(barColor. darker());
            g2d.drawRect(x, y, actualBarWidth, barHeight);

            // Draw value on top if bars are wide enough
            if (actualBarWidth >= 20 && array.size() <= 30) {
                g2d. setColor(Colors.TEXT_DARK);
                g2d.setFont(new Font("Arial", Font.PLAIN, 9));
                String valueStr = String.valueOf(array.get(i));
                FontMetrics fm = g2d. getFontMetrics();
                int textX = x + (actualBarWidth - fm.stringWidth(valueStr)) / 2;
                g2d.drawString(valueStr, textX, y - 3);
            }
        }
    }

    private void drawLegend(Graphics2D g2d) {
        int legendY = getHeight() - 60;
        int legendX = arrayOffsetX;

        String[] labels = {"Unsorted", "Comparing", "Swapping", "Sorted"};
        Color[] colors = {Colors.DARK_BLUE, Colors.RED, Colors.YELLOW, Colors. GREEN};

        g2d.setFont(new Font("Arial", Font. PLAIN, 12));

        for (int i = 0; i < labels.length; i++) {
            int x = legendX + i * 150;

            // Draw color box
            g2d.setColor(colors[i]);
            g2d.fillRect(x, legendY, 20, 20);
            g2d.setColor(colors[i].darker());
            g2d.drawRect(x, legendY, 20, 20);

            // Draw label
            g2d.setColor(Colors.TEXT_DARK);
            g2d.drawString(labels[i], x + 25, legendY + 15);
        }
    }
}