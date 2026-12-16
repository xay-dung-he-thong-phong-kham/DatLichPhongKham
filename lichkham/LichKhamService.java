package vn.phongkham.quanlyphongkham.lichkham;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import vn.phongkham.quanlyphongkham.lichkham.DuLieuLichKham.DatLich;
import vn.phongkham.quanlyphongkham.lichkham.DuLieuLichKham.HoanThanh;
import vn.phongkham.quanlyphongkham.lichkham.DuLieuLichKham.LichDeXuLy;
import vn.phongkham.quanlyphongkham.lichkham.DuLieuLichKham.ThemKhungGio;
import vn.phongkham.quanlyphongkham.lichkham.DuLieuLichKham.TrangThai;
import vn.phongkham.quanlyphongkham.taikhoan.PhienNguoiDung;
import vn.phongkham.quanlyphongkham.taikhoan.TaiKhoanRepository;
import vn.phongkham.quanlyphongkham.taikhoan.VaiTro;

@Service
public class LichKhamService {

    private final LichKhamRepository lichKham;
    private final TaiKhoanRepository taiKhoan;
    private final Clock dongHo;

    public LichKhamService(LichKhamRepository lichKham, TaiKhoanRepository taiKhoan, Clock dongHo) {
        this.lichKham = lichKham;
        this.taiKhoan = taiKhoan;
        this.dongHo = dongHo;
    }

    @Transactional
    public long datLich(long maBenhNhan, DatLich yeuCau) {
        if (!taiKhoan.tonTai(maBenhNhan, VaiTro.BENH_NHAN)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy bệnh nhân.");
        }
        LocalDateTime gioKham = lichKham.gioCuaKhung(yeuCau.maKhungGio())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy khung giờ."));
        LocalDateTime hienTai = LocalDateTime.now(dongHo);
        if (!gioKham.isAfter(hienTai)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Khung giờ này đã qua.");
        }

        try {
            // Khóa duy nhất trong MySQL chặn hai lượt đặt trùng, kể cả khi gửi cùng lúc.
            return lichKham.taoLich(yeuCau, maBenhNhan, gioKham);
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Khung giờ đã có người đặt hoặc bệnh nhân có lịch khám cùng giờ.", ex);
        }
    }

    @Transactional
    public void huyLich(long maLich, PhienNguoiDung nguoiDung) {
        LichDeXuLy lich = khoaLich(maLich);
        if (nguoiDung.vaiTro() == VaiTro.BENH_NHAN && nguoiDung.ma() != lich.maBenhNhan()) {
            throw khongTimThayLich();
        }
        kiemTraDaDat(lich);
        if (!lich.batDauLuc().isAfter(LocalDateTime.now(dongHo))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Chỉ hủy được trước giờ khám.");
        }

        lichKham.capNhatTrangThai(maLich, TrangThai.DA_HUY);
    }

    @Transactional
    public long hoanThanh(long maLich, long maBacSi, HoanThanh yeuCau) {
        LichDeXuLy lich = khoaLich(maLich);
        if (lich.maBacSi() != maBacSi) {
            throw khongTimThayLich();
        }
        kiemTraDaDat(lich);
        if (lich.batDauLuc().isAfter(LocalDateTime.now(dongHo))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Lịch hẹn chưa đến giờ khám.");
        }

        // Nếu lưu đơn thuốc lỗi, giao dịch sẽ hoàn tác cả hồ sơ và trạng thái lịch.
        long maHoSo = lichKham.taoHoSo(maLich, yeuCau);
        if (yeuCau.donThuoc() != null && !yeuCau.donThuoc().isEmpty()) {
            lichKham.taoDonThuoc(maHoSo, yeuCau.donThuoc());
        }
        lichKham.capNhatTrangThai(maLich, TrangThai.DA_HOAN_THANH);
        return maHoSo;
    }

    public long themKhungGio(ThemKhungGio yeuCau) {
        LocalDateTime gio = yeuCau.batDauLuc();
        if (!gio.isAfter(LocalDateTime.now(dongHo)) || gio.getYear() >= 9999) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chọn khung giờ trong tương lai.");
        }
        if (gio.getMinute() % 30 != 0 || gio.getSecond() != 0 || gio.getNano() != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Khung giờ phải bắt đầu vào phút 00 hoặc 30.");
        }
        if (!taiKhoan.tonTai(yeuCau.maBacSi(), VaiTro.BAC_SI)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy bác sĩ.");
        }

        try {
            return lichKham.taoKhungGio(yeuCau);
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bác sĩ đã có khung giờ này.", ex);
        }
    }

    private LichDeXuLy khoaLich(long maLich) {
        return lichKham.khoaLich(maLich).orElseThrow(LichKhamService::khongTimThayLich);
    }

    private static void kiemTraDaDat(LichDeXuLy lich) {
        if (lich.trangThai() != TrangThai.DA_DAT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Lịch đã hủy hoặc đã hoàn thành.");
        }
    }

    private static ResponseStatusException khongTimThayLich() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy lịch khám.");
    }
}
