package Exercicio5;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ClienteTeste {
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int porta = 5005;

        try (Socket socket = new Socket(host, porta);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                Scanner scanner = new Scanner(System.in)) {

            System.out.println("Conectado à Central de Lojas na porta " + porta);
            System.out.println("Selecione uma opção:");
            System.out.println("1. Enviar transações manuais (digite o texto e pressione Enter)");
            System.out.println("2. Simular carga rápida (enviar 100 compras automaticamente)");
            System.out.println("Digite 'sair' a qualquer momento para encerrar.");

            String opcao = scanner.nextLine();

            if (opcao.equals("2")) {
                System.out.println("Enviando 100 transações de teste...");
                for (int i = 1; i <= 100; i++) {
                    out.println("COMPRA_FILIAL_TESTE_" + i);
                    try {
                        Thread.sleep(50);
                    } catch (InterruptedException e) {
                        break;
                    }
                }
                System.out.println("Envio concluído.");
            } else {
                System.out.println("Modo manual ativo. Digite as compras (ex: COMPRA_FILIAL_99):");
                while (true) {
                    String linha = scanner.nextLine();
                    if (linha.equalsIgnoreCase("sair")) {
                        break;
                    }
                    out.println(linha);
                }
            }

        } catch (IOException e) {
            System.out.println("Erro de conexão: " + e.getMessage());
        }
    }
}
