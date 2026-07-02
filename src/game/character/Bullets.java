package game.character;

import java.awt.Color;
import java.awt.Graphics2D;

public class Bullets extends Entity {

    private int speed;
    private int size = 30;

    public Bullets(int startX, int startY, int speed) {
        this.x = startX;
        this.y = startY;
        this.speed = speed;
    }

    //Move a bala para a esquerda de acordo com sua velocidade
    public void update() {
        x -= speed;
    }

    //Desenha a bala na tela
    public void draw(Graphics2D g) {
        g.setColor(Color.RED);
        g.fillRect(x, y, size, size);
    }

    public int getSpeed() {
        return speed;
    }

    public int getSize() {
        return size;
    }
}