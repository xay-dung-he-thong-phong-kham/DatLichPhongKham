package vn.phongkham.quanlyphongkham;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class LoiDuLieuControllerAdvice {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail duLieuKhongHopLe(MethodArgumentNotValidException ex) {
        var loi = ex.getBindingResult().getFieldError();
        String chiTiet = loi != null ? loi.getDefaultMessage() : "Dữ liệu nhập chưa hợp lệ.";
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, chiTiet);
    }
}
