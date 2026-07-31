

insert  into CONTACT_CONTACTOWNERS select  id,contactOwner_id from Contact where  contactOwner_id is not null;
insert into CONTACT_CONTACTOWNERS_SHORTCUTS select  id,contactOwnerShortcut_id from Contact where  contactOwnerShortcut_id is not null;