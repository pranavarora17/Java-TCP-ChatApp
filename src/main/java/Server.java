import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

public class Server extends JFrame {

    // Socket components
    private ServerSocket server;
    private Socket socket;

    private BufferedReader br;
    private PrintWriter out;

    // GUI Components
    private JLabel heading;
    private JLabel statusLabel;
    private JTextArea messageArea;
    private JTextField messageInput;
    private JButton sendButton;

    // Colors
    private final Color BACKGROUND = new Color(245, 247, 250);
    private final Color HEADER_COLOR = new Color(35, 45, 65);
    private final Color SERVER_COLOR = new Color(35, 150, 100);

    private final Font font = new Font("SansSerif", Font.PLAIN, 16);

    // Constructor
    public Server() {

        createGUI();

        // Start server in background
        startServer();
    }

    // ================= GUI =================

    private void createGUI() {

        setTitle("Server Messenger");
        setSize(550, 650);
        setMinimumSize(new Dimension(400, 450));
        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        setLayout(new BorderLayout());

        // ================= HEADER =================

        JPanel headerPanel = new JPanel(new BorderLayout());

        headerPanel.setBackground(HEADER_COLOR);
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        heading = new JLabel("  Server Messenger");

        heading.setFont(new Font("SansSerif", Font.BOLD, 22));
        heading.setForeground(Color.WHITE);

        // Server Logo
        try {

            ImageIcon icon = new ImageIcon(
                    getClass().getResource("/ServerLogo.jpg")
            );

            Image img = icon.getImage().getScaledInstance(
                    40, 40, Image.SCALE_SMOOTH
            );

            heading.setIcon(new ImageIcon(img));

        } catch (Exception e) {

            System.out.println("Server logo not found.");

        }

        statusLabel = new JLabel("● Starting server...");

        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setForeground(Color.YELLOW);

        JPanel titlePanel = new JPanel(new BorderLayout());

        titlePanel.setOpaque(false);

        titlePanel.add(heading, BorderLayout.CENTER);
        titlePanel.add(statusLabel, BorderLayout.SOUTH);

        headerPanel.add(titlePanel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);

        // ================= MESSAGE AREA =================

        messageArea = new JTextArea();

        messageArea.setFont(font);
        messageArea.setEditable(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);

        messageArea.setBackground(BACKGROUND);
        messageArea.setForeground(new Color(40, 45, 55));

        messageArea.setBorder(
                new EmptyBorder(15, 15, 15, 15)
        );

        JScrollPane scrollPane = new JScrollPane(messageArea);

        scrollPane.setBorder(null);

        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        // ================= INPUT PANEL =================

        JPanel inputPanel = new JPanel(new BorderLayout(10, 0));

        inputPanel.setBackground(Color.WHITE);

        inputPanel.setBorder(
                new EmptyBorder(15, 15, 15, 15)
        );

        messageInput = new JTextField();

        messageInput.setFont(font);

        messageInput.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(210, 215, 225)
                        ),
                        new EmptyBorder(10, 12, 10, 12)
                )
        );

        messageInput.setToolTipText("Type your message here...");

        sendButton = new JButton("Send");

        sendButton.setFont(
                new Font("SansSerif", Font.BOLD, 15)
        );

        sendButton.setBackground(SERVER_COLOR);
        sendButton.setForeground(Color.WHITE);

        sendButton.setFocusPainted(false);

        sendButton.setBorder(
                new EmptyBorder(12, 20, 12, 20)
        );

        sendButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        inputPanel.add(messageInput, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        add(inputPanel, BorderLayout.SOUTH);

        // ================= EVENT LISTENERS =================

        // Enter key
        messageInput.addActionListener(e -> sendMessage());

        // Send button
        sendButton.addActionListener(e -> sendMessage());

        // Window closing
        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {

                closeConnection();

                dispose();

            }
        });

        // Initially disable input
        messageInput.setEnabled(false);
        sendButton.setEnabled(false);

        setVisible(true);
    }

    // ================= START SERVER =================

    private void startServer() {

        new Thread(() -> {

            try {

                server = new ServerSocket(7777);

                SwingUtilities.invokeLater(() -> {

                    statusLabel.setText("● Waiting for client...");
                    statusLabel.setForeground(Color.YELLOW);

                    appendMessage(
                            "Server started on port 7777.",
                            "SYSTEM"
                    );

                    appendMessage(
                            "Waiting for client connection...",
                            "SYSTEM"
                    );

                });

                // Wait for client
                socket = server.accept();

                br = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                );

                out = new PrintWriter(
                        socket.getOutputStream(), true
                );

                SwingUtilities.invokeLater(() -> {

                    statusLabel.setText("● Client Connected");
                    statusLabel.setForeground(
                            new Color(100, 220, 140)
                    );

                    appendMessage(
                            "Client connected successfully!",
                            "SYSTEM"
                    );

                    messageInput.setEnabled(true);
                    sendButton.setEnabled(true);

                    messageInput.requestFocusInWindow();

                });

                // Start reading client messages
                startReading();

            } catch (IOException e) {

                SwingUtilities.invokeLater(() -> {

                    statusLabel.setText("● Server Error");
                    statusLabel.setForeground(Color.RED);

                    appendMessage(
                            "Server error: " + e.getMessage(),
                            "SYSTEM"
                    );

                });

            }

        }).start();
    }

    // ================= SEND MESSAGE =================

    private void sendMessage() {

        String message = messageInput.getText().trim();

        if (message.isEmpty()) {
            return;
        }

        if (socket == null || socket.isClosed() || out == null) {

            appendMessage(
                    "No client connected.",
                    "SYSTEM"
            );

            return;
        }

        out.println(message);

        if (out.checkError()) {

            appendMessage("Failed to send message.", "SYSTEM");
            return;
        }

        appendMessage("You: " + message, "YOU");

        messageInput.setText("");

        messageInput.requestFocusInWindow();
    }

    // ================= READ MESSAGES =================

    private void startReading() {

        Thread readerThread = new Thread(() -> {

            try {

                String message;

                while ((message = br.readLine()) != null) {

                    if (message.equalsIgnoreCase("exit")) {
                        break;
                    }

                    String receivedMessage = message;

                    SwingUtilities.invokeLater(() -> {

                        appendMessage(
                                "Client: " + receivedMessage,
                                "CLIENT"
                        );

                    });

                }

            } catch (IOException e) {

                System.out.println("Reader connection closed.");

            } finally {

                SwingUtilities.invokeLater(() -> {

                    statusLabel.setText("● Client Disconnected");

                    statusLabel.setForeground(Color.RED);

                    messageInput.setEnabled(false);
                    sendButton.setEnabled(false);

                    appendMessage(
                            "Client disconnected.",
                            "SYSTEM"
                    );

                });

            }

        });

        readerThread.setDaemon(true);

        readerThread.start();
    }

    // ================= DISPLAY MESSAGES =================

    private void appendMessage(String message, String type) {

        messageArea.append(message + "\n\n");

        messageArea.setCaretPosition(
                messageArea.getDocument().getLength()
        );
    }

    // ================= CLOSE CONNECTION =================

    private void closeConnection() {

        try {

            if (socket != null && !socket.isClosed()) {

                if (out != null) {
                    out.println("exit");
                }

                socket.close();
            }

            if (server != null && !server.isClosed()) {

                server.close();
            }

        } catch (IOException e) {

            System.out.println("Error closing server.");

        }
    }

    // ================= MAIN =================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(Server::new);

    }
}