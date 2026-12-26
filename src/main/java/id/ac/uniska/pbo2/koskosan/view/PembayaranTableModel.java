
package id.ac.uniska.pbo2.koskosan.view;

import id.ac.uniska.pbo2.koskosan.model.Pembayaran;
import id.ac.uniska.pbo2.koskosan.util.Format;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.table.AbstractTableModel;

public class PembayaranTableModel extends AbstractTableModel {

    private final String[] kolom = {
        "ID", "Penghuni", "Kamar",
        "Bulan Tagihan", "Tanggal Bayar", "Jumlah", "Status"
    };

    private List<Pembayaran> data = new ArrayList<>();
    private Map<Integer, String> namaPenghuni = Map.of();
    private Map<Integer, String> nomorKamar = Map.of();

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return kolom.length;
    }

    @Override
    public String getColumnName(int column) {
        return kolom[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Pembayaran pembayaran = data.get(rowIndex);

        return switch (columnIndex) {
            case 0 -> pembayaran.id();
            case 1 -> namaPenghuni.getOrDefault(
                    pembayaran.penghuniId(), "Tidak ditemukan"
            );
            case 2 -> nomorKamar.getOrDefault(
                    pembayaran.kamarId(), "Tidak ditemukan"
            );
            case 3 -> Format.bulan(pembayaran.bulanTagihan());
            case 4 -> Format.tanggal(pembayaran.tanggalBayar());
            case 5 -> Format.rupiah(pembayaran.jumlah());
            case 6 -> pembayaran.status();
            default -> null;
        };
    }

    public void setData(
            List<Pembayaran> dataBaru,
            Map<Integer, String> namaBaru,
            Map<Integer, String> kamarBaru) {

        data = new ArrayList<>(dataBaru);
        namaPenghuni = Map.copyOf(namaBaru);
        nomorKamar = Map.copyOf(kamarBaru);

        fireTableDataChanged();
    }
}
