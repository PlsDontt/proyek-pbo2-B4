/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.uniska.pbo2.koskosan.controller;

import id.ac.uniska.pbo2.koskosan.dao.DataAksesException;
import id.ac.uniska.pbo2.koskosan.model.Pengguna;
import id.ac.uniska.pbo2.koskosan.service.AutentikasiService;
import id.ac.uniska.pbo2.koskosan.service.LoginGagalException;
import id.ac.uniska.pbo2.koskosan.view.DialogLogin;
import java.util.Arrays;

/**
 *
 * @author ACER
 */
/** Mengatur proses login: batas percobaan, pesan kesalahan, dan hasil login. */
public class LoginController {
    
    private static final int BATAS_PERCOBAAN = 3;

    private final AutentikasiService service;
    private final DialogLogin view;
    private Pengguna pengguna;
    private int percobaan;

    public LoginController(AutentikasiService service, DialogLogin view) {
        this.service = service;
        this.view = view;

        view.getMasukButton().addActionListener(e -> masuk());
        view.getRootPane().setDefaultButton(view.getMasukButton());
    }

    /** Menampilkan dialog. Mengembalikan null jika login dibatalkan atau gagal. */
    public Pengguna tampilkan() {
        view.setModal(true);
        view.setLocationRelativeTo(null);
        view.setVisible(true);
        return pengguna;
    }

    private void masuk() {
        String username = view.getUsername();
        char[] kataSandi = view.getKataSandi();

        try {
            pengguna = service.login(username, kataSandi);
            view.dispose();
        } catch (LoginGagalException e) {
            // Isian yang masih kosong tidak dihitung sebagai percobaan
            if (!username.isEmpty() && kataSandi.length > 0) {
                percobaan++;
            }
            tolak(e.getMessage());
        } catch (DataAksesException e) {
            view.tampilkanKesalahan(e.getMessage() + "\nPastikan MySQL sudah dijalankan.");
        } finally {
            Arrays.fill(kataSandi, '\0');
            view.kosongkanKataSandi();
        }
    }

    private void tolak(String pesan) {
        if (percobaan >= BATAS_PERCOBAAN) {
            view.tampilkanKesalahan("Login gagal 3 kali. Aplikasi ditutup.");
            view.dispose();
        } else {
            view.tampilkanPesan(pesan);
        }
    }
    
}
