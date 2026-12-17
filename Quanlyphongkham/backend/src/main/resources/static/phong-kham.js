"use strict";

const id = (ten) => document.getElementById(ten);
const phien = { taiKhoan: null, bacSi: [], benhNhan: [], lich: [], loiBacSi: "", loiLich: "", loiBenhNhan: "" };
const tenVaiTro = { BENH_NHAN: "Bệnh nhân", BAC_SI: "Bác sĩ", QUAN_TRI: "Quản trị viên" };
const duongDanVaiTro = { BENH_NHAN: "benh-nhan", BAC_SI: "bac-si", QUAN_TRI: "quan-tri" };
const tenTrangThai = { DA_DAT: "Đã đặt", DA_HOAN_THANH: "Hoàn thành", DA_HUY: "Đã hủy" };
const gioPhongKham = "Asia/Ho_Chi_Minh";
const dinhDangNgay = new Intl.DateTimeFormat("sv-SE", {
  timeZone: gioPhongKham, year: "numeric", month: "2-digit", day: "2-digit",
});
const dinhDangTieuDe = new Intl.DateTimeFormat("vi-VN", {
  timeZone: gioPhongKham, weekday: "long", day: "numeric", month: "long", year: "numeric",
});
const hop = id("hop-thoai");
const thanHop = id("than-hop");
let lanTai = 0;
let henAnThongBao;
const tuKhoaTrang = {};

function the(tenThe, lop, chu) {
  const phanTu = document.createElement(tenThe);
  if (lop) phanTu.className = lop;
  if (chu !== undefined) phanTu.textContent = chu;
  return phanTu;
}

function nut(chu, xuLy, lop = "nut-vien") {
  const phanTu = the("button", lop, chu);
  phanTu.type = "button";
  phanTu.addEventListener("click", xuLy);
  return phanTu;
}

async function api(duongDan, tuyChon) {
  const phanHoi = await fetch(duongDan, { cache: "no-store", headers: { Accept: "application/json" }, ...tuyChon });
  if (phanHoi.status === 204) return null;
  const json = phanHoi.headers.get("content-type")?.includes("json") ? await phanHoi.json() : null;
  if (!phanHoi.ok) {
    const macDinh = {
      400: "Thông tin gửi lên chưa hợp lệ.", 401: "Vui lòng đăng nhập hoặc kiểm tra lại thông tin đăng nhập.",
      403: "Bạn không có quyền thực hiện thao tác này. Nếu phiên đã hết hạn, hãy đăng nhập lại.",
      404: "Không tìm thấy dữ liệu yêu cầu.", 409: "Dữ liệu đã thay đổi. Vui lòng tải lại và thử lại.",
    };
    const loi = new Error(json?.detail || macDinh[phanHoi.status] || "Không xử lý được yêu cầu. Vui lòng thử lại.");
    loi.status = phanHoi.status;
    throw loi;
  }
  return json;
}

async function gui(duongDan, duLieu, { dangNhap = false, method = "POST" } = {}) {
  const csrf = await api("/api/xac-thuc/csrf");
  const headers = { Accept: "application/json", [csrf.header]: csrf.token };
  const tuyChon = { method, headers };

  // Spring Security nhận form đăng nhập. Các yêu cầu có dữ liệu khác gửi JSON.
  if (duLieu !== undefined && dangNhap) {
    headers["Content-Type"] = "application/x-www-form-urlencoded";
    tuyChon.body = new URLSearchParams(duLieu);
  } else if (duLieu !== undefined) {
    headers["Content-Type"] = "application/json";
    tuyChon.body = JSON.stringify(duLieu);
  }

  return api(duongDan, tuyChon);
}

function thongBao(chu, loi = false) {
  const vung = id("thong-bao-chung");
  vung.textContent = chu;
  vung.classList.toggle("loi", loi);
  vung.hidden = !chu;
  clearTimeout(henAnThongBao);
  if (chu && !loi) henAnThongBao = setTimeout(() => { vung.hidden = true; }, 4500);
}

function moHop(tieuDe, mau) {
  id("tieu-de-hop").textContent = tieuDe;
  thanHop.replaceChildren();
  if (mau) thanHop.append(id(mau).content.cloneNode(true));
  if (!hop.open) hop.showModal();
  thanHop.querySelector("input, select, textarea")?.focus();
  return thanHop.querySelector("form");
}

function ganGui(form, xuLy, xuLyLoi) {
  const vungLoi = form.querySelector(".loi-form");
  const nutGui = form.querySelector(".chan-hop .nut-chinh");
  form.addEventListener("submit", async (suKien) => {
    suKien.preventDefault();
    if (nutGui.disabled) return;
    nutGui.disabled = true;
    vungLoi.hidden = true;
    try {
      await xuLy(Object.fromEntries(new FormData(form)));
    } catch (loi) {
      vungLoi.textContent = loi.message;
      vungLoi.hidden = false;
      if (xuLyLoi) await xuLyLoi(loi);
    } finally {
      nutGui.disabled = false;
    }
  });
}

const vaiTro = () => phien.taiKhoan?.vaiTro;
const trangCaNhan = () => "/api/" + duongDanVaiTro[vaiTro()] + "/lich-kham";
const coQuyenDat = () => vaiTro() === "BENH_NHAN" || vaiTro() === "QUAN_TRI";
const ngayHienTai = () => dinhDangNgay.format(Date.now());
const ngayMai = () => dinhDangNgay.format(Date.now() + 86400000);

function tenVietTat(ten) {
  return ten.trim().split(/\s+/).slice(-2).map((tu) => tu[0]).join("").toLocaleUpperCase("vi-VN");
}
function ngayGio(moc) {
  return moc.slice(0, 10).split("-").reverse().join("/") + " · " + moc.slice(11, 16);
}
function sapToi(moc) {
  return new Date(moc + "+07:00").getTime() > Date.now();
}
function nhan(trangThai) {
  return the("span", "nhan " + trangThai, tenTrangThai[trangThai]);
}
function rong(vung, noiDung) {
  vung.replaceChildren(the("p", "rong", noiDung));
}
function bang(vung, cot, dong, khiRong) {
  if (dong.length === 0) {
    rong(vung, khiRong);
    return;
  }
  const cuon = the("div", "bang-cuon");
  const bangDuLieu = the("table");
  const dau = the("thead");
  const tieuDe = the("tr");
  cot.forEach((ten) => {
    const o = the("th", "", ten);
    o.scope = "col";
    tieuDe.append(o);
  });
  dau.append(tieuDe);
  const than = the("tbody");
  dong.forEach((cacO) => {
    const hang = the("tr");
    cacO.forEach((duLieu) => {
      const o = the("td");
      o.append(duLieu);
      hang.append(o);
    });
    than.append(hang);
  });
  bangDuLieu.append(dau, than);
  cuon.append(bangDuLieu);
  vung.replaceChildren(cuon);
}

function chuanHoaTimKiem(chuoi) {
  return String(chuoi ?? "").toLocaleLowerCase("vi-VN")
    .normalize("NFD").replace(/\p{M}/gu, "").replace(/đ/g, "d").trim();
}

function trangTimKiem(trang = document.querySelector('[data-page][aria-current="page"]')?.dataset.page) {
  if (!trang || trang === "tong-quan" || (!phien.taiKhoan && trang === "lich-kham")) {
    return phien.taiKhoan ? "lich-kham" : "bac-si";
  }
  return trang;
}

function dieuHuong() {
  const cacLienKet = Array.from(document.querySelectorAll("[data-page]"));
  const hash = location.hash.slice(1);
  if (hash === "noi-dung") return;
  const muc = cacLienKet.find((link) => link.dataset.page === hash && !link.hidden);
  const ma = muc?.dataset.page ?? "tong-quan";
  document.querySelectorAll(".trang").forEach((trang) => { trang.hidden = trang.id !== ma; });
  cacLienKet.forEach((link) => {
    if (link.dataset.page === ma) link.setAttribute("aria-current", "page");
    else link.removeAttribute("aria-current");
  });
  id("tieu-de-trang").textContent = (muc ?? cacLienKet[0]).textContent.trim().slice(1).trim();
  const trangTim = trangTimKiem(ma);
  const tim = id("tim-dau-trang");
  const nhanTim = { "lich-kham": "Tìm lịch khám", "bac-si": "Tìm bác sĩ hoặc khoa", "benh-nhan": "Tìm bệnh nhân",
    "ho-so": "Tìm hồ sơ khám", "don-thuoc": "Tìm đơn thuốc" };
  tim.placeholder = nhanTim[trangTim];
  tim.setAttribute("aria-label", nhanTim[trangTim]);
  tim.value = trangTim === "lich-kham" ? id("tim-lich").value : tuKhoaTrang[trangTim] ?? "";
  id("menu-tai-khoan").open = false;
  hienThanhBen(false);
}

function veGiaoDien() {
  document.querySelectorAll("[data-role]").forEach((muc) => {
    muc.hidden = !muc.dataset.role.split(" ").includes(vaiTro());
  });
  const khach = !phien.taiKhoan;
  id("nut-dang-nhap").hidden = !khach;
  id("nut-dang-xuat").hidden = khach;
  id("ten-tai-khoan").textContent = phien.taiKhoan?.hoTen ?? "Khách";
  id("chu-cai-tai-khoan").textContent = phien.taiKhoan ? tenVietTat(phien.taiKhoan.hoTen) : "CC";
  id("vai-tro").textContent = tenVaiTro[vaiTro()] ?? "ClinicCare";
  id("ten-dau-trang").textContent = id("ten-tai-khoan").textContent;
  id("chu-cai-dau-trang").textContent = id("chu-cai-tai-khoan").textContent;
  id("vai-tro-dau-trang").textContent = khach ? "" : tenVaiTro[vaiTro()];
  id("loi-chao").textContent = khach ? "Chào mừng đến ClinicCare" : "Chào bạn, " + phien.taiKhoan.hoTen;
  id("mo-ta-chao").textContent = vaiTro() === "BAC_SI"
    ? "Theo dõi lịch được phân công và lưu kết quả khám."
    : "Xem bác sĩ và khung giờ khám còn trống.";
  const nutDatLich = id("dat-lich-trang-chu");
  if (coQuyenDat()) {
    nutDatLich.textContent = "Đặt lịch khám";
  } else if (vaiTro() === "BAC_SI") {
    nutDatLich.textContent = "Xem lịch của tôi";
  } else {
    nutDatLich.textContent = "Xem giờ khám";
  }

  const homNay = phien.lich.filter((lich) => lich.batDauLuc.startsWith(ngayHienTai()));
  const thongKe = (so) => khach || phien.loiLich ? "—" : so;
  id("so-lich-hom-nay").textContent = thongKe(homNay.length);
  const laQuanTri = vaiTro() === "QUAN_TRI";
  id("nhan-the-thong-ke").textContent = laQuanTri ? "Bệnh nhân" : "Lịch sắp tới";
  const lichSapToi = phien.lich.filter((lich) => lich.trangThai === "DA_DAT" && sapToi(lich.batDauLuc));
  id("so-lich-sap-toi").textContent = laQuanTri
    ? phien.loiBenhNhan ? "—" : phien.benhNhan.length
    : thongKe(lichSapToi.length);
  id("so-lich-xong").textContent = thongKe(phien.lich.filter((lich) => lich.trangThai === "DA_HOAN_THANH").length);
  id("so-bac-si").textContent = phien.loiBacSi ? "—" : phien.bacSi.length;

  const xemLichSapToi = !homNay.length && lichSapToi.length > 0;
  const lichTomTat = xemLichSapToi ? lichSapToi : homNay;
  id("tieu-de-lich-hom-nay").textContent = xemLichSapToi ? "Lịch khám sắp tới" : "Lịch khám hôm nay";
  const tomTat = id("lich-tom-tat");
  tomTat.replaceChildren();
  if (khach || phien.loiLich || !lichTomTat.length) {
    tomTat.append(the("li", "goi-y", khach ? "Đăng nhập để xem lịch của bạn." : phien.loiLich || "Chưa có lịch hôm nay hoặc sắp tới."));
  }
  for (const lich of lichTomTat.slice().reverse().slice(0, 5)) {
    const dong = the("li", "tom-tat-lich");
    const thoiGian = xemLichSapToi ? ngayGio(lich.batDauLuc) : lich.batDauLuc.slice(11, 16);
    dong.append(the("time", "", thoiGian),
      the("strong", "", vaiTro() === "BENH_NHAN" ? lich.tenBacSi : lich.tenBenhNhan), nhan(lich.trangThai));
    tomTat.append(dong);
  }

  veThongBaoLich();
  veBacSiTomTat();
  veLich();
  veBacSi();
  veBenhNhan();
  veHoSo();
  dieuHuong();
}

function veBacSiTomTat() {
  const danhSach = id("bac-si-tom-tat");
  danhSach.replaceChildren();
  if (phien.loiBacSi || !phien.bacSi.length) {
    danhSach.append(the("li", "goi-y", phien.loiBacSi || "Chưa có bác sĩ."));
    return;
  }

  for (const bacSi of phien.bacSi.slice(0, 3)) {
    const dong = the("li", "tom-tat-lich");
    const thongTin = the("div", "noi-dung-thong-bao");
    thongTin.append(the("strong", "", bacSi.hoTen));
    if (bacSi.khoa) thongTin.append(the("p", "goi-y", "Khoa " + bacSi.khoa));
    dong.append(the("span", "dau-ten", tenVietTat(bacSi.hoTen)), thongTin,
      nut("Xem giờ", () => moDatLich(bacSi.ma)));
    danhSach.append(dong);
  }
}

function veThongBaoLich(danhSach = id("thong-bao-lich")) {
  danhSach.replaceChildren();
  if (!phien.taiKhoan) return;

  const lichCoThongBao = phien.lich.filter((lich) =>
    lich.trangThai === "DA_DAT" || lich.trangThai === "DA_HUY");
  if (phien.loiLich || lichCoThongBao.length === 0) {
    danhSach.append(the("li", "goi-y", phien.loiLich || "Chưa có thông báo lịch khám."));
    return;
  }

  for (const lich of lichCoThongBao.slice(0, 6)) {
    const dong = the("li", "tom-tat-lich");
    const noiDung = the("div", "noi-dung-thong-bao");
    let tenNguoi = lich.tenBenhNhan;
    if (vaiTro() === "BENH_NHAN") {
      tenNguoi = "Bác sĩ " + lich.tenBacSi;
    } else if (vaiTro() === "QUAN_TRI") {
      tenNguoi += " · Bác sĩ " + lich.tenBacSi;
    }
    noiDung.append(the("strong", "", tenNguoi), the("p", "goi-y", ngayGio(lich.batDauLuc)));
    dong.append(noiDung, nhan(lich.trangThai));
    danhSach.append(dong);
  }
}

function veLich() {
  id("bo-loc-lich").hidden = !phien.taiKhoan;
  if (!phien.taiKhoan) {
    const vung = id("vung-lich");
    rong(vung, "Đăng nhập để xem và quản lý lịch khám.");
    vung.append(nut("Đăng nhập", moDangNhap, "nut-chinh nut-trong-the"));
    return;
  }
  if (phien.loiLich) {
    rong(id("vung-lich"), phien.loiLich);
    id("vung-lich").append(nut("Tải lại lịch", napDuLieu, "nut-vien nut-trong-the"));
    return;
  }

  const tuKhoa = chuanHoaTimKiem(id("tim-lich").value);
  const trangThai = id("loc-trang-thai").value;
  const ngay = id("loc-ngay").value;
  const khoaDaChon = id("loc-khoa").value;
  const khoaTheoBacSi = new Map(phien.bacSi.map((bacSi) => [bacSi.ma, bacSi.khoa]));
  const loc = phien.lich.filter((lich) => {
    const khoa = khoaTheoBacSi.get(lich.maBacSi) || "";
    const ten = chuanHoaTimKiem(lich.tenBenhNhan + " " + lich.tenBacSi + " " + khoa);
    if (khoaDaChon && khoaDaChon !== khoa) return false;
    if (ngay === "den-gio" && (lich.trangThai !== "DA_DAT" || sapToi(lich.batDauLuc))) return false;
    if (ngay === "hom-nay" && !lich.batDauLuc.startsWith(ngayHienTai())) return false;
    if (ngay === "sap-toi" && !sapToi(lich.batDauLuc)) return false;
    if (trangThai && trangThai !== lich.trangThai) return false;
    return ten.includes(tuKhoa);
  });

  const cacDong = loc.map((lich) => {
    const hanhDong = the("div", "nhom-nut");
    if (lich.trangThai === "DA_DAT" && coQuyenDat() && sapToi(lich.batDauLuc)) {
      hanhDong.append(nut("Hủy lịch", () => moHuy(lich), "nut-vien nut-nguy-hiem"));
    }
    if (lich.trangThai === "DA_DAT" && vaiTro() === "BAC_SI" && !sapToi(lich.batDauLuc)) {
      hanhDong.append(nut("Hoàn thành", () => moHoanThanh(lich), "nut-chinh"));
    }
    if (lich.maHoSo && vaiTro() !== "QUAN_TRI") {
      hanhDong.append(nut("Xem hồ sơ", () => moHoSo(lich.ma)));
    }
    const [ngayKham, gioKham] = ngayGio(lich.batDauLuc).split(" · ");
    const thoiGian = the("span");
    thoiGian.append(the("strong", "", gioKham), the("small", "ngay-trong-bang", ngayKham));
    return [thoiGian, lich.tenBenhNhan, lich.tenBacSi, khoaTheoBacSi.get(lich.maBacSi) || "—",
      lich.lyDoKham || "—", nhan(lich.trangThai), hanhDong];
  });

  bang(id("vung-lich"), ["Thời gian", "Bệnh nhân", "Bác sĩ", "Khoa", "Lý do", "Trạng thái", "Thao tác"], cacDong,
    "Không có lịch khám phù hợp.");
}

function veBacSi() {
  const vung = id("vung-bac-si");
  vung.replaceChildren();
  if (phien.loiBacSi || !phien.bacSi.length) {
    rong(vung, phien.loiBacSi || "Chưa có bác sĩ.");
    if (phien.loiBacSi) vung.append(nut("Tải lại bác sĩ", napDuLieu));
    return;
  }
  const tuKhoa = chuanHoaTimKiem(tuKhoaTrang["bac-si"]);
  const ketQua = phien.bacSi.filter((bacSi) =>
    chuanHoaTimKiem([bacSi.hoTen, bacSi.chucVu, bacSi.khoa].filter(Boolean).join(" ")).includes(tuKhoa));
  if (!ketQua.length) {
    rong(vung, "Không tìm thấy bác sĩ phù hợp.");
    return;
  }

  for (const bacSi of ketQua) {
    const theBacSi = the("article", "the the-bac-si");
    theBacSi.append(the("span", "dau-ten", tenVietTat(bacSi.hoTen)), the("h3", "", bacSi.hoTen));
    if (bacSi.chucVu) theBacSi.append(the("p", "", bacSi.chucVu));
    if (bacSi.khoa) theBacSi.append(the("p", "", "Khoa " + bacSi.khoa));

    const thaoTac = the("div", "nhom-nut chan-the-bac-si");
    thaoTac.append(nut("Xem giờ khám", () => moDatLich(bacSi.ma)));
    if (vaiTro() === "QUAN_TRI") {
      thaoTac.append(nut("Sửa chức vụ, khoa", () => moSuaHoSoBacSi(bacSi)));
    }
    theBacSi.append(thaoTac);
    vung.append(theBacSi);
  }
}

function veBenhNhan() {
  const vung = id("vung-benh-nhan");
  vung.replaceChildren();
  const tuKhoa = chuanHoaTimKiem(tuKhoaTrang["benh-nhan"]);
  const ketQua = phien.benhNhan.filter((bn) =>
    chuanHoaTimKiem(bn.hoTen + " " + bn.email + " BN-" + bn.ma).includes(tuKhoa));
  if (phien.loiBenhNhan || !ketQua.length) {
    rong(vung, phien.loiBenhNhan || (tuKhoa ? "Không tìm thấy bệnh nhân phù hợp." : "Chưa có tài khoản bệnh nhân."));
    return;
  }

  for (const bn of ketQua) {
    const dong = the("article", "the dong-benh-nhan");
    const nhanDien = the("div", "nhan-dien-benh-nhan");
    const thongTin = the("div");
    thongTin.append(the("strong", "", bn.hoTen), the("small", "", "BN-" + bn.ma));
    nhanDien.append(the("span", "dau-ten", tenVietTat(bn.hoTen)), thongTin);
    dong.append(nhanDien, the("span", "email-benh-nhan", bn.email),
      nut("Tìm lịch", () => {
        id("tim-lich").value = bn.hoTen;
        id("loc-ngay").value = "";
        id("loc-trang-thai").value = "";
        id("loc-khoa").value = "";
        location.hash = "lich-kham";
        veLich();
      }));
    vung.append(dong);
  }
}

function veHoSo() {
  const vungDon = id("vung-don-thuoc");
  vungDon.replaceChildren();
  if (phien.loiLich) {
    rong(id("vung-ho-so"), phien.loiLich);
    rong(vungDon, phien.loiLich);
    return;
  }

  const hoSo = phien.lich.filter((lich) => lich.maHoSo);
  const tuKhoaHoSo = chuanHoaTimKiem(tuKhoaTrang["ho-so"]);
  const tuKhoaDon = chuanHoaTimKiem(tuKhoaTrang["don-thuoc"]);
  const choXemChiTiet = vaiTro() !== "QUAN_TRI";
  const cot = ["Mã hồ sơ", "Bệnh nhân", "Ngày khám", "Bác sĩ"];
  if (choXemChiTiet) cot.push("Thao tác");
  const dong = hoSo.filter((lich) =>
    chuanHoaTimKiem(lich.tenBenhNhan + " " + lich.tenBacSi + " HS-" + lich.maHoSo).includes(tuKhoaHoSo))
    .map((lich) => {
      const o = ["HS-" + lich.maHoSo, lich.tenBenhNhan, ngayGio(lich.batDauLuc), lich.tenBacSi];
      if (choXemChiTiet) o.push(nut("Xem hồ sơ", () => moHoSo(lich.ma)));
      return o;
    });
  bang(id("vung-ho-so"), cot, dong, tuKhoaHoSo ? "Không tìm thấy hồ sơ phù hợp." : "Chưa có hồ sơ khám.");

  const donThuoc = hoSo.filter((lich) => lich.maDonThuoc &&
    chuanHoaTimKiem(lich.tenBenhNhan + " " + lich.tenBacSi + " ĐT-" + lich.maDonThuoc).includes(tuKhoaDon));
  for (const lich of donThuoc) {
    const theDon = the("article", "the the-don-thuoc");
    theDon.append(the("h3", "", "Đơn thuốc ĐT-" + lich.maDonThuoc),
      the("p", "", "Bệnh nhân: " + lich.tenBenhNhan),
      the("p", "", "Bác sĩ: " + lich.tenBacSi),
      the("small", "", ngayGio(lich.batDauLuc)));
    if (choXemChiTiet) theDon.append(nut("Xem đơn thuốc", () => moHoSo(lich.ma, true)));
    vungDon.append(theDon);
  }
  if (!vungDon.childElementCount) rong(vungDon, tuKhoaDon ? "Không tìm thấy đơn thuốc phù hợp." : "Chưa có đơn thuốc.");
}

async function napDuLieu() {
  const lan = ++lanTai;
  const lich = phien.taiKhoan ? api(trangCaNhan()) : Promise.resolve([]);
  const benhNhan = vaiTro() === "QUAN_TRI"
    ? api("/api/quan-tri/tai-khoan?vaiTro=BENH_NHAN") : Promise.resolve([]);
  const [kqBacSi, kqLich, kqBenhNhan] = await Promise.allSettled([api("/doctors"), lich, benhNhan]);
  // Bỏ kết quả cũ nếu đã tải lại lần khác, đăng nhập hoặc đăng xuất trong lúc chờ.
  if (lan !== lanTai) return;
  phien.bacSi = kqBacSi.value ?? [];
  phien.lich = kqLich.value ?? [];
  phien.benhNhan = kqBenhNhan.value ?? [];
  phien.loiBacSi = kqBacSi.reason?.message ?? "";
  phien.loiLich = kqLich.reason?.message ?? "";
  phien.loiBenhNhan = kqBenhNhan.reason?.message ?? "";
  const locKhoa = id("loc-khoa");
  const khoaDaChon = locKhoa.value;
  const cacKhoa = [...new Set(phien.bacSi.map((bacSi) => bacSi.khoa).filter(Boolean))]
    .sort((a, b) => a.localeCompare(b, "vi"));
  locKhoa.replaceChildren(new Option("Tất cả khoa", ""), ...cacKhoa.map((khoa) => new Option(khoa, khoa)));
  if (cacKhoa.includes(khoaDaChon)) locKhoa.value = khoaDaChon;
  veGiaoDien();
}

function datPhien(taiKhoan) {
  ++lanTai;
  phien.taiKhoan = taiKhoan;
  phien.lich = [];
  phien.benhNhan = [];
  phien.loiLich = "";
  phien.loiBenhNhan = "";
  id("tim-lich").value = "";
  id("loc-ngay").value = "";
  id("loc-trang-thai").value = "";
  id("loc-khoa").value = "";
  Object.keys(tuKhoaTrang).forEach((ma) => delete tuKhoaTrang[ma]);
  veGiaoDien();
}

function moDangNhap() {
  const form = moHop("Đăng nhập ClinicCare", "mau-dang-nhap");
  form.querySelector("[data-dang-ky]").addEventListener("click", () => moTaiKhoan());
  ganGui(form, async (duLieu) => {
    await gui("/api/xac-thuc/dang-nhap", duLieu, { dangNhap: true });
    datPhien(await api("/api/tai-khoan/toi"));
    hop.close();
    thongBao("Đăng nhập thành công.");
    await napDuLieu();
  });
}

function moTaiKhoan(vaiTroMoi) {
  const form = moHop(vaiTroMoi ? "Thêm " + tenVaiTro[vaiTroMoi].toLowerCase() : "Đăng ký tài khoản", "mau-tai-khoan");
  const laBacSi = vaiTroMoi === "BAC_SI";
  if (laBacSi) {
    form.querySelector("[data-ho-so-bac-si]").hidden = false;
    for (const ten of ["chucVu", "khoa"]) {
      form.elements[ten].disabled = false;
      form.elements[ten].required = true;
    }
  }
  ganGui(form, async ({ chucVu, khoa, ...thongTin }) => {
    if (vaiTroMoi) {
      const duLieu = { vaiTro: vaiTroMoi, thongTin };
      if (laBacSi) duLieu.hoSo = { chucVu, khoa };
      await gui("/api/quan-tri/tai-khoan", duLieu);
      hop.close();
      thongBao("Đã tạo tài khoản.");
      await napDuLieu();
    } else {
      await gui("/api/xac-thuc/dang-ky", thongTin);
      moDangNhap();
      thanHop.querySelector('input[name="email"]').value = thongTin.email;
      thongBao("Đã đăng ký tài khoản. Bạn có thể đăng nhập.");
    }
  });
}

function moSuaHoSoBacSi(bacSi) {
  const form = moHop("Sửa thông tin " + bacSi.hoTen, "mau-sua-bac-si");
  form.elements.chucVu.value = bacSi.chucVu ?? "";
  form.elements.khoa.value = bacSi.khoa ?? "";
  ganGui(form, async (hoSo) => {
    await gui("/api/quan-tri/bac-si/" + bacSi.ma + "/ho-so", hoSo, { method: "PUT" });
    hop.close();
    thongBao("Đã lưu chức vụ và khoa.");
    await napDuLieu();
  });
}

function dienLuaChon(o, danhSach, chuMacDinh) {
  o.replaceChildren(new Option(chuMacDinh, ""), ...danhSach.map((muc) => new Option(muc.hoTen, String(muc.ma))));
}

function moDatLich(maBacSi) {
  const duocDat = coQuyenDat();
  const form = moHop(duocDat ? "Đặt lịch khám" : "Xem giờ khám", "mau-dat-lich");
  const oBacSi = form.elements.maBacSi;
  const oNgay = form.elements.ngay;
  const oGio = form.elements.maKhungGio;
  const oBenhNhan = form.elements.maBenhNhan;
  const khuVucGio = form.querySelector("[data-tinh-trang-gio]");
  const nutDat = form.querySelector("[data-xac-nhan]");
  const laQuanTri = vaiTro() === "QUAN_TRI";
  let yeuCauGio;

  dienLuaChon(oBacSi, phien.bacSi, "Chọn bác sĩ");
  if (maBacSi) oBacSi.value = String(maBacSi);
  oNgay.min = ngayHienTai();
  oNgay.value = ngayMai();
  form.querySelector("[data-chon-benh-nhan]").hidden = !laQuanTri;
  oBenhNhan.disabled = !laQuanTri;
  oBenhNhan.required = laQuanTri;
  dienLuaChon(oBenhNhan, phien.benhNhan, "Chọn bệnh nhân");
  form.querySelector("[data-ly-do]").hidden = !duocDat;

  async function napGio() {
    // Khi đổi bác sĩ hoặc ngày, bỏ yêu cầu lấy giờ trước đó.
    yeuCauGio?.abort();
    oGio.replaceChildren(new Option("Chọn giờ", ""));
    oGio.disabled = true;
    if (duocDat) nutDat.disabled = true;
    if (!oBacSi.value || !oNgay.value) {
      khuVucGio.textContent = "Chọn bác sĩ và ngày khám.";
      return;
    }

    const yeuCau = new AbortController();
    yeuCauGio = yeuCau;
    khuVucGio.textContent = "Đang tải giờ khám…";
    try {
      const gio = await api("/doctors/" + oBacSi.value + "/slots?" + new URLSearchParams({ date: oNgay.value }),
        { signal: yeuCau.signal });
      if (yeuCau.signal.aborted) return;
      for (const slot of gio) {
        oGio.append(new Option(slot.batDauLuc.slice(11, 16) + " – " + slot.ketThucLuc.slice(11, 16), String(slot.ma)));
      }
      oGio.disabled = gio.length === 0;
      if (duocDat) nutDat.disabled = gio.length === 0;
      khuVucGio.textContent = gio.length ? gio.length + " khung giờ còn trống." : "Không có giờ trống. Hãy thử ngày khác.";
    } catch (loi) {
      if (!yeuCau.signal.aborted) khuVucGio.textContent = loi.message;
    }
  }

  oBacSi.addEventListener("change", napGio);
  oNgay.addEventListener("change", napGio);
  hop.addEventListener("close", () => yeuCauGio?.abort(), { once: true });
  if (duocDat) {
    ganGui(form, async (duLieu) => {
      if (!duLieu.maKhungGio) throw new Error("Chọn một khung giờ còn trống.");
      const lichKham = { maKhungGio: Number(duLieu.maKhungGio), lyDoKham: duLieu.lyDoKham.trim() || null };
      await gui(trangCaNhan(), laQuanTri ? { maBenhNhan: Number(duLieu.maBenhNhan), lichKham } : lichKham);
      hop.close();
      location.hash = "lich-kham";
      thongBao("Đã đặt lịch khám.");
      await napDuLieu();
    }, async (loi) => {
      if (loi.status === 409) await napGio();
    });
  } else {
    nutDat.type = "button";
    nutDat.textContent = "Đăng nhập để đặt lịch";
    nutDat.hidden = !!phien.taiKhoan;
    nutDat.addEventListener("click", moDangNhap);
    form.addEventListener("submit", (e) => e.preventDefault());
  }
  napGio();
}

function moKhungGio() {
  const form = moHop("Tạo khung giờ làm việc", "mau-khung-gio");
  dienLuaChon(form.elements.maBacSi, phien.bacSi, "Chọn bác sĩ");
  form.elements.batDauLuc.min = ngayHienTai() + "T00:00";
  ganGui(form, async (duLieu) => {
    await gui("/api/quan-tri/khung-gio", { maBacSi: Number(duLieu.maBacSi), batDauLuc: duLieu.batDauLuc });
    hop.close();
    thongBao("Đã tạo khung giờ làm việc.");
  });
}

function moHuy(lich) {
  moHop("Hủy lịch khám");
  thanHop.append(the("p", "goi-y", "Lịch của " + lich.tenBenhNhan + " vào " + ngayGio(lich.batDauLuc) + " sẽ chuyển sang Đã hủy."));
  const chan = the("div", "chan-hop");
  const loi = the("p", "loi-form");
  loi.setAttribute("role", "alert");
  const xacNhan = nut("Xác nhận hủy", async () => {
    xacNhan.disabled = true;
    try {
      await gui(trangCaNhan() + "/" + lich.ma + "/huy");
      hop.close();
      thongBao("Đã hủy lịch khám.");
      await napDuLieu();
    } catch (ex) {
      loi.textContent = ex.message;
    } finally {
      xacNhan.disabled = false;
    }
  }, "nut-chinh");
  chan.append(nut("Quay lại", () => hop.close()), xacNhan);
  thanHop.append(loi, chan);
}

function moHoanThanh(lich) {
  const form = moHop("Hoàn thành khám", "mau-hoan-thanh");
  form.querySelector("[data-thong-tin-lich]").textContent = lich.tenBenhNhan + " · " + ngayGio(lich.batDauLuc);
  const cacMuc = form.querySelector("[data-cac-muc-thuoc]");
  const them = form.querySelector("[data-them-thuoc]");
  them.addEventListener("click", () => {
    const muc = id("mau-muc-thuoc").content.cloneNode(true).firstElementChild;
    muc.querySelector("[data-bo-muc]").addEventListener("click", () => {
      muc.remove();
      them.disabled = false;
      them.focus();
    });
    cacMuc.append(muc);
    them.disabled = cacMuc.childElementCount >= 20;
    muc.querySelector("input").focus();
  });
  ganGui(form, async (duLieu) => {
    const donThuoc = Array.from(cacMuc.children, (muc) => {
      const giaTri = (ten) => muc.querySelector('[name="' + ten + '"]').value.trim();
      return {
        tenThuoc: giaTri("tenThuoc"), lieuDung: giaTri("lieuDung"), tanSuat: giaTri("tanSuat"),
        soNgay: Number(giaTri("soNgay")), huongDan: giaTri("huongDan"),
      };
    });
    await gui("/api/bac-si/lich-kham/" + lich.ma + "/hoan-thanh", {
      chanDoan: duLieu.chanDoan, ghiChu: duLieu.ghiChu, donThuoc,
    });
    hop.close();
    thongBao("Đã lưu hồ sơ và hoàn thành buổi khám.");
    await napDuLieu();
  });
}

async function moHoSo(maLich, chiDonThuoc = false) {
  moHop(chiDonThuoc ? "Chi tiết đơn thuốc" : "Chi tiết hồ sơ khám");
  const vung = the("div", "chi-tiet");
  rong(vung, "Đang tải…");
  thanHop.append(vung);
  try {
    const hoSo = await api("/api/lich-kham/" + maLich + "/ho-so");
    if (!vung.isConnected) return;
    const tomTat = the("p", "goi-y", hoSo.tenBenhNhan + " · " + hoSo.tenBacSi + " · " + ngayGio(hoSo.batDauLuc));
    vung.replaceChildren(tomTat);
    if (!chiDonThuoc) {
      const moTa = the("dl");
      moTa.append(the("dt", "", "Chẩn đoán"), the("dd", "", hoSo.chanDoan),
        the("dt", "", "Ghi chú"), the("dd", "", hoSo.ghiChu || "—"));
      vung.append(moTa);
    }
    if (!hoSo.donThuoc.length) {
      vung.append(the("p", "goi-y", "Buổi khám này không có đơn thuốc."));
      return;
    }
    vung.append(the("h3", "", "Đơn thuốc #" + hoSo.maDonThuoc));
    const muc = the("ul");
    for (const thuoc of hoSo.donThuoc) {
      const dong = the("li");
      dong.append(the("strong", "", thuoc.tenThuoc),
        the("p", "", [thuoc.lieuDung, thuoc.tanSuat, thuoc.soNgay + " ngày", thuoc.huongDan].filter(Boolean).join(" · ")));
      muc.append(dong);
    }
    vung.append(muc);
  } catch (loi) {
    rong(vung, loi.message);
  }
}

function hienThanhBen(hien) {
  id("thanh-ben").classList.toggle("hien", hien);
  id("nut-menu").setAttribute("aria-expanded", String(hien));
  id("man-che").hidden = !hien;
}

function datGiaoDien(giaoDien) {
  document.documentElement.dataset.giaoDien = giaoDien;
  id("doi-giao-dien").textContent = giaoDien === "toi" ? "Giao diện sáng" : "Giao diện tối";
}

id("ngay-hom-nay").textContent = dinhDangTieuDe.format(new Date());
datGiaoDien(localStorage.getItem("cliniccare-giao-dien") === "sang" ? "sang" : "toi");
id("doi-giao-dien").addEventListener("click", () => {
  const giaoDien = document.documentElement.dataset.giaoDien === "toi" ? "sang" : "toi";
  datGiaoDien(giaoDien);
  localStorage.setItem("cliniccare-giao-dien", giaoDien);
});
id("nut-menu").addEventListener("click", () => hienThanhBen(!id("thanh-ben").classList.contains("hien")));
id("man-che").addEventListener("click", () => hienThanhBen(false));
id("dong-hop").addEventListener("click", () => hop.close());
id("nut-dang-nhap").addEventListener("click", moDangNhap);
id("nut-dang-xuat").addEventListener("click", async () => {
  try {
    await gui("/api/xac-thuc/dang-xuat");
    datPhien(null);
    location.hash = "tong-quan";
    thongBao("Đã đăng xuất.");
    await napDuLieu();
  } catch (loi) {
    thongBao(loi.message, true);
  }
});
id("dat-lich-trang-chu").addEventListener("click", () => {
  if (coQuyenDat()) moDatLich();
  else location.hash = vaiTro() === "BAC_SI" ? "lich-kham" : "bac-si";
});
id("dat-lich-moi").addEventListener("click", () => moDatLich());
id("dat-lich-nhanh").addEventListener("click", () => moDatLich());
id("them-benh-nhan-nhanh").addEventListener("click", () => moTaiKhoan("BENH_NHAN"));
id("mo-thong-bao").addEventListener("click", () => {
  moHop("Thông báo lịch khám");
  const danhSach = the("ul", "danh-sach-lich");
  veThongBaoLich(danhSach);
  thanHop.append(danhSach);
});
document.querySelectorAll(".chon-lich-hoan-thanh").forEach((nutChon) => {
  nutChon.addEventListener("click", () => {
    id("tim-lich").value = "";
    id("loc-trang-thai").value = "";
    id("loc-khoa").value = "";
    id("loc-ngay").value = "den-gio";
    location.hash = "lich-kham";
    veLich();
  });
});
id("them-khung").addEventListener("click", moKhungGio);
id("them-bac-si").addEventListener("click", () => moTaiKhoan("BAC_SI"));
id("them-benh-nhan").addEventListener("click", () => moTaiKhoan("BENH_NHAN"));
["loc-ngay", "loc-trang-thai", "loc-khoa"].forEach((ma) => id(ma).addEventListener("change", veLich));
id("tim-lich").addEventListener("input", () => {
  id("tim-dau-trang").value = id("tim-lich").value;
  veLich();
});
function apDungTimDauTrang() {
  const trang = trangTimKiem();
  const tuKhoa = id("tim-dau-trang").value;
  if (trang === "lich-kham") {
    id("tim-lich").value = tuKhoa;
    veLich();
  } else {
    tuKhoaTrang[trang] = tuKhoa;
    if (trang === "bac-si") veBacSi();
    else if (trang === "benh-nhan") veBenhNhan();
    else veHoSo();
  }
  return trang;
}
id("tim-dau-trang").addEventListener("input", apDungTimDauTrang);
id("form-tim-dau-trang").addEventListener("submit", (suKien) => {
  suKien.preventDefault();
  location.hash = apDungTimDauTrang();
});
window.addEventListener("hashchange", dieuHuong);

async function khoiDong() {
  try {
    datPhien(await api("/api/tai-khoan/toi"));
  } catch (loi) {
    datPhien(null);
    if (loi.status !== 401) thongBao(loi.message, true);
  }
  await napDuLieu();
}
khoiDong();
