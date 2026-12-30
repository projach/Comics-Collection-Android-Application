package com.projach.comics_tracker.domain.repository

import com.projach.comics_tracker.domain.dataResult.AddComicDataError
import com.projach.comics_tracker.domain.dataResult.DataError
import com.projach.comics_tracker.domain.dataResult.DataResult
import com.projach.comics_tracker.domain.models.ComicModel
import kotlinx.datetime.LocalDate

interface ComicsRepository {
    suspend fun getComics(
        offset: Int,
        limit: Int,
        search: String? = null
    ): DataResult<List<ComicModel>, DataError>
    suspend fun deleteComic(id: Int): DataResult<Unit, DataError>
    suspend fun addComic(
        issue: Int,
        name: String,
        publisher: String?,
        writer: String,
        releaseDate: LocalDate?,
        acquiredDate: LocalDate?,
        cover: String?,
        comicShop: String?,
        price: Float?
    ): DataResult<Unit, AddComicDataError>
}