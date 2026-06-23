package Exercicio6;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ClienteTeste {
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int porta = 5006;

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n--- Cliente do Servidor de Arquivos ---");
                System.out.println("1. Fazer UPLOAD de um arquivo");
                System.out.println("2. Fazer DOWNLOAD de um arquivo");
                System.out.println("3. Sair");
                System.out.print("Escolha uma opção: ");
                String opcao = scanner.nextLine();

                if (opcao.equals("3")) {
                    System.out.println("Saindo...");
                    break;
                }

                if (!opcao.equals("1") && !opcao.equals("2")) {
                    System.out.println("Opção inválida.");
                    continue;
                }

                System.out.print("Digite o nome do arquivo: ");
                String filename = scanner.nextLine();

                try (Socket socket = new Socket(host, porta);
                        DataOutputStream out = new DataOutputStream(socket.getOutputStream());
                        DataInputStream in = new DataInputStream(socket.getInputStream())) {

                    if (opcao.equals("1")) {
                        File file = new File(filename);
                        if (!file.exists() || !file.isFile()) {
                            System.out.println("Erro: Arquivo '" + filename + "' não encontrado localmente.");
                            continue;
                        }

                        long size = file.length();
                        System.out.println("Enviando comando UPLOAD para o arquivo: " + filename + " (" + size + " bytes)");
                        out.writeUTF("UPLOAD " + filename);
                        out.writeLong(size);

                        try (FileInputStream fis = new FileInputStream(file)) {
                            byte[] buffer = new byte[4096];
                            int read;
                            while ((read = fis.read(buffer)) != -1) {
                                out.write(buffer, 0, read);
                            }
                        }
                        out.flush();
                        System.out.println("Upload concluído com sucesso!");

                    } else {
                        System.out.println("Enviando comando DOWNLOAD para o arquivo: " + filename);
                        out.writeUTF("DOWNLOAD " + filename);
                        out.flush();

                        boolean existe = in.readBoolean();
                        if (existe) {
                            long size = in.readLong();
                            System.out.println("Arquivo encontrado no servidor. Tamanho: " + size + " bytes.");
                            File destFile = new File("client_" + filename);
                            try (FileOutputStream fos = new FileOutputStream(destFile)) {
                                byte[] buffer = new byte[4096];
                                int read;
                                long totalRead = 0;
                                while (totalRead < size && (read = in.read(buffer, 0, (int) Math.min(buffer.length, size - totalRead))) != -1) {
                                    fos.write(buffer, 0, read);
                                    totalRead += read;
                                }
                            }
                            System.out.println("Download concluído! Arquivo salvo como: " + destFile.getName());
                        } else {
                            System.out.println("Erro: Arquivo não existe no servidor (lembre-se que o servidor procura por 'server_' + nome do arquivo).");
                        }
                    }

                } catch (IOException e) {
                    System.out.println("Erro durante a comunicação: " + e.getMessage());
                }
            }
        }
    }
}
