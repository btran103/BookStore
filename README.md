# 📚 BookStore MVP — Salespoint Framework

Phiên bản MVP cho ứng dụng web bán sách trực tuyến **BookStore**, được phân tích, thiết kế và phát triển dựa trên **Salespoint Framework 11.0.0** (TU Dresden) và **Spring Boot 4.1.1**.

## ✨ Tính năng chính (MVP)
- **Danh mục & Tìm kiếm sách (`Catalog`):** Xem danh sách sách, lọc theo 5 thể loại, tìm kiếm theo tên sách / tác giả, xem chi tiết sách và gửi đánh giá (1–5 sao).
- **Giỏ hàng & Thanh toán (`Cart` & `OrderManagement`):** Thêm/xóa sách trong giỏ hàng theo phiên, kiểm tra tồn kho, thanh toán đơn hàng và xem lịch sử đơn hàng cá nhân.
- **Quản lý kho (`UniqueInventory`):** Tự động trừ tồn kho khi hoàn tất đơn hàng; quản trị viên theo dõi tồn kho, xem cảnh báo sắp hết hàng (`< 5` cuốn) và nhập kho nhanh.
- **Doanh thu & Kế toán (`Accountancy`):** Tự động ghi nhận bút toán doanh thu mỗi khi đơn hàng được thanh toán; trang tổng hợp đơn hàng và doanh thu cho quản trị viên.
- **Tài khoản & Phân quyền (`UserAccountManagement` & Spring Security):** Đăng ký tài khoản có kiểm tra hợp lệ, đăng nhập/đăng xuất và phân quyền theo vai trò (`ROLE_CUSTOMER`, `ROLE_BOSS`).

## 🛠 Công nghệ sử dụng
- **Java 25** & **Spring Boot 4.1.1**
- **Salespoint Framework 11.0.0** (`st-lab-parent 6.1.0`)
- **Spring Data JPA / Hibernate** & **H2 Embedded Database**
- **Spring Security** & **Thymeleaf**
- **Apache Maven 3.9+**

## 📂 Cấu trúc dự án
```text
BookStore/
├── pom.xml
├── docs/
│   ├── 01-requirements.md       # Tài liệu yêu cầu (vắn tắt)
│   ├── 02-domain-model.md       # Domain Model
│   ├── 03-architecture.md       # Kiến trúc hệ thống
│   ├── REPORT.md                # Báo cáo tổng hợp
│   └── screenshots/             # Ảnh chụp màn hình các chức năng MVP
├── src/main/java/bookstore/
│   ├── BookStoreApplication.java
│   ├── catalog/                 # Book, BookGenre, Comment, BookCatalog, CatalogController
│   ├── inventory/               # InventoryDataInitializer, InventoryController
│   ├── order/                   # OrderController (Cart, Checkout, Orders, Accountancy)
│   └── customer/                # Customer, CustomerManagement, RegistrationForm, CustomerController
├── src/main/resources/
│   ├── application.properties
│   ├── static/css/style.css
│   └── templates/               # Giao diện Thymeleaf
└── src/test/java/bookstore/
    └── BookStoreIntegrationTests.java
```

## 🚀 Hướng dẫn cài đặt & chạy ứng dụng

### 1. Yêu cầu môi trường
- JDK 25 (hoặc JDK 21+)
- Apache Maven 3.9+

### 2. Chạy kiểm thử tích hợp
```bash
mvn test
```

### 3. Khởi chạy ứng dụng
```bash
mvn spring-boot:run
```
Mở trình duyệt và truy cập: **http://localhost:8081**

## 🔐 Tài khoản demo có sẵn
Dữ liệu mẫu (8 đầu sách, tồn kho và tài khoản) được khởi tạo tự động khi chạy ứng dụng:

| Vai trò | Tên đăng nhập | Mật khẩu |
|---|---|---|
| **Quản trị viên (`ROLE_BOSS`)** | `boss` | `123` |
| **Khách hàng (`ROLE_CUSTOMER`)** | `anh` | `123` |
| **Khách hàng (`ROLE_CUSTOMER`)** | `bao` | `123` |

## 📖 Tài liệu tham khảo
- [Salespoint Framework Reference Documentation](https://st.inf.tu-dresden.de/SalesPoint/salespoint-reference.html)
