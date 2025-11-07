import java.awt.Point;
import java.awt.Rectangle;
import java.util.Queue;

public class Enemy {
    int x; // Pixel X
    int y; // Pixel Y
    int initialSpeed = 4;
    int speed = initialSpeed;
    int size = 30; // Slightly smaller to fit in corridors

    // Path for the enemy to follow
    private Queue<Point> path;

    public Enemy(int startX, int startY) {
        this.x = startX;
        this.y = startY;
    }

    // Give the enemy a path to follow
    public void setPath(Queue<Point> path) {
        this.path = path;
    }

    // Updated movement logic to follow the path
    public void update() {
        if (path != null && !path.isEmpty()) {
            Point nextCell = path.peek();
            
            // Convert grid cell to pixel coordinates for the center of the cell
            int targetX = nextCell.y * GamePanel.CELL_SIZE + (GamePanel.CELL_SIZE - size) / 2;
            int targetY = nextCell.x * GamePanel.CELL_SIZE + (GamePanel.CELL_SIZE - size) / 2;

            // Move towards the target pixel coordinates
            if (x < targetX) x = Math.min(x + speed, targetX);
            else if (x > targetX) x = Math.max(x - speed, targetX);

            if (y < targetY) y = Math.min(y + speed, targetY);
            else if (y > targetY) y = Math.max(y - speed, targetY);

            // If we've reached the center of the cell, move to the next step in the path
            if (x == targetX && y == targetY) {
                path.poll();
            }
        }
    }

    public void resetSpeed() {
        this.speed = initialSpeed;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, size, size);
    }
}