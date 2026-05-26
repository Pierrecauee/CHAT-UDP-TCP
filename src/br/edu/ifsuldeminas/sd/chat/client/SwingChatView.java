package br.edu.ifsuldeminas.sd.chat.client;

import br.edu.ifsuldeminas.sd.chat.ChatException;
import br.edu.ifsuldeminas.sd.chat.ChatFactory;
import br.edu.ifsuldeminas.sd.chat.MessageContainer;
import br.edu.ifsuldeminas.sd.chat.Sender;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class SwingChatView extends JFrame implements MessageContainer {

    private static final Color BG          = new Color(15, 15, 15);
    private static final Color SURFACE     = new Color(24, 24, 24);
    private static final Color BORDER      = new Color(45, 45, 45);
    private static final Color YELLOW      = new Color(255, 200, 0);
    private static final Color YELLOW_DIM  = new Color(160, 125, 0);
    private static final Color YELLOW_DARK = new Color(50, 38, 0);
    private static final Color WHITE       = new Color(220, 220, 220);
    private static final Color MUTED       = new Color(100, 100, 100);
    private static final Color RED         = new Color(220, 60, 60);
    private static final Color GREEN       = new Color(80, 200, 100);

    private static final Font SANS_SM  = new Font("SansSerif", Font.PLAIN, 11);
    private static final Font SANS_MD  = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font SANS_BD  = new Font("SansSerif", Font.BOLD,  13);
    private static final Font SANS_TTL = new Font("SansSerif", Font.BOLD,  16);

    private JTextField  fieldUsername, fieldLocalPort, fieldRemoteIP, fieldRemotePort;
    private JRadioButton radioUDP, radioTCP;
    private JButton     btnConnect;
    private JLabel      lblStatus, lblProtocol;
    private JTextPane   chatPane;
    private StyledDocument chatDoc;
    private JTextField  fieldMessage;
    private JButton     btnSend;

    private Sender  sender;
    private String  username;
    private boolean connected = false;

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    public SwingChatView() {
        super("Chat UDP/TCP");
        buildUI();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(780, 600);
        setMinimumSize(new Dimension(620, 460));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void buildUI() {
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(0, 0));
        add(buildHeader(),   BorderLayout.NORTH);
        add(buildChat(),     BorderLayout.CENTER);
        add(buildFooter(),   BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(14, 20, 14, 20)));

        JPanel titleArea = new JPanel(new GridLayout(2, 1, 0, 2));
        titleArea.setOpaque(false);

        JLabel title = new JLabel("Chat UDP / TCP");
        title.setFont(SANS_TTL);
        title.setForeground(YELLOW);

        lblStatus = new JLabel("● offline");
        lblStatus.setFont(SANS_SM);
        lblStatus.setForeground(MUTED);

        titleArea.add(title);
        titleArea.add(lblStatus);

        JPanel form = buildConnectionForm();

        header.add(titleArea, BorderLayout.WEST);
        header.add(form,      BorderLayout.CENTER);
        header.add(buildConnectBtn(), BorderLayout.EAST);

        return header;
    }

    private JPanel buildConnectionForm() {
        JPanel grid = new JPanel(new GridLayout(2, 4, 10, 6));
        grid.setOpaque(false);

        fieldUsername   = minimalField("nome");
        fieldLocalPort  = minimalField("porta local");
        fieldRemoteIP   = minimalField("IP remoto");
        fieldRemotePort = minimalField("porta remota");

        radioUDP = new JRadioButton("UDP", true);
        radioTCP = new JRadioButton("TCP");
        styleRadio(radioUDP);
        styleRadio(radioTCP);

        ButtonGroup group = new ButtonGroup();
        group.add(radioUDP);
        group.add(radioTCP);

        JPanel protocolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        protocolPanel.setOpaque(false);
        protocolPanel.add(radioUDP);
        protocolPanel.add(radioTCP);

        lblProtocol = new JLabel("Protocolo");
        lblProtocol.setFont(SANS_SM);
        lblProtocol.setForeground(MUTED);

        grid.add(minimalLabel("Nome"));        grid.add(fieldUsername);
        grid.add(minimalLabel("Porta local")); grid.add(fieldLocalPort);
        grid.add(minimalLabel("IP remoto"));   grid.add(fieldRemoteIP);
        grid.add(minimalLabel("Porta remota")); grid.add(fieldRemotePort);

        JPanel wrapper = new JPanel(new BorderLayout(0, 6));
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(0, 16, 0, 16));
        wrapper.add(grid, BorderLayout.CENTER);
        wrapper.add(protocolPanel, BorderLayout.SOUTH);

        return wrapper;
    }

    private JPanel buildConnectBtn() {
        btnConnect = new JButton("Conectar");
        btnConnect.setFont(SANS_BD);
        btnConnect.setBackground(YELLOW);
        btnConnect.setForeground(new Color(15, 15, 15));
        btnConnect.setFocusPainted(false);
        btnConnect.setBorderPainted(false);
        btnConnect.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnConnect.setPreferredSize(new Dimension(110, 40));
        btnConnect.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnConnect.setBackground(new Color(255, 220, 40)); }
            public void mouseExited(MouseEvent e)  { btnConnect.setBackground(YELLOW); }
        });
        btnConnect.addActionListener(e -> handleConnect());

        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.add(btnConnect);
        return p;
    }

    private JScrollPane buildChat() {
        chatPane = new JTextPane();
        chatPane.setEditable(false);
        chatPane.setBackground(BG);
        chatPane.setFont(SANS_MD);
        chatPane.setBorder(new EmptyBorder(14, 18, 14, 18));
        chatDoc = chatPane.getStyledDocument();

        JScrollPane scroll = new JScrollPane(chatPane);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setBackground(BG);

        appendSystem("Bem-vindo. Configure a conexao e clique em Conectar.");
        return scroll;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.setBackground(SURFACE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER),
                new EmptyBorder(12, 20, 12, 20)));

        fieldMessage = new JTextField();
        fieldMessage.setBackground(BG);
        fieldMessage.setForeground(WHITE);
        fieldMessage.setCaretColor(YELLOW);
        fieldMessage.setFont(SANS_MD);
        fieldMessage.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        fieldMessage.setEnabled(false);
        fieldMessage.addActionListener(e -> handleSend());

        btnSend = new JButton("Enviar");
        btnSend.setFont(SANS_BD);
        btnSend.setBackground(YELLOW_DARK);
        btnSend.setForeground(YELLOW);
        btnSend.setFocusPainted(false);
        btnSend.setBorder(BorderFactory.createLineBorder(YELLOW_DIM, 1));
        btnSend.setEnabled(false);
        btnSend.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSend.setPreferredSize(new Dimension(90, 36));
        btnSend.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { if (btnSend.isEnabled()) btnSend.setBackground(new Color(80, 60, 0)); }
            public void mouseExited(MouseEvent e)  { btnSend.setBackground(YELLOW_DARK); }
        });
        btnSend.addActionListener(e -> handleSend());

        footer.add(fieldMessage, BorderLayout.CENTER);
        footer.add(btnSend,      BorderLayout.EAST);
        return footer;
    }

    private void handleConnect() {
        if (connected) return;

        String name      = getVal(fieldUsername,   "nome");
        String ip        = getVal(fieldRemoteIP,   "IP remoto");
        String localStr  = getVal(fieldLocalPort,  "porta local");
        String remoteStr = getVal(fieldRemotePort, "porta remota");

        if (name.isEmpty() || ip.isEmpty() || localStr.isEmpty() || remoteStr.isEmpty()) {
            appendError("Preencha todos os campos antes de conectar.");
            return;
        }

        int localPort, remotePort;
        try {
            localPort  = Integer.parseInt(localStr);
            remotePort = Integer.parseInt(remoteStr);
        } catch (NumberFormatException ex) {
            appendError("As portas devem ser numeros inteiros.");
            return;
        }

        boolean useTCP = radioTCP.isSelected();
        username = name;

        appendSystem("Conectando via " + (useTCP ? "TCP" : "UDP") + "...");

        try {
            if (useTCP) {
                sender = ChatFactory.buildTCP(ip, remotePort, localPort, this);
            } else {
                sender = ChatFactory.build(ip, remotePort, localPort, this);
            }
            connected = true;

            SwingUtilities.invokeLater(() -> {
                lblStatus.setText("● online  |  " + (useTCP ? "TCP" : "UDP") + "  |  " + username);
                lblStatus.setForeground(GREEN);
                btnConnect.setText("Conectado");
                btnConnect.setEnabled(false);
                btnConnect.setBackground(BORDER);
                fieldUsername.setEnabled(false);
                fieldLocalPort.setEnabled(false);
                fieldRemoteIP.setEnabled(false);
                fieldRemotePort.setEnabled(false);
                radioUDP.setEnabled(false);
                radioTCP.setEnabled(false);
                fieldMessage.setEnabled(true);
                btnSend.setEnabled(true);
                fieldMessage.requestFocus();
                appendSystem("Conexao estabelecida. Pode enviar mensagens.");
            });

        } catch (ChatException ex) {
            appendError("Falha: " + ex.getCause().getMessage());
        }
    }

    private void handleSend() {
        if (!connected || sender == null) return;
        String text = fieldMessage.getText().trim();
        if (text.isEmpty()) return;
        try {
            sender.send(text + MessageContainer.FROM + username);
            appendSent(username, text);
            fieldMessage.setText("");
        } catch (ChatException ex) {
            appendError("Erro ao enviar: " + ex.getMessage());
        }
    }

    @Override
    public void newMessage(String message) {
        if (message == null || message.trim().isEmpty()) return;
        SwingUtilities.invokeLater(() -> {
            String[] parts = message.split(MessageContainer.FROM, 2);
            if (parts.length == 2 && !parts[0].trim().isEmpty())
                appendReceived(parts[1].trim(), parts[0].trim());
        });
    }

    private void appendSent(String from, String text) {
        try {
            String ts = LocalTime.now().format(TIME);

            SimpleAttributeSet time = new SimpleAttributeSet();
            StyleConstants.setForeground(time, MUTED);
            StyleConstants.setFontSize(time, 10);
            StyleConstants.setFontFamily(time, "SansSerif");

            SimpleAttributeSet name = new SimpleAttributeSet();
            StyleConstants.setForeground(name, YELLOW);
            StyleConstants.setFontSize(name, 12);
            StyleConstants.setFontFamily(name, "SansSerif");
            StyleConstants.setBold(name, true);

            SimpleAttributeSet body = new SimpleAttributeSet();
            StyleConstants.setForeground(body, WHITE);
            StyleConstants.setFontSize(body, 13);
            StyleConstants.setFontFamily(body, "SansSerif");

            SimpleAttributeSet para = new SimpleAttributeSet();
            StyleConstants.setSpaceAbove(para, 6f);
            StyleConstants.setAlignment(para, StyleConstants.ALIGN_RIGHT);

            int len = chatDoc.getLength();
            chatDoc.setParagraphAttributes(len, 1, para, false);
            chatDoc.insertString(chatDoc.getLength(), ts + "  ", time);
            chatDoc.insertString(chatDoc.getLength(), from + "\n", name);

            chatDoc.setParagraphAttributes(chatDoc.getLength(), 1, para, false);
            chatDoc.insertString(chatDoc.getLength(), text + "\n", body);

            chatPane.setCaretPosition(chatDoc.getLength());
        } catch (BadLocationException e) { e.printStackTrace(); }
    }

    private void appendReceived(String from, String text) {
        try {
            String ts = LocalTime.now().format(TIME);

            SimpleAttributeSet time = new SimpleAttributeSet();
            StyleConstants.setForeground(time, MUTED);
            StyleConstants.setFontSize(time, 10);
            StyleConstants.setFontFamily(time, "SansSerif");

            SimpleAttributeSet name = new SimpleAttributeSet();
            StyleConstants.setForeground(name, new Color(100, 180, 255));
            StyleConstants.setFontSize(name, 12);
            StyleConstants.setFontFamily(name, "SansSerif");
            StyleConstants.setBold(name, true);

            SimpleAttributeSet body = new SimpleAttributeSet();
            StyleConstants.setForeground(body, WHITE);
            StyleConstants.setFontSize(body, 13);
            StyleConstants.setFontFamily(body, "SansSerif");

            SimpleAttributeSet para = new SimpleAttributeSet();
            StyleConstants.setSpaceAbove(para, 6f);
            StyleConstants.setAlignment(para, StyleConstants.ALIGN_LEFT);

            int len = chatDoc.getLength();
            chatDoc.setParagraphAttributes(len, 1, para, false);
            chatDoc.insertString(chatDoc.getLength(), from + "  ", name);
            chatDoc.insertString(chatDoc.getLength(), ts + "\n", time);

            chatDoc.setParagraphAttributes(chatDoc.getLength(), 1, para, false);
            chatDoc.insertString(chatDoc.getLength(), text + "\n", body);

            chatPane.setCaretPosition(chatDoc.getLength());
        } catch (BadLocationException e) { e.printStackTrace(); }
    }

    private void appendSystem(String text) {
        try {
            SimpleAttributeSet s = new SimpleAttributeSet();
            StyleConstants.setForeground(s, MUTED);
            StyleConstants.setFontSize(s, 11);
            StyleConstants.setFontFamily(s, "SansSerif");
            StyleConstants.setItalic(s, true);
            StyleConstants.setAlignment(s, StyleConstants.ALIGN_CENTER);
            StyleConstants.setSpaceAbove(s, 4f);

            chatDoc.setParagraphAttributes(chatDoc.getLength(), 1, s, false);
            chatDoc.insertString(chatDoc.getLength(), text + "\n", s);
            chatPane.setCaretPosition(chatDoc.getLength());
        } catch (BadLocationException e) { e.printStackTrace(); }
    }

    private void appendError(String text) {
        try {
            SimpleAttributeSet s = new SimpleAttributeSet();
            StyleConstants.setForeground(s, RED);
            StyleConstants.setFontSize(s, 12);
            StyleConstants.setFontFamily(s, "SansSerif");
            StyleConstants.setAlignment(s, StyleConstants.ALIGN_CENTER);

            chatDoc.setParagraphAttributes(chatDoc.getLength(), 1, s, false);
            chatDoc.insertString(chatDoc.getLength(), "! " + text + "\n", s);
            chatPane.setCaretPosition(chatDoc.getLength());
        } catch (BadLocationException e) { e.printStackTrace(); }
    }

    private JTextField minimalField(String placeholder) {
        JTextField f = new JTextField(10);
        f.setBackground(BG);
        f.setForeground(WHITE);
        f.setCaretColor(YELLOW);
        f.setFont(SANS_MD);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(2, 4, 2, 4)));
        f.setText(placeholder);
        f.setForeground(MUTED);
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (f.getText().equals(placeholder)) { f.setText(""); f.setForeground(WHITE); }
                f.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, YELLOW_DIM),
                        new EmptyBorder(2, 4, 2, 4)));
            }
            public void focusLost(FocusEvent e) {
                if (f.getText().isEmpty()) { f.setText(placeholder); f.setForeground(MUTED); }
                f.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                        new EmptyBorder(2, 4, 2, 4)));
            }
        });
        return f;
    }

    private JLabel minimalLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(SANS_SM);
        l.setForeground(MUTED);
        return l;
    }

    private void styleRadio(JRadioButton r) {
        r.setFont(SANS_SM);
        r.setForeground(WHITE);
        r.setBackground(SURFACE);
        r.setFocusPainted(false);
        r.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private String getVal(JTextField f, String placeholder) {
        String v = f.getText().trim();
        return v.equals(placeholder) ? "" : v;
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(SwingChatView::new);
    }
}
