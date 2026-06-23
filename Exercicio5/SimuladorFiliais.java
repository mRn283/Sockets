package Exercicio5;

import java.io.PrintWriter;
import java.net.Socket;
import java.util.Random;

public class SimuladorFiliais {
    private static final int PORTA = 5005;
    private static String HOST = "localhost";
    private static final int NUM_FILIAIS = 5;
    private static final int OCORRENCIAS_POR_FILIAL = 1500;

    public static void main(String[] args) {
        if (args.length > 0) {
            HOST = args[0];
        }
        System.out.println("Iniciando simulador com " + NUM_FILIAIS + " filiais conectando a " + HOST + "...");
        Thread[] threads = new Thread[NUM_FILIAIS];

        for (int i = 0; i < NUM_FILIAIS; i++) {
            final int filialId = i + 1;
            threads[i] = new Thread(() -> executarSimulacaoFilial(filialId));
            threads[i].start();
        }

        // Aguarda todas as threads terminarem
        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                System.out.println("Simulação interrompida.");
            }
        }

        System.out.println("Simulação concluída com sucesso para todas as filiais!");
    }

    private static void executarSimulacaoFilial(int filialId) {
        Random random = new Random();
        try (Socket socket = new Socket(HOST, PORTA);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            System.out.println("[Filial " + filialId + "] Conectada à central.");

            for (int j = 1; j <= OCORRENCIAS_POR_FILIAL; j++) {
                // Simula a sequência de compras e vendas de forma aleatória
                // 60% chance de ser venda (receita), 40% chance de compra (despesa/estoque)
                String tipoTransacao = (random.nextDouble() < 0.6) ? "VENDA" : "COMPRA";
                double valor = 5.0 + (random.nextDouble() * 995.0); // Valores entre R$ 5,00 e R$ 1000,00

                String mensagem = String.format("%s | Filial: %d | Ocorrencia: %d/%d | Valor: R$ %.2f", 
                        tipoTransacao, filialId, j, OCORRENCIAS_POR_FILIAL, valor);
                
                out.println(mensagem);

                // Delay aleatório entre 10 e 50 ms para simular tempo real
                int delay = 10 + random.nextInt(41); 
                Thread.sleep(delay);
            }

            System.out.println("[Filial " + filialId + "] Concluiu o envio das " + OCORRENCIAS_POR_FILIAL + " ocorrências.");

        } catch (Exception e) {
            System.err.println("[Filial " + filialId + "] Erro na simulação: " + e.getMessage());
        }
    }
}
