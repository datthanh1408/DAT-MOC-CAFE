/* Thành viên 2 (Phạm Quốc Đạt): Enum UserRole phân tách 3 vai trò Khách hàng, Nhân viên và Quản lý. */
package com.example.datmoccoffee.domain.model

enum class UserRole(val title: String) {
    CUSTOMER("Khách hàng"),
    STAFF("Nhân viên & POS"),
    ADMIN("Quản trị viên")
}
