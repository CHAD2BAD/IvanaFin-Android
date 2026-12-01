package com.github.damontecres.wholphin.ui.detail.music

import androidx.compose.ui.text.style.TextAlign
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.PI
import kotlin.math.pow
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import android.content.Context
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.SideEffect
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.github.damontecres.wholphin.R
import androidx.compose.ui.res.stringResource
import com.github.damontecres.wholphin.ui.data.AddPlaylistViewModel
import com.github.damontecres.wholphin.ui.detail.PlaylistDialog
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.Player
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import com.github.damontecres.wholphin.data.ServerRepository
import com.github.damontecres.wholphin.data.model.AudioItem
import com.github.damontecres.wholphin.data.model.BaseItem
import com.github.damontecres.wholphin.preferences.UserPreferences
import com.github.damontecres.wholphin.services.FavoriteWatchManager
import com.github.damontecres.wholphin.services.MusicService
import com.github.damontecres.wholphin.services.hilt.DefaultCoroutineScope
import com.github.damontecres.wholphin.ui.FontAwesome
import com.github.damontecres.wholphin.ui.components.EditTextBox
import com.github.damontecres.wholphin.ui.launchIO
import com.github.damontecres.wholphin.ui.toBaseItems
import com.github.damontecres.wholphin.ui.tryRequestFocus
import com.github.damontecres.wholphin.util.GetItemsRequestHandler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import com.github.damontecres.wholphin.ui.DetailItemFields
import org.jellyfin.sdk.api.client.extensions.instantMixApi
import org.jellyfin.sdk.api.client.extensions.playlistApi
import org.jellyfin.sdk.api.client.extensions.lyricApi
import org.jellyfin.sdk.api.client.extensions.libraryApi
import org.jellyfin.sdk.model.api.LyricDto
import com.github.damontecres.wholphin.ui.toServerString
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jellyfin.sdk.model.serializer.toUUIDOrNull
import org.jellyfin.sdk.api.client.ApiClient
import org.jellyfin.sdk.api.client.extensions.artistApi
import org.jellyfin.sdk.api.client.extensions.imageApi
import org.jellyfin.sdk.api.client.extensions.userViewApi
import org.jellyfin.sdk.model.api.BaseItemKind
import org.jellyfin.sdk.model.api.CollectionType
import org.jellyfin.sdk.model.api.ImageType
import org.jellyfin.sdk.model.api.ItemFields
import org.jellyfin.sdk.model.api.ItemFilter
import org.jellyfin.sdk.model.api.ItemSortBy
import org.jellyfin.sdk.model.api.SortOrder
import org.jellyfin.sdk.model.api.request.GetItemsRequest
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/*
 * IvanaFin: the Music library laid out like Spotify's TV app (same as the web/Samsung
 * music-page.js; pictures in jellyfin-web-custom/design-refs):
 *   top bar: now-playing pill (opens Now Playing) | Home / Search / Your Library | Welcome <name>
 *   Home: the selected card's picture large top-right, its name + "Artist • Album • N songs";
 *         2 x 4 shortcuts (Liked Songs + recently played albums); Recently added / Albums / Artists
 *   Album (IvanaFinAlbumPage), Liked Songs and Artist pages in the same style; Your Library grid; Search
 *   Now Playing: full-screen picture, playing from album, cover + title, progress, controls,
 *         About the artist
 * Music only plays while you're in here: leaving the Music screen stops it.
 * Back: Now Playing -> page -> previous page -> Music Home -> out of Music.
 */

private sealed interface MusicView {
    data object Home : MusicView

    data object Library : MusicView

    data object Search : MusicView

    data object Liked : MusicView

    data class Album(
        val id: UUID,
    ) : MusicView

    data class Artist(
        val id: UUID,
    ) : MusicView

    data class Playlist(
        val id: UUID,
    ) : MusicView

    /** Search's Browse all tiles: recent, d2000 (a decade), t0..t2 (album type), artists */
    data class Browse(
        val key: String,
    ) : MusicView
}

private data class MusicSort(
    val label: String,
    val by: List<ItemSortBy>,
    val order: SortOrder,
)

private val MusicSorts =
    listOf(
        MusicSort("Recents", listOf(ItemSortBy.DATE_CREATED, ItemSortBy.SORT_NAME), SortOrder.DESCENDING),
        MusicSort("Alphabetical", listOf(ItemSortBy.SORT_NAME), SortOrder.ASCENDING),
        MusicSort("Creator", listOf(ItemSortBy.ALBUM_ARTIST, ItemSortBy.SORT_NAME), SortOrder.ASCENDING),
        MusicSort("Release date", listOf(ItemSortBy.PRODUCTION_YEAR, ItemSortBy.SORT_NAME), SortOrder.DESCENDING),
    )

data class MusicHomeData(
    val liked: Int,
    val recent: List<BaseItem>,
    val added: List<BaseItem>,
    val all: List<BaseItem>,
    val artists: List<BaseItem>,
    /** albums in the order they were last played */
    val played: List<BaseItem> = emptyList(),
    /** Made for you: mixes built from play history and album years */
    val mixes: List<MusicMix> = emptyList(),
)

/**
 * A ready-made mix (plan part 4): plays [songIds] in order, or (era mixes) 60 random songs from
 * [albumIds]. [covers] = up to 4 album ids for the 2 x 2 cover.
 */
data class PlayFrom(
    val kind: String,
    val name: String,
    val ids: Set<UUID>,
)

data class MusicMix(
    val key: String,
    val name: String,
    val sub: String,
    val covers: List<UUID>,
    val songIds: List<UUID> = emptyList(),
    val albumIds: List<UUID> = emptyList(),
)

/** Home's 8 shortcut cards: all 8 picked at random - a new mix each visit (the first used to be the last album played) */
private fun pickShortcuts(
    played: List<BaseItem>,
    all: List<BaseItem>,
): List<BaseItem> {
    return all.shuffled().take(8)
}

/** Search's Browse all: one tile each (colour from [hue]) */
private data class BrowseList(
    val key: String,
    val name: String,
    val hue: Float,
    val items: List<BaseItem> = emptyList(),
    val artists: List<BaseItem>? = null,
    val liked: Boolean = false,
)

private fun browseLists(data: MusicHomeData): List<BrowseList> {
    val l = mutableListOf<BrowseList>()
    if (data.liked > 0) l.add(BrowseList("liked", "Liked Songs", 262f, liked = true))
    if (data.added.isNotEmpty()) l.add(BrowseList("recent", "Recently added", 14f, data.added))
    val decades = data.all.filter { (it.data.productionYear ?: 0) > 0 }.groupBy { it.data.productionYear!! / 10 * 10 }.toSortedMap()
    val dHues = listOf(158f, 200f, 330f, 40f, 280f)
    decades.entries.forEachIndexed { i, (d, list) -> l.add(BrowseList("d$d", "${d}s", dHues[i % dHues.size], list)) }
    val tHues = listOf(4f, 186f, 300f)
    DiscographyTitles.forEachIndexed { i, t ->
        val list = data.all.filter { discographyRow(it) == i }
        if (list.isNotEmpty()) l.add(BrowseList("t$i", t, tHues[i], list))
    }
    if (data.artists.isNotEmpty()) l.add(BrowseList("artists", "Artists", 96f, artists = data.artists))
    return l
}

data class MusicSearchResults(
    val songs: List<BaseItem> = emptyList(),
    val albums: List<BaseItem> = emptyList(),
    val artists: List<BaseItem> = emptyList(),
)

data class MusicArtistData(
    val artist: BaseItem,
    /** newest first */
    val albums: List<BaseItem>,
    /** Popular songs (server ProviderIds.IvfPopular, from Deezer via jellyfin-web-custom/backup/music-artist-data.ps1) */
    val popular: List<BaseItem> = emptyList(),
    val songCount: Int = 0,
)

/**
 * Discography row of an album: server ProviderIds.IvfType (album/compile/ep/single/mixtape); on other servers
 * Deezer's release type, else its length (IvfMusicExtras); unknown = album
 */
internal fun discographyRow(album: BaseItem): Int =
    when (album.data.providerIds?.get("IvfType") ?: IvfMusicExtras.albumTypes[album.id] ?: IvfMusicExtras.guessType(album)) {
        "ep", "single" -> 1
        "mixtape" -> 2
        else -> 0
    }

internal val DiscographyTitles = listOf("Albums", "EPs & Singles", "Mixtapes & More")

/**
 * Made for you (plan part 4), from the play history ([played]: songs, last played first) and the albums:
 *  On repeat - the 25 songs played most among those played in the last 30 days
 *  Forgotten favourites - songs played 3+ times but not for 3 months
 *  era mixes - one per decade, plus Mixtapes & more
 */
private fun buildMixes(
    played: List<org.jellyfin.sdk.model.api.BaseItemDto>,
    all: List<BaseItem>,
): List<MusicMix> {
    val now = java.time.LocalDateTime.now()
    fun covers(songs: List<org.jellyfin.sdk.model.api.BaseItemDto>) = songs.mapNotNull { it.albumId }.distinct().take(4)
    val out = mutableListOf<MusicMix>()
    val onRepeat =
        played
            .filter { it.userData?.lastPlayedDate?.isAfter(now.minusDays(30)) == true }
            .sortedByDescending { it.userData?.playCount ?: 0 }
            .take(25)
    if (onRepeat.size >= 5) out.add(MusicMix("repeat", "On Repeat", "Your top songs", covers(onRepeat), onRepeat.map { it.id }))
    val forgotten =
        played
            .filter { (it.userData?.playCount ?: 0) >= 3 && it.userData?.lastPlayedDate?.isBefore(now.minusDays(90)) == true }
            .sortedByDescending { it.userData?.playCount ?: 0 }
            .take(25)
    if (forgotten.size >= 5) out.add(MusicMix("forgotten", "Forgotten Favourites", "Loved, then left", covers(forgotten), forgotten.map { it.id }))
    val notMixtapes = all.filter { discographyRow(it) != 2 && (it.data.productionYear ?: 0) > 0 }
    notMixtapes.groupBy { it.data.productionYear!! / 10 * 10 }.toSortedMap().forEach { (d, albums) ->
        if (albums.size >= 2) {
            out.add(MusicMix("era$d", "${d}s Mix", "${albums.size} albums", albums.shuffled().take(4).map { it.id }, albumIds = albums.map { it.id }))
        }
    }
    val tapes = all.filter { discographyRow(it) == 2 }
    if (tapes.size >= 2) out.add(MusicMix("tapes", "Mixtapes Mix", "${tapes.size} mixtapes", tapes.shuffled().take(4).map { it.id }, albumIds = tapes.map { it.id }))
    return out
}

@HiltViewModel
class IvanaFinMusicViewModel
    @Inject
    constructor(
        @ApplicationContext context: Context,
        val api: ApiClient,
        private val serverRepository: ServerRepository,
        val musicService: MusicService,
        private val favoriteWatchManager: FavoriteWatchManager,
        @param:DefaultCoroutineScope private val appScope: CoroutineScope,
    ) : ViewModel() {
        private val prefs = context.getSharedPreferences("ivanafin", Context.MODE_PRIVATE)
        private var libraryId: UUID? = null
        val userId: UUID? get() = serverRepository.currentUser?.id

        val home = MutableStateFlow<MusicHomeData?>(null)
        val library = MutableStateFlow<List<BaseItem>>(emptyList())
        val libraryArtists = MutableStateFlow(prefs.getBoolean("music_lib_artists", false))
        val libraryPlaylists = MutableStateFlow(prefs.getBoolean("music_lib_playlists", false))

        /** The playlist page: the playlist and its songs */
        val playlist = MutableStateFlow<Pair<BaseItem, List<BaseItem>>?>(null)
        val sort = MutableStateFlow(prefs.getInt("music_sort", 0).coerceIn(0, MusicSorts.size - 1))
        val search = MutableStateFlow(MusicSearchResults())

        /** the Music search box's text, kept with the results (MusicSearchView) */
        var searchText: String = ""
        val liked = MutableStateFlow<List<BaseItem>?>(null)
        val artist = MutableStateFlow<MusicArtistData?>(null)

        /** The song that's playing: is it liked, and its artist (for Now Playing) */
        val nowFav = MutableStateFlow(false)
        val nowArtist = MutableStateFlow<BaseItem?>(null)

        /** The playing album's year (Now Playing shows the artist as they looked then) */
        val nowYear = MutableStateFlow(0)

        private suspend fun request(r: GetItemsRequest) =
            GetItemsRequestHandler.execute(api, r.copy(userId = userId))

        private fun albumsRequest(
            sortBy: List<ItemSortBy>,
            order: SortOrder,
            limit: Int? = null,
            searchTerm: String? = null,
        ) = GetItemsRequest(
            parentId = libraryId,
            includeItemTypes = listOf(BaseItemKind.MUSIC_ALBUM),
            recursive = true,
            sortBy = sortBy,
            sortOrder = listOf(order),
            limit = limit,
            searchTerm = searchTerm,
            fields = listOf(ItemFields.CHILD_COUNT, ItemFields.PROVIDER_IDS),
            enableImageTypes = listOf(ImageType.PRIMARY),
            imageTypeLimit = 1,
        )

        fun load(library: UUID?) {
            viewModelScope.launchIO {
                libraryId = library ?: findMusicLibrary()
                loadHome()
            }
        }

        private suspend fun findMusicLibrary(): UUID? =
            try {
                api.userViewApi
                    .getUserViews(userId = userId)
                    .content.items
                    .firstOrNull { it.collectionType == CollectionType.MUSIC }
                    ?.id
            } catch (ex: Exception) {
                Timber.w(ex, "No music library")
                null
            }

        private suspend fun loadArtists(searchTerm: String? = null): List<BaseItem> =
            try {
                val r =
                    if (searchTerm == null) {
                        api.artistApi.getAlbumArtists(
                            parentId = libraryId,
                            userId = userId,
                            sortBy = listOf(ItemSortBy.SORT_NAME),
                            imageTypeLimit = 1,
                            enableImageTypes = listOf(ImageType.PRIMARY, ImageType.BACKDROP),
                        )
                    } else {
                        // album artists only: every "X feat. Y" song credit is an artist of its own in Jellyfin
                        // (no picture) - search listed ~30 of those (beta round 6)
                        api.artistApi.getAlbumArtists(
                            parentId = libraryId,
                            userId = userId,
                            searchTerm = searchTerm,
                            limit = 20,
                            imageTypeLimit = 1,
                            enableImageTypes = listOf(ImageType.PRIMARY, ImageType.BACKDROP),
                        )
                    }
                r.content.items.map { BaseItem.from(it, api, false) }
            } catch (ex: Exception) {
                Timber.w(ex, "Loading artists failed")
                emptyList()
            }

        private suspend fun loadHome() {
            val id = libraryId ?: return
            try {
                val likedCount =
                    request(
                        GetItemsRequest(
                            parentId = id,
                            includeItemTypes = listOf(BaseItemKind.AUDIO),
                            recursive = true,
                            filters = listOf(ItemFilter.IS_FAVORITE),
                            limit = 1,
                            enableTotalRecordCount = true,
                        ),
                    ).content.totalRecordCount
                val played =
                    request(
                        GetItemsRequest(
                            parentId = id,
                            includeItemTypes = listOf(BaseItemKind.AUDIO),
                            recursive = true,
                            filters = listOf(ItemFilter.IS_PLAYED),
                            sortBy = listOf(ItemSortBy.DATE_PLAYED),
                            sortOrder = listOf(SortOrder.DESCENDING),
                            limit = 1500,
                            enableImages = false,
                        ),
                    ).content.items
                val added = request(albumsRequest(listOf(ItemSortBy.DATE_CREATED, ItemSortBy.SORT_NAME), SortOrder.DESCENDING, 24)).toBaseItems(api, false)
                val all = request(albumsRequest(listOf(ItemSortBy.SORT_NAME), SortOrder.ASCENDING)).toBaseItems(api, false)
                val byId = all.associateBy { it.id }
                val playedAlbums = played.mapNotNull { it.albumId }.distinct().mapNotNull { byId[it] }
                home.value = MusicHomeData(likedCount, pickShortcuts(playedAlbums, all), added, all, loadArtists(), playedAlbums, buildMixes(played, all))
            } catch (ex: Exception) {
                Timber.w(ex, "Loading music home failed")
            }
        }

        /** Home chosen in the top bar: a new mix of shortcut cards (Back to Home keeps the same) */
        fun reshuffle() {
            home.value = home.value?.let { it.copy(recent = pickShortcuts(it.played, it.all)) }
        }

        /** Your Library > Playlists: a new, empty playlist (beta round 5: no way to make one from the tab) */
        fun createPlaylist(name: String) {
            val user = userId ?: return
            viewModelScope.launchIO {
                try {
                    api.playlistApi.createPlaylist(
                        org.jellyfin.sdk.model.api.CreatePlaylistDto(
                            name = name,
                            ids = emptyList(),
                            users = listOf(org.jellyfin.sdk.model.api.PlaylistUserPermissions(user, true)),
                            isPublic = false,
                            mediaType = org.jellyfin.sdk.model.api.MediaType.AUDIO,
                        ),
                    )
                    // the server answers before the new playlist can be found (~6 s): look again until it shows
                    for (i in 0 until 15) {
                        delay(700)
                        loadLibrary()
                        delay(300)
                        if (library.value.any { it.name == name }) break
                    }
                } catch (ex: Exception) {
                    Timber.w(ex, "Creating playlist failed")
                }
            }
        }

        fun loadLibrary() {
            viewModelScope.launchIO {
                library.value =
                    if (libraryPlaylists.value) {
                        loadPlaylists()
                    } else if (libraryArtists.value) {
                        home.value?.artists ?: loadArtists()
                    } else {
                        val s = MusicSorts[sort.value]
                        try {
                            request(albumsRequest(s.by, s.order)).toBaseItems(api, false).let { l ->
                                // Alphabetical: plain A-Z by title without a leading The/A/An (the server
                                // compares numbers as numbers, so 808s came before 2001)
                                if (s.label == "Alphabetical") l.sortedBy { (it.name ?: "").replace(Regex("^(?i)(the|a|an)\\s+"), "").lowercase() } else l
                            }
                        } catch (ex: Exception) {
                            Timber.w(ex, "Loading albums failed")
                            emptyList()
                        }
                    }
            }
        }

        /** Your Library tab: 0 Albums, 1 Artists, 2 Playlists */
        fun setLibraryTab(t: Int) {
            libraryArtists.value = t == 1
            libraryPlaylists.value = t == 2
            prefs.edit().putBoolean("music_lib_artists", t == 1).putBoolean("music_lib_playlists", t == 2).apply()
            loadLibrary()
        }

        /** Your playlists (Jellyfin playlists: the same ones the web and phone apps show), A-Z */
        private suspend fun loadPlaylists(): List<BaseItem> =
            try {
                request(
                    GetItemsRequest(
                        includeItemTypes = listOf(BaseItemKind.PLAYLIST),
                        recursive = true,
                        sortBy = listOf(ItemSortBy.SORT_NAME),
                        fields = listOf(ItemFields.CHILD_COUNT),
                    ),
                ).toBaseItems(api, false).filter { it.data.mediaType == org.jellyfin.sdk.model.api.MediaType.AUDIO || it.data.mediaType == org.jellyfin.sdk.model.api.MediaType.UNKNOWN }
            } catch (ex: Exception) {
                Timber.w(ex, "Loading playlists failed")
                emptyList()
            }

        fun loadPlaylist(id: UUID) {
            if (playlist.value?.first?.id != id) playlist.value = null
            viewModelScope.launchIO {
                try {
                    val p = BaseItem.from(api.libraryApi.getItem(itemId = id).content, api, false)
                    val songs = request(GetItemsRequest(parentId = id, includeItemTypes = listOf(BaseItemKind.AUDIO), fields = DetailItemFields)).toBaseItems(api, false)
                    playlist.value = p to songs
                } catch (ex: Exception) {
                    Timber.w(ex, "Loading playlist failed")
                }
            }
        }

        fun deletePlaylist(id: UUID) {
            viewModelScope.launchIO {
                try {
                    api.libraryApi.deleteItem(id)
                    loadLibrary()
                } catch (ex: Exception) {
                    Timber.w(ex, "Deleting playlist failed")
                }
            }
        }

        fun setSort(i: Int) {
            if (i !in MusicSorts.indices || i == sort.value) return
            sort.value = i
            prefs.edit().putInt("music_sort", sort.value).apply()
            loadLibrary()
        }

        private var searchJob: Job? = null

        fun search(term: String) {
            searchJob?.cancel()
            if (term.isBlank()) {
                search.value = MusicSearchResults()
                return
            }
            searchJob =
                viewModelScope.launchIO {
                    delay(350)
                    try {
                        val songs =
                            request(
                                GetItemsRequest(
                                    parentId = libraryId,
                                    includeItemTypes = listOf(BaseItemKind.AUDIO),
                                    recursive = true,
                                    searchTerm = term,
                                    limit = 30,
                                ),
                            ).toBaseItems(api, false)
                        val albums = request(albumsRequest(listOf(ItemSortBy.SORT_NAME), SortOrder.ASCENDING, 30, term)).toBaseItems(api, false)
                        val artists = loadArtists(term)
                        // Jellyfin only matches names: "tyler" found the artist but none of their albums
                        // (round-9 beta). Add the matched artists' own albums and songs after the name
                        // matches, like web.
                        val ids = artists.take(3).map { it.id }
                        var allAlbums = albums
                        var allSongs = songs
                        if (ids.isNotEmpty()) {
                            runCatching {
                                val more = request(albumsRequest(listOf(ItemSortBy.PRODUCTION_YEAR, ItemSortBy.SORT_NAME), SortOrder.DESCENDING, 30).copy(albumArtistIds = ids)).toBaseItems(api, false)
                                allAlbums = (albums + more.filter { m -> albums.none { it.id == m.id } }).take(30)
                            }
                            runCatching {
                                val more =
                                    request(
                                        GetItemsRequest(
                                            parentId = libraryId,
                                            includeItemTypes = listOf(BaseItemKind.AUDIO),
                                            recursive = true,
                                            artistIds = ids,
                                            sortBy = listOf(ItemSortBy.PLAY_COUNT, ItemSortBy.SORT_NAME),
                                            sortOrder = listOf(SortOrder.DESCENDING),
                                            limit = 30,
                                        ),
                                    ).toBaseItems(api, false)
                                allSongs = (songs + more.filter { m -> songs.none { it.id == m.id } }).take(30)
                            }
                        }
                        search.value = MusicSearchResults(allSongs, allAlbums, artists)
                    } catch (ex: Exception) {
                        Timber.w(ex, "Music search failed")
                    }
                }
        }

        fun loadLiked() {
            viewModelScope.launchIO {
                liked.value =
                    try {
                        request(
                            GetItemsRequest(
                                parentId = libraryId,
                                includeItemTypes = listOf(BaseItemKind.AUDIO),
                                recursive = true,
                                filters = listOf(ItemFilter.IS_FAVORITE),
                                sortBy = listOf(ItemSortBy.ALBUM_ARTIST, ItemSortBy.ALBUM, ItemSortBy.PARENT_INDEX_NUMBER, ItemSortBy.INDEX_NUMBER),
                            ),
                        ).toBaseItems(api, false)
                    } catch (ex: Exception) {
                        Timber.w(ex, "Loading liked songs failed")
                        emptyList()
                    }
            }
        }

        fun loadArtist(id: UUID) {
            // (Back to the same artist: keep the page as it was while it refreshes - beta round 5)
            if (artist.value?.artist?.id != id) artist.value = null
            viewModelScope.launchIO {
                try {
                    val a = BaseItem.from(api.libraryApi.getItem(itemId = id).content, api, false)
                    val albums =
                        request(
                            GetItemsRequest(
                                albumArtistIds = listOf(id),
                                includeItemTypes = listOf(BaseItemKind.MUSIC_ALBUM),
                                recursive = true,
                                sortBy = listOf(ItemSortBy.PRODUCTION_YEAR, ItemSortBy.SORT_NAME),
                                sortOrder = listOf(SortOrder.DESCENDING),
                                fields = listOf(ItemFields.CHILD_COUNT, ItemFields.PROVIDER_IDS),
                            ),
                        ).toBaseItems(api, false)
                    val songCount =
                        request(
                            GetItemsRequest(
                                albumArtistIds = listOf(id),
                                includeItemTypes = listOf(BaseItemKind.AUDIO),
                                recursive = true,
                                limit = 0,
                                enableTotalRecordCount = true,
                            ),
                        ).content.totalRecordCount
                    val popularIds =
                        a.data.providerIds
                            ?.get("IvfPopular")
                            ?.split(',')
                            ?.mapNotNull { it.trim().toUUIDOrNull() }
                            .orEmpty()
                    // IvanaFin: other servers have no IvfPopular / IvfType ids - ask Deezer (IvfMusicExtras)
                    val needDeezer = popularIds.isEmpty() || albums.any { it.data.providerIds?.get("IvfType") == null }
                    val dz = if (needDeezer) IvfMusicExtras.artist(a.name) else null
                    if (dz != null) IvfMusicExtras.learnTypes(albums, dz)
                    val popular =
                        if (popularIds.isEmpty()) {
                            if (dz == null || dz.top.isEmpty()) {
                                emptyList()
                            } else {
                                val songs =
                                    request(
                                        GetItemsRequest(
                                            artistIds = listOf(id),
                                            includeItemTypes = listOf(BaseItemKind.AUDIO),
                                            recursive = true,
                                            enableImages = false,
                                        ),
                                    ).toBaseItems(api, false)
                                IvfMusicExtras.popular(songs, dz)
                            }
                        } else {
                            val found = request(GetItemsRequest(ids = popularIds, enableImages = false)).toBaseItems(api, false).associateBy { it.id }
                            popularIds.mapNotNull { found[it] } // keep Deezer's order
                        }
                    artist.value = MusicArtistData(a, albums, popular, songCount)
                } catch (ex: Exception) {
                    Timber.w(ex, "Loading artist failed")
                }
            }
        }

        /** Where the queue came from, for Now Playing's "PLAYING FROM ..." line (a mix or playlist; else the
         * song's album). Beta round 5: On Repeat said PLAYING FROM ALBUM VULTURES 1. */
        val playFrom = MutableStateFlow<PlayFrom?>(null)

        /** Now Playing's Lyrics button: stays on for the next opening */
        var lyricsOn = false

        /** Play a list from [start] (or shuffled) */
        fun playList(
            items: List<BaseItem>,
            start: Int,
            shuffled: Boolean,
            from: Pair<String, String>? = null,
        ) {
            if (items.isEmpty()) return
            playFrom.value = from?.let { PlayFrom(it.first, it.second, items.map { s -> s.id }.toSet()) }
            viewModelScope.launchIO {
                val list = if (shuffled) items.shuffled() else items
                musicService.setQueue(list, false)
                if (!shuffled && start > 0) withContext(Dispatchers.Main) { musicService.player.seekTo(start, 0L) }
            }
        }

        /** An artist's songs, newest album first (a queue of at most 200) */
        fun playArtist(
            id: UUID,
            shuffled: Boolean,
        ) {
            viewModelScope.launchIO {
                try {
                    val songs =
                        request(
                            GetItemsRequest(
                                albumArtistIds = listOf(id),
                                includeItemTypes = listOf(BaseItemKind.AUDIO),
                                recursive = true,
                                limit = 200,
                                sortBy =
                                    if (shuffled) {
                                        listOf(ItemSortBy.RANDOM)
                                    } else {
                                        listOf(ItemSortBy.PRODUCTION_YEAR, ItemSortBy.ALBUM, ItemSortBy.PARENT_INDEX_NUMBER, ItemSortBy.INDEX_NUMBER)
                                    },
                                sortOrder =
                                    if (shuffled) {
                                        listOf(SortOrder.ASCENDING)
                                    } else {
                                        listOf(SortOrder.DESCENDING, SortOrder.ASCENDING, SortOrder.ASCENDING, SortOrder.ASCENDING)
                                    },
                            ),
                        ).toBaseItems(api, false)
                    musicService.setQueue(songs, false)
                } catch (ex: Exception) {
                    Timber.w(ex, "Playing artist failed")
                }
            }
        }

        private var nowJob: Job? = null

        fun loadNow(item: AudioItem?) {
            nowJob?.cancel()
            if (item == null) return
            nowJob =
                viewModelScope.launchIO {
                    try {
                        val dto = api.libraryApi.getItem(itemId = item.id).content
                        nowFav.value = dto.userData?.isFavorite == true
                        nowYear.value = dto.productionYear
                            ?: dto.albumId?.let { aid -> runCatching { api.libraryApi.getItem(itemId = aid).content.productionYear }.getOrNull() }
                            ?: 0
                        val artistId = dto.albumArtists?.firstOrNull()?.id ?: item.artistId
                        if (artistId != null && nowArtist.value?.id != artistId) {
                            nowArtist.value = BaseItem.from(api.libraryApi.getItem(itemId = artistId).content, api, false)
                        }
                    } catch (ex: Exception) {
                        Timber.w(ex, "Loading now playing details failed")
                    }
                }
        }

        fun setFavorite(
            id: UUID,
            favorite: Boolean,
        ) {
            viewModelScope.launchIO {
                try {
                    favoriteWatchManager.setFavorite(id, favorite)
                    nowFav.value = favorite
                    home.value = home.value?.let { it.copy(liked = max(0, it.liked + if (favorite) 1 else -1)) }
                } catch (ex: Exception) {
                    Timber.w(ex, "Favourite failed")
                }
            }
        }

        fun imageUrl(
            id: UUID,
            type: ImageType = ImageType.PRIMARY,
            maxWidth: Int = 240,
        ) = api.imageApi.getItemImageUrl(itemId = id, imageType = type, imageIndex = if (type == ImageType.BACKDROP) 0 else null, maxWidth = maxWidth)

        /** An artist's wide picture: backdrop if it has one, else its photo */
        fun artistArt(
            a: BaseItem,
            maxWidth: Int = 1280,
        ) = if (!a.data.backdropImageTags.isNullOrEmpty()) imageUrl(a.id, ImageType.BACKDROP, maxWidth) else imageUrl(a.id, ImageType.PRIMARY, maxWidth)

        /**
         * The artist as they looked in [year]: their backdrops are dated in ProviderIds.IvfEras =
         * "fromYear:backdropIndex,..." (jellyfin-web-custom/backup/artist-eras.ps1; web: eraArt()).
         * Null when the artist has no dated pictures or the year is unknown.
         */
        fun eraArt(
            a: BaseItem,
            year: Int,
            maxWidth: Int = 900,
        ): String? {
            val count = a.data.backdropImageTags?.size ?: 0
            if (year <= 0 || count == 0) return null
            val eras =
                (a.data.providerIds?.get("IvfEras") ?: return null)
                    .split(',')
                    .mapNotNull { e -> e.split(':').takeIf { it.size == 2 }?.let { (y, i) -> y.toIntOrNull()?.let { yy -> i.toIntOrNull()?.let { ii -> yy to ii } } } }
                    .filter { (y, i) -> y > 0 && i < count }
                    .sortedBy { it.first }
            if (eras.isEmpty()) return null
            val pick = eras.lastOrNull { it.first <= year } ?: eras.first()
            return api.imageApi.getItemImageUrl(itemId = a.id, imageType = ImageType.BACKDROP, imageIndex = pick.second, maxWidth = maxWidth)
        }

        /** A small copy of an item's picture to read its colours from (artists: the wide one) */
        fun tintUrl(
            a: BaseItem,
            artist: Boolean = false,
        ) = if (artist) artistArt(a, 96) else imageUrl(a.id, maxWidth = 96)

        fun userImageUrl() = userId?.let { api.imageApi.getUserImageUrl(it) }

        /** Browse-all grids: the card last opened (key -> item id), so Back selects it again */
        val browseOpened = mutableMapOf<String, String>()

        /** Leaving Music: the music stops (it only plays while you're in Music). */
        fun stopMusic() {
            appScope.launch { musicService.stop() }
        }

        /** Now Playing lyrics: the song they belong to, and the lines (null = none) */
        val nowLyrics = MutableStateFlow<Pair<UUID, LyricDto?>?>(null)

        fun loadLyrics(id: UUID) {
            if (nowLyrics.value?.first == id) return
            nowLyrics.value = null
            viewModelScope.launchIO {
                val l =
                    try {
                        api.lyricApi.getLyrics(id).content.takeIf { !it.lyrics.isNullOrEmpty() }
                    } catch (ex: Exception) {
                        // 404 = the song has no lyrics
                        null
                    }
                nowLyrics.value = id to l
            }
        }

        /**
         * Radio (Spotify autoplay, user 2026-11-13: on): when the last song in the queue starts, similar
         * songs (Jellyfin's Instant Mix) are added after it so the music keeps going. Once per song.
         */
        private var radioFor: UUID? = null

        fun radio(item: AudioItem) {
            if (radioFor == item.id) return
            radioFor = item.id
            viewModelScope.launchIO {
                try {
                    val queued = withContext(Dispatchers.Main) { (0 until musicService.player.mediaItemCount).map { musicService.player.getMediaItemAt(it).mediaId } }.toSet()
                    val mix =
                        api.instantMixApi
                            .getInstantMixFromItem(userId = userId, itemId = item.id, limit = 60, fields = DetailItemFields)
                            .content.items
                            .map { BaseItem(it, false) }
                            .filter { it.id.toServerString() !in queued }
                            .shuffled()
                            .take(25)
                    mix.forEach { musicService.addToQueue(it) }
                } catch (ex: Exception) {
                    Timber.w(ex, "Radio failed")
                    radioFor = null
                }
            }
        }

        /** Play a Made for you mix: its songs in order, or 60 random songs from its albums */
        fun playMix(mix: MusicMix) {
            viewModelScope.launchIO {
                try {
                    val songs =
                        if (mix.songIds.isNotEmpty()) {
                            val got = request(GetItemsRequest(ids = mix.songIds, fields = DetailItemFields)).toBaseItems(api, false).associateBy { it.id }
                            mix.songIds.mapNotNull { got[it] }
                        } else {
                            request(
                                GetItemsRequest(
                                    parentId = libraryId,
                                    albumIds = mix.albumIds,
                                    includeItemTypes = listOf(BaseItemKind.AUDIO),
                                    recursive = true,
                                    sortBy = listOf(ItemSortBy.RANDOM),
                                    limit = 60,
                                    fields = DetailItemFields,
                                ),
                            ).toBaseItems(api, false)
                        }
                    playFrom.value = PlayFrom("MIX", mix.name, songs.map { it.id }.toSet())
                    musicService.setQueue(songs, false)
                } catch (ex: Exception) {
                    Timber.w(ex, "Playing mix failed")
                }
            }
        }

        /** Song menu: play after the current song / at the end of the queue / similar songs (radio) */
        fun playNext(song: BaseItem) = viewModelScope.launchIO { musicService.playNext(song) }

        fun addToQueue(song: BaseItem) = viewModelScope.launchIO { musicService.addToQueue(song) }

        /** Radio from a song, album or artist: Jellyfin's Instant Mix replaces the queue */
        fun startRadio(id: UUID) =
            viewModelScope.launchIO {
                try {
                    musicService.startInstantMix(id)
                } catch (ex: Exception) {
                    Timber.w(ex, "Radio failed")
                }
            }

        /** Up Next: jump to / remove / move a song in the queue */
        fun queuePlay(index: Int) = viewModelScope.launchIO { musicService.playIndex(index) }

        fun queueRemove(index: Int) = viewModelScope.launchIO { musicService.removeFromQueue(index) }

        fun queueMove(
            index: Int,
            to: Int,
        ) = viewModelScope.launchIO { musicService.moveQueue(index, to) }
    }

/** What the Home hero shows for the selected card */
private data class Hero(
    val title: String,
    val meta: String,
    val art: String?,
    val liked: Boolean = false,
    val avatar: String? = null,
    // album covers are square: shown whole, not cropped to a wide strip
    val square: Boolean = false,
    /** the picture the page colour comes from ("liked": the Liked Songs purple) */
    val tint: String? = null,
)

@Composable
fun IvanaFinMusicLibrary(
    preferences: UserPreferences,
    libraryId: UUID?,
    initialAlbumId: UUID?,
    modifier: Modifier = Modifier,
    viewModel: IvanaFinMusicViewModel = hiltViewModel(),
) {
    val scope = rememberCoroutineScope()
    val stack =
        remember {
            mutableStateListOf<MusicView>(MusicView.Home).apply { if (initialAlbumId != null) add(MusicView.Album(initialAlbumId)) }
        }
    val current = stack.last()
    var npOpen by remember { mutableStateOf(false) }
    var scrolled by remember { mutableFloatStateOf(0f) }
    var toTop by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { viewModel.load(libraryId) }
    // the page colour (Apple Music style): pages set it from their picture, it fades over 0.7 s
    val context = LocalContext.current
    val theme = remember { MuTheme(context, scope) }
    val edgeC = animateColorAsState(theme.target.edge, tween(700), label = "mtc")
    val accC = animateColorAsState(theme.target.acc, tween(700), label = "ma")
    val inkC = animateColorAsState(theme.target.ink, tween(700), label = "mi")
    val muColors = remember(edgeC, accC, inkC) { MuColors(edgeC, accC, inkC) }
    val flight = remember { MuFlight() }
    DisposableEffect(Unit) { onDispose { viewModel.stopMusic() } }
    // the TV's own screensaver stays off while music plays in Music (Now Playing has its own)
    val hostView = androidx.compose.ui.platform.LocalView.current
    DisposableEffect(hostView) { onDispose { hostView.keepScreenOn = false } }

    // What's playing (polled from the player: position moves every second)
    val player = viewModel.musicService.player
    var nowItem by remember { mutableStateOf<AudioItem?>(null) }
    var playing by remember { mutableStateOf(false) }
    var posMs by remember { mutableStateOf(0L) }
    var durMs by remember { mutableStateOf(0L) }
    var shuffle by remember { mutableStateOf(false) }
    var repeat by remember { mutableStateOf(Player.REPEAT_MODE_OFF) }
    LaunchedEffect(Unit) {
        while (true) {
            nowItem = player.currentMediaItem?.localConfiguration?.tag as? AudioItem
            playing = player.isPlaying
            posMs = player.currentPosition.coerceAtLeast(0)
            durMs = player.duration.takeIf { it > 0 } ?: 0L
            shuffle = player.shuffleModeEnabled
            repeat = player.repeatMode
            // radio: the last song in the queue started - similar songs are added after it
            nowItem?.let { if (player.mediaItemCount > 0 && !player.hasNextMediaItem() && player.repeatMode == Player.REPEAT_MODE_OFF) viewModel.radio(it) }
            hostView.keepScreenOn = playing
            delay(500)
        }
    }
    LaunchedEffect(nowItem?.id) { viewModel.loadNow(nowItem) }
    LaunchedEffect(nowItem == null) { if (nowItem == null) npOpen = false }
    // Starting a song (a new queue, or a jump to a song in a list) opens Now Playing; Back returns
    // to the page it was started from. A song ending and the next one starting does not.
    var npAuto by remember { mutableStateOf(false) }
    val lastClicked = remember { mutableStateOf<FocusRequester?>(null) }
    val playingRow = remember { mutableStateOf<FocusRequester?>(null) }
    DisposableEffect(player) {
        val listener =
            object : Player.Listener {
                // a song moved within or out of the queue: its neighbours (album levelling) may change
                override fun onTimelineChanged(
                    timeline: androidx.media3.common.Timeline,
                    reason: Int,
                ) = levelVolume(player)

                override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) = levelVolume(player)

                override fun onMediaItemTransition(
                    mediaItem: androidx.media3.common.MediaItem?,
                    reason: Int,
                ) {
                    if (mediaItem == null) return
                    levelVolume(player)
                    // show the new song now, not at the next 500 ms poll (a queue + jump to song N
                    // is two transitions: the second must replace the first straight away)
                    (mediaItem.localConfiguration?.tag as? AudioItem)?.let { nowItem = it }
                    posMs = 0L
                    durMs = player.duration.takeIf { it > 0 } ?: 0L
                    if (!npOpen &&
                        (reason == Player.MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED || reason == Player.MEDIA_ITEM_TRANSITION_REASON_SEEK)
                    ) {
                        playing = true
                        npAuto = true
                        npOpen = true
                    }
                }
            }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    // Home keeps its place (scroll, rows, selected card) while you're in a page opened from it
    val homeList = rememberLazyListState()
    val homeRows = remember { HashMap<String, LazyListState>() }
    var homeFocus by remember { mutableStateOf<String?>(null) }
    var heroKey by remember { mutableStateOf("liked") }

    val miniFocus = remember { FocusRequester() }
    val navFocus = remember { FocusRequester() }
    val pageFocus = remember { FocusRequester() }
    // Your Library keeps its place (scroll + the card you opened) while you're in an album/artist
    val libGrid = androidx.compose.foundation.lazy.grid.rememberLazyGridState()
    var libFocus by remember { mutableStateOf<UUID?>(null) }
    // album whose artist link was opened (Back to that album selects the link again)
    var artistFrom by remember { mutableStateOf<UUID?>(null) }
    // Search's Browse tile last opened (Back to Search selects it again)
    var browseFocus by remember { mutableStateOf<String?>(null) }
    // Each album page in the stack keeps its saved state (scroll, the row/card last pressed) while a
    // page opened from it is on top, so Back returns to that card (round-4 beta: Back from a "More by"
    // album went to Play). A page's state is dropped when it leaves the stack, so opening it again
    // later starts at the top.
    val pageStates = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    fun pageKey(
        i: Int,
        v: MusicView,
    ) = "$i:$v"
    fun go(
        v: MusicView,
        root: Boolean = false,
    ) {
        if (root) {
            stack.forEachIndexed { i, sv -> pageStates.removeState(pageKey(i, sv)) }
            stack.clear()
            stack.add(MusicView.Home)
            if (v != MusicView.Home) stack.add(v)
        } else {
            // (only the album the artist page was opened from keeps it; any other forward move
            // forgets it - artistFrom is set again right after this for an artist link)
            if (stack.lastOrNull() != v) artistFrom = null
            stack.add(v)
        }
        if (root) artistFrom = null
        scrolled = 0f
    }
    fun open(k: String) {
        when {
            k == "liked" -> go(MusicView.Liked)
            k.startsWith("album:") -> go(MusicView.Album(UUID.fromString(k.removePrefix("album:"))))
            k.startsWith("artist:") -> go(MusicView.Artist(UUID.fromString(k.removePrefix("artist:"))))
            k.startsWith("playlist:") -> go(MusicView.Playlist(UUID.fromString(k.removePrefix("playlist:"))))
            k == "browse:liked" -> go(MusicView.Liked)
            k.startsWith("browse:") -> go(MusicView.Browse(k.removePrefix("browse:")))
        }
    }
    BackHandler(enabled = npOpen || stack.size > 1) {
        if (npOpen) {
            npOpen = false
            // opened from the top-left pill: back to the pill; opened by starting a song: back to
            // the song row (or Play/Shuffle button) that started it
            val auto = npAuto
            scope.launch {
                delay(50)
                // (round-9 beta: the song playing now if its row is on the page - Next in Now Playing moved on
                // from the row that started it)
                val now = playingRow.value
                val onNow = auto && now != null && runCatching { now.requestFocus(androidx.compose.ui.focus.FocusDirection.Enter) }.getOrDefault(false)
                if (!onNow && (!auto || lastClicked.value?.tryRequestFocus() != true)) miniFocus.tryRequestFocus()
            }
            npAuto = false
        } else {
            val i = stack.lastIndex
            pageStates.removeState(pageKey(i, stack.removeAt(i)))
            scrolled = 0f
        }
    }

    // Full screen width: the navigation container pads pages left/right
    val screenW = LocalWindowInfo.current.containerSize.width
    var leftPx by remember { mutableStateOf(0f) }
    // the song menu (hold OK on a song) and its Add to playlist dialog
    var menuSong by remember { mutableStateOf<BaseItem?>(null) }
    val playlistVm: AddPlaylistViewModel = hiltViewModel()
    val playlistState by playlistVm.playlistState.collectAsState()
    var playlistFor by remember { mutableStateOf<UUID?>(null) }
    fun toast(t: String) = android.widget.Toast.makeText(context, t, android.widget.Toast.LENGTH_SHORT).show()
    menuSong?.let { s ->
        MuSongMenuDialog(
            song = s,
            onPlayNext = {
                viewModel.playNext(s)
                menuSong = null
                toast("Playing next")
            },
            onAddToQueue = {
                viewModel.addToQueue(s)
                menuSong = null
                toast("Added to queue")
            },
            onAddToPlaylist = {
                playlistVm.loadPlaylists()
                playlistFor = s.id
                menuSong = null
            },
            onRadio = {
                viewModel.startRadio(s.id)
                menuSong = null
            },
            // (round-8 beta: no way from a song to its artist or album - web's menu has View album / artist)
            onGoAlbum =
                s.data.albumId?.let { aid ->
                    {
                        menuSong = null
                        npOpen = false
                        go(MusicView.Album(aid))
                    }
                },
            onGoArtist =
                (s.data.albumArtists?.firstOrNull()?.id ?: s.data.artistItems?.firstOrNull()?.id)?.let { arid ->
                    {
                        menuSong = null
                        npOpen = false
                        go(MusicView.Artist(arid))
                    }
                },
            onDismiss = { menuSong = null },
        )
    }
    playlistFor?.let { id ->
        PlaylistDialog(
            title = stringResource(R.string.add_to_playlist),
            state = playlistState,
            onDismissRequest = { playlistFor = null },
            onClick = {
                playlistVm.addToPlaylist(it.id, id)
                playlistFor = null
                toast("Added to ${it.name}")
            },
            createEnabled = true,
            onCreatePlaylist = {
                playlistVm.createPlaylistAndAddItem(it, id)
                playlistFor = null
            },
            onSearch = playlistVm::loadPlaylists,
            elevation = 3.dp,
        )
    }
    CompositionLocalProvider(LocalMuTheme provides theme, LocalMuColors provides muColors, LocalMuFlight provides flight) {
    Box(modifier = modifier.fillMaxSize().onGloballyPositioned { leftPx = it.positionInWindow().x }) {
        Box(
            modifier =
                Modifier
                    .layout { m, c ->
                        val w = if (screenW > 0) screenW else c.maxWidth
                        val p = m.measure(Constraints.fixed(w, c.maxHeight))
                        layout(c.maxWidth, c.maxHeight) { p.place(-leftPx.roundToInt(), 0) }
                    }.drawBehind { drawRect(edgeC.value) },
        ) {
            // pages scroll only when the selected item would leave the screen, and keep it clear of the top bar
            MuScroll(start = 100.dp) {
            CompositionLocalProvider(LocalMuToTop provides toTop) {
            val onScrolled: (Float) -> Unit = { scrolled = it }
            CompositionLocalProvider(
                LocalMuLastClicked provides lastClicked,
                LocalMuPlayingRow provides playingRow,
                LocalMuPlaying provides playing,
                LocalMuSongMenu provides { menuSong = it },
                LocalMuRadio provides { viewModel.startRadio(it) },
            ) {
            // the page as one focus group: Down from the top bar goes into it (see MusicTopBar onDown)
            // page transitions: a new page fades and slides in 16dp (from the right going forward,
            // from the left on Back), ~220 ms. Enter only, so two pages are never on screen at once
            // (that would confuse where the focus goes).
            val depth = stack.size
            val prevDepth = remember { intArrayOf(depth) }
            val pageIn = remember(current, depth) { androidx.compose.animation.core.Animatable(0f) }
            val pageDir = remember(current, depth) { if (depth >= prevDepth[0]) 1f else -1f }
            SideEffect { prevDepth[0] = depth }
            LaunchedEffect(pageIn) { pageIn.animateTo(1f, tween(220, easing = androidx.compose.animation.core.FastOutSlowInEasing)) }
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = pageIn.value
                        translationX = (1f - pageIn.value) * 16.dp.toPx() * pageDir
                    }.focusRequester(pageFocus)
                    .focusRestorer()
                    .focusGroup(),
            ) {
            when (current) {
                MusicView.Home ->
                    MusicHomeView(
                        viewModel = viewModel,
                        listState = homeList,
                        rowState = { homeRows.getOrPut(it) { LazyListState() } },
                        restoreKey = homeFocus,
                        heroKey = heroKey,
                        nowAlbumId = nowItem?.albumId,
                        onFocusKey = {
                            homeFocus = it
                            heroKey = it
                        },
                        onRotate = { heroKey = it },
                        onOpen = ::open,
                        onScrolled = onScrolled,
                    )

                MusicView.Library ->
                    MusicLibraryView(
                        viewModel,
                        nowItem?.albumId,
                        onOpen = ::open,
                        onScrolled = onScrolled,
                        gridState = libGrid,
                        lastOpened = libFocus,
                        onOpened = { libFocus = it },
                    )

                MusicView.Search ->
                    MusicSearchView(
                        viewModel,
                        nowItem?.id,
                        playing,
                        onOpen = {
                            if (it.startsWith("browse:")) browseFocus = it
                            open(it)
                        },
                        onScrolled = onScrolled,
                        onUp = { navFocus.tryRequestFocus() },
                        browseFocus = browseFocus,
                    )

                MusicView.Liked ->
                    MusicLikedView(viewModel, nowItem?.id, playing, onScrolled = onScrolled)

                is MusicView.Playlist ->
                    key(current.id) {
                        MusicPlaylistView(
                            viewModel,
                            current.id,
                            nowItem?.id,
                            playing,
                            onScrolled = onScrolled,
                            // deleted: back to Your Library
                            onDeleted = {
                                val i = stack.lastIndex
                                if (i > 0) pageStates.removeState(pageKey(i, stack.removeAt(i)))
                                scrolled = 0f
                            },
                        )
                    }

                is MusicView.Browse ->
                    key(current.key) {
                        MusicBrowseView(viewModel, current.key, nowItem?.albumId, onOpen = ::open, onScrolled = onScrolled)
                    }

                is MusicView.Artist ->
                    key(current.id) {
                        // its own saved state (scroll, rows, the album opened) so Back returns to the same card
                        pageStates.SaveableStateProvider(pageKey(stack.lastIndex, current)) {
                            MusicArtistView(viewModel, current.id, nowItem?.albumId, nowItem?.id, playing, onOpen = ::open, onScrolled = onScrolled)
                        }
                    }

                is MusicView.Album ->
                    key(current.id) {
                        pageStates.SaveableStateProvider(pageKey(stack.lastIndex, current)) {
                        IvanaFinAlbumPage(
                            itemId = current.id,
                            preferences = preferences,
                            onOpenAlbum = { go(MusicView.Album(it)) },
                            onOpenArtist = {
                                go(MusicView.Artist(it))
                                artistFrom = current.id
                            },
                            startOnArtist = artistFrom == current.id,
                            onScrolled = onScrolled,
                            modifier = Modifier.fillMaxSize(),
                        )
                        }
                    }
            }
            }
            }
            MusicTopBar(
                viewModel = viewModel,
                current = current,
                rootView = if (current == MusicView.Library || current == MusicView.Search) current else stack.getOrNull(1)?.takeIf { it == MusicView.Library || it == MusicView.Search } ?: MusicView.Home,
                scrolled = scrolled,
                onTopFocus = { if (scrolled > 0f) toTop++ },
                nowItem = nowItem,
                playing = playing,
                miniFocus = miniFocus,
                navFocus = navFocus,
                onMini = {
                    npAuto = false
                    npOpen = true
                },
                onPlayPause = { if (player.isPlaying) player.pause() else player.play() },
                onNav = {
                    // Home from the top bar: a new mix of shortcut cards, the hero back on the first
                    if (it == MusicView.Home) {
                        viewModel.reshuffle()
                        homeFocus = null
                        heroKey = "liked"
                    }
                    go(it, root = true)
                },
                // Down from the bar into the page (the page is a focus group: it returns to what was
                // selected there, else its first item) - plain focus search found nothing below the bar
                onDown = { pageFocus.tryRequestFocus() },
            )
            // (its own recomposition scope: the play position changes twice a second, and only Now
            // Playing reads it - the rest of the Music screen doesn't re-run with it)
            MuScope {
            if (npOpen && nowItem != null) {
                // opening: Now Playing fades in while its cover flies in from where it was (the album
                // picture on the page when a song was started there, else the mini player's cover)
                val npIn = remember { androidx.compose.animation.core.Animatable(0f) }
                val flyFrom = remember { if (npAuto) flight.hero else flight.mini }
                LaunchedEffect(Unit) { npIn.animateTo(1f, tween(240, easing = androidx.compose.animation.core.FastOutSlowInEasing)) }
                NowPlayingView(
                    viewModel = viewModel,
                    item = nowItem!!,
                    playing = playing,
                    posMs = posMs,
                    durMs = durMs,
                    shuffle = shuffle,
                    repeat = repeat,
                    onShuffle = { player.shuffleModeEnabled = !player.shuffleModeEnabled },
                    onPrev = { player.seekToPrevious(); player.play() }, // (round 8: like web - skipping while paused starts the song)
                    onPlayPause = { if (player.isPlaying) player.pause() else if (player.mediaItemCount > 0) player.play() },
                    onNext = { player.seekToNext(); player.play() },
                    onRepeat = {
                        player.repeatMode =
                            when (player.repeatMode) {
                                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                                else -> Player.REPEAT_MODE_OFF
                            }
                    },
                    onSeek = { player.seekTo((player.currentPosition + it).coerceIn(0L, max(0L, player.duration - 500))) },
                    onSeekTo = { player.seekTo(it) },
                    // About the artist / the artist's name: close Now Playing, open the artist's page
                    // (Back from there returns to the page underneath, like on the web)
                    onArtist = {
                        npOpen = false
                        npAuto = false
                        go(MusicView.Artist(it))
                    },
                    flyFrom = flyFrom,
                    modifier = Modifier.zIndex(10f).graphicsLayer { alpha = npIn.value },
                )
            }
            }
            }
            }
        }
    }
    }
}

/** A composable lambda is its own recomposition scope: state read inside re-runs only this part. */
@Composable
private fun MuScope(content: @Composable () -> Unit) = content()

// ---- top bar ---------------------------------------------------------------------------------------

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
private fun MusicTopBar(
    viewModel: IvanaFinMusicViewModel,
    current: MusicView,
    rootView: MusicView,
    scrolled: Float,
    onTopFocus: () -> Unit,
    nowItem: AudioItem?,
    playing: Boolean,
    miniFocus: FocusRequester,
    navFocus: FocusRequester,
    onMini: () -> Unit,
    onPlayPause: () -> Unit,
    onNav: (MusicView) -> Unit,
    onDown: () -> Boolean,
) {
    val muFlight = LocalMuFlight.current
    val context = LocalContext.current
    Box(
        Modifier
            .fillMaxWidth()
            .height(104.dp)
            // the tabs stay at their place on the page and scroll away with it; selecting one scrolls back up
            .offset { IntOffset(0, -min(scrolled, 4000f).roundToInt()) }
            .onFocusChanged { if (it.hasFocus) onTopFocus() }
            .onPreviewKeyEvent { if (it.type == KeyEventType.KeyDown && it.key == Key.DirectionDown) onDown() else false },
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth().padding(start = 40.dp, end = 40.dp, top = 34.dp),
        ) {
            // now playing pill (tinted from the cover)
            if (nowItem != null) {
                var tint by remember { mutableStateOf(MuCard) }
                LaunchedEffect(nowItem.imageUrl) {
                    val url = nowItem.imageUrl ?: return@LaunchedEffect
                    coverBitmap(context, url)?.let { tint = coverTint(it) }
                }
                Surface(
                    onClick = onMini,
                    shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(4.dp)),
                    colors = ClickableSurfaceDefaults.colors(containerColor = tint, focusedContainerColor = tint),
                    border = ClickableSurfaceDefaults.border(focusedBorder = Border(BorderStroke(2.dp, Color.White))),
                    scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
                    modifier = Modifier.width(200.dp).height(36.dp).focusRequester(miniFocus),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MuImage(
                            model = nowItem.imageUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(36.dp).background(Color(0xFF333333)).onGloballyPositioned { muFlight?.mini = it.boundsInWindow() },
                        )
                        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                            Text(nowItem.title ?: "", fontSize = 11.sp, lineHeight = 14.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(nowItem.artistNames ?: "", fontSize = 8.5.sp, lineHeight = 11.sp, color = MuDim, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(if (playing) Fa.PAUSE else Fa.PLAY, fontFamily = FontAwesome, fontSize = 12.sp, color = Color.White, modifier = Modifier.padding(end = 12.dp))
                    }
                }
            } else {
                Spacer(Modifier.width(200.dp))
            }
            // Home / Search / Your Library
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                // coming up from the page: the tab that is open, not the nearest one (beta round 5: Up
                // from the Playlists tab went to Home)
                modifier = Modifier.weight(1f).focusGroup().focusProperties { enter = { navFocus } },
            ) {
                NavPill(Fa.HOME, "Home", rootView == MusicView.Home, { onNav(MusicView.Home) }, if (rootView == MusicView.Home) Modifier.focusRequester(navFocus) else Modifier)
                NavPill(Fa.SEARCH, "Search", rootView == MusicView.Search, { onNav(MusicView.Search) }, if (rootView == MusicView.Search) Modifier.focusRequester(navFocus) else Modifier)
                NavPill(Fa.MUSIC, "Your Library", rootView == MusicView.Library, { onNav(MusicView.Library) }, if (rootView == MusicView.Library) Modifier.focusRequester(navFocus) else Modifier)
            }
            // as wide as the now-playing pill, so Home / Search / Your Library stay centred
            Spacer(Modifier.width(200.dp))
        }
    }
}

@Composable
private fun NavPill(
    glyph: String,
    label: String,
    on: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val c = if (focused) Color.Black else if (on) Color.White else Color.White.copy(alpha = .6f)
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = ClickableSurfaceDefaults.shape(CircleShape),
        colors = ClickableSurfaceDefaults.colors(containerColor = Color.Transparent, focusedContainerColor = Color.White),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
        modifier = modifier.height(36.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxHeight().padding(horizontal = 10.dp)) {
            // (a soft shadow when not selected: "Your Library" vanished over a bright artist photo - round-9 beta)
            val sh = if (focused) null else androidx.compose.ui.graphics.Shadow(Color.Black.copy(alpha = .8f), androidx.compose.ui.geometry.Offset(0f, 1f), 8f)
            Text(glyph, fontFamily = FontAwesome, fontSize = 14.sp, color = c, style = androidx.compose.ui.text.TextStyle(shadow = sh))
            Spacer(Modifier.width(7.dp))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = c, style = androidx.compose.ui.text.TextStyle(shadow = sh))
        }
    }
}

// ---- Home ------------------------------------------------------------------------------------------

@Composable
private fun MusicHomeView(
    viewModel: IvanaFinMusicViewModel,
    listState: LazyListState,
    rowState: (String) -> LazyListState,
    restoreKey: String?,
    heroKey: String,
    nowAlbumId: UUID?,
    onFocusKey: (String) -> Unit,
    onRotate: (String) -> Unit,
    onOpen: (String) -> Unit,
    onScrolled: (Float) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val home by viewModel.home.collectAsState()
    // selecting a card shows it in the hero and holds the rotation (below) for 15 s
    var lastUser by remember { mutableStateOf(0L) }
    val onFocusKey: (String) -> Unit = {
        lastUser = System.currentTimeMillis()
        onFocusKey(it)
    }
    val data = home ?: return MuSkeleton(shortcuts = true)
    val focusFirst = remember { FocusRequester() }
    val focusRestore = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(60)
        // (requestFocus(direction) says whether it worked - tryRequestFocus() "succeeds" on a card that isn't
        // built yet, so Back from a mix landed on the first card - beta round 6, f11)
        if (restoreKey != null) {
            repeat(20) {
                if (runCatching { focusRestore.requestFocus(androidx.compose.ui.focus.FocusDirection.Enter) }.getOrDefault(false)) return@LaunchedEffect
                delay(50)
            }
        }
        focusFirst.tryRequestFocus()
    }
    LaunchedEffect(listState) {
        snapshotFlow { if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset.toFloat() else 100000f }.collect { onScrolled(it) }
    }
    val toTop = LocalMuToTop.current
    val toTopStart = remember { toTop }
    LaunchedEffect(toTop) { if (toTop != toTopStart) listState.scrollToItem(0) }
    // the hero follows the selected card (a moment later, so quick scrolling doesn't redraw it every step)
    var shownKey by remember { mutableStateOf(heroKey) }
    LaunchedEffect(heroKey) {
        delay(140)
        shownKey = heroKey
    }
    val hero = remember(shownKey, data) { heroFor(viewModel, data, shownKey) }
    MuTint(hero.tint)
    // the hero rotates through the shortcut albums every 7 s
    LaunchedEffect(data.recent) {
        while (true) {
            delay(7000)
            if (System.currentTimeMillis() - lastUser < 15000) continue
            val keys = data.recent.map { "album:${it.id}" }
            if (keys.isEmpty()) continue
            val i = keys.indexOf(shownKey)
            onRotate(keys[(if (i < 0) 1 else i + 1) % keys.size])
        }
    }
    val firstKey = data.recent.firstOrNull()?.let { "album:${it.id}" }
    fun keyMod(k: String, shortcut: Boolean = false): Modifier =
        when {
            k == restoreKey -> Modifier.focusRequester(focusRestore)
            // (only on the shortcut: the same album also sits in the rows below, and selecting that
            // one opened Music Home scrolled down)
            shortcut && k == firstKey -> Modifier.focusRequester(focusFirst)
            else -> Modifier
        }

    Box(Modifier.fillMaxSize()) {
        HeroArt(
            url = hero.art,
            liked = hero.liked,
            square = hero.square,
            scrollPx = { if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset.toFloat() else 100000f },
            modifier = Modifier.align(Alignment.TopEnd),
        )
        LazyColumn(state = listState, contentPadding = PaddingValues(bottom = 48.dp), modifier = Modifier.fillMaxSize()) {
            item("hero") {
                HeroText(title = hero.title, meta = hero.meta, avatarUrl = hero.avatar, likedAvatar = hero.liked)
            }
            item("shortcuts") {
                val cards: List<BaseItem?> = data.recent
                // on the shortcuts the whole hero stays in view
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier =
                        Modifier
                            .padding(start = 40.dp, end = 40.dp, top = 2.dp)
                            .onFocusChanged { if (it.hasFocus) scope.launch { listState.animateScrollToItem(0) } },
                ) {
                    cards.chunked(4).forEach { rowCards ->
                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            rowCards.forEach { a ->
                                val k = if (a == null) "liked" else "album:${a.id}"
                                ShortcutCard(
                                    name = a?.name ?: "Liked Songs",
                                    imageUrl = a?.let { viewModel.imageUrl(it.id, maxWidth = 120) },
                                    liked = a == null,
                                    playing = a != null && a.id == nowAlbumId,
                                    onClick = { onOpen(k) },
                                    onFocus = {
                                        onFocusKey(k)
                                    },
                                    modifier = Modifier.weight(1f).then(keyMod(k, shortcut = true)),
                                )
                            }
                            repeat(4 - rowCards.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
            // Made for you: mixes from your play history and the album years (OK plays the mix)
            if (data.mixes.isNotEmpty()) {
                item("mixes") {
                    Column {
                        MuSectionTitle("Made for you")
                        MuLazyRow(state = rowState("mixes")) {
                            itemsIndexed(data.mixes, key = { _, m -> m.key }) { i, m ->
                                val k = "mix:${m.key}"
                                MixCard(
                                    name = m.name,
                                    sub = m.sub,
                                    covers = m.covers.map { viewModel.imageUrl(it) },
                                    onClick = { viewModel.playMix(m) },
                                    onFocus = { onFocusKey(k) },
                                    // (round-7 beta: Right on the last mix jumped up to the album cards)
                                    modifier = keyMod(k).then(if (i == data.mixes.lastIndex) Modifier.focusProperties { right = FocusRequester.Cancel } else Modifier),
                                )
                            }
                        }
                    }
                }
            }
            fun albumRow(
                id: String,
                title: String,
                albums: List<BaseItem>,
            ) {
                if (albums.isEmpty()) return
                item(id) {
                    Column {
                        MuSectionTitle(title)
                        MuLazyRow(state = rowState(id)) {
                            itemsIndexed(albums, key = { _, a -> a.id }) { _, a ->
                                val k = "album:${a.id}"
                                CoverCard(
                                    name = a.name ?: "",
                                    imageUrl = viewModel.imageUrl(a.id),
                                    playing = a.id == nowAlbumId,
                                    onClick = { onOpen(k) },
                                    onFocus = { onFocusKey(k) },
                                    modifier = keyMod(k),
                                )
                            }
                        }
                    }
                }
            }
            albumRow("jump", "Jump back in", data.played.take(20))
            albumRow("added", "Recently added", data.added)
            albumRow("albums", "Albums", data.all)
            if (data.artists.isNotEmpty()) {
                item("artists") {
                    Column {
                        MuSectionTitle("Artists")
                        MuLazyRow(state = rowState("artists")) {
                            itemsIndexed(data.artists, key = { _, a -> a.id }) { _, a ->
                                val k = "artist:${a.id}"
                                CoverCard(
                                    name = a.name ?: "",
                                    imageUrl = viewModel.imageUrl(a.id),
                                    round = true,
                                    onClick = { onOpen(k) },
                                    onFocus = { onFocusKey(k) },
                                    modifier = keyMod(k),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun heroFor(
    vm: IvanaFinMusicViewModel,
    data: MusicHomeData,
    key: String,
): Hero {
    if (key.startsWith("artist:")) {
        data.artists.firstOrNull { "artist:${it.id}" == key }?.let {
            return Hero(it.name ?: "", "Artist", vm.artistArt(it), avatar = vm.imageUrl(it.id, maxWidth = 48), tint = vm.tintUrl(it, true))
        }
    }
    if (key.startsWith("mix:")) {
        data.mixes.firstOrNull { "mix:${it.key}" == key }?.let { m ->
            val cover = m.covers.firstOrNull()
            return Hero(m.name, "Mix • ${m.sub}", cover?.let { vm.imageUrl(it, maxWidth = 2000) }, square = true, tint = cover?.let { vm.imageUrl(it, maxWidth = 96) })
        }
    }
    // an album (the first shortcut when nothing is selected yet)
    run {
        ((data.recent + data.added + data.all).firstOrNull { "album:${it.id}" == key } ?: data.recent.firstOrNull())?.let { a ->
            val artist = a.data.albumArtists?.firstOrNull()
            val bits = listOfNotNull(a.data.albumArtist ?: artist?.name, "Album", a.data.childCount?.takeIf { it > 0 }?.let { songsLabel(it) })
            return Hero(a.name ?: "", bits.joinToString(" • "), vm.imageUrl(a.id, maxWidth = 2000), avatar = artist?.let { vm.imageUrl(it.id, maxWidth = 48) }, square = true, tint = vm.tintUrl(a))
        }
    }
    return Hero("Music", "", null)
}

// ---- Your Library ----------------------------------------------------------------------------------

@Composable
private fun MusicLibraryView(
    viewModel: IvanaFinMusicViewModel,
    nowAlbumId: UUID?,
    onOpen: (String) -> Unit,
    onScrolled: (Float) -> Unit,
    // kept by the caller so Back from an album/artist returns to that card, scrolled as it was
    gridState: LazyGridState,
    lastOpened: UUID?,
    onOpened: (UUID) -> Unit,
) {
    val items by viewModel.library.collectAsState()
    val artists by viewModel.libraryArtists.collectAsState()
    val playlists by viewModel.libraryPlaylists.collectAsState()
    val sortIdx by viewModel.sort.collectAsState()
    val first = remember { FocusRequester() }
    val back = remember { FocusRequester() }
    var newPlaylist by remember { mutableStateOf(false) }
    if (newPlaylist) {
        MuNewPlaylistDialog(
            onCreate = {
                newPlaylist = false
                viewModel.createPlaylist(it)
            },
            onDismiss = { newPlaylist = false },
        )
    }
    LaunchedEffect(Unit) {
        viewModel.loadLibrary()
        delay(80)
        // the card you opened, else the selected chip (Albums or Artists)
        if (lastOpened == null || !back.tryRequestFocus()) first.tryRequestFocus()
    }
    LaunchedEffect(gridState) {
        snapshotFlow { if (gridState.firstVisibleItemIndex == 0) gridState.firstVisibleItemScrollOffset.toFloat() else 100000f }.collect { onScrolled(it) }
    }
    val toTop = LocalMuToTop.current
    val toTopStart = remember { toTop }
    LaunchedEffect(toTop) { if (toTop != toTopStart) gridState.scrollToItem(0) }
    // the page colour moves through the albums (or artists) shown
    MuCycle(remember(items, artists) { items.map { if (playlists) viewModel.imageUrl(it.id, maxWidth = 96) else viewModel.tintUrl(it, artists) } })
    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(7),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(start = 40.dp, end = 40.dp, bottom = 48.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "head", span = { GridItemSpan(maxLineSpan) }) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(top = 110.dp, bottom = 0.dp),
            ) {
                Text("Your Library", fontSize = MuType.pageTitle, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(end = 12.dp))
                if (items.isNotEmpty()) Text("${items.size} ${if (playlists) (if (items.size == 1) "playlist" else "playlists") else if (artists) (if (items.size == 1) "artist" else "artists") else (if (items.size == 1) "album" else "albums")}", fontSize = 11.sp, color = Color.White.copy(alpha = .65f), modifier = Modifier.padding(end = 6.dp))
                // (Left from Albums - the first tab - stays there; it jumped down into the grid)
                val albumsOn = !artists && !playlists
                MuChip("Albums", on = albumsOn, onClick = { viewModel.setLibraryTab(0) }, modifier = (if (albumsOn) Modifier.focusRequester(first) else Modifier).focusProperties { left = FocusRequester.Cancel })
                MuChip("Artists", on = artists, onClick = { viewModel.setLibraryTab(1) }, modifier = if (artists) Modifier.focusRequester(first) else Modifier)
                MuChip("Playlists", on = playlists, onClick = { viewModel.setLibraryTab(2) }, modifier = if (playlists) Modifier.focusRequester(first) else Modifier)
                Spacer(Modifier.weight(1f))
                if (albumsOn) SortChip(sortIdx, onPick = { viewModel.setSort(it) })
                // a new, empty playlist (beta round 5: there was no way to make one from here)
                if (playlists) MuPill(Fa.PLUS, text = "New playlist", onClick = { newPlaylist = true })
            }
        }
        if (playlists && items.isEmpty()) {
            item(key = "noPlaylists", span = { GridItemSpan(maxLineSpan) }) {
                Text("No playlists yet. Choose New playlist, or hold OK on a song and choose Add to playlist.", fontSize = 13.sp, color = Color.White.copy(alpha = .6f), modifier = Modifier.padding(top = 20.dp))
            }
        }
        itemsIndexed(items, key = { _, a -> a.id }) { _, a ->
            val mod = if (a.id == lastOpened) Modifier.focusRequester(back) else Modifier
            if (playlists) {
                CoverCard(
                    name = a.name ?: "",
                    imageUrl = viewModel.imageUrl(a.id),
                    sub = "Playlist" + (a.data.childCount?.let { " • " + songsLabel(it) } ?: ""),
                    width = null,
                    panel = true,
                    onClick = {
                        onOpened(a.id)
                        onOpen("playlist:${a.id}")
                    },
                    modifier = mod,
                )
            } else if (artists) {
                CoverCard(
                    name = a.name ?: "",
                    imageUrl = viewModel.imageUrl(a.id),
                    round = true,
                    sub = "Artist",
                    width = null,
                    panel = true,
                    onClick = {
                        onOpened(a.id)
                        onOpen("artist:${a.id}")
                    },
                    modifier = mod,
                )
            } else {
                CoverCard(
                    name = a.name ?: "",
                    imageUrl = viewModel.imageUrl(a.id),
                    sub = listOfNotNull(a.data.productionYear?.toString(), a.data.albumArtist ?: "Album").joinToString(" • "),
                    playing = a.id == nowAlbumId,
                    width = null,
                    panel = true,
                    onClick = {
                        onOpened(a.id)
                        onOpen("album:${a.id}")
                    },
                    modifier = mod,
                )
            }
        }
    }
}

/** The sort chip: opens a "Sort by" list under it (current order ticked, Back closes it). */
@Composable
private fun SortChip(
    sortIdx: Int,
    onPick: (Int) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val chipFocus = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    fun close() {
        open = false
        scope.launch {
            delay(50)
            chipFocus.tryRequestFocus()
        }
    }
    Box {
        MuChip(MusicSorts[sortIdx].label, glyph = Fa.SORT, on = false, onClick = { open = true }, modifier = Modifier.focusRequester(chipFocus))
        if (open) {
            val dy = with(LocalDensity.current) { 34.dp.roundToPx() }
            Popup(
                alignment = Alignment.TopEnd,
                offset = IntOffset(0, dy),
                onDismissRequest = { close() },
                properties = PopupProperties(focusable = true),
            ) {
                val curFocus = remember { FocusRequester() }
                LaunchedEffect(Unit) {
                    delay(30)
                    curFocus.tryRequestFocus()
                }
                Column(
                    Modifier
                        .width(180.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF282828))
                        .padding(6.dp),
                ) {
                    Text(
                        "SORT BY",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = .45.sp,
                        color = Color.White.copy(alpha = .6f),
                        modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 4.dp),
                    )
                    MusicSorts.forEachIndexed { i, s ->
                        val on = i == sortIdx
                        Surface(
                            onClick = {
                                onPick(i)
                                close()
                            },
                            shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(4.dp)),
                            colors =
                                ClickableSurfaceDefaults.colors(
                                    containerColor = Color.Transparent,
                                    focusedContainerColor = Color.White.copy(alpha = .12f),
                                ),
                            scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
                            modifier = Modifier.fillMaxWidth().then(if (on) Modifier.focusRequester(curFocus) else Modifier),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                            ) {
                                val c = if (on) MuGreen else Color.White
                                Text(s.label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = c, modifier = Modifier.weight(1f))
                                if (on) Text(Fa.CHECK, fontFamily = FontAwesome, fontSize = 11.sp, color = c)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MuChip(
    text: String,
    on: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    glyph: String? = null,
) {
    var focused by remember { mutableStateOf(false) }
    Surface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(CircleShape),
        colors =
            ClickableSurfaceDefaults.colors(
                containerColor = if (on) MuGreen else Color.White.copy(alpha = .1f),
                focusedContainerColor = if (on) MuGreen else Color.White.copy(alpha = .2f),
            ),
        // the selected chip is white: a ring right on it vanished, so it gets one drawn further out
        // (below) with a dark gap between them
        border = ClickableSurfaceDefaults.border(focusedBorder = if (on) Border.None else Border(BorderStroke(2.dp, Color.White), inset = (-3).dp)),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
        modifier =
            modifier
                .height(26.dp)
                .onFocusChanged { focused = it.hasFocus || it.isFocused }
                .drawWithContent {
                    drawContent()
                    if (on && focused) {
                        val g = 4.dp.toPx()
                        val w = 2.dp.toPx()
                        drawRoundRect(
                            color = Color.White,
                            topLeft = androidx.compose.ui.geometry.Offset(-g - w / 2, -g - w / 2),
                            size = androidx.compose.ui.geometry.Size(size.width + 2 * g + w, size.height + 2 * g + w),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2 + g),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(w),
                        )
                    }
                },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxHeight().padding(horizontal = 12.dp)) {
            val c = if (on) MuInk else Color.White
            if (glyph != null) {
                Text(glyph, fontFamily = FontAwesome, fontSize = 11.sp, color = c)
                Spacer(Modifier.width(5.dp))
            }
            Text(text, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = c)
        }
    }
}

// ---- Search ----------------------------------------------------------------------------------------

@Composable
private fun MusicSearchView(
    viewModel: IvanaFinMusicViewModel,
    nowId: UUID?,
    playing: Boolean,
    onOpen: (String) -> Unit,
    onScrolled: (Float) -> Unit,
    onUp: () -> Boolean,
    browseFocus: String? = null,
) {
    val results by viewModel.search.collectAsState()
    // (round-7 beta: Back from a result came back to an empty box and no results - kept with the page now)
    // (round-9 beta: the saved text was lost on Back while the results stayed - both live in the view model now)
    var text by remember { mutableStateOf(viewModel.searchText) }
    LaunchedEffect(text) { viewModel.searchText = text }
    val boxFocus = remember { FocusRequester() }
    // the box only types (keyboard up) after OK on it: passing through it with the remote brought the
    // keyboard up over the Browse tiles (round-4 beta)
    var typing by remember { mutableStateOf(false) }
    val keyboard = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    // Down from the search box goes to the first result (the text field kept Down to itself)
    val firstResult = remember { FocusRequester() }
    val tileFocus = remember { FocusRequester() }
    val listState = rememberLazyListState()
    // Nothing typed: start on a Browse tile (the one last opened, else the first) - starting on the box
    // brought the keyboard up over the tiles, also on every Back from a tile's page (round-4 beta).
    // Up from the tiles reaches the box; OK on it types.
    LaunchedEffect(Unit) {
        delay(120)
        // (coming back with a search typed: run it again if needed and select the first result)
        if (text.isNotBlank()) {
            if (results.artists.isEmpty() && results.albums.isEmpty() && results.songs.isEmpty()) viewModel.search(text)
            if (!firstResult.tryRequestFocus()) boxFocus.tryRequestFocus()
        } else if (!(tileFocus.tryRequestFocus() || firstResult.tryRequestFocus())) boxFocus.tryRequestFocus()
    }
    LaunchedEffect(listState) {
        snapshotFlow { if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset.toFloat() else 100000f }.collect { onScrolled(it) }
    }
    val toTop = LocalMuToTop.current
    val toTopStart = remember { toTop }
    LaunchedEffect(toTop) { if (toTop != toTopStart) listState.scrollToItem(0) }
    val home by viewModel.home.collectAsState()
    // the page colour moves through all the albums
    MuCycle(remember(home) { home?.all.orEmpty().map { viewModel.tintUrl(it) } })
    LazyColumn(state = listState, contentPadding = PaddingValues(bottom = 48.dp), modifier = Modifier.fillMaxSize()) {
        item("box") {
            EditTextBox(
                value = text,
                onValueChange = {
                    text = it
                    viewModel.search(it)
                },
                keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Search),
                keyboardActions =
                    KeyboardActions(onSearch = {
                        viewModel.search(text)
                        typing = false
                        keyboard?.hide()
                    }),
                readOnly = !typing,
                leadingIcon = { Text(Fa.SEARCH, fontFamily = FontAwesome, fontSize = 16.sp, color = MuDim) },
                // (round-7 beta: an empty dark box said nothing about what it was for - same words as web)
                placeholder = { Text("What do you want to listen to?", color = MuDim) },
                modifier =
                    Modifier
                        .padding(start = 40.dp, top = 110.dp, bottom = 6.dp)
                        .width(480.dp)
                        .focusRequester(boxFocus)
                        .onFocusChanged { if (!it.isFocused) typing = false }
                        .onPreviewKeyEvent {
                            if (it.type == KeyEventType.KeyUp && (it.key == Key.DirectionCenter || it.key == Key.Enter) && !typing) {
                                typing = true
                                keyboard?.show()
                                true
                            } else if (it.type != KeyEventType.KeyDown) {
                                false
                            } else if (it.key == Key.DirectionDown) {
                                firstResult.tryRequestFocus()
                            } else if (it.key == Key.DirectionUp) {
                                onUp() // Up from the box goes to the top bar (the text field kept it too)
                            } else {
                                false
                            }
                        },
            )
        }
        // nothing typed: Browse all
        val h = home
        if (text.isBlank() && h != null) {
            item("browse") { BrowseTiles(viewModel, h, onOpen, firstResult, browseFocus, tileFocus) }
        }
        // Artists and Albums first, then the songs (beta round 5: with up to 30 songs first, the albums
        // and artists were never seen)
        if (results.artists.isNotEmpty()) {
            item("artists") {
                Column {
                    MuSectionTitle("Artists")
                    MuLazyRow() {
                        itemsIndexed(results.artists, key = { _, a -> a.id }) { i, a ->
                            CoverCard(name = a.name ?: "", imageUrl = viewModel.imageUrl(a.id), round = true, onClick = { onOpen("artist:${a.id}") }, modifier = if (i == 0) Modifier.focusRequester(firstResult) else Modifier)
                        }
                    }
                }
            }
        }
        if (results.albums.isNotEmpty()) {
            item("albums") {
                Column {
                    MuSectionTitle("Albums")
                    MuLazyRow() {
                        itemsIndexed(results.albums, key = { _, a -> a.id }) { i, a ->
                            CoverCard(
                                name = a.name ?: "",
                                imageUrl = viewModel.imageUrl(a.id),
                                onClick = { onOpen("album:${a.id}") },
                                modifier = if (i == 0 && results.artists.isEmpty()) Modifier.focusRequester(firstResult) else Modifier,
                            )
                        }
                    }
                }
            }
        }
        if (results.songs.isNotEmpty()) {
            item("songsTitle") { MuSectionTitle("Songs") }
            itemsIndexed(results.songs, key = { _, s -> "s" + s.id }) { i, s ->
                MuTrackRow(
                    modifier = if (i == 0 && results.albums.isEmpty() && results.artists.isEmpty()) Modifier.focusRequester(firstResult) else Modifier,
                    number = (i + 1).toString(),
                    title = s.name ?: "",
                    sub = listOfNotNull(s.data.artists?.joinToString(", ")?.takeIf { it.isNotBlank() } ?: s.data.albumArtist, s.data.album).joinToString(" • "),
                    duration = s.data.runTimeTicks?.let { minSecTicks(it) } ?: "",
                    playing = s.id == nowId,
                    paused = !playing,
                    onLongClick = muSongMenu(s),
                    onClick = {
                        if (s.id == nowId) {
                            val p = viewModel.musicService.player
                            if (p.isPlaying) p.pause() else p.play()
                        } else {
                            viewModel.playList(listOf(s), 0, false)
                        }
                    },
                )
            }
        }
    }
}

// ---- Liked Songs -----------------------------------------------------------------------------------

@Composable
private fun MusicLikedView(
    viewModel: IvanaFinMusicViewModel,
    nowId: UUID?,
    playing: Boolean,
    onScrolled: (Float) -> Unit,
) {
    val songs by viewModel.liked.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadLiked() }
    MuTintPal(LikedPal)
    val list = songs ?: return MuSkeleton(songs = true)
    val listState = rememberLazyListState()
    val playFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(60)
        playFocus.tryRequestFocus()
    }
    LaunchedEffect(listState) {
        snapshotFlow { if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset.toFloat() else 100000f }.collect { onScrolled(it) }
    }
    val toTop = LocalMuToTop.current
    val toTopStart = remember { toTop }
    LaunchedEffect(toTop) { if (toTop != toTopStart) listState.scrollToItem(0) }
    val listPlaying = list.any { it.id == nowId }
    Box(Modifier.fillMaxSize()) {
        HeroArt(
            url = null,
            liked = true,
            scrollPx = { if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset.toFloat() else 100000f },
            modifier = Modifier.align(Alignment.TopEnd),
        )
        LazyColumn(state = listState, contentPadding = PaddingValues(bottom = 48.dp), modifier = Modifier.fillMaxSize()) {
            item("hero") { HeroText(kind = "Playlist", title = "Liked Songs", meta = "Playlist • " + songsLabel(list.size), likedAvatar = true) }
            item("acts") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(start = 40.dp, top = 16.dp, bottom = 10.dp)) {
                    val pause = listPlaying && playing
                    MuPill(
                        glyph = if (pause) Fa.PAUSE else Fa.PLAY,
                        text = if (pause) "Pause" else "Play",
                        primary = true,
                        onClick = {
                            if (listPlaying) {
                                val p = viewModel.musicService.player
                                if (p.isPlaying) p.pause() else p.play()
                            } else {
                                viewModel.playList(list, 0, false, "PLAYLIST" to "Liked Songs")
                            }
                        },
                        modifier = Modifier.focusRequester(playFocus),
                    )
                    MuPill(glyph = Fa.SHUFFLE, text = "Shuffle", onClick = { viewModel.playList(list, 0, true, "PLAYLIST" to "Liked Songs") })
                }
            }
            if (list.isEmpty()) {
                item("empty") {
                    Text(
                        "Songs you like will appear here. Select the heart on Now Playing.",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = .6f),
                        modifier = Modifier.padding(horizontal = 40.dp, vertical = 20.dp),
                    )
                }
            }
            itemsIndexed(list, key = { _, s -> s.id }) { i, s ->
                MuTrackRow(
                    number = (i + 1).toString(),
                    title = s.name ?: "",
                    sub = listOfNotNull(s.data.artists?.joinToString(", ")?.takeIf { it.isNotBlank() } ?: s.data.albumArtist, s.data.album).joinToString(" • "),
                    duration = s.data.runTimeTicks?.let { minSecTicks(it) } ?: "",
                    playing = s.id == nowId,
                    paused = !playing,
                    onLongClick = muSongMenu(s),
                    onClick = {
                        if (s.id == nowId) {
                            val p = viewModel.musicService.player
                            if (p.isPlaying) p.pause() else p.play()
                        } else {
                            viewModel.playList(list, i, false, "PLAYLIST" to "Liked Songs")
                        }
                    },
                )
            }
        }
    }
}

// ---- Artist ----------------------------------------------------------------------------------------

@Composable
private fun MusicArtistView(
    viewModel: IvanaFinMusicViewModel,
    id: UUID,
    nowAlbumId: UUID?,
    nowId: UUID?,
    playing: Boolean,
    onOpen: (String) -> Unit,
    onScrolled: (Float) -> Unit,
) {
    val state by viewModel.artist.collectAsState()
    LaunchedEffect(id) { viewModel.loadArtist(id) }
    var popularAll by remember(id) { mutableStateOf(false) }
    var aboutOpen by remember(id) { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val playFocus = remember { FocusRequester() }
    // Back from an album opened here: select that album again (beta round 5: it went to the top, on Play)
    var openedAlbum by androidx.compose.runtime.saveable.rememberSaveable(id) { mutableStateOf<String?>(null) }
    val albumFocus = remember { FocusRequester() }
    val data = state?.takeIf { it.artist.id == id } ?: return MuSkeleton()
    LaunchedEffect(Unit) {
        delay(60)
        if (openedAlbum != null) {
            repeat(5) {
                if (albumFocus.tryRequestFocus()) return@LaunchedEffect
                delay(60)
            }
        }
        playFocus.tryRequestFocus()
    }
    LaunchedEffect(listState) {
        snapshotFlow { if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset.toFloat() else 100000f }.collect { onScrolled(it) }
    }
    // See more / Show less: the list grows or shrinks around the button - keep it selected and on
    // screen (it lost the focus and the page didn't follow, so nothing looked selected)
    val moreFocus = remember { FocusRequester() }
    var moreClicks by remember(id) { mutableIntStateOf(0) }
    LaunchedEffect(moreClicks) {
        if (moreClicks == 0) return@LaunchedEffect
        delay(30)
        val shownN = if (popularAll) data.popular.size else minOf(5, data.popular.size)
        // items: hero, acts, Popular title, the songs, then the button
        listState.scrollToItem(maxOf(0, 3 + shownN - 4))
        delay(30)
        moreFocus.tryRequestFocus()
    }
    val toTop = LocalMuToTop.current
    val toTopStart = remember { toTop }
    LaunchedEffect(toTop) { if (toTop != toTopStart) listState.scrollToItem(0) }
    val a = data.artist
    MuTint(viewModel.tintUrl(a, true))
    Box(Modifier.fillMaxSize()) {
        HeroArt(
            url = viewModel.artistArt(a),
            liked = false,
            scrollPx = { if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset.toFloat() else 100000f },
            modifier = Modifier.align(Alignment.TopEnd),
        )
        LazyColumn(state = listState, contentPadding = PaddingValues(bottom = 48.dp), modifier = Modifier.fillMaxSize()) {
            item("hero") {
                val n = data.albums.size
                val meta =
                    listOfNotNull(
                        // ("Artist" is already the small label above the name)
                        "$n ${if (n == 1) "album" else "albums"}",
                        data.songCount.takeIf { it > 0 }?.let { songsLabel(it) },
                    ).joinToString(" • ")
                HeroText(kind = "Artist", title = a.name ?: "", meta = meta, avatarUrl = viewModel.imageUrl(a.id, maxWidth = 48))
            }
            item("acts") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(start = 40.dp, top = 16.dp, bottom = 10.dp)) {
                    MuPill(glyph = Fa.PLAY, text = "Play", primary = true, onClick = { viewModel.playArtist(id, false) }, modifier = Modifier.focusRequester(playFocus))
                    MuPill(glyph = Fa.SHUFFLE, text = "Shuffle", onClick = { viewModel.playArtist(id, true) })
                    MuPill(glyph = Fa.RADIO, text = "Radio", onClick = { viewModel.startRadio(id) })
                }
            }
            // Popular: Deezer's top songs that are in the library; 5 shown, "See more" for the rest
            if (data.popular.isNotEmpty()) {
                item("popularTitle") { MuSectionTitle("Popular") }
                val shown = if (popularAll) data.popular else data.popular.take(5)
                itemsIndexed(shown, key = { _, s -> "p" + s.id }) { i, s ->
                    MuTrackRow(
                        // Down from the last song shown goes to See more / Show less (round-4 beta:
                        // the narrow button was skipped for the Albums row)
                        modifier = if (data.popular.size > 5 && i == shown.lastIndex) Modifier.focusProperties { down = moreFocus } else Modifier,
                        number = (i + 1).toString(),
                        title = s.name ?: "",
                        sub = s.data.album ?: "",
                        duration = s.data.runTimeTicks?.let { minSecTicks(it) } ?: "",
                        playing = s.id == nowId,
                        paused = !playing,
                        onLongClick = muSongMenu(s),
                        onClick = {
                            if (s.id == nowId) {
                                val p = viewModel.musicService.player
                                if (p.isPlaying) p.pause() else p.play()
                            } else {
                                viewModel.playList(data.popular, data.popular.indexOf(s), false)
                            }
                        },
                    )
                }
                if (data.popular.size > 5) {
                    item("popularMore") {
                        MuPill(
                            glyph = if (popularAll) Fa.CHEVRON_UP else Fa.CHEVRON_DOWN,
                            text = if (popularAll) "Show less" else "See more",
                            onClick = {
                                popularAll = !popularAll
                                moreClicks++
                            },
                            modifier = Modifier.padding(start = 40.dp, top = 6.dp).focusRequester(moreFocus),
                        )
                    }
                }
            }
            // Discography: Albums / EPs & Singles / Mixtapes & More (server ProviderIds.IvfType)
            val rows = data.albums.groupBy { discographyRow(it) }
            DiscographyTitles.forEachIndexed { ri, title ->
                val rowAlbums = rows[ri].orEmpty()
                if (rowAlbums.isEmpty()) return@forEachIndexed
                item("disc$ri") {
                    Column {
                        MuSectionTitle(title)
                        MuLazyRow {
                            itemsIndexed(rowAlbums, key = { _, al -> al.id }) { _, al ->
                                CoverCard(
                                    name = al.name ?: "",
                                    imageUrl = viewModel.imageUrl(al.id),
                                    sub = al.data.productionYear?.toString() ?: "",
                                    playing = al.id == nowAlbumId,
                                    onClick = {
                                        openedAlbum = al.id.toString()
                                        onOpen("album:${al.id}")
                                    },
                                    modifier = if (openedAlbum == al.id.toString()) Modifier.focusRequester(albumFocus) else Modifier,
                                )
                            }
                        }
                    }
                }
            }
            // About: the artist's photo + bio; select it to read the whole text
            a.data.overview?.takeIf { it.isNotBlank() }?.let { text ->
                item("about") {
                    Column(Modifier.padding(start = 40.dp, end = 40.dp, top = 26.dp)) {
                        Text("About", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 10.dp))
                        Surface(
                            onClick = { aboutOpen = !aboutOpen },
                            shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
                            colors = ClickableSurfaceDefaults.colors(containerColor = MuCard, focusedContainerColor = MuCard),
                            border = ClickableSurfaceDefaults.border(focusedBorder = Border(BorderStroke(2.dp, Color.White))),
                            scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
                            modifier = Modifier.width(760.dp),
                        ) {
                            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                                MuImage(
                                    model = viewModel.imageUrl(a.id, maxWidth = 400),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(170.dp).clip(RoundedCornerShape(6.dp)),
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(a.name ?: "", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 6.dp))
                                    Text(
                                        text,
                                        fontSize = 12.sp,
                                        lineHeight = 18.sp,
                                        color = Color.White.copy(alpha = .8f),
                                        maxLines = if (aboutOpen) Int.MAX_VALUE else 6,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (!aboutOpen) Text("Read more", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(top = 6.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---- Now Playing -----------------------------------------------------------------------------------

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
private fun NowPlayingView(
    viewModel: IvanaFinMusicViewModel,
    item: AudioItem,
    playing: Boolean,
    posMs: Long,
    durMs: Long,
    shuffle: Boolean,
    repeat: Int,
    onShuffle: () -> Unit,
    onPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onRepeat: () -> Unit,
    onSeek: (Long) -> Unit,
    onSeekTo: (Long) -> Unit,
    onArtist: (UUID) -> Unit,
    modifier: Modifier = Modifier,
    flyFrom: androidx.compose.ui.geometry.Rect? = null,
) {
    val scope = rememberCoroutineScope()
    val fav by viewModel.nowFav.collectAsState()
    // the cover's flight in: from [flyFrom] to its own place (measured on the first layout), ~450 ms
    var coverAt by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    val fly = remember { androidx.compose.animation.core.Animatable(if (flyFrom != null) 0f else 1f) }
    LaunchedEffect(coverAt) { if (coverAt != null) fly.animateTo(1f, tween(450, easing = androidx.compose.animation.core.FastOutSlowInEasing)) }
    val artist by viewModel.nowArtist.collectAsState()
    val nowYear by viewModel.nowYear.collectAsState()
    val scroll = rememberScrollState()
    val ppFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(50)
        ppFocus.tryRequestFocus()
    }
    val bigCover = item.albumId?.let { viewModel.imageUrl(it, maxWidth = 400) } ?: item.imageUrl
    val npPal = rememberMuPal(item.albumId?.let { viewModel.imageUrl(it, maxWidth = 96) })

    // Lyrics (on the song screen, in the space on the right - user 2026-11-13) and the screensaver (60 s without a key press)
    // (remembered while the app runs: reopening Now Playing kept turning the lyrics off - beta round 5)
    var showLyrics by remember { mutableStateOf(viewModel.lyricsOn) }
    LaunchedEffect(showLyrics) { viewModel.lyricsOn = showLyrics }
    var asleep by remember { mutableStateOf(false) }
    var lastKey by remember { mutableLongStateOf(System.currentTimeMillis()) }
    // keys only reach the wake handler below while something inside Now Playing holds focus; if focus was lost
    // (e.g. a removed Up next row) the screensaver could only be left with Back (beta round 6, f8)
    var focusInside by remember { mutableStateOf(false) }
    LaunchedEffect(lastKey, showLyrics) {
        delay(60_000)
        asleep = true
        if (!focusInside) runCatching { ppFocus.requestFocus() }
    }
    val sleepA by androidx.compose.animation.core.animateFloatAsState(if (asleep) 1f else 0f, tween(900), label = "sleep")

    // Hold Left/Right on the progress bar: skips faster the longer it's held; the song moves once you let go
    var scrubTo by remember { mutableStateOf<Long?>(null) }

    Box(
        modifier
            .fillMaxSize()
            .onFocusChanged { focusInside = it.hasFocus }
            .onPreviewKeyEvent {
                lastKey = System.currentTimeMillis()
                if (asleep) {
                    // the first key only wakes the screen
                    if (it.type == KeyEventType.KeyUp) asleep = false
                    true
                } else {
                    false
                }
            },
    ) {
        NpMovingBackground(item.albumId?.let { viewModel.imageUrl(it, maxWidth = 320) } ?: item.imageUrl, npPal)

        run {
            Column(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = 1f - sleepA }
                    .verticalScroll(scroll)
                    .padding(start = 60.dp, end = 60.dp, bottom = 40.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 40.dp).height(32.dp)) {
                    Box(Modifier.size(28.dp).clip(CircleShape).background(Color.White.copy(alpha = .85f)), contentAlignment = Alignment.Center) {
                        Text(Fa.DISC, fontFamily = FontAwesome, fontSize = 14.sp, color = Color(0xFF555555))
                    }
                    Column(Modifier.padding(start = 10.dp)) {
                        val from by viewModel.playFrom.collectAsState()
                        val pf = from?.takeIf { item.id in it.ids }
                        Text("PLAYING FROM " + (pf?.kind ?: "ALBUM"), fontSize = 8.sp, letterSpacing = 1.sp, color = Color.White.copy(alpha = .75f))
                        Text(pf?.name ?: item.albumTitle ?: item.title ?: "", fontSize = MuType.cardTitle, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Spacer(Modifier.height(36.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.fillMaxWidth(if (showLyrics) .57f else 1f)) {
                    MuImage(
                        model = bigCover,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier =
                            Modifier
                                .size(240.dp)
                                .onGloballyPositioned { if (coverAt == null) coverAt = it.boundsInWindow() }
                                .graphicsLayer {
                                    shadowElevation = 16.dp.toPx()
                                    shape = RoundedCornerShape(6.dp)
                                    val from = flyFrom
                                    val to = coverAt
                                    if (from != null && fly.value < 1f) {
                                        if (to == null) {
                                            alpha = 0f // (not measured yet: hidden for that first frame)
                                        } else {
                                            val p = fly.value
                                            transformOrigin = TransformOrigin(0f, 0f)
                                            scaleX = from.width / to.width + (1f - from.width / to.width) * p
                                            scaleY = from.height / to.height + (1f - from.height / to.height) * p
                                            translationX = (from.left - to.left) * (1f - p)
                                            translationY = (from.top - to.top) * (1f - p)
                                        }
                                    }
                                }.clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF333333)),
                    )
                    Column {
                        Text(item.title ?: "", fontSize = MuType.heroTitle, lineHeight = 36.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        // the artist's name opens the artist's page (like the About the artist card)
                        Surface(
                            onClick = { artist?.id?.let(onArtist) },
                            shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(4.dp)),
                            colors = ClickableSurfaceDefaults.colors(containerColor = Color.Transparent, focusedContainerColor = Color.Transparent),
                            border = ClickableSurfaceDefaults.border(focusedBorder = Border(BorderStroke(2.dp, Color.White))),
                            scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
                            modifier = Modifier.padding(top = 4.dp).offset(x = (-4).dp),
                        ) {
                            Text(item.artistNames ?: "", fontSize = 12.sp, color = Color.White.copy(alpha = .85f), modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                        }
                    }
                }
                // progress: press Left/Right to skip 10 s; hold to skip faster (a time bubble shows where)
                val barInteraction = remember { MutableInteractionSource() }
                val barFocused by barInteraction.collectIsFocusedAsState()
                LaunchedEffect(barFocused) { if (!barFocused) scrubTo = null }
                // the time bubble stays a moment after the last press, so you can read where you landed
                // (beta round 5: it vanished the instant the key was let go)
                var bubbleTick by remember { mutableIntStateOf(0) }
                var bubbleOn by remember { mutableStateOf(false) }
                LaunchedEffect(bubbleTick) {
                    if (bubbleTick == 0) return@LaunchedEffect
                    delay(1200)
                    if (scrubTo == null) bubbleOn = false
                }
                BoxWithConstraints(
                    contentAlignment = Alignment.CenterStart,
                    modifier =
                        Modifier
                            .padding(top = 20.dp)
                            .fillMaxWidth()
                            .height(14.dp)
                            .onPreviewKeyEvent {
                                val dir =
                                    when (it.key) {
                                        Key.DirectionLeft -> -1
                                        Key.DirectionRight -> 1
                                        else -> return@onPreviewKeyEvent false
                                    }
                                if (it.type == KeyEventType.KeyDown) {
                                    val n = it.nativeKeyEvent.repeatCount
                                    // first press 10 s, then faster the longer it's held
                                    val step =
                                        when {
                                            n == 0 -> 10_000L
                                            n < 10 -> 5_000L
                                            n < 25 -> 10_000L
                                            else -> 20_000L
                                        }
                                    val from = scrubTo ?: posMs
                                    scrubTo = (from + dir * step).coerceIn(0L, max(0L, durMs - 500))
                                    bubbleOn = true
                                } else if (it.type == KeyEventType.KeyUp) {
                                    scrubTo?.let(onSeekTo)
                                    scrubTo = null
                                    bubbleTick++
                                }
                                true
                            }.focusable(interactionSource = barInteraction),
                ) {
                    val shown = scrubTo ?: posMs
                    val f = if (durMs > 0) (shown.toFloat() / durMs).coerceIn(0f, 1f) else 0f
                    Box(Modifier.fillMaxWidth().height(if (barFocused) 5.dp else 2.5.dp).clip(CircleShape).background(Color.White.copy(alpha = .3f))) {
                        Box(Modifier.fillMaxHeight().fillMaxWidth(f).background(if (barFocused) MuGreen else Color.White))
                    }
                    if (barFocused) Box(Modifier.offset(x = maxWidth * f - 6.dp).size(12.dp).clip(CircleShape).background(Color.White))
                    if (scrubTo != null || (bubbleOn && barFocused)) {
                        Text(
                            clock(shown),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier =
                                Modifier
                                    .offset(x = (maxWidth * f - 22.dp).coerceIn(0.dp, maxWidth - 44.dp), y = (-22).dp)
                                    .width(44.dp)
                                    .background(Color.White, RoundedCornerShape(4.dp))
                                    .padding(vertical = 2.dp),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 2.dp)) {
                    Text(clock(scrubTo ?: posMs), fontSize = 10.sp, color = Color.White.copy(alpha = .85f))
                    Spacer(Modifier.weight(1f))
                    Text(if (durMs > 0) clock(durMs) else "-:--", fontSize = 10.sp, color = Color.White.copy(alpha = .85f))
                }
                Box(Modifier.fillMaxWidth().padding(top = 6.dp).height(53.dp).onFocusChanged { if (it.hasFocus) scope.launch { scroll.animateScrollTo(0) } }) {
                    NpButton(Fa.HEART, active = fav, onClick = { viewModel.setFavorite(item.id, !fav) }, modifier = Modifier.align(Alignment.CenterStart))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(22.dp),
                        modifier =
                            Modifier
                                .align(Alignment.Center)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF282828).copy(alpha = .72f))
                                .padding(horizontal = 26.dp)
                                // (round-7 beta: Up from Up next landed on Shuffle - the controls are entered at Play/Pause)
                                .focusGroup()
                                .focusProperties { enter = { if (it == androidx.compose.ui.focus.FocusDirection.Up) ppFocus else FocusRequester.Default } },
                    ) {
                        NpButton(Fa.SHUFFLE, active = shuffle, dot = true, onClick = onShuffle)
                        NpButton(Fa.PREV, onClick = onPrev)
                        NpButton(if (playing) Fa.PAUSE else Fa.PLAY, big = true, onClick = onPlayPause, modifier = Modifier.focusRequester(ppFocus))
                        NpButton(Fa.NEXT, onClick = onNext)
                        NpButton(Fa.REPEAT, active = repeat != Player.REPEAT_MODE_OFF, dot = true, badge = if (repeat == Player.REPEAT_MODE_ONE) "1" else null, onClick = onRepeat)
                    }
                    // (dot = on, like web: the accent follows the cover and can be nearly white - round-9 beta)
                    NpButton(Fa.LYRICS, active = showLyrics, dot = true, onClick = { showLyrics = !showLyrics }, modifier = Modifier.align(Alignment.CenterEnd))
                }
                // Up Next: the coming songs (OK plays one, hold OK to move or remove it)
                NpUpNext(viewModel, scroll)
                // About the artist
                Text("About the artist", fontSize = MuType.rowTitle, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(top = 34.dp, bottom = 10.dp))
                val a = artist
                Surface(
                    onClick = { a?.id?.let(onArtist) },
                    shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
                    colors = ClickableSurfaceDefaults.colors(containerColor = Color(0xFF333333), focusedContainerColor = Color(0xFF333333)),
                    border = ClickableSurfaceDefaults.border(focusedBorder = Border(BorderStroke(3.dp, Color.White))),
                    scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
                    modifier =
                        Modifier
                            .width(410.dp)
                            .height(250.dp)
                            .onFocusChanged { if (it.isFocused) scope.launch { scroll.animateScrollTo(scroll.maxValue) } },
                ) {
                    Box(Modifier.fillMaxSize()) {
                        if (a != null) {
                            MuImage(
                                // the artist as they looked when this album came out, else their main photo
                                model = viewModel.eraArt(a, nowYear) ?: viewModel.imageUrl(a.id, maxWidth = 900),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                alignment = androidx.compose.ui.BiasAlignment(0f, -.6f),
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(.35f to Color.Transparent, 1f to Color.Black.copy(alpha = .85f))))
                        Column(Modifier.align(Alignment.BottomStart).padding(start = 18.dp, end = 18.dp, bottom = 14.dp)) {
                            Text(a?.name ?: item.artistNames ?: "", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            a?.data?.overview?.let {
                                Text(it, fontSize = MuType.cardTitle, lineHeight = 15.sp, color = Color.White.copy(alpha = .85f), maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                }
            }
        }

        // the lyrics, in the space on the right of the song; they move up with the page when it scrolls
        // down to Up next (beta round 5: hiding them there left the Lyrics button on with no lyrics)
        if (showLyrics) {
            NpLyricsPanel(
                viewModel,
                item,
                posMs,
                durMs,
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 108.dp, end = 60.dp)
                        .fillMaxWidth(.36f)
                        .height(240.dp)
                        .graphicsLayer {
                            alpha = 1f - sleepA
                            translationY = -scroll.value.toFloat()
                        },
            )
        }
        // the screensaver: the controls fade away, the cover, title and time drift slowly round the screen
        if (sleepA > 0f) NpScreensaver(bigCover, item, posMs, durMs, Modifier.graphicsLayer { alpha = sleepA })
    }
}

/**
 * Now Playing background (Apple Music style, user 2026-11-13: colour blur only): a small (320 px) copy of the
 * cover stretched over the screen (it blurs by itself - the Fire TV Stick has no blur filter) that
 * slowly turns and drifts, with three soft colour blobs from the cover's colours moving under it.
 */
@Composable
private fun NpMovingBackground(
    tinyCover: String?,
    pal: MuPal?,
) {
    val t = rememberInfiniteTransition(label = "npbg")
    val p by t.animateFloat(0f, 1f, infiniteRepeatable(tween(48_000, easing = LinearEasing)), label = "npbgp")
    val edge by animateColorAsState(pal?.edge?.takeIf { it != Color.Black } ?: Color(0xFF1A1A1A), tween(900), label = "npe")
    val acc by animateColorAsState(pal?.acc ?: MuPink, tween(900), label = "npa")
    val wash by animateColorAsState(pal?.wash?.copy(alpha = 1f) ?: Color(0xFF3C3C3C), tween(900), label = "npw")
    // Drawn at HALF the screen size into its own layer, then stretched up 2x: ~4x less drawing. Full
    // size it was ~8 screens of pixels every frame - 53 ms frames (~19 fps) on the Fire TV Stick 4K Max
    // (2026-11-18 measurement). The cover is a 320 px copy (was 64 px: too blurry, user 2026-11-18).
    BoxWithConstraints(Modifier.fillMaxSize()) {
    Box(
        Modifier
            .align(Alignment.TopStart)
            .size(maxWidth / NP_BG_SCALE, maxHeight / NP_BG_SCALE)
            .graphicsLayer {
                scaleX = NP_BG_SCALE.toFloat()
                scaleY = NP_BG_SCALE.toFloat()
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0f)
                compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen
            }.drawBehind { drawRect(edge) },
    ) {
        Crossfade(targetState = tinyCover, animationSpec = tween(900), label = "npTiny") { u ->
            if (u != null) {
                AsyncImage(
                    model = u,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier =
                        Modifier.fillMaxSize().graphicsLayer {
                            val a = p * 2f * PI.toFloat()
                            val s = 1.45f + .1f * sin(a)
                            scaleX = s
                            scaleY = s
                            rotationZ = 8f * sin(a)
                            translationX = size.width * .05f * cos(a)
                            translationY = size.height * .05f * sin(2 * a)
                            alpha = .8f
                        },
                )
            }
        }
        Box(
            Modifier.fillMaxSize().drawBehind {
                val cols = listOf(acc, wash, edge)
                cols.forEachIndexed { i, c ->
                    val a = (p + i / 3f) * 2f * PI.toFloat()
                    val center = Offset(size.width * (.5f + .34f * cos(a * (1 + i))), size.height * (.5f + .3f * sin(a * (2 - i * .5f))))
                    val r = size.width * .42f
                    drawCircle(Brush.radialGradient(listOf(c.copy(alpha = .38f), Color.Transparent), center, r), r, center)
                }
                // darker at the bottom-left, where the text sits
                drawRect(Brush.verticalGradient(0f to Color.Black.copy(alpha = .2f), 1f to Color.Black.copy(alpha = .55f)))
            },
        )
    }
    }
}

/** IvanaFin: Now Playing background drawn at 1/NP_BG_SCALE size and stretched up (see NpMovingBackground). */
private const val NP_BG_SCALE = 2 // 4 looked too blurry (user 2026-11-18)

/** Screensaver: big cover, title, artist and time, drifting so nothing stays in one place */
@Composable
private fun NpScreensaver(
    cover: String?,
    item: AudioItem,
    posMs: Long,
    durMs: Long,
    modifier: Modifier = Modifier,
) {
    val t = rememberInfiniteTransition(label = "ss")
    val p by t.animateFloat(0f, 1f, infiniteRepeatable(tween(120_000, easing = LinearEasing)), label = "ssp")
    BoxWithConstraints(modifier.fillMaxSize()) {
        val a = p * 2f * PI.toFloat()
        val x = (maxWidth - 420.dp) * (.5f + .42f * sin(a))
        val y = (maxHeight - 200.dp) * (.5f + .42f * sin(2 * a + 1f))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.offset(x = x, y = y).width(420.dp)) {
            MuImage(
                model = cover,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(150.dp).graphicsLayer { shadowElevation = 16.dp.toPx(); shape = RoundedCornerShape(6.dp) }.clip(RoundedCornerShape(6.dp)),
            )
            Column(Modifier.padding(start = 18.dp)) {
                Text(item.title ?: "", fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(item.artistNames ?: "", fontSize = 12.sp, color = Color.White.copy(alpha = .8f), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
                val f = if (durMs > 0) (posMs.toFloat() / durMs).coerceIn(0f, 1f) else 0f
                Box(Modifier.padding(top = 12.dp).fillMaxWidth().height(2.5.dp).clip(CircleShape).background(Color.White.copy(alpha = .3f))) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(f).background(Color.White))
                }
                Text("${clock(posMs)} / ${if (durMs > 0) clock(durMs) else "-:--"}", fontSize = 10.sp, color = Color.White.copy(alpha = .8f), modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

/** Up Next on Now Playing: the next songs in play order. OK plays one; hold OK for Move up / down / Remove. */
@Composable
private fun NpUpNext(
    viewModel: IvanaFinMusicViewModel,
    scroll: androidx.compose.foundation.ScrollState,
) {
    val player = viewModel.musicService.player
    val state by viewModel.musicService.state.collectAsState()
    // the queue in play order (follows shuffle), after the song that's playing
    var next by remember { mutableStateOf<List<Pair<Int, AudioItem>>>(emptyList()) }
    LaunchedEffect(state.queueVersion, state.queueSize, state.currentIndex, player.shuffleModeEnabled) {
        val tl = player.currentTimeline
        val out = ArrayList<Pair<Int, AudioItem>>()
        if (!tl.isEmpty) {
            var i = tl.getNextWindowIndex(player.currentMediaItemIndex, Player.REPEAT_MODE_OFF, player.shuffleModeEnabled)
            while (i != androidx.media3.common.C.INDEX_UNSET && out.size < 20) {
                (player.getMediaItemAt(i).localConfiguration?.tag as? AudioItem)?.let { out.add(i to it) }
                i = tl.getNextWindowIndex(i, Player.REPEAT_MODE_OFF, player.shuffleModeEnabled)
            }
        }
        next = out
    }
    if (next.isEmpty()) return
    var menuFor by remember { mutableStateOf<UUID?>(null) }
    // the row whose menu is open: Back closes only the menu and goes back to its row (beta round 5:
    // Back left Now Playing); the menu scrolls fully into view when it opens (it opened half off screen)
    val menuRow = remember { FocusRequester() }
    val menuView = remember { BringIntoViewRequester() }
    BackHandler(enabled = menuFor != null) {
        menuFor = null
        menuRow.tryRequestFocus()
    }
    // round 11 (f7): the open menu's first button takes the selection (it stayed on the row with no
    // way into the buttons - Down dropped focus altogether)
    val menuPills = remember { FocusRequester() }
    LaunchedEffect(menuFor) {
        if (menuFor != null) {
            delay(30)
            menuView.bringIntoView()
            repeat(5) {
                if (runCatching { menuPills.requestFocus(androidx.compose.ui.focus.FocusDirection.Enter) }.getOrDefault(false)) return@LaunchedEffect
                delay(50)
            }
        }
    }
    Text("Up next", fontSize = MuType.rowTitle, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(top = 30.dp, bottom = 6.dp))
    // (rows pulled left so the song names line up with the page text)
    // (round 8: full width, times at the right like the album lists - they sat mid-screen)
    Column(Modifier.offset(x = (-84).dp).fillMaxWidth()) {
        next.forEach { (index, song) ->
            key(song.id, index) {
              // focus leaving the row and its menu closes the menu; Left/Right on a row stay put
              // (Right jumped up to Repeat and left the menu open - beta round 6, f8)
              // (focusGroup: hasFocus must cover the menu buttons too, else moving onto them closed the menu)
              Column(Modifier.onFocusChanged { if (!it.hasFocus && menuFor == song.id) menuFor = null }.focusGroup()) {
                MuTrackRow(
                    number = "",
                    title = song.title ?: "",
                    sub = song.artistNames ?: "",
                    duration = song.runtime?.let { minSecTicks(it.inWholeMilliseconds * 10_000) } ?: "",
                    playing = false,
                    paused = false,
                    onClick = {
                        menuFor = null
                        viewModel.queuePlay(index)
                    },
                    onLongClick = { menuFor = if (menuFor == song.id) null else song.id },
                    modifier =
                        (if (menuFor == song.id) Modifier.focusRequester(menuRow) else Modifier)
                            .focusProperties {
                                left = FocusRequester.Cancel
                                right = FocusRequester.Cancel
                            },
                )
                if (menuFor == song.id) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier =
                            Modifier
                                .bringIntoViewRequester(menuView)
                                .padding(start = 84.dp, top = 2.dp, bottom = 8.dp)
                                .focusRequester(menuPills)
                                .focusGroup(),
                    ) {
                        val first = next.first().first == index
                        val last = next.last().first == index
                        if (!first && !player.shuffleModeEnabled) MuPill(Fa.CHEVRON_UP, text = "Move up", onClick = { viewModel.queueMove(index, next[next.indexOfFirst { it.first == index } - 1].first) })
                        if (!last && !player.shuffleModeEnabled) MuPill(Fa.CHEVRON_DOWN, text = "Move down", onClick = { viewModel.queueMove(index, next[next.indexOfFirst { it.first == index } + 1].first) })
                        MuPill(Fa.REMOVE, text = "Remove", onClick = {
                            menuFor = null
                            viewModel.queueRemove(index)
                        })
                    }
                }
              }
            }
        }
    }
}

@Composable
private fun NpButton(
    glyph: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    big: Boolean = false,
    active: Boolean = false,
    dot: Boolean = false,
    badge: String? = null,
) {
    val heart = glyph == Fa.HEART
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = ClickableSurfaceDefaults.shape(CircleShape),
        colors =
            ClickableSurfaceDefaults.colors(
                containerColor = if (big) Color.White else Color.Transparent,
                focusedContainerColor = if (big) Color.White else Color.White.copy(alpha = .2f),
            ),
        border = ClickableSurfaceDefaults.border(focusedBorder = Border(BorderStroke(3.dp, Color.White.copy(alpha = if (big) .45f else 0f)))),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
        modifier = modifier.size(34.dp),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            // the heart: an outline when off, filled when on (it was always filled)
            if (heart) {
                androidx.tv.material3.Icon(
                    if (active) androidx.compose.material.icons.Icons.Filled.Favorite else androidx.compose.material.icons.Icons.Filled.FavoriteBorder,
                    contentDescription = null,
                    tint = if (active) MuGreen else if (focused) Color.White else Color.White.copy(alpha = .85f),
                    modifier = Modifier.size(18.dp),
                )
            } else Text(
                glyph,
                fontFamily = FontAwesome,
                fontSize = if (big) 14.sp else 15.sp,
                color =
                    when {
                        big -> Color.Black
                        active -> MuGreen
                        focused -> Color.White
                        else -> Color.White.copy(alpha = .85f)
                    },
                modifier = if (glyph == Fa.PLAY) Modifier.padding(start = 2.dp) else Modifier,
            )
            if (dot && active) Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 1.dp).size(4.dp).clip(CircleShape).background(MuGreen))
            if (badge != null) Text(badge, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = MuGreen, modifier = Modifier.align(Alignment.TopEnd).padding(end = 4.dp))
        }
    }
}

private fun clock(ms: Long): String {
    val s = (ms / 1000.0).roundToInt()
    return "${s / 60}:${(s % 60).toString().padStart(2, '0')}"
}

private suspend fun coverBitmap(
    context: Context,
    url: String,
): Bitmap? =
    withContext(Dispatchers.IO) {
        try {
            val req =
                ImageRequest
                    .Builder(context)
                    .data(url)
                    .size(48)
                    .allowHardware(false)
                    .build()
            (SingletonImageLoader.get(context).execute(req) as? SuccessResult)?.image?.toBitmap()
        } catch (_: Exception) {
            null
        }
    }

/** The now-playing pill's tint: the cover's colour, dark and calm (same recipe as the web page). */
private fun coverTint(bmp: Bitmap): Color {
    val small = Bitmap.createScaledBitmap(bmp, 24, 24, true)
    var r = 0.0
    var g = 0.0
    var b = 0.0
    var w = 0.0
    for (y in 0 until 24) {
        for (x in 0 until 24) {
            val p = small.getPixel(x, y)
            val pr = (p shr 16) and 0xFF
            val pg = (p shr 8) and 0xFF
            val pb = p and 0xFF
            val k = 1.0 + (max(pr, max(pg, pb)) - min(pr, min(pg, pb))) / 32.0
            r += pr * k
            g += pg * k
            b += pb * k
            w += k
        }
    }
    val rf = (r / w / 255).toFloat()
    val gf = (g / w / 255).toFloat()
    val bf = (b / w / 255).toFloat()
    val mx = max(rf, max(gf, bf))
    val mn = min(rf, min(gf, bf))
    val l = (mx + mn) / 2
    val d = mx - mn
    var h = 0f
    var s = 0f
    if (d > 0f) {
        s = d / (1 - abs(2 * l - 1))
        h =
            when (mx) {
                rf -> ((gf - bf) / d) % 6
                gf -> (bf - rf) / d + 2
                else -> (rf - gf) / d + 4
            } * 60
        if (h < 0) h += 360
    }
    return Color.hsl(h.roundToInt().toFloat() % 360, min(s, .4f).coerceIn(0f, 1f), max(.14f, min(l, .22f)))
}

// ---- Search: Browse all ----------------------------------------------------------------------------

@Composable
private fun BrowseTiles(
    viewModel: IvanaFinMusicViewModel,
    data: MusicHomeData,
    onOpen: (String) -> Unit,
    firstFocus: FocusRequester,
    restoreKey: String? = null,
    restoreFocus: FocusRequester? = null,
) {
    val lists = remember(data) { browseLists(data) }
    // each tile shows a different cover (the newest one not shown yet)
    val covers =
        remember(lists) {
            val used = HashSet<UUID>()
            lists.map { b ->
                when {
                    b.liked -> null
                    b.artists != null -> b.artists.firstOrNull()?.let { viewModel.imageUrl(it.id, maxWidth = 160) }
                    else -> {
                        val by = b.items.sortedByDescending { it.data.productionYear ?: 0 }
                        val a = by.firstOrNull { it.id !in used } ?: by.firstOrNull()
                        a?.let {
                            used.add(it.id)
                            viewModel.imageUrl(it.id, maxWidth = 160)
                        }
                    }
                }
            }
        }
    Column(Modifier.padding(start = 40.dp, end = 40.dp, top = 18.dp)) {
        Text("Browse all", fontSize = MuType.rowTitle, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 10.dp))
        lists.indices.chunked(5).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(bottom = 14.dp)) {
                row.forEach { i ->
                    val b = lists[i]
                    val tile = huePal(b.hue).tile!!
                    Surface(
                        onClick = { onOpen("browse:${b.key}") },
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
                        colors = ClickableSurfaceDefaults.colors(containerColor = tile, focusedContainerColor = lighter(tile)),
                        border = ClickableSurfaceDefaults.border(focusedBorder = Border(BorderStroke(3.dp, Color.White))),
                        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
                        modifier =
                            Modifier
                                .weight(1f)
                                .height(96.dp)
                                .then(if (i == 0) Modifier.focusRequester(firstFocus) else Modifier)
                                .then(if (restoreFocus != null && "browse:${b.key}" == restoreKey) Modifier.focusRequester(restoreFocus) else Modifier),
                    ) {
                        Box(Modifier.fillMaxSize()) {
                            Text(
                                b.name,
                                fontSize = 16.sp,
                                lineHeight = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(12.dp).fillMaxWidth(.7f),
                            )
                            // the tilted cover, bottom right
                            val shape = if (b.artists != null) CircleShape else RoundedCornerShape(4.dp)
                            Box(
                                Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 12.dp, y = 6.dp)
                                    .size(66.dp)
                                    .graphicsLayer { rotationZ = 25f }
                                    .clip(shape)
                                    .background(if (b.liked) LikedBrush else Brush.linearGradient(listOf(Color(0xFF333333), Color(0xFF333333)))),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (b.liked) {
                                    Text(Fa.HEART, fontFamily = FontAwesome, fontSize = 26.sp, color = Color.White, modifier = Modifier.graphicsLayer { rotationZ = -25f })
                                } else {
                                    MuImage(model = covers[i], contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                }
                            }
                        }
                    }
                }
                repeat(5 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** A Browse all tile's page: its albums (newest first) or the artists, in the tile's colour */
@Composable
private fun MusicBrowseView(
    viewModel: IvanaFinMusicViewModel,
    key: String,
    nowAlbumId: UUID?,
    onOpen: (String) -> Unit,
    onScrolled: (Float) -> Unit,
) {
    val home by viewModel.home.collectAsState()
    val data = home ?: return MuSkeleton()
    val b = remember(data, key) { browseLists(data).firstOrNull { it.key == key } } ?: return
    MuTintPal(remember(b.hue) { huePal(b.hue) })
    val gridState = rememberLazyGridState()
    val first = remember { FocusRequester() }
    // the card last opened gets focus back on Back (it always went to the first card - beta round 6, f8 / f12)
    // (kept in the view model: this view's own remembered state does not survive the album page opening)
    val openedId = viewModel.browseOpened[key]
    val list0 = b.artists ?: b.items.sortedByDescending { it.data.productionYear ?: 0 }
    LaunchedEffect(Unit) {
        val at = openedId?.let { id -> list0.indexOfFirst { it.id.toString() == id } } ?: -1
        if (at >= 0) runCatching { gridState.scrollToItem(at + 1) } // (+1: the heading item)
        delay(80)
        repeat(20) {
            if (runCatching { first.requestFocus(androidx.compose.ui.focus.FocusDirection.Enter) }.getOrDefault(false)) return@LaunchedEffect
            delay(50)
        }
    }
    LaunchedEffect(gridState) {
        snapshotFlow { if (gridState.firstVisibleItemIndex == 0) gridState.firstVisibleItemScrollOffset.toFloat() else 100000f }.collect { onScrolled(it) }
    }
    val toTop = LocalMuToTop.current
    val toTopStart = remember { toTop }
    LaunchedEffect(toTop) { if (toTop != toTopStart) gridState.scrollToItem(0) }
    val list = b.artists ?: b.items.sortedByDescending { it.data.productionYear ?: 0 }
    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(7),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(start = 40.dp, end = 40.dp, bottom = 48.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "head", span = { GridItemSpan(maxLineSpan) }) {
            Column(Modifier.padding(top = 110.dp, bottom = 4.dp)) {
                Text(if (b.artists != null) "Artists" else "Collection", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = .75f))
                Text(b.name, fontSize = MuType.heroTitle, lineHeight = 36.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Text("${list.size} ${if (b.artists != null) (if (list.size == 1) "artist" else "artists") else (if (list.size == 1) "album" else "albums")}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = .75f))
            }
        }
        itemsIndexed(list, key = { _, a -> a.id }) { i, a ->
            val mod = if (if (openedId == null) i == 0 else openedId == a.id.toString()) Modifier.focusRequester(first) else Modifier
            if (b.artists != null) {
                CoverCard(name = a.name ?: "", imageUrl = viewModel.imageUrl(a.id), round = true, sub = "Artist", width = null, panel = true, onClick = { viewModel.browseOpened[key] = a.id.toString(); onOpen("artist:${a.id}") }, modifier = mod)
            } else {
                CoverCard(
                    name = a.name ?: "",
                    imageUrl = viewModel.imageUrl(a.id),
                    sub = listOfNotNull(a.data.productionYear?.toString(), a.data.albumArtist ?: "Album").joinToString(" • "),
                    playing = a.id == nowAlbumId,
                    width = null,
                    panel = true,
                    onClick = { viewModel.browseOpened[key] = a.id.toString(); onOpen("album:${a.id}") },
                    modifier = mod,
                )
            }
        }
    }
}
/** Spotify-style loudness: songs are brought to about -14 LUFS (Jellyfin measures to -18 LUFS). */
private const val LEVEL_TARGET_DB = 4f

/**
 * Volume levelling (plan part 3): sets the player volume from the song's measured loudness. Songs
 * next to a song from the same album use the album's average, so a live album or a mixtape that runs
 * straight on doesn't jump in volume between tracks; a shuffled or mixed queue uses each song's own.
 * The player can only turn down, so quiet songs stay as they are.
 */
internal fun levelVolume(player: Player) {
    val i = player.currentMediaItemIndex
    if (i < 0 || i >= player.mediaItemCount) return
    fun at(k: Int) = player.getMediaItemAt(k).localConfiguration?.tag as? AudioItem
    val cur = at(i) ?: return
    val albumRun =
        cur.albumId != null &&
            (
                (i > 0 && at(i - 1)?.albumId == cur.albumId) ||
                    (i + 1 < player.mediaItemCount && at(i + 1)?.albumId == cur.albumId)
            ) &&
            !player.shuffleModeEnabled
    val gain =
        if (albumRun) {
            (0 until player.mediaItemCount).mapNotNull { k -> at(k)?.takeIf { it.albumId == cur.albumId }?.normalizationGain }.takeIf { it.isNotEmpty() }?.average()?.toFloat()
        } else {
            cur.normalizationGain
        } ?: -8f // not measured: a typical modern song
    player.volume = min(1f, 10f.pow((gain + LEVEL_TARGET_DB) / 20f))
}

/** Hold OK on a song: the Music song menu (IvanaFinMusicLibrary shows it) */
internal val LocalMuSongMenu = androidx.compose.runtime.compositionLocalOf<((BaseItem) -> Unit)?> { null }

@Composable
private fun muSongMenu(song: BaseItem): () -> Unit {
    val open = LocalMuSongMenu.current
    return { open?.invoke(song) }
}

/** The song menu: Play next, Add to queue, Add to playlist, Start radio (Back closes it) */
@Composable
private fun MuSongMenuDialog(
    song: BaseItem,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onRadio: () -> Unit,
    onGoAlbum: (() -> Unit)?,
    onGoArtist: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    val first = remember { FocusRequester() }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier =
                Modifier
                    .width(300.dp)
                    .background(Color(0xFF242424), RoundedCornerShape(12.dp))
                    .padding(22.dp),
        ) {
            Text(song.name ?: "", fontSize = MuType.rowTitle, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(song.data.artists?.joinToString(", ") ?: song.data.albumArtist ?: "", fontSize = 11.sp, color = Color.White.copy(alpha = .65f), maxLines = 1, modifier = Modifier.padding(bottom = 6.dp))
            MuPill(Fa.NEXT, text = "Play next", onClick = onPlayNext, modifier = Modifier.fillMaxWidth().focusRequester(first))
            MuPill(Fa.MUSIC, text = "Add to queue", onClick = onAddToQueue, modifier = Modifier.fillMaxWidth())
            MuPill(Fa.PLUS, text = "Add to playlist", onClick = onAddToPlaylist, modifier = Modifier.fillMaxWidth())
            MuPill(Fa.RADIO, text = "Start radio", onClick = onRadio, modifier = Modifier.fillMaxWidth())
            if (onGoAlbum != null) MuPill(Fa.DISC, text = "Go to album", onClick = onGoAlbum, modifier = Modifier.fillMaxWidth())
            if (onGoArtist != null) MuPill(Fa.USER, text = "Go to artist", onClick = onGoArtist, modifier = Modifier.fillMaxWidth())
        }
    }
    LaunchedEffect(Unit) {
        delay(80)
        first.tryRequestFocus()
    }
}

/** A playlist: like Liked Songs (Play / Shuffle, the songs), plus Delete (press twice). */
@Composable
private fun MusicPlaylistView(
    viewModel: IvanaFinMusicViewModel,
    id: UUID,
    nowId: UUID?,
    playing: Boolean,
    onScrolled: (Float) -> Unit,
    onDeleted: () -> Unit,
) {
    val got by viewModel.playlist.collectAsState()
    LaunchedEffect(id) { viewModel.loadPlaylist(id) }
    MuTint(viewModel.imageUrl(id, maxWidth = 96))
    val (pl, list) = got?.takeIf { it.first.id == id } ?: return MuSkeleton(songs = true)
    val listState = rememberLazyListState()
    val playFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(60)
        playFocus.tryRequestFocus()
    }
    LaunchedEffect(listState) {
        snapshotFlow { if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset.toFloat() else 100000f }.collect { onScrolled(it) }
    }
    val toTop = LocalMuToTop.current
    val toTopStart = remember { toTop }
    LaunchedEffect(toTop) { if (toTop != toTopStart) listState.scrollToItem(0) }
    val listPlaying = list.any { it.id == nowId }
    var confirmDelete by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        HeroArt(
            url = viewModel.imageUrl(id, maxWidth = 2000),
            liked = false,
            square = true,
            scrollPx = { if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset.toFloat() else 100000f },
            modifier = Modifier.align(Alignment.TopEnd),
        )
        LazyColumn(state = listState, contentPadding = PaddingValues(bottom = 48.dp), modifier = Modifier.fillMaxSize()) {
            item("hero") { HeroText(kind = "Playlist", title = pl.name ?: "", meta = "Playlist • " + songsLabel(list.size)) }
            item("acts") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(start = 40.dp, top = 16.dp, bottom = 10.dp)) {
                    val pause = listPlaying && playing
                    MuPill(
                        glyph = if (pause) Fa.PAUSE else Fa.PLAY,
                        text = if (pause) "Pause" else "Play",
                        primary = true,
                        onClick = {
                            if (listPlaying) {
                                val p = viewModel.musicService.player
                                if (p.isPlaying) p.pause() else p.play()
                            } else {
                                viewModel.playList(list, 0, false, "PLAYLIST" to (pl.name ?: ""))
                            }
                        },
                        modifier = Modifier.focusRequester(playFocus),
                    )
                    MuPill(glyph = Fa.SHUFFLE, text = "Shuffle", onClick = { viewModel.playList(list, 0, true, "PLAYLIST" to (pl.name ?: "")) })
                    MuPill(
                        glyph = Fa.REMOVE,
                        text = if (confirmDelete) "Press again to delete" else "Delete",
                        onClick = {
                            if (confirmDelete) {
                                viewModel.deletePlaylist(id)
                                onDeleted()
                            } else {
                                confirmDelete = true
                            }
                        },
                        modifier = Modifier.onFocusChanged { if (!it.isFocused) confirmDelete = false },
                    )
                }
            }
            if (list.isEmpty()) {
                item("empty") {
                    Text(
                        "No songs yet. Hold OK on a song and choose Add to playlist.",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = .6f),
                        modifier = Modifier.padding(horizontal = 40.dp, vertical = 20.dp),
                    )
                }
            }
            itemsIndexed(list, key = { i, s -> "$i:${s.id}" }) { i, s ->
                MuTrackRow(
                    number = (i + 1).toString(),
                    title = s.name ?: "",
                    sub = listOfNotNull(s.data.artists?.joinToString(", ")?.takeIf { it.isNotBlank() } ?: s.data.albumArtist, s.data.album).joinToString(" • "),
                    duration = s.data.runTimeTicks?.let { minSecTicks(it) } ?: "",
                    playing = s.id == nowId,
                    paused = !playing,
                    onLongClick = muSongMenu(s),
                    onClick = {
                        if (s.id == nowId) {
                            val p = viewModel.musicService.player
                            if (p.isPlaying) p.pause() else p.play()
                        } else {
                            viewModel.playList(list, i, false, "PLAYLIST" to (pl.name ?: ""))
                        }
                    },
                )
            }
        }
    }
}

/**
 * Lyrics on the song screen (user 2026-11-13: not a new screen): the space on the right. Synced lyrics
 * follow the song (the line being sung bright, about a third of the way down); plain lyrics move down
 * slowly with the song. Faded out at the top and bottom edges.
 */
@Composable
private fun NpLyricsPanel(
    viewModel: IvanaFinMusicViewModel,
    item: AudioItem,
    posMs: Long,
    durMs: Long,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(item.id) { viewModel.loadLyrics(item.id) }
    val got by viewModel.nowLyrics.collectAsState()
    val lyrics = got?.takeIf { it.first == item.id }
    val lines = lyrics?.second?.lyrics.orEmpty()
    val synced = lines.any { it.start != null }
    val offsetTicks = lyrics?.second?.metadata?.offset ?: 0L
    val current = if (synced) lines.indexOfLast { (it.start ?: Long.MAX_VALUE) <= posMs * 10_000 + offsetTicks } else -1
    val list = rememberLazyListState()
    LaunchedEffect(current) { if (current >= 0) list.animateScrollToItem(max(0, current - 2)) }
    // plain lyrics: move through them with the song
    LaunchedEffect(synced, posMs / 5000, lines.size) {
        if (!synced && lines.isNotEmpty() && durMs > 0) list.animateScrollToItem(((lines.size - 1) * posMs / durMs).toInt().coerceIn(0, lines.size - 1))
    }
    Box(
        modifier.graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }.drawWithContent {
            drawContent()
            // fade out at the top and bottom
            drawRect(
                Brush.verticalGradient(0f to Color.Transparent, .08f to Color.Black, .9f to Color.Black, 1f to Color.Transparent),
                blendMode = androidx.compose.ui.graphics.BlendMode.DstIn,
            )
        },
    ) {
        when {
            lyrics == null -> Unit
            lines.isEmpty() -> Text("No lyrics for this song", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = .6f), modifier = Modifier.padding(top = 80.dp))
            else ->
                LazyColumn(
                    state = list,
                    userScrollEnabled = false,
                    contentPadding = PaddingValues(vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    itemsIndexed(lines) { i, l ->
                        val a by androidx.compose.animation.core.animateFloatAsState(
                            if (!synced || i == current) 1f else if (i < current) .3f else .45f,
                            tween(300),
                            label = "lyp",
                        )
                        Text(
                            l.text.ifBlank { "♪" },
                            fontSize = 19.sp,
                            lineHeight = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.graphicsLayer { alpha = if (synced) a else .85f },
                        )
                    }
                }
        }
    }
}

/** New playlist: type a name, then Create (Back closes it). Same look as the song menu. */
@Composable
private fun MuNewPlaylistDialog(
    onCreate: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    val box = remember { FocusRequester() }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier =
                Modifier
                    .width(340.dp)
                    .background(Color(0xFF242424), RoundedCornerShape(12.dp))
                    .padding(22.dp),
        ) {
            Text("New playlist", fontSize = MuType.rowTitle, fontWeight = FontWeight.Bold, color = Color.White)
            com.github.damontecres.wholphin.ui.components.EditTextBox(
                value = name,
                onValueChange = { name = it },
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = { if (name.isNotBlank()) onCreate(name.trim()) }),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Done),
                modifier = Modifier.fillMaxWidth().focusRequester(box),
            )
            MuPill(Fa.PLUS, text = "Create", onClick = { if (name.isNotBlank()) onCreate(name.trim()) }, modifier = Modifier.fillMaxWidth())
        }
    }
    LaunchedEffect(Unit) {
        delay(80)
        box.tryRequestFocus()
    }
}
