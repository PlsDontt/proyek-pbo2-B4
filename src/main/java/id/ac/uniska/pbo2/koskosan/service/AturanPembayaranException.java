/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.uniska.pbo2.koskosan.service;

/**
 *
 * @author ACER
 */
/** Pelanggaran aturan pencatatan pembayaran. Checked agar pemanggil wajib menanganinya. */
public class AturanPembayaranException extends Exception {
    
    public AturanPembayaranException(String pesan) {
        super(pesan);
    }
    
}
