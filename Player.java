import java.awt.Rectangle;

public class Player {
    // Player properties
    int x;
    int y;
    int speed = 8;
    int size = 30;

    public Player(int startX, int startY) {
        this.x = startX;
        this.y = startY;
    }

    // Movement methods
    public void moveUp() {
        y -= speed;
    }
    public void moveDown() {
        y += speed;
    }
    public void moveLeft() {
        x -= speed;
    }
    public void moveRight() {
        x += speed;
    }

    // Used for collision detection
    public Rectangle getBounds() {
        return new Rectangle(x, y, size, size);
    }
}