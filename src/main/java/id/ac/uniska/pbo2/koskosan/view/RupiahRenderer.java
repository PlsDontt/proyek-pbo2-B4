package id.ac.uniska.pbo2.koskosan.view;

import id.ac.uniska.pbo2.koskosan.util.Format;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

/** Menampilkan angka Long sebagai rupiah rata kanan, misalnya 3000 menjadi Rp3.000. */
public class RupiahRenderer extends DefaultTableCellRenderer {

    public RupiahRenderer() {
        setHorizontalAlignment(SwingConstants.RIGHT);
    }

    @Override
    protected void setValue(Object nilai) {
        setText(nilai instanceof Number angka ? Format.rupiah(angka.longValue()) : "");
    }
}
