# Hệ thống quản lý Phòng khám Lê Lợi

Dự án dùng Android Java, máy chủ Java TCP và SQLite phía máy chủ. Bản này phát triển từ commit `7b83893` của [mã nguồn GitHub](https://github.com/phamcongthuong2005-eng/datlichphongkham) và dùng cơ sở dữ liệu mới theo thống nhất cho bản kiểm thử.

## Tải và xem cơ sở dữ liệu demo

1. Trên GitHub, mở [demo/clinic-demo.db](demo/clinic-demo.db) và bấm **Download raw file**.
2. Mở [DB Browser for SQLite](https://sqlitebrowser.org/), bấm **Open Database** và chọn tệp vừa tải.
3. Vào **Browse Data**. Chọn `appointments` để xem lịch hẹn, `doctor_profiles` để xem bác sĩ hoặc `invoices` để xem hóa đơn mẫu.

Tệp này chứa dữ liệu giả lập để xem trực tiếp, không cần khởi động app hoặc máy chủ. Khi chạy demo tương tác, máy chủ dùng `server/clinic.db` theo cấu hình bên dưới.

## Chạy trên Windows và Android Studio

1. Mở thư mục dự án bằng Android Studio và chọn máy ảo Android. Trên Windows, dùng đường dẫn không dấu, ví dụ `C:\Projects\datlichphongkham`, để Gradle tìm được các lớp kiểm thử máy chủ.
2. Chạy máy chủ trong PowerShell tại thư mục gốc dự án.

    ```powershell
    $env:JAVA_HOME = "$env:ProgramFiles\Android\Android Studio\jbr"
    $env:CLINIC_DB = Join-Path $PWD 'server\clinic.db'
    $env:CLINIC_TEST_OTP_DIR = Join-Path $PWD 'server\test-otp'
    .\gradlew.bat :server:run
    ```

3. Đợi máy chủ lắng nghe tại `127.0.0.1:8888`. Trong Android Studio chọn cấu hình `app` và bấm **Run**. Ứng dụng trên máy ảo kết nối qua `10.0.2.2:8888`.
4. Với đăng ký hoặc đặt lại mật khẩu, lấy mã sáu số trong tệp `server\test-otp\<mã-xác-minh>.txt` tương ứng với mã xác minh trên hộp thoại. Mã dùng một lần, có thời hạn năm phút và tối đa năm lần nhập. Thư mục này dành cho người chạy kiểm thử trên máy chủ.

Có thể chạy `server\RunServer.bat` để mở máy chủ từ Gradle. Thư mục OTP cần được cấu hình nếu kiểm thử đăng ký hoặc đặt lại mật khẩu. Dữ liệu mẫu được khởi tạo ở lần chạy đầu tiên. Ca mẫu cho phép thử trong 15 ngày tính từ lần khởi tạo. Khi kiểm thử đặt lịch, chọn giờ tương lai và một bác sĩ có ca khám đã công bố.

### Tài khoản mẫu

Mật khẩu khởi tạo của các tài khoản mẫu là `123456`.

| Vai trò | Tài khoản |
|---|---|
| Bệnh nhân | `benhnhan@gmail.com` |
| Lễ tân giao ca | `letan@gmail.com` |
| Lễ tân nhận ca | `letan2@gmail.com` |
| Điều dưỡng | `dieuduong@phongkham.test` |
| Bác sĩ | `bacsi@gmail.com` |
| Bác sĩ thay thế cùng chuyên khoa | `bacsi2@phongkham.test` |
| Kế toán | `ketoan@phongkham.test` |
| Quản lý nhân sự | `nhansu@phongkham.test` |
| Quản lý vận hành | `vanhanh@phongkham.test` |
| Kỹ thuật cơ sở vật chất | `kythuat@phongkham.test` |
| Admin | `admin@gmail.com` |
| Chủ phòng khám | `chuphongkham@gmail.com` |

### Kiểm thử

```powershell
.\gradlew.bat :server:test :app:testDebugUnitTest :app:assembleDebug
```

Máy chủ dùng cơ sở dữ liệu tạm và đồng hồ cố định cho kiểm thử nghiệp vụ. Tệp báo cáo nằm trong `server/build/reports/tests/test` và `app/build/reports/tests/testDebugUnitTest`. Bộ kiểm thử hiện có bao gồm luồng đặt lịch, tiếp nhận, sinh hiệu, chỉ định dịch vụ, kết luận, hóa đơn, thanh toán, quyền tài khoản, đổi/hủy, thay bác sĩ, đề xuất, lương và đọc lại dữ liệu từ SQLite.

Kết quả kiểm tra bản lược đồ v5 gồm 12 ca thử máy chủ, 1 ca unit test mẫu Android và bản dựng APK debug. Các ca thử bao gồm hồ sơ dùng chung số điện thoại, mã ca khám đã thay đổi, người đặt lịch, giới hạn sinh hiệu, kiểm toán tự nâng quyền, chuyển viện và gửi lại yêu cầu TCP. Hai bản sao SQLite từ v3 và v4 đã nâng cấp lên v5, qua kiểm tra toàn vẹn và khóa ngoại, với số dòng giữ nguyên ở cả 40 bảng đã đối chiếu.

Đo thử trên Windows qua TCP loopback với dữ liệu mẫu, 6 phiên gửi đồng thời 180 yêu cầu đọc danh mục, khung giờ và thông báo. Cả 180 yêu cầu thành công. Thời gian phản hồi p50 là 14,42 ms và p95 là 27,71 ms. Mục 10.9 của báo cáo yêu cầu đo trên dữ liệu mục tiêu theo ngưỡng nhóm thống nhất, nên kết quả này chỉ áp dụng cho phép đo demo.

Bản demo trước đó đã được thử đăng nhập và đặt lịch trên Pixel 5, OTP qua TCP, TLS 1.3 và phục hồi SQLite từ bản sao mã hóa.

## Quy trình vận hành và phục hồi

Bản debug mặc định kết nối TCP local của Android Emulator. Máy chủ chỉ chấp nhận địa chỉ ngoài loopback khi bật TLS. Để cấu hình máy chủ triển khai, dựng bản phân phối bằng `gradlew.bat :server:installDist`, đặt `CLINIC_PROFILE=production`, `CLINIC_TLS=true`, `CLINIC_BIND_HOST`, `CLINIC_PORT` và đặt keystore qua thuộc tính JVM `javax.net.ssl.keyStore` trong môi trường triển khai. CSDL vận hành mới cần cấu hình tài khoản Chủ qua `CLINIC_OWNER_EMAIL`, `CLINIC_OWNER_PHONE`, `CLINIC_OWNER_PASSWORD`. Đổi mật khẩu ở lần đầu. Thông số tùy chọn gồm `CLINIC_TIMEOUT_MS`, `CLINIC_WORKERS` và `CLINIC_QUEUE`.

Cấu hình Android bằng `-PclinicHost=<tên DNS>`, `-PclinicPort=<cổng>` và `-PclinicTls=true`. Chứng thư phải khớp tên DNS, có chuỗi tin cậy trên thiết bị. Android kiểm tra chứng thư và tên máy chủ. Kênh OTP cục bộ ở mục chạy thử dành cho môi trường thử nghiệm.

### Sao lưu và diễn tập

- Cấu hình `CLINIC_BACKUP_DIR` trên ổ lưu riêng có quyền truy cập hạn chế. Cung cấp `CLINIC_BACKUP_KEY` là khóa 32 byte, mã hóa dạng Base64, qua bộ quản lý bí mật. Lưu khóa tách khỏi bản sao. Máy chủ kiểm tra mỗi giờ và tạo tối đa một bản mỗi ngày theo giờ Việt Nam.
- Có thể chạy thủ công `server\build\install\server\bin\server.bat backup <đường-dẫn-tệp-mã-hóa>` sau khi dựng bản phân phối, với `CLINIC_DB` trỏ đúng tệp. Bản sao dùng snapshot nhất quán SQLite rồi mã hóa AES-256-GCM.
- Diễn tập trên máy hoặc thư mục riêng bằng `server\build\install\server\bin\server.bat restore <bản-sao-mã-hóa> <đích-SQLite>`. Đích phải là tệp mới. Lệnh phục hồi kiểm tra xác thực bản mã, toàn vẹn, khóa ngoại, dòng hóa đơn, tổng thu và bảng lương trước khi đưa tệp vào vị trí đích.
- Kiểm tra dung lượng và thời điểm sao lưu trong màn hình giám sát của Admin. Chốt RPO/RTO, thời hạn lưu giữ và lịch diễn tập với đơn vị vận hành, sau đó ghi lại kết quả đối soát.

### Cập nhật phiên bản

Sao lưu trước khi thay đổi rồi dừng tiến trình máy chủ. Máy chủ cập nhật theo `PRAGMA user_version` trong một giao dịch. Phiên bản 5 bổ sung các cột truy vấn của lịch hẹn theo mục 6.2, gồm mã lịch, ngày, giờ bắt đầu và kết thúc, loại lịch, triệu chứng và lý do hủy. Cột `created_by` liên kết tài khoản đặt lịch. Với lịch cũ, máy chủ khôi phục người đặt từ nhật ký tạo lịch khi xác định được tài khoản. Lược đồ có đủ 31 tên bảng nghiệp vụ nêu tại mục 6.1, cùng các bảng hỗ trợ. Khi cần quay lại, khởi chạy phiên bản cũ với bản SQLite đã sao lưu trước lần nâng cấp.

## Đối chiếu yêu cầu

| Mã | Luồng đã nối trong bản hiện tại |
|---|---|
| FR-01 | Đăng nhập email/SĐT, OTP kiểm thử cho bệnh nhân, khóa/mở, cấp tài khoản theo hồ sơ, đổi mật khẩu ban đầu và thu hồi phiên. |
| FR-02 | Hồ sơ người bệnh, hồ sơ nhân sự, tài khoản và hồ sơ bác sĩ được liên kết riêng. Khách vãng lai tiếp tục đặt khám khi chưa tạo tài khoản. |
| FR-03 | Ma trận 0/V/P/T trong SQLite, kiểm tra action và phạm vi đối tượng trên máy chủ. |
| FR-04 | Chủ cấp tài khoản và đổi vai trò, Admin khóa tài khoản thông thường. Thay đổi quyền thu hồi phiên và ghi nhật ký. |
| FR-05 | Quản lý nhân sự tạo và cập nhật hồ sơ nghiệp vụ. Hồ sơ quản lý bảo vệ giới hạn cập nhật. |
| FR-06 | Bác sĩ, điều dưỡng và lễ tân khai báo rảnh/bận theo ca. |
| FR-07 | Ca sáng 07:00–14:00, chiều 14:00–21:00, ca khám/ca trực, phòng, sức chứa và nhân sự hỗ trợ. |
| FR-08 | Gợi ý người thay theo ca, vai trò và chuyên khoa hoạt động. Thay thế có xác nhận, lý do, cập nhật lịch và thông báo. |
| FR-09 | Quản lý danh mục dịch vụ, chuyên khoa liên kết, vùng cơ thể, giá và trạng thái thực hiện nội bộ. |
| FR-10 | Tra cứu SĐT, mã bệnh nhân hoặc họ tên và ngày sinh. Hồ sơ khác dùng chung SĐT cần ngày sinh và xác nhận của lễ tân. Tự đăng ký bằng OTP bị chặn khi một số có nhiều hồ sơ để tránh liên kết nhầm. |
| FR-11 | Chọn dịch vụ đúng chuyên khoa, bác sĩ và khung giờ. Đổi giữ mã, hủy giải phóng chỗ. Chủ cấu hình ngưỡng đổi/hủy. |
| FR-12 | Kiểm tra lịch quá khứ, ca trùng, bệnh nhân trùng giờ và sức chứa, bảo toàn dữ liệu khi gửi trùng. |
| FR-13 | Tiếp nhận lịch đúng ngày, cấp số hàng chờ, ngăn tiếp nhận lặp. Luồng dùng `BOOKED → ARRIVED → IN_PROGRESS → COMPLETED` và các trạng thái kết thúc phù hợp. |
| FR-14 | Giao ca ba nhóm, lưu từng dòng bàn giao, hai lễ tân xác nhận theo ca sáng và chiều. |
| FR-15 | Điều dưỡng được phân công ghi sinh hiệu và chuyển hàng đợi cho bác sĩ. |
| FR-16 | Bác sĩ xem hồ sơ trong phạm vi phân công, tiền sử, dị ứng, sinh hiệu, kết quả cũ và nội dung bổ sung. |
| FR-17 | Chỉ định có lý do, chuẩn bị, hủy có lý do, ghi kết quả; dịch vụ ngoài có nơi thực hiện và không tính vào hóa đơn phòng khám. |
| FR-18 | Kết luận, đơn kê, lời dặn, kế hoạch tái khám, khóa dữ liệu gốc và ghi bản bổ sung có lý do. |
| FR-19 | Kế hoạch từ bác sĩ, đặt lịch liên kết và nhắc khi đến hạn; trạng thái cập nhật trong giao dịch. |
| FR-20 | Dòng tiền khám và từng dịch vụ nội bộ đã làm. Tổng tiền VND tính tại máy chủ. |
| FR-21 | Thu từng phần, xác nhận và chống trùng mã chuyển khoản, biên nhận in/lưu PDF. Hoàn tiền có chứng từ và phê duyệt tách nhiệm vụ. |
| FR-22 | Lễ tân ghi nhận liên hệ nhiều lần, hỗ trợ đặt/đổi/hủy trong phạm vi dữ liệu hành chính. |
| FR-23 | Danh mục phòng và thiết bị, trạng thái, số lượng, biến động nhập/xuất có chứng từ. Hệ thống cảnh báo lịch có thể bị ảnh hưởng tại phòng. Kỹ thuật và quản lý vận hành có thể đặt hạn kiểm tra bảo trì và nhận một thông báo khi đến hạn. |
| FR-24 | Đề xuất của điều dưỡng/kỹ thuật, quyết định và hạn mức của Chủ, kế toán đối soát chứng từ, thông báo kết quả. |
| FR-25 | Khóa ca, tính lương bác sĩ và nhân sự hỗ trợ, điều chỉnh có lý do/chứng từ, chặn tính lặp, lập–kiểm soát–duyệt và ghi chi. |
| FR-26 | Báo cáo theo kỳ, tải theo ngày, vắng/thay, doanh thu theo quyền và xuất CSV. |
| FR-27 | Audit theo người, vai trò, thời điểm, requestId và đối tượng. Lưu trạng thái trước/sau của lịch hẹn, các lần truy cập báo cáo và các lần đổi quyền bị từ chối. |
| FR-28 | Phiếu chuyển viện có lý do, mức độ và nơi tiếp nhận. Hệ thống lưu kết luận, dừng dịch vụ chưa thực hiện, báo nhân sự được phân công và hỗ trợ in/lưu PDF theo quyền. |
| FR-29 | JSON UTF-8 mỗi dòng, ID tương quan, phiên, quyền, giao dịch, kiểm soát trùng và giới hạn kết nối. Android gửi mã ca đã chọn để máy chủ xác định bác sĩ, phòng và kiểm tra ca còn phù hợp. Android thử gửi lại một lần với cùng `requestId` khi lỗi kết nối trong phiên. Có TLS và chỉ số vận hành theo action. |
| FR-30 | Thông báo trong ứng dụng cho lịch, thay ca, nhắc tái khám, đề xuất và duyệt điều chỉnh thanh toán. Có trạng thái đã đọc. |

### Phạm vi nghiệm thu

Môi trường đã dùng là Windows, Android Studio, Pixel 5 Emulator và máy chủ TCP local với dữ liệu giả. OTP kiểm thử dùng tệp cục bộ theo thỏa thuận. Chứng thư và kênh OTP vận hành, yêu cầu lưu trữ theo quy định, ngưỡng tải mục tiêu và lịch diễn tập phục hồi tại phòng khám thuộc môi trường nghiệm thu thực tế. Vẫn cần kiểm thử toàn bộ ca dương/âm trên thiết bị thực. Các chức năng được mở từ màn hình theo vai trò và máy chủ kiểm tra quyền.
