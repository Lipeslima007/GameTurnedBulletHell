package game.window;

import javax.swing.*;
import java.awt.*;
import game.character.Keys;
import java.awt.Graphics2D;
/**
 *
 * @author Lipes
 */
public class WindowPanel extends JPanel implements Runnable{
    Keys key = new Keys();
    Thread gameThread;
    
    int playerX = 100;
    int playerY = 100;
    int playerSp = 5;
    
    public WindowPanel() {
        this.setPreferredSize(new Dimension(400,560));
        this.setBackground(Color.black);
        this.setDoubleBuffered(true);
        this.addKeyListener(key);
        this.setFocusable(true);
    }

    public void starThread(){
        gameThread = new Thread(this);
        gameThread.start();    
    }
    
    @Override
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        
        Graphics2D hg = (Graphics2D)g;
    
        hg.setColor(Color.white);
        
        hg.fillRect(playerX, playerY, 50, 50);
        
        hg.dispose();
    }
    
    public void update(){
        if (key.pressW == true) {
           playerY -= playerSp;
        }
        if (key.pressA == true) {
           playerX -= playerSp;
        }
        if (key.pressS == true) {
           playerY += playerSp;
        }
        if (key.pressD == true) {
           playerX += playerSp;
        }
    }
    
    
    @Override
    public void run() {
        while (gameThread != null) {
            
            double drawInterval = 1000000000/60;
            double nextDrawTime = System.nanoTime() + drawInterval;
            
            update();
            
            repaint();
            
            try {
                
                double remainTime = nextDrawTime - System.nanoTime();
                remainTime = remainTime/1000000;
                Thread.sleep((long) remainTime);
                
            } catch (InterruptedException e) {
                
                e.printStackTrace();
            }
        }
    }

    
        
}
