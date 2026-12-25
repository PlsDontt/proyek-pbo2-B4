package id.ac.uniska.pbo2.koskosan.dao.jdbc;

import id.ac.uniska.pbo2.koskosan.config.Database;
import id.ac.uniska.pbo2.koskosan.dao.DataAksesException;
import id.ac.uniska.pbo2.koskosan.dao.LaporanDao;
import id.ac.uniska.pbo2.koskosan.model.BarisLaporan;
import id.ac.uniska.pbo2.koskosan.model.RekapPendapatan;
import id.ac.uniska.pbo2.koskosan.model.StatusLaporan;
import id.ac.uniska.pbo2.koskosan.model.StatusPembayaran;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Query laporan dengan JOIN dan GROUP BY. Seluruh SQL laporan berada di kelas ini. */
public class LaporanDaoJdbc implements LaporanDao {

    @Override
    public List<BarisLaporan> pembayaran(LocalDate dari, LocalDate sampai, StatusLaporan status) {
        StringBuilder sql = new StringBuilder("""
                SELECT b.id, b.tanggal_bayar, p.nama, k.nomor, b.bulan_tagihan, b.jumlah, b.status
                FROM pembayaran b
                JOIN penghuni p ON p.id = b.penghuni_id
                JOIN kamar k ON k.id = b.kamar_id
                WHERE b.tanggal_bayar BETWEEN ? AND ?
                """);
        List<Object> parameter = new ArrayList<>(List.of(dari, sampai));
        // Kondisi status hanya ditambahkan jika dipilih; nilainya tetap dikirim sebagai parameter
        if (status != StatusLaporan.SEMUA) {
            sql.append(" AND b.status = ?");
            parameter.add(status.name());
        }
        sql.append(" ORDER BY b.tanggal_bayar, b.id");

        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < parameter.size(); i++) {
                ps.setObject(i + 1, parameter.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<BarisLaporan> hasil = new ArrayList<>();
                while (rs.next()) {
                    hasil.add(new BarisLaporan(rs.getInt("id"),
                            rs.getObject("tanggal_bayar", LocalDate.class),
                            rs.getString("nama"), rs.getString("nomor"),
                            YearMonth.parse(rs.getString("bulan_tagihan")),
                            rs.getLong("jumlah"),
                            StatusPembayaran.valueOf(rs.getString("status"))));
                }
                return hasil;
            }
        } catch (SQLException e) {
            throw new DataAksesException("Laporan pembayaran gagal dibaca.", e);
        }
    }

    @Override
    public List<RekapPendapatan> pendapatanPerBulan(LocalDate dari, LocalDate sampai) {
        String sql = """
                SELECT bulan_tagihan, COUNT(id) AS jumlah,
                       SUM(CASE WHEN status = 'TERLAMBAT' THEN 1 ELSE 0 END) AS terlambat,
                       SUM(jumlah) AS total
                FROM pembayaran
                WHERE tanggal_bayar BETWEEN ? AND ?
                GROUP BY bulan_tagihan
                ORDER BY bulan_tagihan
                """;
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, dari);
            ps.setObject(2, sampai);
            try (ResultSet rs = ps.executeQuery()) {
                List<RekapPendapatan> hasil = new ArrayList<>();
                while (rs.next()) {
                    hasil.add(new RekapPendapatan(YearMonth.parse(rs.getString("bulan_tagihan")),
                            rs.getInt("jumlah"), rs.getInt("terlambat"), rs.getLong("total")));
                }
                return hasil;
            }
        } catch (SQLException e) {
            throw new DataAksesException("Laporan pendapatan per bulan gagal dibaca.", e);
        }
    }
}
