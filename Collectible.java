import java.awt.Rectangle;
import java.util.Random;

public class Collectible {
    int x;
    int y;
    int size = 25;
    Random random;

    public Collectible() {
        random = new Random();
        spawn(); // Set its first location
    }

    // Place the collectible at a new random position on the screen
    public void spawn() {
        this.x = random.nextInt(GamePanel.SCREEN_WIDTH - size);
        this.y = random.nextInt(GamePanel.SCREEN_HEIGHT - size);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, size, size);
    }
}