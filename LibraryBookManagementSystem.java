package javaprojects;
import javax.swing.*;
import java.awt.*;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;
// Book class to represent a book
class Book {
    String title;
    String author;
    String isbn;
    public Book(String title, String author, String isbn) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
    }
    public String toString() {
        return title + " by " + author + " (ISBN: " + isbn + ")";
    }
}
// Library Manager to handle data structures and operations
class LibraryManager {
    LinkedList<Book> inventory = new LinkedList<>();
    Stack<Book> undoStack = new Stack<>();
    Queue<String> reservations = new LinkedList<>(); // Queue of patron names for reservations
    public void addBook(String title, String author, String isbn) {
        inventory.add(new Book(title, author, isbn));
    }
    public boolean removeBook(String isbn) {
        for (Book book : inventory) {
            if (book.isbn.equals(isbn)) {
                inventory.remove(book);
                undoStack.push(book);
                return true;
            }
        }
        return false;
    }
    public Book searchBook(String isbn) {
        for (Book book : inventory) {
            if (book.isbn.equals(isbn)) {
                return book;
            }
        }
        return null;
    }
    public boolean undoRemove() {
        if (!undoStack.isEmpty()) {
            Book book = undoStack.pop();
            inventory.add(book);
            return true;
        }
        return false;
    }
    public void reserveBook(String patronName, String isbn) {
        reservations.add(patronName + " reserved ISBN: " + isbn);
    }
    public String getInventory() {
        if (inventory.isEmpty()) return "No books in inventory.";
        StringBuilder sb = new StringBuilder();
        for (Book book : inventory) {
            sb.append(book.toString()).append("\n");
        }
        return sb.toString();
    }
    public String getReservations() {
        if (reservations.isEmpty()) return "No reservations.";
        StringBuilder sb = new StringBuilder();
        for (String res : reservations) {
            sb.append(res).append("\n");
        }
        return sb.toString();
    }
}
// GUI Panel for visualization with animations and fixed layout to avoid overlap
class VisualizationPanel extends JPanel {
    LibraryManager manager;
    public VisualizationPanel(LibraryManager manager) {
        this.manager = manager;
        setBackground(new Color(240, 248, 255)); // Alice Blue background
        setPreferredSize(new Dimension(900, 450));
    }
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // Section labels
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.drawString("Inventory (Linked List):", 50, 80);
        g2d.drawString("Undo Stack:", 740, 30);
        g2d.drawString("Reservations (Queue):", 50, 380);
        // Draw Linked List (inventory) - horizontal chain near top
        int x = 50, y = 100;
        for (Book book : manager.inventory) {
            g2d.setColor(new Color(173, 216, 230)); // Light blue fill
            g2d.fillRoundRect(x, y, 100, 50, 20, 20);
            g2d.setColor(Color.BLACK);
            g2d.drawRoundRect(x, y, 100, 50, 20, 20);
            g2d.drawString(book.title.length() > 10 ? book.title.substring(0, 10) : book.title, x + 10, y + 20);
            g2d.drawString(book.isbn, x + 10, y + 40);
            if (manager.inventory.indexOf(book) < manager.inventory.size() - 1) {
                g2d.drawLine(x + 100, y + 25, x + 120, y + 25);
                g2d.drawLine(x + 115, y + 20, x + 120, y + 25);
                g2d.drawLine(x + 115, y + 30, x + 120, y + 25);
            }
            x += 120;
        }
        // Draw Undo Stack - vertical stack on right side
        int stackX = 740;
        int stackYBase = 50;
        for (int i = manager.undoStack.size() - 1; i >= 0; i--) {
            Book book = manager.undoStack.get(i);
            int drawY = stackYBase + (manager.undoStack.size() - 1 - i) * 60;
            g2d.setColor(new Color(144, 238, 144)); // Light green fill
            g2d.fillOval(stackX, drawY, 100, 50);
            g2d.setColor(Color.BLACK);
            g2d.drawOval(stackX, drawY, 100, 50);
            g2d.drawString("Undo: " + (book.title.length() > 8 ? book.title.substring(0, 8) : book.title), stackX + 10, drawY + 30);
        }
        // Draw Reservations Queue - horizontal chain near bottom
        int queueX = 50;
        int queueY = 400;
        int i = 0;
        for (String res : manager.reservations) {
            GradientPaint gradient = new GradientPaint(queueX + i * 120, queueY, new Color(255, 182, 193),
                    queueX + i * 120 + 100, queueY + 50, new Color(255, 105, 180)); // Pink gradient
            g2d.setPaint(gradient);
            g2d.fillRoundRect(queueX + i * 120, queueY, 100, 50, 15, 15);
            g2d.setColor(Color.BLACK);
            g2d.drawRoundRect(queueX + i * 120, queueY, 100, 50, 15, 15);
            g2d.drawString(res.length() > 10 ? res.substring(0, 10) : res, queueX + i * 120 + 10, queueY + 30);
            i++;
        }
    }
}
// Main GUI Application
public class LibraryBookManagementSystem extends JFrame {
    LibraryManager manager = new LibraryManager();
    JTextField titleField, authorField, isbnField, patronField;
    VisualizationPanel vizPanel;
    public LibraryBookManagementSystem() {
        setTitle("Library Book Management System");
        setSize(920, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(255, 228, 196)); // Peach background
        // Visualization Panel
        vizPanel = new VisualizationPanel(manager);
        add(vizPanel, BorderLayout.CENTER);
        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 5));
        inputPanel.setBackground(new Color(255, 250, 205)); // Lemon chiffon
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        inputPanel.add(new JLabel("Title:"));
        titleField = new JTextField();
        titleField.setBackground(new Color(240, 248, 255)); // Alice Blue
        inputPanel.add(titleField);
        inputPanel.add(new JLabel("Author:"));
        authorField = new JTextField();
        authorField.setBackground(new Color(240, 248, 255));
        inputPanel.add(authorField);
        inputPanel.add(new JLabel("ISBN:"));
        isbnField = new JTextField();
        isbnField.setBackground(new Color(240, 248, 255));
        inputPanel.add(isbnField);
        inputPanel.add(new JLabel("Patron Name:"));
        patronField = new JTextField();
        patronField.setBackground(new Color(240, 248, 255));
        inputPanel.add(patronField);
        add(inputPanel, BorderLayout.NORTH);
        // Buttons Panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 7, 5, 5));
        buttonPanel.setBackground(new Color(221, 160, 221)); // Plum background
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JButton addButton = new JButton("Add Book");
        addButton.setBackground(new Color(152, 251, 152)); // Pale green
        addButton.setForeground(Color.BLACK);
        addButton.addActionListener(e -> {
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            String isbn = isbnField.getText().trim();
            if (!title.isEmpty() && !author.isEmpty() && !isbn.isEmpty()) {
                manager.addBook(title, author, isbn);
                vizPanel.repaint();
                JOptionPane.showMessageDialog(this, "Book added!");
            } else {
                JOptionPane.showMessageDialog(this, "All fields required!");
            }
        });
        buttonPanel.add(addButton);
        JButton removeButton = new JButton("Remove Book");
        removeButton.setBackground(new Color(255, 160, 122)); // Light salmon
        removeButton.setForeground(Color.BLACK);
        removeButton.addActionListener(e -> {
            String isbn = isbnField.getText().trim();
            if (manager.removeBook(isbn)) {
                vizPanel.repaint();
                JOptionPane.showMessageDialog(this, "Book removed!");
            } else {
                JOptionPane.showMessageDialog(this, "Book not found!");
            }
        });
        buttonPanel.add(removeButton);
        JButton searchButton = new JButton("Search Book");
        searchButton.setBackground(new Color(173, 216, 230)); // Light blue
        searchButton.setForeground(Color.BLACK);
        searchButton.addActionListener(e -> {
            String isbn = isbnField.getText().trim();
            Book book = manager.searchBook(isbn);
            if (book != null) {
                JOptionPane.showMessageDialog(this, "Found: " + book.toString());
            } else {
                JOptionPane.showMessageDialog(this, "Book not found!");
            }
        });
        buttonPanel.add(searchButton);
        JButton undoButton = new JButton("Undo Remove");
        undoButton.setBackground(new Color(255, 218, 185)); // Peach puff
        undoButton.setForeground(Color.BLACK);
        undoButton.addActionListener(e -> {
            if (manager.undoRemove()) {
                vizPanel.repaint();
                JOptionPane.showMessageDialog(this, "Undo successful!");
            } else {
                JOptionPane.showMessageDialog(this, "Nothing to undo!");
            }
        });
        buttonPanel.add(undoButton);
        JButton reserveButton = new JButton("Reserve Book");
        reserveButton.setBackground(new Color(221, 160, 221)); // Plum
        reserveButton.setForeground(Color.WHITE);
        reserveButton.addActionListener(e -> {
            String patron = patronField.getText().trim();
            String isbn = isbnField.getText().trim();
            if (!patron.isEmpty() && !isbn.isEmpty()) {
                manager.reserveBook(patron, isbn);
                vizPanel.repaint();
                JOptionPane.showMessageDialog(this, "Reservation added!");
            } else {
                JOptionPane.showMessageDialog(this, "Patron name and ISBN required!");
            }
        });
        buttonPanel.add(reserveButton);
        JButton displayInventoryButton = new JButton("Display Inventory");
        displayInventoryButton.setBackground(new Color(175, 238, 238)); // Pale turquoise
        displayInventoryButton.setForeground(Color.BLACK);
        displayInventoryButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, manager.getInventory());
        });
        buttonPanel.add(displayInventoryButton);
        JButton displayReservationsButton = new JButton("Display Reservations");
        displayReservationsButton.setBackground(new Color(255, 182, 193)); // Light pink
        displayReservationsButton.setForeground(Color.BLACK);
        displayReservationsButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, manager.getReservations());
        });
        buttonPanel.add(displayReservationsButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LibraryBookManagementSystem frame = new LibraryBookManagementSystem();
            frame.pack();
            frame.setLocationRelativeTo(null); // Center on screen
            frame.setVisible(true);
        });
    }
}
