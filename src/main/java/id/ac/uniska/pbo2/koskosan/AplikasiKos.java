
package id.ac.uniska.pbo2.koskosan;

import com.formdev.flatlaf.FlatLightLaf;
import id.ac.uniska.pbo2.koskosan.controller.LaporanController;
import id.ac.uniska.pbo2.koskosan.dao.LaporanDao;
import id.ac.uniska.pbo2.koskosan.dao.jdbc.LaporanDaoJdbc;
import id.ac.uniska.pbo2.koskosan.controller.KamarController;
import id.ac.uniska.pbo2.koskosan.controller.PenghuniController;
import id.ac.uniska.pbo2.koskosan.controller.PembayaranController;
import id.ac.uniska.pbo2.koskosan.dao.KamarDao;
import id.ac.uniska.pbo2.koskosan.dao.PenghuniDao;
import id.ac.uniska.pbo2.koskosan.dao.PembayaranDao;
import id.ac.uniska.pbo2.koskosan.dao.jdbc.KamarDaoJdbc;
import id.ac.uniska.pbo2.koskosan.dao.jdbc.PenghuniDaoJdbc;
import id.ac.uniska.pbo2.koskosan.dao.jdbc.PembayaranDaoJdbc;
import id.ac.uniska.pbo2.koskosan.service.PembayaranService;
import id.ac.uniska.pbo2.koskosan.view.JendelaUtama;
import javax.swing.SwingUtilities;

public class AplikasiKos {

    public static void main(String[] args) {
        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {
            KamarDao kamarDao = new KamarDaoJdbc();
            PenghuniDao penghuniDao = new PenghuniDaoJdbc();
            PembayaranDao pembayaranDao = new PembayaranDaoJdbc();

            PembayaranService pembayaranService =
                    new PembayaranService(
                            pembayaranDao,
                            penghuniDao,
                            kamarDao
                    );

            JendelaUtama jendela = new JendelaUtama();
            jendela.setTitle("Pengelolaan Kos-kosan (MySQL)");
            jendela.setSize(900, 520);
            jendela.setLocationRelativeTo(null);

            new KamarController(
                    kamarDao,
                    jendela.getKamarPanel()
            );

            new PenghuniController(
                    penghuniDao,
                    kamarDao,
                    jendela.getPenghuniPanel()
            );

            new PembayaranController(
                    pembayaranService,
                    pembayaranDao,
                    penghuniDao,
                    kamarDao,
                    jendela.getPembayaranPanel()
            );
            
            LaporanDao laporanDao = new LaporanDaoJdbc();
            new LaporanController(
                    laporanDao,
                    jendela.getLaporanPanel()
            );

            jendela.setVisible(true);
        });
    }
}
