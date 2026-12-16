package vn.phongkham.quanlyphongkham.lichkham;

import static vn.phongkham.quanlyphongkham.lichkham.DuLieuLichKham.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import vn.phongkham.quanlyphongkham.taikhoan.PhienNguoiDung;

@Repository
public class LichKhamRepository {

    private static final String BANG_LICH_KHAM = """
            FROM lich_kham lk
            JOIN khung_gio_bac_si kg ON kg.ma = lk.ma_khung_gio
            JOIN tai_khoan bs ON bs.ma = kg.ma_bac_si
            JOIN tai_khoan bn ON bn.ma = lk.ma_benh_nhan
            LEFT JOIN ho_so_kham hs ON hs.ma_lich_kham = lk.ma
            LEFT JOIN don_thuoc dt ON dt.ma_ho_so_kham = hs.ma
            """;

    private final JdbcClient jdbc;

    public LichKhamRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<LichKham> danhSach(PhienNguoiDung nguoiDung) {
        return theoPhamVi("""
                SELECT lk.ma, kg.ma_bac_si, lk.ma_benh_nhan, bs.ho_ten AS ten_bac_si,
                       bn.ho_ten AS ten_benh_nhan, kg.bat_dau_luc, kg.ket_thuc_luc,
                       lk.ly_do_kham, lk.trang_thai, hs.ma AS ma_ho_so, dt.ma AS ma_don_thuoc
                """ + BANG_LICH_KHAM, nguoiDung, " ORDER BY kg.bat_dau_luc DESC, lk.ma DESC")
                .query((rs, soDong) -> new LichKham(
                        rs.getLong("ma"), rs.getLong("ma_bac_si"), rs.getLong("ma_benh_nhan"),
                        rs.getString("ten_bac_si"), rs.getString("ten_benh_nhan"),
                        rs.getObject("bat_dau_luc", LocalDateTime.class),
                        rs.getObject("ket_thuc_luc", LocalDateTime.class), rs.getString("ly_do_kham"),
                        TrangThai.valueOf(rs.getString("trang_thai")),
                        rs.getObject("ma_ho_so", Long.class), rs.getObject("ma_don_thuoc", Long.class)))
                .list();
    }

    public Optional<HoSo> hoSo(long maLich, PhienNguoiDung nguoiDung) {
        Optional<HoSo> ketQua = theoPhamVi("""
                SELECT hs.ma, bs.ho_ten AS ten_bac_si, bn.ho_ten AS ten_benh_nhan,
                       kg.bat_dau_luc, hs.chan_doan, hs.ghi_chu, dt.ma AS ma_don_thuoc
                """ + BANG_LICH_KHAM, nguoiDung,
                " AND lk.ma = :maLich AND hs.ma IS NOT NULL AND lk.trang_thai = 'DA_HOAN_THANH'")
                .param("maLich", maLich)
                .query((rs, soDong) -> new HoSo(
                        rs.getLong("ma"), maLich, rs.getString("ten_bac_si"), rs.getString("ten_benh_nhan"),
                        rs.getObject("bat_dau_luc", LocalDateTime.class), rs.getString("chan_doan"),
                        rs.getString("ghi_chu"), rs.getObject("ma_don_thuoc", Long.class), List.of()))
                .optional();
        if (ketQua.isEmpty()) {
            return Optional.empty();
        }

        HoSo hoSo = ketQua.get();
        List<MucThuoc> donThuoc = mucThuoc(hoSo.maDonThuoc());
        return Optional.of(new HoSo(hoSo.ma(), maLich, hoSo.tenBacSi(), hoSo.tenBenhNhan(),
                hoSo.batDauLuc(), hoSo.chanDoan(), hoSo.ghiChu(), hoSo.maDonThuoc(), donThuoc));
    }

    private JdbcClient.StatementSpec theoPhamVi(String sql, PhienNguoiDung nguoiDung, String phanCuoi) {
        // Phạm vi xem lịch áp dụng cả khi lấy danh sách và khi mở hồ sơ.
        return switch (nguoiDung.vaiTro()) {
            case BENH_NHAN -> jdbc.sql(sql + " WHERE lk.ma_benh_nhan = :ma " + phanCuoi)
                    .param("ma", nguoiDung.ma());
            case BAC_SI -> jdbc.sql(sql + " WHERE kg.ma_bac_si = :ma " + phanCuoi)
                    .param("ma", nguoiDung.ma());
            case QUAN_TRI -> jdbc.sql(sql + " WHERE 1 = 1 " + phanCuoi);
        };
    }

    public Optional<LocalDateTime> gioCuaKhung(long maKhungGio) {
        return jdbc.sql("""
                SELECT kg.bat_dau_luc
                FROM khung_gio_bac_si kg JOIN tai_khoan bs ON bs.ma = kg.ma_bac_si
                WHERE kg.ma = :ma AND bs.vai_tro = 'BAC_SI'
                """)
                .param("ma", maKhungGio)
                .query((rs, soDong) -> rs.getObject(1, LocalDateTime.class))
                .optional();
    }

    // Khóa lịch trong lúc đổi trạng thái để yêu cầu hủy và hoàn thành không ghi đè nhau.
    public Optional<LichDeXuLy> khoaLich(long maLich) {
        return jdbc.sql("""
                SELECT lk.ma, kg.ma_bac_si, lk.ma_benh_nhan, lk.trang_thai, kg.bat_dau_luc
                FROM lich_kham lk JOIN khung_gio_bac_si kg ON kg.ma = lk.ma_khung_gio
                WHERE lk.ma = :maLich FOR UPDATE OF lk
                """)
                .param("maLich", maLich)
                .query((rs, soDong) -> new LichDeXuLy(rs.getLong("ma"), rs.getLong("ma_bac_si"),
                        rs.getLong("ma_benh_nhan"), rs.getObject("bat_dau_luc", LocalDateTime.class),
                        TrangThai.valueOf(rs.getString("trang_thai"))))
                .optional();
    }

    public long taoLich(DatLich yeuCau, long maBenhNhan, LocalDateTime gioKham) {
        return chenLayMa(jdbc.sql("""
                INSERT INTO lich_kham (ma_khung_gio, bat_dau_luc, ma_benh_nhan, ly_do_kham)
                VALUES (:maKhungGio, :gioKham, :maBenhNhan, :lyDo)
                """)
                .param("maKhungGio", yeuCau.maKhungGio())
                .param("gioKham", gioKham)
                .param("maBenhNhan", maBenhNhan)
                .param("lyDo", yeuCau.lyDoKham()));
    }

    public long taoKhungGio(ThemKhungGio yeuCau) {
        return chenLayMa(jdbc.sql("""
                INSERT INTO khung_gio_bac_si (ma_bac_si, bat_dau_luc) VALUES (:maBacSi, :gioKham)
                """)
                .param("maBacSi", yeuCau.maBacSi())
                .param("gioKham", yeuCau.batDauLuc()));
    }

    public long taoHoSo(long maLich, HoanThanh thongTin) {
        return chenLayMa(jdbc.sql("""
                INSERT INTO ho_so_kham (ma_lich_kham, chan_doan, ghi_chu)
                VALUES (:maLich, :chanDoan, :ghiChu)
                """)
                .param("maLich", maLich)
                .param("chanDoan", thongTin.chanDoan().strip())
                .param("ghiChu", thongTin.ghiChu()));
    }

    public void taoDonThuoc(long maHoSo, List<MucThuoc> cacMuc) {
        long maDon = chenLayMa(jdbc.sql("INSERT INTO don_thuoc (ma_ho_so_kham) VALUES (:maHoSo)")
                .param("maHoSo", maHoSo));
        for (MucThuoc muc : cacMuc) {
            jdbc.sql("""
                    INSERT INTO chi_tiet_don_thuoc (ma_don_thuoc, ten_thuoc, lieu_dung, tan_suat, so_ngay, huong_dan)
                    VALUES (:maDon, :ten, :lieu, :tanSuat, :soNgay, :huongDan)
                    """)
                    .param("maDon", maDon).param("ten", muc.tenThuoc().strip())
                    .param("lieu", muc.lieuDung().strip()).param("tanSuat", muc.tanSuat().strip())
                    .param("soNgay", muc.soNgay()).param("huongDan", muc.huongDan())
                    .update();
        }
    }

    public void capNhatTrangThai(long maLich, TrangThai trangThai) {
        jdbc.sql("UPDATE lich_kham SET trang_thai = :trangThai WHERE ma = :maLich")
                .param("trangThai", trangThai.name())
                .param("maLich", maLich)
                .update();
    }

    private List<MucThuoc> mucThuoc(Long maDon) {
        if (maDon == null) {
            return List.of();
        }
        return jdbc.sql("""
                SELECT ten_thuoc, lieu_dung, tan_suat, so_ngay, huong_dan
                FROM chi_tiet_don_thuoc WHERE ma_don_thuoc = :maDon ORDER BY ma
                """)
                .param("maDon", maDon)
                .query((rs, soDong) -> new MucThuoc(rs.getString("ten_thuoc"), rs.getString("lieu_dung"),
                        rs.getString("tan_suat"), rs.getInt("so_ngay"), rs.getString("huong_dan")))
                .list();
    }

    private static long chenLayMa(JdbcClient.StatementSpec cauLenh) {
        GeneratedKeyHolder khoa = new GeneratedKeyHolder();
        cauLenh.update(khoa, "ma");
        return Objects.requireNonNull(khoa.getKey(), "MySQL không trả về mã sau khi thêm bản ghi.").longValue();
    }
}
