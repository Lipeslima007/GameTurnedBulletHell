package game.network.servidor;

import game.network.servidor.RecebedorCliente;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Random;

public class GameServidor {
    // Lista para fazer o broadcast (enviar o jogo para todos)
    static ArrayList<ObjectOutputStream> outputs = new ArrayList<>();
    
    // Estado Global do Jogo
    static int p1X = 100, p1Y = 100;
    static int p2X = 300, p2Y = 100;
    static ArrayList<int[]> balas = new ArrayList<>();
    static Random random = new Random();

    public static void main(String[] args) throws Exception {
        int porta = 12345;
        // Você pode usar o InetAddress.getLocalHost() para testes iniciais
        ServerSocket servidor = new ServerSocket(porta);
        System.out.println("Servidor de Jogo Inicializado na porta " + porta + ".\n");

        // Inicia a Thread do Game Loop (A "Física" do jogo)
        Thread gameLoopThread = new Thread(() -> executarGameLoop());
        gameLoopThread.start();

        int numeroJogadores = 0;

        // Thread Principal: Espera por novas conexões
        while (true) {
            System.out.println("Esperando jogadores conectarem...");
            Socket conexao = servidor.accept();
            numeroJogadores++;
            System.out.println("Jogador " + numeroJogadores + " conectado: " + conexao.getInetAddress() + "\n");

            ObjectOutputStream output = new ObjectOutputStream(conexao.getOutputStream());
            output.flush();
            outputs.add(output);

            // Inicia uma Thread para ficar ouvindo os movimentos desse jogador específico
            RecebedorCliente recebedor = new RecebedorCliente(conexao, numeroJogadores);
            Thread thread = new Thread(recebedor);
            thread.start();
        }
    }

    // O "Coração" do Servidor Autoritário
    public static void executarGameLoop() {
        int timer = 0;
        while (true) {
            try {
                Thread.sleep(16); // Roda a ~60 FPS
                timer++;

                // 1. Gera novas balas
                if (timer >= 30) {
                    synchronized (balas) {
                        balas.add(new int[]{400, random.nextInt(560)}); 
                    }
                    timer = 0;
                }

                // 2. Move as balas e constrói a String de dados para enviar
                StringBuilder dadosBalas = new StringBuilder();
                synchronized (balas) {
                    for (int i = balas.size() - 1; i >= 0; i--) {
                        int[] b = balas.get(i);
                        b[0] -= 7; // Move para a esquerda
                        
                        dadosBalas.append(b[0]).append(",").append(b[1]).append(";");
                        
                        if (b[0] < -15) balas.remove(i);
                    }
                }

                // 3. Formata o Estado do Jogo: "STATE:P1X,P1Y|P2X,P2Y|B1X,B1Y;B2X,B2Y;"
                String estadoDoJogo = "STATE:" + p1X + "," + p1Y + "|" + p2X + "," + p2Y + "|" + dadosBalas.toString();

                // 4. Broadcast: Envia para todos os jogadores conectados
                for (ObjectOutputStream out : outputs) {
                    out.writeObject(estadoDoJogo);
                    out.reset(); // Evita vazamento de memória do ObjectOutputStream
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}