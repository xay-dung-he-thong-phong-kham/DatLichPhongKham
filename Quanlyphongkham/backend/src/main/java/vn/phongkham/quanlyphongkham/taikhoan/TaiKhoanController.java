package vn.phongkham.quanlyphongkham.taikhoan;

import java.nio.charset.StandardCharsets;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import vn.phongkham.quanlyphongkham.bacsi.BacSiRepository;

@RestController
@RequestMapping("/api")
public class TaiKhoanController {

    private final TaiKhoanRepository taiKhoan;
    private final PasswordEncoder maHoa;
    private final BacSiRepository bacSi;

    public TaiKhoanController(TaiKhoanRepository taiKhoan, PasswordEncoder maHoa, BacSiRepository bacSi) {
        this.taiKhoan = taiKhoan;
        this.maHoa = maHoa;
        this.bacSi = bacSi;
    }

    @GetMapping("/xac-thuc/csrf")
    public MaXacThuc csrf(CsrfToken token) {
        return new MaXacThuc(token.getHeaderName(), token.getToken());
    }

    @GetMapping("/tai-khoan/toi")
    public TaiKhoanRepository.ThongTin toi(@AuthenticationPrincipal PhienNguoiDung phien) {
        return new TaiKhoanRepository.ThongTin(phien.ma(), phien.hoTen(), phien.getUsername(), phien.vaiTro());
    }

    @PostMapping("/xac-thuc/dang-ky")
    @ResponseStatus(HttpStatus.CREATED)
    public void dangKy(@Valid @RequestBody ThongTinTao yeuCau) {
        taoTaiKhoan(yeuCau, VaiTro.BENH_NHAN);
    }

    @GetMapping("/quan-tri/tai-khoan")
    public List<TaiKhoanRepository.ThongTin> danhSach(@RequestParam VaiTro vaiTro) {
        kiemTraVaiTro(vaiTro);
        return taiKhoan.danhSach(vaiTro);
    }

    @PostMapping("/quan-tri/tai-khoan")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public void tao(@Valid @RequestBody ThemTaiKhoan yeuCau) {
        kiemTraVaiTro(yeuCau.vaiTro());
        HoSoBacSi hoSo = yeuCau.hoSo();
        if (hoSo != null && yeuCau.vaiTro() != VaiTro.BAC_SI) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chỉ tài khoản bác sĩ mới có chức vụ và khoa.");
        }
        long ma = taoTaiKhoan(yeuCau.thongTin(), yeuCau.vaiTro());
        if (hoSo != null) {
            bacSi.luuHoSo(ma, hoSo.chucVu(), hoSo.khoa());
        }
    }

    @PutMapping("/quan-tri/bac-si/{ma}/ho-so")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void suaHoSoBacSi(@PathVariable long ma, @Valid @RequestBody HoSoBacSi hoSo) {
        if (!bacSi.tonTai(ma)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy bác sĩ.");
        }
        bacSi.luuHoSo(ma, hoSo.chucVu(), hoSo.khoa());
    }

    private long taoTaiKhoan(ThongTinTao yeuCau, VaiTro vaiTro) {
        if (yeuCau.matKhau().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mật khẩu dài tối đa 72 byte UTF-8.");
        }
        try {
            return taiKhoan.tao(yeuCau.hoTen(), yeuCau.email(), maHoa.encode(yeuCau.matKhau()), vaiTro);
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email này đã được sử dụng.", ex);
        }
    }

    private static void kiemTraVaiTro(VaiTro vaiTro) {
        if (vaiTro == VaiTro.QUAN_TRI) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hãy chọn vai trò bác sĩ hoặc bệnh nhân.");
        }
    }

    public record MaXacThuc(String header, String token) {}

    public record ThongTinTao(
            @NotBlank(message = "Nhập họ tên.")
            @Size(max = 120, message = "Họ tên dài tối đa 120 ký tự.") String hoTen,
            @NotBlank(message = "Nhập email.")
            @Email(message = "Email chưa đúng định dạng.")
            @Size(max = 254, message = "Email quá dài.") String email,
            @NotBlank(message = "Nhập mật khẩu.")
            @Size(min = 8, max = 72, message = "Dùng mật khẩu từ 8 đến 72 ký tự.") String matKhau) {}

    public record ThemTaiKhoan(
            @NotNull(message = "Chọn vai trò.") VaiTro vaiTro,
            @NotNull(message = "Nhập thông tin tài khoản.") @Valid ThongTinTao thongTin,
            @Valid HoSoBacSi hoSo) {}

    public record HoSoBacSi(
            @NotBlank(message = "Nhập chức vụ.") @Size(max = 120) String chucVu,
            @NotBlank(message = "Nhập khoa.") @Size(max = 120) String khoa) {}
}
