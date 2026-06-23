package Exercicio2;

import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.List;

public class ServidorInteiros {
    public static void main(String[] args) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(5002)) {
            System.out.println("Servidor de Inteiros rodando...");

            while (true) {
                try (Socket clientSocket = serverSocket.accept();
                        BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                        PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

                    List<String> linhas = new ArrayList<>();
                    String linha;

                    while ((linha = in.readLine()) != null && !linha.isEmpty()) {
                        linhas.add(linha);
                    }

                    if (linhas.size() >= 2) {
                        String operacao = linhas.get(linhas.size() - 1);
                        double resultado = Double.parseDouble(linhas.get(0));

                        for (int i = 1; i < linhas.size() - 1; i++) {
                            double num = Double.parseDouble(linhas.get(i));
                            switch (operacao) {
                                case "+":
                                    resultado += num;
                                    break;
                                case "-":
                                    resultado -= num;
                                    break;
                                case "*":
                                    resultado *= num;
                                    break;
                                case "/":
                                    resultado /= num;
                                    break;
                            }
                        }
                        out.println("Resultado: " + resultado);
                    }
                }
            }
        }
    }
}