package game.network.cliente;

import game.window.WindowPanel;
import game.character.Bullets;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;

public class ClienteRede {
    private DataOutputStream out;
    private WindowPanel painelDoJogo;
    private int meuId = -1; // ID que o servidor vai atribuir (1 ou 2)
    
    // Variáveis para envio ASSÍNCRONO (não bloqueia o game loop)
    private volatile int enviarX = 0, enviarY = 0;
    private volatile boolean posicaoAtualizada = false;

    // Recebe o painel do jogo para poder atualizar os desenhos nele
    public ClienteRede(WindowPanel painelDoJogo) {
        this.painelDoJogo = painelDoJogo;
    }

    public void conectar(String ipDesejado, int porta) {
        try {
            InetAddress endereco = InetAddress.getByName(ipDesejado);
            Socket conexao = new Socket(endereco, porta);
            System.out.println("Conectado ao servidor de jogo!");

            out = new DataOutputStream(conexao.getOutputStream());

            // Inicia a Thread para escutar o que o servidor autoritário mandar
            new Thread(() -> escutarServidor(conexao)).start();
            
            // Inicia a Thread de envio assíncrono de posição
            new Thread(() -> threadEnvio()).start();

        } catch (Exception e) {
            System.out.println("Erro ao conectar no servidor: " + e.getMessage());
        }
    }

    // Chamado pelo WindowPanel - NÃO bloqueia (apenas atualiza variáveis na memória)
    public void enviarMovimento(int x, int y) {
        enviarX = x;
        enviarY = y;
        posicaoAtualizada = true;
    }
    
    // Thread separada que envia posição ao servidor ~20 vezes por segundo
    // Isso evita que o game loop fique travado esperando I/O de rede
    private void threadEnvio() {
        while (true) {
            try {
                Thread.sleep(50); // 20 vezes por segundo (50ms)
                if (posicaoAtualizada && out != null) {
                    posicaoAtualizada = false;
                    out.writeUTF("POS:" + enviarX + "," + enviarY);
                }
            } catch (Exception e) {
                System.out.println("Erro ao enviar posição: " + e.getMessage());
                break;
            }
        }
    }

    private void escutarServidor(Socket conexao) {
        try {
            DataInputStream in = new DataInputStream(conexao.getInputStream());
            while (true) {
                String mensagem = in.readUTF();

                // Recebe o ID do jogador e a posição inicial
                // Formato: "ID:1:100,100"
                if (mensagem.startsWith("ID:")) {
                    String[] partes = mensagem.substring(3).split(":");
                    meuId = Integer.parseInt(partes[0]);
                    
                    // Aplica a posição inicial que o servidor definiu
                    if (partes.length > 1) {
                        String[] posInicial = partes[1].split(",");
                        int startX = Integer.parseInt(posInicial[0]);
                        int startY = Integer.parseInt(posInicial[1]);
                        painelDoJogo.setPosicaoInicial(startX, startY);
                    }
                    
                    System.out.println("Eu sou o Jogador " + meuId);
                    continue;
                }

                if (mensagem.startsWith("STATE:")) {
                    String[] dados = mensagem.substring(6).split("\\|");
                    
                    String[] p1Coords = dados[0].split(",");
                    String[] p2Coords = dados[1].split(",");
                    
                    // Descobre quem é o inimigo baseado no meu ID
                    String[] inimigoCoords;
                    if (meuId == 1) {
                        inimigoCoords = p2Coords; // Eu sou P1, inimigo é P2
                    } else {
                        inimigoCoords = p1Coords; // Eu sou P2, inimigo é P1
                    }
                    
                    // Decodifica as balas
                    ArrayList<Bullets> balasRecebidas = new ArrayList<>();
                    if (dados.length > 2 && !dados[2].isEmpty()) {
                        String[] paresBalas = dados[2].split(";");
                        for (String par : paresBalas) {
                            if (!par.isEmpty()) {
                                String[] coords = par.split(",");
                                int bx = Integer.parseInt(coords[0]);
                                int by = Integer.parseInt(coords[1]);
                                // Velocidade 0 porque o servidor já está calculando o movimento
                                balasRecebidas.add(new Bullets(bx, by, 0)); 
                            }
                        }
                    }

                    // Manda tudo para o WindowPanel desenhar
                    painelDoJogo.atualizarDadosDaRede(
                        Integer.parseInt(inimigoCoords[0]), 
                        Integer.parseInt(inimigoCoords[1]), 
                        balasRecebidas
                    );
                }
            }
        } catch (Exception e) {
            System.out.println("Conexão com o servidor perdida.");
        }
    }
}