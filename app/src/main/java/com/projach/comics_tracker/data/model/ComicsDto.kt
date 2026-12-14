package com.projach.comics_tracker.data.model

import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ComicResponseDto(
    val id: Int,
    val issue: Int,
    val name: String,
    val publisher: String?,
    val writer: String,
    @SerialName("release_date") val releaseDate: String?,
    @SerialName("acquired_date") val acquiredDate: String?,
    val cover: String?,
    @SerialName("comic_shop") val comicShop: String?,
    val price: Float?
)

@Serializable
data class AddComicRequestDto(
    val issue: Int,
    val name: String,
    val publisher: String?,
    val writer: String,
    @SerialName("release_date") val releaseDate: LocalDate?,
    @SerialName("acquired_date") val acquiredDate: LocalDate?,
    val cover: String?,
    @SerialName("comic_shop") val comicShop: String?,
    val price: Float?
)