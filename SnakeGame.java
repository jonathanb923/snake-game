import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Random;

public class SnakeGame extends JPanel implements ActionListener {

    private static final int TILE_SIZE = 25;
    private static final int BOARD_WIDTH = 600;
    private static final int BOARD_HEIGHT = 500;
    private static final int MAX_TILES = (BOARD_WIDTH * BOARD_HEIGHT) / (TILE_SIZE * TILE_SIZE);
    private static final int GAME_SPEED = 100;

    private final int[] snakeX = new int[MAX_TILES];
    private final int[] snakeY = new int[MAX_TILES];
    private final Random random = new Random();

    private int snakeLength;
    private int foodX;
    private int foodY;
    private int score;

    private char direction;
    private boolean gameRunning;
    private boolean paused;
    private boolean showingDeath;

    private Timer timer;

    public SnakeGame() {
        setPreferredSize(new Dimension(BOARD_WIDTH, BOARD_HEIGHT));
        setBackground(new Color(20, 25, 30));
        setFocusable(true);
        addKeyListener(new GameKeyListener());

        startGame();
    }

    private void startGame() {
        snakeLength = 3;
        score = 0;
        direction = 'R';
        gameRunning = true;
        paused = false;
        showingDeath = false;

        int startX = BOARD_WIDTH / 2;
        int startY = BOARD_HEIGHT / 2;

        for (int i = 0; i < snakeLength; i++) {
            snakeX[i] = startX - (i * TILE_SIZE);
            snakeY[i] = startY;
        }

        createFood();

        if (timer == null) {
            timer = new Timer(GAME_SPEED, this);
        }
        timer.start();
        repaint();
    }

    private void createFood() {
        boolean foodOnSnake;

        do {
            foodOnSnake = false;
            foodX = random.nextInt(BOARD_WIDTH / TILE_SIZE) * TILE_SIZE;
            foodY = random.nextInt(BOARD_HEIGHT / TILE_SIZE) * TILE_SIZE;

            for (int i = 0; i < snakeLength; i++) {
                if (foodX == snakeX[i] && foodY == snakeY[i]) {
                    foodOnSnake = true;
                    break;
                }
            }
        } while (foodOnSnake);
    }

    private void moveSnake() {
        for (int i = snakeLength; i > 0; i--) {
            snakeX[i] = snakeX[i - 1];
            snakeY[i] = snakeY[i - 1];
        }

        if (direction == 'U') {
            snakeY[0] -= TILE_SIZE;
        } else if (direction == 'D') {
            snakeY[0] += TILE_SIZE;
        } else if (direction == 'L') {
            snakeX[0] -= TILE_SIZE;
        } else if (direction == 'R') {
            snakeX[0] += TILE_SIZE;
        }
    }

    private void checkFood() {
        if (snakeX[0] == foodX && snakeY[0] == foodY) {
            snakeLength++;
            score += 10;
            createFood();
        }
    }

    private void checkCollision() {
        // Tabrak badan sendiri
        for (int i = snakeLength - 1; i > 0; i--) {
            if (snakeX[0] == snakeX[i] && snakeY[0] == snakeY[i]) {
                beginDeathPause();
                break;
            }
        }

        // Tabrak batas papan
        if (gameRunning && (snakeX[0] < 0 || snakeX[0] >= BOARD_WIDTH
                || snakeY[0] < 0 || snakeY[0] >= BOARD_HEIGHT)) {
            beginDeathPause();
        }
    }

    private void beginDeathPause() {
        gameRunning = false;
        showingDeath = true;
        timer.stop();
        repaint();

        Timer deathPause = new Timer(1200, event -> {
            showingDeath = false;
            repaint();
        });
        deathPause.setRepeats(false);
        deathPause.start();
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (gameRunning && !paused) {
            moveSnake();
            checkFood();
            checkCollision();
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        if (gameRunning || showingDeath) {
            drawGame(graphics);
        } else {
            drawGameOver(graphics);
        }
    }

    private void drawGame(Graphics graphics) {
        graphics.setColor(new Color(255, 80, 80));
        graphics.fillOval(foodX + 3, foodY + 3, TILE_SIZE - 6, TILE_SIZE - 6);

        for (int i = 0; i < snakeLength; i++) {
            if (i == 0) {
                graphics.setColor(new Color(120, 240, 150));
            } else {
                graphics.setColor(new Color(50, 190, 100));
            }

            graphics.fillRoundRect(
                    snakeX[i] + 1,
                    snakeY[i] + 1,
                    TILE_SIZE - 2,
                    TILE_SIZE - 2,
                    7,
                    7
            );
        }

        graphics.setColor(Color.WHITE);
        graphics.setFont(new Font("Arial", Font.BOLD, 18));
        graphics.drawString("Score: " + score, 15, 25);

        if (paused) {
            drawCenteredText(graphics, "PAUSED", BOARD_HEIGHT / 2, 32);
        }

        if (showingDeath) {
            drawDeathMoment(graphics);
        }
    }

    private void drawDeathMoment(Graphics graphics) {
        int impactX = Math.max(0, Math.min(snakeX[0], BOARD_WIDTH - TILE_SIZE));
        int impactY = Math.max(0, Math.min(snakeY[0], BOARD_HEIGHT - TILE_SIZE));

        graphics.setColor(new Color(255, 70, 70));
        graphics.fillRoundRect(impactX + 1, impactY + 1,
                TILE_SIZE - 2, TILE_SIZE - 2, 7, 7);

        graphics.setColor(new Color(0, 0, 0, 170));
        graphics.fillRect(0, BOARD_HEIGHT / 2 - 38, BOARD_WIDTH, 62);
        graphics.setColor(Color.WHITE);
        drawCenteredText(graphics, "YOU LOST", BOARD_HEIGHT / 2, 22);
    }

    private void drawGameOver(Graphics graphics) {
        graphics.setColor(Color.WHITE);
        graphics.setFont(new Font("Arial", Font.BOLD, 20));
        drawCenteredText(graphics, "Score: " + score, BOARD_HEIGHT / 2 - 45, 20);

        graphics.setColor(new Color(255, 90, 90));
        drawCenteredText(graphics, "GAME OVER", BOARD_HEIGHT / 2, 36);

        graphics.setColor(Color.LIGHT_GRAY);
        drawCenteredText(graphics, "Press R to play again", BOARD_HEIGHT / 2 + 40, 17);
    }

    private void drawCenteredText(Graphics graphics, String text, int y, int fontSize) {
        graphics.setFont(new Font("Arial", Font.BOLD, fontSize));
        FontMetrics fontMetrics = graphics.getFontMetrics();
        int x = (BOARD_WIDTH - fontMetrics.stringWidth(text)) / 2;
        graphics.drawString(text, x, y);
    }

    private class GameKeyListener extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent event) {
            int key = event.getKeyCode();

            if ((key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) && direction != 'R') {
                direction = 'L';
            } else if ((key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) && direction != 'L') {
                direction = 'R';
            } else if ((key == KeyEvent.VK_UP || key == KeyEvent.VK_W) && direction != 'D') {
                direction = 'U';
            } else if ((key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) && direction != 'U') {
                direction = 'D';
            } else if (key == KeyEvent.VK_SPACE && gameRunning) {
                paused = !paused;
            } else if (key == KeyEvent.VK_R && !gameRunning && !showingDeath) {
                startGame();
            }
        }
    }

    public static void main(String[] args) {
        JFrame window = new JFrame("Snake Game");
        SnakeGame game = new SnakeGame();

        window.add(game);
        window.pack();
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }
}
