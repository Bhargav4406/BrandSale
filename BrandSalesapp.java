import java.awt.*;
import java.io.*;
import java.util.*;
import javax.swing.*;

class Sale {
    String brand, item;
    int quantity;
    double price;

    public Sale(String brand, String item, int quantity, double price) {
        this.brand = brand;
        this.item = item;
        this.quantity = quantity;
        this.price = price;
    }

    public String toFileString() {
        return brand + "," + item + "," + quantity + "," + price;
    }

    public static Sale fromFileString(String line) {
        String[] parts = line.split(",");
        return new Sale(parts[0], parts[1], Integer.parseInt(parts[2]), Double.parseDouble(parts[3]));
    }
}

public class BrandSalesapp extends JFrame {
    private static final String FILE_NAME = "sales_data.txt";
    private java.util.List<Sale> sales = new ArrayList<>();

    JTextField brandField, itemField, quantityField, priceField;
    JTextArea outputArea;

    public BrandSalesapp() {
        setTitle("Brand-wise Sales Tracker");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        loadSales();

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        brandField = new JTextField();
        itemField = new JTextField();
        quantityField = new JTextField();
        priceField = new JTextField();

        inputPanel.add(new JLabel("Brand:"));
        inputPanel.add(brandField);
        inputPanel.add(new JLabel("Item:"));
        inputPanel.add(itemField);
        inputPanel.add(new JLabel("Quantity:"));
        inputPanel.add(quantityField);
        inputPanel.add(new JLabel("Price per Item:"));
        inputPanel.add(priceField);

        JButton addButton = new JButton("Add Sale");
        JButton viewButton = new JButton("View Sales by Brand");
        JButton reportButton = new JButton("Generate Report");

        inputPanel.add(addButton);
        inputPanel.add(viewButton);

        add(inputPanel, BorderLayout.NORTH);

        // Output Area
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        // Bottom Report Button
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(reportButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // Action Listeners
        addButton.addActionListener(e -> addSale());
        viewButton.addActionListener(e -> viewSalesByBrand());
        reportButton.addActionListener(e -> generateReport());
    }

    private void addSale() {
        try {
            String brand = brandField.getText();
            String item = itemField.getText();
            int quantity = Integer.parseInt(quantityField.getText());
            double price = Double.parseDouble(priceField.getText()) * quantity;

            Sale sale = new Sale(brand, item, quantity, price);
            sales.add(sale);
            saveSales();
            outputArea.setText("✅ Sale added for brand: " + brand);
            clearFields();
        } catch (Exception e) {
            outputArea.setText("❌ Error: Please enter valid inputs.");
        }
    }

    private void viewSalesByBrand() {
        String brand = JOptionPane.showInputDialog(this, "Enter brand to view:");
        if (brand == null || brand.isEmpty())
            return;

        double total = 0;
        StringBuilder sb = new StringBuilder();
        for (Sale s : sales) {
            if (s.brand.equalsIgnoreCase(brand)) {
                sb.append(String.format("Item: %s | Qty: %d | ₹%.2f\n", s.item, s.quantity, s.price));
                total += s.price;
            }
        }
        if (total == 0) {
            outputArea.setText("No sales found for brand: " + brand);
        } else {
            sb.append("\nTotal for ").append(brand).append(": ₹").append(String.format("%.2f", total));
            outputArea.setText(sb.toString());
        }
    }

    private void generateReport() {
        Map<String, Double> report = new HashMap<>();
        for (Sale s : sales) {
            report.put(s.brand, report.getOrDefault(s.brand, 0.0) + s.price);
        }

        StringBuilder sb = new StringBuilder("📊 Sales Report by Brand:\n");
        for (String brand : report.keySet()) {
            sb.append(String.format("%s → ₹%.2f\n", brand, report.get(brand)));
        }

        outputArea.setText(sb.toString());
    }

    private void clearFields() {
        brandField.setText("");
        itemField.setText("");
        quantityField.setText("");
        priceField.setText("");
    }

    private void loadSales() {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                sales.add(Sale.fromFileString(line));
            }
        } catch (IOException e) {
            System.out.println("Starting fresh (no file found).");
        }
    }

    private void saveSales() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Sale s : sales) {
                pw.println(s.toFileString());
            }
        } catch (IOException e) {
            outputArea.setText("Error saving sales.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new BrandSalesapp().setVisible(true);
        });
    }
}
