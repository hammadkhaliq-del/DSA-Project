package com.dsa.visualizer.core;

import com.dsa.visualizer. util.PathResult;
import java.util.*;

/**
 * Depth-First Search algorithm
 * Ported from C++ DFS class
 */
public class DFS {

    public static PathResult search(Grid grid) {
        PathResult result = new PathResult();

        Position start = grid.getStart();
        Position target = grid.getTarget();

        Stack<Position> stack = new Stack<>();
        stack.push(start);

        Map<Position, Position> cameFrom = new HashMap<>();
        Set<Position> visited = new HashSet<>();
        cameFrom.put(start, start);

        while (!stack.isEmpty()) {
            Position current = stack.pop();

            if (visited.contains(current)) {
                continue;
            }

            visited.add(current);
            result.visited.add(current);

            if (current.equals(target)) {
                result.path = reconstructPath(cameFrom, current);
                result.found = true;
                return result;
            }

            for (Position neighbor : grid.getNeighbors(current)) {
                if (grid.isWall(neighbor) || cameFrom.containsKey(neighbor)) {
                    continue;
                }

                stack.push(neighbor);
                cameFrom.put(neighbor, current);
            }
        }

        result.found = false;
        return result;
    }

    private static List<Position> reconstructPath(Map<Position, Position> cameFrom, Position current) {
        List<Position> path = new ArrayList<>();

        while (!cameFrom.get(current).equals(current)) {
            path. add(current);
            current = cameFrom.get(current);
        }

        Collections.reverse(path);
        return path;
    }
}