# Recording Studio Console App

A Java console app to manage artists, albums, songs, users and playlists. Uses JDBC and MySQL.

## Overview

**Features**
- Register, login, logout 
- Two roles: ADMIN and USER
- Create, view, update, delete
- Search
- Archive and restore (soft-delete)
- Playlists

**Use Cases**
- USER: browse catalog, search songs, manage own playlists
- ADMIN: manage artists, albums, songs and users

**Sample Usage**
1. Run the app. Choose Login or Register.
2. Admin sees the admin menu. User sees the user menu.
3. Choose Logout to go back to the Login menu. Choose Exit to close the app.

## What i used:
- Java and Maven
- JDBC and MySQL (XAMPP, phpMyAdmin)
- jBCrypt

## Architecture
`DbConnection -> Repository -> Service -> View`

- Repository: SQL queries
- Service: input checks
- View: menus and tables

## Project Structure
```
src/main/java/com/joysistvi/recordingapp/
  App.java
  config/
  model/
  repository/
  service/
  cliview/
schema.sql
pom.xml
```

## Database Design
Database: `recording_studio_db`. Script: `schema.sql` (in the root folder).

Tables: `users`, `artists`, `albums`, `songs`, `playlists`, `playlist_songs`

## Getting Started
1. Start MySQL in XAMPP.
2. In phpMyAdmin, import `schema.sql`.
3. Open the project in IntelliJ and reload Maven.
4. Check `DbConnection.java` (database `recording_studio_db`, user `root`, empty password).

## Running the App
Open `App.java` in IntelliJ and click Run.

Test accounts:

| Role | Username | Password |
|------|----------|----------|
| ADMIN | (fill in) | (fill in) |
| USER | (fill in) | (fill in) |

## Design Decisions
- Layers keep code organized.
- Archive instead of delete, so data can be restored.
- BCrypt for passwords.
- Prepared statements for safe SQL.

## Learning Path (3-Day Plan)
- Day 1: database, models, repositories
- Day 2: services, views, search, archive
- Day 3: login, roles, playlists, testing

## Author
Heirich Matre
