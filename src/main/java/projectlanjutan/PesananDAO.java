package projectlanjutan;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PesananDAO {

    public int simpanPesanan(List<PesananItem> daftarPesanan, double totalBayar) {
        String queryPesanan = "INSERT INTO pesanan (total_bayar) VALUES (?) RETURNING id_pesanan";
        String queryDetail = "INSERT INTO detail_pesanan (id_pesanan, id_menu, jumlah, subtotal) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            int idPesanan = 0;

            // Simpan pesanan utama
            try (PreparedStatement pstmtPesanan = conn.prepareStatement(queryPesanan)) {
                pstmtPesanan.setDouble(1, totalBayar);
                ResultSet rs = pstmtPesanan.executeQuery();
                if (rs.next()) {
                    idPesanan = rs.getInt("id_pesanan");
                }
            }

            // Simpan detail pesanan
            try (PreparedStatement pstmtDetail = conn.prepareStatement(queryDetail)) {
                for (PesananItem item : daftarPesanan) {
                    pstmtDetail.setInt(1, idPesanan);
                    pstmtDetail.setInt(2, item.getMenu().getIdMenu());
                    pstmtDetail.setInt(3, item.getJumlah());
                    pstmtDetail.setDouble(4, item.getSubtotal());
                    pstmtDetail.addBatch();
                }
                pstmtDetail.executeBatch();
            }

            conn.commit();
            return idPesanan;

        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public List<HistoryItem> getAllHistory() {
        List<HistoryItem> historyList = new ArrayList<>();
        String query = "SELECT id_pesanan, tanggal_pesanan, total_bayar, status FROM pesanan ORDER BY tanggal_pesanan DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                int id = rs.getInt("id_pesanan");
                Timestamp timestamp = rs.getTimestamp("tanggal_pesanan");
                LocalDateTime tanggal = timestamp.toLocalDateTime();
                double total = rs.getDouble("total_bayar");
                String status = rs.getString("status");

                historyList.add(new HistoryItem(id, tanggal, total, status));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return historyList;
    }

    public boolean deletePesanan(int idPesanan) {
        String query = "DELETE FROM pesanan WHERE id_pesanan = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, idPesanan);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<DetailPesanan> getDetailPesanan(int idPesanan) {
        List<DetailPesanan> detailList = new ArrayList<>();
        String query = "SELECT dp.jumlah, dp.subtotal, m.nama_menu, m.harga " +
                      "FROM detail_pesanan dp " +
                      "JOIN menu m ON dp.id_menu = m.id_menu " +
                      "WHERE dp.id_pesanan = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, idPesanan);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String namaMenu = rs.getString("nama_menu");
                int jumlah = rs.getInt("jumlah");
                double harga = rs.getDouble("harga");
                double subtotal = rs.getDouble("subtotal");

                detailList.add(new DetailPesanan(namaMenu, jumlah, harga, subtotal));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return detailList;
    }
}

class DetailPesanan {
    private String namaMenu;
    private int jumlah;
    private double harga;
    private double subtotal;

    public DetailPesanan(String namaMenu, int jumlah, double harga, double subtotal) {
        this.namaMenu = namaMenu;
        this.jumlah = jumlah;
        this.harga = harga;
        this.subtotal = subtotal;
    }

    public String getNamaMenu() { return namaMenu; }
    public int getJumlah() { return jumlah; }
    public double getHarga() { return harga; }
    public double getSubtotal() { return subtotal; }
}