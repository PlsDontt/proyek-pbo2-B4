/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.uniska.pbo2.koskosan.service;

import id.ac.uniska.pbo2.koskosan.dao.PenggunaDao;
import id.ac.uniska.pbo2.koskosan.model.Pengguna;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;

/**
 *
 * @author ACER
 */
/** Memeriksa username dan kata sandi memakai hash SHA-256. */
public class AutentikasiService {
    
    private final PenggunaDao dao;

    public AutentikasiService(PenggunaDao dao) {
        this.dao = dao;
    }

    public Pengguna login(String username, char[] kataSandi) throws LoginGagalException {
        if (username == null || username.isBlank() || kataSandi == null || kataSandi.length == 0) {
            throw new LoginGagalException("Username dan kata sandi wajib diisi.");
        }
        Pengguna pengguna = dao.cariDenganHash(username.trim(), hash(kataSandi));
        if (pengguna == null) {
            throw new LoginGagalException("Username atau kata sandi salah.");
        }
        return pengguna;
    }

    /** Hash SHA-256 heksadesimal, sama dengan SHA2(teks, 256) di MySQL. */
    public static String hash(char[] kataSandi) {
        ByteBuffer buffer = StandardCharsets.UTF_8.encode(CharBuffer.wrap(kataSandi));
        byte[] data = new byte[buffer.remaining()];
        buffer.get(data);
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(sha256.digest(data));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritma SHA-256 tidak tersedia", e);
        } finally {
            Arrays.fill(data, (byte) 0);
        }
    }
    
}
