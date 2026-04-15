# Bài 5: Hệ thống Quản lý Tour Du lịch (Travel Booking)

## 1. Thiết kế Kiến trúc & Logic

### 1.1. Các công cụ và Annotation được sử dụng
Dựa trên các quy tắc nghiệp vụ, hệ thống sử dụng kết hợp các standard annotation của Jakarta Bean Validation và các custom annotation:

- **Mã Tour (tourCode):** 
  - Standard Annotation: `@NotBlank` (không được để trống), `@Pattern(regexp = "^(VN_|INT_)\\d{5}$", message = "Mã tour phải bắt đầu bằng VN_ hoặc INT_ và theo sau là 5 chữ số")` trường hợp dùng field-level validation mặc định.
- **Giá tiền (adultPrice, childPrice lớn hơn 0):**
  - Standard Annotation: `@NotNull`, `@Positive(message = "Giá tiền phải lớn hơn 0")` trên từng trường (field-level).
- **Quy tắc Giá trẻ em nhỏ hơn hoặc bằng giá người lớn:**
  - Custom Class-level Annotation: `@ValidTourPrice` sẽ được đặt trên class `TourDto` để so sánh chéo 2 trường `adultPrice` và `childPrice`.
- **Lịch trình (Ngày khởi hành từ ngày hôm nay trở đi):**
  - Standard Annotation: `@NotNull`, `@FutureOrPresent(message = "Ngày khởi hành phải từ hôm nay trở đi")` (field-level).
- **Lịch trình (Ngày kết thúc phải sau ngày khởi hành):**
  - Custom Class-level Annotation: `@ValidDateRange` đặt trên class `TourDto` để kiểm tra `endDate` có diễn ra sau `startDate` hay không.

### 1.2. Luồng dữ liệu (Data Flow)
1. **User Action:** Người dùng điền thông tin vào form trên trình duyệt và ấn nút "Submit Form" (gửi POST request đến `/tours/create`).
2. **Controller Request Binding:** Dữ liệu từ form được Spring MVC tự động map vào đối tượng `TourDto`.
3. **Validation Process:** 
   - Thông qua annotation `@Valid` hoặc `@Validated` tại tham số của Controller, Spring kích hoạt Validator.
   - Trình tự kiểm tra: Các field-level annotations (`@NotBlank`, `@Pattern`, `@Positive`, `@FutureOrPresent`) chạy trước. Nếu hợp lệ hoặc được cấu hình chạy đồng thời, các class-level validator (`@ValidTourPrice`, `@ValidDateRange`) sẽ kích hoạt.
4. **Error Handling:** Bất kỳ lỗi nào (validation fail) sẽ được đưa vào đối tượng `BindingResult` nằm ngay sau tham số `TourDto` trong hàm xử lý của Controller.
5. **Response:** 
   - Nếu `BindingResult.hasErrors()` là `true`, Controller trả về lại view hiển thị form (ví dụ: `create-tour.html`).
   - Dữ liệu cũ đã nhập và danh sách lỗi được View template (Thymeleaf) tiếp nhận. Các thẻ validation như `th:errors` kết hợp với class CSS chữ đỏ sẽ hiển thị chi tiết thông báo lỗi ngay dưới field bị sai. Nếu thành công sẽ redirect về trang danh sách hoặc thông báo tạo thành công.

---

## 2. Kịch bản Test rủi ro (Risk Testing)

Để đảm bảo hệ thống không bị 500 Crash Server và bóc tách được các dữ liệu sai lệch do người dùng đưa vào một cách cố tình, cần quan tâm đến 3 kịch bản phòng ngự chính như sau:

| STT | Kịch bản / Input độc hại | Kỳ vọng - Hành vi mong đợi của Hệ thống | Giải thích cách phòng thủ của hệ thống |
|---|---|---|---|
| **1** | **XSS & SQLi Injection thông qua Mã Tour:**<br>Người dùng cố ý truyền đoạn mã `<script>alert(1)</script>` hoặc `' OR 1=1 --` vào trường `tourCode`. | Báo lỗi ở màn hình: "Mã tour phải bắt đầu bằng VN_ hoặc INT_ và theo sau là 5 chữ số (VD: VN_12345)". Không xảy ra thực thi script. | Dựa vào standard validation `@Pattern(regexp = "^(VN_\|INT_)\\d{5}$")` ở mức backend. Tất cả mã ký tự nằm ngoài format cố định bị Block và chặn đứng tự động ngay tại lớp Validation, không cho mã độc chui vào Database hay render ra View để trở thành lỗ hổng XSS. Bản thân file Thymeleaf dùng `th:field` thay vì `th:utext` cũng tự động escape HTML entities khi in lại input. |
| **2** | **Type Mismatching trên các trường Number và Date:**<br>Cố tình viết văn bản chữ vào `adultPrice`, ví dụ: `"Một triệu đồng"`. Hoặc gửi ngày tháng không tồn tại lên hệ thống như `"35-13-2027"` cho trường `startDate`. | Validation thất bại do sai kiểu dữ liệu. Hệ thống in ra lỗi default của Spring hoặc lỗi convert data ngay trên form thay vì Crash Server báo lỗi 500 Internal Server Error. | Quá trình parse input qua `TourDto` được Spring ModelAttribute xử lý bảo vệ với lỗi TypeMismatch. Dữ liệu khi không ép kiểu được sẽ được ném vào `BindingResult` dưới dạng FieldError, do đó App không bao giờ dính Unhandled Exception. Controller sau khi thấy `result.hasErrors() == true` sẽ lập tức trả về file View cùng với các giá trị bị lỗi để thông báo. |
| **3** | **Cố tình pass qua Client-side rule (Bỏ attribute min/Max trên HTML):**<br>Hackers bắt HTTP Request bằng công cụ ngoài như Postman hoặc Intercept bằng BurpSuite, ép truyền giá bằng giá trị âm (`adultPrice: -100`) và cho trẻ em mức giá lên 1 tỷ (`childPrice: 1000000000`). | Báo lỗi màu đỏ dưới ô giá: "Giá tiền phải lớn hơn 0" (đối với người lớn) và "Giá trẻ em phải nhỏ hơn hoặc bằng giá người lớn" theo đúng yêu cầu nghiệp vụ. | Dù bị can thiệp ở HTML/Client-side, Validator trên Java luôn là chốt khóa cuối cùng bảo vệ logic. Annotation `@Positive` từ package jakarta.validation tự động chặn các số âm, đồng thời custom annotation `@ValidTourPrice` hoạt động ngầm định bằng cách gọi `isValid()` so sánh 2 tham số, trả lỗi về đúng trường `childPrice` bằng `context.buildConstraintViolationWithTemplate()`. |

Tất cả các cơ chế trên giúp giảm thiểu tối đa các request độc hại mà ứng dụng phải xử lý tới các lớp Serivce, DAO (Database), giúp VietTravel sở hữu một hệ thống sạch và ổn định.
