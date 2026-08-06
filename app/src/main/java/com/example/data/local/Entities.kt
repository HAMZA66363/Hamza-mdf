package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val address: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val clientName: String = "",
    val clientPhone: String = "",
    val status: String = "جديد", // جديد, قيد التصميم, قيد التصنيع, جاهز للتركيب, تم التسليم
    val totalCost: Double = 0.0,
    val finalPrice: Double = 0.0,
    val kitchenWidthM: Double = 3.0,
    val kitchenLengthM: Double = 4.0,
    val kitchenHeightM: Double = 2.4,
    val mdfThicknessMm: Int = 18,
    val finishType: String = "MDF ميلامين أبيض",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "materials")
data class MaterialItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String, // ألواح MDF, أكريليك, HDF, PVC, إكسسوارات
    val thicknessMm: Int = 18,
    val pricePerUnit: Double,
    val stockCount: Int = 10,
    val unit: String = "لوح", // لوح, متر, قطعة, علبة
    val supplier: String = "المورد الرئيسي"
)

@Entity(tableName = "cut_parts")
data class CutPartEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val partName: String,
    val lengthMm: Int,
    val widthMm: Int,
    val thicknessMm: Int = 18,
    val quantity: Int = 1,
    val materialName: String = "MDF 18mm",
    val edgeBanding: String = "L1 W1" // Edge banding specification
)
