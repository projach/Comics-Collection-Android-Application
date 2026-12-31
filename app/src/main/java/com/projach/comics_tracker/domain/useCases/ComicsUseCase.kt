package com.projach.comics_tracker.domain.useCases

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.projach.comics_tracker.data.source.remote.paging.ComicsPagingSource
import com.projach.comics_tracker.domain.dataResult.AddComicDataError
import com.projach.comics_tracker.domain.dataResult.DataError
import com.projach.comics_tracker.domain.dataResult.DataResult
import com.projach.comics_tracker.domain.models.ComicModel
import com.projach.comics_tracker.domain.repository.ComicsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import javax.inject.Inject

class ComicsUseCase @Inject constructor(
    private val repository: ComicsRepository
) {
    fun getComics(search: String?, onHasComics: (Boolean) -> Unit): Flow<PagingData<ComicModel>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                initialLoadSize = 20,
                prefetchDistance = 5,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                ComicsPagingSource { offset, limit ->
                    val result = repository.getComics(offset, limit, search)
                    if (search == null && offset == 0 && result is DataResult.Success) {
                        onHasComics(result.data.isNotEmpty())
                    }
                    result
                }
            }
        ).flow
    }

    suspend fun deleteComic(id: Int): DataResult<Unit, DataError> = repository.deleteComic(id)

    suspend fun addComic(
        issue: Int,
        name: String,
        publisher: String?,
        writer: String,
        releaseDate: LocalDate?,
        acquiredDate: LocalDate?,
        comicShop: String?,
        cover: String?,
        price: Float?
    ): DataResult<Unit, AddComicDataError> = repository.addComic(
        issue = issue,
        name = name,
        publisher = publisher,
        writer = writer,
        releaseDate = releaseDate,
        acquiredDate = acquiredDate,
        comicShop = comicShop,
        cover = cover,
        price = price
    )
}