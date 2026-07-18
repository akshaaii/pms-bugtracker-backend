-- Migration: add optimistic-locking version column to BUGS.
-- Run this once in SQL Developer against your existing schema.
-- Backs the @Version field on the Bug entity, which catches two
-- people editing the same bug at the same time.

ALTER TABLE bugs ADD version_num NUMBER DEFAULT 0;

-- Backfill existing rows so they all start at version 0
UPDATE bugs SET version_num = 0 WHERE version_num IS NULL;

COMMIT;
