# Nova-Powers search icons for both Nova endpoints

Nova Phone and Nova-Powers show a site icon beside each web or GitHub search result. The phone's result cards carry a host-only favicon alongside a result thumbnail; GitHub repository cards keep each repository owner's avatar and overlay the GitHub site icon. Nova-Powers parses DuckDuckGo results into the same title, URL, snippet, host and favicon shape, then renders small PNG favicon thumbnails in ANSI-capable terminals with a site badge fallback.

The favicon request contains only the result host, never the search query or page path. Nova-Powers keeps the search helper in `nova-terminal/nova-search-results.mjs`; its shared route returns the structured result set to the paired phone task service as well as the terminal display.

GitHub credentials remain on the PC. No search result grants the page content authority; results remain links for the user to open.