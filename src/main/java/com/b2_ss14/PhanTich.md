Phần 1: Phân tích nghiệp vụ
Tại sao đơn hàng vẫn bị đổi trạng thái dù hoàn kho thất bại?
Khi không sử dụng Transaction (hoặc chạy ở chế độ auto-commit), Hibernate sẽ coi mỗi câu lệnh session.update() là một đơn vị công việc riêng biệt.

Bước 1 (Hủy đơn): Lệnh session.update(order) được thực thi và xác nhận (commit) ngay lập tức xuống Database.

Lỗi xảy ra: Khi code chạy đến dòng lấy Product, nếu getProductId() trả về null hoặc mất kết nối DB, một Exception sẽ được ném ra.

Hệ quả: Chương trình dừng lại và nhảy vào khối catch, nhưng Bước 1 đã xong rồi. Database đã lưu trạng thái "CANCELLED".

Thiệt hại cho kho hàng:
Thất thoát dữ liệu: Đơn hàng thì báo đã hủy (người dùng nghĩ hàng đã về kho), nhưng thực tế số lượng tồn kho (Stock) không được cộng lại.

Sai lệch tồn kho: Khi bộ phận kho kiểm kê, số lượng thực tế sẽ ít hơn số lượng trên hệ thống. Điều này dẫn đến việc hệ thống có thể cho phép bán những mặt hàng thực tế đã hết, gây trải nghiệm xấu cho khách hàng.