package id.ac.uniska.pbo2.koskosan.model;

import java.time.LocalDate;
import java.time.YearMonth;

/** Satu baris laporan pembayaran hasil JOIN tabel pembayaran, penghuni, dan kamar. */
public record BarisLaporan(int idPembayaran, LocalDate tanggalBayar, String namaPenghuni,
        String nomorKamar, YearMonth bulanTagihan, long jumlah, StatusPembayaran status) {
}
