drop procedure if exists migrateDealRBAC;
CREATE PROCEDURE migrateDealRBAC()
BEGIN
DECLARE done INT DEFAULT FALSE;
DECLARE roleId integer;
DECLARE viewOverviewId integer;
DECLARE viewAllDetailsId integer;
DECLARE staticRoleId integer;
DECLARE staticRoleCursor CURSOR FOR SELECT id FROM roles where (roleType='STATIC' and disabled is false);
DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;
insert into operations(operation) values ('viewOverview');
insert into operations(operation) values ('viewAllDetails');
select max(id) into viewAllDetailsId from operations;
select max(id)-1 into viewOverviewId from operations;
OPEN staticRoleCursor;
static_loop: LOOP
    FETCH staticRoleCursor INTO staticRoleId;
    IF done THEN
      LEAVE static_loop;
    END IF;
    insert into roles_operations(roles_id,operations_id) values (staticRoleId,viewOverviewId),(staticRoleId,viewAllDetailsId);
END LOOP;
CLOSE staticRoleCursor;
select id into roleId from roles where (role = 'All users' or role = 'Super Role') and roleType='DYNAMIC';
IF roleId IS NOT NULL THEN
    delete from DYNAMIC_ACCESS_CONFIGURATION_ROLES where ROLE_ID = roleId;
    delete from ACCESS_CONFIGURATION_ROLES where ROLE_ID = roleId;
END IF;
END ;

call migrateDealRBAC();