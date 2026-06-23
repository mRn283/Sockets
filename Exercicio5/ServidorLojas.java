package Exercicio5;

import java.io.*;
import java.net.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ServidorLojas {
    private static AtomicInteger totalOcorrencias = new AtomicInteger(0);

    public static void main(String[] args) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(5005)) {
            System.out.println("Central de Lojas rodando...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                new Thread(() -> handleFilial(clientSocket)).start();
            }
        }
    }

    private static void handleFilial(Socket socket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String linha;
            while ((linha = in.readLine()) != null) {
                int total = totalOcorrencias.incrementAndGet();
                System.out.println("Recebido: " + linha + " | Total Global: " + total);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}