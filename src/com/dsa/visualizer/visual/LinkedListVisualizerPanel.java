package com.dsa.visualizer.visual;

import com.dsa. visualizer.core.LinkedList;
import com.dsa. visualizer.core.LinkedList.Node;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Enhanced Linked List visualization with animations
 */
public class LinkedListVisualizerPanel extends JPanel {

    private LinkedList list;
    private final float nodeRadius = 35.0f;
    private final float nodeSpacing = 120.0f;
    private final float startX = 150.0f;
    private final float startY = 250.0f;

    private JPanel controlPanel;
    private JLabel statusLabel;
    private JTextField inputField;

    private int highlightedIndex = -1;
    private Node animatingNode = null;
    private float animationProgress = 0;
    private Timer animationTimer;

    private enum AnimationType {
        NONE, INSERT_FRONT, INSERT_BACK, DELETE_FRONT, DELETE_BACK
    }

    private AnimationType currentAnimation = AnimationType. NONE;

    public LinkedListVisualizerPanel() {
        list = new LinkedList();

        // Initialize with some values
        list.insertBack(10);
        list.insertBack(20);
        list.insertBack(30);
        list.insertBack(40);

        setLayout(new BorderLayout());
        setBackground(Colors.BACKGROUND);

        setupUI();

        animationTimer = new Timer(20, e -> updateAnimation());
        animationTimer.start();
    }

    private void setupUI() {
        controlPanel = new JPanel();
        controlPanel.setPreferredSize(new Dimension(200, getHeight()));
        controlPanel.setBackground(Colors.BACKGROUND);
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setBorder(BorderFactory. createEmptyBorder(10, 10, 10, 10));

        addLabel("Linked List Operations", true, 16);
        controlPanel.add(Box.createVerticalStrut(15));

        // Input field
        addLabel("Enter Value:", false, 12);
        inputField = new JTextField("50");
        inputField.setMaximumSize(new Dimension(180, 35));
        inputField.setFont(new Font("Arial", Font. PLAIN, 14));
        inputField.setHorizontalAlignment(JTextField.CENTER);
        controlPanel.add(inputField);
        controlPanel.add(Box.createVerticalStrut(15));

        addSeparator();

        // Insert operations
        addLabel("Insert Operations", true, 12);
        controlPanel.add(Box.createVerticalStrut(8));

        JButton insertFrontBtn = createStyledButton("⬅ Insert Front", Colors.GREEN);
        insertFrontBtn.addActionListener(e -> insertFront());

        JButton insertBackBtn = createStyledButton("Insert Back ➡", Colors.GREEN);
        insertBackBtn.addActionListener(e -> insertBack());

        controlPanel.add(Box.createVerticalStrut(15));
        addSeparator();

        // Delete operations
        addLabel("Delete Operations", true, 12);
        controlPanel.add(Box.createVerticalStrut(8));

        JButton deleteFrontBtn = createStyledButton("⬅ Delete Front", Colors. RED);
        deleteFrontBtn.addActionListener(e -> deleteFront());

        JButton deleteBackBtn = createStyledButton("Delete Back ➡", Colors.RED);
        deleteBackBtn.addActionListener(e -> deleteBack());

        controlPanel.add(Box.createVerticalStrut(15));
        addSeparator();

        // Utility operations
        addLabel("Utilities", true, 12);
        controlPanel.add(Box.createVerticalStrut(8));

        JButton searchBtn = createStyledButton("🔍 Search", Colors. AMBER);
        searchBtn.addActionListener(e -> search());

        JButton traverseBtn = createStyledButton("↔ Traverse", Colors.CYAN);
        traverseBtn.addActionListener(e -> traverse());

        JButton clearBtn = createStyledButton("🗑 Clear All", Colors.BUTTON_NORMAL);
        clearBtn.addActionListener(e -> clearList());

        JButton resetBtn = createStyledButton("↻ Reset", Colors.BUTTON_NORMAL);
        resetBtn.addActionListener(e -> reset());

        controlPanel.add(Box.createVerticalStrut(20));
        addSeparator();

        // Status
        addLabel("Status", true, 12);
        statusLabel = new JLabel("<html>Type:  Singly Linked<br>Size: 4<br>Head: 10</html>");
        statusLabel.setFont(new Font("Arial", Font. PLAIN, 11));
        statusLabel.setForeground(Colors.TEXT_DARK);
        controlPanel.add(statusLabel);

        controlPanel.add(Box.createVerticalStrut(15));

        // Info
        JLabel infoLabel = new JLabel("<html><div style='width:170px'>" +
                "<small><b>Info: </b><br>" +
                "• Click nodes to highlight<br>" +
                "• Arrows show connections<br>" +
                "• NULL marks end of list</small></div></html>");
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        infoLabel.setForeground(Colors. GRAY);
        controlPanel.add(infoLabel);

        add(controlPanel, BorderLayout.WEST);

        // Mouse listener for clicking nodes
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int nodeIndex = getNodeAtPosition(e.getPoint());
                if (nodeIndex >= 0) {
                    highlightedIndex = nodeIndex;
                    repaint();
                }
            }
        });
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
        button.setMaximumSize(new Dimension(180, 38));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setBackground(color);
        button.setForeground(Colors. TEXT_LIGHT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(new Font("Arial", Font. BOLD, 12));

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

        controlPanel.add(button);
        controlPanel.add(Box.createVerticalStrut(8));
        return button;
    }

    private int getInputValue() {
        try {
            return Integer.parseInt(inputField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid integer!",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE);
            return -1;
        }
    }

    private void insertFront() {
        int value = getInputValue();
        if (value != -1) {
            list. insertFront(value);
            highlightedIndex = 0;
            updateStatus();
            repaint();
        }
    }

    private void insertBack() {
        int value = getInputValue();
        if (value != -1) {
            list.insertBack(value);
            highlightedIndex = list. size() - 1;
            updateStatus();
            repaint();
        }
    }

    private void deleteFront() {
        if (! list.isEmpty()) {
            list.deleteFront();
            highlightedIndex = -1;
            updateStatus();
            repaint();
        }
    }

    private void deleteBack() {
        if (!list.isEmpty()) {
            list.deleteBack();
            highlightedIndex = -1;
            updateStatus();
            repaint();
        }
    }

    private void search() {
        int value = getInputValue();
        if (value != -1) {
            Node result = list.search(value);
            if (result != null) {
                // Find index
                Node current = list.getHead();
                int index = 0;
                while (current != null) {
                    if (current == result) {
                        highlightedIndex = index;
                        repaint();
                        JOptionPane.showMessageDialog(this,
                                "Value " + value + " found at position " + index + "! ",
                                "Search Result",
                                JOptionPane. INFORMATION_MESSAGE);
                        return;
                    }
                    current = current.next;
                    index++;
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Value " + value + " not found in the list!",
                        "Search Result",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void traverse() {
        if (list.isEmpty()) {
            JOptionPane.showMessageDialog(this, "List is empty!", "Traverse", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Timer traversalTimer = new Timer(500, null);
        final int[] currentIndex = {0};

        traversalTimer.addActionListener(e -> {
            if (currentIndex[0] < list. size()) {
                highlightedIndex = currentIndex[0];
                currentIndex[0]++;
                repaint();
            } else {
                traversalTimer. stop();
                highlightedIndex = -1;
                repaint();
            }
        });

        traversalTimer.start();
    }

    private void clearList() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to clear the list?",
                "Confirm Clear",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            list.clear();
            highlightedIndex = -1;
            updateStatus();
            repaint();
        }
    }

    private void reset() {
        list.clear();
        list.insertBack(10);
        list.insertBack(20);
        list.insertBack(30);
        list.insertBack(40);
        highlightedIndex = -1;
        updateStatus();
        repaint();
    }

    private void updateAnimation() {
        // Placeholder for future animations
    }

    private int getNodeAtPosition(Point p) {
        Node current = list.getHead();
        int index = 0;

        while (current != null) {
            float x = startX + index * nodeSpacing;
            float y = startY;

            float dx = p.x - x;
            float dy = p.y - y;
            float dist = (float) Math.sqrt(dx * dx + dy * dy);

            if (dist <= nodeRadius) {
                return index;
            }

            current = current.next;
            index++;
        }

        return -1;
    }

    private void updateStatus() {
        String headVal = list.isEmpty() ? "NULL" : String.valueOf(list. getHead().data);
        statusLabel.setText(String.format(
                "<html>Type: <b>Singly Linked</b><br>Size: %d<br>Head: %s</html>",
                list. size(), headVal
        ));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints. KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Draw title
        g2d.setColor(Colors.DARK_BLUE);
        g2d.setFont(new Font("Arial", Font.BOLD, 24));
        g2d.drawString("Singly Linked List Visualization", 250, 50);

        g2d.setFont(new Font("Arial", Font. PLAIN, 14));
        g2d.setColor(Colors. GRAY);
        g2d.drawString("Each node contains data and a pointer to the next node", 250, 75);

        if (list.isEmpty()) {
            g2d.setColor(Colors. GRAY);
            g2d.setFont(new Font("Arial", Font.ITALIC, 18));
            g2d.drawString("List is empty - Add some nodes to visualize!", 350, 300);
            return;
        }

        // Draw HEAD label with arrow
        g2d.setColor(Colors. DARK_BLUE);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.drawString("HEAD", (int)startX - 60, (int)startY + 5);
        drawArrow(g2d, (int)startX - 30, (int)startY, (int) ((int) startX - nodeRadius - 10), (int)startY, Colors.DARK_BLUE, 3);

        // Draw nodes
        Node current = list.getHead();
        int index = 0;

        while (current != null) {
            float x = startX + index * nodeSpacing;
            float y = startY;

            current.x = x;
            current.y = y;

            boolean isHighlighted = (index == highlightedIndex);
            boolean isHead = (index == 0);

            drawNode(g2d, x, y, current. data, isHighlighted, isHead);

            // Draw arrow to next
            if (current.next != null) {
                float nextX = x + nodeSpacing;
                drawArrow(g2d,
                        (int)(x + nodeRadius + 5), (int)y,
                        (int)(nextX - nodeRadius - 5), (int)y,
                        Colors.DARK_BLUE, 2);
            } else {
                // Draw NULL
                g2d.setColor(Colors. RED);
                g2d.setFont(new Font("Arial", Font. BOLD, 14));
                g2d.drawString("NULL", (int)(x + nodeRadius + 15), (int)y + 5);

                // Draw X to indicate end
                int nullX = (int)(x + nodeRadius + 50);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawLine(nullX - 5, (int)y - 5, nullX + 5, (int)y + 5);
                g2d.drawLine(nullX - 5, (int)y + 5, nullX + 5, (int)y - 5);
            }

            current = current.next;
            index++;
        }

        // Draw index labels below nodes
        current = list.getHead();
        index = 0;
        g2d.setFont(new Font("Arial", Font. PLAIN, 11));
        g2d.setColor(Colors. GRAY);

        while (current != null) {
            float x = startX + index * nodeSpacing;
            float y = startY;
            String indexLabel = "Index: " + index;
            FontMetrics fm = g2d.getFontMetrics();
            g2d.drawString(indexLabel, x - fm.stringWidth(indexLabel) / 2, y + nodeRadius + 25);
            current = current.next;
            index++;
        }

        // Draw operations guide
        drawOperationsGuide(g2d);
    }

    private void drawNode(Graphics2D g2d, float x, float y, int value, boolean highlighted, boolean isHead) {
        int cx = (int)(x - nodeRadius);
        int cy = (int)(y - nodeRadius);
        int diameter = (int)(nodeRadius * 2);

        // Shadow
        g2d.setColor(new Color(0, 0, 0, 30));
        g2d.fillOval(cx + 3, cy + 3, diameter, diameter);

        // Node circle with gradient
        Color nodeColor = highlighted ? Colors. YELLOW : (isHead ? Colors.GREEN : Colors.CYAN);
        GradientPaint gradient = new GradientPaint(
                x, y - nodeRadius, nodeColor. brighter(),
                x, y + nodeRadius, nodeColor
        );
        g2d.setPaint(gradient);
        g2d.fillOval(cx, cy, diameter, diameter);

        // Outline
        g2d.setColor(highlighted ? Colors.AMBER : Colors.DARK_BLUE);
        g2d.setStroke(new BasicStroke(highlighted ? 4 : 3));
        g2d.drawOval(cx, cy, diameter, diameter);

        // Value
        g2d.setColor(Colors.TEXT_DARK);
        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        String valueStr = String.valueOf(value);
        FontMetrics fm = g2d.getFontMetrics();
        int textX = (int)(x - fm.stringWidth(valueStr) / 2);
        int textY = (int)(y + fm.getAscent() / 2);
        g2d.drawString(valueStr, textX, textY);

        // "next" pointer label
        g2d.setFont(new Font("Arial", Font. ITALIC, 10));
        g2d.setColor(Colors. GRAY);
        g2d.drawString("next", (int)(x + nodeRadius / 2), (int)(y - nodeRadius - 5));
    }

    private void drawArrow(Graphics2D g2d, int x1, int y1, int x2, int y2, Color color, int thickness) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(thickness));
        g2d.drawLine(x1, y1, x2, y2);

        // Arrowhead
        int arrowSize = 10;
        double angle = Math.atan2(y2 - y1, x2 - x1);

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

    private void drawOperationsGuide(Graphics2D g2d) {
        int guideY = getHeight() - 100;
        int guideX = 250;

        g2d.setColor(Colors. DARK_BLUE);
        g2d.setFont(new Font("Arial", Font.BOLD, 13));
        g2d.drawString("Operations:", guideX, guideY);

        g2d. setFont(new Font("Arial", Font. PLAIN, 11));
        g2d.setColor(Colors.GRAY);

        String[] operations = {
                "• Insert Front: O(1) - Add at beginning",
                "• Insert Back:  O(n) - Traverse to end",
                "• Delete Front: O(1) - Remove first node",
                "• Delete Back:  O(n) - Traverse to end",
                "• Search: O(n) - Linear search through list"
        };

        int yOffset = guideY + 20;
        for (String op : operations) {
            g2d.drawString(op, guideX, yOffset);
            yOffset += 15;
        }
    }
}