Phần 1 - Phân tích logic: Kịch bản xung đột dữ liệu tồn kho và giá cả
Kịch bản phân tích: 1. Người dùng A thêm sản phẩm X (đang có giá 100.000 VNĐ, tồn kho 10) vào giỏ hàng với số lượng 5.
2. Người dùng B mua thành công 8 sản phẩm X. Tồn kho của X trên hệ thống giảm xuống chỉ còn 2. Đồng thời, do khan hiếm, admin tăng giá sản phẩm X lên 120.000 VNĐ.
3. Người dùng A vào lại giỏ hàng và cố gắng cập nhật số lượng sản phẩm X từ 5 lên 7.

Các điểm tiềm ẩn gây lỗi trong ShoppingCartService nếu không được thiết kế kỹ:

Lỗi Stale Data (Dữ liệu cũ) khi kiểm tra tồn kho: Nếu hàm updateProductQuantity chỉ kiểm tra tồn kho dựa trên dữ liệu sản phẩm đã được cache từ trước hoặc lưu trong CartItem, hệ thống sẽ tưởng sản phẩm X vẫn còn 10 chiếc và cho phép A cập nhật lên 7. Khi A tiến hành thanh toán (Checkout), giao dịch sẽ bị fail (hoặc tệ hơn là gây tồn kho âm) do thực tế kho chỉ còn 2.

Không cập nhật giá hiện hành: Theo quy tắc nghiệp vụ, giá trong giỏ phải là giá mới nhất. Nếu khi cập nhật số lượng, hệ thống chỉ lấy quantity mới * giá cũ (100.000), công ty sẽ thất thoát doanh thu (người dùng mua với giá cũ dù giá đã lên 120.000). Hệ thống phải truy vấn lại ProductRepository để lấy giá mới nhất trong mọi thao tác thay đổi giỏ hàng.

Trải nghiệm người dùng kém (Lỗi không rõ ràng): Nếu tồn kho không đủ (chỉ còn 2 nhưng đòi lên 7), hệ thống có thể ném ra một lỗi liên quan đến Database (như ConstraintViolationException do DB chặn tồn kho âm ở tầng dưới). Người dùng sẽ nhận được thông báo "Lỗi hệ thống 500" thay vì một thông báo nghiệp vụ rõ ràng: "Sản phẩm X hiện chỉ còn tối đa 2 sản phẩm".

Lỗi khi tính toán tổng tiền (Total Amount): Sự thay đổi bất đồng bộ giữa số lượng hợp lệ và giá mới có thể khiến thuộc tính totalAmount của giỏ hàng bị sai lệch nếu không được tính toán lại toàn bộ (re-calculate) trước khi lưu xuống CartRepository.