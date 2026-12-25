/* Thành viên 2 (Phạm Quốc Đạt): Domain model EmployeeProfile lưu thông tin nhân viên và ca làm việc. */
package com.example.datmoccoffee.domain.model

data class EmployeeProfile(
    val id: String,
    val fullName: String,
    val position: String,
    val shift: String,
    val phone: String,
    val isActive: Boolean = true
)
