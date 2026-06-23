import java.io.*;
import java.net.*;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

public class ServidorFortune {
    private static List<String> fortunes = new CopyOnWriteArrayList<>(List.of(
            "A sorte favorece os audazes.", "O sucesso está a caminho."));

    public static void main(String[] args) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(5001)) {
            System.out.println("Servidor Fortune rodando na porta 5001...");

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
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                if (inputLine.equalsIgnoreCase("sair")) {
                    break;
                }
                String[] parts = inputLine.split(" ", 3);
                String cmd = parts[0];
                String resposta = "";

                switch (cmd) {
                    case "GET-FORTUNE":
                        resposta = fortunes.isEmpty() ? "Vazio" : fortunes.get(new Random().nextInt(fortunes.size()));
                        break;
                    case "ADD-FORTUNE":
                        if (parts.length >= 2) {
                            String novaFrase = inputLine.substring(12);
                            fortunes.add(novaFrase);
                            resposta = "Frase adicionada.";
                        }
                        break;
                    case "UPD-FORTUNE":
                        if (parts.length >= 3) {
                            int pos = Integer.parseInt(parts[1]);
                            if (pos >= 0 && pos < fortunes.size()) {
                                fortunes.set(pos, parts[2]);
                                resposta = "Frase atualizada.";
                            } else {
                                resposta = "Posição inválida.";
                            }
                        }
                        break;
                    case "LST-FORTUNE":
                        StringBuilder sb = new StringBuilder();
                        for (int i = 0; i < fortunes.size(); i++) {
                            sb.append(i).append(": ").append(fortunes.get(i)).append("\n");
                        }
                        resposta = sb.toString();
                        break;
                    default:
                        resposta = "Comando inválido.";
                }
                out.println(resposta);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}