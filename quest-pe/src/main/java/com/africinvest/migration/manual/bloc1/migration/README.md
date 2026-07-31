# Bloc 1 - Database Generation Step Tracking Table

This directory contains dynamically generated SQL scripts for creating a **step tracking table**.

## Purpose

The tracking table helps verify whether the database migration process has been successfully completed.

It ensures:
- Migration steps are executed in the correct order.
- No steps are skipped or duplicated.
- Easy troubleshooting in case of migration failures.

## Structure

The generated SQL includes:
- A table to log migration steps.
