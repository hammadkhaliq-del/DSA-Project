package com.dsa.visualizer.core;

/**
 * Represents the state of each cell in the grid
 */
public enum CellState {
    EMPTY,      // Unvisited empty cell
    WALL,       // Obstacle/wall
    WEIGHTED,   // Cell with additional weight
    START,      // Start node
    TARGET,     // Target/end node
    VISITED,    // Already explored
    PATH        // Part of the final path
}