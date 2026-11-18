package com.msoula.hobbymatchmaker.core.database.services

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOne
import com.msoula.hobbymatchmaker.core.common.AppError
import com.msoula.hobbymatchmaker.core.common.AppResult
import com.msoula.hobbymatchmaker.core.common.DispatcherProvider
import com.msoula.hobbymatchmaker.core.common.Logger
import com.msoula.hobbymatchmaker.core.database.Actor
import com.msoula.hobbymatchmaker.core.database.HMMDatabase
import com.msoula.hobbymatchmaker.core.database.Movie
import com.msoula.hobbymatchmaker.core.database.Movie_actor_cross_ref
import com.msoula.hobbymatchmaker.core.database.mappers.toFavoriteMovieDataEntity
import com.msoula.hobbymatchmaker.core.database.mappers.toMovieDetailDataEntity
import com.msoula.hobbymatchmaker.core.database.models.FavoriteMovieDataEntity
import com.msoula.hobbymatchmaker.core.database.models.MovieDetailDataEntity
import com.msoula.hobbymatchmaker.core.database.models.MovieUpdatedDataEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class MovieDAOImpl(
    private val database: HMMDatabase,
    private val dispatcherProvider: DispatcherProvider
) : MovieDAO {

    override suspend fun insertMovie(movie: Movie) {
        database.hmm_databaseQueries.insertMovie(
            movieId = movie.movieId,
            title = movie.title,
            posterFileName = movie.posterFileName,
            synopsis = movie.synopsis,
            releaseDate = movie.releaseDate,
            genres = movie.genres.toString(),
            localCoverFilePath = movie.localCoverFilePath,
            isFavorite = movie.isFavorite,
            isSeen = movie.isSeen,
            popularity = movie.popularity,
            status = movie.status,
            videoKey = movie.videoKey,
            duration = movie.duration,
            note = movie.note
        )
    }

    override suspend fun updateExistingMovie(movie: Movie) {
        database.hmm_databaseQueries.updateExistingMovie(
            movieId = movie.movieId,
            title = movie.title,
            posterFileName = movie.posterFileName,
            synopsis = movie.synopsis,
            releaseDate = movie.releaseDate,
            genres = movie.genres.toString(),
            localCoverFilePath = movie.localCoverFilePath,
            isFavorite = movie.isFavorite,
            isSeen = movie.isSeen,
            popularity = movie.popularity,
            status = movie.status,
            videoKey = movie.videoKey,
            duration = movie.duration,
            note = movie.note
        )
    }

    override suspend fun upsertMovies(movies: List<Movie>): AppResult<Unit, AppError> {
        return try {
            database.transaction {
                movies.forEach { movie ->
                    val existingMovie =
                        database.hmm_databaseQueries.getMovieById(movie.movieId)
                            .executeAsOneOrNull()

                    if (existingMovie == null) {
                        database.hmm_databaseQueries.insertMovie(
                            movieId = movie.movieId,
                            title = movie.title,
                            posterFileName = movie.posterFileName,
                            synopsis = movie.synopsis,
                            releaseDate = movie.releaseDate,
                            genres = movie.genres,
                            localCoverFilePath = movie.localCoverFilePath,
                            isFavorite = movie.isFavorite,
                            isSeen = movie.isSeen,
                            popularity = movie.popularity,
                            status = movie.status,
                            videoKey = movie.videoKey,
                            duration = movie.duration,
                            note = movie.note
                        )
                    } else {
                        database.hmm_databaseQueries.upsertMoviePreservingUserData(
                            movieId = movie.movieId,
                            title = movie.title,
                            posterFileName = movie.posterFileName,
                            synopsis = movie.synopsis,
                            releaseDate = movie.releaseDate,
                            genres = movie.genres,
                            localCoverFilePath = movie.localCoverFilePath,
                            isFavorite = movie.isFavorite,
                            isSeen = movie.isSeen,
                            popularity = movie.popularity,
                            status = movie.status,
                            videoKey = movie.videoKey,
                            duration = movie.duration,
                            note = movie.note
                        )
                    }
                }
            }
            AppResult.Success(Unit)
        } catch (e: Exception) {
            Logger.e("MovieDAOImpl - Database transaction failed: $e")
            AppResult.Failure(AppError.Storage.WriteFailed)
        }
    }

    override suspend fun updateExistingMovieWithDetail(movieUpdated: MovieUpdatedDataEntity) {
        database.transaction {
            database.hmm_databaseQueries.updateMovieWithDetail(
                movieUpdated.releaseDate,
                movieUpdated.overview,
                movieUpdated.status,
                movieUpdated.popularity,
                movieUpdated.genres,
                movieUpdated.duration?.toLong(),
                if (movieUpdated.hasCast) 1L else 0L,
                movieUpdated.movieId
            )

            movieUpdated.cast.forEach { actor ->
                val existingActor = getActorById(actor.actorId)

                if (existingActor == null) {
                    database.hmm_databaseQueries.insertActor(
                        actorId = actor.actorId,
                        name = actor.name,
                        role = actor.role
                    )
                } else {
                    database.hmm_databaseQueries.updateExistingActor(
                        actor.name, actor.role, actor.actorId
                    )
                }
            }

            movieUpdated.cast.forEach { actor ->
                database.hmm_databaseQueries.insertMovieActorCrossRef(
                    movieId = movieUpdated.movieId,
                    actorId = actor.actorId
                )
            }
        }
    }

    override suspend fun insertActor(actor: Actor) {
        database.hmm_databaseQueries.insertActor(
            actorId = actor.actorId,
            name = actor.name,
            role = actor.role
        )
    }

    override suspend fun insertActors(actors: List<Actor>) {
        database.transaction {
            actors.forEach { actor ->
                database.hmm_databaseQueries.insertActor(
                    actorId = actor.actorId,
                    name = actor.name,
                    role = actor.role
                )
            }
        }
    }

    override suspend fun updateExistingActor(actorId: Long, name: String?, role: String?) {
        database.hmm_databaseQueries.updateExistingActor(
            name, role, actorId
        )
    }

    override suspend fun insertMovieWithActors(movieWithActors: Movie_actor_cross_ref) {
        database.transaction {
            database.hmm_databaseQueries.insertMovieActorCrossRef(
                movieWithActors.movieId,
                movieWithActors.actorId
            )
        }
    }

    override suspend fun updateMovieCover(
        remotePosterFileName: String,
        localCoverFilePath: String,
        movieId: Long
    ) {
        database.hmm_databaseQueries.updateMovieWithCover(
            localCoverFilePath,
            remotePosterFileName,
            movieId
        )
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun updateMovieFavorite(movieId: Long, isFavorite: Long) {
        database.hmm_databaseQueries.updateMovieWithFavoriteValue(
            isFavorite = isFavorite,
            favoritedAt = if (isFavorite == 1L) Clock.System.now().toEpochMilliseconds() else null,
            movieId = movieId
        )
    }

    override suspend fun resetAllFavorites() {
        database.hmm_databaseQueries.resetAllMovieFavorites()
    }

    override suspend fun updateMovieVideoKey(movieId: Long, videoKey: String) {
        database.hmm_databaseQueries.updateMovieWithVideoKey(videoKey, movieId)
    }

    override fun observeMovies(): Flow<List<Movie>> {
        return database.hmm_databaseQueries.observeMovies().asFlow()
            .mapToList(dispatcherProvider.io)
    }

    override fun observeMovieWithActor(movieId: Long): Flow<MovieDetailDataEntity> {
        return database.hmm_databaseQueries
            .observeDetailMovie(movieId)
            .asFlow()
            .mapToList(dispatcherProvider.io)
            .map { rows ->
                if (rows.isEmpty()) throw IllegalStateException("Movie not found")
                rows.first().toMovieDetailDataEntity(rows)
            }
    }

    override fun getMovieById(movieId: Long): Movie? {
        return database.hmm_databaseQueries.getMovieById(movieId).executeAsOneOrNull()
    }

    override fun getActorById(actorId: Long): Actor? {
        return database.hmm_databaseQueries.getActorById(actorId).executeAsOneOrNull()
    }

    override suspend fun isMovieSynopsisAvailable(movieId: Long): Boolean {
        return database.hmm_databaseQueries.isMovieSynopsisAvailable(movieId).executeAsOne()
    }

    override suspend fun getFavoriteLocalMovieIds(): List<Long> {
        return database.hmm_databaseQueries.getFavoriteIds().executeAsList()
    }

    override fun observeFavoriteMoviesCount(): Flow<Long> {
        return database.hmm_databaseQueries.observeFavoriteMoviesCount().asFlow().mapToOne(
            dispatcherProvider.io
        )
    }

    override fun observeLikedMoviesIds(): Flow<List<Long>> {
        return database.hmm_databaseQueries.getFavoriteIds().asFlow()
            .mapToList(dispatcherProvider.io)
    }

    override fun observeFavoriteMovies(): Flow<List<FavoriteMovieDataEntity>> {
        return database.hmm_databaseQueries.observeFavoriteMovies()
            .asFlow()
            .mapToList(dispatcherProvider.io)
            .map { rows ->
                if (!rows.isEmpty()) {
                    rows.map { movie -> movie.toFavoriteMovieDataEntity() }
                } else emptyList()
            }
    }
}
