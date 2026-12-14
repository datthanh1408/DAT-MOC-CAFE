# **Đạt Mộc Coffee – Ứng dụng Android đặt món và quản lý quán cà phê**

Đạt Mộc Coffee phục vụ khách hàng, thu ngân, nhân viên pha chế và quản lý quán trên cùng một ứng dụng Android. Dự án dùng Kotlin, Jetpack Compose và Room, hỗ trợ đặt món, giữ bàn, voucher, tích điểm và đối soát thanh toán tiền mặt hoặc VietQR.

**Link mã nguồn** · [github.com/datthanh1408/DAT-MOC-CAFE](https://github.com/datthanh1408/DAT-MOC-CAFE)

## **Mục lục**

1. [Hình ảnh minh họa nổi bật](#1-hình-ảnh-minh-họa-nổi-bật)
2. [Giới thiệu & Công nghệ sử dụng](#2-giới-thiệu--công-nghệ-sử-dụng)
3. [Cấu trúc dự án](#3-cấu-trúc-dự-án)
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

## **3. Cấu trúc dự án**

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

### Vai trò của từng tệp

#### Cấu hình và tài liệu

| Tệp | Dùng để làm gì |
| --- | --- |
| [`README.md`](README.md) | Giới thiệu sản phẩm, mô tả chức năng và hướng dẫn chạy. |
| [`.gitignore`](.gitignore) | Loại cấu hình riêng của máy, thư mục build, khóa ký và ảnh QR cá nhân khỏi Git. |
| [`settings.gradle.kts`](settings.gradle.kts) | Đặt tên dự án, khai báo module app và các kho lấy thư viện. |
| [`gradle.properties`](gradle.properties) | Đặt tham số Gradle, AndroidX và cấu hình Supabase tùy chọn. |
| [`gradlew`](gradlew) | Chạy Gradle Wrapper trên macOS và Linux. |
| [`gradlew.bat`](gradlew.bat) | Chạy Gradle Wrapper trên Windows. |
| [`gradle-wrapper.jar`](gradle/wrapper/gradle-wrapper.jar) | Khởi động Gradle Wrapper. |
| [`gradle-wrapper.properties`](gradle/wrapper/gradle-wrapper.properties) | Chỉ định bản phân phối Gradle mà Wrapper dùng. |
| [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml) | Khai báo ứng dụng, Activity khởi chạy, quyền mạng và đường dẫn QR gọi món tại bàn. |
| [`build.gradle.kts`](build.gradle.kts) | Khai báo phiên bản plugin dùng chung cho dự án. |
| [`app/build.gradle.kts`](app/build.gradle.kts) | Cấu hình SDK, phiên bản app, thư viện và thông số build của module Android. |

#### Khởi động và thành phần dùng chung

| Tệp | Dùng để làm gì |
| --- | --- |
| [`DatMocApplication.kt`](app/src/main/java/com/example/datmoccoffee/DatMocApplication.kt) | Lớp Application khởi tạo Hilt cho toàn ứng dụng. |
| [`MainActivity.kt`](app/src/main/java/com/example/datmoccoffee/MainActivity.kt) | Điểm vào Android. Nạp giao diện Compose và nhận Intent mở bàn từ liên kết QR. |
| [`DatMocNavGraph.kt`](app/src/main/java/com/example/datmoccoffee/core/navigation/DatMocNavGraph.kt) | Định tuyến đăng nhập, khách, nhân viên và quản lý. Kiểm tra phiên và vai trò trước khi vào màn hình. |
| [`AppModule.kt`](app/src/main/java/com/example/datmoccoffee/core/di/AppModule.kt) | Cung cấp Room, DAO và Repository qua Hilt. Khai báo các bước nâng cấp dữ liệu cục bộ. |
| [`DatMocComponents.kt`](app/src/main/java/com/example/datmoccoffee/core/designsystem/components/DatMocComponents.kt) | Chứa các thành phần Compose tái sử dụng như thẻ món, điều chỉnh số lượng và nhãn trạng thái. |
| [`Color.kt`](app/src/main/java/com/example/datmoccoffee/core/designsystem/theme/Color.kt) | Khai báo bảng màu thương hiệu và màu trạng thái nghiệp vụ. |
| [`Theme.kt`](app/src/main/java/com/example/datmoccoffee/core/designsystem/theme/Theme.kt) | Áp dụng màu sáng, tối và kiểu chữ cho Compose. |
| [`Type.kt`](app/src/main/java/com/example/datmoccoffee/core/designsystem/theme/Type.kt) | Định nghĩa kiểu chữ và cấp tiêu đề bằng Inter và Playfair Display. |
| [`CurrencyFormatter.kt`](app/src/main/java/com/example/datmoccoffee/core/utils/CurrencyFormatter.kt) | Định dạng số tiền theo cách hiển thị VND trong ứng dụng. |

#### Dữ liệu và nghiệp vụ

| Tệp | Dùng để làm gì |
| --- | --- |
| [`DatMocDao.kt`](app/src/main/java/com/example/datmoccoffee/data/local/dao/DatMocDao.kt) | Khai báo câu truy vấn và thao tác ghi cho món, đơn, bàn, lịch đặt, tồn kho và cấu hình. |
| [`DatMocDatabase.kt`](app/src/main/java/com/example/datmoccoffee/data/local/database/DatMocDatabase.kt) | Khai báo cơ sở dữ liệu Room, danh sách entity, phiên bản và điểm truy cập DAO. |
| [`Booking.kt`](app/src/main/java/com/example/datmoccoffee/data/local/entity/Booking.kt) | Khai báo bảng lịch đặt bàn và bảng cấu hình mã giảm giá, công thức hoặc dữ liệu liên quan. |
| [`IngredientEntity.kt`](app/src/main/java/com/example/datmoccoffee/data/local/entity/IngredientEntity.kt) | Mô tả bản ghi nguyên liệu, đơn vị, lượng tồn và ngưỡng cảnh báo. |
| [`OrderEntity.kt`](app/src/main/java/com/example/datmoccoffee/data/local/entity/OrderEntity.kt) | Mô tả bản ghi đơn hàng, thông tin nhận món, trạng thái và thời điểm thu tiền. |
| [`ProductEntity.kt`](app/src/main/java/com/example/datmoccoffee/data/local/entity/ProductEntity.kt) | Mô tả bản ghi sản phẩm, giá, danh mục và trạng thái mở bán. |
| [`TableEntity.kt`](app/src/main/java/com/example/datmoccoffee/data/local/entity/TableEntity.kt) | Mô tả bản ghi bàn, khu vực, sức chứa, trạng thái và tổng tiền đang chờ thu. |
| [`SupabaseRemoteDataSource.kt`](app/src/main/java/com/example/datmoccoffee/data/remote/datasource/SupabaseRemoteDataSource.kt) | Gọi REST API Supabase Auth khi cấu hình kết nối. Chạy yêu cầu mạng trên Dispatchers.IO. |
| [`DatMocRepository.kt`](app/src/main/java/com/example/datmoccoffee/domain/repository/DatMocRepository.kt) | Định nghĩa các tác vụ dữ liệu mà ViewModel có thể gọi. |
| [`DatMocRepositoryImpl.kt`](app/src/main/java/com/example/datmoccoffee/data/repository/DatMocRepositoryImpl.kt) | Đọc và ghi Room, tạo dữ liệu mẫu, kiểm tra đơn và voucher, cập nhật tồn kho, thanh toán, chuyển hoặc gộp bàn. |
| [`CalculateCartSummaryUseCase.kt`](app/src/main/java/com/example/datmoccoffee/domain/usecase/CalculateCartSummaryUseCase.kt) | Kiểm tra điều kiện voucher, tính tạm tính, số tiền giảm, tổng phải trả và điểm dự kiến. |
| [`CafeTable.kt`](app/src/main/java/com/example/datmoccoffee/domain/model/CafeTable.kt) | Mô hình bàn hiển thị cho khách và nhân viên. |
| [`CartItem.kt`](app/src/main/java/com/example/datmoccoffee/domain/model/CartItem.kt) | Mô hình dòng món trong giỏ, chứa tùy chọn, số lượng và cách tính giá. |
| [`EmployeeProfile.kt`](app/src/main/java/com/example/datmoccoffee/domain/model/EmployeeProfile.kt) | Mô hình thông tin nhân viên và ca làm. |
| [`IngredientItem.kt`](app/src/main/java/com/example/datmoccoffee/domain/model/IngredientItem.kt) | Mô hình tồn kho hiển thị, có trạng thái cảnh báo sắp hết. |
| [`OrderRecord.kt`](app/src/main/java/com/example/datmoccoffee/domain/model/OrderRecord.kt) | Mô hình đơn hàng để các màn hình hiển thị và thao tác. |
| [`OrderStatus.kt`](app/src/main/java/com/example/datmoccoffee/domain/model/OrderStatus.kt) | Danh sách trạng thái xử lý đơn từ chờ xác nhận đến hoàn thành hoặc đã hủy. |
| [`Product.kt`](app/src/main/java/com/example/datmoccoffee/domain/model/Product.kt) | Mô hình món dùng cho thực đơn và bán hàng. |
| [`TableStatus.kt`](app/src/main/java/com/example/datmoccoffee/domain/model/TableStatus.kt) | Danh sách trạng thái bàn như trống, đã đặt, đang phục vụ, đã thanh toán và đang dọn. |
| [`UserRole.kt`](app/src/main/java/com/example/datmoccoffee/domain/model/UserRole.kt) | Khai báo ba vai trò khách hàng, nhân viên và quản lý. |
| [`Voucher.kt`](app/src/main/java/com/example/datmoccoffee/domain/model/Voucher.kt) | Mô hình mã ưu đãi, điều kiện số tiền, mức giảm, thời hạn và giới hạn lượt dùng. |

#### Giao diện và ViewModel theo chức năng

| Tệp | Dùng để làm gì |
| --- | --- |
| [`SplashAndLoginScreen.kt`](app/src/main/java/com/example/datmoccoffee/feature/auth/SplashAndLoginScreen.kt) | Hiển thị đăng nhập, nhận thông tin từ người dùng và xử lý thao tác đăng nhập. |
| [`AuthViewModel.kt`](app/src/main/java/com/example/datmoccoffee/feature/auth/AuthViewModel.kt) | Xác thực tài khoản demo hoặc Supabase, quản lý vai trò, phiên người dùng và bàn nhận từ liên kết QR. |
| [`CustomerMainScreen.kt`](app/src/main/java/com/example/datmoccoffee/feature/customer/CustomerMainScreen.kt) | Giao diện trang chủ, thực đơn, tùy chỉnh món, giỏ hàng, lịch sử và thành viên. |
| [`CustomerViewModel.kt`](app/src/main/java/com/example/datmoccoffee/feature/customer/CustomerViewModel.kt) | Quản lý giỏ, lọc món, áp voucher, tạo hoặc hủy đơn và gửi báo chuyển khoản. |
| [`StaffMainScreen.kt`](app/src/main/java/com/example/datmoccoffee/feature/staff/StaffMainScreen.kt) | Giao diện bán hàng, bàn, pha chế, đơn trực tuyến và hóa đơn. |
| [`StaffViewModel.kt`](app/src/main/java/com/example/datmoccoffee/feature/staff/StaffViewModel.kt) | Điều phối giỏ POS, nhận đơn, cập nhật tiến độ, thu tiền và thao tác bàn. |
| [`AdminMainScreen.kt`](app/src/main/java/com/example/datmoccoffee/feature/admin/AdminMainScreen.kt) | Hiển thị doanh thu, thực đơn, tồn kho, nhân sự, mã ưu đãi và định lượng nguyên liệu. |
| [`AdminViewModel.kt`](app/src/main/java/com/example/datmoccoffee/feature/admin/AdminViewModel.kt) | Cung cấp dữ liệu quản lý và xử lý các thao tác như thêm món, xóa món và nhập kho. |
| [`BookingDialog.kt`](app/src/main/java/com/example/datmoccoffee/feature/BookingDialog.kt) | Giao diện đặt bàn, kiểm tra thời gian và xử lý duyệt, hủy hoặc nhận khách. |
| [`PaymentDialogs.kt`](app/src/main/java/com/example/datmoccoffee/feature/PaymentDialogs.kt) | Hiển thị VietQR hoặc chế độ mô phỏng, nhận số tiền khách đưa và tính tiền thừa. |

#### Tài nguyên, ảnh minh họa và SQL

| Tệp | Dùng để làm gì |
| --- | --- |
| [`menu_photos.png`](app/src/main/res/drawable-nodpi/menu_photos.png) | Ảnh minh họa các món trong thực đơn. |
| [`inter.ttf`](app/src/main/res/font/inter.ttf) | Phông chữ chính cho nội dung giao diện. |
| [`playfairdisplay.ttf`](app/src/main/res/font/playfairdisplay.ttf) | Phông chữ dùng cho các tiêu đề nổi bật. |
| [`inter_license.txt`](app/src/main/res/raw/inter_license.txt) | Giấy phép phân phối phông Inter. |
| [`playfairdisplay_license.txt`](app/src/main/res/raw/playfairdisplay_license.txt) | Giấy phép phân phối phông Playfair Display. |
| [`strings.xml`](app/src/main/res/values/strings.xml) | Tài nguyên chuỗi Android như tên ứng dụng. |
| [`themes.xml`](app/src/main/res/values/themes.xml) | Theme Android dùng khi Activity được khởi tạo. |
| [`chon-ban.jpg`](docs/chon-ban.jpg) | Ảnh minh họa bảng chọn bàn. |
| [`hoa-don.jpg`](docs/hoa-don.jpg) | Ảnh minh họa hóa đơn sau xác nhận thu. |
| [`quan-ly.jpg`](docs/quan-ly.jpg) | Ảnh minh họa phân hệ quản lý. |
| [`trang-chu.jpg`](docs/trang-chu.jpg) | Ảnh minh họa trang chủ của khách. |
| [`dat_moc_supabase_schema_and_rls.sql`](supabase/dat_moc_supabase_schema_and_rls.sql) | Ghi chú phác thảo các bảng và quyền Supabase dự kiến, chưa chứa lệnh tạo dữ liệu. |
| [`room-schema-v3.sql`](supabase/room-schema-v3.sql) | Lược đồ SQLite tham khảo trích từ cơ sở dữ liệu Room phiên bản 3. |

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
