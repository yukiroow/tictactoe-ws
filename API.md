# Tic Tac Toe API for the frontend

Use `http://localhost:8080/tictactoe-ws/api/v1` as the local base URL. All paths below are relative to it. No authentication is required. Send `Accept: application/json` and set `Content-Type: application/json` when sending a JSON body. JSON keys are lowercase.

For local development, serve the frontend over HTTP on `localhost` or `127.0.0.1` at port `3000` or `5173`. These are the allowed origins in Payara's `WEB-INF/web.xml`.

## Resolve each player

Call **POST `/players/{playerName}/resolve`** without a body. Trim the name and encode it as one path segment using `encodeURIComponent`. For example, send `POST /players/Alex%20Lee/resolve` for `Alex Lee`.

The first request assigns a UUID. Subsequent requests for the same name return the same UUID. Both return HTTP 200 with a response like `{"playerid":"aaaaaaaa-0000-4000-8000-000000000001"}`.

Names are case-sensitive. Reject blank names, commas and line breaks before submitting. Use distinct names for the two players. Use the returned `playerid` and trimmed name when saving moves. Resolving a name alone creates no game history. Existing moves do not automatically populate the username file.

## Save each move

Generate one game UUID per match with `crypto.randomUUID()`. Share it across both players and generate a new one for a rematch. Reuse each player's resolved UUID across games and sessions.

Call **POST `/games/save`** after each legal move. Send one object per request.

```json
{
  "gameid": "00000000-0000-4000-8000-000000000001",
  "playerid": "aaaaaaaa-0000-4000-8000-000000000001",
  "playername": "Player-01",
  "symbol": "X",
  "location": 1,
  "datesave": "2026-12-16 12:02:00"
}
```

All six fields are required. Use full hyphenated UUIDs, a nonblank name without commas or line breaks, uppercase `X` or `O`, and an integer cell index from `0` through `8`. Use a valid calendar timestamp in `yyyy-MM-dd HH:mm:ss` format with no timezone or milliseconds. Use the same time convention throughout the app.

Success returns HTTP 200 with `{"msg":"Record saved."}`. An occupied cell returns 400. Avoid blind retries after a network failure because the move may already have been saved. Check the game first.

## History and replay

1. Add a **History** link. Call **GET `/players/{playerid}/games`** and display one table row per game. The response contains only game IDs.

   ```json
   {"list":[{"gameid":"00000000-0000-4000-8000-000000000001"}],"msg":"Records found.","page":1,"total":13}
   ```

2. On row selection, call **GET `/games/{gameid}`**. Each item has the same six fields as the POST body.

   ```json
   {"list":[{"gameid":"00000000-0000-4000-8000-000000000001","playerid":"aaaaaaaa-0000-4000-8000-000000000001","playername":"Player-01","symbol":"X","location":1,"datesave":"2026-12-16 12:02:00"}],"msg":"Records found.","page":1,"total":6}
   ```

3. Sort moves by `datesave` ascending before display. The fixed-width strings sort chronologically. Preserve response order for ties. Optional replay starts with an empty board, applies one move every two seconds, and provides a Replay button. Never POST replayed moves.

**Pagination** applies to all list endpoints. The examples above use `?page=1&limit=1`. Defaults are `page=1` and `limit=10`. Both must be positive integers. `total` counts all matching items. Fetch another page while `page * limit < total`. A page beyond the end returns an empty `list`.

## Other endpoints

- **GET `/players`** lists recorded player IDs. Each item looks like `{"playerid":"aaaaaaaa-0000-4000-8000-000000000001"}`. Names are available in game moves.
- **GET `/health`** returns HTTP 200 with `{"msg":"OK"}`.

## Error handling

Check `response.ok` after `fetch`. For API errors, display the returned JSON `msg` verbatim. Handle network failures separately because the browser may have no response body.

| HTTP | Cause | Exact `msg` |
|---|---|---|
| 400 | Invalid player name, invalid or missing move, occupied cell, or page/limit below 1 | Record could not be saved. |
| 404 | Valid UUID with no record, including a player with no saved games | Record not found. |
| 404 | Malformed UUID in the path | The server ran into an unexpected exception. |
| 500 | Unexpected server or file error | The server ran into an unexpected exception. |
