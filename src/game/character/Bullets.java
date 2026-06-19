package game.character;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 *
 * @author Lipes
 */
public class Bullets {
    public int x, y;
    public int speed;
    public int size = 30; 

    public Bullets(int startX, int startY, int speed) {
        this.x = startX;
        this.y = startY;
        this.speed = speed;
    }

    
    public void update() {
        x -= speed; 
    }

    public void draw(Graphics2D g) {
        g.setColor(Color.RED);
        g.fillRect(x, y, size, size);
    }
}