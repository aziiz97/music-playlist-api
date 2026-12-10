package com.musicplaylist.workflow;

import com.musicplaylist.domain.Playlist;
import com.musicplaylist.domain.Song;
import com.musicplaylist.player.PlayerService;
import com.musicplaylist.player.PlayerState;
import com.musicplaylist.recommendation.Recommendation;
import com.musicplaylist.recommendation.RecommendationService;
import com.musicplaylist.service.PlaylistService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Objects;

/**
 * Creates a playlist from a few seed songs, completes it with recommendations and starts playing it,
 * in a single call.
 * <p>
 * The database steps run in one transaction: if any of them fails (unknown song, duplicate...) nothing is
 * saved. Playback is only started once that transaction has committed, so the player can never end up
 * playing a playlist that does not exist.
 */
@Service
public class QuickPlayService {

    private final PlaylistService playlistService;
    private final RecommendationService recommendationService;
    private final PlayerService playerService;
    private final TransactionTemplate transactionTemplate;

    public QuickPlayService(PlaylistService playlistService,
                            RecommendationService recommendationService,
                            PlayerService playerService,
                            TransactionTemplate transactionTemplate) {
        this.playlistService = playlistService;
        this.recommendationService = recommendationService;
        this.playerService = playerService;
        this.transactionTemplate = transactionTemplate;
    }

    public QuickPlayResult quickPlay(QuickPlayCommand command) {
        BuiltPlaylist built = Objects.requireNonNull(transactionTemplate.execute(status -> build(command)));
        PlayerState player = playerService.play(built.playlist().getId(), 0, null);
        return new QuickPlayResult(built.playlist(), built.recommendedSongs(), player);
    }

    private BuiltPlaylist build(QuickPlayCommand command) {
        Playlist playlist = playlistService.create(command.name(), command.description(), command.seedSongIds());

        List<Song> recommended = recommendationService
                .recommend(playlist.getSongs(), command.recommendationCount()).stream()
                .map(Recommendation::song)
                .toList();
        if (!recommended.isEmpty()) {
            playlistService.addSongs(playlist.getId(), recommended.stream().map(Song::getId).toList());
        }
        if (command.shuffle() != null) {
            playlistService.shuffle(playlist.getId(), command.shuffle());
        }
        return new BuiltPlaylist(playlistService.get(playlist.getId()), recommended);
    }

    private record BuiltPlaylist(Playlist playlist, List<Song> recommendedSongs) {
    }
}
