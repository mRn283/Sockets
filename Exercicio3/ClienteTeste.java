package Exercicio3;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ClienteTeste {
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int porta = 5003;

        try (Socket socket = new Socket(host, porta);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                Scanner scanner = new Scanner(System.in)) {

            System.out.println("Conectado ao servidor da Forca na porta " + porta);

            String linha;
            while ((linha = in.readLine()) != null) {
                System.out.println("Servidor: " + linha);

                if (linha.contains("Digite uma letra:")) {
                    System.out.print("> ");
                    String palpite = scanner.nextLine();
                    if (palpite.isEmpty()) {
                        palpite = " "; // Envia um espaço ou caractere vazio para evitar fechar a conexão no readLine
                    }
                    out.println(palpite);
                } else if (linha.contains("Deseja continuar jogando?")) {
                    System.out.print("> ");
                    String resposta = scanner.nextLine();
                    out.println(resposta);
                }
            }

        } catch (IOException e) {
            System.out.println("Erro de conexão: " + e.getMessage());
        }
    }
}
