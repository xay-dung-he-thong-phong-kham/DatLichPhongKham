package vn.phongkham.quanlyphongkham.taikhoan;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Repository;

@Repository
public class TaiKhoanRepository implements UserDetailsService {

    private final JdbcClient jdbc;

    public TaiKhoanRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public PhienNguoiDung loadUserByUsername(String email) {
        return jdbc.sql("""
                SELECT ma, ho_ten, email, mat_khau_bam, vai_tro
                FROM tai_khoan WHERE email = :email AND mat_khau_bam IS NOT NULL
                """)
                .param("email", chuanHoaEmail(email))
                .query((rs, soDong) -> new PhienNguoiDung(
                        rs.getLong("ma"), rs.getString("ho_ten"), rs.getString("email"),
                        rs.getString("mat_khau_bam"), VaiTro.valueOf(rs.getString("vai_tro"))))
                .optional()
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản đăng nhập."));
    }

    public List<ThongTin> danhSach(VaiTro vaiTro) {
        return jdbc.sql("""
                SELECT ma, ho_ten, email FROM tai_khoan WHERE vai_tro = :vaiTro ORDER BY ho_ten, ma
                """)
                .param("vaiTro", vaiTro.name())
                .query((rs, soDong) -> new ThongTin(
                        rs.getLong("ma"), rs.getString("ho_ten"), rs.getString("email"), vaiTro))
                .list();
    }

    public boolean tonTai(long ma, VaiTro vaiTro) {
        return jdbc.sql("SELECT ma FROM tai_khoan WHERE ma = :ma AND vai_tro = :vaiTro")
                .param("ma", ma)
                .param("vaiTro", vaiTro.name())
                .query(Long.class)
                .optional()
                .isPresent();
    }

    public long tao(String hoTen, String email, String matKhauBam, VaiTro vaiTro) {
        GeneratedKeyHolder khoa = new GeneratedKeyHolder();
        jdbc.sql("""
                INSERT INTO tai_khoan (ho_ten, email, mat_khau_bam, vai_tro)
                VALUES (:hoTen, :email, :matKhauBam, :vaiTro)
                """)
                .param("hoTen", hoTen.strip())
                .param("email", chuanHoaEmail(email))
                .param("matKhauBam", matKhauBam)
                .param("vaiTro", vaiTro.name())
                .update(khoa, "ma");
        return Objects.requireNonNull(khoa.getKey(), "Không nhận được mã tài khoản vừa tạo.").longValue();
    }

    private static String chuanHoaEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    public record ThongTin(long ma, String hoTen, String email, VaiTro vaiTro) {}
}
