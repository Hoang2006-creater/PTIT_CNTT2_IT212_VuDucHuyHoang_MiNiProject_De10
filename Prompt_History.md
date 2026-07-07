- Prompt 1 - Đọc hiểu base code
Đóng vai trò là Senior Java Spring Boot Developer.

Trước khi sinh mã nguồn, hãy đọc và phân tích base code hiện tại.

Mục tiêu:

* Xác định kiến trúc dự án (Controller, Service, Repository, Entity).
* Xác định Entity `Customer` đang được sử dụng ở đâu.
* Kiểm tra xem đã tồn tại cơ chế quản lý trạng thái định danh (KYC/eKYC) hay chưa.
* Đề xuất các file cần chỉnh sửa để bổ sung chức năng KYC.

Chưa viết code.

Chỉ phân tích và liệt kê kế hoạch chỉnh sửa theo từng bước để hạn chế ảnh hưởng đến hệ thống hiện tại.


- Prompt 2 - Thêm Enum KYC
Tiếp tục từ kết quả phân tích ở Prompt 1.

Chỉ thực hiện một nhiệm vụ:

* Tạo enum `KycStatus`.

Enum gồm:

* UNVERIFIED
* PENDING
* VERIFIED

Đặt đúng package theo cấu trúc dự án.

Không chỉnh sửa bất kỳ file nào khác.


- Prompt 3 - Cập nhật Entity Customer
Tiếp tục từ Prompt 2.

Chỉ cập nhật Entity `Customer`.

Thêm thuộc tính:

* `private KycStatus kycStatus`

Sử dụng:

* `@Enumerated(EnumType.STRING)`

Nếu cần, bổ sung giá trị mặc định.

Không chỉnh sửa Service hoặc Controller.

Giải thích ngắn gọn vì sao thay đổi này an toàn và không ảnh hưởng các chức năng hiện có.


- Prompt 4 - Tạo API chuyển khoản quốc tế
Tiếp tục từ Prompt 3.
Tạo API:

POST /api/international-transfers

Request Body gồm:

* amount
* currency

Tạo:

* DTO Request
* Controller
* Service method

Chưa thêm logic KYC.

Chỉ khởi tạo luồng nhận request và trả về kết quả thành công giả lập.

- Prompt 5 - Thêm quy đổi tiền và kiểm tra KYC
Tiếp tục từ Prompt 4.

Bổ sung logic trong Service.

Tạm sử dụng:

1 USD = 25.000 VND

Nếu currency là USD:

amountInUsd = amount

Nếu currency là VND:

amountInUsd = amount / 25000

Sau đó kiểm tra:

* Nếu amountInUsd > 1000 và Customer có KYC khác VERIFIED thì chặn giao dịch.
* Nếu amountInUsd <= 1000 thì cho phép giao dịch.
* Nếu amountInUsd > 1000 và KYC = VERIFIED thì cho phép giao dịch.

Chỉ chỉnh sửa Service.

- Prompt 6 - Global Exception Handler 
Tiếp tục từ Prompt 5.

Refactor xử lý lỗi.

Tạo:

* KycVerificationRequiredException
* GlobalExceptionHandler

Sử dụng:

* @RestControllerAdvice

Khi Customer chưa VERIFIED nhưng chuyển trên 1000 USD:

* throw KycVerificationRequiredException

Global Exception Handler trả về:

* HTTP 403 Forbidden

Message:

"Giao dịch bị từ chối do tài khoản chưa hoàn tất xác minh danh tính eKYC."

Không để Controller xử lý Exception.

- Prompt 7 - Cập nhật tài liệu SRS
Tiếp tục từ Prompt 6.

Cập nhật tài liệu SRS.

Bổ sung:

* Functional Requirement về eKYC.
* Business Rule cho giao dịch trên 1000 USD.
* Use Case International Transfer.
* Activity Diagram mô tả luồng kiểm tra KYC.
* Sequence Diagram mô tả Controller → Service → Repository → Database.
* Mô tả luồng thành công và luồng bị từ chối.

Chỉ sinh phần nội dung cần bổ sung vào tài liệu SRS, không tạo lại toàn bộ tài liệu.
