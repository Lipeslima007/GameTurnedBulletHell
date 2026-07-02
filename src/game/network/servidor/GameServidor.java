package game.network.servidor;

import game.character.Character;
import game.character.HurtBoxs;
import game.character.HurtBoxsController;

import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

public class GameServidor {
    //CopyOnWriteArrayList permite iterar e remover sem ConcurrentModificationException
    public static List<ObjectOutputStream> outputs = new CopyOnWriteArrayList<>();
    
    // jogadores no Servidor (Começam com 3 de HP)
    public static Character p1 = new Character(100, 100, 3);
    public static Character p2 = new Character(300, 100, 3);
    
    public static ArrayList<int[]> balas = new ArrayList<>();
    public static Random random = new Random();

    public static void main(String[] args) throws Exception {
        int porta = 12345;
        ServerSocket servidor = new ServerSocket(porta);
        System.out.println("Servidor Autoritário Inicializado na porta " + porta + ".\n");

        Thread gameLoopThread = new Thread(() -> executarGameLoop());
        gameLoopThread.start();

        int numeroJogadores = 0;

        while (true) {
            System.out.println("Esperando jogadores conectarem...");
            Socket conexao = servidor.accept();
            numeroJogadores++;
            System.out.println("Jogador " + numeroJogadores + " conectado!\n");

            ObjectOutputStream output = new ObjectOutputStream(conexao.getOutputStream());
            output.flush();
            outputs.add(output);

            //informa ao cliente qual é o seu ID de jogador
            output.writeObject("ID:" + numeroJogadores);
            output.flush();

            RecebedorCliente recebedor = new RecebedorCliente(conexao, numeroJogadores);
            Thread thread = new Thread(recebedor);
            thread.start();
        }
    }

    public static void executarGameLoop() {
        int timer = 0;
        while (true) {
            try {
                Thread.sleep(16); // ~60 FPS
                timer++;

                if (timer >= 30) {
                    synchronized (balas) {
                        balas.add(new int[]{400, random.nextInt(560)}); 
                    }
                    timer = 0;
                }

                StringBuilder dadosBalas = new StringBuilder();
                synchronized (balas) {
                    for (int i = balas.size() - 1; i >= 0; i--) {
                        int[] b = balas.get(i);
                        b[0] -= 7; 
                        
                        // hitbox corrigida para 30×30, igual ao tamanho visual da bala
                        HurtBoxs balaHurtbox = new HurtBoxs(b[0], b[1], 30, 30);
                        
                        // Checa colisão com o Jogador 1
                        if (HurtBoxsController.verificarColisao(p1.getHurtbox(), balaHurtbox)) {
                            p1.tomarDano(1);
                            balas.remove(i);
                            continue;
                        }
                        
                        // Checa colisão com o Jogador 2
                        if (HurtBoxsController.verificarColisao(p2.getHurtbox(), balaHurtbox)) {
                            p2.tomarDano(1);
                            balas.remove(i);
                            continue;
                        }
                        
                        dadosBalas.append(b[0]).append(",").append(b[1]).append(";");
                        
                        if (b[0] < -15) {
                            balas.remove(i);
                        }
                    }
                }

                // O protocolo agora é: STATE:X,Y,HP|X,Y,HP|BALAS
                String estadoDoJogo = "STATE:" + p1.getX() + "," + p1.getY() + "," + p1.getHp() + "|" + p2.getX() + "," + p2.getY() + "," + p2.getHp() +  "|" + dadosBalas.toString();


                List<ObjectOutputStream> mortos = new ArrayList<>();
                for (ObjectOutputStream out : outputs) {
                    try {
                        out.writeObject(estadoDoJogo);
                        out.reset();
                    } catch (Exception clienteEx) {
                        mortos.add(out);
                        System.out.println("Cliente desconectado, removendo da lista.");
                    }
                }
                outputs.removeAll(mortos);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // reinicia o jogo para um novo round (chamado pelo comando RESET do cliente)
    public static void resetGame() {
        p1.reset(100, 100);
        p2.reset(300, 100);
        synchronized (balas) {
            balas.clear();
        }
        System.out.println("Jogo reiniciado para novo round!");
    }
}