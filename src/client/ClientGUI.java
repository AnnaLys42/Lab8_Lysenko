package client;

import common.Participant;
import common.RemoteService;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ClientGUI extends JFrame {
    private RemoteService service;

    private JTextField nameField;
    private JTextField emailField;
    private JTextField affiliationField;
    private JTextField titleField;
    private JTextArea logArea;

    public ClientGUI() {
        setTitle("Conference Registration Client (RMI)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        connectToServer();

        initComponents();
    }

    private void connectToServer() {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            service = (RemoteService) registry.lookup("ConferenceService");
            log("Connected to RMI server successfully.");
        } catch (Exception e) {
            log("ERROR: Cannot connect to server - " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Could not connect to RMI server.\nMake sure the server is running on port 1099.",
                    "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initComponents() {
        // Панель вводу
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(new TitledBorder("Participant Registration Form"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("Full Name:*"), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(20);
        inputPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(new JLabel("Email:*"), gbc);
        gbc.gridx = 1;
        emailField = new JTextField(20);
        inputPanel.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(new JLabel("Affiliation:"), gbc);
        gbc.gridx = 1;
        affiliationField = new JTextField(20);
        inputPanel.add(affiliationField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        inputPanel.add(new JLabel("Presentation Title:"), gbc);
        gbc.gridx = 1;
        titleField = new JTextField(20);
        inputPanel.add(titleField, gbc);

        // Кнопки
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton registerBtn = new JButton("Register");
        JButton viewAllBtn = new JButton("View All Participants");
        JButton exportBtn = new JButton("Export to XML");

        registerBtn.addActionListener(e -> registerParticipant());
        viewAllBtn.addActionListener(e -> viewAllParticipants());
        exportBtn.addActionListener(e -> exportToXML());

        buttonPanel.add(registerBtn);
        buttonPanel.add(viewAllBtn);
        buttonPanel.add(exportBtn);

        // Лог-область
        logArea = new JTextArea(12, 50);
        logArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBorder(new TitledBorder("Activity Log"));

        // Збірка
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void registerParticipant() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String affiliation = affiliationField.getText().trim();
        String title = titleField.getText().trim();

        if (name.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Email are required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Participant p = new Participant(name, email, affiliation, title);
            service.registerParticipant(p);
            log("✓ Registered: " + name + " (" + email + ")");

            // Очистити форму
            nameField.setText("");
            emailField.setText("");
            affiliationField.setText("");
            titleField.setText("");

        } catch (Exception e) {
            log("✗ Registration failed: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Registration error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewAllParticipants() {
        try {
            var list = service.getAllParticipants();
            if (list.isEmpty()) {
                log("No participants registered yet.");
            } else {
                log("\n--- Current Participants (" + list.size() + ") ---");
                for (int i = 0; i < list.size(); i++) {
                    log((i+1) + ". " + list.get(i));
                }
            }
        } catch (Exception e) {
            log("Failed to retrieve participants: " + e.getMessage());
        }
    }

    private void exportToXML() {
        try {
            service.exportToXML("participants.xml");
            log("Exported successfully to participants.xml");
        } catch (Exception e) {
            log("Export failed: " + e.getMessage());
        }
    }

    private void log(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ClientGUI().setVisible(true);
        });
    }
}