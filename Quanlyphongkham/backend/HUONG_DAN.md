# ClinicCare – Quản lý phòng khám

Đồ án môn Phát triển Web Backend. Người bệnh đặt lịch, bác sĩ lưu kết quả khám, Admin quản lý tài khoản và tạo khung giờ.

## Chạy trên máy đang làm đồ án

1. Mở dự án trong IntelliJ IDEA và dùng JDK 17.
2. Nếu MySQL ClinicCare chưa chạy, mở PowerShell và chạy lệnh dưới đây. Kết nối **Quản lý phòng khám** trong Workbench dùng địa chỉ 127.0.0.1, cổng 3307, tài khoản MySQL cliniccare_app và schema quan_ly_phong_kham.

       & 'D:\ClinicCare-MySQL\Mo-MySQL.ps1'

3. Kiểm tra tệp src/main/resources/application.properties trong backend. Ba dòng spring.datasource.url, spring.datasource.username và spring.datasource.password là thông tin kết nối MySQL của máy.
4. Chạy **QuanLyPhongKhamApplication**. Trong IntelliJ, bật Preview của file này rồi bấm [Mở ClinicCare](http://127.0.0.1:8080/).

Dữ liệu của đồ án nằm trên MySQL. Để chạy trên máy khác, dùng **Server → Data Export** trong Workbench để xuất schema từ máy đang có dữ liệu, rồi dùng **Server → Data Import** trên máy mới. Trong backend, tạo tệp src/main/resources/application.properties với nội dung dưới đây và điền tài khoản MySQL trên máy đó.

    server.address=127.0.0.1
    server.servlet.session.timeout=30m
    server.servlet.session.cookie.same-site=lax
    spring.datasource.url=jdbc:mysql://127.0.0.1:3307/quan_ly_phong_kham?sslMode=REQUIRED
    spring.datasource.username=TEN_TAI_KHOAN_MYSQL
    spring.datasource.password=MAT_KHAU_MYSQL
    spring.mvc.problemdetails.enabled=true

Đổi cổng và schema trong URL theo MySQL của máy mới. Git bỏ qua application.properties vì tệp này chứa mật khẩu riêng.

## Tài khoản để chạy thử

| Vai trò | Họ tên | Email |
|---|---|---|
| Admin | Admin | `admin@example.test` |
| Bác sĩ | Võ Đức Khánh | `khanh@example.test` |
| Bác sĩ | Đặng Hà An | `an@example.test` |
| Bác sĩ | Nguyễn Minh Quân | `quan@example.test` |
| Bác sĩ | Trần Thảo Vy | `vy@example.test` |
| Bác sĩ | Lê Hoàng Phúc | `phuc@example.test` |
| Bác sĩ | Phạm Ngọc Mai | `mai@example.test` |
| Bệnh nhân | Bùi Minh Anh | `anh@example.test` |
| Bệnh nhân | Hồ Gia Huy | `huy@example.test` |
| Bệnh nhân | Ngô Bảo Trâm | `tram@example.test` |
| Bệnh nhân | Dương Nhật Nam | `nam@example.test` |
| Bệnh nhân | Mai Hồng Nhung | `nhung@example.test` |
| Bệnh nhân | Đỗ Quốc Minh | `minh@example.test` |

Mật khẩu chung của các tài khoản demo trên web là `2026`.

Đăng nhập bằng `anh@example.test`, `huy@example.test` hoặc `tram@example.test`. Mỗi tài khoản có sẵn một lịch đã đặt và một lịch đã hủy. Mở **Tổng quan → Thông báo lịch khám** để xem hai trạng thái, hoặc mở **Lịch khám** để xem chi tiết.

## Tìm mã nguồn ở đâu

| Phần | Thư mục hoặc file | Công việc |
|---|---|---|
| API | Các file `Controller` trong `src/main/java` | Nhận yêu cầu từ trình duyệt, kiểm tra dữ liệu gửi lên và trả kết quả |
| Xử lý lịch | `lichkham/LichKhamService.java` | Kiểm tra giờ, quyền và trạng thái trước khi thay đổi lịch |
| Kết nối dữ liệu | Các file `Repository` | Chạy câu lệnh SQL bằng `JdbcClient` |
| Giao diện | `src/main/resources/static` | `index.html` là trang chính, `phong-kham.css` định dạng, `phong-kham.js` gọi API và hiển thị dữ liệu |
| Cơ sở dữ liệu | Schema quan_ly_phong_kham trong MySQL Workbench | Xem bảng, ràng buộc và dữ liệu chạy thử |

Mở **SCHEMAS → quan_ly_phong_kham → Tables** trong Workbench để xem các bảng. `tai_khoan` lưu tên và vai trò. `ho_so_bac_si` lưu chức vụ và khoa. `khung_gio_bac_si` là giờ bác sĩ có thể nhận khám, còn `lich_kham` ghi nhận bệnh nhân đã đặt giờ đó. Sau khi khám, `ho_so_kham` lưu kết quả. Nếu có thuốc, `don_thuoc` và `chi_tiet_don_thuoc` lưu đơn và từng mục thuốc.

## Hai luồng trình bày

1. **Đặt lịch.** Đăng nhập bệnh nhân, chọn bác sĩ, ngày và giờ còn trống. Tab **Lịch khám** sẽ hiện trạng thái **Đã đặt**. Hủy trước giờ khám rồi mở lại danh sách giờ trống để thấy giờ đó có thể đặt lại.
2. **Hoàn thành khám.** Đăng nhập `khanh@example.test`. Trong **Lịch khám**, chọn một lịch đã tới giờ, nhấn **Hoàn thành**, nhập chẩn đoán và thêm đơn thuốc nếu cần. Sau khi lưu, xem kết quả trong **Hồ sơ khám** và **Đơn thuốc**. Người bệnh của lịch đó cũng xem được kết quả bằng tài khoản của mình.

Khi đặt lịch, MySQL có khóa duy nhất để hai người không thể đặt cùng một giờ của một bác sĩ. Khóa khác ngăn một bệnh nhân đặt hai bác sĩ vào cùng giờ. Khi hoàn thành khám, backend lưu hồ sơ, lưu đơn và đổi trạng thái trong cùng một giao dịch. Nếu bước lưu bị lỗi, các thay đổi của lần đó được hoàn tác.

## API thường dùng

| Method và đường dẫn | Dùng để |
|---|---|
| `GET /health` | Kiểm tra backend đang chạy |
| `GET /doctors` | Lấy danh sách bác sĩ |
| `GET /doctors/{ma}/slots?date=YYYY-MM-DD` | Xem giờ trống theo bác sĩ và ngày |
| `POST /api/xac-thuc/dang-ky` | Đăng ký bệnh nhân |
| `POST /api/xac-thuc/dang-nhap` | Đăng nhập bằng form `email` và `matKhau` |
| `GET /api/tai-khoan/toi` | Xem tài khoản đang đăng nhập |
| `POST /api/benh-nhan/lich-kham` | Đặt lịch |
| `POST /api/benh-nhan/lich-kham/{ma}/huy` | Hủy lịch trước giờ khám |
| `POST /api/bac-si/lich-kham/{ma}/hoan-thanh` | Lưu kết quả và hoàn thành khám |
| `GET /api/lich-kham/{ma}/ho-so` | Xem hồ sơ của một lịch được phép đọc |
| `POST /api/quan-tri/khung-gio` | Tạo giờ khám cho bác sĩ |
| `POST /api/quan-tri/tai-khoan` | Tạo tài khoản bác sĩ hoặc bệnh nhân |
| `PUT /api/quan-tri/bac-si/{ma}/ho-so` | Sửa chức vụ và khoa của bác sĩ |

Khi thử yêu cầu POST trong Postman, gọi `GET /api/xac-thuc/csrf` trước. Giữ cookie phiên, dùng giá trị `header` làm tên header và `token` làm giá trị. Lấy token mới sau khi đăng nhập hoặc đăng xuất.
