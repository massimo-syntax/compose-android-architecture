package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.Item

@Entity(tableName = "mydata")
data class ItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String
) {
    fun toDomain(): Item = Item(
        id = id.toString(),
        name = name
    )
}

fun Item.toEntity(): ItemEntity = ItemEntity(
    id = id.toIntOrNull() ?: 0,
    name = name
)
