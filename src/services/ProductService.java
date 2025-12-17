package services;

import models.Product;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ProductService {

    private static final String FILE = "database/products.txt";

    public static List<Product> loadProducts() {
        List<Product> list = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue; // Skip empty lines
                
                String[] p = line.split(",");
                if (p.length >= 5) {
                    // Format: id,name,price,stock,image
                    list.add(new Product(
                        Integer.parseInt(p[0].trim()),  // id
                        p[1].trim(),                    // name
                        Double.parseDouble(p[2].trim()), // price
                        Integer.parseInt(p[3].trim()),  // stock
                        p[4].trim()                     // image
                    ));
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Products file not found: " + FILE);
            // Create empty file if it doesn't exist
            try {
                new File(FILE).getParentFile().mkdirs();
                new File(FILE).createNewFile();
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void saveProducts(List<Product> products) {
        try {
            // Ensure directory exists
            File file = new File(FILE);
            file.getParentFile().mkdirs();
            
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE))) {
                for (Product p : products) {
                    bw.write(p.toFileString());
                    bw.newLine();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Helper method to get the next available ID
    public static int getNextId() {
        List<Product> products = loadProducts();
        int maxId = 0;
        for (Product p : products) {
            if (p.getId() > maxId) {
                maxId = p.getId();
            }
        }
        return maxId + 1;
    }
}
