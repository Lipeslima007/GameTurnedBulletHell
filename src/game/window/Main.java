package game.window;

import game.window.WindowPanel;
import javax.swing.JFrame;

/**
 *
 * @author Lipes
 */
public class Main {
    public static void main(String[] args) {
        JFrame windows = new JFrame();
        windows.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        windows.setResizable(false);
        windows.setTitle("BulletHell");
        
        WindowPanel newPanel = new WindowPanel();
        windows.add(newPanel);
        
        windows.pack(); //para o JFrame se ajustar ao JPanel como foi usado o metdod PrefferedSize em WindowPanel;
        
        
        windows.setLocationRelativeTo(null);
        windows.setVisible(true);
        
        newPanel.starThread();
        
    }
}
