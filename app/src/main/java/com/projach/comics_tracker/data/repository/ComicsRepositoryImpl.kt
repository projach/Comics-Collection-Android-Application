package com.projach.comics_tracker.data.repository

import com.projach.comics_tracker.data.model.AddComicRequestDto
import com.projach.comics_tracker.data.source.remote.apis.ComicsApi
import com.projach.comics_tracker.data.source.remote.mappers.safeApiCall
import com.projach.comics_tracker.data.source.remote.mappers.toModel
import com.projach.comics_tracker.domain.dataResult.AddComicDataError
import com.projach.comics_tracker.domain.dataResult.Conflict
import com.projach.comics_tracker.domain.dataResult.DataError
import com.projach.comics_tracker.domain.dataResult.DataResult
import com.projach.comics_tracker.domain.dataResult.map
import com.projach.comics_tracker.domain.models.ComicModel
import com.projach.comics_tracker.domain.repository.ComicsRepository
import kotlinx.datetime.LocalDate
import org.json.JSONObject
import javax.inject.Inject

class ComicsRepositoryImpl @Inject constructor(
    val comicsApi: ComicsApi
) : ComicsRepository {
    override suspend fun getComics(
        offset: Int,
        limit: Int,
        search: String?
    ): DataResult<List<ComicModel>, DataError> =
        safeApiCall(
            commonError = { it },
            call = { comicsApi.getComics(offset, limit, search) }
        ).map {
            it.map { comic ->
                comic.toModel()
            }
        }

    override suspend fun deleteComic(id: Int): DataResult<Unit, DataError> =
        safeApiCall(
            commonError = { it },
            call = { comicsApi.deleteComic(id) }
        )

    override suspend fun addComic(
        issue: Int,
        name: String,
        publisher: String?,
        writer: String,
        releaseDate: LocalDate?,
        acquiredDate: LocalDate?,
        cover: String?,
        comicShop: String?,
        price: Float?
    ): DataResult<Unit, AddComicDataError> = safeApiCall(
        commonError = { it },
        httpError = { code, _, _, errorBody ->
            when (code) {
                409 -> {
                    val errorStr = runCatching {
                        errorBody?.string()?.let { JSONObject(it).optString("detail") } ?: ""
                    }.getOrElse {
                        ""
                    }

                    Conflict(errorStr)
                }

                else -> null
            }
        },
        call = {
            comicsApi.addComic(
                AddComicRequestDto(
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
            )
        })
}