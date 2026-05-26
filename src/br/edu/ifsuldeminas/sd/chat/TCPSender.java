package br.edu.ifsuldeminas.sd.chat;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

class TCPSender implements Sender {

    private Socket socket;
    private PrintWriter out;

    public TCPSender(String host, int port) throws ChatException {
        try {
            socket = new Socket(host, port);
            out = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            throw new ChatException("Erro ao conectar via TCP.", e);
        }
    }

    public void send(String message) throws ChatException {
        out.println(message);
        if (out.checkError()) {
            throw new ChatException("Erro ao enviar mensagem TCP.", new IOException("PrintWriter error"));
        }
    }
}
