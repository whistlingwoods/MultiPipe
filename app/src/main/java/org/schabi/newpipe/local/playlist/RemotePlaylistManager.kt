/*
 * SPDX-FileCopyrightText: 2018-2025 NewPipe contributors <https://newpipe.net>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package org.schabi.newpipe.local.playlist

import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.core.Single
import io.reactivex.rxjava3.schedulers.Schedulers
import org.schabi.newpipe.database.AppDatabase
import org.schabi.newpipe.database.playlist.model.PlaylistRemoteEntity
import org.schabi.newpipe.extractor.playlist.PlaylistInfo
import org.schabi.newpipe.util.ExtractorHelper
import org.schabi.newpipe.util.image.ImageStrategy

class RemotePlaylistManager(database: AppDatabase) {
    private val playlistRemoteTable = database.playlistRemoteDAO()

    /** Playlists already refreshed after a thumbnail failed to load, one attempt per instance. */
    private val refreshedPlaylists = mutableSetOf<Long>()

    val playlists: Flowable<MutableList<PlaylistRemoteEntity>>
        get() = playlistRemoteTable.playlists.subscribeOn(Schedulers.io())

    fun getPlaylist(playlistId: Long): Flowable<PlaylistRemoteEntity> {
        return playlistRemoteTable.getPlaylist(playlistId).subscribeOn(Schedulers.io())
    }

    fun getPlaylist(info: PlaylistInfo): Flowable<MutableList<PlaylistRemoteEntity>> {
        return playlistRemoteTable.getPlaylist(info.serviceId.toLong(), info.url)
            .subscribeOn(Schedulers.io())
    }

    fun deletePlaylist(playlistId: Long): Single<Int> {
        return Single.fromCallable { playlistRemoteTable.deletePlaylist(playlistId) }
            .subscribeOn(Schedulers.io())
    }

    fun updatePlaylists(
        updateItems: List<PlaylistRemoteEntity>,
        deletedItems: List<Long>
    ): Completable {
        return Completable.fromRunnable {
            playlistRemoteTable.updatePlaylists(
                updateItems = updateItems,
                deletedItems = deletedItems
            )
        }.subscribeOn(Schedulers.io())
    }

    fun onBookmark(playlistInfo: PlaylistInfo): Single<Long> {
        return Single.fromCallable {
            val playlist = PlaylistRemoteEntity(playlistInfo)
            playlistRemoteTable.upsert(playlist)
        }.subscribeOn(Schedulers.io())
    }

    fun onUpdate(playlistId: Long, playlistInfo: PlaylistInfo): Single<Int> {
        return Single.fromCallable {
            playlistRemoteTable.updateMetadata(
                playlistId = playlistId,
                name = playlistInfo.name,
                thumbnailUrl = thumbnailUrlOf(playlistInfo),
                uploader = playlistInfo.uploaderName,
                streamCount = playlistInfo.streamCount
            )
        }.subscribeOn(Schedulers.io())
    }

    /**
     * Fetches the playlist again and stores its metadata, for when the stored thumbnail could not
     * be loaded and its URL therefore expired.
     *
     * The fetch bypasses the info cache, since a cached info would return the expired URL again.
     * It runs at most once per playlist for the lifetime of this instance, and it writes only the
     * metadata columns: the display index is left alone, and a missing thumbnail keeps the
     * stored one.
     */
    fun refreshMetadataOnce(playlist: PlaylistRemoteEntity) {
        val url = playlist.url ?: return
        synchronized(refreshedPlaylists) {
            if (!refreshedPlaylists.add(playlist.uid)) {
                return
            }
        }

        ExtractorHelper.getPlaylistInfo(playlist.serviceId, url, true)
            .flatMap { info ->
                val thumbnailUrl = thumbnailUrlOf(info)
                if (thumbnailUrl == null || thumbnailUrl == playlist.thumbnailUrl) {
                    Single.just(0)
                } else {
                    Single.fromCallable {
                        playlistRemoteTable.updateMetadata(
                            playlistId = playlist.uid,
                            name = info.name,
                            thumbnailUrl = thumbnailUrl,
                            uploader = info.uploaderName,
                            streamCount = info.streamCount
                        )
                    }
                }
            }
            .subscribeOn(Schedulers.io())
            .onErrorComplete()
            .subscribe()
    }

    private fun thumbnailUrlOf(playlistInfo: PlaylistInfo): String? {
        return ImageStrategy.imageListToDbUrl(
            playlistInfo.thumbnails.ifEmpty { playlistInfo.uploaderAvatars }
        )
    }
}
