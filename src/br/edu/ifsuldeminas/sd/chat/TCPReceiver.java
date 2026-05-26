package br.edu.ifsuldeminas.sd.chat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;

class TCPReceiver implements Receiver {

    private int portNumber;
    private MessageContainer container;
    private boolean isRunning = false;

    public TCPReceiver(int portNumber, MessageContainer container) throws ChatException {
        if (portNumber <= 1024)
            throw new IllegalArgumentException("O receiver nao pode usar portas reservadas.");
        if (container == null)
            throw new IllegalArgumentException("O container nao pode ser nulo.");
        this.portNumber = portNumber;
        this.container = container;
        new Thread(this).start();
    }

    public void run() {
        if (!isRunning) {
            isRunning = true;
            try (ServerSocket serverSocket = new ServerSocket(portNumber)) {
                while (true) {
                    Socket client = serverSocket.accept();
                    new Thread(() -> handleClient(client)).start();
                }
            } catch (IOException e) {
                container.newMessage("Erro ao aguardar conexoes TCP.");
            }
        }
    }

    private void handleClient(Socket client) {
        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(client.getInputStream()))) {
            String line;
            while ((line = in.readLine()) != null) {
                container.newMessage(line.trim());
            }
        } catch (IOException e) {
            container.newMessage("Conexao TCP encerrada.");
        }
    }
}
