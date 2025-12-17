package com.dsa.visualizer.visual;

import com.dsa.visualizer.core.Graph;
import com.dsa.visualizer.core.Graph.Edge;
import com.dsa.visualizer.core.Graph.GraphNode;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * Graph visualization panel with traversal animations
 */
public class GraphVisualizerPanel extends JPanel {

    private Graph graph;
    private final float nodeRadius = 30.0f;

    private Set<Integer> visitedNodes;
    private List<Integer> traversalOrder;
    private int currentTraversalIndex = 0;
    private boolean isTraversing = false;
    private int currentNode = -1;

    private enum Algorithm {
        BFS, DFS
    }

    private Algorithm currentAlgorithm = Algorithm. BFS;

    private JPanel controlPanel;
    private JLabel statusLabel;

    private Integer draggedNode = null;

    public GraphVisualizerPanel() {
        graph = new Graph(false); // Undirected
        visitedNodes = new HashSet<>();
        traversalOrder = new ArrayList<>();

        setLayout(new BorderLayout());
        setBackground(Colors.BACKGROUND);

        setupUI();
        generateSampleGraph();
        setupMouseListeners();

        // Animation timer
        Timer animationTimer = new Timer(500, e -> updateAnimation());
        animationTimer. start();
    }

    private void setupUI() {
        controlPanel = new JPanel();
        controlPanel.setPreferredSize(new Dimension(180, getHeight()));
        controlPanel. setBackground(Colors.BACKGROUND);
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));

        addLabel("Graph Traversal", true);
        addAlgorithmButton("BFS Traversal", Algorithm.BFS);
        addAlgorithmButton("DFS Traversal", Algorithm. DFS);

        controlPanel.add(Box. createVerticalStrut(20));

        addLabel("Controls", true);
        addButton("Start Traversal", e -> startTraversal(), Colors.GREEN);
        addButton("Reset", e -> reset());
        addButton("New Graph", e -> generateSampleGraph());

        controlPanel.add(Box.createVerticalStrut(20));

        statusLabel = new JLabel("<html>Algorithm: BFS<br>Nodes:  8<br>Visited: 0</html>");
        statusLabel. setFont(new Font("Arial", Font.PLAIN, 12));
        controlPanel.add(statusLabel);

        controlPanel.add(Box.createVerticalStrut(20));

        JLabel infoLabel = new JLabel("<html><small>Drag nodes to rearrange<br>" +
                "Click Start Traversal to animate</small></html>");
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        infoLabel. setForeground(Colors. GRAY);
        controlPanel.add(infoLabel);

        add(controlPanel, BorderLayout.WEST);
    }

    private void addLabel(String text, boolean bold) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", bold ? Font.BOLD : Font. PLAIN, 14));
        label.setForeground(Colors.DARK_BLUE);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.add(label);
        controlPanel.add(Box.createVerticalStrut(5));
    }

    private void addButton(String text, ActionListener listener) {
        addButton(text, listener, Colors. BUTTON_NORMAL);
    }

    private void addButton(String text, ActionListener listener, Color color) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(160, 35));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setBackground(color);
        button.setForeground(Colors.TEXT_LIGHT);
        button.setFocusPainted(false);
        button.addActionListener(listener);
        controlPanel. add(button);
        controlPanel.add(Box.createVerticalStrut(5));
    }

    private void addAlgorithmButton(String text, Algorithm algo) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(160, 35));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setFocusPainted(false);
        button.addActionListener(e -> {
            currentAlgorithm = algo;
            updateStatus();
        });
        controlPanel.add(button);
        controlPanel.add(Box.createVerticalStrut(5));
    }

    private void setupMouseListeners() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                draggedNode = getNodeAtPosition(e.getPoint());
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                draggedNode = null;
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (draggedNode != null) {
                    GraphNode node = graph.getNodes().get(draggedNode);
                    if (node != null) {
                        node.x = e.getX();
                        node.y = e.getY();
                        node.targetX = e.getX();
                        node.targetY = e.getY();
                        repaint();
                    }
                }
            }
        });
    }

    private Integer getNodeAtPosition(Point p) {
        for (Map.Entry<Integer, GraphNode> entry : graph.getNodes().entrySet()) {
            GraphNode node = entry.getValue();
            float dx = p.x - node.x;
            float dy = p. y - node.y;
            float dist = (float) Math.sqrt(dx * dx + dy * dy);

            if (dist <= nodeRadius) {
                return entry.getKey();
            }
        }
        return null;
    }

    private void startTraversal() {
        if (isTraversing) return;
        if (graph.nodeCount() == 0) return;

        visitedNodes.clear();
        traversalOrder.clear();
        currentTraversalIndex = 0;

        int startNode = graph.getNodes().keySet().iterator().next();

        switch (currentAlgorithm) {
            case BFS:
                traversalOrder = graph.bfs(startNode);
                break;
            case DFS:
                traversalOrder = graph.dfs(startNode);
                break;
        }

        isTraversing = true;
        updateStatus();
    }

    private void updateAnimation() {
        if (!isTraversing) return;

        if (currentTraversalIndex < traversalOrder.size()) {
            currentNode = traversalOrder.get(currentTraversalIndex);
            visitedNodes.add(currentNode);
            currentTraversalIndex++;
            updateStatus();
            repaint();
        } else {
            isTraversing = false;
            currentNode = -1;
        }
    }

    private void reset() {
        visitedNodes.clear();
        traversalOrder.clear();
        currentTraversalIndex = 0;
        isTraversing = false;
        currentNode = -1;
        updateStatus();
        repaint();
    }

    private void generateSampleGraph() {
        graph.clear();
        visitedNodes.clear();
        traversalOrder.clear();
        currentTraversalIndex = 0;
        isTraversing = false;
        currentNode = -1;

        // Create sample graph
        for (int i = 0; i < 8; i++) {
            graph.addNode(i);
        }

        // Add edges
        graph.addEdge(0, 1, 1);
        graph.addEdge(0, 2, 1);
        graph.addEdge(1, 3, 1);
        graph.addEdge(1, 4, 1);
        graph.addEdge(2, 5, 1);
        graph.addEdge(2, 6, 1);
        graph.addEdge(3, 7, 1);
        graph.addEdge(4, 7, 1);
        graph.addEdge(5, 6, 1);

        // Calculate circular layout
        float centerX = (getWidth() / 2.0f + 100.0f) ;
        float centerY = getHeight() / 2.0f;
        graph.calculateCircularLayout(centerX, centerY, 200.0f);

        updateStatus();
        repaint();
    }

    private void updateStatus() {
        String algoName = currentAlgorithm == Algorithm.BFS ? "BFS" : "DFS";
        statusLabel.setText(String.format(
                "<html>Algorithm: %s<br>Nodes: %d<br>Visited: %d</html>",
                algoName, graph.nodeCount(), visitedNodes.size()
        ));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw title
        g2d.setColor(Colors.DARK_BLUE);
        g2d.setFont(new Font("Arial", Font. BOLD, 20));
        g2d.drawString("Graph Traversal Visualization", 250, 40);

        // Draw edges
        drawEdges(g2d);

        // Draw nodes
        drawNodes(g2d);
    }

    private void drawEdges(Graphics2D g2d) {
        for (Map.Entry<Integer, List<Edge>> entry : graph.getAdjList().entrySet()) {
            for (Edge edge : entry.getValue()) {
                if (edge.from < edge.to) { // Draw each edge once
                    GraphNode nodeFrom = graph.getNodes().get(edge.from);
                    GraphNode nodeTo = graph.getNodes().get(edge.to);

                    boolean visited = visitedNodes.contains(edge.from) &&
                            visitedNodes. contains(edge.to);

                    g2d.setColor(visited ?  Colors.GREEN : Colors.GRAY);
                    g2d.setStroke(new BasicStroke(visited ? 3 : 2));
                    g2d.drawLine((int)nodeFrom.x, (int)nodeFrom.y,
                            (int)nodeTo.x, (int)nodeTo.y);
                }
            }
        }
    }

    private void drawNodes(Graphics2D g2d) {
        for (Map.Entry<Integer, GraphNode> entry : graph.getNodes().entrySet()) {
            int id = entry.getKey();
            GraphNode node = entry.getValue();

            int x = (int)(node.x - nodeRadius);
            int y = (int)(node.y - nodeRadius);
            int diameter = (int)(nodeRadius * 2);

            boolean isCurrent = (id == currentNode);
            boolean visited = visitedNodes.contains(id);

            // Draw circle
            if (isCurrent) {
                g2d.setColor(Colors.YELLOW);
            } else if (visited) {
                g2d.setColor(Colors.LIGHT_GREEN);
            } else {
                g2d.setColor(Colors.CYAN);
            }
            g2d.fillOval(x, y, diameter, diameter);

            g2d.setColor(Colors. DARK_BLUE);
            g2d.setStroke(new BasicStroke(3));
            g2d.drawOval(x, y, diameter, diameter);

            // Draw ID
            g2d.setColor(Colors.TEXT_DARK);
            g2d.setFont(new Font("Arial", Font. BOLD, 18));
            String idStr = String.valueOf(id);
            FontMetrics fm = g2d. getFontMetrics();
            int textX = (int)(node.x - fm.stringWidth(idStr) / 2);
            int textY = (int)(node.y + fm.getAscent() / 2);
            g2d.drawString(idStr, textX, textY);
        }
    }
}