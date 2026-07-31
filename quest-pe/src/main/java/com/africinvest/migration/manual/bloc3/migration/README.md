# Bloc 3 - Database Columns Migrations

This directory contains dynamically generated SQL migration scripts related to your database columns.  
These scripts should be executed on the target database **in the correct order**, as they may depend on each other.

## How to Run a Migration

To apply a migration script using the MySQL client, use the following command:

```bash
mysql -u <username> -p<password> -h <host> -P <port> -D <database_name> < <migration_file_path>
