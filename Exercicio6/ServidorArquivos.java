package Exercicio6;

import java.io.*;
import java.net.*;

public class ServidorArquivos {
    public static void main(String[] args) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(5006)) {
            System.out.println("Servidor de Arquivos rodando...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                new Thread(() -> handleClient(clientSocket)).start();
            }
        }
    }

    private static void handleClient(Socket socket) {
        try (DataInputStream in = new DataInputStream(socket.getInputStream());
                DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

            String comando = in.readUTF();
            String[] parts = comando.split(" ");
            String acao = parts[0];
            String filename = parts.length > 1 ? parts[1] : "default.txt";

            if (acao.equals("UPLOAD")) {
                long size = in.readLong();
                try (FileOutputStream fos = new FileOutputStream("server_" + filename)) {
                    byte[] buffer = new byte[4096];
                    int read;
                    long totalRead = 0;
                    while (totalRead < size
                            && (read = in.read(buffer, 0, (int) Math.min(buffer.length, size - totalRead))) != -1) {
                        fos.write(buffer, 0, read);
                        totalRead += read;
                    }
                }
                System.out.println("Upload concluído: " + filename);

            } else if (acao.equals("DOWNLOAD")) {
                File file = new File("server_" + filename);
                if (file.exists()) {
                    out.writeBoolean(true);
                    out.writeLong(file.length());
                    try (FileInputStream fis = new FileInputStream(file)) {
                        byte[] buffer = new byte[4096];
                        int read;
                        while ((read = fis.read(buffer)) != -1) {
                            out.write(buffer, 0, read);
                        }
                    }
                } else {
                    out.writeBoolean(false);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}