import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.prefs.Preferences;

public class SnakeGame extends JFrame {

    // Main window setup
    public SnakeGame() {
        setTitle("Java 2D Grid Game - Snake");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        GamePanel gamePanel = new GamePanel();
        add(gamePanel);
        pack(); // Size window to fit the panel
        setLocationRelativeTo(null); // Center window on screen
        setVisible(true);
        gamePanel.requestFocusInWindow();
    }

    public static void main(String[] args) {
        // Launch Swing UI on the Event Dispatch Thread
        SwingUtilities.invokeLater(SnakeGame::new);
    }
}

class GamePanel extends JPanel {

    // Grid and panel dimensions
    private static final int TILE_SIZE = 25;
    private static final int GRID_WIDTH = 24;
    private static final int GRID_HEIGHT = 24;
    private static final int PANEL_WIDTH = GRID_WIDTH * TILE_SIZE;
    private static final int PANEL_HEIGHT = GRID_HEIGHT * TILE_SIZE;
    private static final int INITIAL_DELAY = 140;

    // Game entities and utilities
    private final List<Point> snake = new ArrayList<>();
    private final List<Point> obstacles = new ArrayList<>();
    private final Preferences prefs = Preferences.userNodeForPackage(GamePanel.class);
    private final Random random = new Random();
    private final Timer timer;

    // Game state
    private Point food;
    private char direction = 'R'; // U, D, L, R
    private boolean movedThisTick = false; // Prevents double-turns within a single tick
    private boolean running = false;
    private int score = 0;
    private int level = 1;
    private int highScore;

    // Panel initialization and keyboard listener
    public GamePanel() {
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setBackground(Color.WHITE);
        setFocusable(true);

        highScore = prefs.getInt("highScore", 0);
        timer = new Timer(INITIAL_DELAY, e -> tick());

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e.getKeyCode());
            }
        });

        startGame();
    }

    // Reset state and start a new game
    private void startGame() {
        snake.clear();
        snake.add(new Point(GRID_WIDTH / 2, GRID_HEIGHT / 2));
        snake.add(new Point(GRID_WIDTH / 2 - 1, GRID_HEIGHT / 2));
        snake.add(new Point(GRID_WIDTH / 2 - 2, GRID_HEIGHT / 2));

        obstacles.clear();
        direction = 'R';
        movedThisTick = false;
        score = 0;
        level = 1;
        food = null;
        running = true;

        generateObstacles(3);
        spawnFood();

        timer.setDelay(INITIAL_DELAY);
        timer.restart();
        repaint();
    }

    // Keyboard controls (Arrow keys / WASD, Space to restart)
    private void handleKeyPress(int keyCode) {
        if (!running) {
            if (keyCode == KeyEvent.VK_SPACE) {
                startGame();
            }
            return;
        }
        if (movedThisTick) {
            return;
        }

        char nextDir = switch (keyCode) {
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> direction != 'R' ? 'L' : direction;
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> direction != 'L' ? 'R' : direction;
            case KeyEvent.VK_UP, KeyEvent.VK_W -> direction != 'D' ? 'U' : direction;
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> direction != 'U' ? 'D' : direction;
            default -> direction;
        };
        if (nextDir != direction) {
            direction = nextDir;
            movedThisTick = true;
        }
    }

    // Game loop step called by Swing Timer
    private void tick() {
        if (running) {
            move();
            checkCollisions();
            movedThisTick = false;
        }
        repaint();
    }

    // Move snake head and grow if food is eaten
    private void move() {
        Point head = snake.get(0);
        Point newHead = new Point(head.x, head.y);
        switch (direction) {
            case 'U' -> newHead.y--;
            case 'D' -> newHead.y++;
            case 'L' -> newHead.x--;
            case 'R' -> newHead.x++;
        }

        snake.add(0, newHead);
        if (newHead.equals(food)) {
            score += 10;
            checkLevelUp();
            spawnFood();
        } else {
            snake.remove(snake.size() - 1);
        }
    }

    // Check wall, self, and obstacle collisions
    private void checkCollisions() {
        Point head = snake.get(0);
        boolean hitWall = head.x < 0 || head.x >= GRID_WIDTH || head.y < 0 || head.y >= GRID_HEIGHT;
        boolean hitSelf = snake.subList(1, snake.size()).contains(head);
        if (hitWall || hitSelf || obstacles.contains(head)) {
            gameOver();
        }
    }

    // Increase level, speed, and obstacle count every 50 points
    private void checkLevelUp() {
        if (score % 50 == 0) {
            level++;
            timer.setDelay(Math.max(55, timer.getDelay() - 15));
            generateObstacles(2);
        }
    }

    // Place food on a random unoccupied cell
    private void spawnFood() {
        List<Point> freeCells = new ArrayList<>();
        for (int x = 0; x < GRID_WIDTH; x++) {
            for (int y = 0; y < GRID_HEIGHT; y++) {
                Point p = new Point(x, y);
                if (!snake.contains(p) && !obstacles.contains(p)) {
                    freeCells.add(p);
                }
            }
        }
        if (freeCells.isEmpty()) {
            food = null;
            gameOver();
            return;
        }
        food = freeCells.get(random.nextInt(freeCells.size()));
    }

    // Spawn obstacles away from the snake's head, body, and food
    private void generateObstacles(int count) {
        Point head = snake.get(0);
        int added = 0;
        for (int attempts = 0; added < count && attempts < GRID_WIDTH * GRID_HEIGHT * 4; attempts++) {
            Point p = new Point(random.nextInt(GRID_WIDTH), random.nextInt(GRID_HEIGHT));
            boolean tooCloseToHead = Math.abs(p.x - head.x) <= 3 && Math.abs(p.y - head.y) <= 3;
            if (!snake.contains(p) && !obstacles.contains(p) && !p.equals(food) && !tooCloseToHead) {
                obstacles.add(p);
                added++;
            }
        }
    }

    // Stop the game and save high score
    private void gameOver() {
        running = false;
        timer.stop();
        if (score > highScore) {
            highScore = score;
            prefs.putInt("highScore", highScore);
        }
    }

    // Render board, entities, HUD, and Game Over box
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. Grey grid blocks
        g2d.setColor(new Color(235, 235, 235));
        for (int x = 0; x < GRID_WIDTH; x++) {
            for (int y = 0; y < GRID_HEIGHT; y++) {
                g2d.fillRect(x * TILE_SIZE + 1, y * TILE_SIZE + 1, TILE_SIZE - 2, TILE_SIZE - 2);
            }
        }

        // 2. Red obstacles
        g2d.setColor(new Color(215, 45, 45));
        for (Point obs : obstacles) {
            g2d.fillRect(obs.x * TILE_SIZE + 1, obs.y * TILE_SIZE + 1, TILE_SIZE - 2, TILE_SIZE - 2);
        }

        // 3. Golden food treat
        if (food != null) {
            g2d.setColor(new Color(235, 175, 25));
            g2d.fillOval(food.x * TILE_SIZE + 4, food.y * TILE_SIZE + 4, TILE_SIZE - 8, TILE_SIZE - 8);
        }

        // 4. Black snake (head and body)
        for (int i = 0; i < snake.size(); i++) {
            Point p = snake.get(i);
            g2d.setColor(i == 0 ? Color.BLACK : new Color(40, 40, 40));
            g2d.fillRect(p.x * TILE_SIZE + 1, p.y * TILE_SIZE + 1, TILE_SIZE - 2, TILE_SIZE - 2);
        }

        // 5. Score/Level HUD and Game Over dialog box
        drawHUD(g2d);
        if (!running) {
            drawGameOver(g2d);
        }
    }

    // Top HUD bar (Score, Level, High Score)
    private void drawHUD(Graphics2D g2d) {
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 15));
        FontMetrics fm = g2d.getFontMetrics();

        String highScoreText = "High Score: " + highScore;
        g2d.drawString("Score: " + score, 15, 25);
        drawCentered(g2d, "Level: " + level, 25);
        g2d.drawString(highScoreText, PANEL_WIDTH - 15 - fm.stringWidth(highScoreText), 25);
    }

    // Small centered Game Over box
    private void drawGameOver(Graphics2D g2d) {
        int boxWidth = 300;
        int boxHeight = 130;
        int boxX = (PANEL_WIDTH - boxWidth) / 2;
        int boxY = (PANEL_HEIGHT - boxHeight) / 2;

        g2d.setColor(Color.WHITE);
        g2d.fillRect(boxX, boxY, boxWidth, boxHeight);
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(boxX, boxY, boxWidth, boxHeight);

        g2d.setFont(new Font("SansSerif", Font.BOLD, 24));
        drawCentered(g2d, "GAME OVER", boxY + 42);

        g2d.setFont(new Font("SansSerif", Font.PLAIN, 15));
        drawCentered(g2d, "Final Score: " + score, boxY + 74);

        g2d.setColor(Color.DARK_GRAY);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 13));
        drawCentered(g2d, "Press SPACE to Restart", boxY + 104);
    }

    // Draw horizontally centered text
    private void drawCentered(Graphics2D g2d, String text, int y) {
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(text, (PANEL_WIDTH - fm.stringWidth(text)) / 2, y);
    }
}