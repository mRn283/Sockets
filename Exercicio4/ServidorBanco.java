package Exercicio4;

import java.io.*;
import java.net.*;
import java.util.concurrent.ConcurrentHashMap;

public class ServidorBanco {
    private static ConcurrentHashMap<String, Double> contas = new ConcurrentHashMap<>();

    public static void main(String[] args) throws IOException {
        contas.put("teste", 1000.0);
        try (ServerSocket serverSocket = new ServerSocket(5004)) {
            System.out.println("Banco rodando...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                new Thread(() -> handleClient(clientSocket)).start();
            }
        }
    }

    private static void handleClient(Socket socket) {
        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
            out.println("Comandos: SALDO <conta> | DEP <conta> <valor> | SAQ <conta> <valor> | SAIR");
            String linha;
            while ((linha = in.readLine()) != null) {
                if (linha.equals("SAIR"))
                    break;

                String[] parts = linha.split(" ");
                String cmd = parts[0];
                String conta = parts.length > 1 ? parts[1] : "";

                contas.putIfAbsent(conta, 0.0);

                synchronized (conta.intern()) {
                    if (cmd.equals("SALDO")) {
                        out.println("Saldo: " + contas.get(conta));
                    } else if (cmd.equals("DEP") && parts.length > 2) {
                        double valor = Double.parseDouble(parts[2]);
                        contas.put(conta, contas.get(conta) + valor);
                        out.println("Depósito realizado.");
                    } else if (cmd.equals("SAQ") && parts.length > 2) {
                        double valor = Double.parseDouble(parts[2]);
                        if (contas.get(conta) >= valor) {
                            contas.put(conta, contas.get(conta) - valor);
                            out.println("Saque realizado.");
                        } else {
                            out.println("Saldo insuficiente.");
                        }
                    } else {
                        out.println("Comando inválido.");
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}