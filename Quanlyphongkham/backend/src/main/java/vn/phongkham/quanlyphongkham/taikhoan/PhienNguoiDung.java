package vn.phongkham.quanlyphongkham.taikhoan;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

public class PhienNguoiDung extends User {

    private final long ma;
    private final String hoTen;
    private final VaiTro vaiTro;

    PhienNguoiDung(long ma, String hoTen, String email, String matKhauBam, VaiTro vaiTro) {
        super(email, matKhauBam, List.of(new SimpleGrantedAuthority("ROLE_" + vaiTro.name())));
        this.ma = ma;
        this.hoTen = hoTen;
        this.vaiTro = vaiTro;
    }

    public long ma() {
        return ma;
    }

    public String hoTen() {
        return hoTen;
    }

    public VaiTro vaiTro() {
        return vaiTro;
    }
}
