package Exercicio4;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ClienteTeste {
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int porta = 5004;

        try (Socket socket = new Socket(host, porta);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                Scanner scanner = new Scanner(System.in)) {

            System.out.println("Conectado ao servidor do Banco na porta " + porta);

            // Thread para receber respostas do servidor em tempo real
            new Thread(() -> {
                try {
                    String resposta;
                    while ((resposta = in.readLine()) != null) {
                        System.out.println("Servidor: " + resposta);
                    }
                    System.out.println("Conexão encerrada pelo servidor.");
                    System.exit(0);
                } catch (IOException e) {
                    System.out.println("Conexão encerrada.");
                    System.exit(0);
                }
            }).start();

            // Loop para enviar comandos do usuário
            while (true) {
                String mensagem = scanner.nextLine();
                if (mensagem.equalsIgnoreCase("sair")) {
                    out.println("SAIR");
                    System.exit(0);
                }
                out.println(mensagem);
            }

        } catch (IOException e) {
            System.out.println("Erro de conexão: " + e.getMessage());
        }
    }
}
