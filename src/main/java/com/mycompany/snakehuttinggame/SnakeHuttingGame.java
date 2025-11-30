/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package com.mycompany.snakehuttinggame;

/**
 *
 * @author Admin
 */
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*; // Thư mục này để cho dùng được database tools
import java.util.ArrayList;
import java.util.Random;


public class SnakeHuttingGame extends JPanel implements ActionListener, KeyListener {

   
    static final int SCREEN_WIDTH = 600;
    static final int SCREEN_HEIGHT = 600;
    static final int UNIT_SIZE = 25;
    static final int GAME_UNITS = (SCREEN_WIDTH * SCREEN_HEIGHT) / (UNIT_SIZE * UNIT_SIZE);
    static final int DELAY = 75;

   
    final int x[] = new int[GAME_UNITS];
    final int y[] = new int[GAME_UNITS];
    int bodyParts = 6;
    int applesEaten;
    int appleX;
    int appleY;
    char direction = 'R';
    boolean running = false;
    Timer timer;
    Random random;   
    int gameState = 0;    
    String dbUrl = "jdbc:sqlite:snake_scores.db"; 
    ArrayList<Integer> highScores = new ArrayList<>();
    
    public SnakeHuttingGame() {
        random = new Random();
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(Color.black);
        this.setFocusable(true);
        this.addKeyListener(this);      
        createTable();         
        timer = new Timer(DELAY, this);
        timer.start();
    }  
    
    public void createTable() {
        
        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement()) {
            String sql = "CREATE TABLE IF NOT EXISTS scores (id INTEGER PRIMARY KEY, score_value INTEGER)";
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void saveScoreAndLoadTop5() {
        highScores.clear();
        try (Connection conn = DriverManager.getConnection(dbUrl)) {     
            String insertSql = "INSERT INTO scores(score_value) VALUES(?)";
            PreparedStatement pstmt = conn.prepareStatement(insertSql);
            pstmt.setInt(1, applesEaten);
            pstmt.executeUpdate();         
            String selectSql = "SELECT score_value FROM scores ORDER BY score_value DESC LIMIT 5";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(selectSql);
            
            while(rs.next()) {
                highScores.add(rs.getInt("score_value"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }
    
    public void draw(Graphics g) {
        if (gameState == 0) {
            g.setColor(Color.white);
            g.setFont(new Font("Ink Free", Font.BOLD, 40));
            g.drawString("SNAKE GAME", 160, 200);
            g.setFont(new Font("Arial", Font.PLAIN, 20));
            g.drawString("Press SPACE to Start", 200, 300);
        } else if (gameState == 1) {
            g.setColor(Color.red);
            g.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE);

            for (int i = 0; i < bodyParts; i++) {
                if (i == 0) g.setColor(Color.green);
                else g.setColor(new Color(45, 180, 0));
                g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
            }
            g.setColor(Color.white);
            g.setFont(new Font("Ink Free", Font.BOLD, 30));
            g.drawString("Score: " + applesEaten, 250, 30);
        } else {
            g.setColor(Color.red);
            g.setFont(new Font("Ink Free", Font.BOLD, 75));
            g.drawString("Game Over", 100, 150);
            
            g.setColor(Color.white);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("Top High Scores:", 220, 250);
            
            for(int i = 0; i < highScores.size(); i++) {
                g.drawString((i+1) + ". " + highScores.get(i), 260, 290 + (i*30));
            }           
            g.drawString("Press SPACE to Restart", 190, 500);
        }
    }

    public void startGame() {
        newApple();
        running = true;
        applesEaten = 0;
        bodyParts = 6;
        direction = 'R';
        for (int i=0; i<bodyParts; i++) { x[i]=0; y[i]=0; } // Reset positions
        gameState = 1;
        timer.start();
    }

    public void checkCollisions() {
    
        for (int i = bodyParts; i > 0; i--) {
            if ((x[0] == x[i]) && (y[0] == y[i])) running = false;
        }
        
        if (x[0] < 0 || x[0] >= SCREEN_WIDTH || y[0] < 0 || y[0] >= SCREEN_HEIGHT) running = false;

        if (!running) {
            gameState = 2;
            timer.stop();
            saveScoreAndLoadTop5();
        }
    }

    public void newApple() {
        appleX = random.nextInt((int) (SCREEN_WIDTH / UNIT_SIZE)) * UNIT_SIZE;
        appleY = random.nextInt((int) (SCREEN_HEIGHT / UNIT_SIZE)) * UNIT_SIZE;
    }
    
    public void move() {
        for (int i = bodyParts; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }
        switch (direction) {
            case 'U': y[0] = y[0] - UNIT_SIZE; break;
            case 'D': y[0] = y[0] + UNIT_SIZE; break;
            case 'L': x[0] = x[0] - UNIT_SIZE; break;
            case 'R': x[0] = x[0] + UNIT_SIZE; break;
        }
    }
    
    public void checkApple() {
        if ((x[0] == appleX) && (y[0] == appleY)) {
            bodyParts++;
            applesEaten++;
            newApple();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
            checkApple();
            checkCollisions();
        }
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if(gameState == 0 && e.getKeyCode() == KeyEvent.VK_SPACE) startGame();
        if(gameState == 2 && e.getKeyCode() == KeyEvent.VK_SPACE) startGame();
        
        if(gameState == 1) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT: if (direction != 'R') direction = 'L'; break;
                case KeyEvent.VK_RIGHT: if (direction != 'L') direction = 'R'; break;
                case KeyEvent.VK_UP: if (direction != 'D') direction = 'U'; break;
                case KeyEvent.VK_DOWN: if (direction != 'U') direction = 'D'; break;
            }
        }
    }

    @Override public void keyTyped(KeyEvent e) {}
    @Override public void keyReleased(KeyEvent e) {}
    
    public static void main(String[] args) {
        JFrame frame = new JFrame("Snake Database Game");
        SnakeHuttingGame game = new SnakeHuttingGame();
        frame.add(game);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}