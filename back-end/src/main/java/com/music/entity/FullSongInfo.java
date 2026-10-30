package com.music.entity;

import java.time.LocalDate;
import java.time.LocalTime;

public interface FullSongInfo {
    Long getSongId();
    Long getArtistId();
    Long getAlbumId();
    Long getGenreId();
    String getSongName();
    String getArtistName();
    String getAlbumName();
    String getGenreName();
    LocalTime getLength();
    LocalDate getSongReleaseDate();
    Long getListensCount();
}
