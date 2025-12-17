package com.dsa.visualizer.visual;

import com.dsa.visualizer.core.Stack;
import com.dsa. visualizer.core.Queue;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Enhanced Stack and Queue visualization with smooth animations
 */
public class StackQueueVisualizerPanel extends JPanel {

    private Stack<Integer> stack;
    private Queue<Integer> queue;

    private enum Mode {
        STACK("Stack (LIFO)", "Last In, First Out"),
        QUEUE("Queue (FIFO)", "First In, First Out");

        private final String name;
        private final String description;

        Mode(String name, String description) {
            this.name = name;
            this.description = description;
        }

        public String getName() { return name; }
        public String getDescription() { return description; }
    }

    private Mode currentMode = Mode.STACK;

    private final int elementWidth = 100;
    private final int elementHeight = 60;
    private final int stackBaseX = 600;
    private final int stackBaseY = 550;
    private final int queueStartX = 300;
    private final int queueStartY = 300;

    private JPanel controlPanel;
    private JLabel statusLabel;
    private JLabel modeDescLabel;
    private JTextField inputField;

    // Animation state
    private AnimationState animationState = AnimationState.NONE;
    private int animatingValue = 0;
    private float animationProgress = 0;
    private Timer animationTimer;
    private int highlightedIndex = -1;

    private enum AnimationState {
        NONE, PUSH_ENTERING, PUSH_SETTLING, POP_LEAVING,
        ENQUEUE_ENTERING, ENQUEUE_SETTLING, DEQUEUE_LEAVING
    }

    public StackQueueVisualizerPanel() {
        stack = new Stack<>();
        queue = new Queue<>();

        // Initialize with some values
        stack.push(10);
        stack.push(20);
        stack.push(30);

        queue.enqueue(10);
        queue.enqueue(20);
        queue.enqueue(30);

        setLayout(new BorderLayout());
        setBackground(Colors.BACKGROUND);

        setupUI();

        animationTimer = new Timer(20, e -> updateAnimation());
        animationTimer.start();
    }

    private void setupUI() {
        controlPanel = new JPanel();
        controlPanel.setPreferredSize(new Dimension(220, getHeight()));
        controlPanel.setBackground(Colors.BACKGROUND);
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setBorder(BorderFactory. createEmptyBorder(10, 10, 10, 10));

        // Title
        addLabel("Data Structures", true, 16);
        controlPanel.add(Box.createVerticalStrut(15));

        // Mode selection
        ButtonGroup modeGroup = new ButtonGroup();

        JRadioButton stackRadio = new JRadioButton("Stack (LIFO)");
        styleRadioButton(stackRadio, Mode.STACK, true);
        modeGroup. add(stackRadio);
        controlPanel.add(stackRadio);

        JRadioButton queueRadio = new JRadioButton("Queue (FIFO)");
        styleRadioButton(queueRadio, Mode. QUEUE, false);
        modeGroup.add(queueRadio);
        controlPanel.add(queueRadio);

        controlPanel.add(Box.createVerticalStrut(10));

        // Mode description
        modeDescLabel = new JLabel();
        modeDescLabel.setFont(new Font("Arial", Font. ITALIC, 11));
        modeDescLabel. setForeground(Colors. GRAY);
        updateModeDescription();
        controlPanel.add(modeDescLabel);

        controlPanel.add(Box.createVerticalStrut(15));
        addSeparator();

        // Input field
        addLabel("Enter Value:", false, 12);
        inputField = new JTextField("40");
        inputField.setMaximumSize(new Dimension(200, 40));
        inputField.setFont(new Font("Arial", Font. PLAIN, 16));
        inputField.setHorizontalAlignment(JTextField.CENTER);
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Colors. GRAY, 2),
                BorderFactory. createEmptyBorder(5, 10, 5, 10)
        ));
        controlPanel.add(inputField);

        controlPanel.add(Box.createVerticalStrut(15));
        addSeparator();

        // Operations
        addLabel("Operations", true, 14);
        controlPanel.add(Box.createVerticalStrut(10));

        JButton pushEnqueueBtn = createStyledButton("➕ Push / Enqueue", Colors.GREEN);
        pushEnqueueBtn.addActionListener(e -> pushOrEnqueue());

        JButton popDequeueBtn = createStyledButton("➖ Pop / Dequeue", Colors.RED);
        popDequeueBtn.addActionListener(e -> popOrDequeue());

        JButton peekBtn = createStyledButton("👁 Peek / Front", Colors.AMBER);
        peekBtn.addActionListener(e -> peek());

        controlPanel. add(Box.createVerticalStrut(15));
        addSeparator();

        // Utility operations
        addLabel("Utilities", true, 12);
        controlPanel.add(Box.createVerticalStrut(8));

        JButton clearBtn = createStyledButton("🗑 Clear", Colors.BUTTON_NORMAL);
        clearBtn.addActionListener(e -> clear());

        JButton resetBtn = createStyledButton("↻ Reset", Colors.BUTTON_NORMAL);
        resetBtn.addActionListener(e -> reset());

        controlPanel.add(Box.createVerticalStrut(20));
        addSeparator();

        // Status
        addLabel("Status", true, 12);
        statusLabel = new JLabel();
        statusLabel.setFont(new Font("Arial", Font. PLAIN, 11));
        statusLabel.setForeground(Colors.TEXT_DARK);
        updateStatus();
        controlPanel.add(statusLabel);

        controlPanel.add(Box.createVerticalStrut(15));

        // Complexity info
        JLabel complexityLabel = new JLabel();
        complexityLabel.setFont(new Font("Arial", Font. PLAIN, 10));
        complexityLabel.setForeground(Colors.GRAY);
        complexityLabel.setText("<html><div style='width: 190px'>" +
                "<b>Time Complexity:</b><br>" +
                "Push/Enqueue: O(1)<br>" +
                "Pop/Dequeue: O(1)<br>" +
                "Peek/Front: O(1)</div></html>");
        controlPanel.add(complexityLabel);

        add(controlPanel, BorderLayout.WEST);
    }

    private void styleRadioButton(JRadioButton radio, Mode mode, boolean selected) {
        radio.setBackground(Colors.BACKGROUND);
        radio.setFont(new Font("Arial", Font. BOLD, 13));
        radio.setFocusPainted(false);
        radio.setSelected(selected);
        radio.setMaximumSize(new Dimension(200, 30));
        radio.setAlignmentX(Component.LEFT_ALIGNMENT);

        radio.addActionListener(e -> {
            currentMode = mode;
            updateModeDescription();
            updateStatus();
            highlightedIndex = -1;
            repaint();
        });
    }

    private void addLabel(String text, boolean bold, int size) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", bold ? Font.BOLD : Font. PLAIN, size));
        label.setForeground(Colors. DARK_BLUE);
        label.setAlignmentX(Component. LEFT_ALIGNMENT);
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
        button.setMaximumSize(new Dimension(200, 42));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setBackground(color);
        button.setForeground(Colors.TEXT_LIGHT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 13));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });

        controlPanel. add(button);
        controlPanel.add(Box.createVerticalStrut(8));
        return button;
    }

    private void updateModeDescription() {
        modeDescLabel.setText("<html><div style='width:190px'>" +
                currentMode.getDescription() + "</div></html>");
    }

    private int getInputValue() {
        try {
            int value = Integer.parseInt(inputField.getText().trim());
            inputField.setText(String.valueOf(value + 10)); // Auto-increment
            return value;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid integer!",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE);
            return -1;
        }
    }

    private void pushOrEnqueue() {
        if (animationState != AnimationState.NONE) return;

        int value = getInputValue();
        if (value == -1) return;

        if (currentMode == Mode.STACK) {
            if (stack.size() >= 8) {
                JOptionPane. showMessageDialog(this, "Stack is full (max 8 for visualization)!");
                return;
            }
            animatingValue = value;
            animationState = AnimationState.PUSH_ENTERING;
            animationProgress = 0;
        } else {
            if (queue.size() >= 7) {
                JOptionPane. showMessageDialog(this, "Queue is full (max 7 for visualization)!");
                return;
            }
            animatingValue = value;
            animationState = AnimationState.ENQUEUE_ENTERING;
            animationProgress = 0;
        }
    }

    private void popOrDequeue() {
        if (animationState != AnimationState.NONE) return;

        try {
            if (currentMode == Mode.STACK) {
                if (! stack.isEmpty()) {
                    animatingValue = stack.pop();
                    animationState = AnimationState. POP_LEAVING;
                    animationProgress = 0;
                }
            } else {
                if (!queue.isEmpty()) {
                    animatingValue = queue.dequeue();
                    animationState = AnimationState.DEQUEUE_LEAVING;
                    animationProgress = 0;
                }
            }
            updateStatus();
        } catch (Exception ex) {
            JOptionPane. showMessageDialog(this, "Structure is empty!");
        }
    }

    private void peek() {
        try {
            if (currentMode == Mode.STACK) {
                if (!stack.isEmpty()) {
                    int value = stack.top();
                    highlightedIndex = stack.size() - 1;
                    JOptionPane.showMessageDialog(this,
                            "Top element: " + value,
                            "Peek",
                            JOptionPane. INFORMATION_MESSAGE);
                    repaint();
                }
            } else {
                if (!queue. isEmpty()) {
                    int value = queue.front();
                    highlightedIndex = 0;
                    JOptionPane.showMessageDialog(this,
                            "Front element: " + value,
                            "Front",
                            JOptionPane.INFORMATION_MESSAGE);
                    repaint();
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Structure is empty!");
        }
    }

    private void clear() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Clear all elements?",
                "Confirm Clear",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            stack.clear();
            queue.clear();
            highlightedIndex = -1;
            updateStatus();
            repaint();
        }
    }

    private void reset() {
        stack.clear();
        queue.clear();

        stack.push(10);
        stack.push(20);
        stack.push(30);

        queue.enqueue(10);
        queue.enqueue(20);
        queue.enqueue(30);

        highlightedIndex = -1;
        updateStatus();
        repaint();
    }

    private void updateAnimation() {
        if (animationState == AnimationState.NONE) return;

        animationProgress += 0.05f;

        switch (animationState) {
            case PUSH_ENTERING:
                if (animationProgress >= 1.0f) {
                    stack.push(animatingValue);
                    animationState = AnimationState.PUSH_SETTLING;
                    animationProgress = 0;
                    highlightedIndex = stack.size() - 1;
                    updateStatus();
                }
                break;

            case PUSH_SETTLING:
                if (animationProgress >= 0.5f) {
                    animationState = AnimationState. NONE;
                    animationProgress = 0;
                    highlightedIndex = -1;
                }
                break;

            case POP_LEAVING:
                if (animationProgress >= 1.0f) {
                    animationState = AnimationState. NONE;
                    animationProgress = 0;
                }
                break;

            case ENQUEUE_ENTERING:
                if (animationProgress >= 1.0f) {
                    queue.enqueue(animatingValue);
                    animationState = AnimationState.ENQUEUE_SETTLING;
                    animationProgress = 0;
                    highlightedIndex = queue.size() - 1;
                    updateStatus();
                }
                break;

            case ENQUEUE_SETTLING:
                if (animationProgress >= 0.5f) {
                    animationState = AnimationState.NONE;
                    animationProgress = 0;
                    highlightedIndex = -1;
                }
                break;

            case DEQUEUE_LEAVING:
                if (animationProgress >= 1.0f) {
                    animationState = AnimationState.NONE;
                    animationProgress = 0;
                }
                break;
        }

        repaint();
    }

    private void updateStatus() {
        if (currentMode == Mode.STACK) {
            String topStr = stack.isEmpty() ? "NULL" : String.valueOf(stack.top());
            statusLabel.setText(String.format(
                    "<html><b>Mode: </b> Stack<br><b>Size:</b> %d / 8<br><b>Top:</b> %s</html>",
                    stack.size(), topStr
            ));
        } else {
            String frontStr = queue.isEmpty() ? "NULL" : String.valueOf(queue.front());
            String backStr = queue.isEmpty() ? "NULL" : String.valueOf(queue.back());
            statusLabel.setText(String.format(
                    "<html><b>Mode: </b> Queue<br><b>Size:</b> %d / 7<br><b>Front: </b> %s<br><b>Back:</b> %s</html>",
                    queue.size(), frontStr, backStr
            ));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints. KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (currentMode == Mode.STACK) {
            drawStack(g2d);
        } else {
            drawQueue(g2d);
        }
    }

    private void drawStack(Graphics2D g2d) {
        // Draw title
        g2d.setColor(Colors.DARK_BLUE);
        g2d.setFont(new Font("Arial", Font.BOLD, 26));
        g2d.drawString("STACK - Last In, First Out (LIFO)", 300, 50);

        g2d.setFont(new Font("Arial", Font. PLAIN, 14));
        g2d.setColor(Colors. GRAY);
        g2d.drawString("Elements are added and removed from the TOP only", 300, 75);

        // Draw container
        int containerWidth = elementWidth + 30;
        int containerHeight = 450;
        int containerX = stackBaseX - containerWidth / 2;
        int containerY = stackBaseY - containerHeight;

        g2d. setColor(new Color(200, 200, 200, 100));
        g2d.fillRoundRect(containerX, containerY, containerWidth, containerHeight, 10, 10);

        g2d.setColor(Colors. DARK_BLUE);
        g2d.setStroke(new BasicStroke(4));
        g2d.drawRoundRect(containerX, containerY, containerWidth, containerHeight, 10, 10);

        // Draw BOTTOM label
        g2d.setFont(new Font("Arial", Font. BOLD, 14));
        g2d.setColor(Colors.GRAY);
        g2d.drawString("BOTTOM", stackBaseX - 35, stackBaseY + 30);

        // Draw stack elements
        List<Integer> data = stack.getData();
        for (int i = 0; i < data.size(); i++) {
            int x = stackBaseX - elementWidth / 2;
            int y = stackBaseY - (i + 1) * (elementHeight + 8);

            boolean isTop = (i == data.size() - 1);
            boolean isHighlighted = (i == highlightedIndex);

            drawStackElement(g2d, x, y, data.get(i), isHighlighted, isTop, 1.0f);
        }

        // Draw animating element
        if (animationState == AnimationState.PUSH_ENTERING) {
            int targetY = stackBaseY - (data.size() + 1) * (elementHeight + 8);
            int startY = containerY - elementHeight - 30;
            int currentY = (int)(startY + (targetY - startY) * easeInOut(animationProgress));

            drawStackElement(g2d, stackBaseX - elementWidth / 2, currentY,
                    animatingValue, true, true, animationProgress);
        } else if (animationState == AnimationState.POP_LEAVING) {
            int startY = stackBaseY - data.size() * (elementHeight + 8);
            int targetY = containerY - elementHeight - 30;
            int currentY = (int)(startY + (targetY - startY) * easeInOut(animationProgress));
            float alpha = 1.0f - animationProgress;

            drawStackElement(g2d, stackBaseX - elementWidth / 2, currentY,
                    animatingValue, true, true, alpha);
        }

        // Draw TOP label and arrow
        if (! stack.isEmpty() || animationState != AnimationState.NONE) {
            int topY = stackBaseY - data.size() * (elementHeight + 8);

            g2d.setColor(Colors. RED);
            g2d.setFont(new Font("Arial", Font. BOLD, 16));
            g2d.drawString("TOP", stackBaseX + elementWidth / 2 + 25, topY + elementHeight / 2);

            // Arrow
            drawArrow(g2d, stackBaseX + elementWidth / 2 + 20, topY + elementHeight / 2 - 5,
                    stackBaseX + elementWidth / 2 + 5, topY + elementHeight / 2 - 5, Colors.RED);
        }

        // Draw operation arrows
        drawStackOperationGuide(g2d, containerX, containerY);

        // Draw empty message
        if (stack.isEmpty() && animationState == AnimationState. NONE) {
            g2d.setColor(Colors.GRAY);
            g2d.setFont(new Font("Arial", Font.ITALIC, 16));
            g2d.drawString("Stack is empty", stackBaseX - 55, stackBaseY - 200);
        }
    }

    private void drawStackElement(Graphics2D g2d, int x, int y, int value,
                                  boolean highlighted, boolean isTop, float alpha) {
        // Shadow
        g2d.setColor(new Color(0, 0, 0, (int)(30 * alpha)));
        g2d.fillRoundRect(x + 3, y + 3, elementWidth, elementHeight, 10, 10);

        // Element background with gradient
        Color baseColor = highlighted ? Colors.YELLOW : (isTop ? Colors.GREEN : Colors.CYAN);
        GradientPaint gradient = new GradientPaint(
                x, y, new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), (int)(255 * alpha)),
                x, y + elementHeight, new Color(baseColor.darker().getRed(), baseColor.darker().getGreen(),
                baseColor.darker().getBlue(), (int)(255 * alpha))
        );
        g2d.setPaint(gradient);
        g2d.fillRoundRect(x, y, elementWidth, elementHeight, 10, 10);

        // Border
        g2d.setColor(new Color(baseColor.darker().getRed(), baseColor.darker().getGreen(),
                baseColor.darker().getBlue(), (int)(255 * alpha)));
        g2d.setStroke(new BasicStroke(highlighted ? 4 : 3));
        g2d.drawRoundRect(x, y, elementWidth, elementHeight, 10, 10);

        // Value
        g2d.setColor(new Color(Colors.TEXT_DARK. getRed(), Colors.TEXT_DARK.getGreen(),
                Colors.TEXT_DARK.getBlue(), (int)(255 * alpha)));
        g2d.setFont(new Font("Arial", Font.BOLD, 24));
        String valueStr = String.valueOf(value);
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(valueStr, x + (elementWidth - fm.stringWidth(valueStr)) / 2,
                y + (elementHeight + fm.getAscent()) / 2 - 2);
    }

    private void drawStackOperationGuide(Graphics2D g2d, int containerX, int containerY) {
        int guideX = containerX - 200;
        int guideY = containerY + 100;

        g2d.setColor(Colors.GREEN);
        g2d.setFont(new Font("Arial", Font. BOLD, 14));
        g2d.drawString("PUSH ↓", guideX, guideY);

        g2d.setColor(Colors.RED);
        g2d.drawString("POP ↑", guideX, guideY + 80);

        // Draw curved arrows
        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Push arrow
        g2d.setColor(Colors.GREEN);
        drawCurvedArrow(g2d, guideX + 60, guideY - 10, containerX - 20, containerY + 30, true);

        // Pop arrow
        g2d.setColor(Colors.RED);
        drawCurvedArrow(g2d, containerX - 20, containerY + 30, guideX + 60, guideY + 70, false);
    }

    private void drawQueue(Graphics2D g2d) {
        // Draw title
        g2d.setColor(Colors.DARK_BLUE);
        g2d.setFont(new Font("Arial", Font. BOLD, 26));
        g2d.drawString("QUEUE - First In, First Out (FIFO)", 300, 50);

        g2d.setFont(new Font("Arial", Font.PLAIN, 14));
        g2d.setColor(Colors.GRAY);
        g2d.drawString("Elements are added at REAR and removed from FRONT", 300, 75);

        // Draw container
        int containerWidth = 750;
        int containerHeight = elementHeight + 40;
        int containerX = queueStartX - 20;
        int containerY = queueStartY - 20;

        g2d.setColor(new Color(200, 200, 200, 100));
        g2d.fillRoundRect(containerX, containerY, containerWidth, containerHeight, 10, 10);

        g2d.setColor(Colors.DARK_BLUE);
        g2d.setStroke(new BasicStroke(4));
        g2d.drawRoundRect(containerX, containerY, containerWidth, containerHeight, 10, 10);

        // Draw FRONT and REAR labels
        g2d.setFont(new Font("Arial", Font.BOLD, 16));

        g2d.setColor(Colors. RED);
        g2d.drawString("FRONT", containerX - 10, containerY + containerHeight + 25);
        g2d.drawString("(Dequeue)", containerX - 20, containerY + containerHeight + 45);

        g2d.setColor(Colors.GREEN);
        g2d.drawString("REAR", containerX + containerWidth - 40, containerY + containerHeight + 25);
        g2d.drawString("(Enqueue)", containerX + containerWidth - 50, containerY + containerHeight + 45);

        // Draw queue elements
        List<Integer> data = queue.getData();
        for (int i = 0; i < data.size(); i++) {
            int x = queueStartX + i * (elementWidth + 10);
            int y = queueStartY;

            boolean isFront = (i == 0);
            boolean isHighlighted = (i == highlightedIndex);

            drawQueueElement(g2d, x, y, data.get(i), isHighlighted, isFront, 1.0f);

            // Draw arrow between elements
            if (i < data.size() - 1) {
                drawArrow(g2d, x + elementWidth + 2, y + elementHeight / 2,
                        x + elementWidth + 8, y + elementHeight / 2, Colors. DARK_BLUE);
            }
        }

        // Draw animating element
        if (animationState == AnimationState. ENQUEUE_ENTERING) {
            int targetX = queueStartX + data.size() * (elementWidth + 10);
            int startX = containerX + containerWidth + 50;
            int currentX = (int)(startX + (targetX - startX) * easeInOut(animationProgress));

            drawQueueElement(g2d, currentX, queueStartY, animatingValue, true, false, animationProgress);
        } else if (animationState == AnimationState.DEQUEUE_LEAVING) {
            int startX = queueStartX;
            int targetX = containerX - elementWidth - 50;
            int currentX = (int)(startX + (targetX - startX) * easeInOut(animationProgress));
            float alpha = 1.0f - animationProgress;

            drawQueueElement(g2d, currentX, queueStartY, animatingValue, true, true, alpha);
        }

        // Draw operation arrows
        drawQueueOperationGuide(g2d, containerX, containerY, containerWidth);

        // Draw empty message
        if (queue.isEmpty() && animationState == AnimationState. NONE) {
            g2d.setColor(Colors.GRAY);
            g2d.setFont(new Font("Arial", Font.ITALIC, 16));
            g2d.drawString("Queue is empty", queueStartX + 250, queueStartY + 30);
        }
    }

    private void drawQueueElement(Graphics2D g2d, int x, int y, int value,
                                  boolean highlighted, boolean isFront, float alpha) {
        // Shadow
        g2d.setColor(new Color(0, 0, 0, (int)(30 * alpha)));
        g2d.fillRoundRect(x + 3, y + 3, elementWidth, elementHeight, 10, 10);

        // Element background with gradient
        Color baseColor = highlighted ? Colors. YELLOW : (isFront ?  Colors.RED. brighter() : Colors.CYAN);
        GradientPaint gradient = new GradientPaint(
                x, y, new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), (int)(255 * alpha)),
                x, y + elementHeight, new Color(baseColor.darker().getRed(), baseColor.darker().getGreen(),
                baseColor.darker().getBlue(), (int)(255 * alpha))
        );
        g2d.setPaint(gradient);
        g2d.fillRoundRect(x, y, elementWidth, elementHeight, 10, 10);

        // Border
        g2d.setColor(new Color(baseColor.darker().getRed(), baseColor.darker().getGreen(),
                baseColor.darker().getBlue(), (int)(255 * alpha)));
        g2d.setStroke(new BasicStroke(highlighted ? 4 : 3));
        g2d.drawRoundRect(x, y, elementWidth, elementHeight, 10, 10);

        // Value
        g2d. setColor(new Color(Colors. TEXT_DARK.getRed(), Colors.TEXT_DARK.getGreen(),
                Colors.TEXT_DARK.getBlue(), (int)(255 * alpha)));
        g2d.setFont(new Font("Arial", Font.BOLD, 24));
        String valueStr = String. valueOf(value);
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(valueStr, x + (elementWidth - fm. stringWidth(valueStr)) / 2,
                y + (elementHeight + fm.getAscent()) / 2 - 2);
    }

    private void drawQueueOperationGuide(Graphics2D g2d, int containerX, int containerY, int containerWidth) {
        int guideY = containerY - 60;

        g2d.setFont(new Font("Arial", Font. BOLD, 14));

        // Dequeue arrow
        g2d. setColor(Colors.RED);
        g2d.drawString("DEQUEUE", containerX - 10, guideY);
        drawCurvedArrow(g2d, containerX + 50, guideY + 10, containerX + 20, containerY - 10, true);

        // Enqueue arrow
        g2d. setColor(Colors.GREEN);
        g2d.drawString("ENQUEUE", containerX + containerWidth - 70, guideY);
        drawCurvedArrow(g2d, containerX + containerWidth - 70, guideY + 10,
                containerX + containerWidth - 20, containerY - 10, true);
    }

    private void drawArrow(Graphics2D g2d, int x1, int y1, int x2, int y2, Color color) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(x1, y1, x2, y2);

        // Arrowhead
        int arrowSize = 8;
        int[] xPoints = {x2, x2 - arrowSize, x2 - arrowSize};
        int[] yPoints = {y2, y2 - arrowSize / 2, y2 + arrowSize / 2};
        g2d.fillPolygon(xPoints, yPoints, 3);
    }

    private void drawCurvedArrow(Graphics2D g2d, int x1, int y1, int x2, int y2, boolean down) {
        int ctrlX = (x1 + x2) / 2;
        int ctrlY = down ? Math.max(y1, y2) + 30 : Math.min(y1, y2) - 30;

        java.awt.geom.QuadCurve2D curve = new java.awt.geom.QuadCurve2D.Float(x1, y1, ctrlX, ctrlY, x2, y2);
        g2d.draw(curve);

        // Arrowhead at end
        double angle = Math.atan2(y2 - ctrlY, x2 - ctrlX);
        int arrowSize = 10;

        int[] xPoints = {
                x2,
                x2 - (int)(arrowSize * Math.cos(angle - Math.PI / 6)),
                x2 - (int)(arrowSize * Math.cos(angle + Math.PI / 6))
        };
        int[] yPoints = {
                y2,
                y2 - (int)(arrowSize * Math.sin(angle - Math.PI / 6)),
                y2 - (int)(arrowSize * Math.sin(angle + Math.PI / 6))
        };

        g2d.fillPolygon(xPoints, yPoints, 3);
    }

    private float easeInOut(float t) {
        return t < 0.5f ? 2 * t * t : 1 - (float)Math.pow(-2 * t + 2, 2) / 2;
    }
}