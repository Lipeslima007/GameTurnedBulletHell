package game.network.cliente;

import game.window.WindowPanel;
import game.character.Bullets;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;

public class ClienteRede {
    private ObjectOutputStream out;
    private Socket conexao;// armazenado para permitir desconexão
    private WindowPanel painelDoJogo;
    private int meuId = 1;// ID recebido do servidor, define se sou p1 ou p2

    public ClienteRede(WindowPanel painelDoJogo) {
        this.painelDoJogo = painelDoJogo;
    }

    public void conectar(String ipDesejado, int porta) {
        try {
            InetAddress endereco = InetAddress.getByName(ipDesejado);
            conexao = new Socket(endereco, porta);
            System.out.println("Conectado ao servidor de jogo!");

            out = new ObjectOutputStream(conexao.getOutputStream());
            out.flush();

            new Thread(() -> escutarServidor(conexao)).start();

        } catch (Exception e) {
            System.out.println("Erro ao conectar no servidor: " + e.getMessage());
        }
    }

    public void enviarMovimento(int x, int y) {
        if (out != null) {
            try {
                out.writeObject("POS:" + x + "," + y);
                out.reset();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // envia um pedido de reset ao servidor
    public void enviarReset() {
        if (out != null) {
            try {
                out.writeObject("RESET");
                out.reset();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // fecha a conexão com o servidor (chamado ao voltar para o menu)
    public void desconectar() {
        try {
            if (conexao != null && !conexao.isClosed()) {
                conexao.close();
            }
        } catch (Exception e) {
            // ignora erros ao fechar
        }
    }

    private void escutarServidor(Socket conexao) {
        try {
            ObjectInputStream in = new ObjectInputStream(conexao.getInputStream());
            while (true) {
                String mensagem = (String) in.readObject();

                if (mensagem.startsWith("ID:")) {
                    //recebe o ID do servidor para saber qual jogador é qual
                    meuId = Integer.parseInt(mensagem.substring(3).trim());
                    System.out.println("Identificado como Jogador " + meuId);

                } else if (mensagem.startsWith("STATE:")) {
                    String[] dados = mensagem.substring(6).split("\\|");

                    //decodifica X, Y e HP de cada jogador
                    String[] p1Dados = dados[0].split(",");
                    String[] p2Dados = dados[1].split(",");

                    int p1X  = Integer.parseInt(p1Dados[0]);
                    int p1Y  = Integer.parseInt(p1Dados[1]);
                    int p1Hp = Integer.parseInt(p1Dados[2]);

                    int p2X  = Integer.parseInt(p2Dados[0]);
                    int p2Y  = Integer.parseInt(p2Dados[1]);
                    int p2Hp = Integer.parseInt(p2Dados[2]);

                    ArrayList<Bullets> balasRecebidas = new ArrayList<>();
                    if (dados.length > 2 && !dados[2].isEmpty()) {
                        String[] paresBalas = dados[2].split(";");
                        for (String par : paresBalas) {
                            if (!par.isEmpty()) {
                                String[] coords = par.split(",");
                                balasRecebidas.add(new Bullets (Integer.parseInt(coords[0]), Integer.parseInt(coords[1]), 0));
                            }
                        }
                    }

                    //usa meu Id para saber qual jogador é local e qual é o inimigo
                    int localX, localY, localHp, inimigoX, inimigoY, inimigoHp;
                    if (meuId == 1) {
                        localX = p1X;  localY = p1Y;  localHp = p1Hp;
                        inimigoX = p2X; inimigoY = p2Y; inimigoHp = p2Hp;
                    } else {
                        localX = p2X;  localY = p2Y;  localHp = p2Hp;
                        inimigoX = p1X; inimigoY = p1Y; inimigoHp = p1Hp;
                    }

                    painelDoJogo.atualizarDadosDaRede(localX, localY, localHp, inimigoX, inimigoY, inimigoHp, balasRecebidas);
                }
            }
        } catch (Exception e) {
            System.out.println("Conexão com o servidor perdida.");
        }
    }
}