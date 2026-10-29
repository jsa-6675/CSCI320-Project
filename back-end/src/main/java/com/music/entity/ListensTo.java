package com.music.entity;

import java.time.LocalDate;

public interface ListensTo {
    Long getUserId();
    Long getSongId();
    LocalDate getListenDate();
}