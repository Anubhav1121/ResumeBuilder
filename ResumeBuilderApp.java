import javax.swing.*;
import java.awt.*;
import java.io.File;

public class ResumeBuilderApp extends JFrame {
    CardLayout cardLayout;
    JPanel mainPanel;

    // 🔹 Global resume fields
    private JTextField nameField, emailField, phoneField, addressField, langField;
    private JTextArea eduArea, expArea, skillsArea, projArea, profileArea;
    private String photoPath = null; // store uploaded photo path

    public ResumeBuilderApp() {
        setTitle("Resume Builder");
        setSize(800, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Pages
        mainPanel.add(welcomePage(), "Welcome");
        mainPanel.add(loginPage(), "Login");
        mainPanel.add(signupPage(), "SignupForm");
        mainPanel.add(detailsPage(), "Details");
        mainPanel.add(previewPage(), "Preview");

        add(mainPanel);
        setVisible(true);
    }

    // ---------------- Page 1 - Welcome ----------------
    private JPanel welcomePage() {
        JPanel panel = new JPanel(new BorderLayout()) {
            private Image backgroundImage = new ImageIcon("Resumebg.png").getImage();

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        };

        JLabel label = new JLabel("WELCOME TO RESUME BUILDER", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 40));
        label.setForeground(Color.WHITE);
        label.setBorder(BorderFactory.createEmptyBorder(40, 0, 20, 0));

        ImageIcon logo = new ImageIcon("ResumeLogo.png");
        JLabel logoLabel = new JLabel(logo, SwingConstants.CENTER);

        JButton btn = new JButton("CONTINUE");
        btn.setPreferredSize(new Dimension(140, 40));
        btn.setFont(new Font("Arial", Font.BOLD, 16));
        btn.setFocusPainted(false);
        btn.setBackground(new Color(0, 102, 204));
        btn.setForeground(Color.WHITE);
        btn.addActionListener(e -> cardLayout.show(mainPanel, "Login"));

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 40, 0));
        buttonPanel.add(btn);

        panel.add(label, BorderLayout.NORTH);
        panel.add(logoLabel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // ---------------- Page 2 - Login ----------------
    private JPanel loginPage() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        JLabel heading = new JLabel("Login", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 36));
        heading.setForeground(new Color(0, 102, 204));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel emailLabel = new JLabel("Email:");
        JTextField emailField = new JTextField(20);
        JLabel passLabel = new JLabel("Password:");
        JPasswordField passField = new JPasswordField(20);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(new Color(0, 153, 76));
        loginBtn.setForeground(Color.WHITE);

        JButton signupBtn = new JButton("Sign Up");
        signupBtn.setBackground(new Color(0, 102, 204));
        signupBtn.setForeground(Color.WHITE);

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(emailLabel, gbc);
        gbc.gridx = 1; formPanel.add(emailField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(passLabel, gbc);
        gbc.gridx = 1; formPanel.add(passField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(loginBtn, gbc);
        gbc.gridx = 1; formPanel.add(signupBtn, gbc);

        loginBtn.addActionListener(e -> cardLayout.show(mainPanel, "Details"));
        signupBtn.addActionListener(e -> cardLayout.show(mainPanel, "SignupForm"));

        panel.add(heading, BorderLayout.NORTH);
        panel.add(formPanel, BorderLayout.CENTER);

        return panel;
    }

    // ---------------- Page 3 - Signup ----------------
    private JPanel signupPage() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        JLabel heading = new JLabel("Sign Up", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 36));
        heading.setForeground(new Color(0, 102, 204));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = new JTextField(20);
        JTextField emailField = new JTextField(20);
        JPasswordField passField = new JPasswordField(20);
        JPasswordField confirmField = new JPasswordField(20);

        JButton registerBtn = new JButton("Register");
        registerBtn.setBackground(new Color(0, 153, 76));
        registerBtn.setForeground(Color.WHITE);

        JButton backBtn = new JButton("Back");
        backBtn.setBackground(new Color(204, 0, 0));
        backBtn.setForeground(Color.WHITE);

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; formPanel.add(nameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; formPanel.add(emailField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; formPanel.add(passField, gbc);
        gbc.gridx = 0; gbc.gridy = 3; formPanel.add(new JLabel("Confirm Password:"), gbc);
        gbc.gridx = 1; formPanel.add(confirmField, gbc);
        gbc.gridx = 0; gbc.gridy = 4; formPanel.add(registerBtn, gbc);
        gbc.gridx = 1; formPanel.add(backBtn, gbc);

        registerBtn.addActionListener(e -> {
            if (!new String(passField.getPassword())
                    .equals(new String(confirmField.getPassword()))) {
                JOptionPane.showMessageDialog(panel, "Passwords do not match!");
            } else {
                JOptionPane.showMessageDialog(panel, "Registration Successful!");
                cardLayout.show(mainPanel, "Login");
            }
        });

        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "Login"));

        panel.add(heading, BorderLayout.NORTH);
        panel.add(formPanel, BorderLayout.CENTER);

        return panel;
    }

    // ---------------- Page 4 - Details ----------------
    private JPanel detailsPage() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel heading = new JLabel("Enter Your Resume Details", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(new Color(0, 102, 204));

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));

        // Initialize global fields
        nameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();
        addressField = new JTextField();
        eduArea = new JTextArea(3, 20);
        expArea = new JTextArea(3, 20);
        skillsArea = new JTextArea(3, 20);
        langField = new JTextField();
        projArea = new JTextArea(3, 20);
        profileArea = new JTextArea(4, 20);

        // Upload photo
        JButton uploadBtn = new JButton("Upload Photo");
        uploadBtn.setBackground(new Color(0, 102, 204));
        uploadBtn.setForeground(Color.WHITE);

        uploadBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            int result = chooser.showOpenDialog(panel);
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                photoPath = file.getAbsolutePath();
                JOptionPane.showMessageDialog(panel, "Photo uploaded: " + file.getName());
            }
        });

        // Add to form
        formPanel.add(new JLabel("Full Name:")); formPanel.add(nameField);
        formPanel.add(new JLabel("Email:")); formPanel.add(emailField);
        formPanel.add(new JLabel("Phone:")); formPanel.add(phoneField);
        formPanel.add(new JLabel("Address:")); formPanel.add(addressField);
        formPanel.add(new JLabel("Education:")); formPanel.add(new JScrollPane(eduArea));
        formPanel.add(new JLabel("Work Experience:")); formPanel.add(new JScrollPane(expArea));
        formPanel.add(new JLabel("Skills:")); formPanel.add(new JScrollPane(skillsArea));
        formPanel.add(new JLabel("Languages:")); formPanel.add(langField);
        formPanel.add(new JLabel("Projects:")); formPanel.add(new JScrollPane(projArea));
        formPanel.add(new JLabel("Profile Summary:")); formPanel.add(new JScrollPane(profileArea));
        formPanel.add(new JLabel("Photo:")); formPanel.add(uploadBtn);

        JButton nextBtn = new JButton("Preview Resume");
        nextBtn.setBackground(new Color(0, 153, 76));
        nextBtn.setForeground(Color.WHITE);
        nextBtn.addActionListener(e -> cardLayout.show(mainPanel, "Preview"));

        JButton backBtn = new JButton("Back");
        backBtn.setBackground(new Color(204, 0, 0));
        backBtn.setForeground(Color.WHITE);
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "Login"));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footer.add(backBtn);
        footer.add(nextBtn);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(new JScrollPane(formPanel), BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    // ---------------- Page 5 - Preview ----------------
    private JPanel previewPage() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel heading = new JLabel("Resume Preview", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(new Color(0, 102, 204));

        JTextPane previewPane = new JTextPane();
        previewPane.setContentType("text/html");
        previewPane.setEditable(false);

        JButton downloadBtn = new JButton("Download Resume");
        downloadBtn.setBackground(new Color(0, 153, 76));
        downloadBtn.setForeground(Color.WHITE);

        JButton backBtn = new JButton("Back");
        backBtn.setBackground(new Color(204, 0, 0));
        backBtn.setForeground(Color.WHITE);
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "Details"));

        JPanel footer = new JPanel(new BorderLayout());
        footer.add(backBtn, BorderLayout.WEST);
        footer.add(downloadBtn, BorderLayout.EAST);

        // Refresh preview each time page is shown
        panel.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                String photoHtml = "";
                if (photoPath != null) {
                    photoHtml = "<img src='file:///" + photoPath + "' width='120' height='120' style='float:right; border-radius:10px; margin:10px;'/>";
                }

                String html = "<html><body style='font-family:Arial;'>"
                        + photoHtml
                        + "<h1 style='color:#0066cc;'>" + nameField.getText() + "</h1>"
                        + "<p><b>Email:</b> " + emailField.getText()
                        + " | <b>Phone:</b> " + phoneField.getText() + "</p>"
                        + "<p><b>Address:</b> " + addressField.getText() + "</p><hr>"
                        + "<h2>Profile Summary</h2><p>" + profileArea.getText() + "</p>"
                        + "<h2>Education</h2><p>" + eduArea.getText().replaceAll("\n", "<br>") + "</p>"
                        + "<h2>Work Experience</h2><p>" + expArea.getText().replaceAll("\n", "<br>") + "</p>"
                        + "<h2>Skills</h2><p>" + skillsArea.getText().replaceAll("\n", "<br>") + "</p>"
                        + "<h2>Languages</h2><p>" + langField.getText() + "</p>"
                        + "<h2>Projects</h2><p>" + projArea.getText().replaceAll("\n", "<br>") + "</p>"
                        + "<br><i>Generated using Resume Builder App</i>"
                        + "</body></html>";

                previewPane.setText(html);
            }
        });

        panel.add(heading, BorderLayout.NORTH);
        panel.add(new JScrollPane(previewPane), BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ResumeBuilderApp::new);
    }
}
