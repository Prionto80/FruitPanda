package models;

public class Product {
    private int id;
    private String name;
    private double price;
    private int stock;
    private String image;

    // Constructor for 4 fields (without ID - for new products)
    public Product(String name, double price, int stock, String image) {
        this.id = 0; // Will be set when saved
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.image = image;
    }

    // Constructor for 5 fields (with ID - for loading from file)
    public Product(int id, String name, double price, int stock, String image) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.image = image;
    }

    public String toFileString() {
        return id + "," + name + "," + price + "," + stock + "," + image;
    }

    // getters & setters
    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public String getImage() { return image; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setPrice(double price) { this.price = price; }
    public void setStock(int stock) { this.stock = stock; }
    public void setImage(String image) { this.image = image; }
}
