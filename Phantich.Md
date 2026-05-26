Phần 1 - Phân tích logic
Dựa trên mã nguồn hiện tại và quy tắc nghiệp vụ, phương thức updateStock đang có 3 lỗi logic và thiết kế nghiêm trọng:

Quên lưu thay đổi vào Cơ sở dữ liệu (Lỗi nghiêm trọng nhất):

Chi tiết: Dòng lệnh productRepository.save(product); đã bị comment lại (hoặc thiếu).

Hệ quả: Trạng thái mới của Product chỉ thay đổi trên bộ nhớ tạm (RAM) tại thời điểm thread chạy. Khi phương thức kết thúc, dữ liệu trong database vẫn giữ nguyên như cũ, dẫn đến việc đội vận hành thấy số lượng không được cập nhật khi nhập hàng hoặc bán hàng.

Xử lý Exception sai ngữ nghĩa (Semantic Error):

Chi tiết: Khi newStock < 0, hệ thống ném ra IllegalStateException.

Hệ quả: IllegalStateException thường dùng khi trạng thái hiện tại của Object hoặc ứng dụng không phù hợp để thực thi hành động. Trong trường hợp này, lỗi xuất phát từ việc tham số đầu vào (quantityChange quá lớn) không hợp lệ so với logic nghiệp vụ, nên việc sử dụng IllegalArgumentException sẽ chính xác hơn, giúp tầng trên dễ dàng bắt lỗi và trả về thông báo phù hợp cho user.

Thiếu cơ chế xử lý Concurrency (Đồng thời) - Nguyên nhân gây "Overselling":

Chi tiết: Trong môi trường chuỗi siêu thị, nhiều đơn hàng có thể mua cùng một sản phẩm tại một thời điểm. Mã nguồn hiện tại đọc dữ liệu (findById), tính toán trên RAM (currentStock + quantityChange), rồi ghi lại.

Hệ quả: Nếu 2 threads cùng đọc một sản phẩm có tồn kho là 10, cả hai cùng trừ 6. Cả hai đều tính toán newStock = 4 và ghi đè số 4 vào DB. Thực tế kho phải giảm đi 12 (bị âm 2), nhưng DB lại ghi nhận còn 4. Đây là nguyên nhân trực tiếp gây ra hiện tượng bán thiếu hàng (overselling).
(Lưu ý: Để giải quyết triệt để lỗi này trong thực tế cần dùng Pessimistic Locking hoặc Optimistic Locking tại tầng Repository/Database, hoặc thêm @Transactional).