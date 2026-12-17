package vn.phongkham.quanlyphongkham.lichkham;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public final class  DuLieuLichKham {

    private DuLieuLichKham() {}

    public enum TrangThai {
        DA_DAT, DA_HOAN_THANH, DA_HUY
    }

    public record LichKham(long ma, long maBacSi, long maBenhNhan, String tenBacSi,
                           String tenBenhNhan, LocalDateTime batDauLuc, LocalDateTime ketThucLuc,
                           String lyDoKham, TrangThai trangThai, Long maHoSo, Long maDonThuoc) {}

    public record LichDeXuLy(long ma, long maBacSi, long maBenhNhan,
                            LocalDateTime batDauLuc, TrangThai trangThai) {}

    public record HoSo(long ma, long maLichKham, String tenBacSi, String tenBenhNhan,
                       LocalDateTime batDauLuc, String chanDoan, String ghiChu,
                       Long maDonThuoc, List<MucThuoc> donThuoc) {}

    public record DatLich(
            @NotNull(message = "Chọn một khung giờ khám.") @Positive Long maKhungGio,
            @Size(max = 500, message = "Lý do khám dài tối đa 500 ký tự.") String lyDoKham) {}

    public record DatLichChoBenhNhan(
            @NotNull(message = "Chọn bệnh nhân.") @Positive Long maBenhNhan,
            @NotNull(message = "Nhập thông tin đặt lịch.") @Valid DatLich lichKham) {}

    public record ThemKhungGio(
            @NotNull(message = "Chọn bác sĩ.") @Positive Long maBacSi,
            @NotNull(message = "Chọn ngày và giờ khám.") LocalDateTime batDauLuc) {}

    public record HoanThanh(
            @NotBlank(message = "Nhập chẩn đoán.")
            @Size(max = 500, message = "Chẩn đoán dài tối đa 500 ký tự.") String chanDoan,
            @Size(max = 5000, message = "Ghi chú dài tối đa 5000 ký tự.") String ghiChu,
            @Size(max = 20, message = "Mỗi đơn thuốc có tối đa 20 mục.")
            List<@NotNull @Valid MucThuoc> donThuoc) {}

    public record MucThuoc(
            @NotBlank(message = "Nhập tên thuốc.") @Size(max = 200) String tenThuoc,
            @NotBlank(message = "Nhập liều dùng.") @Size(max = 100) String lieuDung,
            @NotBlank(message = "Nhập tần suất.") @Size(max = 100) String tanSuat,
            @NotNull(message = "Nhập số ngày dùng thuốc.") @Positive @Max(65535) Integer soNgay,
            @Size(max = 500) String huongDan) {}

    public record MaMoi(long ma) {}
}
