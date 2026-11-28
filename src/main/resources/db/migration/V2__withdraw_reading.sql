-- Preserve the reading and its audit events when withdrawn.
alter table reading drop constraint reading_status_check;
alter table reading add constraint reading_status_check check(status in ('PENDING','REVIEW','APPROVED','VOID'));
