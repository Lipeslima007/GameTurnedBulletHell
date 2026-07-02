package game.dados;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Responsável pela leitura e escrita do histórico de partidas em arquivo texto.
 * Cada linha do arquivo representa uma partida encerrada.
 *
 * Formato: DD/MM/YYYY HH:mm | Modo | Resultado | Tempo | HP final
 */
public class GerenciadorArquivo {

    private static final String CAMINHO_ARQUIVO = "historico.txt";
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Classe utilitária — não deve ser instanciada
    private GerenciadorArquivo() {}

    /**
     * Salva o resultado de uma partida ao final do arquivo.
     *
     * @param resultado    Texto do resultado ("VOCE GANHOU!", "VOCE PERDEU!", "EMPATE!")
     * @param tempo        Tempo de sobrevivência em segundos
     * @param hpFinal      HP restante do jogador ao fim da partida
     * @param maxHp        HP máximo do jogador
     * @param modo         Modo de jogo (1 = Solo, 2 = 2 Jogadores)
     */
    public static void salvarPartida(String resultado, int tempo, int hpFinal, int maxHp, int modo) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(CAMINHO_ARQUIVO, true))) {
            String data  = LocalDateTime.now().format(FORMATO_DATA);
            String modoStr = (modo == 1) ? "Solo" : "2 Jogadores";
            String linha = data + " | " + modoStr + " | " + resultado + " | " + tempo + "s | HP: " + Math.max(0, hpFinal) + "/" + maxHp;
            bw.write(linha);
            bw.newLine();
            System.out.println("Historico salvo: " + linha);
        } catch (IOException e) {
            System.out.println("Erro ao salvar historico: " + e.getMessage());
        }
    }

    /**
     * Lê todas as partidas salvas no arquivo.
     *
     * @return Lista de strings, uma por partida. Vazia se o arquivo não existir.
     */
    public static List<String> lerHistorico() {
        List<String> linhas = new ArrayList<>();
        File arquivo = new File(CAMINHO_ARQUIVO);
        if (!arquivo.exists()) return linhas;

        try (BufferedReader br = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                if (!linha.trim().isEmpty()) {
                    linhas.add(linha);
                }
            }
        } catch (IOException e) {
            System.out.println("Erro ao ler historico: " + e.getMessage());
        }
        return linhas;
    }

    /**
     * Retorna as últimas N partidas do histórico.
     *
     * @param n Quantidade de partidas a retornar
     * @return Sublista com as últimas N entradas
     */
    public static List<String> lerUltimasPartidas(int n) {
        List<String> todas = lerHistorico();
        int inicio = Math.max(0, todas.size() - n);
        return todas.subList(inicio, todas.size());
    }

    /**
     * Retorna o total de partidas já registradas no arquivo.
     */
    public static int totalPartidas() {
        return lerHistorico().size();
    }
}
