package game.character;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class Keys implements KeyListener {

    private boolean pressW, pressA, pressS, pressD;

    public boolean isPressW() {
        return pressW;
    }
    public boolean isPressA() {
        return pressA;
    }
    public boolean isPressS() {
        return pressS;
    }
    public boolean isPressD() { 
            return pressD;
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        int press = e.getKeyCode();
        if (press == KeyEvent.VK_W){
            pressW = true;
        }
        if (press == KeyEvent.VK_S){
            pressS = true;
        }
        if (press == KeyEvent.VK_A){
            pressA = true;
        }
        if (press == KeyEvent.VK_D){
            pressD = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int press = e.getKeyCode();
        if (press == KeyEvent.VK_W){
            pressW = false;
        }
        if (press == KeyEvent.VK_S){
            pressS = false;
        }
        if (press == KeyEvent.VK_A){
            pressA = false;
        }
        if (press == KeyEvent.VK_D){
            pressD = false;
        }
    }
}
