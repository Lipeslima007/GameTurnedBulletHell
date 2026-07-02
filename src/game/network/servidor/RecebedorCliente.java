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
                String mensagem = (String) in.readObject();
                
                if (mensagem.startsWith("POS:")) {
                    String[] partes = mensagem.substring(4).split(",");
                    int x = Integer.parseInt(partes[0]);
                    int y = Integer.parseInt(partes[1]);

                    // Agora atualizamos usando o método da classe Character
                    if (idJogador == 1) {
                        GameServidor.p1.atualizarPosicao(x, y);
                    } else if (idJogador == 2) {
                        GameServidor.p2.atualizarPosicao(x, y);
                    }

                } else if (mensagem.equals("RESET")) {
                    // reinicia o estado do jogo no servidor, caso tiver revanche
                    GameServidor.resetGame();
                }
            }
        } catch (Exception e) {
            System.out.println("Jogador " + idJogador + " desconectado.");
        }
    }
}