package vn.phongkham.quanlyphongkham.bacsi;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class BacSiRepository {

    private final JdbcClient jdbc;

    public BacSiRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<BacSi> timTatCa() {
        return jdbc.sql("""
                SELECT tk.ma, tk.ho_ten, hs.chuc_vu, hs.khoa
                FROM tai_khoan AS tk
                LEFT JOIN ho_so_bac_si AS hs ON hs.ma_bac_si = tk.ma
                WHERE tk.vai_tro = 'BAC_SI'
                ORDER BY tk.ho_ten, tk.ma
                """)
                .query((dong, soDong) -> new BacSi(
                        dong.getLong("ma"),
                        dong.getString("ho_ten"),
                        dong.getString("chuc_vu"),
                        dong.getString("khoa")))
                .list();
    }

    public void luuHoSo(long maBacSi, String chucVu, String khoa) {
        jdbc.sql("""
                INSERT INTO ho_so_bac_si (ma_bac_si, chuc_vu, khoa)
                VALUES (:ma, :chucVu, :khoa)
                ON DUPLICATE KEY UPDATE chuc_vu = :chucVu, khoa = :khoa
                """)
                .param("ma", maBacSi)
                .param("chucVu", chucVu.strip())
                .param("khoa", khoa.strip())
                .update();
    }

    public boolean tonTai(long maBacSi) {
        return jdbc.sql("""
                SELECT ma
                FROM tai_khoan
                WHERE ma = :maBacSi AND vai_tro = 'BAC_SI'
                """)
                .param("maBacSi", maBacSi)
                .query(Long.class)
                .optional()
                .isPresent();
    }

    public List<KhungGio> timKhungGioTrong(long maBacSi, LocalDate ngay, LocalDateTime bayGio) {
        return jdbc.sql("""
                SELECT kg.ma, kg.bat_dau_luc, kg.ket_thuc_luc
                FROM khung_gio_bac_si AS kg
                WHERE kg.ma_bac_si = :maBacSi
                  AND kg.bat_dau_luc >= :dauNgay
                  AND kg.bat_dau_luc < :dauNgayKeTiep
                  AND kg.bat_dau_luc > :bayGio
                  AND NOT EXISTS (
                      SELECT 1 FROM lich_kham AS lk
                      WHERE lk.ma_khung_gio_hieu_luc = kg.ma
                  )
                ORDER BY kg.bat_dau_luc
                """)
                .param("maBacSi", maBacSi)
                .param("dauNgay", ngay.atStartOfDay())
                .param("dauNgayKeTiep", ngay.plusDays(1).atStartOfDay())
                .param("bayGio", bayGio)
                .query((dong, soDong) -> new KhungGio(
                        dong.getLong("ma"),
                        dong.getObject("bat_dau_luc", LocalDateTime.class),
                        dong.getObject("ket_thuc_luc", LocalDateTime.class)))
                .list();
    }

    public record BacSi(long ma, String hoTen, String chucVu, String khoa) {}

    public record KhungGio(long ma, LocalDateTime batDauLuc, LocalDateTime ketThucLuc) {}
}
