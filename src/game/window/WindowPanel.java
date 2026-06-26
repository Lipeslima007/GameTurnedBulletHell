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
    Thread tempoThread;
   
    int playerX = 100;
    int playerY = 100;
    int playerSp = 5;
    int survivelTime = 0;
    
    ArrayList<Bullets> bullets = new ArrayList<>();
    
    //enemy
    int enemyX = -100; 
    int enemyY = -100;
    ClienteRede rede;
    
    // Para enviar posição apenas quando mudar
    int lastSentX = -1;
    int lastSentY = -1;
    
    public WindowPanel() {
        this.setPreferredSize(new Dimension(400,560));
        this.setBackground(Color.black);
        this.setDoubleBuffered(true);
        this.addKeyListener(key);
        this.setFocusable(true);
    }

    // Chamado pelo ClienteRede quando o servidor envia a posição inicial
    public void setPosicaoInicial(int x, int y) {
        this.playerX = x;
        this.playerY = y;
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
        
        // Envia posição ao servidor APENAS quando a posição mudar (não bloqueia o game loop)
        if (rede != null && (playerX != lastSentX || playerY != lastSentY)) {
            lastSentX = playerX;
            lastSentY = playerY;
            rede.enviarMovimento(playerX, playerY);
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
                // Evita Thread.sleep com valor negativo (causaria exceção)
                if (remainTime < 0) remainTime = 0;
                Thread.sleep((long) remainTime);
                
            } catch (InterruptedException e) {
                
                e.printStackTrace();
            }
        }
    }

    
        
}
