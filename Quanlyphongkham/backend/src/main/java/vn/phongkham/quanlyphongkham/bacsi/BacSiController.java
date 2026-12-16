package vn.phongkham.quanlyphongkham.bacsi;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/doctors")
public class BacSiController {

    private final BacSiRepository bacSiRepository;
    private final Clock dongHo;

    public BacSiController(BacSiRepository bacSiRepository, Clock dongHo) {
        this.bacSiRepository = bacSiRepository;
        this.dongHo = dongHo;
    }

    @GetMapping
    public List<BacSiRepository.BacSi> danhSachBacSi() {
        return bacSiRepository.timTatCa();
    }

    @GetMapping("/{maBacSi}/slots")
    public List<BacSiRepository.KhungGio> khungGioTrong(
            @PathVariable long maBacSi,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngay) {
        if (!bacSiRepository.tonTai(maBacSi)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy bác sĩ.");
        }

        LocalDateTime bayGio = LocalDateTime.now(dongHo);
        if (ngay.isBefore(bayGio.toLocalDate())) {
            return List.of();
        }
        if (ngay.getYear() >= 9999) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ngày khám nằm ngoài phạm vi hỗ trợ.");
        }

        return bacSiRepository.timKhungGioTrong(maBacSi, ngay, bayGio);
    }
}
