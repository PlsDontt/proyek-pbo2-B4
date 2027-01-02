/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package id.ac.uniska.pbo2.koskosan.dao;

import id.ac.uniska.pbo2.koskosan.model.Pengguna;

/**
 *
 * @author ACER
 */
/** Kontrak akses data pengguna untuk login. */
public interface PenggunaDao {
    
    /** Mengembalikan pengguna jika username dan hash cocok, atau null jika tidak. */
    Pengguna cariDenganHash(String username, String hash);
    
}
