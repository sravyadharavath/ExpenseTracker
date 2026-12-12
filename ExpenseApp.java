import java.nio.file.*;
import java.sql.*;
import java.util.Scanner;

public class ExpenseApp {
    public static void main(String[] args) throws Exception {
        try (Connection db = DriverManager.getConnection("jdbc:sqlite:expenses.db");
             Scanner in = new Scanner(System.in)) {

            try (Statement st = db.createStatement()) {
                st.execute(Files.readString(Path.of("schema.sql")));
            }

            while (true) {
                System.out.print("\n1.Add  2.View  3.Delete  4.Exit\nChoice: ");
                String choice = in.nextLine().trim();
                if (choice.equals("1")) add(db, in);
                else if (choice.equals("2")) view(db);
                else if (choice.equals("3")) delete(db, in);
                else if (choice.equals("4")) break;
                else System.out.println("Invalid choice");
            }
        }
    }

    static void add(Connection db, Scanner in) throws SQLException {
        System.out.print("Item: ");
        String item = in.nextLine().trim();
        System.out.print("Category: ");
        String category = in.nextLine().trim();
        System.out.print("Amount: ");
        double amount;
        try {
            amount = Double.parseDouble(in.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Amount must be a number");
            return;
        }
        if (item.isEmpty() || category.isEmpty() || !(amount > 0)) {
            System.out.println("Fill all fields; amount must be above 0");
            return;
        }
        String sql = "INSERT INTO expenses (item, category, amount) VALUES (?, ?, ?)";
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            ps.setString(1, item);
            ps.setString(2, category);
            ps.setDouble(3, amount);
            ps.executeUpdate();
            System.out.println("Saved");
        }
    }

    static void view(Connection db) throws SQLException {
        try (Statement st = db.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM expenses ORDER BY id")) {
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %.2f | %s%n",
                        rs.getInt("id"), rs.getString("item"), rs.getString("category"),
                        rs.getDouble("amount"), rs.getString("spent_on"));
            }
        }
    }

    static void delete(Connection db, Scanner in) throws SQLException {
        System.out.print("ID to delete: ");
        try (PreparedStatement ps = db.prepareStatement("DELETE FROM expenses WHERE id = ?")) {
            ps.setInt(1, Integer.parseInt(in.nextLine().trim()));
            System.out.println(ps.executeUpdate() > 0 ? "Deleted" : "ID not found");
        } catch (NumberFormatException e) {
            System.out.println("ID must be a number");
        }
    }
}
