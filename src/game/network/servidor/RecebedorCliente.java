package game.network.servidor;

import java.io.ObjectInputStream;
import java.net.Socket;

public class RecebedorCliente implements Runnable {
    private Socket conexao;
    private int idJogador;

    public RecebedorCliente(Socket conexao, int idJogador) {
        this.conexao = conexao;
        this.idJogador = idJogador;
    }

    @Override
    public void run() {
        try {
            ObjectInputStream in = new ObjectInputStream(conexao.getInputStream());
            while (true) {
                // Fica esperando o Cliente mandar "POS:150,200"
                String mensagem = (String) in.readObject();
                
                if (mensagem.startsWith("POS:")) {
                    String[] partes = mensagem.substring(4).split(",");
                    int x = Integer.parseInt(partes[0]);
                    int y = Integer.parseInt(partes[1]);

                    // Atualiza a posição no Servidor dependendo de quem enviou
                    if (idJogador == 1) {
                        GameServidor.p1X = x;
                        GameServidor.p1Y = y;
                    } else if (idJogador == 2) {
                        GameServidor.p2X = x;
                        GameServidor.p2Y = y;
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Jogador " + idJogador + " desconectado.");
        }
    }
}