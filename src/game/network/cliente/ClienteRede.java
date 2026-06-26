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
    private WindowPanel painelDoJogo;

    // Recebe o painel do jogo para poder atualizar os desenhos nele
    public ClienteRede(WindowPanel painelDoJogo) {
        this.painelDoJogo = painelDoJogo;
    }

    public void conectar(String ipDesejado, int porta) {
        try {
            InetAddress endereco = InetAddress.getByName(ipDesejado);
            Socket conexao = new Socket(endereco, porta);
            System.out.println("Conectado ao servidor de jogo!");

            out = new ObjectOutputStream(conexao.getOutputStream());
            out.flush();

            // Inicia a Thread para escutar o que o servidor autoritário mandar
            new Thread(() -> escutarServidor(conexao)).start();

        } catch (Exception e) {
            System.out.println("Erro ao conectar no servidor: " + e.getMessage());
        }
    }

    // Método que o WindowPanel vai chamar quando as teclas WASD forem pressionadas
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

    // Fica ouvindo o servidor e traduzindo para o WindowPanel
    private void escutarServidor(Socket conexao) {
        try {
            ObjectInputStream in = new ObjectInputStream(conexao.getInputStream());
            while (true) {
                String mensagem = (String) in.readObject();

                if (mensagem.startsWith("STATE:")) {
                    String[] dados = mensagem.substring(6).split("\\|");
                    
                    String[] p1Coords = dados[0].split(",");
                    String[] p2Coords = dados[1].split(",");
                    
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
                        Integer.parseInt(p2Coords[0]), 
                        Integer.parseInt(p2Coords[1]), 
                        balasRecebidas
                    );
                }
            }
        } catch (Exception e) {
            System.out.println("Conexão com o servidor perdida.");
        }
    }
}