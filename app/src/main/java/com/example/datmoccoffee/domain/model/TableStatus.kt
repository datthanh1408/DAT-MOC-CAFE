/* Thành viên 2 (Phạm Quốc Đạt): Enum TableStatus khai báo các trạng thái vận hành của bàn. */
package com.example.datmoccoffee.domain.model

enum class TableStatus(val label: String) {
    PAID("Đã thanh toán"),
    EMPTY("Bàn trống"),
    OCCUPIED("Đang phục vụ"),
    RESERVED("Đã đặt trước"),
    CLEANING("Đang dọn bàn")
}
