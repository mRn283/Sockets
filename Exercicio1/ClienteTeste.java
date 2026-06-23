import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ClienteTeste {
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int porta = 5001;

        try (Socket socket = new Socket(host, porta);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                Scanner scanner = new Scanner(System.in)) {

            System.out.println("Conectado ao servidor Fortune na porta " + porta);
            System.out.println("Comandos disponíveis: GET-FORTUNE, ADD-FORTUNE <frase>, UPD-FORTUNE <pos> <frase>, LST-FORTUNE");
            System.out.println("Digite seu comando (ou 'sair' para encerrar):");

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

            while (true) {
                String mensagem = scanner.nextLine();
                if (mensagem.equalsIgnoreCase("sair")) {
                    System.exit(0);
                }
                out.println(mensagem);
            }

        } catch (IOException e) {
            System.out.println("Erro ao conectar: " + e.getMessage());
        }
    }
}
