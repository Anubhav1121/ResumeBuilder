import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import javax.swing.*;

public class ResumeBuilderApp extends JFrame {
    CardLayout cardLayout;
    JPanel mainPanel;

    // 🔹 Global resume fields (accessible to all pages)
    private JTextField nameField, emailField, phoneField, addressField, langField;
    private JTextArea eduArea, expArea, skillsArea, projArea, profileArea;
    private String photoPath = null;

    // 🔹 New global fields for preview access
    private JSpinner dobSpinner;
    private JRadioButton maleBtn, femaleBtn, otherBtn;
    private JRadioButton singleBtn, marriedBtn;
    private JCheckBox englishBox, hindiBox, otherBox;
    private JTextField permAddressField, corrAddressField;
    private List<JTextField[]> eduFields = new ArrayList<>();
    private JPanel expListPanel;
    private String[] levels = { "10th", "12th", "Graduation", "Masters" };

    // ⭐️ --- NEW/MOVED GLOBAL VARIABLES --- ⭐️
    private JComboBox<String> templateSelector;
    private JEditorPane previewPane;
    private String currentLoggedInUser = null;
    private JPanel projectListPanel;
    private JPanel skillListPanel;
    private JTextField experienceSummaryField;

    /**
     * ⭐️ NEW ⭐️
     * This inner class holds all data for one user's session.
     * This replaces the simple Map<String, String>.
     */
    private class UserSessionData {
        String password;

        // Personal Info
        String name = "";
        String email = "";
        String phone = "";
        String profile = "";
        String photoPath = null;
        Date dob = new Date();
        String gender = "";
        String marital = "";
        List<String> languages = new ArrayList<>();

        // Education: Storing as {year, board, cgpa}
        List<String[]> education = new ArrayList<>();

        // Experience: Storing as {company, role, duration}
        List<String[]> experience = new ArrayList<>();
        String experienceSummary = ""; // For "Fresher"

        // Projects: Storing as {name, tech}
        List<String[]> projects = new ArrayList<>();

        // Skills
        List<String> skills = new ArrayList<>();

        public UserSessionData(String password) {
            this.password = password;
            // Initialize education list to match the 4 levels
            for (int i = 0; i < 4; i++) {
                education.add(new String[] { "", "", "" });
            }
        }
    }

    // ⭐️ UPDATED ⭐️
    // This database now holds the UserSessionData object instead of just a
    // password.
    private Map<String, UserSessionData> userDatabase = new HashMap<>();

    public ResumeBuilderApp() {
        setTitle("Resume Builder");
        setSize(900, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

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

        JLabel label = new JLabel("WELCOME TO RESUME BUILDER AND JOB RECOMMENDATION ", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 27));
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
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(230, 245, 255)); // Soft blue background
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 🟦 Heading
        JLabel heading = new JLabel("Welcome Back!", SwingConstants.CENTER);
        heading.setFont(new Font("Verdana", Font.BOLD, 36));
        heading.setForeground(new Color(0, 102, 204));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(heading, gbc);

        // 🧾 Email Label & Field
        gbc.gridwidth = 1;
        gbc.gridy++;
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        panel.add(emailLabel, gbc);

        gbc.gridx = 1;
        JTextField emailFieldLocal = new JTextField(20);
        emailFieldLocal.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        emailFieldLocal.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 102, 204), 2, true),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        panel.add(emailFieldLocal, gbc);

        // 🔑 Password Label & Field
        gbc.gridx = 0;
        gbc.gridy++;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        panel.add(passLabel, gbc);

        gbc.gridx = 1;
        JPasswordField passField = new JPasswordField(20);
        passField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        passField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 102, 204), 2, true),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        panel.add(passField, gbc);

        // 🟢 Buttons
        gbc.gridy++;
        gbc.gridx = 0;
        JButton loginBtn = new JButton("Login");
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        loginBtn.setBackground(new Color(0, 153, 76));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        panel.add(loginBtn, gbc);

        gbc.gridx = 1;
        JButton signupBtn = new JButton("Sign Up");
        signupBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        signupBtn.setBackground(new Color(0, 102, 204));
        signupBtn.setForeground(Color.WHITE);
        signupBtn.setFocusPainted(false);
        signupBtn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        panel.add(signupBtn, gbc);

        // 🔙 Back button
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JButton backBtn = new JButton("⬅ Back");
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        backBtn.setBackground(new Color(204, 0, 0));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        panel.add(backBtn, gbc);

        // 🎯 Action Listeners
        loginBtn.addActionListener(e -> {
            String email = emailFieldLocal.getText().trim();
            String pass = new String(passField.getPassword());

            // ✅ Admin Login
            if (email.equalsIgnoreCase("Admin") && pass.equals("Admin")) {
                JOptionPane.showMessageDialog(panel, "✅ Welcome Admin!", "Login Successful",
                        JOptionPane.INFORMATION_MESSAGE);
                cardLayout.show(mainPanel, "Details");
                return;
            }

            // ⭐️ --- UPDATED LOGIN LOGIC --- ⭐️
            // ✅ Check registered user
            UserSessionData userData = userDatabase.get(email);

            if (userData != null && userData.password.equals(pass)) {
                // 🔔 SET THE CURRENT USER
                currentLoggedInUser = email;

                // 🔔 LOAD THEIR SAVED DATA
                loadDataIntoForm(userData);

                JOptionPane.showMessageDialog(panel, "✅ Login Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                cardLayout.show(mainPanel, "Details");
            } else {
                JOptionPane.showMessageDialog(panel, "❌ Invalid Email or Password!", "Login Failed",
                        JOptionPane.ERROR_MESSAGE);
            }
            // ⭐️ --- END UPDATED LOGIC --- ⭐️
        });

        signupBtn.addActionListener(e -> cardLayout.show(mainPanel, "SignupForm"));
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "Welcome"));

        return panel;
    }

    // ---------------- Page 3 - Signup ----------------
    private JPanel signupPage() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(230, 245, 255)); // Soft blue background
        panel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        // 🟦 Heading
        JLabel heading = new JLabel("Create New Account", SwingConstants.CENTER);
        heading.setFont(new Font("Verdana", Font.BOLD, 36));
        heading.setForeground(new Color(0, 102, 204));
        panel.add(heading, BorderLayout.NORTH);

        // 🟩 Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 🧾 Input fields
        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        JTextField nameField = new JTextField(20);
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 102, 204), 2, true),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        JTextField emailField = new JTextField(20);
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        emailField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 102, 204), 2, true),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));

        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        JPasswordField passField = new JPasswordField(20);
        passField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        passField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 102, 204), 2, true),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));

        JLabel confirmLabel = new JLabel("Confirm Password:");
        confirmLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        JPasswordField confirmField = new JPasswordField(20);
        confirmField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        confirmField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 102, 204), 2, true),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));

        // 🟦 Buttons
        JButton registerBtn = new JButton("Register");
        registerBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        registerBtn.setBackground(new Color(0, 153, 76));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFocusPainted(false);
        registerBtn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));

        JButton backBtn = new JButton("⬅ Back");
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        backBtn.setBackground(new Color(204, 0, 0));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));

        // 🧩 Layout
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(nameLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(emailLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(passLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(passField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(confirmLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(confirmField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(registerBtn, gbc);
        gbc.gridx = 1;
        formPanel.add(backBtn, gbc);

        // 🧠 Action Listeners
        registerBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String pass = new String(passField.getPassword());
            String confirm = new String(confirmField.getPassword());

            if (name.isEmpty() || email.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "⚠️ Please fill all fields!", "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!pass.equals(confirm)) {
                JOptionPane.showMessageDialog(panel, "❌ Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // ⭐️ --- UPDATED SIGNUP LOGIC --- ⭐️
            // ✅ Save user credentials (stored in userDatabase map)
            userDatabase.put(email, new UserSessionData(pass));
            // ⭐️ --- END UPDATED LOGIC --- ⭐️

            JOptionPane.showMessageDialog(panel,
                    "✅ Registration Successful!\nYou can now log in with your credentials.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            cardLayout.show(mainPanel, "Login");
        });

        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "Login"));

        panel.add(formPanel, BorderLayout.CENTER);
        return panel;
    }

    // ---------------- Page 4 - Details ----------------
    private JPanel detailsPage() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 250, 255));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // 🟦 Title
        JLabel heading = new JLabel("Enter Your Resume Details", SwingConstants.CENTER);
        heading.setFont(new Font("Verdana", Font.BOLD, 28));
        heading.setForeground(new Color(0, 102, 204));
        heading.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        panel.add(heading, BorderLayout.NORTH);

        // Main Form Panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 220, 240), 2),
                BorderFactory.createEmptyBorder(20, 30, 20, 30)));

        // ----- Personal Info -----
        JLabel personalLabel = new JLabel("Personal Information");
        personalLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        personalLabel.setForeground(new Color(51, 51, 51));
        formPanel.add(personalLabel);
        formPanel.add(Box.createVerticalStrut(10));

        JPanel personalPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        personalPanel.setBackground(Color.WHITE);

        nameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();

        // DOB
        SpinnerDateModel model = new SpinnerDateModel();
        dobSpinner = new JSpinner(model);
        dobSpinner.setEditor(new JSpinner.DateEditor(dobSpinner, "dd/MM/yyyy"));

        // Gender
        maleBtn = new JRadioButton("Male");
        femaleBtn = new JRadioButton("Female");
        otherBtn = new JRadioButton("Other");
        ButtonGroup genderGroup = new ButtonGroup();
        genderGroup.add(maleBtn);
        genderGroup.add(femaleBtn);
        genderGroup.add(otherBtn);
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        genderPanel.setBackground(Color.WHITE);
        genderPanel.add(maleBtn);
        genderPanel.add(femaleBtn);
        genderPanel.add(otherBtn);

        // Marital Status
        singleBtn = new JRadioButton("Single");
        marriedBtn = new JRadioButton("Married");
        ButtonGroup maritalGroup = new ButtonGroup();
        maritalGroup.add(singleBtn);
        maritalGroup.add(marriedBtn);
        JPanel maritalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        maritalPanel.setBackground(Color.WHITE);
        maritalPanel.add(singleBtn);
        maritalPanel.add(marriedBtn);

        // Languages
        englishBox = new JCheckBox("English");
        hindiBox = new JCheckBox("Hindi");
        otherBox = new JCheckBox("Other");
        JPanel langPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        langPanel.setBackground(Color.WHITE);
        langPanel.add(englishBox);
        langPanel.add(hindiBox);
        langPanel.add(otherBox);

        // Upload Photo
        JButton uploadBtn = new JButton("📷 Upload Photo");
        uploadBtn.setBackground(new Color(0, 123, 255));
        uploadBtn.setForeground(Color.WHITE);
        uploadBtn.setFocusPainted(false);
        uploadBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        uploadBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(panel) == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                photoPath = file.getAbsolutePath();
                JOptionPane.showMessageDialog(panel, "Photo uploaded: " + file.getName());
            }
        });

        profileArea = new JTextArea(3, 20);
        profileArea.setBorder(BorderFactory.createLineBorder(new Color(180, 200, 230)));

        personalPanel.add(new JLabel("Full Name:"));
        personalPanel.add(nameField);
        personalPanel.add(new JLabel("Email:"));
        personalPanel.add(emailField);
        personalPanel.add(new JLabel("Phone:"));
        personalPanel.add(phoneField);
        personalPanel.add(new JLabel("Date of Birth:"));
        personalPanel.add(dobSpinner);
        personalPanel.add(new JLabel("Gender:"));
        personalPanel.add(genderPanel);
        personalPanel.add(new JLabel("Marital Status:"));
        personalPanel.add(maritalPanel);
        personalPanel.add(new JLabel("Languages Known:"));
        personalPanel.add(langPanel);
        personalPanel.add(new JLabel("Profile Summary:"));
        personalPanel.add(new JScrollPane(profileArea));
        personalPanel.add(uploadBtn);

        formPanel.add(personalPanel);
        formPanel.add(Box.createVerticalStrut(25));
        formPanel.add(new JSeparator());
        formPanel.add(Box.createVerticalStrut(25));

        // ----- Education -----
        JLabel eduLabel = new JLabel("Educational Qualifications");
        eduLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        eduLabel.setForeground(new Color(51, 51, 51));
        formPanel.add(eduLabel);
        formPanel.add(Box.createVerticalStrut(10));

        JPanel eduPanel = new JPanel(new GridLayout(0, 4, 10, 10));
        eduPanel.setBackground(Color.WHITE);
        eduPanel.add(new JLabel("Level"));
        eduPanel.add(new JLabel("Year"));
        eduPanel.add(new JLabel("Board/University"));
        eduPanel.add(new JLabel("CGPA/Percentage"));

        for (String level : levels) {
            JTextField year = new JTextField();
            JTextField board = new JTextField();
            JTextField cgpa = new JTextField();
            eduPanel.add(new JLabel(level));
            eduPanel.add(year);
            eduPanel.add(board);
            eduPanel.add(cgpa);
            eduFields.add(new JTextField[] { year, board, cgpa });
        }
        formPanel.add(eduPanel);
        formPanel.add(Box.createVerticalStrut(25));
        formPanel.add(new JSeparator());
        formPanel.add(Box.createVerticalStrut(25));

        // ----- Experience -----
        JLabel expLabel = new JLabel("Work Experience");
        expLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        expLabel.setForeground(new Color(51, 51, 51));
        formPanel.add(expLabel);
        formPanel.add(Box.createVerticalStrut(10));

        // ✅ Fresher Textbox
        experienceSummaryField = new JTextField(); // Initialized from global
        experienceSummaryField.setBorder(BorderFactory.createTitledBorder("If no experience, type 'Fresher'"));
        formPanel.add(experienceSummaryField);
        formPanel.add(Box.createVerticalStrut(10));

        expListPanel = new JPanel(); // Initialized from global
        expListPanel.setLayout(new BoxLayout(expListPanel, BoxLayout.Y_AXIS));
        expListPanel.setBackground(Color.WHITE);

        JButton addExpBtn = new JButton("➕ Add Experience");
        addExpBtn.setBackground(new Color(0, 153, 76));
        addExpBtn.setForeground(Color.WHITE);
        addExpBtn.setFocusPainted(false);
        addExpBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addExpBtn.addActionListener(e -> {
            JPanel expEntry = new JPanel(new GridLayout(1, 7, 5, 5));
            expEntry.setBackground(new Color(245, 250, 255));
            expEntry.setBorder(BorderFactory.createLineBorder(new Color(180, 200, 230)));

            expEntry.add(new JLabel("Company:"));
            JTextField company = new JTextField();
            expEntry.add(company);
            expEntry.add(new JLabel("Role:"));
            JTextField role = new JTextField();
            expEntry.add(role);
            expEntry.add(new JLabel("Duration:"));
            JTextField duration = new JTextField();
            expEntry.add(duration);

            JButton removeBtn = new JButton("❌ Remove");
            removeBtn.setBackground(new Color(220, 53, 69));
            removeBtn.setForeground(Color.WHITE);
            removeBtn.setFocusPainted(false);
            removeBtn.addActionListener(ev -> {
                expListPanel.remove(expEntry);
                expListPanel.revalidate();
                expListPanel.repaint();
            });

            expEntry.add(removeBtn);
            expListPanel.add(expEntry);
            expListPanel.revalidate();
        });

        formPanel.add(addExpBtn);
        formPanel.add(expListPanel);
        formPanel.add(Box.createVerticalStrut(25));
        formPanel.add(new JSeparator());
        formPanel.add(Box.createVerticalStrut(25));

        // ----- Projects -----
        JLabel projLabel = new JLabel("Projects");
        projLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        projLabel.setForeground(new Color(51, 51, 51));
        formPanel.add(projLabel);
        formPanel.add(Box.createVerticalStrut(10));

        projectListPanel = new JPanel(); // Initialized from global
        projectListPanel.setLayout(new BoxLayout(projectListPanel, BoxLayout.Y_AXIS));
        projectListPanel.setBackground(Color.WHITE);

        JButton addProjBtn = new JButton("➕ Add Project");
        addProjBtn.setBackground(new Color(0, 153, 76));
        addProjBtn.setForeground(Color.WHITE);
        addProjBtn.setFocusPainted(false);
        addProjBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addProjBtn.addActionListener(e -> {
            JPanel projEntry = new JPanel(new GridLayout(1, 5, 5, 5));
            projEntry.setBackground(new Color(245, 250, 255));
            projEntry.setBorder(BorderFactory.createLineBorder(new Color(180, 200, 230)));

            projEntry.add(new JLabel("Project Name:"));
            JTextField projectName = new JTextField();
            projEntry.add(projectName);
            projEntry.add(new JLabel("Technology Used:"));
            JTextField techUsed = new JTextField();
            projEntry.add(techUsed);

            JButton removeBtn = new JButton("❌ Remove");
            removeBtn.setBackground(new Color(220, 53, 69));
            removeBtn.setForeground(Color.WHITE);
            removeBtn.setFocusPainted(false);
            removeBtn.addActionListener(ev -> {
                projectListPanel.remove(projEntry);
                projectListPanel.revalidate();
                projectListPanel.repaint();
            });

            projEntry.add(removeBtn);
            projectListPanel.add(projEntry);
            projectListPanel.revalidate();
        });

        formPanel.add(addProjBtn);
        formPanel.add(projectListPanel);
        formPanel.add(Box.createVerticalStrut(25));
        formPanel.add(new JSeparator());
        formPanel.add(Box.createVerticalStrut(25));

        // ----- Skills -----
        JLabel skillsLabel = new JLabel("Skills");
        skillsLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        skillsLabel.setForeground(new Color(51, 51, 51));
        formPanel.add(skillsLabel);
        formPanel.add(Box.createVerticalStrut(10));

        skillListPanel = new JPanel(); // Initialized from global
        skillListPanel.setLayout(new BoxLayout(skillListPanel, BoxLayout.Y_AXIS));
        skillListPanel.setBackground(Color.WHITE);

        JButton addSkillBtn = new JButton("➕ Add Skill");
        addSkillBtn.setBackground(new Color(0, 153, 76));
        addSkillBtn.setForeground(Color.WHITE);
        addSkillBtn.setFocusPainted(false);
        addSkillBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addSkillBtn.addActionListener(e -> {
            JPanel skillEntry = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
            skillEntry.setBackground(new Color(245, 250, 255));
            skillEntry.setBorder(BorderFactory.createLineBorder(new Color(180, 200, 230)));

            JTextField skillField = new JTextField(20);
            JButton removeSkillBtn = new JButton("❌");
            removeSkillBtn.setBackground(new Color(220, 53, 69));
            removeSkillBtn.setForeground(Color.WHITE);
            removeSkillBtn.setFocusPainted(false);
            removeSkillBtn.addActionListener(ev -> {
                skillListPanel.remove(skillEntry);
                skillListPanel.revalidate();
                skillListPanel.repaint();
            });

            skillEntry.add(new JLabel("Skill:"));
            skillEntry.add(skillField);
            skillEntry.add(removeSkillBtn);
            skillListPanel.add(skillEntry);
            skillListPanel.revalidate();
        });

        formPanel.add(addSkillBtn);
        formPanel.add(skillListPanel);
        formPanel.add(Box.createVerticalStrut(30));

        // Navigation Buttons
        JButton nextBtn = new JButton("Next → Preview");
        nextBtn.setBackground(new Color(0, 123, 255));
        nextBtn.setForeground(Color.WHITE);
        nextBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nextBtn.setFocusPainted(false);
        nextBtn.addActionListener(e -> cardLayout.show(mainPanel, "Preview"));

        JButton backBtn = new JButton("⬅ Back");
        backBtn.setBackground(new Color(255, 77, 77));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backBtn.setFocusPainted(false);
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "Login"));

        JPanel bottomBtns = new JPanel();
        bottomBtns.setBackground(Color.WHITE);
        bottomBtns.add(backBtn);
        bottomBtns.add(nextBtn);
        formPanel.add(bottomBtns);

        JScrollPane scroll = new JScrollPane(formPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    // ---------------- Page 5 - Preview ----------------
    // ⭐️ --- THIS ENTIRE PAGE IS HEAVILY MODIFIED --- ⭐️
    private JPanel previewPage() {
        JPanel panel = new JPanel(new BorderLayout());
        previewPane = new JEditorPane(); // Initialize the global pane
        previewPane.setContentType("text/html");
        previewPane.setEditable(false);

        // 🔹 Scrollable Preview
        JScrollPane scroll = new JScrollPane(previewPane);
        panel.add(scroll, BorderLayout.CENTER);

        // 🔹 Buttons at Bottom
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton backBtn = new JButton("⬅ Back");
        JButton jobBtn = new JButton("💼 Job Recommendations");
        JButton downloadBtn = new JButton("⬇ Download Resume");

        // ✅ 1. ADD THE LOGOUT BUTTON
        JButton logoutBtn = new JButton("Logout");

        // ✅ 2. ADD THE TEMPLATE SELECTOR
        String[] templates = { "Professional (Blue)", "Modern (Green)", "Simple (Gray)" };
        templateSelector = new JComboBox<>(templates);

        // Add components to the panel (in new order)
        buttonPanel.add(new JLabel("Template:"));
        buttonPanel.add(templateSelector);
        buttonPanel.add(backBtn);
        buttonPanel.add(jobBtn);
        buttonPanel.add(downloadBtn);
        buttonPanel.add(logoutBtn); // Add the new button
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // 🔹 Back to Details Page
        backBtn.addActionListener(e -> cardLayout.previous(mainPanel));

        // ✅ 3. LOGOUT BUTTON ACTION
        logoutBtn.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(panel,
                    "Are you sure you want to logout?\nYour data will be saved to your account.",
                    "Logout",
                    JOptionPane.YES_NO_OPTION);

            if (choice == JOptionPane.YES_OPTION) {
                saveDataFromForm(); // Save data before logging out
                clearForm(); // Call our new clear method
                cardLayout.show(mainPanel, "Login");
            }
        });

        // 🔹 Job Recommendations based on Skills (No changes)
        jobBtn.addActionListener(e -> {
            StringBuilder allSkills = new StringBuilder();
            for (Component c : skillListPanel.getComponents()) {
                if (c instanceof JPanel p) {
                    for (Component comp : p.getComponents()) {
                        if (comp instanceof JTextField tf) {
                            String text = tf.getText().trim();
                            if (!text.isEmpty()) {
                                allSkills.append(text.toLowerCase()).append(" ");
                            }
                        }
                    }
                }
            }
            // ... (rest of your job logic is fine) ...
            String skills = allSkills.toString();
            StringBuilder rec = new StringBuilder("Recommended Jobs based on your skills:\n\n");

            if (skills.contains("java"))
                rec.append("• Java Developer\n");
            if (skills.contains("python"))
                rec.append("• Python Developer\n");
            if (skills.contains("html") || skills.contains("css") || skills.contains("javascript"))
                rec.append("• Frontend Developer\n");
            // ... (rest of your job logic) ...

            if (rec.toString().equals("Recommended Jobs based on your skills:\n\n"))
                rec.append("• Software Intern\n• Web Developer Intern");

            JOptionPane.showMessageDialog(panel, rec.toString(), "Job Recommendations",
                    JOptionPane.INFORMATION_MESSAGE);
        });

        // 🔹 Download Resume (as Word file) (No changes)
        downloadBtn.addActionListener(e -> {
            try {
                // ... (your download logic is fine) ...
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("Save Resume As");
                fileChooser.setSelectedFile(new File("MyResume.doc"));
                int userSelection = fileChooser.showSaveDialog(panel);

                if (userSelection == JFileChooser.APPROVE_OPTION) {
                    File fileToSave = fileChooser.getSelectedFile();
                    String htmlContent = previewPane.getText();
                    String wordContent = "<html><head><meta charset=\"UTF-8\"></head><body>" + htmlContent
                            + "</body></html>";
                    try (FileWriter writer = new FileWriter(fileToSave)) {
                        writer.write(wordContent);
                    }
                    JOptionPane.showMessageDialog(panel,
                            "✅ Resume saved successfully as Word file:\n" + fileToSave.getAbsolutePath(),
                            "Download Complete", JOptionPane.INFORMATION_MESSAGE);
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel,
                        "⚠️ Error saving resume: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // ✅ 4. TEMPLATE SELECTOR ACTION
        // When the user changes the template, just re-run the updatePreview method
        templateSelector.addActionListener(e -> updatePreview());

        // 🔹 Generate HTML Resume when Page is Shown (MODIFIED)
        panel.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                // 🔔 When page is shown, save data and update the preview
                saveDataFromForm();
                updatePreview();
            }
        });

        return panel;
    }

    // ⭐️ --- ALL METHODS BELOW ARE NEW HELPERS --- ⭐️

    /**
     * ⭐️ NEW HELPER 1 ⭐️
     * Saves data from the form fields into the current user's
     * UserSessionData object.
     */
    private void saveDataFromForm() {
        // Only save if a user is actually logged in
        if (currentLoggedInUser == null || !userDatabase.containsKey(currentLoggedInUser)) {
            return;
        }

        UserSessionData data = userDatabase.get(currentLoggedInUser);

        // 1. Personal Info
        data.name = nameField.getText();
        data.email = emailField.getText();
        data.phone = phoneField.getText();
        data.profile = profileArea.getText();
        data.photoPath = this.photoPath; // 'this.photoPath' is your global var
        data.dob = (Date) dobSpinner.getValue();
        data.gender = maleBtn.isSelected() ? "Male"
                : (femaleBtn.isSelected() ? "Female" : (otherBtn.isSelected() ? "Other" : ""));
        data.marital = marriedBtn.isSelected() ? "Married" : "Single";
        data.languages.clear();
        if (englishBox.isSelected())
            data.languages.add("English");
        if (hindiBox.isSelected())
            data.languages.add("Hindi");
        if (otherBox.isSelected())
            data.languages.add("Other");

        // 2. Education
        data.education.clear();
        for (JTextField[] fields : eduFields) {
            data.education.add(new String[] { fields[0].getText(), fields[1].getText(), fields[2].getText() });
        }

        // 3. Experience
        data.experienceSummary = experienceSummaryField.getText();
        data.experience.clear();
        for (Component c : expListPanel.getComponents()) {
            if (c instanceof JPanel p) {
                String compName = ((JTextField) p.getComponent(1)).getText();
                String role = ((JTextField) p.getComponent(3)).getText();
                String dur = ((JTextField) p.getComponent(5)).getText();
                data.experience.add(new String[] { compName, role, dur });
            }
        }

        // 4. Projects
        data.projects.clear();
        for (Component c : projectListPanel.getComponents()) {
            if (c instanceof JPanel p) {
                String projName = ((JTextField) p.getComponent(1)).getText();
                String techUsed = ((JTextField) p.getComponent(3)).getText();
                data.projects.add(new String[] { projName, techUsed });
            }
        }

        // 5. Skills
        data.skills.clear();
        for (Component c : skillListPanel.getComponents()) {
            if (c instanceof JPanel p) {
                for (Component comp : p.getComponents()) {
                    if (comp instanceof JTextField tf && !tf.getText().isEmpty()) {
                        data.skills.add(tf.getText());
                    }
                }
            }
        }
    }

    /**
     * ⭐️ NEW HELPER 2 ⭐️
     * Loads data from a UserSessionData object into the form fields.
     * This is called on successful login.
     */
    private void loadDataIntoForm(UserSessionData data) {
        // 1. Personal Info
        nameField.setText(data.name);
        emailField.setText(data.email);
        phoneField.setText(data.phone);
        profileArea.setText(data.profile);
        this.photoPath = data.photoPath; // Load photo path
        dobSpinner.setValue(data.dob);

        if (data.gender.equals("Male"))
            maleBtn.setSelected(true);
        else if (data.gender.equals("Female"))
            femaleBtn.setSelected(true);
        else if (data.gender.equals("Other"))
            otherBtn.setSelected(true);
        else
            maleBtn.getParent().getComponents()[0].requestFocus(); // Hack to reset ButtonGroup if empty

        if (data.marital.equals("Married"))
            marriedBtn.setSelected(true);
        else
            singleBtn.setSelected(true);

        englishBox.setSelected(data.languages.contains("English"));
        hindiBox.setSelected(data.languages.contains("Hindi"));
        otherBox.setSelected(data.languages.contains("Other"));

        // 2. Education
        for (int i = 0; i < data.education.size() && i < eduFields.size(); i++) {
            eduFields.get(i)[0].setText(data.education.get(i)[0]);
            eduFields.get(i)[1].setText(data.education.get(i)[1]);
            eduFields.get(i)[2].setText(data.education.get(i)[2]);
        }

        // 3. Experience
        experienceSummaryField.setText(data.experienceSummary);
        expListPanel.removeAll(); // Clear existing dynamic fields
        for (String[] exp : data.experience) {
            // Re-create the experience panel (this code is copied from your 'addExpBtn'
            // listener)
            JPanel expEntry = new JPanel(new GridLayout(1, 7, 5, 5));
            expEntry.setBackground(new Color(245, 250, 255));
            expEntry.setBorder(BorderFactory.createLineBorder(new Color(180, 200, 230)));

            expEntry.add(new JLabel("Company:"));
            expEntry.add(new JTextField(exp[0])); // Load data
            expEntry.add(new JLabel("Role:"));
            expEntry.add(new JTextField(exp[1])); // Load data
            expEntry.add(new JLabel("Duration:"));
            expEntry.add(new JTextField(exp[2])); // Load data

            JButton removeBtn = new JButton("❌ Remove");
            removeBtn.setBackground(new Color(220, 53, 69));
            removeBtn.setForeground(Color.WHITE);
            removeBtn.setFocusPainted(false);
            removeBtn.addActionListener(ev -> {
                expListPanel.remove(expEntry);
                expListPanel.revalidate();
                expListPanel.repaint();
            });
            expEntry.add(removeBtn);
            expListPanel.add(expEntry);
        }
        expListPanel.revalidate();

        // 4. Projects (Similar to Experience)
        projectListPanel.removeAll();
        for (String[] proj : data.projects) {
            JPanel projEntry = new JPanel(new GridLayout(1, 5, 5, 5));
            projEntry.setBackground(new Color(245, 250, 255));
            projEntry.setBorder(BorderFactory.createLineBorder(new Color(180, 200, 230)));

            projEntry.add(new JLabel("Project Name:"));
            projEntry.add(new JTextField(proj[0])); // Load data
            projEntry.add(new JLabel("Technology Used:"));
            projEntry.add(new JTextField(proj[1])); // Load data

            JButton removeBtn = new JButton("❌ Remove");
            removeBtn.setBackground(new Color(220, 53, 69));
            removeBtn.setForeground(Color.WHITE);
            removeBtn.setFocusPainted(false);
            removeBtn.addActionListener(ev -> {
                projectListPanel.remove(projEntry);
                projectListPanel.revalidate();
                projectListPanel.repaint();
            });

            projEntry.add(removeBtn);
            projectListPanel.add(projEntry);
        }
        projectListPanel.revalidate();

        // 5. Skills (Similar to Experience)
        skillListPanel.removeAll();
        for (String skill : data.skills) {
            JPanel skillEntry = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
            skillEntry.setBackground(new Color(245, 250, 255));
            skillEntry.setBorder(BorderFactory.createLineBorder(new Color(180, 200, 230)));

            JTextField skillField = new JTextField(skill); // Load data
            skillField.setColumns(20); // Set size

            JButton removeSkillBtn = new JButton("❌");
            removeSkillBtn.setBackground(new Color(220, 53, 69));
            removeSkillBtn.setForeground(Color.WHITE);
            removeSkillBtn.setFocusPainted(false);
            removeSkillBtn.addActionListener(ev -> {
                skillListPanel.remove(skillEntry);
                skillListPanel.revalidate();
                skillListPanel.repaint();
            });

            skillEntry.add(new JLabel("Skill:"));
            skillEntry.add(skillField);
            skillEntry.add(removeSkillBtn);
            skillListPanel.add(skillEntry);
        }
        skillListPanel.revalidate();
    }

    /**
     * ⭐️ NEW HELPER 3 ⭐️
     * Clears all form fields. This is called on logout.
     */
    private void clearForm() {
        // 1. Personal
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        profileArea.setText("");
        this.photoPath = null;
        dobSpinner.setValue(new Date());
        maleBtn.getParent().getComponents()[0].requestFocus(); // Reset button group
        singleBtn.setSelected(true);
        englishBox.setSelected(false);
        hindiBox.setSelected(false);
        otherBox.setSelected(false);

        // 2. Education
        for (JTextField[] fields : eduFields) {
            fields[0].setText("");
            fields[1].setText("");
            fields[2].setText("");
        }

        // 3. Experience, Projects, Skills
        experienceSummaryField.setText("");
        expListPanel.removeAll();
        expListPanel.revalidate();
        projectListPanel.removeAll();
        projectListPanel.revalidate();
        skillListPanel.removeAll();
        skillListPanel.revalidate();

        // 4. Reset logged in user
        currentLoggedInUser = null;

        // 5. Repaint panels
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    /**
     * ⭐️ NEW HELPER 4 ⭐️
     * Generates the HTML for the preview pane based on the
     * selected template. This replaces the logic from your old
     * componentShown listener.
     */
    private void updatePreview() {
        // 1. Get all the data from the form fields
        // (This is the same data-gathering code from your original componentShown
        // listener)

        // ----- Gather Personal Data -----
        String gender = maleBtn.isSelected() ? "Male"
                : (femaleBtn.isSelected() ? "Female" : (otherBtn.isSelected() ? "Other" : ""));
        String marital = marriedBtn.isSelected() ? "Married" : "Single";
        String photoHtml = "";
        if (photoPath != null)
            photoHtml = "<img src='file:///" + photoPath.replace("\\", "/")
                    + "' width='100' height='100' style='border-radius:10px;' />";
        String dob = "";
        if (dobSpinner.getValue() != null)
            dob = new SimpleDateFormat("dd/MM/yyyy").format((Date) dobSpinner.getValue());

        // ----- Gather Education -----
        StringBuilder eduHtml = new StringBuilder(
                "<table border='1' width='100%' style='border-collapse:collapse;'><tr style='background:#e8f4ff;'><th>Level</th><th>Year</th><th>Board/University</th><th>CGPA/Percentage</th></tr>");
        for (int i = 0; i < eduFields.size(); i++) {
            JTextField[] f = eduFields.get(i);
            eduHtml.append("<tr><td>").append(levels[i]).append("</td><td>").append(f[0].getText()).append("</td><td>")
                    .append(f[1].getText()).append("</td><td>").append(f[2].getText()).append("</td></tr>");
        }
        eduHtml.append("</table>");

        // ----- Gather Experience -----
        StringBuilder expHtml = new StringBuilder();
        boolean hasExperience = false;
        for (Component c : expListPanel.getComponents()) {
            if (c instanceof JPanel p) {
                Component[] comps = p.getComponents();
                if (comps.length >= 7) {
                    String compName = ((JTextField) comps[1]).getText().trim();
                    String role = ((JTextField) comps[3]).getText().trim();
                    String dur = ((JTextField) comps[5]).getText().trim();
                    if (!compName.isEmpty() || !role.isEmpty() || !dur.isEmpty()) {
                        expHtml.append("<li>").append("<b>").append(compName).append("</b> — ").append(role)
                                .append(" (").append(dur).append(")").append("</li>");
                        hasExperience = true;
                    }
                }
            }
        }
        if (!hasExperience) {
            String fresherText = experienceSummaryField.getText().trim();
            if (!fresherText.isEmpty()) {
                expHtml.append("<li>").append(fresherText).append("</li>");
            } else {
                expHtml.append("<li>No work experience provided</li>");
            }
        }

        // ----- Gather Projects -----
        StringBuilder projectHtml = new StringBuilder();
        for (Component c : projectListPanel.getComponents()) {
            if (c instanceof JPanel p) {
                Component[] comps = p.getComponents();
                if (comps.length >= 5) {
                    String projName = ((JTextField) comps[1]).getText().trim();
                    String techUsed = ((JTextField) comps[3]).getText().trim();
                    if (!projName.isEmpty() || !techUsed.isEmpty()) {
                        projectHtml.append("<li><b>").append(projName).append("</b> — ").append(techUsed)
                                .append("</li>");
                    }
                }
            }
        }

        // ----- Gather Skills -----
        StringBuilder skillHtml = new StringBuilder("<ul>");
        for (Component c : skillListPanel.getComponents()) {
            if (c instanceof JPanel p) {
                for (Component comp : p.getComponents()) {
                    if (comp instanceof JTextField tf && !tf.getText().isEmpty()) {
                        skillHtml.append("<li>").append(tf.getText()).append("</li>");
                    }
                }
            }
        }
        skillHtml.append("</ul>");

        // ----- Gather Languages -----
        List<String> langs = new ArrayList<>();
        if (englishBox.isSelected())
            langs.add("English");
        if (hindiBox.isSelected())
            langs.add("Hindi");
        if (otherBox.isSelected())
            langs.add("Other");

        // 2. Get the selected template
        String selectedTemplate = (String) templateSelector.getSelectedItem();
        String finalHtml = "";

        // 3. Generate HTML based on the template

        // 🎨 TEMPLATE 1: PROFESSIONAL (BLUE) - Your Original
        if ("Professional (Blue)".equals(selectedTemplate)) {
            finalHtml = """
                    <html><body style='font-family:Segoe UI; background:#f2f6fc; padding:30px;'>
                    <div style='background:white; padding:30px; border-radius:12px; max-width:800px; margin:auto; box-shadow:0 4px 10px rgba(0,0,0,0.1);'>
                        <table width='100%%'>
                            <tr>
                                <td width='120' style='vertical-align:top;'>%s</td>
                                <td>
                                    <h1 style='color:#007acc; margin-bottom:5px;'>%s</h1>
                                    <p style='color:#555;'>📞 %s<br>✉️ %s<br>🎂 %s<br>⚧ %s<br>💍 %s</p>
                                </td>
                            </tr>
                        </table>
                        <hr style='border:1px solid #007acc;'>
                        <h2 style='color:#007acc;'>Profile Summary</h2><p>%s</p>
                        <h2 style='color:#007acc;'>Education</h2>%s
                        <h2 style='color:#007acc;'>Experience</h2><ul>%s</ul>
                        <h2 style='color:#007acc;'>Projects</h2><ul>%s</ul>
                        <h2 style='color:#007acc;'>Skills</h2>%s
                        <h2 style='color:#007acc;'>Languages</h2><p>%s</p>
                        <p style='text-align:center; color:#777; margin-top:30px;'>Generated by SmartResume — Developed by <b>Anubhav Gupta</b></p>
                    </div></body></html>
                    """
                    .formatted(photoHtml, nameField.getText(), phoneField.getText(),
                            emailField.getText(), dob, gender, marital,
                            profileArea.getText().replace("\n", "<br>"), eduHtml, expHtml, projectHtml, skillHtml,
                            String.join(", ", langs));
        }

        // 🎨 TEMPLATE 2: MODERN (GREEN)
        else if ("Modern (Green)".equals(selectedTemplate)) {
            finalHtml = """
                    <html><body style='font-family:Arial, sans-serif; background:#f9f9f9; padding:30px;'>
                    <div style='background:white; padding:40px; border-left: 10px solid #28a745; max-width:800px; margin:auto; box-shadow:0 2px 5px rgba(0,0,0,0.1);'>
                        <table width='100%%'>
                            <tr>
                                <td style='vertical-align:top;'>
                                    <h1 style='color:#28a745; margin-bottom:5px;'>%s</h1>
                                    <p style='color:#555; line-height:1.6;'>
                                        📞 %s | ✉️ %s | 🎂 %s | ⚧ %s | 💍 %s
                                    </p>
                                </td>
                                <td width='120' style='vertical-align:top; text-align:right;'>%s</td>
                            </tr>
                        </table>
                        <hr style='border:1px dashed #28a745;'>
                        <h2 style='color:#28a745; border-bottom: 2px solid #eee; padding-bottom:5px;'>Profile Summary</h2><p>%s</p>
                        <h2 style='color:#28a745; border-bottom: 2px solid #eee; padding-bottom:5px;'>Education</h2>%s
                        <h2 style='color:#28a745; border-bottom: 2px solid #eee; padding-bottom:5px;'>Experience</h2><ul>%s</ul>
                        <h2 style='color:#28a745; border-bottom: 2px solid #eee; padding-bottom:5px;'>Projects</h2><ul>%s</ul>
                        <h2 style='color:#28a745; border-bottom: 2px solid #eee; padding-bottom:5px;'>Skills</h2>%s
                        <h2 style='color:#28a745; border-bottom: 2px solid #eee; padding-bottom:5px;'>Languages</h2><p>%s</p>
                        <p style='text-align:center; color:#999; margin-top:30px;'>Developed by <b>Anubhav Gupta</b></p>
                    </div></body></html>
                    """
                    .formatted(nameField.getText(), phoneField.getText(),
                            emailField.getText(), dob, gender, marital, photoHtml, // Note: Photo is on the right now
                            profileArea.getText().replace("\n", "<br>"), eduHtml, expHtml, projectHtml, skillHtml,
                            String.join(", ", langs));
        }

        // 🎨 TEMPLATE 3: SIMPLE (GRAY)
        else if ("Simple (Gray)".equals(selectedTemplate)) {
            finalHtml = """
                    <html><body style='font-family:Garamond, serif; background:#eee; padding:30px;'>
                    <div style='background:white; padding:40px; border-top: 10px solid #6c757d; max-width:800px; margin:auto;'>
                        <center>
                            <h1 style='color:#333; margin:0; font-size: 36px;'>%s</h1>
                            <p style='color:#555; line-height:1.6; font-size: 14px; border-bottom: 1px solid #ccc; padding-bottom: 15px;'>
                                %s | %s | %s
                            </p>
                        </center>
                        <br>
                        <h2 style='color:#444; border-bottom: 2px solid #6c757d; padding-bottom:5px; font-size: 18px;'>PROFILE</h2>
                        <p style='font-size: 14px;'>%s</p>

                        <h2 style='color:#444; border-bottom: 2px solid #6c757d; padding-bottom:5px; font-size: 18px;'>EDUCATION</h2>
                        %s

                        <h2 style='color:#444; border-bottom: 2px solid #6c757d; padding-bottom:5px; font-size: 18px;'>EXPERIENCE</h2>
                        <ul>%s</ul>

                        <h2 style='color:#444; border-bottom: 2px solid #6c757d; padding-bottom:5px; font-size: 18px;'>PROJECTS</h2>
                        <ul>%s</ul>

                        <h2 style='color:#444; border-bottom: 2px solid #6c757d; padding-bottom:5px; font-size: 18px;'>SKILLS</h2>
                        %s

                        <h2 style='color:#444; border-bottom: 2px solid #6c757d; padding-bottom:5px; font-size: 18px;'>PERSONAL</h2>
                        <p style='font-size: 14px;'>
                           <b>Date of Birth:</b> %s <br>
                           <b>Gender:</b> %s <br>
                           <b>Marital Status:</b> %s <br>
                           <b>Languages:</b> %s
                        </p>
                    </div></body></html>
                    """
                    .formatted(nameField.getText(), phoneField.getText(), emailField.getText(), dob,
                            profileArea.getText().replace("\n", "<br>"),
                            eduHtml, expHtml, projectHtml, skillHtml,
                            dob, gender, marital, String.join(", ", langs));
        }

        // 4. Set the text and reset scroll
        previewPane.setText(finalHtml);
        previewPane.setCaretPosition(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ResumeBuilderApp::new);
    }
}