package game.window;

import game.character.Bullets;
import javax.swing.*;
import java.awt.*;
import game.character.Keys;
import game.network.cliente.ClienteRede;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Random;
/**
 *
 * @author Lipes
 */
public class WindowPanel extends JPanel implements Runnable{
    Keys key = new Keys();
    Thread gameThread;
    Thread spawnerThread;
    Thread tempoThread;
   
    int playerX = 100;
    int playerY = 100;
    int playerSp = 5;
    int survivelTime = 0;
    
    ArrayList<Bullets> bullets = new ArrayList<>();
    Random random = new Random();
    int bulletSpawnTimer = 0;
    
    //enemy
    int enemyX = -100; 
    int enemyY = -100;
    ClienteRede rede;
    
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
        
        tempoThread = new Thread(() -> {
            while (tempoThread != null) {
                try {
                    Thread.sleep(1000); 
                    survivelTime++;
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });
        tempoThread.start();
        
        rede = new ClienteRede(this);
        rede.conectar("localhost", 12345);
        
        spawnerThread = new Thread(() -> {
            while (spawnerThread != null) {
                try {
                    // Tempo aleatório entre a criação de cada bala (300ms a 800ms)
                    int sleepTime = random.nextInt(500) + 300; 
                    Thread.sleep(sleepTime);
                    
                    int randomY = random.nextInt(560);
                    int startX = 400;
                    int bulletSpeed = 7;
                    
                    Bullets novaBala = new Bullets(startX, randomY, bulletSpeed);
                    
                    synchronized (bullets) {
                        bullets.add(novaBala);
                    }
                    
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });
        spawnerThread.start();
    }
      
    public void atualizarDadosDaRede(int inimigoX, int inimigoY, ArrayList<Bullets> balasDoServidor) {
        this.enemyX = inimigoX;
        this.enemyY = inimigoY;
        
        synchronized (bullets) {
            bullets.clear();
            bullets.addAll(balasDoServidor); 
        }
    }
    
    @Override
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        
        Graphics2D hg = (Graphics2D)g;
    
        hg.setColor(Color.white);
        hg.fillRect(playerX, playerY, 50, 50);
        
        hg.setColor(Color.blue); // Cor diferente para o Inimigo/Amigo
        hg.fillRect(enemyX, enemyY, 50, 50);
        
        hg.setColor(Color.green);
        hg.setFont(new Font("Arial", Font.BOLD, 20));
        hg.drawString("Tempo: " + survivelTime + "s", 20, 30);
        
        synchronized (bullets) {
            for (int i = 0; i < bullets.size(); i++) {
            bullets.get(i).draw(hg);
            }
        }
           
        hg.dispose();
    }
    
    public void update(){
        boolean moveu = false;
        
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
           
           synchronized (bullets) {
            for (int i = bullets.size() - 1; i >= 0; i--) {
                Bullets b = bullets.get(i);
                b.update();
                
                if (b.x < -b.size) {
                    bullets.remove(i);
                    }
                }
            }
           
           if (moveu && rede != null) {
            rede.enviarMovimento(playerX, playerY);
            }
        }
        
        
        if (bulletSpawnTimer >= 20) {
            int randomY = random.nextInt(560); 
            int startX = 400; 
            int bulletSpeed = 7;
            
            bullets.add(new Bullets(startX, randomY, bulletSpeed));
            bulletSpawnTimer = 0;  
        }
        
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullets b = bullets.get(i);
            b.update();
            
            if (b.x < -b.size) {
                bullets.remove(i);
            }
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
