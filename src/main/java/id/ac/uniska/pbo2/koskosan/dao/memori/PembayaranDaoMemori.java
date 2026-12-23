/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.uniska.pbo2.koskosan.dao.memori;

import id.ac.uniska.pbo2.koskosan.dao.PembayaranDao;
import id.ac.uniska.pbo2.koskosan.model.Pembayaran;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 *
 * @author ACER
 */
/** Implementasi PembayaranDao di memori, dipakai untuk unit test. */
public class PembayaranDaoMemori implements PembayaranDao {
    
    private final List<Pembayaran> daftar = new ArrayList<>();
    private int idTerakhir = 0;

    @Override
    public Pembayaran tambah(Pembayaran pembayaran) {
        idTerakhir++;
        Pembayaran salinan = pembayaran.denganId(idTerakhir);
        daftar.add(salinan);
        return salinan;
    }
    
    @Override
    public boolean sudahDibayar(int penghuniId, YearMonth bulan) {
        for (Pembayaran p : daftar) {
            if (p.penghuniId() == penghuniId && p.bulanTagihan().equals(bulan)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<Pembayaran> terbaru(int batas) {
        List<Pembayaran> hasil = new ArrayList<>(daftar);
        hasil.sort(Comparator.comparing(Pembayaran::tanggalBayar).thenComparing(Pembayaran::id).reversed());
        return hasil.size() > batas ? new ArrayList<>(hasil.subList(0, batas)) : hasil;
    }
    
}
