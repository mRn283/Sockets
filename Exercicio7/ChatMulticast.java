package Exercicio7;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.net.SocketAddress;
import java.util.Scanner;

public class ChatMulticast {
    private static final String MCAST_GRP = "224.1.1.1";
    private static final int MCAST_PORT = 5007;

    public static void main(String[] args) throws IOException {
        InetAddress group = InetAddress.getByName(MCAST_GRP);
        SocketAddress groupAddress = new InetSocketAddress(group, MCAST_PORT);
        NetworkInterface netIf = getMulticastInterface();
        System.out.println("Interface de rede selecionada: " + netIf.getDisplayName());

        MulticastSocket socket = new MulticastSocket(MCAST_PORT);
        socket.joinGroup(groupAddress, netIf);

        Scanner scanner = new Scanner(System.in);
        System.out.print("Digite seu nome/apelido para o chat: ");
        String apelido = scanner.nextLine().trim();
        if (apelido.isEmpty()) {
            apelido = "User_" + (new java.util.Random().nextInt(900) + 100);
        }

        String clientId = java.util.UUID.randomUUID().toString();

        System.out.println("\nChat Multicast iniciado. Digite suas mensagens (ou 'sair' para encerrar):");

        final String finalApelido = apelido;
        new Thread(() -> {
            try {
                byte[] buffer = new byte[1024];
                while (true) {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);
                    String raw = new String(packet.getData(), 0, packet.getLength());
                    
                    // O formato esperado é: clientId;apelido;mensagem
                    String[] parts = raw.split(";", 3);
                    if (parts.length == 3) {
                        String msgClientId = parts[0];
                        String msgApelido = parts[1];
                        String msgTexto = parts[2];
                        
                        if (!msgClientId.equals(clientId)) {
                            if (msgTexto.equals("[ENTROU]")) {
                                System.out.println("\n*** " + msgApelido + " entrou no chat ***");
                            } else if (msgTexto.equals("[SAIU]")) {
                                System.out.println("\n*** " + msgApelido + " saiu do chat ***");
                            } else {
                                System.out.println("\n[" + msgApelido + "]: " + msgTexto);
                            }
                        }
                    } else {
                        // Compatibilidade caso o outro cliente use a versão anterior
                        System.out.println("\n[Mensagem recebida]: " + raw);
                    }
                }
            } catch (IOException e) {
                // Fechamento esperado do socket ao sair
            }
        }).start();

        // Envia notificação de que este usuário entrou no chat
        String joinPayload = clientId + ";" + finalApelido + ";[ENTROU]";
        byte[] joinBytes = joinPayload.getBytes();
        DatagramPacket joinPacket = new DatagramPacket(joinBytes, joinBytes.length, group, MCAST_PORT);
        socket.send(joinPacket);

        while (true) {
            String msg = scanner.nextLine();
            if (msg.equalsIgnoreCase("sair"))
                break;

            String payload = clientId + ";" + finalApelido + ";" + msg;
            byte[] msgBytes = payload.getBytes();
            DatagramPacket packet = new DatagramPacket(msgBytes, msgBytes.length, group, MCAST_PORT);
            socket.send(packet);
            System.out.println("[Mensagem enviada]: " + msg);
        }

        // Envia notificação de que este usuário saiu do chat
        String leavePayload = clientId + ";" + finalApelido + ";[SAIU]";
        byte[] leaveBytes = leavePayload.getBytes();
        DatagramPacket leavePacket = new DatagramPacket(leaveBytes, leaveBytes.length, group, MCAST_PORT);
        socket.send(leavePacket);

        socket.leaveGroup(groupAddress, netIf);
        socket.close();
        scanner.close();
    }

    private static NetworkInterface getMulticastInterface() throws IOException {
        try {
            NetworkInterface ni = NetworkInterface.getByInetAddress(InetAddress.getLocalHost());
            if (ni != null && ni.isUp() && ni.supportsMulticast()) {
                return ni;
            }
        } catch (Exception e) {
            // Ignore
        }
        java.util.Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
        while (interfaces.hasMoreElements()) {
            NetworkInterface ni = interfaces.nextElement();
            if (ni.isUp() && ni.supportsMulticast()) {
                return ni;
            }
        }
        return NetworkInterface.getByInetAddress(InetAddress.getLoopbackAddress());
    }
}