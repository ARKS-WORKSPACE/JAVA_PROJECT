import java.awt.Point;
import java.util.LinkedList;
import java.util.Queue;

public class Pathfinder {

    // Finds the shortest path using Breadth-First Search (BFS)
    public static Queue<Point> findPath(int[][] maze, Point start, Point end) {
        // Directions: Right, Left, Down, Up
        int[][] directions = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};
        int rows = maze.length;
        int cols = maze[0].length;

        boolean[][] visited = new boolean[rows][cols];
        Point[][] parent = new Point[rows][cols];
        Queue<Point> queue = new LinkedList<>();

        queue.add(start);
        visited[start.x][start.y] = true;

        while (!queue.isEmpty()) {
            Point current = queue.poll();

            // If we've reached the end, reconstruct and return the path
            if (current.equals(end)) {
                return reconstructPath(parent, start, end);
            }

            // Explore neighbors
            for (int[] direction : directions) {
                int newRow = current.x + direction[0];
                int newCol = current.y + direction[1];

                // Check if the new position is valid and walkable
                if (newRow >= 0 && newRow < rows && newCol >= 0 && newCol < cols &&
                    maze[newRow][newCol] == 0 && !visited[newRow][newCol]) {
                    
                    visited[newRow][newCol] = true;
                    parent[newRow][newCol] = current;
                    queue.add(new Point(newRow, newCol));
                }
            }
        }
        return new LinkedList<>(); // Return empty path if no path is found
    }

    // Reconstructs the path from end to start using the parent map
    private static Queue<Point> reconstructPath(Point[][] parent, Point start, Point end) {
        LinkedList<Point> path = new LinkedList<>();
        Point current = end;

        while (!current.equals(start)) {
            path.addFirst(current);
            current = parent[current.x][current.y];
        }
        return path;
    }
}