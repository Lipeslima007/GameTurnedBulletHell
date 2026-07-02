package game.window;

import game.character.Bullets;
import game.dados.GerenciadorArquivo;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import game.character.Keys;
import game.network.cliente.ClienteRede;

public class WindowPanel extends JPanel implements Runnable {

    // estados do game
    public enum ScreenState {
        MENU, PLAYING, GAME_OVER 
    }
    
    public ScreenState currentState = ScreenState.MENU;

    private static final int MAX_HP = 3;
    private volatile boolean running = true;
    private int playerMode = 1;

    // Input
    Keys key = new Keys();
    Thread gameThread;
    Thread tempoThread;

    // Estado do jogo
    int playerX = 100, playerY = 250;
    int playerSp = 5;
    int playerHp = MAX_HP;
    int survivelTime = 0;
    int enemyX = -200, enemyY = -200;
    int enemyHp = MAX_HP;
    String resultadoFinal = "";
    List<String> historicoCache = new ArrayList<>(); // lido uma vez ao fim da partida

    ArrayList<Bullets> bullets = new ArrayList<>();
    ClienteRede rede;

    // sprites
    private Image naveImg;
    private Image inimigoImg;
    private Image asteroidImg;

    //buttons
    private final Rectangle btnSolo = new Rectangle(150, 240, 100, 35);
    private final Rectangle btnDuo = new Rectangle(150, 295, 100, 35);
    private final Rectangle btnReplay = new Rectangle(125, 310, 150, 35);
    private final Rectangle btnMenu = new Rectangle(125, 360, 150, 35);

    public WindowPanel() {
        this.setPreferredSize(new Dimension(400, 560));
        this.setBackground(Color.black);
        this.setDoubleBuffered(true);
        this.addKeyListener(key);
        this.setFocusable(true);

        // Carrega os sprites PNG da pasta game/resources 
        naveImg = carregarImagem("/game/resources/naveImg.png");
        inimigoImg = carregarImagem("/game/resources/inimigoImg.png");
        asteroidImg = carregarImagem("/game/resources/asteroideImg.png");

        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });
    }

    // Carrega uma imagem do classpath com segurança, retorna null se o arquivo não for encontrado.
     
    private Image carregarImagem(String caminho) {
        try {
            java.net.URL url = getClass().getResource(caminho);
            if (url == null) {
                System.out.println("Aviso: imagem nao encontrada: " + caminho);
                return null;
            }
            return new ImageIcon(url).getImage();
        } catch (Exception e) {
            System.out.println("Erro ao carregar imagem (" + caminho + "): " + e.getMessage());
            return null;
        }
    }


    private void handleClick(int x, int y) {
        if (currentState == ScreenState.MENU) {
            if (btnSolo.contains(x, y)) { playerMode = 1; startGame(); }
            else if (btnDuo.contains(x, y)) { playerMode = 2; startGame(); }
        } else if (currentState == ScreenState.GAME_OVER) {
            if (btnReplay.contains(x, y)) { replayGame(); }
            else if (btnMenu.contains(x, y)) { returnToMenu(); }
        }
    }

    // controle de fluxo do jogo
    private void startGame() {
        playerX = 100; playerY = 250;
        playerHp = MAX_HP;
        enemyX = -200; enemyY = -200;
        enemyHp = MAX_HP;
        survivelTime = 0;
        resultadoFinal = "";
        synchronized (bullets) { bullets.clear(); }

        currentState = ScreenState.PLAYING;

        rede = new ClienteRede(this);
        rede.conectar("localhost", 12345);
        iniciarTempoThread();
    }

    private void replayGame() {
        if (rede != null) rede.enviarReset();
        playerX = 100; playerY = 250;
        playerHp = MAX_HP;
        enemyX = -200; enemyY = -200;
        enemyHp = MAX_HP;
        survivelTime = 0;
        resultadoFinal = "";
        synchronized (bullets) { bullets.clear(); }
        currentState = ScreenState.PLAYING;
        iniciarTempoThread();
    }

    private void returnToMenu() {
        currentState = ScreenState.MENU;
        if (rede != null) { rede.desconectar(); rede = null; }
        survivelTime = 0;
        playerHp = MAX_HP;
        enemyHp = MAX_HP;
        synchronized (bullets) { bullets.clear(); }
    }

    private void iniciarTempoThread() {
        if (tempoThread != null) tempoThread.interrupt();
        survivelTime = 0;
        tempoThread = new Thread(() -> {
            while (running && currentState == ScreenState.PLAYING) {
                try {
                    Thread.sleep(1000);
                    survivelTime++;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        });
        tempoThread.setDaemon(true);
        tempoThread.start();
    }

    public void starThread() {
        gameThread = new Thread(this);
        gameThread.setDaemon(true);
        gameThread.start();
    }

    // rede
    public void atualizarDadosDaRede(int localX, int localY, int hpLocal, int inimigoX, int inimigoY, int hpInimigo, ArrayList<Bullets> balasDoServidor) {
        this.playerX  = localX;
        this.playerY  = localY;
        this.playerHp = hpLocal;
        this.enemyX   = inimigoX;
        this.enemyY   = inimigoY;
        this.enemyHp  = hpInimigo;

        synchronized (bullets) {
            bullets.clear();
            bullets.addAll(balasDoServidor);
        }

        if (currentState == ScreenState.PLAYING) {
            boolean localMorreu = hpLocal   <= 0;
            boolean inimigoMorreu = hpInimigo <= 0;
            boolean fimDeJogo = localMorreu || (playerMode == 2 && inimigoMorreu);

            if (fimDeJogo) {
                if (playerMode == 1) {
                    resultadoFinal = localMorreu ? "VOCE PERDEU!" : "VOCE GANHOU!";
                } else {
                    if (localMorreu && inimigoMorreu){
                        resultadoFinal = "EMPATE!";
                    }
                    else if (localMorreu){
                        resultadoFinal = "VOCE PERDEU!";
                    }
                    else{
                        resultadoFinal = "VOCE GANHOU!";
                    }
                }
                // Salva a partida e carrega o historico uma unica vez
                GerenciadorArquivo.salvarPartida(resultadoFinal, survivelTime, Math.max(0, playerHp), MAX_HP, playerMode);
                historicoCache = GerenciadorArquivo.lerUltimasPartidas(3);
                currentState = ScreenState.GAME_OVER;
            }
        }
    }

    // render
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D hg = (Graphics2D) g;

        if (currentState == ScreenState.MENU) {
            drawMenu(hg);
        } else if (currentState == ScreenState.PLAYING) {
            drawGame(hg);
        } else if (currentState == ScreenState.GAME_OVER) {
            drawGame(hg);
            drawGameOver(hg);
        }
    }

    private void drawMenu(Graphics2D g) {
        // Título
        g.setColor(Color.white);
        g.setFont(new Font("Arial", Font.BOLD, 32));
        g.drawString("BULLET HELL", 90, 160);

        // Botões
        g.setFont(new Font("Arial", Font.PLAIN, 16));

        g.setColor(Color.white);
        g.drawRect(btnSolo.x, btnSolo.y, btnSolo.width, btnSolo.height);
        g.drawString("1 JOGADOR", btnSolo.x + 10, btnSolo.y + 23);

        g.drawRect(btnDuo.x, btnDuo.y, btnDuo.width, btnDuo.height);
        g.drawString("2 JOGADORES", btnDuo.x + 5, btnDuo.y + 23);
    }

    private void drawGame(Graphics2D g) {
        // Nave do jogador
        desenharSprite(g, naveImg, Color.white, playerX, playerY, 40, 40);

        // Nave do inimigo — so no modo 2 jogadores
        if (playerMode == 2 && enemyX >= 0) {
            desenharSprite(g, inimigoImg, Color.blue, enemyX, enemyY, 40, 40);
            g.setColor(Color.red);
            g.fillRect(enemyX, enemyY - 8, (int)((enemyHp / (double) MAX_HP) * 40), 4);
        }

        // Barra de HP do jogador
        g.setColor(Color.red);
        g.fillRect(playerX, playerY - 8, (int)((playerHp / (double) MAX_HP) * 40), 4);

        // HUD
        g.setColor(Color.green);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Tempo: " + survivelTime + "s", 20, 30);

        // Asteroides
        synchronized (bullets) {
            for (int i = 0; i < bullets.size(); i++) {
                Bullets b = bullets.get(i);
                desenharSprite(g, asteroidImg, Color.red, b.getX(), b.getY(), b.getSize(), b.getSize());
            }
        }
    }

    // Desenha um sprite PNG na posicao indicada se a imagem nao foi carregada, desenha um retangulo colorido como fallback.
    private void desenharSprite(Graphics2D g, Image img, Color fallback, int x, int y, int w, int h) {
        if (img != null) {
            g.drawImage(img, x, y, w, h, this);
        } else {
            g.setColor(fallback);
            g.fillRect(x, y, w, h);
        }
    }

    private void drawGameOver(Graphics2D g) {
        // Resultado
        g.setColor(Color.white);
        g.setFont(new Font("Arial", Font.BOLD, 28));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(resultadoFinal, (400 - fm.stringWidth(resultadoFinal)) / 2, 230);

        // stats da partida que esta ocorrendo
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        String stat = "Tempo: " + survivelTime + "s   HP: " + Math.max(0, playerHp) + "/" + MAX_HP;
        g.drawString(stat, (400 - g.getFontMetrics().stringWidth(stat)) / 2, 255);

        // buttons
        g.setColor(Color.white);
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.drawRect(btnReplay.x, btnReplay.y, btnReplay.width, btnReplay.height);
        g.drawString("JOGAR NOVAMENTE", btnReplay.x + 5, btnReplay.y + 23);

        g.drawRect(btnMenu.x, btnMenu.y, btnMenu.width, btnMenu.height);
        g.drawString("MENU PRINCIPAL", btnMenu.x + 10, btnMenu.y + 23);
    }

    // game loop
    public void update() {
        if (currentState != ScreenState.PLAYING) return;

        boolean moveu = false;
        if (key.isPressW()) {
            playerY -= playerSp; 
            moveu = true;
        }
        if (key.isPressA()) {
            playerX -= playerSp;
            moveu = true;
        }
        if (key.isPressS()) {
            playerY += playerSp;
            moveu = true;
        }
        if (key.isPressD()) {
            playerX += playerSp;
            moveu = true;
        }

        // Limita dentro da tela considerando o tamanho da nave
        playerX = Math.max(0, Math.min(400 - 40, playerX));
        playerY = Math.max(0, Math.min(560 - 40, playerY));

        if (moveu && rede != null) {
            rede.enviarMovimento(playerX, playerY);
        }
    }

    @Override
    public void run() {
        double drawInterval = 1000000000.0 / 60;
        double nextDrawTime = System.nanoTime() + drawInterval;

        while (running) {
            update();
            repaint();

            try {
                double remainTime = (nextDrawTime - System.nanoTime()) / 1000000;
                if (remainTime < 0) remainTime = 0;
                Thread.sleep((long) remainTime);
                nextDrawTime += drawInterval;
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}