import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class StockTradingPlatform extends JFrame {

    private static final String FILE = "stocktrading.dat";

    private static HashMap<String, User> users = new HashMap<>();
    private static User currentUser;

    private final Color dark = new Color(15, 25, 45);
    private final Color blue = new Color(35, 110, 220);
    private final Color light = new Color(240, 244, 250);
    private final Color green = new Color(20, 150, 100);
    private final Color red = new Color(210, 65, 65);

    private final String[] symbols = {
        "TCS", "INFY", "RELIANCE",
        "HDFCBANK", "WIPRO", "TATAMOTORS"
    };

    private final String[] names = {
        "Tata Consultancy Services",
        "Infosys",
        "Reliance Industries",
        "HDFC Bank",
        "Wipro",
        "Tata Motors"
    };

    private final double[] prices = {
        3850, 1750, 2450, 1680, 520, 950
    };

    private DefaultTableModel marketModel;
    private DefaultTableModel portfolioModel;
    private DefaultTableModel transactionModel;

    private JLabel balanceLabel;
    private JLabel portfolioLabel;
    private JLabel profitLabel;
    private JLabel welcomeLabel;

    public StockTradingPlatform() {
        loadData();
        showLoginScreen();
    }

    static class User implements Serializable {
        private static final long serialVersionUID = 1L;

        String username;
        String passwordHash;
        double balance = 100000;

        HashMap<String, Holding> holdings = new HashMap<>();
        ArrayList<Transaction> transactions = new ArrayList<>();

        User(String username, String passwordHash) {
            this.username = username;
            this.passwordHash = passwordHash;
        }
    }

    static class Holding implements Serializable {
        private static final long serialVersionUID = 1L;

        int quantity;
        double averagePrice;

        Holding(int quantity, double averagePrice) {
            this.quantity = quantity;
            this.averagePrice = averagePrice;
        }
    }

    static class Transaction implements Serializable {
        private static final long serialVersionUID = 1L;

        String type;
        String symbol;
        int quantity;
        double price;
        double total;
        String date;

        Transaction(String type, String symbol, int quantity, double price) {
            this.type = type;
            this.symbol = symbol;
            this.quantity = quantity;
            this.price = price;
            this.total = quantity * price;
            this.date = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")
            );
        }
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes("UTF-8"));

            StringBuilder result = new StringBuilder();

            for (byte b : bytes) {
                result.append(String.format("%02x", b));
            }

            return result.toString();

        } catch (Exception e) {
            return "";
        }
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(blue);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void showLoginScreen() {

        getContentPane().removeAll();

        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(dark);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(35, 40, 35, 40));
        card.setPreferredSize(new Dimension(420, 430));

        JLabel title = new JLabel("STOCKTRADING");
        title.setFont(new Font("Arial", Font.BOLD, 32));
        title.setForeground(blue);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("SMART STOCK TRADING PLATFORM");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 11));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        usernameField.setMaximumSize(new Dimension(330, 40));
        passwordField.setMaximumSize(new Dimension(330, 40));

        usernameField.setBorder(
            BorderFactory.createTitledBorder("Username")
        );

        passwordField.setBorder(
            BorderFactory.createTitledBorder("Password")
        );

        JButton loginButton = createButton("LOGIN");
        JButton registerButton = createButton("REGISTER");

        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(35));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(18));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(25));
        card.add(loginButton);
        card.add(Box.createVerticalStrut(12));
        card.add(registerButton);

        background.add(card);

        setContentPane(background);

        loginButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Please enter username and password.");
                return;
            }

            User user = users.get(username);

            if (user != null &&
                user.passwordHash.equals(hashPassword(password))) {

                currentUser = user;
                showDashboard();

            } else {
                JOptionPane.showMessageDialog(this,
                    "Invalid username or password!");
            }
        });

        registerButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Enter username and password to register.");
                return;
            }

            if (password.length() < 4) {
                JOptionPane.showMessageDialog(this,
                    "Password must contain at least 4 characters.");
                return;
            }

            if (users.containsKey(username)) {
                JOptionPane.showMessageDialog(this,
                    "Username already exists!");
                return;
            }

            users.put(username,
                new User(username, hashPassword(password)));

            saveData();

            JOptionPane.showMessageDialog(this,
                "Registration successful! Please login.");

            passwordField.setText("");
        });

        setTitle("StockTrading | Login");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);

        revalidate();
        repaint();
    }

    private void showDashboard() {

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(light);
        main.setBorder(BorderFactory.createEmptyBorder(15, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(dark);
        header.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel logo = new JLabel("STOCKTRADING");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial", Font.BOLD, 25));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setOpaque(false);

        welcomeLabel = new JLabel("Welcome, " + currentUser.username);
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JButton logoutButton = createButton("LOGOUT");
        logoutButton.addActionListener(e -> logout());

        right.add(welcomeLabel);
        right.add(logoutButton);

        header.add(logo, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        main.add(header, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 3, 15, 15));
        cards.setBackground(light);

        balanceLabel = new JLabel();
        portfolioLabel = new JLabel();
        profitLabel = new JLabel();

        cards.add(createCard("AVAILABLE BALANCE", balanceLabel));
        cards.add(createCard("PORTFOLIO VALUE", portfolioLabel));
        cards.add(createCard("PROFIT / LOSS", profitLabel));

        JTabbedPane tabs = new JTabbedPane();

        marketModel = createModel(
            "SYMBOL", "COMPANY", "PRICE (₹)"
        );

        portfolioModel = createModel(
            "SYMBOL", "QUANTITY", "AVERAGE PRICE",
            "CURRENT PRICE", "VALUE"
        );

        transactionModel = createModel(
            "TYPE", "SYMBOL", "QUANTITY",
            "PRICE", "TOTAL", "DATE"
        );

        tabs.addTab("Stock Market Watch",
            createTablePanel(marketModel));

        tabs.addTab("My Portfolio",
            createTablePanel(portfolioModel));

        tabs.addTab("Transaction History",
            createTablePanel(transactionModel));

        JPanel center = new JPanel(new BorderLayout(10, 15));
        center.setBackground(light);
        center.add(cards, BorderLayout.NORTH);
        center.add(tabs, BorderLayout.CENTER);

        main.add(center, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        actions.setBackground(light);

        JButton buyButton = createButton("BUY STOCK");
        JButton sellButton = createButton("SELL STOCK");
        JButton refreshButton = createButton("REFRESH");

        buyButton.setBackground(green);
        sellButton.setBackground(red);

        buyButton.addActionListener(e -> buyStock());
        sellButton.addActionListener(e -> sellStock());
        refreshButton.addActionListener(e -> refreshTables());

        actions.add(buyButton);
        actions.add(sellButton);
        actions.add(refreshButton);

        main.add(actions, BorderLayout.SOUTH);

        setContentPane(main);
        setTitle("StockTrading | Trading Dashboard");

        refreshTables();

        revalidate();
        repaint();
    }

    private JPanel createCard(String heading, JLabel valueLabel) {

        JPanel card = new JPanel(new GridLayout(2, 1, 5, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 235)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel title = new JLabel(heading);
        title.setFont(new Font("Arial", Font.BOLD, 12));
        title.setForeground(Color.GRAY);

        valueLabel.setFont(new Font("Arial", Font.BOLD, 23));
        valueLabel.setForeground(dark);

        card.add(title);
        card.add(valueLabel);

        return card;
    }

    private DefaultTableModel createModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel createTablePanel(DefaultTableModel model) {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    private void buyStock() {

        String symbol = chooseStock();

        if (symbol == null) {
            return;
        }

        String input = JOptionPane.showInputDialog(this,
            "Enter quantity to buy:");

        if (input == null) {
            return;
        }

        try {
            int quantity = Integer.parseInt(input);

            if (quantity <= 0) {
                throw new NumberFormatException();
            }

            int index = getStockIndex(symbol);
            double price = prices[index];
            double total = price * quantity;

            if (total > currentUser.balance) {
                JOptionPane.showMessageDialog(this,
                    "Insufficient balance!");
                return;
            }

            Holding holding = currentUser.holdings.get(symbol);

            if (holding == null) {
                currentUser.holdings.put(
                    symbol, new Holding(quantity, price)
                );
            } else {
                int newQuantity = holding.quantity + quantity;

                holding.averagePrice =
                    ((holding.averagePrice * holding.quantity)
                    + (price * quantity)) / newQuantity;

                holding.quantity = newQuantity;
            }

            currentUser.balance -= total;

            currentUser.transactions.add(
                new Transaction("BUY", symbol, quantity, price)
            );

            saveData();
            refreshTables();

            JOptionPane.showMessageDialog(this,
                "Stock purchased successfully!");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Enter a valid positive quantity.");
        }
    }

    private void sellStock() {

        if (currentUser.holdings.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Your portfolio is empty!");
            return;
        }

        String[] available = currentUser.holdings.keySet()
            .toArray(new String[0]);

        String symbol = (String) JOptionPane.showInputDialog(
            this,
            "Select stock to sell:",
            "Sell Stock",
            JOptionPane.PLAIN_MESSAGE,
            null,
            available,
            available[0]
        );

        if (symbol == null) {
            return;
        }

        String input = JOptionPane.showInputDialog(this,
            "Enter quantity to sell:");

        if (input == null) {
            return;
        }

        try {
            int quantity = Integer.parseInt(input);

            Holding holding = currentUser.holdings.get(symbol);

            if (quantity <= 0 || quantity > holding.quantity) {
                JOptionPane.showMessageDialog(this,
                    "Invalid quantity!");
                return;
            }

            double price = prices[getStockIndex(symbol)];
            double total = price * quantity;

            currentUser.balance += total;
            holding.quantity -= quantity;

            if (holding.quantity == 0) {
                currentUser.holdings.remove(symbol);
            }

            currentUser.transactions.add(
                new Transaction("SELL", symbol, quantity, price)
            );

            saveData();
            refreshTables();

            JOptionPane.showMessageDialog(this,
                "Stock sold successfully!");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Enter a valid positive quantity.");
        }
    }

    private String chooseStock() {

        String symbol = (String) JOptionPane.showInputDialog(
            this,
            "Select a stock:",
            "Buy Stock",
            JOptionPane.PLAIN_MESSAGE,
            null,
            symbols,
            symbols[0]
        );

        return symbol;
    }

    private int getStockIndex(String symbol) {
        for (int i = 0; i < symbols.length; i++) {
            if (symbols[i].equals(symbol)) {
                return i;
            }
        }
        return -1;
    }

    private void refreshTables() {

        if (currentUser == null) {
            return;
        }

        marketModel.setRowCount(0);

        for (int i = 0; i < symbols.length; i++) {
            marketModel.addRow(new Object[] {
                symbols[i],
                names[i],
                String.format("%.2f", prices[i])
            });
        }

        portfolioModel.setRowCount(0);

        double portfolioValue = 0;
        double investedValue = 0;

        for (String symbol : currentUser.holdings.keySet()) {

            Holding h = currentUser.holdings.get(symbol);
            double currentPrice = prices[getStockIndex(symbol)];
            double value = h.quantity * currentPrice;
            double invested = h.quantity * h.averagePrice;

            portfolioValue += value;
            investedValue += invested;

            portfolioModel.addRow(new Object[] {
                symbol,
                h.quantity,
                String.format("%.2f", h.averagePrice),
                String.format("%.2f", currentPrice),
                String.format("%.2f", value)
            });
        }

        transactionModel.setRowCount(0);

        for (int i = currentUser.transactions.size() - 1;
             i >= 0; i--) {

            Transaction t = currentUser.transactions.get(i);

            transactionModel.addRow(new Object[] {
                t.type,
                t.symbol,
                t.quantity,
                String.format("%.2f", t.price),
                String.format("%.2f", t.total),
                t.date
            });
        }

        double profitLoss = portfolioValue - investedValue;

        balanceLabel.setText(
            "₹ " + String.format("%.2f", currentUser.balance)
        );

        portfolioLabel.setText(
            "₹ " + String.format("%.2f", portfolioValue)
        );

        profitLabel.setText(
            (profitLoss >= 0 ? "+ ₹ " : "- ₹ ")
            + String.format("%.2f", Math.abs(profitLoss))
        );

        profitLabel.setForeground(
            profitLoss >= 0 ? green : red
        );
    }

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Logout Confirmation",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            saveData();
            currentUser = null;
            showLoginScreen();
        }
    }

    private void saveData() {

        try (ObjectOutputStream out = new ObjectOutputStream(
            new FileOutputStream(FILE))) {

            out.writeObject(users);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "Unable to save data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void loadData() {

        File file = new File(FILE);

        if (!file.exists()) {
            return;
        }

        try (ObjectInputStream in = new ObjectInputStream(
            new FileInputStream(FILE))) {

            users = (HashMap<String, User>) in.readObject();

        } catch (Exception e) {
            users = new HashMap<>();
            System.out.println("Could not load saved data: " + e.getMessage());
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new StockTradingPlatform();
        });
    }
}