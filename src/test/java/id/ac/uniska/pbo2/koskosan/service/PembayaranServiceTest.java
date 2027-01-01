/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.uniska.pbo2.koskosan.service;

import static org.junit.jupiter.api.Assertions.*;

import id.ac.uniska.pbo2.koskosan.dao.memori.KamarDaoMemori;
import id.ac.uniska.pbo2.koskosan.dao.memori.PembayaranDaoMemori;
import id.ac.uniska.pbo2.koskosan.dao.memori.PenghuniDaoMemori;
import id.ac.uniska.pbo2.koskosan.model.Kamar;
import id.ac.uniska.pbo2.koskosan.model.Pembayaran;
import id.ac.uniska.pbo2.koskosan.model.Penghuni;
import id.ac.uniska.pbo2.koskosan.model.StatusKamar;
import id.ac.uniska.pbo2.koskosan.model.StatusPembayaran;
import id.ac.uniska.pbo2.koskosan.model.TipeKamar;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 *
 * @author ACER
 */
class PembayaranServiceTest {

    private static final YearMonth NOV = YearMonth.of(2026, 11);

    private PembayaranDaoMemori pembayaranDao;
    private PembayaranService service;
    private int penghuniAda;
    private int penghuniTanpaKamar;

    @BeforeEach
    void siapkan() {
        KamarDaoMemori kamarDao = new KamarDaoMemori();
        PenghuniDaoMemori penghuniDao = new PenghuniDaoMemori();
        pembayaranDao = new PembayaranDaoMemori();

        Kamar kamar = kamarDao.tambah(new Kamar(0, "101", TipeKamar.AC, 800000, StatusKamar.TERISI));
        penghuniAda = penghuniDao.tambah(new Penghuni(0, "Dewi", "0811", "Banjarbaru",
                LocalDate.of(2026, 10, 1), kamar.id())).id();
        penghuniTanpaKamar = penghuniDao.tambah(new Penghuni(0, "Budi", "0812", "Barabai",
                LocalDate.of(2026, 10, 1), null)).id();

        Clock jam = Clock.fixed(Instant.parse("2026-12-23T05:00:00Z"), ZoneId.of("Asia/Jakarta"));
        service = new PembayaranService(pembayaranDao, penghuniDao, kamarDao, jam);
    }

    @Test
    void bayarSampaiTanggalSepuluhTepatWaktu() throws Exception {
        Pembayaran p = service.bayar(penghuniAda, NOV, LocalDate.of(2026, 11, 10));
        assertEquals(800000, p.jumlah());
        assertEquals(StatusPembayaran.TEPAT_WAKTU, p.status());
        assertTrue(p.id() > 0);
    }

    @Test
    void bayarSetelahTanggalSepuluhTerlambatDanKenaDenda() throws Exception {
        Pembayaran p = service.bayar(penghuniAda, NOV, LocalDate.of(2026, 11, 15));
        assertEquals(810000, p.jumlah());
        assertEquals(StatusPembayaran.TERLAMBAT, p.status());
    }

    @Test
    void bulanYangSamaTidakBolehDibayarDuaKali() throws Exception {
        service.bayar(penghuniAda, NOV, LocalDate.of(2026, 11, 5));
        AturanPembayaranException e = assertThrows(AturanPembayaranException.class,
                () -> service.bayar(penghuniAda, NOV, LocalDate.of(2026, 11, 6)));
        assertTrue(e.getMessage().contains("sudah dibayar"));
        assertEquals(1, pembayaranDao.terbaru(10).size());
    }

    @Test
    void penghuniTanpaKamarDitolak() {
        AturanPembayaranException e = assertThrows(AturanPembayaranException.class,
                () -> service.bayar(penghuniTanpaKamar, NOV, LocalDate.of(2026, 11, 5)));
        assertTrue(e.getMessage().contains("belum menempati kamar"));
        assertTrue(pembayaranDao.terbaru(10).isEmpty());
    }

    @Test
    void tanggalBayarSetelahHariIniDitolak() {
        assertThrows(AturanPembayaranException.class,
                () -> service.bayar(penghuniAda, NOV, LocalDate.of(2026, 12, 24)));
    }

    @Test
    void bulanTagihanSebelumBulanMasukDitolak() {
        assertThrows(AturanPembayaranException.class,
                () -> service.bayar(penghuniAda, YearMonth.of(2026, 9), LocalDate.of(2026, 10, 5)));
    }

    @Test
    void periksaTidakMenyimpan() throws Exception {
        Pembayaran p = service.periksa(penghuniAda, NOV, LocalDate.of(2026, 11, 15));
        assertEquals(810000, p.jumlah());
        assertTrue(pembayaranDao.terbaru(10).isEmpty());
    }

    @Test
    void bayarBulanBerikutnyaTetapTerlambat() throws Exception {
        Pembayaran p = service.bayar(penghuniAda, NOV, LocalDate.of(2026, 12, 5));
        assertEquals(810000, p.jumlah());
        assertEquals(StatusPembayaran.TERLAMBAT, p.status());
    }

}
