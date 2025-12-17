package com.dsa.visualizer;

import com.dsa.visualizer.visual.*;

import javax.swing.*;
import java.awt.*;

/**
 * Main application class for DSA Visualizer
 * Ported from C++ SFML to Java Swing
 */
public class Main {

    private JFrame frame;
    private MenuPanel menuPanel;
    private PathVisualizerPanel pathPanel;
    private ArrayVisualizerPanel arrayPanel;
    private LinkedListVisualizerPanel linkedListPanel;
    private StackQueueVisualizerPanel stackQueuePanel;
    private TreeVisualizerPanel treePanel;
    private GraphVisualizerPanel graphPanel;

    private JButton backButton;

    public Main() {
        // Set Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Create main frame
        frame = new JFrame("DSA Visualizer - Java Swing");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 700);
        frame.setLocationRelativeTo(null);

        // Create menu panel
        menuPanel = new MenuPanel(frame);
        menuPanel.setModeChangeListener(this::onModeChanged);

        // Create back button
        backButton = new JButton("← Back to Menu");
        backButton.setBackground(Colors.BUTTON_NORMAL);
        backButton.setForeground(Colors.TEXT_LIGHT);
        backButton.setFocusPainted(false);
        backButton.setBorderPainted(false);
        backButton.setPreferredSize(new Dimension(150, 40));
        backButton.addActionListener(e -> returnToMenu());
        backButton.setVisible(false);

        // Setup frame
        frame.setLayout(new BorderLayout());
        frame.add(menuPanel, BorderLayout.CENTER);

        // Add back button to top
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(Colors.BACKGROUND);
        topPanel.add(backButton);
        frame.add(topPanel, BorderLayout. NORTH);

        // Add escape key listener
        frame.getRootPane().registerKeyboardAction(
                e -> {
                    if (menuPanel.getCurrentMode() != MenuPanel. VisualizerMode.MENU) {
                        returnToMenu();
                    } else {
                        System.exit(0);
                    }
                },
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent. WHEN_IN_FOCUSED_WINDOW
        );

        frame.setVisible(true);
    }

    private void onModeChanged(MenuPanel. VisualizerMode mode) {
        // Remove current panel
        frame.getContentPane().removeAll();

        // Add top panel with back button
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(Colors.BACKGROUND);
        topPanel.add(backButton);
        frame.add(topPanel, BorderLayout.NORTH);

        switch (mode) {
            case MENU:
                backButton.setVisible(false);
                frame.add(menuPanel, BorderLayout.CENTER);
                break;

            case PATHFINDING:
                backButton.setVisible(true);
                if (pathPanel == null) {
                    pathPanel = new PathVisualizerPanel();
                }
                frame.add(pathPanel, BorderLayout.CENTER);
                break;

            case ARRAY:
                backButton.setVisible(true);
                if (arrayPanel == null) {
                    arrayPanel = new ArrayVisualizerPanel();
                }
                frame.add(arrayPanel, BorderLayout.CENTER);
                break;

            case LINKED_LIST:
                backButton. setVisible(true);
                if (linkedListPanel == null) {
                    linkedListPanel = new LinkedListVisualizerPanel();
                }
                frame.add(linkedListPanel, BorderLayout. CENTER);
                break;

            case STACK_QUEUE:
                backButton.setVisible(true);
                if (stackQueuePanel == null) {
                    stackQueuePanel = new StackQueueVisualizerPanel();
                }
                frame.add(stackQueuePanel, BorderLayout.CENTER);
                break;

            case AVL_TREE:
                backButton.setVisible(true);
                if (treePanel == null) {
                    treePanel = new TreeVisualizerPanel();
                }
                frame. add(treePanel, BorderLayout.CENTER);
                break;

            case GRAPH:
                backButton.setVisible(true);
                if (graphPanel == null) {
                    graphPanel = new GraphVisualizerPanel();
                }
                frame. add(graphPanel, BorderLayout. CENTER);
                break;
        }

        frame.revalidate();
        frame.repaint();
    }

    private void returnToMenu() {
        menuPanel.returnToMenu();
    }

    public static void main(String[] args) {
        // Run on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            new Main();
        });
    }
}