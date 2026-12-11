package com.bookdiscovery.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

/** Banco local do app. Ao mudar uma tabela, aumente a version. */
@Database(entities = [LibraryBookEntity::class], version = 1, exportSchema = false)
abstract class BookDatabase : RoomDatabase() {
    abstract fun libraryDao(): LibraryDao
}
