package game.dados;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class GerenciadorArquivo {

    private static final String CAMINHO_ARQUIVO = "./historico.txt";

    // Classe utilitária — não deve ser instanciada
    private GerenciadorArquivo() {}

    // salva o resultado de uma partida no final do file
     
    public static void salvarPartida(String resultado, int tempo, int hpFinal, int maxHp, int modo) {

        File arq = new File(CAMINHO_ARQUIVO);
        FileWriter escritor = null;

        try {

            if (arq.exists() == true) {
                escritor = new FileWriter(arq, true); // abre em modo append
            } else {
                escritor = new FileWriter(arq);       // cria o arquivo
            }

            String modoStr = (modo == 1) ? "Solo" : "2 Jogadores";
            String linha = modoStr + " | " + resultado + " | " + tempo + "s | HP: " + Math.max(0, hpFinal) + "/" + maxHp;

            escritor.write(linha + "\n");
            escritor.close();

            System.out.println("Historico salvo: " + linha);

        } catch (IOException ex) {
            System.out.println("erro IOException ocorreu: " + ex.getMessage());
        } finally {
            escritor = null;
            arq = null;
        }
    }

   
    public static List<String> lerHistorico() {

        List<String> linhas = new ArrayList<>();

        File arq = new File(CAMINHO_ARQUIVO);
        FileReader leitor = null;
        BufferedReader buffer = null;

        if (arq.exists() == false) return linhas;

        try {

            leitor = new FileReader(arq);
            buffer = new BufferedReader(leitor);

            String linha;
            while (buffer.ready()) {
                linha = buffer.readLine();
                if (linha != null && !linha.trim().isEmpty()) {
                    linhas.add(linha);
                }
            }

            buffer.close();
            leitor.close();

        } catch (IOException ex) {
            System.out.println("erro IOException ocorreu: " + ex.getMessage());
        } finally {
            buffer = null;
            leitor = null;
            arq = null;
        }

        return linhas;
    }

    public static List<String> lerUltimasPartidas(int n) {
        List<String> todas = lerHistorico();
        int inicio = Math.max(0, todas.size() - n);
        return todas.subList(inicio, todas.size());
    }

    //total de partidas no file
     
    public static int totalPartidas() {
        return lerHistorico().size();
    }
}
