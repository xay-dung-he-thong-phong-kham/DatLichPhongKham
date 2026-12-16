package vn.phongkham.quanlyphongkham.lichkham;

import static vn.phongkham.quanlyphongkham.lichkham.DuLieuLichKham.*;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import vn.phongkham.quanlyphongkham.taikhoan.PhienNguoiDung;

@RestController
@RequestMapping("/api")
public class LichKhamController {

    private final LichKhamRepository lichKham;
    private final LichKhamService xuLyLich;

    public LichKhamController(LichKhamRepository lichKham, LichKhamService xuLyLich) {
        this.lichKham = lichKham;
        this.xuLyLich = xuLyLich;
    }

    @GetMapping({"/benh-nhan/lich-kham", "/bac-si/lich-kham", "/quan-tri/lich-kham"})
    public List<LichKham> danhSach(@AuthenticationPrincipal PhienNguoiDung nguoiDung) {
        return lichKham.danhSach(nguoiDung);
    }

    @GetMapping("/lich-kham/{maLich}/ho-so")
    public HoSo hoSo(@PathVariable long maLich, @AuthenticationPrincipal PhienNguoiDung nguoiDung) {
        return lichKham.hoSo(maLich, nguoiDung)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hồ sơ khám."));
    }

    @PostMapping("/benh-nhan/lich-kham")
    @ResponseStatus(HttpStatus.CREATED)
    public MaMoi datLich(
            @Valid @RequestBody DatLich yeuCau, @AuthenticationPrincipal PhienNguoiDung nguoiDung) {
        return new MaMoi(xuLyLich.datLich(nguoiDung.ma(), yeuCau));
    }

    @PostMapping("/quan-tri/lich-kham")
    @ResponseStatus(HttpStatus.CREATED)
    public MaMoi datLichChoBenhNhan(@Valid @RequestBody DatLichChoBenhNhan yeuCau) {
        return new MaMoi(xuLyLich.datLich(yeuCau.maBenhNhan(), yeuCau.lichKham()));
    }

    @PostMapping({"/benh-nhan/lich-kham/{maLich}/huy", "/quan-tri/lich-kham/{maLich}/huy"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void huy(@PathVariable long maLich, @AuthenticationPrincipal PhienNguoiDung nguoiDung) {
        xuLyLich.huyLich(maLich, nguoiDung);
    }

    @PostMapping("/bac-si/lich-kham/{maLich}/hoan-thanh")
    public MaMoi hoanThanh(
            @PathVariable long maLich,
            @Valid @RequestBody HoanThanh yeuCau,
            @AuthenticationPrincipal PhienNguoiDung nguoiDung) {
        return new MaMoi(xuLyLich.hoanThanh(maLich, nguoiDung.ma(), yeuCau));
    }

    @PostMapping("/quan-tri/khung-gio")
    @ResponseStatus(HttpStatus.CREATED)
    public MaMoi themKhungGio(@Valid @RequestBody ThemKhungGio yeuCau) {
        return new MaMoi(xuLyLich.themKhungGio(yeuCau));
    }
}
