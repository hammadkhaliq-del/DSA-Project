package com.dsa.visualizer.util;

import com. dsa.visualizer.core. Position;
import java.util.ArrayList;
import java.util.List;

/**
 * Result of pathfinding algorithm
 */
public class PathResult {
    public List<Position> visited;
    public List<Position> path;
    public boolean found;

    public PathResult() {
        this.visited = new ArrayList<>();
        this.path = new ArrayList<>();
        this.found = false;
    }

    public PathResult(List<Position> visited, List<Position> path, boolean found) {
        this.visited = visited;
        this.path = path;
        this.found = found;
    }
}