package id.ac.uniska.pbo2.koskosan.controller;

import id.ac.uniska.pbo2.koskosan.dao.DataAksesException;
import id.ac.uniska.pbo2.koskosan.dao.LaporanDao;
import id.ac.uniska.pbo2.koskosan.model.BarisLaporan;
import id.ac.uniska.pbo2.koskosan.model.StatusPembayaran;
import id.ac.uniska.pbo2.koskosan.util.EksporCsv;
import id.ac.uniska.pbo2.koskosan.util.Format;
import id.ac.uniska.pbo2.koskosan.view.PanelLaporan;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.print.PrinterException;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Menampilkan laporan pembayaran sesuai penyaring, lalu mengekspor atau mencetaknya. */
public class LaporanController {

    private final LaporanDao dao;
    private final PanelLaporan view;

    public LaporanController(LaporanDao dao, PanelLaporan view) {
        this.dao = dao;
        this.view = view;

        LocalDate hariIni = LocalDate.now();
        view.setRentang(Format.tanggal(hariIni.withDayOfMonth(1)), Format.tanggal(hariIni));
        view.getTampilkanButton().addActionListener(e -> segarkan());
        view.getEksporButton().addActionListener(e -> ekspor());
        view.getCetakButton().addActionListener(e -> cetak());

        // Muat ulang setiap kali tab Laporan dibuka, agar pembayaran baru langsung terlihat
        view.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                segarkan();
            }
        });
    }

    public void segarkan() {
        try {
            tampilkan();
        } catch (DataAksesException e) {
            String detail = e.getCause() == null ? "" : "\n\nDetail: " + e.getCause().getMessage();
            view.tampilkanKesalahan(e.getMessage() + detail);
        }
    }

    private void tampilkan() {
        LocalDate dari;
        LocalDate sampai;
        try {
            dari = Format.parseTanggal(view.getDari());
            sampai = Format.parseTanggal(view.getSampai());
        } catch (DateTimeParseException e) {
            view.tampilkanPeringatan("Tanggal harus berformat dd/mm/yyyy, contoh 01/12/2026.");
            return;
        }
        if (dari.isAfter(sampai)) {
            view.tampilkanPeringatan("Tanggal awal tidak boleh setelah tanggal akhir.");
            return;
        }

        List<BarisLaporan> pembayaran = dao.pembayaran(dari, sampai, view.getStatus());
        view.tampilkanLaporan(pembayaran, dao.pendapatanPerBulan(dari, sampai));

        long total = pembayaran.stream().mapToLong(BarisLaporan::jumlah).sum();
        long terlambat = pembayaran.stream()
                .filter(b -> b.status() == StatusPembayaran.TERLAMBAT).count();
        view.tampilkanRingkasan(pembayaran.size() + " pembayaran (" + terlambat
                + " terlambat), total " + Format.rupiah(total));
    }

    private void ekspor() {
        String namaAwal = view.getJudulLaporanAktif().toLowerCase().replace(' ', '_') + ".csv";
        Path file = view.pilihFileCsv(namaAwal);
        if (file == null) {
            return;
        }
        try {
            EksporCsv.tulis(view.getModelAktif(), file);
            view.tampilkanInfo("Laporan disimpan ke " + file.getFileName() + ".");
        } catch (IOException e) {
            view.tampilkanKesalahan("Laporan gagal disimpan: " + e.getMessage());
        }
    }

    private void cetak() {
        String judul = "Kos-kosan, " + view.getJudulLaporanAktif() + " " + view.getDari().trim()
                + " sampai " + view.getSampai().trim();
        try {
            if (!view.cetakTabelAktif(judul)) {
                view.tampilkanInfo("Pencetakan dibatalkan.");
            }
        } catch (PrinterException e) {
            view.tampilkanKesalahan("Laporan gagal dicetak: " + e.getMessage());
        }
    }
}
