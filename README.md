# Movie Classifier

This program automatically maps filenames to their corresponding IMDb IDs using a configurable regex pattern.

## How it works

Define your regex pattern in:

helpers/FileHelper.java

Default pattern:
"^([a-zA-Z_]+?)_\\d{4}-\\d{2}-\\d{2}"

The system extracts the movie title from each filename, then matches it against an in-memory IMDb dataset to assign the correct IMDb ID.

## Example

Rocky_III_Das_Auge_des_Tigers_2026-04-30_0305_571368.mp4  
→ Rocky III - Das_Auge_des_Tigers[imdbid-tt0084602].mp4

## Use case

Useful for automatically organizing large movie dumps for media servers such as Plex or Jellyfin.

## Setup & Run

Requirements:
- Java installed

Steps:
1. Run the init script:
   init.sh

2. (Optional) Adjust regex if needed:
  helpers/FileHelper.java

3. Update input/output paths:
   App.java

4. Run the application after initialization

## Technical details

- IMDb dataset loaded into memory (supports German and English titles)
- Binary search used for fast lookup
- Capable of processing thousands of titles quickly
- Initial load may take a few seconds due to dataset size (~2GB)

## Notes

- Dataset is fully RAM-loaded for performance
- Regex may need adjustment depending on filename structure