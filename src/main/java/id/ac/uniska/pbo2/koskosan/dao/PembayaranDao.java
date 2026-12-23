/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package id.ac.uniska.pbo2.koskosan.dao;

import id.ac.uniska.pbo2.koskosan.model.Pembayaran;
import java.time.YearMonth;
import java.util.List;

/**
 *
 * @author ACER
 */
public interface PembayaranDao {
    
    Pembayaran tambah(Pembayaran pembayaran);

    boolean sudahDibayar(int penghuniId, YearMonth bulan);

    /** Pembayaran terbaru lebih dulu, paling banyak sejumlah batas. */
    List<Pembayaran> terbaru(int batas);
    
}
