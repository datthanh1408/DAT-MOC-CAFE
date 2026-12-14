package com.example.datmoccoffee.domain.model

enum class OrderStatus(val label: String) {
    PENDING("Chờ xác nhận"),
    NEW("Đơn mới"),
    PREPARING("Đang pha chế"),
    READY("Sẵn sàng phục vụ"),
    COMPLETED("Hoàn thành"),
    CANCELLED("Đã hủy")
}
