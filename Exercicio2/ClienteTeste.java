package Exercicio2;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ClienteTeste {
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int porta = 5002;

        try (Socket socket = new Socket(host, porta);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                Scanner scanner = new Scanner(System.in)) {

            System.out.println("Conectado ao servidor de inteiros na porta " + porta);
            System.out.println("Insira os números um por um. Para finalizar e calcular, pressione Enter sem digitar nada.");

            while (true) {
                System.out.print("Digite um número (ou Enter para passar ao operador): ");
                String numStr = scanner.nextLine();
                if (numStr.trim().isEmpty()) {
                    break;
                }
                try {
                    Double.parseDouble(numStr); // Valida se é um número
                    out.println(numStr);
                } catch (NumberFormatException e) {
                    System.out.println("Número inválido! Digite novamente.");
                }
            }

            System.out.print("Digite o operador matemático (+, -, *, /): ");
            String operador = scanner.nextLine();
            out.println(operador);

            // Envia a linha vazia final para sinalizar o processamento
            out.println();

            // Lê o resultado retornado pelo servidor
            String resposta = in.readLine();
            if (resposta != null) {
                System.out.println("Servidor: " + resposta);
            } else {
                System.out.println("Nenhuma resposta recebida do servidor.");
            }

        } catch (IOException e) {
            System.out.println("Erro de conexão: " + e.getMessage());
        }
    }
}
