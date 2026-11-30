# AI Study - Tài Liệu Hướng Dẫn Kỹ Thuật & Software Package

---

## 1. GIỚI THIỆU & BỘ SOFTWARE PACKAGE NỘP KÈM

### 1.1 Giới thiệu Ứng dụng
**AI Study** là ứng dụng di động hỗ trợ học tập thông minh phát triển trên nền tảng **Android Native (Kotlin)**. Ứng dụng kết hợp trí tuệ nhân tạo (Google Gemini API) nhằm cung cấp giải pháp toàn diện cho học sinh/sinh viên:
- Giải đáp bài tập lý thuyết và bài tập hình ảnh qua camera/thư viện.
- Tự động tạo và chấm điểm bài tập trắc nghiệm cá nhân hóa theo chủ đề.
- Quản lý tiến trình học tập theo mô hình Gamification (Điểm XP, Chuỗi ngày học Streak, Cấp độ, Huy hiệu, Bảng xếp hạng).
- Nhắc nhở học tập hàng ngày tự động qua hệ thống thông báo Android (`WorkManager`).

### 1.2 Thông tin Phiên bản Phát hành (Release Version)
- **Tên ứng dụng:** AI Study
- **Package Name (Application ID):** `com.aistudy.aistudy`
- **Phiên bản (Version Name):** `1.0` (Release Version `v1.0`)
- **Mã phiên bản (Version Code):** `1`
- **Ngôn ngữ phát triển:** 100% Kotlin

### 1.3 Cấu trúc Bộ Software Package Nộp Kèm
Bộ mã nguồn nộp kèm được tổ chức chuẩn theo kiến trúc Android Gradle Project:

```
AIStudy/
├── app/                                  # Module ứng dụng chính
│   ├── src/main/java/com/aistudy/aistudy/ # Mã nguồn Kotlin
│   │   ├── answer/                       # Hiển thị chi tiết bài giải & hành động
│   │   ├── ask/                          # Phân hệ Hỏi đáp AI & GeminiClient API
│   │   ├── auth/                         # Đăng ký, Đăng nhập, Băm mật khẩu (SHA-256)
│   │   ├── database/                     # Thực thể Room DB, DAO & AppDatabase
│   │   ├── history/                      # Quản lý & hiển thị lịch sử hỏi đáp
│   │   ├── home/                         # Trang chủ, lối tắt tính năng & tiến độ
│   │   ├── notify/                       # Lập lịch thông báo học tập (WorkManager)
│   │   ├── onboarding/                   # Luồng khởi chạy & cá nhân hóa mục tiêu
│   │   ├── progress/                     # Thống kê XP, Streak, Badges & Leaderboard
│   │   ├── quiz/                         # Hệ thống trắc nghiệm & tính điểm
│   │   └── xp/                           # Quy tắc XP, Mở khóa danh hiệu & Seed Data
│   ├── src/main/res/                     # Tài nguyên UI (Layouts XML, Drawables, Values)
│   ├── src/main/AndroidManifest.xml      # Khai báo Quyền, Activity, Worker & Provider
│   ├── keepRules/rules.keep              # Cấu hình R8 / ProGuard Keep Rules
│   └── build.gradle.kts                  # Gradle Script riêng cho module app
├── gradle/                               # Thư viện Gradle Wrapper
├── build.gradle.kts                      # Gradle Script cấp Root
├── settings.gradle.kts                   # Khai báo Module & Repository
├── local.properties                      # Tập tin biến môi trường cục bộ (Chứa API Key)
└── README.md                             # Tài liệu hướng dẫn & Báo cáo kỹ thuật nộp kèm
```

---

## 2. HƯỚNG DẪN MÔI TRƯỜNG PHÁT TRIỂN & VẬN HÀNH (ENVIRONMENT SETUP)

Để biên dịch và chạy ứng dụng thành công, máy tính phát triển cần đáp ứng các thông số cấu hình sau:

| Thành phần | Yêu cầu tối thiểu / Khuyến nghị |
| :--- | :--- |
| **Hệ điều hành** | Windows 10/11 (64-bit), macOS Monterey trở lên, hoặc Linux (Ubuntu 20.04+) |
| **IDE** | Android Studio Koala / Jellyfish / Ladybug (2024.1+) trở lên |
| **JDK Version** | OpenJDK 11 hoặc Java 17 |
| **Kotlin Version** | 2.0+ (Sử dụng KSP - Kotlin Symbol Processing) |
| **Compile SDK (`compileSdk`)** | **36** (Android 15 / Extension) |
| **Target SDK (`targetSdk`)** | **36** |
| **Min SDK (`minSdk`)** | **33** (Yêu cầu thiết bị từ Android 13.0 trở lên) |
| **Thiết bị kiểm thử** | Android Emulator (Pixel 6/7/8, API level 33-36) hoặc thiết bị Android thật đã bật *USB Debugging* |

---

## 3. CẤU HÌNH BIẾN MÔI TRƯỜNG & BẢO MẬT (ENVIRONMENT VARIABLES)

Ứng dụng tích hợp dịch vụ **Google Gemini Generative AI API** để xử lý câu hỏi bài tập.

### 3.1 Các bước cấu hình biến môi trường `GEMINI_API_KEY`:
1. Tại thư mục gốc của dự án (`AIStudy/`), tạo (hoặc mở) tập tin `local.properties`.
2. Thêm dòng khai báo API Key như sau:
   ```properties
   GEMINI_API_KEY=AIzaSyYourActualGeminiApiKeyHere
   ```
3. Khi thực hiện Sync dự án, hệ thống Gradle (`app/build.gradle.kts`) sẽ tự động đọc biến `GEMINI_API_KEY` từ `local.properties` và nhúng vào `BuildConfig.GEMINI_API_KEY`:
   ```kotlin
   val geminiApiKey = localProperties.getProperty("GEMINI_API_KEY", "")
   defaultConfig {
       buildConfigField("String", "GEMINI_API_KEY", "\"$geminiApiKey\"")
   }
   ```

### 3.2 Quy tắc Bảo mật & Chế độ AI Fallback (Offline Mode):
- 🛡️ **Bảo mật:** Tập tin `local.properties` được liệt kê trong `.gitignore`, đảm bảo không để lộ API Key hoặc mật khẩu thật trên kho lưu trữ Git hoặc trong tài liệu báo cáo.
- 🔄 **Chế độ AI Fallback (Offline Testing Mode):** Nếu biến `GEMINI_API_KEY` để trống hoặc chưa được cấu hình, lớp `GeminiClient` sẽ tự động phát hiện và kích hoạt chế độ tạo phản hồi mẫu nội bộ (Mock Response). Nhờ đó, người đánh giá có thể thử nghiệm toàn bộ luồng ứng dụng mà không bắt buộc phải có API Key thật.

---

## 4. HƯỚNG DẪN BUILD & RUN (BIÊN DỊCH VÀ VẬN HÀNH)

### 4.1 Thao tác biên dịch trên Android Studio (Khuyến nghị)
1. Mở **Android Studio** -> Chọn `File` -> `Open...` -> Trỏ đến thư mục `AIStudy`.
2. Đợi Android Studio tiến hành **Gradle Sync** tự động và tải đầy đủ các thư viện phụ thuộc (`Room`, `WorkManager`, `Material3`, `ConstraintLayout`).
3. Kết nối thiết bị Android thật (đã bật Developer Options & USB Debugging) hoặc khởi chạy **Android Emulator** (API 33+).
4. Nhấn phím tổ hợp **`Shift + F10`** (hoặc nút biểu tượng **Play (Run)** trên thanh công cụ) để cài đặt và chạy ứng dụng.

### 4.2 Biên dịch bằng dòng lệnh (Gradle Wrapper CLI)
Dành cho việc kiểm thử tự động hoặc đóng gói ứng dụng:

- **Làm sạch dự án (Clean build):**
  ```bash
  ./gradlew clean
  ```

- **Biên dịch bản APK Debug (Build APK):**
  ```bash
  ./gradlew assembleDebug
  ```
  *Tập tin APK kết quả được tạo tại:* `app/build/outputs/apk/debug/app-debug.apk`

- **Cài đặt trực tiếp ứng dụng lên thiết bị đang kết nối:**
  ```bash
  ./gradlew installDebug
  ```

- **Chạy các bài Unit Test:**
  ```bash
  ./gradlew test
  ```

---

## 5. GHI CHÚ KIẾN TRÚC, CƠ SỞ DỮ LIỆU & API (ARCHITECTURE & API NOTES)

### 5.1 Kiến trúc Ứng dụng (Application Architecture)
Ứng dụng được thiết kế theo kiến trúc chuẩn Android Native gồm các thành phần chính:

```
               +-------------------------------------------------+
               |                UI Layer (Views)                 |
               | Activity (Main, Auth, Onboarding, Quiz, Answer) |
               | Fragments (Home, Ask, History, Progress)        |
               +-----------------------+-------------------------+
                                       |
                   +-------------------+-------------------+
                   |                                       |
                   v                                       v
    +------------------------------+       +-------------------------------+
    |  Data & Network Layer        |       |  Background Worker Layer      |
    |  - GeminiClient (HTTP REST)  |       |  - WorkManager                |
    |  - PasswordHasher (SHA-256)  |       |  - DailyLearningWorker        |
    +--------------+---------------+       +---------------+---------------+
                   |                                       |
                   v                                       v
    +--------------------------------------------------------------+
    |                  Local Database Layer                        |
    |  Room Database (aistudy.db)                                  |
    |  - User, Profile, QuestionAnswer, QuizSession, QuizItem...   |
    +--------------------------------------------------------------+
```

1. **Phân hệ Giao diện (UI Layer):**
   - **Xác thực & Luồng đầu:** `LoginActivity`, `RegisterActivity`, `OnboardingActivity`.
   - **Điều hướng chính (`MainActivity`):** Sử dụng `BottomNavigationView` chuyển đổi giữa 4 Fragment chính (`HomeFragment`, `AskFragment`, `HistoryFragment`, `ProgressFragment`).
   - **Màn hình chức năng chuyên biệt:** `EditProfileActivity` (cập nhật hồ sơ cá nhân & đổi mật khẩu), `AnswerActivity` (xem chi tiết bài giải AI) và `QuizActivity` (luyện tập trắc nghiệm).

2. **Cơ sở dữ liệu cục bộ (Room Local Database - `aistudy.db`):**
   Cơ sở dữ liệu Room hỗ trợ lưu trữ chuẩn `ORM` với 6 thực thể (Entities):
   - `User`: Lưu thông tin tài khoản (`id`, `email`, `password_hash`).
   - `Profile`: Quản lý hồ sơ cá nhân (`user_id`, `display_name`, `target_subject`, `daily_goal_minutes`, `streak_days`, `total_xp`).
   - `QuestionAnswer`: Lưu trữ lịch sử câu hỏi văn bản/hình ảnh, lời giải chi tiết và thời gian hỏi.
   - `QuizSession`: Quản lý các phiên trắc nghiệm (`session_id`, `score`, `total_questions`, `completed_at`).
   - `QuizItem`: Lưu từng câu hỏi trắc nghiệm chi tiết trong phiên.
   - `Friend`: Quản lý danh sách bạn bè và dữ liệu điểm thi đua trên Bảng xếp hạng.

3. **Bảo mật Thông tin Người dùng:**
   - Mật khẩu được mã hóa một chiều bằng thuật toán `SHA-256` kết hợp Salt thông qua lớp `PasswordHasher` trước khi lưu vào SQLite.

4. **Tác vụ Nền & Thông báo (`WorkManager`):**
   - `DailyLearningWorker` kết hợp `NotificationScheduler` định kỳ lên lịch nhắc nhở người dùng quay lại học tập hàng ngày.
   - Sử dụng `NotificationHelper` khởi tạo Notification Channel (`aistudy_daily_reminder`) tương thích chuẩn Android 13+ (xử lý quyền `POST_NOTIFICATIONS`).

### 5.2 Tích hợp API Google Gemini (`GeminiClient`)
- **API Endpoint:** `https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent`
- **Phương thức:** HTTP POST qua kết nối `HttpURLConnection`.
- **Dữ liệu đa phương thức (Multimodal Payload):**
  - **Text Prompt:** Gửi câu hỏi văn bản của người dùng kèm chỉ dẫn prompt cấu trúc bài giải.
  - **Image Prompt:** Chuyển đổi file ảnh được chọn từ thiết bị sang dạng chuỗi `Base64` (`image/jpeg` hoặc `image/png`) và gửi đính kèm trong mảng `inline_data`.

---

## 6. HƯỚNG DẪN SỬ DỤNG VÀ CÁC TÍNH NĂNG CHÍNH (USER GUIDE)

1. **Xác thực Tài khoản (Authentication):**
   - Đăng ký tài khoản mới bằng Email và Mật khẩu.
   - Đăng nhập hệ thống (thông tin được duy trì qua `SharedPreferences`).

2. **Cá nhân hóa Học tập (Onboarding):**
   - Lựa chọn môn học mục tiêu (Toán học, Vật lý, Hóa học, Tiếng Anh,...).
   - Thiết lập thời lượng học tập mong muốn hàng ngày.

3. **Hỏi Đáp Thông Minh Với AI (Ask AI):**
   - **Nhập văn bản:** Nhập các câu hỏi lý thuyết hoặc bài tập cần giải.
   - **Tải ảnh bài tập:** Đính kèm ảnh chụp bài tập từ bộ sưu tập hoặc camera.
   - **Nhận kết quả:** AI phân tích và trả về các bước giải chi tiết, công thức và lời khuyên.

4. **Luyện Tập Trắc Nghiệm (Practice Quiz):**
   - Chọn bộ bài tập trắc nghiệm theo chủ đề.
   - Thực hiện trả lời từng câu hỏi với giao diện trực quan.
   - Nhận điểm số ngay sau khi nộp bài và được cộng điểm XP tương ứng.

5. **Gamification - Động Lực Học Tập (Progress & Gamification):**
   - **Streak:** Theo dõi số ngày học tập liên tục.
   - **XP & Level:** Tích lũy điểm kinh nghiệm để thăng cấp.
   - **Bảng xếp hạng (Leaderboard):** So sánh điểm số và cấp độ với danh sách bạn bè.
   - **Huy hiệu (Badges):** Mở khóa các danh hiệu học tập khi đạt cột mốc XP hoặc Streak.

6. **Lịch Sử Học Tập (History):**
   - Xem lại danh sách toàn bộ các câu hỏi đã hỏi trước đó.
   - Mở lại nội dung câu trả lời chi tiết bất kỳ lúc nào.

7. **Chỉnh Sửa Hồ Sơ & Đổi Mật Khẩu (Edit Profile):**
   - Truy cập từ nút **Chỉnh sửa** tại Tab Tiến độ (**Progress**).
   - Cập nhật Họ và tên / Biệt danh hiển thị.
   - Thay đổi Trình độ học vấn (`level`), Môn học quan tâm (`subjects`), và Phong cách bài giải AI (`style`).
   - Thay đổi Mật khẩu tài khoản (yêu cầu xác thực mật khẩu hiện tại).

---

## 7. TÀI KHOẢN DEMO & HƯỚNG DẪN TÁI LẬP THỬ NGHIỆM (TESTING GUIDE)

### 7.1 Tài khoản Thử nghiệm Mẫu (Controlled Demo Account)
Người đánh giá có thể tự tạo tài khoản mới hoặc sử dụng thông tin tài khoản demo sẵn có dưới đây để kiểm thử:
- **Tài khoản mặc định (đã tạo sẵn dữ liệu mẫu):**
  - **Email:** `phannhutdang10052005@gmail.com`
  - **Mật khẩu:** `123456`
- **Tài khoản thử nghiệm:**
  - **Email:** `nghihv@gmail.com`
  - **Mật khẩu:** `123456789`

### 7.2 Quy trình Tái lập Kịch bản Thử nghiệm (Step-by-Step Test Plan)

#### 🧪 Test Case 1: Kiểm thử Đăng ký & Đăng nhập
1. Khởi chạy ứng dụng -> Tại màn hình Login, chọn *Đăng ký ngay*.
2. Nhập Email: `nghihv@gmail.com` và Mật khẩu: `123456789`.
3. Nhấn *Đăng ký*.
4. **Kỳ vọng:** Tài khoản được tạo thành công vào DB `aistudy.db` (mật khẩu băm SHA-256), ứng dụng chuyển hướng vào màn hình Onboarding/Trang chủ.

#### 🧪 Test Case 2: Kiểm thử Hỏi đáp AI bằng Văn bản (Text Prompt)
1. Tại giao diện chính, chọn Tab **Ask AI**.
2. Nhập câu hỏi: *"Hãy giải giúp tôi phương trình bậc hai: x^2 - 5x + 6 = 0"*.
3. Nhấn nút **Gửi**.
4. **Kỳ vọng:** Ứng dụng hiển thị chỉ báo đang xử lý, sau đó trả về lời giải từng bước (x=2 và x=3) qua Gemini API (hoặc qua Chế độ Fallback nếu chưa nhập API Key).

#### 🧪 Test Case 3: Kiểm thử Hỏi đáp AI bằng Hình ảnh (Multimodal Prompt)
1. Tại Tab **Ask AI**, nhấn vào biểu tượng **Đính kèm hình ảnh**.
2. Chọn một bức ảnh bài tập từ bộ sưu tập thiết bị.
3. Nhấn **Gửi**.
4. **Kỳ vọng:** Ảnh được hiển thị xem trước, sau khi gửi ứng dụng mã hóa Base64 thành công và hiển thị phản hồi phân tích bài tập theo ảnh.

#### 🧪 Test Case 4: Kiểm thử Bài tập Trắc nghiệm (Quiz) & Cộng điểm XP
1. Tại Trang chủ (Home), chọn nút **Bắt đầu làm Quiz**.
2. Lần lượt chọn đáp án cho các câu hỏi trắc nghiệm.
3. Nhấn **Nộp bài**.
4. **Kỳ vọng:** Màn hình hiển thị điểm số, số câu đúng/sai, và thông báo số điểm XP nhận được. Phiên Quiz được ghi lại trong bảng `quiz_sessions`.

#### 🧪 Test Case 5: Kiểm thử Tiến độ & Bảng xếp hạng (Progress Tab)
1. Chuyển sang Tab **Progress** (Tiến độ).
2. Kiểm tra các thông số:
   - Tổng điểm **XP** đã được cộng thêm từ phiên Quiz.
   - Chuỗi ngày **Streak** được ghi nhận.
   - Thứ hạng của tài khoản `nghihv@gmail.com` hiển thị chính xác trên **Bảng xếp hạng (Leaderboard)**.

#### 🧪 Test Case 6: Kiểm thử Xem lại Lịch sử (History Tab)
1. Chuyển sang Tab **History** (Lịch sử).
2. **Kỳ vọng:** Danh sách hiển thị các câu hỏi đã gửi ở Test Case 2 & 3. Nhấp vào một mục để mở lại chi tiết câu trả lời bài giải.

#### 🧪 Test Case 7: Kiểm thử Chỉnh sửa Hồ sơ & Đổi mật khẩu
1. Chuyển sang Tab **Progress** (Tiến độ) -> Nhấn nút **Chỉnh sửa**.
2. Nhập Tên hiển thị mới (VD: `Nguyễn Văn Nghi`).
3. Thay đổi Trình độ học vấn, Môn học yêu thích hoặc Phong cách trả lời AI.
4. Nhập mật khẩu hiện tại `123456789`, nhập mật khẩu mới `987654321` và xác nhận.
5. Nhấn **Lưu thay đổi**.
6. **Kỳ vọng:** Ứng dụng báo *"Cập nhật hồ sơ thành công!"*, tên mới hiển thị trên giao diện và các câu hỏi AI tiếp theo sẽ tự động điều chỉnh theo cấu hình mới.
