# Movie, TV, and Search Features

## Movie details

The movie details screen loads the selected movie from TMDb and presents its artwork, title, release year, runtime, rating, genres, synopsis, and available cast/director information. Artwork uses the backdrop when available and falls back to the poster. The screen exposes the available trailer through an external YouTube link and supports adding or removing the title from the local My List.

## TV show details

The TV details screen presents the show's artwork and metadata, synopsis, rating, genres, creators/cast, trailer action, and local My List state. A season selector loads the selected season's episode list from TMDb. Episode selection updates the selected episode in the screen state; it does not start playback.

## Search

Multi-search results are restricted to movies and TV shows with usable IDs. Selecting a result navigates to the corresponding movie or TV details screen. People results are not selectable in this flow.

## Data and persistence

- Movie and TV detail metadata are cached in the Room database.
- TV season numbers are persisted so the app can request the matching TMDb season endpoint.
- Database schema version 2 adds movie and TV ratings, the TV poster path, and the season number.
- `MIGRATION_1_2` adds those columns to existing version 1 databases.
- My List remains device-local through Room; it is not synchronized to an online account.

## Playback and account boundaries

This feature does not implement movie or episode playback. Trailer actions open YouTube outside the app. Selecting an episode only changes the selected item.

Authentication, registration, account synchronization, multiple profiles, downloads, and cross-device library sync are not included. The My Netflix screen represents a guest/local library, not an authenticated account.

## Validation

The Android CI workflow runs unit tests and assembles the debug APK. Run the workflow for the rebased pull request before merging so the combined `master` plus details/search state is validated.
