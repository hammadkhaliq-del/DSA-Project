package com.dsa.visualizer.core;

import java.util.*;

/**
 * Grid representation for pathfinding algorithms
 * Ported from C++ Grid class
 */
public class Grid {
    private final int rows;
    private final int cols;
    private CellState[][] grid;
    private Set<Position> walls;
    private Map<Position, Integer> weights;
    private Position start;
    private Position target;

    // Direction offsets for 4-directional movement
    private static final int[] DR = {0, 1, 0, -1};
    private static final int[] DC = {1, 0, -1, 0};

    public Grid(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.grid = new CellState[rows][cols];
        this. walls = new HashSet<>();
        this.weights = new HashMap<>();

        // Initialize grid
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = CellState.EMPTY;
            }
        }

        // Set default start and target positions
        this.start = new Position(rows / 2, cols / 4);
        this.target = new Position(rows / 2, 3 * cols / 4);
        grid[start.row][start.col] = CellState.START;
        grid[target.row][target.col] = CellState.TARGET;
    }

    // Getters
    public int getRows() { return rows; }
    public int getCols() { return cols; }
    public Position getStart() { return start; }
    public Position getTarget() { return target; }
    public Set<Position> getWalls() { return new HashSet<>(walls); }
    public Map<Position, Integer> getWeights() { return new HashMap<>(weights); }

    // Cell state management
    public CellState getCellState(Position pos) {
        if (! isValid(pos)) return CellState.WALL;
        return grid[pos.row][pos.col];
    }

    public void setCellState(Position pos, CellState state) {
        if (isValid(pos)) {
            grid[pos.row][pos. col] = state;
        }
    }

    // Wall management
    public void addWall(Position pos) {
        if (isValid(pos) && ! pos.equals(start) && !pos.equals(target)) {
            walls.add(pos);
            grid[pos.row][pos. col] = CellState. WALL;
        }
    }

    public void removeWall(Position pos) {
        walls.remove(pos);
        if (isValid(pos)) {
            grid[pos.row][pos.col] = CellState. EMPTY;
        }
    }

    public boolean isWall(Position pos) {
        return walls.contains(pos);
    }

    public void clearWalls() {
        for (Position wall : walls) {
            grid[wall.row][wall.col] = CellState.EMPTY;
        }
        walls.clear();
    }

    // Weight management
    public void setWeight(Position pos, int weight) {
        if (isValid(pos) && !pos.equals(start) && !pos.equals(target) && ! isWall(pos)) {
            weights.put(pos, weight);
            grid[pos.row][pos.col] = CellState.WEIGHTED;
        }
    }

    public int getWeight(Position pos) {
        return weights.getOrDefault(pos, 0);
    }

    public void clearWeights() {
        for (Position pos : weights.keySet()) {
            if (grid[pos.row][pos.col] == CellState.WEIGHTED) {
                grid[pos. row][pos.col] = CellState.EMPTY;
            }
        }
        weights. clear();
    }

    // Start/Target management
    public void setStart(Position pos) {
        if (isValid(pos) && !pos.equals(target) && !isWall(pos)) {
            grid[start.row][start.col] = CellState. EMPTY;
            start = pos;
            grid[start.row][start.col] = CellState.START;
        }
    }

    public void setTarget(Position pos) {
        if (isValid(pos) && !pos.equals(start) && !isWall(pos)) {
            grid[target.row][target.col] = CellState.EMPTY;
            target = pos;
            grid[target.row][target.col] = CellState.TARGET;
        }
    }

    // Neighbor access (4-directional)
    public List<Position> getNeighbors(Position pos) {
        List<Position> neighbors = new ArrayList<>();

        for (int i = 0; i < 4; i++) {
            Position neighbor = new Position(pos.row + DR[i], pos.col + DC[i]);
            if (isValid(neighbor)) {
                neighbors.add(neighbor);
            }
        }

        return neighbors;
    }

    // Utility
    public boolean isValid(Position pos) {
        return pos.row >= 0 && pos.row < rows &&
                pos.col >= 0 && pos.col < cols;
    }

    public void reset() {
        walls.clear();
        weights.clear();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = CellState.EMPTY;
            }
        }
        grid[start.row][start.col] = CellState.START;
        grid[target.row][target.col] = CellState.TARGET;
    }

    public void clearPath() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] == CellState. VISITED || grid[r][c] == CellState.PATH) {
                    grid[r][c] = CellState.EMPTY;
                }
            }
        }
    }
}