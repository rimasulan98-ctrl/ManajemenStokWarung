import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdukDAO {

    // CREATE dengan Transaction
    public void tambahProduk(Produk p) throws SQLException {
        String sql = "INSERT INTO produk (kode_barang, nama_barang, harga, stok) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Mulai Transaction

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, p.getKodeBarang());
                ps.setString(2, p.getNamaBarang());
                ps.setInt(3, p.getHarga());
                ps.setInt(4, p.getStok());
                ps.executeUpdate();
            }

            conn.commit(); // Simpan permanen jika sukses
        } catch (SQLException e) {
            if (conn != null) conn.rollback(); // Batalkan jika gagal
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    // READ dengan ResultSet
    public List<Produk> getAllProduk() throws SQLException {
        List<Produk> list = new ArrayList<>();
        String sql = "SELECT * FROM produk ORDER BY kode_barang ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Produk(
                    rs.getString("kode_barang"),
                    rs.getString("nama_barang"),
                    rs.getInt("harga"),
                    rs.getInt("stok")
                ));
            }
        }
        return list;
    }

    // UPDATE dengan Transaction
    public void updateProduk(Produk p) throws SQLException {
        String sql = "UPDATE produk SET nama_barang=?, harga=?, stok=? WHERE kode_barang=?";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, p.getNamaBarang());
                ps.setInt(2, p.getHarga());
                ps.setInt(3, p.getStok());
                ps.setString(4, p.getKodeBarang());
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    // DELETE dengan Transaction
    public void hapusProduk(String kodeBarang) throws SQLException {
        String sql = "DELETE FROM produk WHERE kode_barang=?";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, kodeBarang);
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
}