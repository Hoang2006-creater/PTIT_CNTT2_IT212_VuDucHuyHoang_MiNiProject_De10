# Software Requirements Specification (SRS) Addendum: eKYC Integration

## 1. Functional Requirements (Yêu cầu chức năng)

### 1.1. Trạng thái eKYC của khách hàng (eKYC Status)
* Hệ thống quản lý thông tin xác minh danh tính (eKYC) của mỗi khách hàng (`Customer`) qua thuộc tính `kycStatus`.
* Các trạng thái eKYC hợp lệ bao gồm:
  * `UNVERIFIED`: Chưa xác minh danh tính.
  * `PENDING`: Thông tin xác minh đang chờ hệ thống kiểm duyệt.
  * `VERIFIED`: Đã hoàn tất xác minh danh tính thành công.

### 1.2. Quy định xác minh eKYC khi chuyển khoản quốc tế (International Transfer)
* Hệ thống phải kiểm tra số tiền giao dịch và trạng thái eKYC của khách hàng thực hiện giao dịch trước khi khởi tạo lệnh chuyển khoản quốc tế.
* **Quy tắc xác minh ngưỡng giao dịch**:
  * Khi giá trị giao dịch chuyển khoản quốc tế sau khi quy đổi **lớn hơn 1000 USD**: Khách hàng chỉ được phép thực hiện giao dịch khi trạng thái eKYC của tài khoản là **VERIFIED**.
  * Nếu trạng thái eKYC là **UNVERIFIED** hoặc **PENDING**, hệ thống phải **từ chối giao dịch**, chặn tiến trình xử lý, và trả về thông điệp lỗi cụ thể:
    > "Giao dịch bị từ chối do tài khoản chưa hoàn tất xác minh danh tính eKYC."
  * Khi giá trị giao dịch chuyển khoản quốc tế sau khi quy đổi **nhỏ hơn hoặc bằng 1000 USD**: Cho phép thực hiện giao dịch mà không yêu cầu kiểm tra trạng thái eKYC (áp dụng với mọi trạng thái eKYC).

---

## 2. Business Rules (Quy tắc nghiệp vụ)

| Mã luật | Tên quy tắc | Mô tả chi tiết |
| :--- | :--- | :--- |
| **BR-01** | Bắt buộc có trạng thái eKYC | Tất cả hồ sơ khách hàng (`Customer`) lưu trữ trong hệ thống ngân hàng đều phải sở hữu thuộc tính trạng thái eKYC (`kycStatus`) hợp lệ. |
| **BR-02** | Hạn mức giao dịch nhỏ không bắt buộc eKYC | Giao dịch chuyển khoản quốc tế có giá trị quy đổi sang USD $\le$ 1,000 USD được phép thực hiện với mọi trạng thái eKYC (`UNVERIFIED`, `PENDING`, `VERIFIED`). |
| **BR-03** | Hạn mức giao dịch lớn bắt buộc eKYC | Giao dịch chuyển khoản quốc tế có giá trị quy đổi sang USD $>$ 1,000 USD bắt buộc trạng thái eKYC của khách hàng gửi tiền phải là `VERIFIED`. |
| **BR-04** | Cơ chế phản hồi lỗi KYC | Bất kỳ hành vi vi phạm quy tắc **BR-03** đều phải bị từ chối ngay lập tức, trả về mã trạng thái **HTTP 403 Forbidden** và thông điệp cảnh báo yêu cầu hoàn tất eKYC. |

---

## 3. Use Case Update: International Transfer

* **Use Case Name**: International Transfer (Chuyển khoản quốc tế)
* **Actor**: Customer (Khách hàng)
* **Pre-conditions (Tiền điều kiện)**:
  * Khách hàng đã đăng nhập thành công vào hệ thống.
  * Tài khoản thanh toán của khách hàng đang ở trạng thái hoạt động (`ACTIVE`).
* **Main Flow (Luồng chính)**:
  1. Khách hàng chọn chức năng chuyển khoản quốc tế.
  2. Khách hàng nhập số tiền giao dịch (`amount`) và loại tiền tệ (`VND` hoặc `USD`).
  3. Hệ thống kiểm tra số dư và thực hiện quy đổi tiền tệ sang USD theo tỷ giá $1 \text{ USD} = 25,000 \text{ VND}$.
  4. Hệ thống xác thực số tiền quy đổi $\le 1000 \text{ USD}$ hoặc trạng thái eKYC của khách hàng là `VERIFIED`.
  5. Hệ thống thực hiện trừ tiền tài khoản nguồn và hoàn tất giao dịch.
  6. Hệ thống hiển thị thông báo giao dịch thành công: `"Transfer Success"`.
* **Alternative Flow (Luồng thay thế)**:
  * Không có.
* **Exception Flow (Luồng ngoại lệ)**:
  * **EF-01: Lỗi xác minh danh tính eKYC không đạt yêu cầu**
    * *Điều kiện kích hoạt*: Số tiền sau quy đổi $> 1000 \text{ USD}$ và trạng thái eKYC của khách hàng là `UNVERIFIED` hoặc `PENDING`.
    * *Các bước xử lý*:
      1. Hệ thống từ chối thực hiện giao dịch chuyển tiền.
      2. Hệ thống ném ra ngoại lệ `KycVerificationRequiredException`.
      3. Global Exception Handler đón nhận lỗi, ghi log cảnh báo ngắn gọn (mức `WARN`).
      4. Hệ thống trả lời Client bằng HTTP Status **403 Forbidden** và JSON chứa thông điệp lỗi: *"Giao dịch bị từ chối do tài khoản chưa hoàn tất xác minh danh tính eKYC."*

---

## 4. Activity Diagram (Sơ đồ hoạt động)

```plantuml
@startuml
title Luồng kiểm tra eKYC khi chuyển khoản quốc tế

start
:Khách hàng nhập số tiền (amount) và loại tiền (currency);
if (Loại tiền tệ (currency) là gì?) then (VND)
  :Quy đổi tiền tệ sang USD:
  amountInUsd = amount / 25,000;
else (USD)
  :amountInUsd = amount;
endif

if (amountInUsd > 1000 USD?) then (Đúng)
  :Kiểm tra trạng thái eKYC của tài khoản;
  if (eKYC == VERIFIED?) then (Đúng)
    :Cho phép giao dịch;
    :Thực hiện chuyển khoản quốc tế;
    :Trả về kết quả "Transfer Success" (HTTP 200);
    stop
  else (Sai (UNVERIFIED hoặc PENDING))
    :Từ chối giao dịch;
    :Ném lỗi KycVerificationRequiredException;
    :Global Exception Handler trả về lỗi HTTP 403 Forbidden
    JSON: { "success": false, "status": 403, "message": "..." };
    stop
  endif
else (Sai (<= 1000 USD))
  :Cho phép giao dịch;
  :Thực hiện chuyển khoản quốc tế;
  :Trả về kết quả "Transfer Success" (HTTP 200);
  stop
endif
@endum
```

---

## 5. Sequence Diagram (Sơ đồ tuần tự)

```plantuml
@startuml
title Luồng giao dịch chuyển tiền quốc tế và kiểm tra eKYC

actor Khách_hàng as "Customer (Client)"
participant Controller as "InternationalTransferController"
participant Service as "InternationalTransferService"
participant Repository as "CustomerRepository"
database Database as "Database"

== Kịch bản 1: Chuyển khoản thành công (Không bị chặn eKYC) ==
Khách_hàng -> Controller: POST /api/international-transfers\n{amount, currency}
activate Controller
Controller -> Service: executeTransfer(request, email)
activate Service
Service -> Repository: findByEmail(email)
activate Repository
Repository -> Database: Truy vấn thông tin Customer
activate Database
Database --> Repository: Trả về thực thể Customer (eKYC = VERIFIED)
deactivate Database
Repository --> Service: Đối tượng Customer
deactivate Repository

Service -> Service: Quy đổi tiền tệ & Kiểm tra eKYC\n(Điều kiện thoả mãn: amountInUsd <= 1000 hoặc eKYC == VERIFIED)
Service --> Controller: Trả về kết quả "Transfer Success"
deactivate Service
Controller --> Khách_hàng: HTTP 200 OK\n{\n  "data": "Transfer Success",\n  "message": "Transaction processed successfully",\n  "code": 200\n}
deactivate Controller

== Kịch bản 2: Giao dịch bị từ chối do vi phạm quy tắc eKYC ==
Khách_hàng -> Controller: POST /api/international-transfers\n{amount, currency}
activate Controller
Controller -> Service: executeTransfer(request, email)
activate Service
Service -> Repository: findByEmail(email)
activate Repository
Repository -> Database: Truy vấn thông tin Customer
activate Database
Database --> Repository: Trả về thực thể Customer (eKYC = PENDING)
deactivate Database
Repository --> Service: Đối tượng Customer
deactivate Repository

Service -> Service: Quy đổi tiền tệ & Kiểm tra eKYC\n(Lỗi: amountInUsd > 1000 và eKYC != VERIFIED)
Service --x Controller: Throw KycVerificationRequiredException
deactivate Service

Note over Controller, Service: Exception ném ra ngoài không qua try-catch\nđược bắt tự động bởi GlobalExceptionHandler

Controller -> Controller: GlobalExceptionHandler xử lý ngoại lệ\nGhi log cảnh báo mức WARN (không in stack trace)
Controller --> Khách_hàng: HTTP 403 Forbidden\n{\n  "success": false,\n  "status": 403,\n  "message": "Giao dịch bị từ chối do tài khoản chưa hoàn tất xác minh danh tính eKYC."\n}
deactivate Controller
@endum
```

---

## 6. Non-functional Requirements (Yêu cầu phi chức năng)

### 6.1. Xử lý ngoại lệ tập trung (Centralized Exception Handling)
* Tất cả ngoại lệ phát sinh trong quá trình kiểm tra nghiệp vụ chuyển khoản (bao gồm cả lỗi kiểm tra eKYC) phải được xử lý tập trung bởi một **Global Exception Handler** sử dụng `@RestControllerAdvice` của Spring.
* **Bảo mật và chống rò rỉ dữ liệu**:
  * Console log không được in Stack Trace dài của các lỗi nghiệp vụ dự kiến (như lỗi KYC) để tránh gây nhiễu log hệ thống. Chỉ ghi nhận cảnh báo ngắn gọn ở mức log `WARN` hoặc `INFO`.
  * Response trả về phía Client tuyệt đối không chứa chi tiết mã nguồn, Stack Trace hay cấu trúc lớp của Java.
* **Cơ chế đồng bộ phản hồi**:
  * Trả về JSON lỗi thống nhất cho toàn bộ các API trong hệ thống.
  * Mã trạng thái HTTP trả về phải phản ánh chính xác chuẩn RESTful (sử dụng **HTTP 403 Forbidden** đối với các hành động bị từ chối do vi phạm điều kiện xác minh danh tính).
