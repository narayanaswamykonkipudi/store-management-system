package com.shop;
import java.sql.*;
import java.util.*;

public class Shop {

    // --------- VIEW FUNCTION ----------
    public static void viewProducts(Connection con) {

        try {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("select * from product");

            System.out.println("--------------------------------------");
            System.out.printf("%-5s %-15s %-10s %-10s\n",
                    "ID", "NAME", "PRICE", "STOCK");
            System.out.println("--------------------------------------");

            while (rs.next()) {
                System.out.printf("%-5d %-15s %-10.2f %-10d\n",
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getDouble(3),
                        rs.getInt(4)
                );
            }

            System.out.println("--------------------------------------");

            rs.close();
            st.close();

        } catch (Exception e) {
            System.out.println("Error viewing products");
        }
    }

    // --------- ADD FUNCTION ----------
    public static void addProduct(Connection con, Scanner sc) {

        try {
            System.out.print("Enter id: ");
            int id = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter name: ");
            String name = sc.nextLine();

            System.out.print("Enter price: ");
            double price = sc.nextDouble();

            System.out.print("Enter stock: ");
            int stock = sc.nextInt();

            PreparedStatement ps =
                    con.prepareStatement("insert into product values(?,?,?,?)");

            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setDouble(3, price);
            ps.setInt(4, stock);

            ps.executeUpdate();

            System.out.println("Product Inserted Successfully");

            ps.close();

        } catch (Exception e) {
            System.out.println("Error adding product");
        }
    }

    // --------- DELETE FUNCTION ----------
    public static void deleteProduct(Connection con, Scanner sc) {

        try {
            System.out.print("Enter id to delete: ");
            int id = sc.nextInt();

            PreparedStatement ps =
                    con.prepareStatement("delete from product where id=?");

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0)
                System.out.println("Product Deleted");
            else
                System.out.println("No product found with id " + id);

            ps.close();

        } catch (Exception e) {
            System.out.println("Error deleting product");
        }
    }

    // --------- UPDATE FUNCTION ----------
    public static void updateProduct(Connection con, Scanner sc) {

        try {
            System.out.print("Enter id to update: ");
            int id = sc.nextInt();

            System.out.print("Enter new price: ");
            double price = sc.nextDouble();

            System.out.print("Enter new stock: ");
            int stock = sc.nextInt();

            PreparedStatement ps =
                    con.prepareStatement("update product set price=?, stock=? where id=?");

            ps.setDouble(1, price);
            ps.setInt(2, stock);
            ps.setInt(3, id);

            int rows = ps.executeUpdate();

            if (rows > 0)
                System.out.println("Product Updated");
            else
                System.out.println("No product found with id " + id);

            ps.close();

        } catch (Exception e) {
            System.out.println("Error updating product");
        }
    }

    // --------- BUY FUNCTION ----------
    public static void buyProduct(Connection con, Scanner sc) {

        try {
            System.out.print("How many different items to buy: ");
            int tot = sc.nextInt();

            double grandTotal = 0;

            PreparedStatement select =
                    con.prepareStatement("select name,price,stock from product where id=?");

            PreparedStatement update =
                    con.prepareStatement("update product set stock = stock-? where id=?");

            System.out.println("\n========= BILL =========");

            for (int i = 1; i <= tot; i++) {

                System.out.print("Enter product id: ");
                int id = sc.nextInt();

                System.out.print("Enter quantity: ");
                int qty = sc.nextInt();

                select.setInt(1, id);
                ResultSet rs = select.executeQuery();

                if (!rs.next()) {
                    System.out.println("No product with id " + id);
                    continue;
                }

                String name = rs.getString(1);
                double price = rs.getDouble(2);
                int stock = rs.getInt(3);

                if (stock < qty) {
                    System.out.println("Only " + stock + " available!");
                    continue;
                }

                double total = price * qty;
                grandTotal += total;

                update.setInt(1, qty);
                update.setInt(2, id);
                update.executeUpdate();

                System.out.println(name + "  x" + qty + " = " + total);

                PreparedStatement ps1 =
                        con.prepareStatement("insert into orders(pid,pname,qty,total) values(?,?,?,?)");

                ps1.setInt(1, id);
                ps1.setString(2, name);
                ps1.setInt(3, qty);
                ps1.setDouble(4, total);
                ps1.executeUpdate();

                ps1.close();
                rs.close();
            }

            System.out.println("------------------------");
            System.out.println("TOTAL BILL : " + grandTotal);
            System.out.println("========================");

        } catch (Exception e) {
            System.out.println("Error during purchase");
        }
    }

    public static boolean checkPass(Scanner sc) {
        System.out.println("Enter the Password For Shop Access");
        int pass = sc.nextInt();
        return pass == 1100;
    }

    // ------------- MAIN ---------------
    public static void main(String[] args) {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/shop",
                    "root",
                    "nithink"
            );

            Scanner sc = new Scanner(System.in);

            System.out.println("Welcome To Store Mart..");

            while (true) {
                try {
                    System.out.println("1. Seller Login");
                    System.out.println("2. Customer Login");
                    System.out.println("3. exit");

                    int role = sc.nextInt();

                    if (role == 1) {

                        if (!checkPass(sc)) {
                            System.out.println("Wrong password");
                            continue;
                        }

                        while (true) {
                            System.out.println("--- SELLER MENU ---");
                            System.out.println("1 Add");
                            System.out.println("2 View");
                            System.out.println("3 Update");
                            System.out.println("4 Delete");
                            System.out.println("5 Back");

                            int ch = sc.nextInt();

                            if (ch == 1) addProduct(con, sc);
                            if (ch == 2) viewProducts(con);
                            if (ch == 3) updateProduct(con, sc);
                            if (ch == 4) deleteProduct(con, sc);
                            if (ch == 5) break;
                        }
                    }

                    if (role == 2) {

                        while (true) {
                            System.out.println("--- CUSTOMER MENU ---");
                            System.out.println("1 View Products");
                            System.out.println("2 Buy Products");
                            System.out.println("3 Back");

                            int ch = sc.nextInt();

                            if (ch == 1) viewProducts(con);
                            if (ch == 2) buyProduct(con, sc);
                            if (ch == 3) break;
                        }
                    }

                    if (role == 3) {
                        System.out.println("Thanks For Visiting visit Again");
                        break;
                    }

                } catch (InputMismatchException e) {
                    System.out.println("Invalid input! Enter numbers only.");
                    sc.nextLine();
                }
            }

            con.close();

        } catch (Exception e) {
            System.out.println("Database Connection Error");
        }
    }
}
