package id.ac.uniska.pbo2.koskosan.model;

/** Pilihan penyaring status pada laporan pembayaran. */
public enum StatusLaporan {
    SEMUA("Semua status"),
    TEPAT_WAKTU("Tepat Waktu"),
    TERLAMBAT("Terlambat");

    private final String label;

    StatusLaporan(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
