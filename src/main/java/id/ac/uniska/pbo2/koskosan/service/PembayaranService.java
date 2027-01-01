/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.uniska.pbo2.koskosan.service;

import id.ac.uniska.pbo2.koskosan.dao.KamarDao;
import id.ac.uniska.pbo2.koskosan.dao.PembayaranDao;
import id.ac.uniska.pbo2.koskosan.dao.PenghuniDao;
import id.ac.uniska.pbo2.koskosan.model.Kamar;
import id.ac.uniska.pbo2.koskosan.model.Pembayaran;
import id.ac.uniska.pbo2.koskosan.model.Penghuni;
import id.ac.uniska.pbo2.koskosan.model.StatusPembayaran;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author ACER
 */
/** Seluruh aturan pencatatan pembayaran sewa. Tidak mengenal Swing maupun SQL. */
public class PembayaranService {
    
    public static final int BATAS_TANGGAL = 10;
    public static final int DENDA = 10_000;

    private final PembayaranDao pembayaranDao;
    private final PenghuniDao penghuniDao;
    private final KamarDao kamarDao;
    private final Clock jam;

    public PembayaranService(PembayaranDao pembayaranDao, PenghuniDao penghuniDao, KamarDao kamarDao) {
        this(pembayaranDao, penghuniDao, kamarDao, Clock.systemDefaultZone());
    }
    
    /** Konstruktor untuk test: jam dapat diatur agar hasil tidak bergantung pada hari ini. */
    public PembayaranService(PembayaranDao pembayaranDao, PenghuniDao penghuniDao,
            KamarDao kamarDao, Clock jam) {
        this.pembayaranDao = pembayaranDao;
        this.penghuniDao = penghuniDao;
        this.kamarDao = kamarDao;
        this.jam = jam;
    }

    /** Memeriksa aturan dan menghitung jumlah serta status, tanpa menyimpan. */
    public Pembayaran periksa(int penghuniId, YearMonth bulan, LocalDate tanggalBayar)
            throws AturanPembayaranException {
        Penghuni penghuni = penghuniDao.cariId(penghuniId);
        if (penghuni == null || !penghuni.menempatiKamar()) {
            throw new AturanPembayaranException("Penghuni ini belum menempati kamar. "
                    + "Tempatkan penghuni lebih dulu lewat menu Penempatan Penghuni, "
                    + "lalu catat pembayarannya.");
        }
        Kamar kamar = kamarDao.cariId(penghuni.kamarId());
        if (kamar == null) {
            throw new AturanPembayaranException("Kamar penghuni tidak ditemukan.");
        }
        if (bulan == null || tanggalBayar == null
                || tanggalBayar.isAfter(LocalDate.now(jam))
                || bulan.isBefore(YearMonth.from(penghuni.tanggalMasuk()))) {
            throw new AturanPembayaranException("Bulan tagihan dan tanggal bayar harus diisi "
                    + "dengan benar. Tanggal bayar tidak boleh setelah hari ini, dan bulan "
                    + "tagihan tidak boleh sebelum bulan penghuni masuk.");
        }
        if (pembayaranDao.sudahDibayar(penghuniId, bulan)) {
            throw new AturanPembayaranException("Tagihan bulan "
                    + bulan.format(DateTimeFormatter.ofPattern("MM/yyyy"))
                    + " untuk penghuni ini sudah dibayar. Pilih bulan tagihan yang lain.");
        }
        boolean terlambat = tanggalBayar.isAfter(bulan.atDay(BATAS_TANGGAL));
        int jumlah = kamar.tarifBulanan() + (terlambat ? DENDA : 0);
        StatusPembayaran status = terlambat ? StatusPembayaran.TERLAMBAT : StatusPembayaran.TEPAT_WAKTU;
        return new Pembayaran(0, penghuniId, kamar.id(), bulan, tanggalBayar, jumlah, status);
    }

    /** Memeriksa lalu menyimpan pembayaran. */
    public Pembayaran bayar(int penghuniId, YearMonth bulan, LocalDate tanggalBayar)
            throws AturanPembayaranException {
        return pembayaranDao.tambah(periksa(penghuniId, bulan, tanggalBayar));
    }
    
}
