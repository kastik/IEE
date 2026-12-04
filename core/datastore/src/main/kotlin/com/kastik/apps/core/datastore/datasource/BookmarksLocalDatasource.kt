package com.kastik.apps.core.datastore.datasource

import androidx.datastore.core.DataStore
import com.kastik.apps.core.datastore.di.BookmarksDatastore
import com.kastik.apps.core.datastore.proto.BookmarksProto
import com.kastik.apps.core.datastore.proto.copy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

interface BookmarksLocalDatasource {
    val bookmarkedIds: Flow<BookmarksProto>
    fun isBookmarked(id: Int): Flow<Boolean>
    suspend fun addBookmark(id: Int)
    suspend fun removeBookmark(id: Int)
    suspend fun clearBookmarks()
}

@Singleton
internal class BookmarksLocalDatasourceImpl
@Inject
constructor(@BookmarksDatastore private val dataStore: DataStore<BookmarksProto>) :
    BookmarksLocalDatasource {

    override val bookmarkedIds: Flow<BookmarksProto> = dataStore.data

    override fun isBookmarked(id: Int): Flow<Boolean> {
        return dataStore.data.map {
            it.bookmarksList.contains(id)
        }
    }

    override suspend fun addBookmark(id: Int) {
        dataStore.updateData { proto ->
            if (id in proto.bookmarksList) proto
            else proto.copy { bookmarks += id }
        }
    }

    override suspend fun removeBookmark(id: Int) {
        dataStore.updateData { proto ->
            proto.copy {
                val remaining = bookmarks - id
                bookmarks.clear()
                bookmarks += remaining
            }
        }
    }


    override suspend fun clearBookmarks() {
        dataStore.updateData { it.copy { bookmarks.clear() } }
    }
}
