package id.ac.uniska.pbo2.koskosan.model;

import java.time.YearMonth;

/** Satu baris ringkasan pendapatan per bulan tagihan hasil GROUP BY. */
public record RekapPendapatan(YearMonth bulanTagihan, int jumlahPembayaran, int jumlahTerlambat,
        long totalPendapatan) {
}
