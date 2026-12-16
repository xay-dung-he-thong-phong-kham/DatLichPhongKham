package vn.phongkham.quanlyphongkham;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class QuanLyPhongKhamApplication {

    public static void main(String[] args) {
        SpringApplication.run(QuanLyPhongKhamApplication.class, args);
    }

    @Bean
    Clock dongHoPhongKham() {
        return Clock.system(ZoneId.of("Asia/Ho_Chi_Minh"));
    }
}
