/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.uniska.pbo2.koskosan.service;

import id.ac.uniska.pbo2.koskosan.dao.PenggunaDao;
import id.ac.uniska.pbo2.koskosan.model.Pengguna;
import id.ac.uniska.pbo2.koskosan.model.Peran;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 *
 * @author ACER
 */
class AutentikasiServiceTest {
    
    /** Nilai baku SHA-256 untuk teks "abc". */
    private static final String HASH_ABC =
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";

    private AutentikasiService service;

    @BeforeEach
    void siapkan() {
        String hashPemilik = AutentikasiService.hash("pemilik123".toCharArray());
        PenggunaDao daoPalsu = (username, hash) ->
                username.equals("pemilik") && hash.equals(hashPemilik)
                        ? new Pengguna(1, "pemilik", hash, Peran.PEMILIK) : null;
        service = new AutentikasiService(daoPalsu);
    }

    @Test
    void hashSesuaiStandarSha256() {
        assertEquals(HASH_ABC, AutentikasiService.hash("abc".toCharArray()));
    }

    @Test
    void loginBerhasilDenganSpasiDiUsername() throws LoginGagalException {
        Pengguna pengguna = service.login(" pemilik ", "pemilik123".toCharArray());
        assertEquals(Peran.PEMILIK, pengguna.peran());
    }

    @Test
    void kataSandiSalahDitolak() {
        LoginGagalException e = assertThrows(LoginGagalException.class,
                () -> service.login("pemilik", "salah".toCharArray()));
        assertEquals("Username atau kata sandi salah.", e.getMessage());
    }

    @Test
    void isianKosongDitolak() {
        assertThrows(LoginGagalException.class, () -> service.login("", new char[0]));
        assertThrows(LoginGagalException.class, () -> service.login("pemilik", new char[0]));
    }
    
}
