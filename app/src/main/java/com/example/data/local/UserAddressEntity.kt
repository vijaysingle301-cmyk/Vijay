package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "addresses")
data class UserAddressEntity(
    @PrimaryKey val id: String,
    val name: String,
    val mobile: String,
    val pincode: String,
    val houseNo: String,
    val streetArea: String,
    val landmark: String = "",
    val city: String,
    val state: String,
    val addressType: String = "Home", // "Home", "Work"
    val isDefault: Boolean = false
)
