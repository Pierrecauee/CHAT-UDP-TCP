package br.edu.ifsuldeminas.sd.chat;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class ChatFactory {

    private static int DEFAULT_RECEIVER_BUFFER_SIZE = 1000;

    public static Sender build(String serverName, int serverPort,
            int localPort, MessageContainer container) throws ChatException {
        try {
            new UDPReceiver(localPort, DEFAULT_RECEIVER_BUFFER_SIZE, container);
            return new UDPSender(InetAddress.getByName(serverName), serverPort);
        } catch (UnknownHostException e) {
            throw new ChatException("Servidor nao conhecido.", e);
        }
    }

    public static Sender buildTCP(String serverName, int serverPort,
            int localPort, MessageContainer container) throws ChatException {
        new TCPReceiver(localPort, container);
        return new TCPSender(serverName, serverPort);
    }
}
