package id.ac.uniska.pbo2.koskosan.dao;

import id.ac.uniska.pbo2.koskosan.model.BarisLaporan;
import id.ac.uniska.pbo2.koskosan.model.RekapPendapatan;
import id.ac.uniska.pbo2.koskosan.model.StatusLaporan;
import java.time.LocalDate;
import java.util.List;

/** Kontrak query laporan. Rentang tanggal berlaku untuk tanggal bayar, kedua ujung termasuk. */
public interface LaporanDao {

    /** Daftar pembayaran beserta nama penghuni dan nomor kamar, urut tanggal bayar. */
    List<BarisLaporan> pembayaran(LocalDate dari, LocalDate sampai, StatusLaporan status);

    /** Jumlah pembayaran dan total pendapatan untuk setiap bulan tagihan. */
    List<RekapPendapatan> pendapatanPerBulan(LocalDate dari, LocalDate sampai);
}
