alter table Investor modify status varchar(255) ;
update Investor set status='CURRENT_INVESTOR' where status='0';
update Investor set status='PROSPECTIVE_INVESTOR' where status='1';
