# GHuyChess Android v1.5 — WebView + Stockfish offline

## Nội dung
- Chess.com và Lichess mở bên trong ứng dụng qua WebView; bàn cờ chơi chính là bàn cờ website.
- Giao diện đen/đỏ, menu nổi kéo được và lưu vị trí, dấu trang, lịch sử, hồ sơ cơ bản.
- Tích hợp Stockfish ARM64 do người dùng cung cấp dưới dạng Android executable trong `app/src/main/assets/stockfish-arm64`.
- Màn hình phân tích UCI nhận FEN và độ sâu 1–24; phân tích chỉ dành cho thế cờ luyện tập riêng hoặc ván đã kết thúc.

## Yêu cầu / giới hạn
- Engine đính kèm là ELF AArch64, static, được build cho Android API 29 (Android 10) trở lên. Chỉ thiết bị ARM64 tương thích mới chạy được; thiết bị 32-bit hoặc Android cũ hơn không phù hợp.
- Ứng dụng chép engine vào thư mục riêng và thử chạy bằng `ProcessBuilder`. Chính sách SELinux/no-exec hoặc firmware của một số thiết bị có thể chặn việc chạy executable từ thư mục ứng dụng. Cần kiểm thử trên thiết bị thật; chưa tuyên bố engine chạy được trên mọi máy.
- Môi trường tạo gói hiện tại không có Android SDK/Gradle đầy đủ, nên ZIP mã nguồn đã tạo nhưng APK chưa được build.
- Không có hỗ trợ engine trong trận Chess.com/Lichess đang diễn ra, không tự di chuyển quân và không tự chơi online.

## Build
Mở thư mục `GHuyChess-Android` bằng Android Studio có Android SDK 35 và Gradle plugin tương thích. Cài đặt trên thiết bị ARM64 Android 10+ để kiểm thử engine. Nếu Android chặn thực thi binary trong `filesDir`, cần chuyển sang giải pháp NDK/JNI được build đúng cách thay vì giả định rằng engine đã chạy.

## Stockfish license
Stockfish là phần mềm GPLv3. Thông báo bản quyền và mã nguồn tương ứng được cung cấp trong `licenses/stockfish/`. Giữ lại các thông tin này khi phân phối bản build có chứa engine.
