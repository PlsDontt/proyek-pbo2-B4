/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.uniska.pbo2.koskosan.service;

/**
 *
 * @author ACER
 */
/** Login ditolak karena isian kosong atau username dan kata sandi tidak cocok. */
public class LoginGagalException extends Exception {
    
    public LoginGagalException(String pesan) {
        super(pesan);
    }
    
}
