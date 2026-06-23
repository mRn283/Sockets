package Exercicio3;

import java.io.*;
import java.net.*;
import java.util.*;

public class ServidorForca {
    private static final String[] BANCO_PALAVRAS = {
        "SISTEMAS", "DISTRIBUIDOS", "SOCKETS", "JAVA", "COMPUTACAO",
        "REDES", "CLIENTE", "SERVIDOR", "PROTOCOLO", "CONEXAO"
    };

    public static void main(String[] args) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(5003)) {
            System.out.println("Servidor da Forca rodando...");

            while (true) {
                try (Socket clientSocket = serverSocket.accept();
                        BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                        PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

                    System.out.println("Cliente conectado: " + clientSocket.getRemoteSocketAddress());
                    List<String> palavrasDisponiveis = new ArrayList<>(Arrays.asList(BANCO_PALAVRAS));
                    Collections.shuffle(palavrasDisponiveis);

                    boolean continuarJogando = true;
                    while (continuarJogando) {
                        if (palavrasDisponiveis.isEmpty()) {
                            palavrasDisponiveis.addAll(Arrays.asList(BANCO_PALAVRAS));
                            Collections.shuffle(palavrasDisponiveis);
                        }
                        String palavra = palavrasDisponiveis.remove(0);

                        // Retorna o tamanho da palavra ao início da rodada.
                        out.println("Tamanho da palavra: " + palavra.length());

                        char[] descobertas = new char[palavra.length()];
                        for (int i = 0; i < descobertas.length; i++)
                            descobertas[i] = '_';
                        int erros = 0;
                        boolean rodadaAtiva = true;

                        while (rodadaAtiva) {
                            out.println("Palavra: " + new String(descobertas) + " | Erros: " + erros + "/6 | Digite uma letra:");
                            String entrada = in.readLine();
                            if (entrada == null) {
                                continuarJogando = false;
                                rodadaAtiva = false;
                                break;
                            }
                            if (entrada.isEmpty()) {
                                continue;
                            }

                            char letra = entrada.toUpperCase().charAt(0);
                            boolean acertou = false;

                            for (int i = 0; i < palavra.length(); i++) {
                                if (palavra.charAt(i) == letra) {
                                    descobertas[i] = letra;
                                    acertou = true;
                                }
                            }

                            if (!acertou)
                                erros++;

                            if (new String(descobertas).equals(palavra)) {
                                out.println("VOCÊ VENCEU! Palavra: " + palavra);
                                rodadaAtiva = false;
                            } else if (erros >= 6) {
                                out.println("VOCÊ PERDEU! A palavra era " + palavra);
                                rodadaAtiva = false;
                            }
                        }

                        if (!continuarJogando) {
                            break;
                        }

                        // Pergunta se quer continuar
                        out.println("Deseja continuar jogando? (S/N):");
                        String resposta = in.readLine();
                        if (resposta == null || !resposta.trim().equalsIgnoreCase("S")) {
                            continuarJogando = false;
                        }
                    }
                    System.out.println("Cliente desconectado.");
                } catch (IOException e) {
                    System.out.println("Erro ao tratar cliente: " + e.getMessage());
                }
            }
        }
    }
}