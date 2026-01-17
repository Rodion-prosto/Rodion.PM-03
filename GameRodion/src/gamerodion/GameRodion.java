package gamerodion;

import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/* @author Rodion */

public class GameRodion extends JFrame {

    private static GameRodion game_game;
    private static long last_frame_time;
    private static Image background;
    private static Image drop;
    private static Image game_over;
    private static float drop_left = 200;
    private static float drop_top = -100;
    private static float drop_v = 200;
    private static int score = 0;
    
    private static int background_width = 1200;
    private static int background_height = 800;
    private static int drop_width = 80; 
    private static int drop_height = 80; 

    public static void main(String[] args) throws IOException {
        // Загружаем оригинальные изображения
        Image original_background = ImageIO.read(GameRodion.class.getResourceAsStream("background.png"));
        Image original_drop = ImageIO.read(GameRodion.class.getResourceAsStream("nalog.png"));
        Image original_game_over = ImageIO.read(GameRodion.class.getResourceAsStream("end.png"));
        
        background = original_background.getScaledInstance(background_width, background_height, Image.SCALE_SMOOTH);
        drop = original_drop.getScaledInstance(drop_width, drop_height, Image.SCALE_SMOOTH);
        game_over = original_game_over.getScaledInstance(300, 300, Image.SCALE_SMOOTH); // Размер для game over
        
        game_game = new GameRodion();
        game_game.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        game_game.setLocation(200, 50);
        game_game.setSize(1200, 800);
        game_game.setResizable(false);
        last_frame_time = System.nanoTime();
        
        GameField game_field = new GameField();
        game_field.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int x = e.getX();
                int y = e.getY();
                float drop_right = drop_left + drop_width;
                float drop_bottom = drop_top + drop_height;
                boolean is_drop = x >= drop_left && x <= drop_right && y >= drop_top && y <= drop_bottom;

                if (is_drop) {
                    drop_top = -100;
                    drop_left = (int) (Math.random() * (game_field.getWidth() - drop_width));
                    drop_v = drop_v + 10;
                    score++;
                    game_game.setTitle("Score: " + score);
                }
            }
        });

        game_game.add(game_field);
        game_game.setVisible(true);
    }

    private static void onRepaint(Graphics g) {
        long current_time = System.nanoTime();
        float delt_time = (current_time - last_frame_time) * 0.000000001f;
        last_frame_time = current_time;
        drop_top = drop_top + drop_v * delt_time;
        
        g.drawImage(background, 0, 0, background_width, background_height, null);
        
        g.drawImage(drop, (int) drop_left, (int) drop_top, drop_width, drop_height, null);
        
        if (drop_top > game_game.getHeight()) {
            g.drawImage(game_over, 210, 150, null);
        }
    }

    private static class GameField extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            onRepaint(g);
            repaint();
        }
    }
}