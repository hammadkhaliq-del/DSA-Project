package com.dsa.visualizer.core;

import com.dsa.visualizer.util.PathResult;
import java.util.*;

/**
 * A* Search algorithm
 * Ported from C++ AStar class
 */
public class AStar {

    private static class Node implements Comparable<Node> {
        Position pos;
        int fScore;

        Node(Position pos, int fScore) {
            this.pos = pos;
            this.fScore = fScore;
        }

        @Override
        public int compareTo(Node other) {
            return Integer.compare(this.fScore, other.fScore);
        }
    }

    public static PathResult search(Grid grid) {
        PathResult result = new PathResult();

        Position start = grid.getStart();
        Position target = grid.getTarget();

        PriorityQueue<Node> pq = new PriorityQueue<>();
        pq.add(new Node(start, 0));

        Map<Position, Position> cameFrom = new HashMap<>();
        Map<Position, Integer> gScore = new HashMap<>();
        Set<Position> visited = new HashSet<>();

        gScore.put(start, 0);

        while (!pq.isEmpty()) {
            Node current = pq.poll();

            if (visited.contains(current. pos)) {
                continue;
            }

            visited. add(current.pos);
            result.visited.add(current. pos);

            if (current.pos.equals(target)) {
                result.path = reconstructPath(cameFrom, current. pos);
                result.found = true;
                return result;
            }

            for (Position neighbor : grid.getNeighbors(current.pos)) {
                if (grid.isWall(neighbor)) {
                    continue;
                }

                int weight = grid.getWeight(neighbor);
                int tentativeG = gScore.get(current.pos) + 1 + weight;

                if (!gScore.containsKey(neighbor) || tentativeG < gScore.get(neighbor)) {
                    gScore.put(neighbor, tentativeG);
                    int hScore = manhattanDistance(neighbor, target);
                    int fScore = tentativeG + hScore;
                    pq.add(new Node(neighbor, fScore));
                    cameFrom.put(neighbor, current.pos);
                }
            }
        }

        result.found = false;
        return result;
    }

    private static int manhattanDistance(Position a, Position b) {
        return Math.abs(a.row - b.row) + Math.abs(a.col - b.col);
    }

    private static List<Position> reconstructPath(Map<Position, Position> cameFrom, Position current) {
        List<Position> path = new ArrayList<>();

        while (cameFrom.containsKey(current)) {
            path.add(current);
            current = cameFrom.get(current);
        }

        Collections. reverse(path);
        return path;
    }
}