package com.dsa.visualizer.core;

import java.util.*;

/**
 * Maze generation algorithms
 * Ported from C++ MazeGen class
 */
public class MazeGen {
    private static Random random = new Random();

    public static Set<Position> recursiveDivision(int rowStart, int rowEnd,
                                                  int colStart, int colEnd,
                                                  Position start, Position target) {
        Set<Position> walls = new HashSet<>();
        divide(walls, rowStart, rowEnd, colStart, colEnd, start, target, 0);
        return walls;
    }

    public static Set<Position> recursiveDivisionVertical(int rowStart, int rowEnd,
                                                          int colStart, int colEnd,
                                                          Position start, Position target) {
        Set<Position> walls = new HashSet<>();
        divide(walls, rowStart, rowEnd, colStart, colEnd, start, target, 1);
        return walls;
    }

    public static Set<Position> recursiveDivisionHorizontal(int rowStart, int rowEnd,
                                                            int colStart, int colEnd,
                                                            Position start, Position target) {
        Set<Position> walls = new HashSet<>();
        divide(walls, rowStart, rowEnd, colStart, colEnd, start, target, 2);
        return walls;
    }

    private static void divide(Set<Position> walls, int rStart, int rEnd,
                               int cStart, int cEnd, Position start, Position target,
                               int orientationBias) {
        if (rEnd - rStart < 2 || cEnd - cStart < 2) {
            return;
        }

        boolean horizontal;
        if (orientationBias == 0) {
            horizontal = random. nextBoolean();
        } else if (orientationBias == 1) {
            horizontal = random. nextFloat() < 0.3f;
        } else {
            horizontal = random.nextFloat() < 0.7f;
        }

        if (horizontal) {
            int wallRow = rStart + 1 + random.nextInt(rEnd - rStart - 1);
            int passageCol = cStart + random.nextInt(cEnd - cStart + 1);

            for (int col = cStart; col <= cEnd; col++) {
                Position pos = new Position(wallRow, col);
                if (col != passageCol && ! pos.equals(start) && !pos.equals(target)) {
                    walls.add(pos);
                }
            }

            divide(walls, rStart, wallRow - 1, cStart, cEnd, start, target, orientationBias);
            divide(walls, wallRow + 1, rEnd, cStart, cEnd, start, target, orientationBias);
        } else {
            int wallCol = cStart + 1 + random.nextInt(cEnd - cStart - 1);
            int passageRow = rStart + random.nextInt(rEnd - rStart + 1);

            for (int row = rStart; row <= rEnd; row++) {
                Position pos = new Position(row, wallCol);
                if (row != passageRow && !pos.equals(start) && !pos.equals(target)) {
                    walls.add(pos);
                }
            }

            divide(walls, rStart, rEnd, cStart, wallCol - 1, start, target, orientationBias);
            divide(walls, rStart, rEnd, wallCol + 1, cEnd, start, target, orientationBias);
        }
    }

    public static Set<Position> randomMaze(int rows, int cols, Position start,
                                           Position target, float density) {
        Set<Position> walls = new HashSet<>();

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Position pos = new Position(row, col);
                if (! pos.equals(start) && !pos.equals(target) && random.nextFloat() < density) {
                    walls.add(pos);
                }
            }
        }

        return walls;
    }

    public static Map<Position, Integer> randomWeights(int rows, int cols,
                                                       Position start, Position target,
                                                       float density) {
        Map<Position, Integer> weights = new HashMap<>();

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Position pos = new Position(row, col);
                if (!pos.equals(start) && !pos.equals(target) && random.nextFloat() < density) {
                    weights.put(pos, 5 + random.nextInt(11)); // 5-15
                }
            }
        }

        return weights;
    }
}