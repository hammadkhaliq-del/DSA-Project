package com.dsa.visualizer.visual;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Main menu panel
 */
public class MenuPanel extends JPanel {

    public enum VisualizerMode {
        MENU,
        PATHFINDING,
        ARRAY,
        LINKED_LIST,
        STACK_QUEUE,
        AVL_TREE,
        GRAPH
    }

    private JFrame parentFrame;
    private VisualizerMode currentMode = VisualizerMode. MENU;
    private ModeChangeListener modeListener;

    public interface ModeChangeListener {
        void onModeChanged(VisualizerMode mode);
    }

    public MenuPanel(JFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout());
        setBackground(Colors.BACKGROUND);

        setupUI();
    }

    private void setupUI() {
        // Title panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(Colors.BACKGROUND);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout. Y_AXIS));

        JLabel titleLabel = new JLabel("DSA Visualizer");
        titleLabel.setFont(new Font("Arial", Font. BOLD, 48));
        titleLabel.setForeground(Colors. DARK_BLUE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Interactive Data Structure & Algorithm Visualizations");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitleLabel.setForeground(Colors. GRAY);
        subtitleLabel. setAlignmentX(Component. CENTER_ALIGNMENT);

        titlePanel.add(Box.createVerticalStrut(50));
        titlePanel.add(titleLabel);
        titlePanel. add(Box.createVerticalStrut(10));
        titlePanel.add(subtitleLabel);
        titlePanel.add(Box.createVerticalStrut(50));

        // Buttons panel
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setBackground(Colors. BACKGROUND);
        buttonsPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.fill = GridBagConstraints. HORIZONTAL;

        String[] buttonLabels = {
                "Pathfinding Algorithms",
                "Array Sorting",
                "Linked Lists",
                "Stack & Queue",
                "AVL Tree",
                "Graph Traversal"
        };

        VisualizerMode[] modes = {
                VisualizerMode.PATHFINDING,
                VisualizerMode.ARRAY,
                VisualizerMode. LINKED_LIST,
                VisualizerMode.STACK_QUEUE,
                VisualizerMode.AVL_TREE,
                VisualizerMode.GRAPH
        };

        for (int i = 0; i < buttonLabels.length; i++) {
            JButton btn = createMenuButton(buttonLabels[i], modes[i]);
            gbc.gridy = i;
            buttonsPanel.add(btn, gbc);
        }

        // Footer panel
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(Colors. BACKGROUND);
        JLabel footerLabel = new JLabel("Ported from Python Path-Visualizer | Built with Java & Swing");
        footerLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        footerLabel.setForeground(Colors.GRAY);
        footerPanel.add(footerLabel);

        // Add panels
        add(titlePanel, BorderLayout.NORTH);
        add(buttonsPanel, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);
    }

    private JButton createMenuButton(String text, VisualizerMode mode) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(300, 50));
        button.setFont(new Font("Arial", Font. PLAIN, 18));
        button.setBackground(Colors.BUTTON_NORMAL);
        button.setForeground(Colors.TEXT_LIGHT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(Colors.BUTTON_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(Colors.BUTTON_NORMAL);
            }
        });

        button. addActionListener(e -> {
            currentMode = mode;
            if (modeListener != null) {
                modeListener.onModeChanged(mode);
            }
        });

        return button;
    }

    public void setModeChangeListener(ModeChangeListener listener) {
        this.modeListener = listener;
    }

    public VisualizerMode getCurrentMode() {
        return currentMode;
    }

    public void returnToMenu() {
        currentMode = VisualizerMode. MENU;
        if (modeListener != null) {
            modeListener.onModeChanged(VisualizerMode. MENU);
        }
    }
}