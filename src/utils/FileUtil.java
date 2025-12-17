package utils;

import java.io.*;
import javafx.collections.*;
import models.Product;

public class FileUtil {

    private static final String USER_FILE = "database/users.txt";
    private static final String PRODUCT_FILE = "database/products.txt";

    public static void saveUser(String u, String p, String role) {
        try (FileWriter fw = new FileWriter(USER_FILE, true)) {
            fw.write(u + "," + p + "," + role + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static boolean validateUser(String u, String p) {
        try (BufferedReader br = new BufferedReader(new FileReader(USER_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                if (d[0].equals(u) && d[1].equals(p)) return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static ObservableList<Product> loadProducts() {
        ObservableList<Product> list = FXCollections.observableArrayList();
        try (BufferedReader br = new BufferedReader(new FileReader(PRODUCT_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue; // Skip empty lines
                
                String[] d = line.split(",");
                if (d.length >= 5) {
                    try {
                        list.add(new Product(
                                Integer.parseInt(d[0].trim()),
                                d[1].trim(),
                                Double.parseDouble(d[2].trim()),
                                Integer.parseInt(d[3].trim()),
                                d[4].trim()
                        ));
                    } catch (NumberFormatException e) {
                        System.err.println("Skipping invalid product line: " + line);
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Products file not found: " + PRODUCT_FILE);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
