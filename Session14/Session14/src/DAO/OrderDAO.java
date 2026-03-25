package DAO;

import Utils.DatabaseConnectionManager;
import entity.Orders;
import entity.Order_Details;
import java.util.List;
import java.util.ArrayList;
import java.util.Scanner;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class OrderDAO {
    Scanner sc = new Scanner(System.in);
    public int insert(Orders order) {
        String sql = "INSERT INTO Orders(user_id, total) VALUES (?, ?)";
        int orderId = -1;
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getUser_id());
            ps.setDouble(2, order.getTotal());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                orderId = rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return orderId;
    }
    public int createOrder() {
        try {
            int userId;
            while (true) {
                System.out.print("Nhập user_id: ");
                String input = sc.nextLine().trim();
                try {
                    userId = Integer.parseInt(input);
                    if (userId > 0) {
                        break;
                    } else {
                        System.out.println("Không được nhập số âm hoặc 0!");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Phải nhập số nguyên!");
                }
            }
            int n;
            while (true) {
                System.out.print("Nhập số lượng sản phẩm: ");
                if (sc.hasNextInt()) {
                    n = sc.nextInt();
                    if (n > 0) break;
                } else {
                    sc.next();
                }
                System.out.println("Số lượng phải > 0! Nhập lại.");
            }
            List<Order_Details> list = new ArrayList<>();
            double total = 0;
            for (int i = 0; i < n; i++) {
                System.out.println("\nSản phẩm " + (i + 1));

                int productId;
                while (true) {
                    System.out.print("product_id: ");
                    if (sc.hasNextInt()) {
                        productId = sc.nextInt();
                        if (productId > 0) break;
                    } else {
                        sc.next();
                    }
                    System.out.println("product_id không hợp lệ!");
                }
                int quantity;
                while (true) {
                    System.out.print("quantity: ");
                    if (sc.hasNextInt()) {
                        quantity = sc.nextInt();
                        if (quantity > 0) break;
                    } else {
                        sc.next();
                    }
                    System.out.println("quantity phải > 0!");
                }

                double price;
                while (true) {
                    System.out.print("price: ");
                    if (sc.hasNextDouble()) {
                        price = sc.nextDouble();
                        if (price > 0) break;
                    } else {
                        sc.next();
                    }
                    System.out.println("price phải > 0!");
                }

                entity.Order_Details d = new entity.Order_Details();
                d.setProduct_id(productId);
                d.setQuantity(quantity);
                d.setPrice(price);

                total += quantity * price;
                list.add(d);
            }

            entity.Orders order = new entity.Orders();
            order.setUser_id(userId);
            order.setTotal(total);

            DAO.OrderDAO orderDAO = new DAO.OrderDAO();
            int orderId = orderDAO.insert(order);

            if (orderId == -1) {
                System.out.println("Tạo order thất bại!");
                return userId;
            }

            DAO.OrderDetailDAO detailDAO = new DAO.OrderDetailDAO();
            detailDAO.insertBatch(list, orderId);

            System.out.println("Tạo đơn hàng thành công! ID = " + orderId);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
}