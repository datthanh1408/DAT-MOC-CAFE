++# **Đạt Mộc Coffee – Ứng dụng Android đặt món và quản lý quán cà phê**

Đạt Mộc Coffee phục vụ khách hàng, thu ngân, nhân viên pha chế và quản lý quán trên cùng một ứng dụng Android. Dự án dùng Kotlin, Jetpack Compose và Room, hỗ trợ đặt món, giữ bàn, voucher, tích điểm và đối soát thanh toán tiền mặt hoặc VietQR.

**Link mã nguồn** · [github.com/datthanh1408/DAT-MOC-CAFE](https://github.com/datthanh1408/DAT-MOC-CAFE)

## **Mục lục**

1. [Hình ảnh minh họa nổi bật](#1-hình-ảnh-minh-họa-nổi-bật)
2. [Giới thiệu dự án & Công nghệ sử dụng](#2-giới-thiệu-dự-án--công-nghệ-sử-dụng)
3. [Cấu trúc dự án & Sơ đồ kiến trúc luồng](#3-cấu-trúc-dự-án--sơ-đồ-kiến-trúc-luồng)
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

## **2. Giới thiệu dự án & Công nghệ sử dụng**

**Đạt Mộc Coffee (`DAT-MOC-CAFE`)** là ứng dụng Android đa vai trò mô phỏng trọn vẹn quy trình vận hành một quán cà phê hiện đại ngay trên một thiết bị duy nhất:
- **Khách hàng:** Quét mã QR bàn (`datmoc://table/Txx`), xem thực đơn, tùy chỉnh topping/size, áp dụng voucher, đặt bàn trước, theo dõi tiến độ đơn và thanh toán (tiền mặt / VietQR).
- **Nhân viên (Thu ngân & Pha chế):** Quản lý sơ đồ bàn theo thời gian thực, tạo đơn POS tại quầy, chuyển/gộp bàn, cập nhật trạng thái pha chế và xác nhận thu tiền.
- **Quản lý (Admin):** Theo dõi doanh thu theo phương thức thanh toán, quản lý thực đơn, công thức định lượng, tồn kho nguyên liệu, nhân sự và mã giảm giá.

Ứng dụng được xây dựng theo kiến trúc **Clean Architecture + MVVM**, tách bạch rõ 4 tầng (`core`, `domain`, `data`, `feature`), sử dụng luồng dữ liệu phản ứng (**Reactive Flow** với Room + `StateFlow`) để giao diện tự động cập nhật ngay khi có thay đổi.

| Thành phần | Công nghệ |
| --- | --- |
| Ứng dụng Android | Kotlin, Jetpack Compose, Material 3 |
| Kiến trúc | Clean Architecture, MVVM (`ViewModel`, `StateFlow`, `Kotlin Coroutines`, `Repository`) |
| Dữ liệu cục bộ | Room (SQLite, Migration v1 → v3), Kotlinx Serialization |
| Điều hướng & DI | Navigation Compose, Dagger Hilt |
| Kết nối Cloud | Supabase (Auth / PostgREST / Storage / Realtime) & Retrofit/OkHttp |
| Công cụ xây dựng | Gradle Wrapper 9.3.0, Android SDK 34 (minSdk 26), R8/ProGuard |

Bản demo dùng dữ liệu Room trên cùng một thiết bị (tự động seed dữ liệu mẫu khi mở lần đầu). Phân hệ quản lý nằm tích hợp trong cùng ứng dụng Android. Supabase Auth có thể xác thực tài khoản khi được cấu hình, còn dữ liệu nghiệp vụ hiện lưu cục bộ.

## **3. Cấu trúc dự án & Sơ đồ kiến trúc luồng**

### Sơ đồ kiến trúc & luồng hoạt động tổng thể `(1) → (8)`

~~~mermaid
flowchart TB
    subgraph ENTRY["1. Khởi tạo & Điểm vào App"]
        APP["(1) DatMocApplication\n(@HiltAndroidApp)"]
        DI["(1) AppModule (Hilt DI)\nCung cấp DB, DAO, Repository"]
        ACT["(3) MainActivity\nNhận Deep Link datmoc://table/Txx\nDựng DatMocCoffeeTheme"]
        APP --> DI
        APP --> ACT
    end

    subgraph NAV_AUTH["2. Điều hướng & Xác thực"]
        NAV["(4) DatMocNavGraph\nKiểm tra accountId & UserRole"]
        LOGIN["(4) SplashAndLoginScreen\n+ AuthViewModel"]
        ACT --> NAV
        NAV --> LOGIN
    end

    subgraph FEATURE["3. Tầng Giao diện & ViewModel (MVVM)"]
        CUS["(5a) CustomerMainScreen\n+ CustomerViewModel"]
        STF["(5b) StaffMainScreen\n+ StaffViewModel"]
        ADM["(5c) AdminMainScreen\n+ AdminViewModel"]
        DLG["BookingDialog / PaymentDialogs\n(Hộp thoại dùng chung)"]

        LOGIN -- "(5a) UserRole.CUSTOMER" --> CUS
        LOGIN -- "(5b) UserRole.STAFF" --> STF
        LOGIN -- "(5c) UserRole.ADMIN" --> ADM
        CUS -.-> DLG
        STF -.-> DLG
    end

    subgraph DOMAIN["4. Tầng Nghiệp vụ (Domain)"]
        UC["(6) CalculateCartSummaryUseCase\nTính tổng giỏ hàng & Voucher"]
        REPO_IF["(6) DatMocRepository\n(Interface)"]
        CUS -- "(6) Tính tiền / Gửi yêu cầu" --> UC
        CUS & STF & ADM -- "(6) Gọi hàm nghiệp vụ" --> REPO_IF
    end

    subgraph DATA["5. Tầng Dữ liệu (Data)"]
        REPO_IMPL["(2)(7) DatMocRepositoryImpl\ninit(): Seed dữ liệu mẫu\nĐiều phối Local & Remote"]
        DAO["(7) DatMocDao + DatMocDatabase\n(Room SQLite Local)"]
        SUPA["(7) SupabaseRemoteDataSource\n(REST Auth / Cloud)"]

        DI -. "(2) Khởi tạo & Seed DB" .-> REPO_IMPL
        REPO_IF --> REPO_IMPL
        REPO_IMPL -- "(7) Đọc / Ghi SQLite" --> DAO
        REPO_IMPL -- "(7) Gọi API Cloud" --> SUPA
    end

    DAO -. "(8) Phát Flow tự động khi DB đổi" .-> REPO_IMPL
    REPO_IMPL -. "(8) Cập nhật StateFlow về UI" .-> CUS & STF & ADM
    CUS & STF & ADM -- "(8b) logout() -> popBackStack" --> LOGIN
~~~

**Ghi chú luồng hoạt động theo số thứ tự:**
1. **(1) Khởi tạo DI:** `DatMocApplication` kích hoạt Hilt; `AppModule` cung cấp `DatMocDatabase` (kèm Migration 1→2→3), `DatMocDao` và `DatMocRepository`.
2. **(2) Seed dữ liệu mẫu:** `DatMocRepositoryImpl.init` tự động nạp thực đơn, bàn và nguyên liệu mẫu vào Room nếu cơ sở dữ liệu trống.
3. **(3) Deep Link & Theme:** `MainActivity` bắt URI QR dạng `datmoc://table/T01` (nếu có) và dựng `DatMocCoffeeTheme` (Light/Dark mode).
4. **(4) Điều hướng & Đăng nhập:** `DatMocNavGraph` mở `SplashAndLoginScreen` và bảo vệ từng route bằng kiểm tra `accountId` + `UserRole`.
5. **(5) Phân luồng 3 vai trò:** Chuyển tới `CustomerMainScreen` (**5a**), `StaffMainScreen` (**5b**) hoặc `AdminMainScreen` (**5c**).
6. **(6) Nghiệp vụ (Domain):** `ViewModel` gọi `CalculateCartSummaryUseCase` và interface `DatMocRepository`.
7. **(7) Lưu trữ (Data):** `DatMocRepositoryImpl` đọc/ghi SQLite qua `DatMocDao` và gọi `SupabaseRemoteDataSource` trên `Dispatchers.IO`.
8. **(8) Reactive UI & Đăng xuất:** Mọi thay đổi ở Room tự động phát ngược qua `Flow` → `StateFlow` để Compose vẽ lại UI; khi đăng xuất (**8b**), `logout()` xóa phiên và quay về màn hình đăng nhập.

### Cấu trúc repository

Mỗi dòng chú thích ghi ngay bên cạnh tệp hoặc thư mục mà dòng đó mô tả.

~~~text
DAT-MOC-CAFE/
├── .gitignore                                        # Loại bỏ thư mục build, cache IDE, local.properties và file keystore khỏi Git.
├── README.md                                         # Giới thiệu sản phẩm, sơ đồ kiến trúc, cấu trúc mã nguồn và hướng dẫn cài đặt.
├── app/                                              # Module Android chứa ứng dụng đa vai trò (Customer, Staff, Admin)
│   ├── build.gradle.kts                              # Cấu hình SDK, phiên bản app, thư viện, R8 và ký release tùy chọn.
│   ├── proguard-rules.pro                            # Quy tắc R8/ProGuard giữ an toàn cho Room, Hilt, Serialization và Supabase/Ktor.
│   └── src/
│       └── main/                                     # Mã nguồn và tài nguyên của ứng dụng
│           ├── AndroidManifest.xml                   # Khai báo ứng dụng, Activity khởi chạy, quyền mạng và đường dẫn QR gọi món tại bàn.
│           ├── java/
│           │   └── com/
│           │       └── example/
│           │           └── datmoccoffee/             # Package Kotlin chính, được mở rộng ở sơ đồ bên dưới
│           └── res/                                  # Tài nguyên đóng gói trong APK/AAB
│               ├── drawable-nodpi/
│               │   ├── menu_photos.png               # Ảnh minh họa các món trong thực đơn.
│               │   └── payment_vietqr.png            # Ảnh mã VietQR hiển thị trong hộp thoại thanh toán.
│               ├── font/
│               │   ├── inter.ttf                     # Phông chữ chính cho nội dung giao diện.
│               │   └── playfairdisplay.ttf           # Phông chữ dùng cho các tiêu đề nổi bật.
│               ├── raw/
│               │   ├── inter_license.txt             # Giấy phép phân phối phông Inter.
│               │   └── playfairdisplay_license.txt   # Giấy phép phân phối phông Playfair Display.
│               └── values/
│                   ├── strings.xml                   # Tài nguyên chuỗi Android như tên ứng dụng.
│                   └── themes.xml                    # Theme Android dùng khi Activity được khởi tạo.
├── build.gradle.kts                                  # Khai báo phiên bản plugin dùng chung cho dự án.
├── docs/                                             # Ảnh minh họa trong README
│   ├── chon-ban.jpg                                  # Ảnh minh họa bảng chọn bàn.
│   ├── hoa-don.jpg                                   # Ảnh minh họa hóa đơn sau xác nhận thu.
│   ├── quan-ly.jpg                                   # Ảnh minh họa phân hệ quản lý.
│   └── trang-chu.jpg                                 # Ảnh minh họa trang chủ của khách.
├── gradle.properties                                 # Đặt tham số Gradle, AndroidX và cấu hình Supabase tùy chọn.
├── gradle/                                           # Gradle Wrapper
│   └── wrapper/
│       ├── gradle-wrapper.jar                        # Khởi động Gradle Wrapper.
│       └── gradle-wrapper.properties                 # Chỉ định bản phân phối Gradle mà Wrapper dùng.
├── gradlew                                           # Chạy Gradle Wrapper trên macOS và Linux.
├── gradlew.bat                                       # Chạy Gradle Wrapper trên Windows.
├── settings.gradle.kts                               # Đặt tên dự án, khai báo module app và các kho lấy thư viện.
└── supabase/                                         # Tài liệu SQL và lược đồ SQLite
    ├── dat_moc_supabase_schema_and_rls.sql           # Ghi chú phác thảo các bảng và quyền Supabase dự kiến.
    └── room-schema-v3.sql                            # Lược đồ SQLite tham khảo trích từ cơ sở dữ liệu Room phiên bản 3.
~~~

### Chi tiết mã nguồn Kotlin

Package `com.example.datmoccoffee` nằm trong `app/src/main/java/`.

~~~text
com/example/datmoccoffee/
├── DatMocApplication.kt                      # Lớp Application khởi tạo Hilt cho toàn ứng dụng.
├── MainActivity.kt                           # Điểm vào Android. Nạp giao diện Compose và nhận Intent mở bàn từ liên kết QR.
├── core/                                       # Cấu hình và thành phần dùng chung
│   ├── designsystem/
│   │   ├── components/
│   │   │   └── DatMocComponents.kt           # Chứa các thành phần Compose tái sử dụng như thẻ món, điều chỉnh số lượng và nhãn trạng thái.
│   │   └── theme/
│   │       ├── Color.kt                      # Khai báo bảng màu thương hiệu và màu trạng thái nghiệp vụ.
│   │       ├── Theme.kt                      # Áp dụng màu sáng, tối và kiểu chữ cho Compose.
│   │       └── Type.kt                       # Định nghĩa kiểu chữ và cấp tiêu đề bằng Inter và Playfair Display.
│   ├── di/
│   │   └── AppModule.kt                      # Cung cấp Room, DAO và Repository qua Hilt. Khai báo các bước nâng cấp dữ liệu cục bộ.
│   ├── navigation/
│   │   └── DatMocNavGraph.kt                 # Định tuyến đăng nhập, khách, nhân viên và quản lý. Kiểm tra phiên và vai trò trước khi vào màn hình.
│   └── utils/
│       └── CurrencyFormatter.kt              # Định dạng số tiền theo cách hiển thị VND trong ứng dụng.
├── data/                                       # Nguồn dữ liệu và triển khai Repository
│   ├── local/
│   │   ├── dao/
│   │   │   └── DatMocDao.kt                  # Khai báo câu truy vấn và thao tác ghi cho món, đơn, bàn, lịch đặt, tồn kho và cấu hình.
│   │   ├── database/
│   │   │   └── DatMocDatabase.kt             # Khai báo cơ sở dữ liệu Room, danh sách entity, phiên bản và điểm truy cập DAO.
│   │   └── entity/
│   │       ├── Booking.kt                    # Khai báo bảng lịch đặt bàn và bảng cấu hình mã giảm giá, công thức hoặc dữ liệu liên quan.
│   │       ├── IngredientEntity.kt           # Mô tả bản ghi nguyên liệu, đơn vị, lượng tồn và ngưỡng cảnh báo.
│   │       ├── OrderEntity.kt                # Mô tả bản ghi đơn hàng, thông tin nhận món, trạng thái và thời điểm thu tiền.
│   │       ├── ProductEntity.kt              # Mô tả bản ghi sản phẩm, giá, danh mục và trạng thái mở bán.
│   │       └── TableEntity.kt                # Mô tả bản ghi bàn, khu vực, sức chứa, trạng thái và tổng tiền đang chờ thu.
│   ├── remote/
│   │   └── datasource/
│   │       └── SupabaseRemoteDataSource.kt   # Gọi REST API Supabase Auth khi cấu hình kết nối. Chạy yêu cầu mạng trên Dispatchers.IO.
│   └── repository/
│       └── DatMocRepositoryImpl.kt           # Đọc và ghi Room, tạo dữ liệu mẫu, kiểm tra đơn và voucher, cập nhật tồn kho, thanh toán, chuyển hoặc gộp bàn.
├── domain/                                     # Mô hình và quy tắc nghiệp vụ
│   ├── model/
│   │   ├── CafeTable.kt                      # Mô hình bàn hiển thị cho khách và nhân viên.
│   │   ├── CartItem.kt                       # Mô hình dòng món trong giỏ, chứa tùy chọn, số lượng và cách tính giá.
│   │   ├── EmployeeProfile.kt                # Mô hình thông tin nhân viên và ca làm.
│   │   ├── IngredientItem.kt                 # Mô hình tồn kho hiển thị, có trạng thái cảnh báo sắp hết.
│   │   ├── OrderRecord.kt                    # Mô hình đơn hàng để các màn hình hiển thị và thao tác.
│   │   ├── OrderStatus.kt                    # Danh sách trạng thái xử lý đơn từ chờ xác nhận đến hoàn thành hoặc đã hủy.
│   │   ├── Product.kt                        # Mô hình món dùng cho thực đơn và bán hàng.
│   │   ├── TableStatus.kt                    # Danh sách trạng thái bàn như trống, đã đặt, đang phục vụ, đã thanh toán và đang dọn.
│   │   ├── UserRole.kt                       # Khai báo ba vai trò khách hàng, nhân viên và quản lý.
│   │   └── Voucher.kt                        # Mô hình mã ưu đãi, điều kiện số tiền, mức giảm, thời hạn và giới hạn lượt dùng.
│   ├── repository/
│   │   └── DatMocRepository.kt               # Định nghĩa các tác vụ dữ liệu mà ViewModel có thể gọi.
│   └── usecase/
│       └── CalculateCartSummaryUseCase.kt    # Kiểm tra điều kiện voucher, tính tạm tính, số tiền giảm, tổng phải trả và điểm dự kiến.
└── feature/                                    # Màn hình và quản lý trạng thái theo chức năng
    ├── BookingDialog.kt                      # Giao diện đặt bàn, kiểm tra thời gian và xử lý duyệt, hủy hoặc nhận khách.
    ├── PaymentDialogs.kt                     # Hiển thị VietQR hoặc chế độ mô phỏng, nhận số tiền khách đưa và tính tiền thừa.
    ├── admin/
    │   ├── AdminMainScreen.kt                # Hiển thị doanh thu, thực đơn, tồn kho, nhân sự, mã ưu đãi và định lượng nguyên liệu.
    │   └── AdminViewModel.kt                 # Cung cấp dữ liệu quản lý và xử lý các thao tác như thêm món, xóa món và nhập kho.
    ├── auth/
    │   ├── AuthViewModel.kt                  # Xác thực tài khoản demo hoặc Supabase, quản lý vai trò, phiên người dùng và bàn nhận từ liên kết QR.
    │   └── SplashAndLoginScreen.kt           # Hiển thị đăng nhập, nhận thông tin từ người dùng và xử lý thao tác đăng nhập.
    ├── customer/
    │   ├── CustomerMainScreen.kt             # Giao diện trang chủ, thực đơn, tùy chỉnh món, giỏ hàng, lịch sử và thành viên.
    │   └── CustomerViewModel.kt              # Quản lý giỏ, lọc món, áp voucher, tạo hoặc hủy đơn và gửi báo chuyển khoản.
    └── staff/
        ├── StaffMainScreen.kt                # Giao diện bán hàng, bàn, pha chế, đơn trực tuyến và hóa đơn.
        └── StaffViewModel.kt                 # Điều phối giỏ POS, nhận đơn, cập nhật tiến độ, thu tiền và thao tác bàn.
~~~

### Luồng hoạt động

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

Bảng dưới đây đối chiếu kiến thức môn học với các tệp trong dự án. **Dùng trực tiếp** nghĩa là dự án có sử dụng chính kỹ thuật đã học. **Tương đương trong Compose** nghĩa là dự án giải quyết cùng bài toán bằng API giao diện hiện hành của dự án.

| Bài học | Kiến thức | Áp dụng trong Đạt Mộc Coffee |
| --- | --- | --- |
| **Lecture 2 — Kotlin for Android** | `val`, `var`, `when`, nội suy chuỗi và View Binding | **Dùng trực tiếp** Kotlin để khai báo dữ liệu, phân loại trạng thái hóa đơn và chèn mã đơn vào chuỗi. Giao diện gọi sự kiện qua `onClick` trong Compose. View Binding không được dùng vì màn hình được viết bằng Compose. Xem [`StaffMainScreen.kt`](app/src/main/java/com/example/datmoccoffee/feature/staff/StaffMainScreen.kt). |
| **Lecture 3 — Activity Lifecycle** | Vòng đời Activity, Intent, Extras, Bundle | **Dùng trực tiếp** `onCreate(savedInstanceState: Bundle?)` để nạp Compose và `onNewIntent` để xử lý liên kết QR. Mã bàn đi qua URI trong `Intent.data`. Điều hướng giữa các màn hình dùng `NavHost`. Một số trạng thái giao diện như tab đang chọn dùng `rememberSaveable`. Các callback vòng đời còn lại, Extras và ghi thủ công vào Bundle không xuất hiện trong luồng này. Xem [`MainActivity.kt`](app/src/main/java/com/example/datmoccoffee/MainActivity.kt), [`DatMocNavGraph.kt`](app/src/main/java/com/example/datmoccoffee/core/navigation/DatMocNavGraph.kt) và [`CustomerMainScreen.kt`](app/src/main/java/com/example/datmoccoffee/feature/customer/CustomerMainScreen.kt). |
| **Lecture 4 — Android UI Views & Layouts** | View, ViewGroup, bố cục, padding và margin | **Tương đương trong Compose.** `Text`, `OutlinedTextField`, `Button` đảm nhiệm vai trò hiển thị chữ, nhập liệu và xử lý thao tác. `Row`, `Column`, `Box` sắp xếp các thành phần. Ví dụ thẻ nhận món dùng `Modifier.padding` để tạo khoảng trống bên trong và `Arrangement.spacedBy` để tạo khoảng cách giữa các mục. Xem [`CustomerMainScreen.kt`](app/src/main/java/com/example/datmoccoffee/feature/customer/CustomerMainScreen.kt), [`PaymentDialogs.kt`](app/src/main/java/com/example/datmoccoffee/feature/PaymentDialogs.kt). |
| **Lecture 7 — Fragment** | Tách giao diện thành từng phần trong Activity | **Tương đương trong Compose.** `MainActivity` chứa `NavHost`. Mỗi màn hình đăng nhập, khách, nhân viên và quản lý được tổ chức bằng hàm `@Composable`. Dự án không có lớp Fragment hay `TaskListFragment`. Xem [`MainActivity.kt`](app/src/main/java/com/example/datmoccoffee/MainActivity.kt) và [`DatMocNavGraph.kt`](app/src/main/java/com/example/datmoccoffee/core/navigation/DatMocNavGraph.kt). |
| **Lecture 8 — RecyclerView** | Adapter, ViewHolder, LayoutManager | **Tương đương trong Compose.** Hóa đơn dùng `LazyColumn`, thực đơn dùng `LazyVerticalGrid`. Khối `items` liên kết dữ liệu với giao diện và bố cục lazy chỉ dựng những mục cần hiển thị. Dự án không cài Adapter, ViewHolder hay LayoutManager. Xem [`StaffMainScreen.kt`](app/src/main/java/com/example/datmoccoffee/feature/staff/StaffMainScreen.kt) và [`CustomerMainScreen.kt`](app/src/main/java/com/example/datmoccoffee/feature/customer/CustomerMainScreen.kt). |
| **Lecture 9 — Room & REST API** | Lưu dữ liệu cục bộ, giao tiếp máy chủ, tránh chặn luồng giao diện | **Dùng trực tiếp Room** để lưu đơn, bàn, món và tồn kho. DAO dùng `Flow` để màn hình nhận cập nhật và hàm `suspend` cho các thao tác ghi. **REST** được dùng cho đăng nhập Supabase khi cấu hình kết nối, với yêu cầu chạy trên `Dispatchers.IO`. Bản demo dùng dữ liệu cục bộ, tính năng đồng bộ đơn giữa thiết bị chưa có. Xem [`DatMocDatabase.kt`](app/src/main/java/com/example/datmoccoffee/data/local/database/DatMocDatabase.kt), [`DatMocDao.kt`](app/src/main/java/com/example/datmoccoffee/data/local/dao/DatMocDao.kt) và [`SupabaseRemoteDataSource.kt`](app/src/main/java/com/example/datmoccoffee/data/remote/datasource/SupabaseRemoteDataSource.kt). |

## **6. Hướng dẫn cài đặt và chạy dự án**

**Chuẩn bị** JDK 17 trở lên, Android Studio, Android SDK Platform 34 và thiết bị Android 8.0 trở lên (API 26+).

1. Tải mã nguồn và mở thư mục dự án bằng Android Studio.

   ~~~bash
   git clone https://github.com/datthanh1408/DAT-MOC-CAFE.git
   cd DAT-MOC-CAFE
   ~~~

2. Đồng bộ Gradle. Android Studio sẽ tạo tệp `local.properties` chứa đường dẫn Android SDK.
3. Chọn build variant **debug**, chọn thiết bị hoặc máy ảo rồi bấm **Run**.
4. Để chạy với dữ liệu mẫu, giữ nguyên hai thuộc tính Supabase mặc định và đăng nhập bằng tài khoản bên dưới.

| Vai trò | Tài khoản | Mật khẩu |
| --- | --- | --- |
| Khách hàng | `khach` | `Demo1234` |
| Nhân viên | `quay` | `Demo1234` |
| Quản lý | `quanly` | `Demo1234` |

**Build bằng dòng lệnh trên Windows**

~~~powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:bundleDebug
.\gradlew.bat :app:bundleRelease
~~~

APK nằm trong `app/build/outputs/apk/debug/`. File AAB nằm trong `app/build/outputs/bundle/debug/` hoặc `app/build/outputs/bundle/release/`. Để ký bản release AAB, truyền thêm 4 thuộc tính `-PRELEASE_STORE_FILE`, `-PRELEASE_STORE_PASSWORD`, `-PRELEASE_KEY_ALIAS`, `-PRELEASE_KEY_PASSWORD` khi chạy lệnh `bundleRelease`.
