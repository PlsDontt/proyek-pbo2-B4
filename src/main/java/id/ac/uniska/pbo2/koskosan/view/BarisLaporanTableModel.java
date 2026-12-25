package id.ac.uniska.pbo2.koskosan.view;

import id.ac.uniska.pbo2.koskosan.model.BarisLaporan;
import id.ac.uniska.pbo2.koskosan.util.Format;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/** Tabel daftar pembayaran. Kolom Jumlah disimpan sebagai angka agar dapat dijumlahkan di Excel. */
public class BarisLaporanTableModel extends AbstractTableModel {

    private static final String[] KOLOM = {"Tanggal Bayar", "Penghuni", "Kamar",
        "Bulan Tagihan", "Jumlah", "Status"};

    private List<BarisLaporan> data = List.of();

    public void setData(List<BarisLaporan> dataBaru) {
        data = List.copyOf(dataBaru);
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return KOLOM.length;
    }

    @Override
    public String getColumnName(int kolom) {
        return KOLOM[kolom];
    }

    @Override
    public Class<?> getColumnClass(int kolom) {
        return kolom == 4 ? Long.class : String.class;
    }

    @Override
    public Object getValueAt(int baris, int kolom) {
        BarisLaporan b = data.get(baris);
        return switch (kolom) {
            case 0 -> Format.tanggal(b.tanggalBayar());
            case 1 -> b.namaPenghuni();
            case 2 -> b.nomorKamar();
            case 3 -> Format.bulan(b.bulanTagihan());
            case 4 -> b.jumlah();
            default -> b.status().toString();
        };
    }
}
