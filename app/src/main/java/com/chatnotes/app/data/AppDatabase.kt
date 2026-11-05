package com.chatnotes.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Chat::class, Message::class, Tag::class, ChatTagCrossRef::class, TableColumn::class, Folder::class],
    version = 13,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun chatDao(): ChatDao
    abstract fun messageDao(): MessageDao
    abstract fun tagDao(): TagDao
    abstract fun tableColumnDao(): TableColumnDao
    abstract fun folderDao(): FolderDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE chats ADD COLUMN draftText TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE chats ADD COLUMN archived INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE chats ADD COLUMN type TEXT NOT NULL DEFAULT 'NOTE'")
                db.execSQL("ALTER TABLE messages ADD COLUMN checked INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `table_columns` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`chatId` INTEGER NOT NULL, `position` INTEGER NOT NULL, `name` TEXT NOT NULL, " +
                        "`isDate` INTEGER NOT NULL, FOREIGN KEY(`chatId`) REFERENCES `chats`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE )"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_table_columns_chatId` ON `table_columns` (`chatId`)")
            }
        }

        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE table_columns ADD COLUMN columnType TEXT NOT NULL DEFAULT 'TEXT'")
                db.execSQL("UPDATE table_columns SET columnType = 'DATE' WHERE isDate = 1")
                db.execSQL(
                    "CREATE TABLE `table_columns_new` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`chatId` INTEGER NOT NULL, `position` INTEGER NOT NULL, `name` TEXT NOT NULL, " +
                        "`columnType` TEXT NOT NULL DEFAULT 'TEXT', FOREIGN KEY(`chatId`) REFERENCES `chats`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE )"
                )
                db.execSQL(
                    "INSERT INTO `table_columns_new` (id, chatId, position, name, columnType) " +
                        "SELECT id, chatId, position, name, columnType FROM table_columns"
                )
                db.execSQL("DROP TABLE table_columns")
                db.execSQL("ALTER TABLE table_columns_new RENAME TO table_columns")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_table_columns_chatId` ON `table_columns` (`chatId`)")
            }
        }

        val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `folders` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`title` TEXT NOT NULL, `emoji` TEXT NOT NULL, `colorSeed` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, `pinned` INTEGER NOT NULL)"
                )
                db.execSQL("ALTER TABLE chats ADD COLUMN folderId INTEGER")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_chats_folderId` ON `chats` (`folderId`)")
            }
        }

        val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE folders ADD COLUMN showInMainLists INTEGER NOT NULL DEFAULT 1")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "chat_notes.db"
                )
                    .addMigrations(MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13)
                    .fallbackToDestructiveMigration()
                    .build().also { instance = it }
            }
        }
    }
}
