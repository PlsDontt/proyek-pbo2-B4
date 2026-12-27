/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.uniska.pbo2.koskosan.controller;

/**
 *
 * @author LOQ
 */
import java.time.format.DateTimeParseException;
import id.ac.uniska.pbo2.koskosan.dao.PembayaranDao;
import id.ac.uniska.pbo2.koskosan.dao.PenghuniDao;
import id.ac.uniska.pbo2.koskosan.dao.KamarDao;
import id.ac.uniska.pbo2.koskosan.model.Pembayaran;
import id.ac.uniska.pbo2.koskosan.model.Penghuni;
import id.ac.uniska.pbo2.koskosan.model.Kamar;
import id.ac.uniska.pbo2.koskosan.service.PembayaranService;
import id.ac.uniska.pbo2.koskosan.service.AturanPembayaranException;
import id.ac.uniska.pbo2.koskosan.util.Format;
import id.ac.uniska.pbo2.koskosan.view.PanelPembayaran;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class PembayaranController {

    private final PembayaranService service;
    private final PembayaranDao pembayaranDao;
    private final PenghuniDao penghuniDao;
    private final KamarDao kamarDao;
    private final PanelPembayaran panel;

    private final List<Penghuni> daftarPenghuni = new ArrayList<>();

    private final DateTimeFormatter formatBulan
            = DateTimeFormatter.ofPattern("MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    public PembayaranController(
            PembayaranService service,
            PembayaranDao pembayaranDao,
            PenghuniDao penghuniDao,
            KamarDao kamarDao,
            PanelPembayaran panel) {

        this.service = service;
        this.pembayaranDao = pembayaranDao;
        this.penghuniDao = penghuniDao;
        this.kamarDao = kamarDao;
        this.panel = panel;

        panel.getButtonPeriksa().addActionListener(e -> periksaTagihan());
        panel.getButtonSimpan().addActionListener(e -> simpanPembayaran());

        panel.getComboPenghuni().addActionListener(e -> pilihPenghuni());

        muatPenghuni();
        muatRiwayat();
    }

    private void muatPenghuni() {
        daftarPenghuni.clear();
        panel.getComboPenghuni().removeAllItems();
        panel.getComboKamar().removeAllItems();

        for (Penghuni penghuni : penghuniDao.semua()) {
            if (penghuni.menempatiKamar()) {
                daftarPenghuni.add(penghuni);
                panel.getComboPenghuni().addItem(
                        penghuni.nama() + " - " + penghuni.nomorHp()
                );
            }
        }

        if (daftarPenghuni.isEmpty()) {
            panel.tampilkanInfo("Belum ada penghuni yang menempati kamar.");
        }
    }

    private void pilihPenghuni() {
        int indeks = panel.getComboPenghuni().getSelectedIndex();

        if (indeks < 0 || indeks >= daftarPenghuni.size()) {
            return;
        }

        Penghuni penghuni = daftarPenghuni.get(indeks);
        Kamar kamar = kamarDao.cariId(penghuni.kamarId());

        panel.getComboKamar().removeAllItems();

        if (kamar != null) {
            panel.getComboKamar().addItem(
                    kamar.nomor() + " - " + Format.rupiah(kamar.tarifBulanan())
            );
        }
    }

    private Penghuni penghuniTerpilih() {
        int indeks = panel.getComboPenghuni().getSelectedIndex();

        if (indeks < 0 || indeks >= daftarPenghuni.size()) {
            throw new IllegalArgumentException("Pilih penghuni terlebih dahulu.");
        }

        return daftarPenghuni.get(indeks);
    }

    private YearMonth ambilBulan() {
        return YearMonth.parse(
                panel.getBulanTagihanField().getText().trim(),
                formatBulan
        );
    }

    private java.time.LocalDate ambilTanggal() {
        return Format.parseTanggal(
                panel.getTanggalBayarField().getText().trim()
        );
    }

    private void periksaTagihan() {
        try {
            Penghuni penghuni = penghuniTerpilih();

            Pembayaran pembayaran = service.periksa(
                    penghuni.id(),
                    ambilBulan(),
                    ambilTanggal()
            );

            Kamar kamar = kamarDao.cariId(penghuni.kamarId());

            panel.tampilkanTagihan(pembayaran, kamar);
            panel.tampilkanInfo("Tagihan berhasil diperiksa.");

        } catch (DateTimeParseException ex) {
            panel.tampilkanKesalahan("Bulan tagihan dan tanggal bayar belum diisi dengan benar. "
                    + "Isi bulan tagihan dengan format mm/yyyy, contoh 12/2026, "
                    + "dan tanggal bayar dengan format dd/mm/yyyy, contoh 27/12/2026.");
        } catch (AturanPembayaranException | RuntimeException ex) {
            panel.tampilkanKesalahan(ex.getMessage());
        }
    }

    private void simpanPembayaran() {
        try {
            Penghuni penghuni = penghuniTerpilih();

            Pembayaran pembayaran = service.bayar(
                    penghuni.id(),
                    ambilBulan(),
                    ambilTanggal()
            );

            Kamar kamar = kamarDao.cariId(penghuni.kamarId());

            panel.tampilkanTagihan(pembayaran, kamar);
            panel.tampilkanInfo("Pembayaran berhasil disimpan.");

            muatRiwayat();

        } catch (DateTimeParseException ex) {
            panel.tampilkanKesalahan("Bulan tagihan dan tanggal bayar belum diisi dengan benar. "
                    + "Isi bulan tagihan dengan format mm/yyyy, contoh 12/2026, "
                    + "dan tanggal bayar dengan format dd/mm/yyyy, contoh 27/12/2026.");
        } catch (AturanPembayaranException | RuntimeException ex) {
            panel.tampilkanKesalahan(ex.getMessage());
        }
    }

    private void muatRiwayat() {
        Map<Integer, String> namaPenghuni = new HashMap<>();
        Map<Integer, String> nomorKamar = new HashMap<>();

        for (Penghuni penghuni : penghuniDao.semua()) {
            namaPenghuni.put(penghuni.id(), penghuni.nama());
        }

        for (Kamar kamar : kamarDao.semua()) {
            nomorKamar.put(kamar.id(), kamar.nomor());
        }

        panel.tampilkanRiwayat(
                pembayaranDao.terbaru(10),
                namaPenghuni,
                nomorKamar
        );
    }
}
