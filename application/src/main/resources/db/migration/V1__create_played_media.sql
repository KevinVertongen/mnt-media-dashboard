create table played_media (
    media_key            varchar(255) primary key,
    file_name            varchar(32767) not null, -- longest path Windows supports
    title                varchar(32767),
    position_millis      bigint,
    audio_track_index    integer,
    subtitle_track_index integer,
    last_opened          timestamp(6) with time zone not null
);
