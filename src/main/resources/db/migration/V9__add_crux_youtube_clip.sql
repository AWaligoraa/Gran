ALTER TABLE crux
    ADD COLUMN youtube_start INTEGER,
    ADD COLUMN youtube_end INTEGER;

ALTER TABLE crux
    ADD CONSTRAINT crux_youtube_start_chk CHECK (youtube_start IS NULL OR youtube_start >= 0),
    ADD CONSTRAINT crux_youtube_end_chk CHECK (youtube_end IS NULL OR youtube_end >= 0);
