package com.dsa. visualizer.visual;

import com.dsa.visualizer.core.AVLTree;
import com.dsa. visualizer.core.AVLTree.Node;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * Enhanced AVL Tree visualization with rotation animations and interactions
 */
public class TreeVisualizerPanel extends JPanel {

    private AVLTree tree;
    private final float nodeRadius = 30.0f;
    private float horizontalSpacing = 80.0f;
    private final float verticalSpacing = 90.0f;

    private JPanel controlPanel;
    private JLabel statusLabel;
    private JTextField inputField;
    private JTextArea rotationLogArea;

    private Node highlightedNode = null;
    private Node searchingNode = null;
    private List<Node> searchPath = new ArrayList<>();
    private int searchPathIndex = -1;

    private String lastRotation = "";
    private Timer rotationDisplayTimer;
    private boolean showRotationMessage = false;

    private Timer searchAnimationTimer;
    private float zoomLevel = 1.0f;
    private Point dragStart = null;
    private float offsetX = 0;
    private float offsetY = 0;

    public TreeVisualizerPanel() {
        tree = new AVLTree();

        // Initialize with some values
        tree.insert(50);
        tree.insert(25);
        tree.insert(75);
        tree.insert(10);
        tree.insert(30);
        tree.insert(60);
        tree.insert(80);

        setLayout(new BorderLayout());
        setBackground(Colors.BACKGROUND);

        setupUI();
        calculatePositions();
        setupMouseListeners();

        rotationDisplayTimer = new Timer(3000, e -> {
            showRotationMessage = false;
            repaint();
        });
        rotationDisplayTimer.setRepeats(false);
    }

    private void setupUI() {
        controlPanel = new JPanel();
        controlPanel.setPreferredSize(new Dimension(240, getHeight()));
        controlPanel.setBackground(Colors.BACKGROUND);
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout. Y_AXIS));
        controlPanel.setBorder(BorderFactory. createEmptyBorder(10, 10, 10, 10));

        // Title
        addLabel("AVL Tree Operations", true, 16);
        controlPanel.add(Box.createVerticalStrut(15));

        // Input section
        addLabel("Enter Value (1-999):", false, 12);
        inputField = new JTextField("100");
        inputField.setMaximumSize(new Dimension(220, 40));
        inputField.setFont(new Font("Arial", Font. PLAIN, 16));
        inputField.setHorizontalAlignment(JTextField.CENTER);
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Colors. GRAY, 2),
                BorderFactory. createEmptyBorder(5, 10, 5, 10)
        ));

        // Add Enter key listener
        inputField.addActionListener(e -> insertValue());

        controlPanel.add(inputField);
        controlPanel.add(Box.createVerticalStrut(15));
        addSeparator();

        // Insert operations
        addLabel("Insert Operations", true, 13);
        controlPanel.add(Box.createVerticalStrut(8));

        JButton insertBtn = createStyledButton("➕ Insert Value", Colors.GREEN);
        insertBtn.addActionListener(e -> insertValue());

        JButton insertRandomBtn = createStyledButton("🎲 Insert Random", Colors.TEAL);
        insertRandomBtn. addActionListener(e -> insertRandom());

        JButton insertMultipleBtn = createStyledButton("➕➕ Insert 5 Random", Colors.CYAN);
        insertMultipleBtn.addActionListener(e -> insertMultiple());

        controlPanel. add(Box.createVerticalStrut(15));
        addSeparator();

        // Delete operations
        addLabel("Delete Operations", true, 13);
        controlPanel.add(Box.createVerticalStrut(8));

        JButton deleteBtn = createStyledButton("➖ Delete Value", Colors.RED);
        deleteBtn.addActionListener(e -> deleteValue());

        JButton deleteRootBtn = createStyledButton("🗑 Delete Root", Colors. PINK);
        deleteRootBtn. addActionListener(e -> deleteRoot());

        controlPanel. add(Box.createVerticalStrut(15));
        addSeparator();

        // Search operations
        addLabel("Search & Traversal", true, 13);
        controlPanel.add(Box. createVerticalStrut(8));

        JButton searchBtn = createStyledButton("🔍 Search", Colors.AMBER);
        searchBtn.addActionListener(e -> searchValue());

        JButton inorderBtn = createStyledButton("📋 Inorder", Colors.BUTTON_NORMAL);
        inorderBtn.addActionListener(e -> showInorder());

        JButton preorderBtn = createStyledButton("📋 Preorder", Colors.BUTTON_NORMAL);
        preorderBtn.addActionListener(e -> showPreorder());

        JButton postorderBtn = createStyledButton("📋 Postorder", Colors.BUTTON_NORMAL);
        postorderBtn.addActionListener(e -> showPostorder());

        controlPanel.add(Box.createVerticalStrut(15));
        addSeparator();

        // Utility operations
        addLabel("Utilities", true, 13);
        controlPanel.add(Box.createVerticalStrut(8));

        JButton clearBtn = createStyledButton("🗑 Clear Tree", Colors.BUTTON_NORMAL);
        clearBtn.addActionListener(e -> clearTree());

        JButton resetBtn = createStyledButton("↻ Reset", Colors.BUTTON_NORMAL);
        resetBtn.addActionListener(e -> reset());

        JButton balanceBtn = createStyledButton("⚖ Show Balance", Colors.BUTTON_NORMAL);
        balanceBtn. addActionListener(e -> {
            showBalanceFactors = !showBalanceFactors;
            repaint();
        });

        controlPanel.add(Box. createVerticalStrut(15));
        addSeparator();

        // Zoom controls
        addLabel("View Controls", true, 13);
        controlPanel.add(Box.createVerticalStrut(8));

        JPanel zoomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        zoomPanel.setBackground(Colors.BACKGROUND);
        zoomPanel.setMaximumSize(new Dimension(220, 40));

        JButton zoomInBtn = new JButton("+");
        styleZoomButton(zoomInBtn);
        zoomInBtn.addActionListener(e -> {
            zoomLevel = Math.min(2.0f, zoomLevel + 0.1f);
            repaint();
        });

        JButton zoomOutBtn = new JButton("-");
        styleZoomButton(zoomOutBtn);
        zoomOutBtn. addActionListener(e -> {
            zoomLevel = Math.max(0.5f, zoomLevel - 0.1f);
            repaint();
        });

        JButton resetViewBtn = new JButton("Reset View");
        resetViewBtn.setFont(new Font("Arial", Font. PLAIN, 11));
        resetViewBtn.setFocusPainted(false);
        resetViewBtn.addActionListener(e -> {
            zoomLevel = 1.0f;
            offsetX = 0;
            offsetY = 0;
            repaint();
        });

        zoomPanel.add(new JLabel("Zoom: "));
        zoomPanel.add(zoomOutBtn);
        zoomPanel. add(zoomInBtn);
        zoomPanel.add(resetViewBtn);
        controlPanel.add(zoomPanel);

        controlPanel.add(Box.createVerticalStrut(15));
        addSeparator();

        // Status section
        addLabel("Tree Statistics", true, 13);
        statusLabel = new JLabel();
        statusLabel.setFont(new Font("Arial", Font. PLAIN, 11));
        statusLabel.setForeground(Colors.TEXT_DARK);
        updateStatus();
        controlPanel.add(statusLabel);

        controlPanel.add(Box.createVerticalStrut(15));
        addSeparator();

        // Rotation log
        addLabel("Recent Rotations", true, 12);
        controlPanel.add(Box.createVerticalStrut(5));

        rotationLogArea = new JTextArea(5, 18);
        rotationLogArea. setEditable(false);
        rotationLogArea.setFont(new Font("Monospaced", Font.PLAIN, 10));
        rotationLogArea. setBackground(new Color(250, 250, 250));
        rotationLogArea.setBorder(BorderFactory.createLineBorder(Colors.GRAY));
        rotationLogArea.setText("No rotations yet");

        JScrollPane scrollPane = new JScrollPane(rotationLogArea);
        scrollPane.setMaximumSize(new Dimension(220, 100));
        controlPanel.add(scrollPane);

        controlPanel.add(Box.createVerticalStrut(15));

        // Info
        JLabel infoLabel = new JLabel("<html><div style='width: 210px'>" +
                "<small><b>AVL Tree Properties:</b><br>" +
                "• Self-balancing BST<br>" +
                "• Height-balanced<br>" +
                "• |BF| ≤ 1 for all nodes<br>" +
                "• O(log n) operations<br><br>" +
                "<b>Controls:</b><br>" +
                "• Drag to pan view<br>" +
                "• Click nodes to highlight<br>" +
                "• Scroll to zoom</small></div></html>");
        infoLabel.setFont(new Font("Arial", Font. PLAIN, 10));
        infoLabel.setForeground(Colors. GRAY);
        controlPanel.add(infoLabel);

        add(controlPanel, BorderLayout. WEST);
    }

    private void addLabel(String text, boolean bold, int size) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", bold ? Font.BOLD : Font. PLAIN, size));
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
        button.setMaximumSize(new Dimension(220, 38));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setBackground(color);
        button.setForeground(Colors.TEXT_LIGHT);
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

    private void styleZoomButton(JButton btn) {
        btn.setPreferredSize(new Dimension(40, 25));
        btn.setFont(new Font("Arial", Font. BOLD, 16));
        btn.setFocusPainted(false);
        btn.setBackground(Colors.BUTTON_NORMAL);
        btn.setForeground(Colors.TEXT_LIGHT);
    }

    private void setupMouseListeners() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dragStart = e.getPoint();

                // Check if clicking on a node
                Node clickedNode = getNodeAtPosition(e.getPoint());
                if (clickedNode != null) {
                    highlightedNode = clickedNode;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                dragStart = null;
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragStart != null) {
                    int dx = e. getX() - dragStart.x;
                    int dy = e.getY() - dragStart.y;
                    offsetX += dx;
                    offsetY += dy;
                    dragStart = e.getPoint();
                    repaint();
                }
            }
        });

        addMouseWheelListener(e -> {
            if (e.getWheelRotation() < 0) {
                zoomLevel = Math.min(2.0f, zoomLevel + 0.1f);
            } else {
                zoomLevel = Math.max(0.5f, zoomLevel - 0.1f);
            }
            repaint();
        });
    }

    private Node getNodeAtPosition(Point p) {
        if (tree.isEmpty()) return null;
        return findNodeAt(tree.getRoot(), p);
    }

    private Node findNodeAt(Node node, Point p) {
        if (node == null) return null;

        float x = (node.x * zoomLevel) + offsetX;
        float y = (node.y * zoomLevel) + offsetY;

        float dx = p.x - x;
        float dy = p.y - y;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);

        if (dist <= nodeRadius * zoomLevel) {
            return node;
        }

        Node leftResult = findNodeAt(node.left, p);
        if (leftResult != null) return leftResult;

        return findNodeAt(node.right, p);
    }

    private int getInputValue() {
        try {
            int value = Integer.parseInt(inputField.getText().trim());
            if (value < 1 || value > 999) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a value between 1 and 999!",
                        "Invalid Input",
                        JOptionPane.WARNING_MESSAGE);
                return -1;
            }
            return value;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid integer!",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE);
            return -1;
        }
    }

    private void insertValue() {
        int value = getInputValue();
        if (value != -1) {
            tree. insert(value);
            calculatePositions();
            highlightedNode = tree.search(value);
            logRotation("Inserted:  " + value);
            updateStatus();
            repaint();

            // Auto-increment input
            inputField.setText(String.valueOf(value + 10));
        }
    }

    private void insertRandom() {
        int value = 1 + (int)(Math.random() * 999);
        tree.insert(value);
        calculatePositions();
        highlightedNode = tree.search(value);
        logRotation("Inserted random: " + value);
        updateStatus();
        repaint();
    }

    private void insertMultiple() {
        for (int i = 0; i < 5; i++) {
            int value = 1 + (int)(Math.random() * 999);
            tree.insert(value);
        }
        calculatePositions();
        logRotation("Inserted 5 random values");
        updateStatus();
        repaint();
    }

    private void deleteValue() {
        int value = getInputValue();
        if (value != -1) {
            if (tree.search(value) != null) {
                tree.delete(value);
                calculatePositions();
                highlightedNode = null;
                logRotation("Deleted: " + value);
                updateStatus();
                repaint();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Value " + value + " not found in tree!",
                        "Not Found",
                        JOptionPane. INFORMATION_MESSAGE);
            }
        }
    }

    private void deleteRoot() {
        if (! tree.isEmpty()) {
            int rootValue = tree.getRoot().data;
            tree.delete(rootValue);
            calculatePositions();
            highlightedNode = null;
            logRotation("Deleted root: " + rootValue);
            updateStatus();
            repaint();
        }
    }

    private void searchValue() {
        int value = getInputValue();
        if (value != -1) {
            searchPath. clear();
            searchPathIndex = 0;

            // Build search path
            Node current = tree.getRoot();
            while (current != null) {
                searchPath.add(current);
                if (value == current.data) {
                    break;
                } else if (value < current.data) {
                    current = current.left;
                } else {
                    current = current.right;
                }
            }

            if (! searchPath.isEmpty() && searchPath.get(searchPath.size() - 1).data == value) {
                // Animate search
                animateSearch();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Value " + value + " not found!",
                        "Search Result",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void animateSearch() {
        if (searchAnimationTimer != null && searchAnimationTimer.isRunning()) {
            searchAnimationTimer.stop();
        }

        searchPathIndex = 0;
        searchAnimationTimer = new Timer(500, null);
        searchAnimationTimer. addActionListener(e -> {
            if (searchPathIndex < searchPath.size()) {
                searchingNode = searchPath.get(searchPathIndex);
                highlightedNode = searchingNode;
                searchPathIndex++;
                repaint();
            } else {
                searchAnimationTimer.stop();
                JOptionPane.showMessageDialog(this,
                        "Value found at depth " + (searchPath.size() - 1) + "!",
                        "Search Complete",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
        searchAnimationTimer.start();
    }

    private void showInorder() {
        if (tree.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tree is empty!");
            return;
        }

        List<Integer> result = new ArrayList<>();
        inorderTraversal(tree.getRoot(), result);

        JOptionPane.showMessageDialog(this,
                "Inorder:  " + result.toString(),
                "Inorder Traversal (Left-Root-Right)",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void inorderTraversal(Node node, List<Integer> result) {
        if (node != null) {
            inorderTraversal(node.left, result);
            result.add(node.data);
            inorderTraversal(node.right, result);
        }
    }

    private void showPreorder() {
        if (tree. isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tree is empty!");
            return;
        }

        List<Integer> result = new ArrayList<>();
        preorderTraversal(tree.getRoot(), result);

        JOptionPane.showMessageDialog(this,
                "Preorder: " + result.toString(),
                "Preorder Traversal (Root-Left-Right)",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void preorderTraversal(Node node, List<Integer> result) {
        if (node != null) {
            result.add(node.data);
            preorderTraversal(node.left, result);
            preorderTraversal(node.right, result);
        }
    }

    private void showPostorder() {
        if (tree.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tree is empty!");
            return;
        }

        List<Integer> result = new ArrayList<>();
        postorderTraversal(tree.getRoot(), result);

        JOptionPane. showMessageDialog(this,
                "Postorder: " + result.toString(),
                "Postorder Traversal (Left-Right-Root)",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void postorderTraversal(Node node, List<Integer> result) {
        if (node != null) {
            postorderTraversal(node.left, result);
            postorderTraversal(node.right, result);
            result.add(node.data);
        }
    }

    private void clearTree() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Clear entire tree?",
                "Confirm Clear",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            tree.clear();
            highlightedNode = null;
            searchPath.clear();
            logRotation("Tree cleared");
            updateStatus();
            repaint();
        }
    }

    private void reset() {
        tree.clear();
        tree.insert(50);
        tree.insert(25);
        tree.insert(75);
        tree.insert(10);
        tree.insert(30);
        tree.insert(60);
        tree.insert(80);

        calculatePositions();
        highlightedNode = null;
        zoomLevel = 1.0f;
        offsetX = 0;
        offsetY = 0;
        logRotation("Tree reset to default");
        updateStatus();
        repaint();
    }

    private void logRotation(String message) {
        String currentLog = rotationLogArea.getText();
        if (currentLog.equals("No rotations yet")) {
            rotationLogArea.setText(message);
        } else {
            rotationLogArea.setText(message + "\n" + currentLog);
        }
    }

    private void calculatePositions() {
        if (tree.getRoot() != null) {
            float rootX = getWidth() / 2.0f - 120;
            float rootY = 120.0f;

            // Adjust spacing based on tree size
            int nodeCount = countNodes(tree.getRoot());
            if (nodeCount > 15) {
                horizontalSpacing = 60.0f;
            } else if (nodeCount > 7) {
                horizontalSpacing = 70.0f;
            } else {
                horizontalSpacing = 80.0f;
            }

            calculatePositionsHelper(tree.getRoot(), rootX, rootY, horizontalSpacing * 4);
        }
    }

    private int countNodes(Node node) {
        if (node == null) return 0;
        return 1 + countNodes(node.left) + countNodes(node.right);
    }

    private void calculatePositionsHelper(Node node, float x, float y, float offset) {
        if (node == null) return;

        node.x = x;
        node.y = y;
        node.targetX = x;
        node. targetY = y;

        float childOffset = offset / 2.0f;

        if (node.left != null) {
            calculatePositionsHelper(node.left, x - offset, y + verticalSpacing, childOffset);
        }
        if (node.right != null) {
            calculatePositionsHelper(node.right, x + offset, y + verticalSpacing, childOffset);
        }
    }

    private void updateStatus() {
        int nodeCount = countNodes(tree.getRoot());
        int height = tree.height();
        String rootVal = tree.isEmpty() ? "NULL" : String.valueOf(tree.getRoot().data);

        statusLabel.setText(String.format(
                "<html><b>Nodes: </b> %d<br><b>Height:</b> %d<br><b>Root:</b> %s<br>" +
                        "<b>Min Height:</b> %d<br><b>Max Height:</b> %d</html>",
                nodeCount, height, rootVal,
                (int)Math.floor(Math.log(nodeCount + 1) / Math.log(2)),
                (int)Math.ceil(1.44 * Math.log(nodeCount + 2) / Math.log(2) - 0.328)
        ));
    }

    private boolean showBalanceFactors = false;

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints. KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Draw title
        g2d.setColor(Colors. DARK_BLUE);
        g2d.setFont(new Font("Arial", Font.BOLD, 26));
        g2d.drawString("AVL Tree Visualization", 280, 40);

        g2d.setFont(new Font("Arial", Font. PLAIN, 14));
        g2d.setColor(Colors. GRAY);
        g2d.drawString("Self-Balancing Binary Search Tree with Automatic Rotations", 280, 65);

        // Show zoom level
        g2d.setFont(new Font("Arial", Font. PLAIN, 11));
        g2d.drawString(String.format("Zoom: %.0f%%", zoomLevel * 100), getWidth() - 100, 30);

        if (tree.isEmpty()) {
            g2d.setColor(Colors. GRAY);
            g2d.setFont(new Font("Arial", Font.ITALIC, 18));
            g2d.drawString("Tree is empty - Insert nodes to visualize!", 400, 300);
            return;
        }

        // Apply transformations
        g2d.translate(offsetX, offsetY);
        g2d.scale(zoomLevel, zoomLevel);

        // Draw edges first
        drawEdges(g2d, tree.getRoot());

        // Draw nodes
        drawNodes(g2d, tree.getRoot());

        // Reset transformations
        g2d.scale(1.0 / zoomLevel, 1.0 / zoomLevel);
        g2d.translate(-offsetX, -offsetY);

        // Draw rotation message
        if (showRotationMessage) {
            drawRotationMessage(g2d);
        }
    }

    private void drawEdges(Graphics2D g2d, Node node) {
        if (node == null) return;

        g2d.setColor(Colors. DARK_BLUE);
        g2d.setStroke(new BasicStroke(2.5f));

        if (node.left != null) {
            // Draw curved line
            drawCurvedEdge(g2d, node.x, node.y + nodeRadius,
                    node.left.x, node.left.y - nodeRadius);
            drawEdges(g2d, node. left);
        }

        if (node.right != null) {
            drawCurvedEdge(g2d, node.x, node.y + nodeRadius,
                    node.right.x, node.right.y - nodeRadius);
            drawEdges(g2d, node.right);
        }
    }

    private void drawCurvedEdge(Graphics2D g2d, float x1, float y1, float x2, float y2) {
        float ctrlX = (x1 + x2) / 2;
        float ctrlY = (y1 + y2) / 2;

        java.awt.geom.QuadCurve2D curve = new java.awt.geom. QuadCurve2D. Float(
                x1, y1, ctrlX, ctrlY, x2, y2
        );
        g2d.draw(curve);
    }

    private void drawNodes(Graphics2D g2d, Node node) {
        if (node == null) return;

        int x = (int)(node.x - nodeRadius);
        int y = (int)(node.y - nodeRadius);
        int diameter = (int)(nodeRadius * 2);

        boolean isHighlighted = (node == highlightedNode);
        boolean isSearching = (node == searchingNode);
        boolean isRoot = (node == tree.getRoot());

        // Shadow
        g2d.setColor(new Color(0, 0, 0, 40));
        g2d.fillOval(x + 3, y + 3, diameter, diameter);

        // Node circle with gradient
        Color nodeColor;
        if (isSearching) {
            nodeColor = Colors.YELLOW;
        } else if (isHighlighted) {
            nodeColor = Colors. AMBER;
        } else if (isRoot) {
            nodeColor = Colors.GREEN;
        } else {
            nodeColor = Colors.CYAN;
        }

        GradientPaint gradient = new GradientPaint(
                node.x, node.y - nodeRadius, nodeColor. brighter(),
                node.x, node.y + nodeRadius, nodeColor
        );
        g2d.setPaint(gradient);
        g2d.fillOval(x, y, diameter, diameter);

        // Outline
        g2d.setColor(isHighlighted || isSearching ? Colors.RED : Colors.DARK_BLUE);
        g2d.setStroke(new BasicStroke(isHighlighted ?  4 : 3));
        g2d.drawOval(x, y, diameter, diameter);

        // Value
        g2d.setColor(Colors.TEXT_DARK);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        String value = String.valueOf(node. data);
        FontMetrics fm = g2d.getFontMetrics();
        int textX = (int)(node.x - fm.stringWidth(value) / 2);
        int textY = (int)(node.y + fm.getAscent() / 2);
        g2d.drawString(value, textX, textY);

        // Balance factor
        if (showBalanceFactors) {
            int leftHeight = node.left != null ? node.left.height : 0;
            int rightHeight = node. right != null ? node.right. height : 0;
            int balance = leftHeight - rightHeight;

            g2d.setFont(new Font("Arial", Font. BOLD, 11));
            Color bfColor = Math.abs(balance) > 1 ? Colors.RED : Colors. GRAY;
            g2d.setColor(bfColor);
            String balanceStr = "BF:" + balance;
            g2d.drawString(balanceStr, (int)(node.x + nodeRadius + 5), (int)node.y - 5);
        }

        // Height label
        g2d.setFont(new Font("Arial", Font. PLAIN, 10));
        g2d.setColor(Colors. GRAY);
        String heightStr = "h:" + node.height;
        g2d.drawString(heightStr, (int)(node.x - fm.stringWidth(heightStr) / 2),
                (int)(node.y + nodeRadius + 15));

        // Recursively draw children
        drawNodes(g2d, node. left);
        drawNodes(g2d, node.right);
    }

    private void drawRotationMessage(Graphics2D g2d) {
        g2d.setColor(new Color(255, 0, 0, 200));
        g2d.setFont(new Font("Arial", Font.BOLD, 20));
        FontMetrics fm = g2d. getFontMetrics();
        int msgWidth = fm.stringWidth(lastRotation);
        g2d.drawString(lastRotation, (getWidth() - msgWidth) / 2, 100);
    }
}