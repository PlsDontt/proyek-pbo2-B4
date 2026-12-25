package id.ac.uniska.pbo2.koskosan.view;

import id.ac.uniska.pbo2.koskosan.model.RekapPendapatan;
import id.ac.uniska.pbo2.koskosan.util.Format;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/** Tabel ringkasan jumlah pembayaran dan total pendapatan per bulan tagihan. */
public class RekapPendapatanTableModel extends AbstractTableModel {

    private static final String[] KOLOM = {"Bulan Tagihan", "Jumlah Pembayaran",
        "Terlambat", "Total Pendapatan"};

    private List<RekapPendapatan> data = List.of();

    public void setData(List<RekapPendapatan> dataBaru) {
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
        return switch (kolom) {
            case 1, 2 -> Integer.class;
            case 3 -> Long.class;
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int baris, int kolom) {
        RekapPendapatan r = data.get(baris);
        return switch (kolom) {
            case 0 -> Format.bulan(r.bulanTagihan());
            case 1 -> r.jumlahPembayaran();
            case 2 -> r.jumlahTerlambat();
            default -> r.totalPendapatan();
        };
    }
}
