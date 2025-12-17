package com.dsa.visualizer.core;

import java.util.*;

/**
 * Graph with adjacency list representation
 */
public class Graph {

    public static class GraphNode {
        public int id;
        public float x, y;
        public float targetX, targetY;

        public GraphNode(int id) {
            this.id = id;
        }
    }

    public static class Edge {
        public int from;
        public int to;
        public int weight;

        public Edge(int from, int to, int weight) {
            this.from = from;
            this.to = to;
            this.weight = weight;
        }
    }

    private boolean directed;
    private Map<Integer, GraphNode> nodes;
    private Map<Integer, List<Edge>> adjList;

    public Graph(boolean directed) {
        this.directed = directed;
        this.nodes = new HashMap<>();
        this.adjList = new HashMap<>();
    }

    public void addNode(int id) {
        if (! nodes.containsKey(id)) {
            nodes.put(id, new GraphNode(id));
            adjList.put(id, new ArrayList<>());
        }
    }

    public void removeNode(int id) {
        nodes.remove(id);
        adjList.remove(id);

        for (List<Edge> edges : adjList. values()) {
            edges.removeIf(e -> e.to == id);
        }
    }

    public void addEdge(int from, int to, int weight) {
        addNode(from);
        addNode(to);

        adjList.get(from).add(new Edge(from, to, weight));

        if (!directed) {
            adjList.get(to).add(new Edge(to, from, weight));
        }
    }

    public void removeEdge(int from, int to) {
        if (adjList.containsKey(from)) {
            adjList.get(from).removeIf(e -> e.to == to);
        }

        if (! directed && adjList.containsKey(to)) {
            adjList.get(to).removeIf(e -> e.to == from);
        }
    }

    public List<Integer> bfs(int start) {
        List<Integer> visited = new ArrayList<>();
        Set<Integer> visitedSet = new HashSet<>();
        java.util.Queue<Integer> queue = new java.util.LinkedList<>();

        queue.add(start);
        visitedSet.add(start);

        while (!queue.isEmpty()) {
            int current = queue.poll();
            visited.add(current);

            for (Edge edge : adjList.get(current)) {
                if (!visitedSet.contains(edge.to)) {
                    visitedSet.add(edge. to);
                    queue.add(edge.to);
                }
            }
        }

        return visited;
    }

    public List<Integer> dfs(int start) {
        List<Integer> visited = new ArrayList<>();
        Set<Integer> visitedSet = new HashSet<>();
        Stack<Integer> stack = new Stack<>();

        stack.push(start);

        while (!stack.isEmpty()) {
            int current = stack.pop();

            if (visitedSet.contains(current)) {
                continue;
            }

            visitedSet.add(current);
            visited.add(current);

            for (Edge edge : adjList.get(current)) {
                if (! visitedSet.contains(edge. to)) {
                    stack. push(edge.to);
                }
            }
        }

        return visited;
    }

    public List<Integer> getNeighbors(int node) {
        List<Integer> neighbors = new ArrayList<>();
        if (adjList.containsKey(node)) {
            for (Edge edge :  adjList.get(node)) {
                neighbors.add(edge. to);
            }
        }
        return neighbors;
    }

    public void clear() {
        nodes.clear();
        adjList.clear();
    }

    public Map<Integer, GraphNode> getNodes() {
        return nodes;
    }

    public Map<Integer, List<Edge>> getAdjList() {
        return adjList;
    }

    public int nodeCount() {
        return nodes. size();
    }

    public boolean isDirected() {
        return directed;
    }

    public void calculateCircularLayout(float centerX, float centerY, float radius) {
        int n = nodes.size();
        if (n == 0) return;

        float angleStep = (float) (2.0 * Math.PI / n);
        float angle = 0;

        for (GraphNode node : nodes.values()) {
            node.targetX = centerX + radius * (float) Math.cos(angle);
            node.targetY = centerY + radius * (float) Math.sin(angle);
            node.x = node.targetX;
            node. y = node.targetY;
            angle += angleStep;
        }
    }
}