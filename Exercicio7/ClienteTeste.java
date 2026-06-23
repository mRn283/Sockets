package Exercicio7;

import java.io.IOException;

public class ClienteTeste {
    public static void main(String[] args) {
        System.out.println("Iniciando Cliente de Teste Multicast (porta 5007)...");
        try {
            ChatMulticast.main(args);
        } catch (IOException e) {
            System.out.println("Erro no Chat Multicast: " + e.getMessage());
        }
    }
}
