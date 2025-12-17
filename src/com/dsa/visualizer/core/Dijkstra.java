package com.dsa.visualizer.core;

import com.dsa.visualizer.util.PathResult;
import java.util.*;

/**
 * Dijkstra's shortest path algorithm
 * Ported from C++ Dijkstra class
 */
public class Dijkstra {

    private static class Node implements Comparable<Node> {
        Position pos;
        int cost;

        Node(Position pos, int cost) {
            this.pos = pos;
            this.cost = cost;
        }

        @Override
        public int compareTo(Node other) {
            return Integer.compare(this.cost, other.cost);
        }
    }

    public static PathResult search(Grid grid) {
        PathResult result = new PathResult();

        Position start = grid.getStart();
        Position target = grid.getTarget();

        PriorityQueue<Node> pq = new PriorityQueue<>();
        pq.add(new Node(start, 0));

        Map<Position, Position> cameFrom = new HashMap<>();
        Map<Position, Integer> costSoFar = new HashMap<>();
        Set<Position> visited = new HashSet<>();

        costSoFar.put(start, 0);

        while (!pq.isEmpty()) {
            Node current = pq. poll();

            if (visited.contains(current.pos)) {
                continue;
            }

            visited.add(current.pos);
            result. visited.add(current.pos);

            if (current. pos.equals(target)) {
                result.path = reconstructPath(cameFrom, current.pos);
                result.found = true;
                return result;
            }

            for (Position neighbor : grid.getNeighbors(current.pos)) {
                if (grid.isWall(neighbor)) {
                    continue;
                }

                int weight = grid.getWeight(neighbor);
                int newCost = costSoFar.get(current.pos) + 1 + weight;

                if (! costSoFar.containsKey(neighbor) || newCost < costSoFar.get(neighbor)) {
                    costSoFar.put(neighbor, newCost);
                    pq.add(new Node(neighbor, newCost));
                    cameFrom.put(neighbor, current.pos);
                }
            }
        }

        result.found = false;
        return result;
    }

    private static List<Position> reconstructPath(Map<Position, Position> cameFrom, Position current) {
        List<Position> path = new ArrayList<>();

        while (cameFrom.containsKey(current)) {
            path.add(current);
            current = cameFrom.get(current);
        }

        Collections.reverse(path);
        return path;
    }
}