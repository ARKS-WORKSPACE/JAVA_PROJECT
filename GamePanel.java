import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Queue;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener {

    // NEW: Maze and cell size constants
    static final int CELL_SIZE = 40;
    static final int[][] maze = {
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
            {1, 0, 1, 1, 1, 0, 1, 0, 1, 0, 1, 1, 1, 1, 1, 0, 1, 1, 0, 1},
            {1, 0, 1, 0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0, 0, 0, 1, 0, 0, 1},
            {1, 0, 1, 0, 1, 1, 1, 1, 1, 1, 1, 0, 1, 1, 1, 0, 1, 1, 0, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 0, 0, 0, 0, 1},
            {1, 1, 1, 0, 1, 1, 1, 0, 1, 1, 0, 1, 1, 0, 1, 1, 1, 1, 0, 1},
            {1, 0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 1},
            {1, 0, 1, 1, 1, 0, 1, 1, 1, 0, 1, 1, 1, 1, 1, 0, 1, 1, 0, 1},
            {1, 0, 1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 1, 0, 1, 0, 0, 1},
            {1, 0, 1, 0, 1, 1, 1, 0, 1, 1, 1, 0, 1, 0, 1, 0, 1, 1, 0, 1},
            {1, 0, 1, 0, 1, 0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 1},
            {1, 0, 1, 0, 1, 0, 1, 1, 1, 0, 1, 1, 1, 0, 1, 1, 1, 1, 0, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}
    };
    static final int SCREEN_WIDTH = maze[0].length * CELL_SIZE;
    static final int SCREEN_HEIGHT = maze.length * CELL_SIZE;
    static final int DELAY = 16;
    
    // Game state
    Player player;
    Enemy enemy;
    Collectible collectible;
    Timer timer;
    boolean running = false;
    int score = 0;
    private long lastPathfindTime = 0; // To limit how often the enemy finds a path

    public GamePanel() {
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(Color.WHITE);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());
        startGame();
    }

    public void startGame() {
        player = new Player(CELL_SIZE, CELL_SIZE); // Start player at maze pos (1,1)
        enemy = new Enemy(SCREEN_WIDTH - CELL_SIZE * 2, SCREEN_HEIGHT - CELL_SIZE * 2);
        spawnCollectible();
        score = 0;
        enemy.resetSpeed();
        running = true;
        timer = new Timer(DELAY, this);
        timer.start();
    }
    
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        if (running) {
            drawMaze(g);
            g.setColor(Color.YELLOW);
            g.fillOval(collectible.x, collectible.y, collectible.size, collectible.size);
            g.setColor(Color.BLACK);
            g.fillRect(player.x, player.y, player.size, player.size);
            g.setColor(Color.GREEN);
            g.fillRect(enemy.x, enemy.y, enemy.size, enemy.size);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 25));
            g.drawString("Score: " + score, 10, 25);
        } else {
            gameOver(g);
        }
    }

    // NEW: Method to draw the maze
    public void drawMaze(Graphics g) {
        for (int i = 0; i < maze.length; i++) {
            for (int j = 0; j < maze[i].length; j++) {
                if (maze[i][j] == 1) {
                    g.setColor(new Color(50, 50, 150)); // Dark blue walls
                    g.fillRect(j * CELL_SIZE, i * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                }
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            updateEnemyPath(); // Smart AI update
            enemy.update();
            checkCollectible();
            checkCollision();
        }
        repaint();
    }
    
    // NEW: Tell the enemy how to find the player
    private void updateEnemyPath() {
        long currentTime = System.currentTimeMillis();
        // Recalculate path every 500ms for efficiency
        if (currentTime - lastPathfindTime > 500) {
            lastPathfindTime = currentTime;
            
            Point playerPos = new Point(player.y / CELL_SIZE, player.x / CELL_SIZE);
            Point enemyPos = new Point(enemy.y / CELL_SIZE, enemy.x / CELL_SIZE);

            Queue<Point> path = Pathfinder.findPath(maze, enemyPos, playerPos);
            enemy.setPath(path);
        }
    }

    public void checkCollectible() {
        if (player.getBounds().intersects(collectible.getBounds())) {
            score++;
            spawnCollectible();
            if (score > 0 && score % 3 == 0) {
                enemy.speed++;
            }
        }
    }
    
    // NEW: Ensures collectible spawns on a path, not in a wall
    public void spawnCollectible() {
        collectible = new Collectible();
        Random random = new Random();
        int row, col;
        do {
            row = random.nextInt(maze.length);
            col = random.nextInt(maze[0].length);
        } while (maze[row][col] == 1); // Keep trying until we find a path (0)
        
        collectible.x = col * CELL_SIZE + (CELL_SIZE - collectible.size) / 2;
        collectible.y = row * CELL_SIZE + (CELL_SIZE - collectible.size) / 2;
    }

    public void checkCollision() {
        if (enemy.getBounds().intersects(player.getBounds())) {
            running = false;
            timer.stop();
        }
    }
    
    // NEW: Check for wall collision before moving
    private boolean isMoveValid(int x, int y) {
        // Check all four corners of the player's potential new position
        int topLeftX = x / CELL_SIZE;
        int topLeftY = y / CELL_SIZE;
        int bottomRightX = (x + player.size - 1) / CELL_SIZE;
        int bottomRightY = (y + player.size - 1) / CELL_SIZE;

        return maze[topLeftY][topLeftX] == 0 &&
               maze[topLeftY][bottomRightX] == 0 &&
               maze[bottomRightY][topLeftX] == 0 &&
               maze[bottomRightY][bottomRightX] == 0;
    }
    
    public void gameOver(Graphics g) {
        // (This method is the same as the previous version)
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        FontMetrics scoreMetrics = getFontMetrics(g.getFont());
        g.drawString("Score: " + score, (SCREEN_WIDTH - scoreMetrics.stringWidth("Score: " + score)) / 2, g.getFont().getSize() + 50);
        
        g.setColor(Color.RED);
        g.setFont(new Font("Ink Free", Font.BOLD, 75));
        FontMetrics gameOverMetrics = getFontMetrics(g.getFont());
        g.drawString("Game Over", (SCREEN_WIDTH - gameOverMetrics.stringWidth("Game Over")) / 2, SCREEN_HEIGHT / 2);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        FontMetrics restartMetrics = getFontMetrics(g.getFont());
        g.drawString("Press 'R' to Restart", (SCREEN_WIDTH - restartMetrics.stringWidth("Press 'R' to Restart")) / 2, (SCREEN_HEIGHT / 2) + 100);
    }
    
    public class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            if (running) {
                int nextX = player.x;
                int nextY = player.y;

                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT:  nextX -= player.speed; break;
                    case KeyEvent.VK_RIGHT: nextX += player.speed; break;
                    case KeyEvent.VK_UP:    nextY -= player.speed; break;
                    case KeyEvent.VK_DOWN:  nextY += player.speed; break;
                }
                
                // Only move if the new position is not in a wall
                if (isMoveValid(nextX, nextY)) {
                    player.x = nextX;
                    player.y = nextY;
                }
            } else {
                if (e.getKeyCode() == KeyEvent.VK_R) {
                    startGame();
                }
            }
        }
    }
}