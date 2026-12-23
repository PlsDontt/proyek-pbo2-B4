/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.uniska.pbo2.koskosan.dao.jdbc;

import id.ac.uniska.pbo2.koskosan.config.Database;
import id.ac.uniska.pbo2.koskosan.dao.DataAksesException;
import id.ac.uniska.pbo2.koskosan.dao.PembayaranDao;
import id.ac.uniska.pbo2.koskosan.model.Pembayaran;
import id.ac.uniska.pbo2.koskosan.model.StatusPembayaran;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author ACER
 */
/** Implementasi PembayaranDao dengan MySQL. Bulan tagihan disimpan sebagai teks yyyy-MM. */
public class PembayaranDaoJdbc implements PembayaranDao {
    
    @Override
    public Pembayaran tambah(Pembayaran p) {
        String sql = "INSERT INTO pembayaran (penghuni_id, kamar_id, bulan_tagihan, "
                + "tanggal_bayar, jumlah, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.penghuniId());
            ps.setInt(2, p.kamarId());
            ps.setString(3, p.bulanTagihan().toString());
            ps.setDate(4, Date.valueOf(p.tanggalBayar()));
            ps.setInt(5, p.jumlah());
            ps.setString(6, p.status().name());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                kunci.next();
                return p.denganId(kunci.getInt(1));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Pembayaran gagal disimpan.", e);
        }
    }
    
    @Override
    public boolean sudahDibayar(int penghuniId, YearMonth bulan) {
        String sql = "SELECT 1 FROM pembayaran WHERE penghuni_id = ? AND bulan_tagihan = ?";
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, penghuniId);
            ps.setString(2, bulan.toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Data pembayaran gagal diperiksa.", e);
        }
    }
    
    @Override
    public List<Pembayaran> terbaru(int batas) {
        String sql = "SELECT id, penghuni_id, kamar_id, bulan_tagihan, tanggal_bayar, jumlah, status "
                + "FROM pembayaran ORDER BY tanggal_bayar DESC, id DESC LIMIT ?";
        List<Pembayaran> hasil = new ArrayList<>();
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Pembayaran(
                            rs.getInt("id"),
                            rs.getInt("penghuni_id"),
                            rs.getInt("kamar_id"),
                            YearMonth.parse(rs.getString("bulan_tagihan")),
                            rs.getDate("tanggal_bayar").toLocalDate(),
                            rs.getInt("jumlah"),
                            StatusPembayaran.valueOf(rs.getString("status"))));
                }
            }
        } catch (SQLException e) {
            throw new DataAksesException("Data pembayaran gagal dibaca.", e);
        }
        return hasil;
    }
    
}
