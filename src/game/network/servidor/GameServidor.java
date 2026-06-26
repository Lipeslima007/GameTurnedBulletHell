package game.network.servidor;

import java.io.DataOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

public class GameServidor {
    // CopyOnWriteArrayList é thread-safe para leitura durante iteração - isso ajuda a resolver um prblema com a sincronização de varias threads
    static List<DataOutputStream> outputs = new CopyOnWriteArrayList<>();
    
    // Estado Global do Jogo
    static int p1X = 100, p1Y = 100;
    static int p2X = 100, p2Y = 200;
    static ArrayList<int[]> balas = new ArrayList<>();
    static Random random = new Random();

    public static void main(String[] args) throws Exception {
        int porta = 12345;
        ServerSocket servidor = new ServerSocket(porta);
        System.out.println("Servidor de Jogo Inicializado na porta " + porta + ".\n");

        // inicia a thread do GameLoop (A "Física" do jogo)
        Thread gameLoopThread = new Thread(() -> executarGameLoop());
        gameLoopThread.start();

        int numeroJogadores = 0;

        // Thread Principal: Espera por novas conexões
        while (true) {
            System.out.println("Esperando jogadores conectarem...");
            Socket conexao = servidor.accept();
            numeroJogadores++;

            System.out.println("========================================");
            System.out.println("NOVO JOGADOR CONECTADO!");
            System.out.println("  ID: Jogador " + numeroJogadores);
            System.out.println("  IP: " + conexao.getInetAddress().getHostAddress());
            System.out.println("  Porta: " + conexao.getPort());
            System.out.println("  Total de jogadores online: " + numeroJogadores);
            System.out.println("========================================\n");

            DataOutputStream output = new DataOutputStream(conexao.getOutputStream());
            
            //envia o ID do jogador e a posição inicial para o cliente
            //formato: "ID:1:100,100" ou "ID:2:100,200"
            int startX = (numeroJogadores == 1) ? p1X : p2X;
            int startY = (numeroJogadores == 1) ? p1Y : p2Y;
            output.writeUTF("ID:" + numeroJogadores + ":" + startX + "," + startY);
            output.flush();
            
            outputs.add(output);

            // Inicia uma Thread para ficar ouvindo os movimentos desse jogador específico
            RecebedorCliente recebedor = new RecebedorCliente(conexao, numeroJogadores);
            Thread thread = new Thread(recebedor);
            thread.start();
        }
    }

    public static void executarGameLoop() {
        int timer = 0;
        while (true) {
            try {
                Thread.sleep(16); //roda a ~60 FPS
                timer++;

                //gera novas balas
                if (timer >= 30) {
                    synchronized (balas) {
                        balas.add(new int[]{400, random.nextInt(560)}); 
                    }
                    timer = 0;
                }

                //move as balas e constrói a String de dados para enviar
                StringBuilder dadosBalas = new StringBuilder();
                synchronized (balas) {
                    for (int i = balas.size() - 1; i >= 0; i--) {
                        int[] b = balas.get(i);
                        b[0] -= 7; //move 7 passos para a esquerda
                        
                        dadosBalas.append(b[0]).append(",").append(b[1]).append(";");
                        
                        if (b[0] < -15) balas.remove(i);
                    }
                }

                // Formata o Estado do Jogo: "STATE:P1X,P1Y|P2X,P2Y|B1X,B1Y;B2X,B2Y;"
                String estadoDoJogo = "STATE:" + p1X + "," + p1Y + "|" + p2X + "," + p2Y + "|" + dadosBalas.toString();

                // envia para todos os jogadores conectados
                for (DataOutputStream out : outputs) {
                    try {
                        out.writeUTF(estadoDoJogo);
                    } catch (Exception e) {
                        // cliente desconectou, remove da lista
                        outputs.remove(out);
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}