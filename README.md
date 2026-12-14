# **Đạt Mộc Coffee – Ứng dụng Android đặt món và quản lý quán cà phê**

Đạt Mộc Coffee phục vụ khách hàng, thu ngân, nhân viên pha chế và quản lý quán trên cùng một ứng dụng Android. Dự án dùng Kotlin, Jetpack Compose và Room, hỗ trợ đặt món, giữ bàn, voucher, tích điểm và đối soát thanh toán tiền mặt hoặc VietQR.

**Link mã nguồn** · [github.com/datthanh1408/DAT-MOC-CAFE](https://github.com/datthanh1408/DAT-MOC-CAFE)

## **Mục lục**

1. [Hình ảnh minh họa nổi bật](#1-hình-ảnh-minh-họa-nổi-bật)
2. [Giới thiệu & Công nghệ sử dụng](#2-giới-thiệu--công-nghệ-sử-dụng)
3. [Cấu trúc dự án & Luồng hoạt động](#3-cấu-trúc-dự-án--luồng-hoạt-động)
4. [Chức năng chính theo từng vai trò](#4-chức-năng-chính-theo-từng-vai-trò)
5. [Bảng đối chiếu tiêu chí đánh giá](#5-bảng-đối-chiếu-tiêu-chí-đánh-giá)
6. [Hướng dẫn cài đặt và chạy dự án](#6-hướng-dẫn-cài-đặt-và-chạy-dự-án)

## **1. Hình ảnh minh họa nổi bật**

Ảnh chụp ứng dụng đang chạy trên thiết bị Android giả lập.

| Trang chủ | Chọn bàn trong giỏ |
| :---: | :---: |
| <img src="docs/trang-chu.jpg" width="240" alt="Trang chủ Đạt Mộc Coffee"> | <img src="docs/chon-ban.jpg" width="240" alt="Bảng chọn bàn trong giỏ hàng"> |

| Hóa đơn đã thu | Tổng quan quản lý |
| :---: | :---: |
| <img src="docs/hoa-don.jpg" width="240" alt="Hóa đơn VietQR sau xác nhận thu"> | <img src="docs/quan-ly.jpg" width="240" alt="Tổng quan doanh thu và tồn kho"> |

## **2. Giới thiệu & Công nghệ sử dụng**

| Thành phần | Công nghệ |
| --- | --- |
| Ứng dụng Android | Kotlin, Jetpack Compose, Material 3 |
| Kiến trúc | ViewModel, StateFlow, Kotlin Coroutines, Repository |
| Dữ liệu | Room, SQLite, Kotlin Serialization |
| Điều hướng và phụ thuộc | Navigation Compose, Hilt |
| Kết nối | Supabase Auth qua HTTP khi có cấu hình |
| Công cụ xây dựng | Gradle Wrapper 9.3.0, Android SDK 34 |

Bản demo dùng dữ liệu Room trên cùng một thiết bị. Phân hệ quản lý nằm trong ứng dụng Android. Supabase Auth có thể xác thực tài khoản khi được cấu hình, còn dữ liệu nghiệp vụ hiện lưu cục bộ.

## **3. Cấu trúc dự án & Luồng hoạt động**

~~~text
app/src/main/
├── java/com/example/datmoccoffee/
│   ├── core/       Điều hướng, giao diện dùng chung và cấu hình Hilt
│   ├── data/       Room, nguồn xác thực từ xa và repository
│   ├── domain/     Mô hình dữ liệu và tính tổng giỏ hàng
│   └── feature/    Đăng nhập, khách hàng, nhân viên và quản lý
└── res/            Ảnh, phông chữ và tài nguyên Android
docs/               Ảnh chụp minh họa
supabase/           Tài liệu SQL và lược đồ SQLite tham khảo
~~~

~~~mermaid
flowchart LR
    A[Khách đặt món] --> B[Thu ngân xác nhận]
    B --> C[Pha chế và giao món]
    B --> D[Đối chiếu và xác nhận thu]
    D --> E[Hóa đơn, doanh thu và điểm thành viên]
~~~

Hệ thống kiểm tra voucher theo giỏ và phương thức nhận món. Khi nhân viên chuyển hoặc gộp bàn, các phiếu đang xử lý được cập nhật cùng sơ đồ bàn. Khách gửi yêu cầu đặt bàn và nhân viên duyệt lịch.

## **4. Chức năng chính theo từng vai trò**

| Vai trò | Chức năng |
| --- | --- |
| Khách hàng | Xem thực đơn, tùy chỉnh món, quản lý giỏ, áp mã giảm giá, đặt bàn, chọn phương thức nhận món, theo dõi đơn và xem điểm thành viên |
| Thu ngân | Nhận hoặc từ chối đơn, bán tại quầy, chuyển hoặc gộp bàn, lọc hóa đơn, xác nhận thanh toán tiền mặt hoặc VietQR |
| Pha chế | Xem phiếu món, bắt đầu pha, báo món sẵn sàng và cập nhật khi giao. Dùng cùng tài khoản nhân viên |
| Quản lý | Xem doanh thu và số tiền theo phương thức, quản lý món, định lượng nguyên liệu, tồn kho, nhân sự và chương trình giảm giá |

## **5. Bảng đối chiếu tiêu chí đánh giá**

| Tiêu chí | Đối chiếu trong dự án |
| --- | --- |
| App và phân hệ Admin | Một ứng dụng Android với màn hình theo vai trò khách, nhân viên và quản lý |
| Nghiệp vụ đặt món | Đơn khách đi qua thu ngân, pha chế, giao món và lưu lịch sử |
| Quản lý bàn | Chọn bàn trong giỏ, đặt lịch, chuyển và gộp bàn |
| Voucher và thanh toán | Giỏ hiển thị giá gốc, tiền giảm và tổng phải trả. Thu ngân xác nhận khoản thu và tính tiền thừa |
| Dữ liệu và SQL | [Lược đồ SQLite v3](supabase/room-schema-v3.sql) và cơ chế tạo dữ liệu mẫu khi khởi động |
| Kiểm thử | Đã chạy thử bằng ba vai trò trên máy ảo, gồm nâng cấp dữ liệu, gộp bàn, voucher, tiền mặt và xác nhận VietQR |
| Phạm vi demo | Đồng bộ nhiều thiết bị và đối soát tự động qua ngân hàng là hướng phát triển |

## **6. Hướng dẫn cài đặt và chạy dự án**

**Chuẩn bị** JDK 17 trở lên, Android Studio, Android SDK Platform 34 và thiết bị Android 8.0 trở lên (API 26+).

1. Tải mã nguồn và mở thư mục dự án bằng Android Studio.

   ~~~bash
   git clone https://github.com/datthanh1408/DAT-MOC-CAFE.git
   cd DAT-MOC-CAFE
   ~~~

2. Đồng bộ Gradle. Android Studio sẽ tạo tệp cục bộ chứa đường dẫn Android SDK.
3. Chọn build variant **debug**, chọn thiết bị hoặc máy ảo rồi bấm **Run**.
4. Để chạy với dữ liệu mẫu, giữ trống hai thuộc tính Supabase và đăng nhập bằng tài khoản bên dưới.

| Vai trò | Tài khoản | Mật khẩu |
| --- | --- | --- |
| Khách hàng | `khach` | `Demo1234` |
| Nhân viên | `quay` | `Demo1234` |
| Quản lý | `quanly` | `Demo1234` |

**Build bằng dòng lệnh trên Windows**

~~~powershell
.gradlew.bat :app:assembleDebug
.gradlew.bat :app:bundleDebug
~~~

APK nằm trong `app/build/outputs/apk/debug/`. AAB cơ sở nằm trong `app/build/outputs/bundle/debug/`.

**VietQR trên bản demo.** Bản tải từ GitHub mô phỏng khâu báo và xác nhận chuyển khoản. Khi chạy nội bộ với tài khoản nhận tiền của quán, có thể đặt ảnh `payment_vietqr.png` vào `app/src/main/res/drawable-nodpi/`. Ảnh cục bộ được loại khỏi Git.
