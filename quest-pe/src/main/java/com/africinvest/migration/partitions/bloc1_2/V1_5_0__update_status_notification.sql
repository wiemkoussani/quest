update Notification
set status=type
where status is null;
update Notification
set type=null;

