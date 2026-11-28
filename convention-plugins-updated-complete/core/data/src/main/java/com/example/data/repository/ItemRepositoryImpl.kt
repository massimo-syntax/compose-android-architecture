package com.example.data.repository

import com.example.data.local.ItemDao
import com.example.data.local.toEntity
import com.example.domain.model.Item
import com.example.domain.repository.ItemRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ItemRepositoryImpl @Inject constructor(
    private val itemDao: ItemDao
) : ItemRepository {

    override fun getItems(): Flow<List<Item>> {
        return itemDao.getAllItems().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun insertItem(item: Item) {
        itemDao.insertItem(item.toEntity())
    }

    override suspend fun deleteItem(item: Item) {
        itemDao.deleteItem(item.toEntity())
    }
}
