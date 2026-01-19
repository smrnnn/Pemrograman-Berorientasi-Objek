package projectlanjutan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MenuDAO {

    public List<Menu> getAllMenu() { 
        List<Menu> menuList = new ArrayList<>();
        String query = "SELECT * FROM menu ORDER BY kategori, nama_menu"; // menampilkan kategori

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement(); // koneksi database untuk sql query
             ResultSet rs = stmt.executeQuery(query)) { // menyimpan hasilnya

            while (rs.next()) { // ambil data dari result database
                int id = rs.getInt("id_menu");
                String nama = rs.getString("nama_menu");
                String kategori = rs.getString("kategori");
                double harga = rs.getDouble("harga");

                Menu menu; // cek kategori
                if (kategori.equals("Makanan")) {
                    menu = new Makanan(id, nama, harga, 0);
                } else {
                    menu = new Minuman(id, nama, harga, 0);
                }
                menuList.add(menu); // tambah menu ke menulist
            }

        } catch (SQLException e) { // kesalahan kalo gada menu nya tau salah lainnya
            e.printStackTrace();
        }

        return menuList;
    }

    public Menu getMenuById(int idMenu) {
        String query = "SELECT * FROM menu WHERE id_menu = ?"; // menampilkan id menu
        Menu menu = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, idMenu);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) { // cek kesalahan
                String nama = rs.getString("nama_menu");
                String kategori = rs.getString("kategori");
                double harga = rs.getDouble("harga");

                if (kategori.equals("Makanan")) {
                    menu = new Makanan(idMenu, nama, harga, 0);
                } else {
                    menu = new Minuman(idMenu, nama, harga, 0);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return menu;
    }
}