package game.character;

import java.awt.Rectangle;

// @author Lipes

public class HurtBoxs {

    private int x, y, width, height;
    private Rectangle bounds;

    public HurtBoxs(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.bounds = new Rectangle(x, y, width, height);
    }

    public Rectangle getBounds(){
        return bounds; 
    }

    public int getX(){
        return x;
    }
    public int getY(){
        return y;
    }
    public int getWidth(){
        return width;
    }
    public int getHeight(){
        return height;
    }
    
    //mexer a hurtbox para acompanhar o p
    public void updatePosition(int x, int y) {
        this.x = x;
        this.y = y;
        this.bounds.setLocation(x, y);
    }

    // interserct verifica a intersecção das hurtboxs
    public boolean colidiuEm(HurtBoxs anotherBox) {
        return this.bounds.intersects(anotherBox.getBounds());
    }


}
