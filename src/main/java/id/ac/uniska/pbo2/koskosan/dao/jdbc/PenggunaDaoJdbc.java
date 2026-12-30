/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.uniska.pbo2.koskosan.dao.jdbc;

import id.ac.uniska.pbo2.koskosan.config.Database;
import id.ac.uniska.pbo2.koskosan.dao.DataAksesException;
import id.ac.uniska.pbo2.koskosan.dao.PenggunaDao;
import id.ac.uniska.pbo2.koskosan.model.Pengguna;
import id.ac.uniska.pbo2.koskosan.model.Peran;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *
 * @author ACER
 */
/** Implementasi PenggunaDao dengan MySQL. */
public class PenggunaDaoJdbc implements PenggunaDao {
    
    @Override
    public Pengguna cariDenganHash(String username, String hash) {
        String sql = "SELECT id, username, kata_sandi_hash, peran FROM pengguna "
                + "WHERE username = ? AND kata_sandi_hash = ?";
        try (Connection conn = Database.buka();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hash);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Pengguna(rs.getInt("id"), rs.getString("username"),
                        rs.getString("kata_sandi_hash"),
                        Peran.valueOf(rs.getString("peran")));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Data pengguna gagal dibaca.", e);
        }
    }
    
}
