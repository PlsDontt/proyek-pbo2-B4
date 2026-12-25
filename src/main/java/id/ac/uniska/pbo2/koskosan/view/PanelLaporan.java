/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package id.ac.uniska.pbo2.koskosan.view;

import id.ac.uniska.pbo2.koskosan.model.BarisLaporan;
import id.ac.uniska.pbo2.koskosan.model.RekapPendapatan;
import id.ac.uniska.pbo2.koskosan.model.StatusLaporan;
import java.awt.print.PrinterException;
import java.io.File;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.TableModel;

/**
 *
 * @author radum
 */
public class PanelLaporan extends javax.swing.JPanel {

    private final BarisLaporanTableModel pembayaranModel = new BarisLaporanTableModel();
    private final RekapPendapatanTableModel rekapModel = new RekapPendapatanTableModel();

    /**
     * Creates new form PanelLaporan
     */
    public PanelLaporan() {
        initComponents();
        // Kode tambahan yang tidak tersedia di jendela Properties
        dariField.putClientProperty("JTextField.placeholderText", "dd/mm/yyyy");
        sampaiField.putClientProperty("JTextField.placeholderText", "dd/mm/yyyy");
        pembayaranTable.setDefaultRenderer(Long.class, new RupiahRenderer());
        pembayaranTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        rekapTable.setDefaultRenderer(Long.class, new RupiahRenderer());
        rekapTable.getColumnModel().getColumn(3).setPreferredWidth(160);
    }

    public JButton getTampilkanButton() {
        return tampilkanButton;
    }

    public JButton getEksporButton() {
        return eksporButton;
    }

    public JButton getCetakButton() {
        return cetakButton;
    }

    public void setRentang(String dari, String sampai) {
        dariField.setText(dari);
        sampaiField.setText(sampai);
    }

    public String getDari() {
        return dariField.getText();
    }

    public String getSampai() {
        return sampaiField.getText();
    }

    public StatusLaporan getStatus() {
        return (StatusLaporan) statusCombo.getSelectedItem();
    }

    public void tampilkanLaporan(List<BarisLaporan> pembayaran, List<RekapPendapatan> rekap) {
        pembayaranModel.setData(pembayaran);
        rekapModel.setData(rekap);
    }

    public void tampilkanRingkasan(String teks) {
        ringkasanLabel.setText(teks);
    }

    /**
     * Judul tab yang sedang dibuka, misalnya "Daftar Pembayaran".
     */
    public String getJudulLaporanAktif() {
        return jenisLaporanTab.getTitleAt(jenisLaporanTab.getSelectedIndex());
    }

    public TableModel getModelAktif() {
        return jenisLaporanTab.getSelectedIndex() == 0 ? pembayaranModel : rekapModel;
    }

    /**
     * Membuka dialog Simpan. Mengembalikan null jika dibatalkan.
     */
    public Path pilihFileCsv(String namaAwal) {
        JFileChooser pemilih = new JFileChooser();
        pemilih.setDialogTitle("Simpan Laporan sebagai CSV");
        pemilih.setFileFilter(new FileNameExtensionFilter("File CSV (*.csv)", "csv"));
        pemilih.setSelectedFile(new File(namaAwal));
        if (pemilih.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File file = pemilih.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }
        if (file.exists() && !konfirmasi("File " + file.getName() + " sudah ada. Timpa?")) {
            return null;
        }
        return file.toPath();
    }

    /**
     * Mencetak tabel pada tab yang sedang dibuka. Mengembalikan false jika
     * dibatalkan.
     */
    public boolean cetakTabelAktif(String judul) throws PrinterException {
        JTable tabel = jenisLaporanTab.getSelectedIndex() == 0 ? pembayaranTable : rekapTable;
        return tabel.print(JTable.PrintMode.FIT_WIDTH, new MessageFormat(judul),
                new MessageFormat("Halaman {0}"));
    }

    public void tampilkanInfo(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    public void tampilkanPeringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Perhatian", JOptionPane.WARNING_MESSAGE);
    }

    public void tampilkanKesalahan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    private boolean konfirmasi(String pesan) {
        return JOptionPane.showConfirmDialog(this, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jenisLaporanTab = new javax.swing.JTabbedPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        pembayaranTable = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        rekapTable = new javax.swing.JTable();
        penyaringPanel = new javax.swing.JPanel();
        dariLabel = new javax.swing.JLabel();
        dariField = new javax.swing.JTextField();
        sampaiLabel = new javax.swing.JLabel();
        sampaiField = new javax.swing.JTextField();
        statusLabel = new javax.swing.JLabel();
        statusCombo = new javax.swing.JComboBox<>();
        tampilkanButton = new javax.swing.JButton();
        bawahPanel = new javax.swing.JPanel();
        ringkasanLabel = new javax.swing.JLabel();
        tombolPanel = new javax.swing.JPanel();
        eksporButton = new javax.swing.JButton();
        cetakButton = new javax.swing.JButton();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setLayout(new java.awt.BorderLayout(0, 8));

        pembayaranTable.setModel(pembayaranModel);
        jScrollPane1.setViewportView(pembayaranTable);

        jenisLaporanTab.addTab("Daftar Pembayaran", jScrollPane1);

        rekapTable.setModel(rekapModel);
        jScrollPane2.setViewportView(rekapTable);

        jenisLaporanTab.addTab("Pendapatan Per Bulan", jScrollPane2);

        add(jenisLaporanTab, java.awt.BorderLayout.CENTER);

        penyaringPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        dariLabel.setText("Dari");
        penyaringPanel.add(dariLabel);

        dariField.setColumns(10);
        penyaringPanel.add(dariField);

        sampaiLabel.setText("Sampai");
        penyaringPanel.add(sampaiLabel);
        sampaiField.setColumns(10);
        penyaringPanel.add(sampaiField);

        statusLabel.setText("Status");
        penyaringPanel.add(statusLabel);

        statusCombo.setModel(new javax.swing.DefaultComboBoxModel<>(StatusLaporan.values()));
        penyaringPanel.add(statusCombo);

        tampilkanButton.setText("Tampilkan");
        penyaringPanel.add(tampilkanButton);

        add(penyaringPanel, java.awt.BorderLayout.NORTH);

        bawahPanel.setLayout(new java.awt.BorderLayout());
        bawahPanel.add(ringkasanLabel, java.awt.BorderLayout.CENTER);

        tombolPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        eksporButton.setText("Ekspor CSV");
        tombolPanel.add(eksporButton);

        cetakButton.setText("Cetak");
        tombolPanel.add(cetakButton);

        bawahPanel.add(tombolPanel, java.awt.BorderLayout.EAST);

        add(bawahPanel, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel bawahPanel;
    private javax.swing.JButton cetakButton;
    private javax.swing.JTextField dariField;
    private javax.swing.JLabel dariLabel;
    private javax.swing.JButton eksporButton;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTabbedPane jenisLaporanTab;
    private javax.swing.JTable pembayaranTable;
    private javax.swing.JPanel penyaringPanel;
    private javax.swing.JTable rekapTable;
    private javax.swing.JLabel ringkasanLabel;
    private javax.swing.JTextField sampaiField;
    private javax.swing.JLabel sampaiLabel;
    private javax.swing.JComboBox<StatusLaporan> statusCombo;
    private javax.swing.JLabel statusLabel;
    private javax.swing.JButton tampilkanButton;
    private javax.swing.JPanel tombolPanel;
    // End of variables declaration//GEN-END:variables
}
