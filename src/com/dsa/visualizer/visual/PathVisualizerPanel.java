package com.dsa. visualizer.visual;

import com.dsa.visualizer.core.*;
import com.dsa.visualizer.util.PathResult;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * Pathfinding visualization panel
 * Ported from C++ PathVisualizer
 */
public class PathVisualizerPanel extends JPanel {

    private Grid grid;
    private final int cellSize = 25;
    private final int gridOffsetX = 200;
    private final int gridOffsetY = 50;

    private enum Algorithm {
        DIJKSTRA, ASTAR, BFS, DFS
    }

    private Algorithm currentAlgorithm = Algorithm. DIJKSTRA;
    private List<Position> visitedNodes = new ArrayList<>();
    private List<Position> pathNodes = new ArrayList<>();
    private int currentVisitedIndex = 0;
    private int currentPathIndex = 0;
    private boolean isVisualizing = false;
    private boolean showingPath = false;

    private boolean isDragging = false;
    private boolean isPlacingWalls = true;
    private boolean movingStart = false;
    private boolean movingTarget = false;

    private JPanel controlPanel;
    private JLabel statusLabel;

    public PathVisualizerPanel() {
        grid = new Grid(20, 35);
        setLayout(new BorderLayout());
        setBackground(Colors.BACKGROUND);

        setupUI();
        setupMouseListeners();

        // Animation timer
        Timer animationTimer = new Timer(20, e -> updateAnimation());
        animationTimer. start();
    }

    private void setupUI() {
        // Control panel on the left
        controlPanel = new JPanel();
        controlPanel.setPreferredSize(new Dimension(180, getHeight()));
        controlPanel.setBackground(Colors.BACKGROUND);
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));

        // Algorithm selection
        addLabel("Algorithms", true);
        addAlgorithmButton("Dijkstra", Algorithm. DIJKSTRA);
        addAlgorithmButton("A* Search", Algorithm.ASTAR);
        addAlgorithmButton("BFS", Algorithm.BFS);
        addAlgorithmButton("DFS", Algorithm.DFS);

        controlPanel.add(Box.createVerticalStrut(20));

        // Maze generation
        addLabel("Maze Generation", true);
        addButton("Recursive Maze", e -> generateMaze(0));
        addButton("Vertical Maze", e -> generateMaze(1));
        addButton("Horizontal Maze", e -> generateMaze(2));
        addButton("Random Maze", e -> generateMaze(3));

        controlPanel.add(Box.createVerticalStrut(20));

        // Controls
        addLabel("Controls", true);
        addButton("Visualize!", e -> visualize(), Colors.GREEN);
        addButton("Clear Path", e -> clearPath());
        addButton("Clear Walls", e -> clearWalls());
        addButton("Reset All", e -> reset());

        controlPanel. add(Box.createVerticalStrut(20));

        // Status
        statusLabel = new JLabel("<html>Algorithm:  Dijkstra<br>Visited: 0<br>Path Length: 0</html>");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        controlPanel.add(statusLabel);

        add(controlPanel, BorderLayout.WEST);
    }

    private void addLabel(String text, boolean bold) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", bold ? Font.BOLD : Font. PLAIN, 14));
        label.setForeground(Colors. DARK_BLUE);
        label.setAlignmentX(Component. LEFT_ALIGNMENT);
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
        controlPanel.add(button);
        controlPanel.add(Box.createVerticalStrut(5));
    }

    private void addAlgorithmButton(String text, Algorithm algo) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(160, 35));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setFocusPainted(false);
        button.addActionListener(e -> {
            currentAlgorithm = algo;
            clearPath();
            updateStatus();
        });
        controlPanel.add(button);
        controlPanel.add(Box.createVerticalStrut(5));
    }

    private void setupMouseListeners() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (isVisualizing) return;

                Position cell = getCellFromMouse(e.getPoint());
                if (cell != null) {
                    if (cell.equals(grid.getStart())) {
                        movingStart = true;
                    } else if (cell.equals(grid.getTarget())) {
                        movingTarget = true;
                    } else {
                        isDragging = true;
                        isPlacingWalls = ! grid.isWall(cell);
                        if (isPlacingWalls) {
                            grid.addWall(cell);
                        } else {
                            grid.removeWall(cell);
                        }
                        repaint();
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isDragging = false;
                movingStart = false;
                movingTarget = false;
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (isVisualizing) return;

                Position cell = getCellFromMouse(e.getPoint());
                if (cell != null) {
                    if (movingStart) {
                        grid.setStart(cell);
                        repaint();
                    } else if (movingTarget) {
                        grid.setTarget(cell);
                        repaint();
                    } else if (isDragging) {
                        if (! cell.equals(grid.getStart()) && !cell.equals(grid. getTarget())) {
                            if (isPlacingWalls) {
                                grid.addWall(cell);
                            } else {
                                grid.removeWall(cell);
                            }
                            repaint();
                        }
                    }
                }
            }
        });
    }

    private Position getCellFromMouse(Point p) {
        int col = (p.x - gridOffsetX) / cellSize;
        int row = (p.y - gridOffsetY) / cellSize;

        if (row >= 0 && row < grid. getRows() && col >= 0 && col < grid.getCols()) {
            return new Position(row, col);
        }
        return null;
    }

    private void visualize() {
        if (isVisualizing) return;

        clearPath();

        PathResult result;
        switch (currentAlgorithm) {
            case DIJKSTRA:
                result = Dijkstra.search(grid);
                break;
            case ASTAR:
                result = AStar.search(grid);
                break;
            case BFS:
                result = BFS.search(grid);
                break;
            case DFS:
                result = DFS.search(grid);
                break;
            default:
                result = new PathResult();
        }

        visitedNodes = result.visited;
        pathNodes = result. path;
        currentVisitedIndex = 0;
        currentPathIndex = 0;
        showingPath = false;
        isVisualizing = true;

        updateStatus();
    }

    private void updateAnimation() {
        if (!isVisualizing) return;

        if (! showingPath) {
            if (currentVisitedIndex < visitedNodes.size()) {
                Position pos = visitedNodes.get(currentVisitedIndex);
                if (! pos.equals(grid.getStart()) && !pos.equals(grid. getTarget())) {
                    grid.setCellState(pos, CellState.VISITED);
                }
                currentVisitedIndex++;
                repaint();
            } else {
                showingPath = true;
            }
        } else {
            if (currentPathIndex < pathNodes.size()) {
                Position pos = pathNodes.get(currentPathIndex);
                if (!pos. equals(grid.getStart()) && !pos.equals(grid.getTarget())) {
                    grid.setCellState(pos, CellState.PATH);
                }
                currentPathIndex++;
                repaint();
            } else {
                isVisualizing = false;
                updateStatus();
            }
        }
    }

    private void generateMaze(int type) {
        clearPath();
        clearWalls();

        Set<Position> walls;
        switch (type) {
            case 0:
                walls = MazeGen.recursiveDivision(0, grid.getRows() - 1, 0, grid.getCols() - 1,
                        grid.getStart(), grid.getTarget());
                break;
            case 1:
                walls = MazeGen. recursiveDivisionVertical(0, grid.getRows() - 1, 0, grid.getCols() - 1,
                        grid.getStart(), grid.getTarget());
                break;
            case 2:
                walls = MazeGen.recursiveDivisionHorizontal(0, grid.getRows() - 1, 0, grid.getCols() - 1,
                        grid.getStart(), grid.getTarget());
                break;
            case 3:
                walls = MazeGen.randomMaze(grid.getRows(), grid.getCols(),
                        grid.getStart(), grid.getTarget(), 0.3f);
                break;
            default:
                walls = new HashSet<>();
        }

        for (Position pos : walls) {
            grid. addWall(pos);
        }

        repaint();
    }

    private void clearPath() {
        grid.clearPath();
        visitedNodes. clear();
        pathNodes.clear();
        currentVisitedIndex = 0;
        currentPathIndex = 0;
        isVisualizing = false;
        showingPath = false;
        updateStatus();
        repaint();
    }

    private void clearWalls() {
        grid.clearWalls();
        updateStatus();
        repaint();
    }

    private void reset() {
        grid.reset();
        visitedNodes.clear();
        pathNodes.clear();
        currentVisitedIndex = 0;
        currentPathIndex = 0;
        isVisualizing = false;
        showingPath = false;
        updateStatus();
        repaint();
    }

    private void updateStatus() {
        String algoName = "";
        switch (currentAlgorithm) {
            case DIJKSTRA:  algoName = "Dijkstra"; break;
            case ASTAR: algoName = "A*"; break;
            case BFS: algoName = "BFS"; break;
            case DFS: algoName = "DFS"; break;
        }

        statusLabel.setText(String.format(
                "<html>Algorithm: %s<br>Visited: %d<br>Path Length: %d</html>",
                algoName, visitedNodes.size(), pathNodes.size()
        ));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints. KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw grid
        drawGrid(g2d);

        // Draw legend
        drawLegend(g2d);
    }

    private void drawGrid(Graphics2D g2d) {
        // Draw cells
        for (int row = 0; row < grid.getRows(); row++) {
            for (int col = 0; col < grid.getCols(); col++) {
                Position pos = new Position(row, col);
                Color color = getCellColor(pos);

                int x = gridOffsetX + col * cellSize;
                int y = gridOffsetY + row * cellSize;

                g2d.setColor(color);
                g2d.fillRect(x, y, cellSize, cellSize);

                g2d.setColor(Colors. GRAY);
                g2d.drawRect(x, y, cellSize, cellSize);
            }
        }
    }

    private Color getCellColor(Position pos) {
        if (pos.equals(grid.getStart())) {
            return Colors.GREEN;
        }
        if (pos.equals(grid.getTarget())) {
            return Colors.RED;
        }
        if (grid.isWall(pos)) {
            return Colors.BLACK;
        }
        if (grid.getWeight(pos) > 0) {
            return Colors.PURPLE;
        }

        CellState state = grid.getCellState(pos);
        switch (state) {
            case PATH:  return Colors.YELLOW;
            case VISITED: return Colors.LIGHT_GREEN;
            default: return Colors.WHITE;
        }
    }

    private void drawLegend(Graphics2D g2d) {
        int legendY = gridOffsetY + grid. getRows() * cellSize + 20;
        int legendX = gridOffsetX;
        int spacing = 100;

        String[] labels = {"Start", "Target", "Wall", "Visited", "Path", "Weight"};
        Color[] colors = {Colors.GREEN, Colors.RED, Colors.BLACK,
                Colors.LIGHT_GREEN, Colors.YELLOW, Colors.PURPLE};

        for (int i = 0; i < labels.length; i++) {
            int x = legendX + i * spacing;

            g2d.setColor(colors[i]);
            g2d.fillRect(x, legendY, 15, 15);
            g2d.setColor(Colors. GRAY);
            g2d.drawRect(x, legendY, 15, 15);

            g2d.setColor(Colors.TEXT_DARK);
            g2d.setFont(new Font("Arial", Font.PLAIN, 12));
            g2d.drawString(labels[i], x + 20, legendY + 12);
        }
    }
}