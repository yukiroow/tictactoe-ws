# Tic Tac Toe API for the frontend

Use `http://localhost:8080/tictactoe-ws/api/v1` as the local base URL. All paths below are relative to it. No authentication is required. Send `Accept: application/json` and set `Content-Type: application/json` when sending a JSON body. JSON keys are lowercase.

For local development, serve the frontend over HTTP on `localhost` or `127.0.0.1` at port `3000` or `5173`. These are the allowed origins in Payara's `WEB-INF/web.xml`.

## Resolve each player

Call **POST `/players/{playerName}/resolve`** without a body. Trim the name and encode it as one path segment using `encodeURIComponent`. For example, send `POST /players/Alex%20Lee/resolve` for `Alex Lee`.

The first request assigns a UUID. Subsequent requests for the same name return the same UUID. Both return HTTP 200 with a response like `{"playerid":"aaaaaaaa-0000-4000-8000-000000000001"}`.

Names are case-sensitive. Reject blank names, commas and line breaks before submitting. Use distinct names for the two players. Use the returned `playerid` and trimmed name when saving moves. Resolving a name alone creates no game history. Existing moves do not automatically populate the username file.

## Create or join a game

**Creator.** Choose a lobby code and call **POST `/games/create`** once per match. Send the code in the JSON body.

```json
{"lobbycode":"DEMO42"}
```

**Joiner.** After the creator shares the code, call **POST `/games/{lobbyCode}/resolve`** without a body. For example, send `POST /games/DEMO42/resolve`. Use `encodeURIComponent(code.trim())` for the path segment.

Both requests return HTTP 200 with the same `gameid` for that match.

```json
{"gameid":"00000000-0000-4000-8000-000000000001"}
```

Codes are trimmed and case-sensitive. Blank codes, commas, forward slashes and line breaks are invalid. An unknown code returns HTTP 404 with `{"msg":"Record not found."}`.

**Keep the returned `gameid` for the entire match.** Every successful create request generates a new UUID, even for a reused code. Resolve always returns the most recently created game for that code. If creation times tie, the last entry wins. Avoid automatically retrying creation after a timeout. For a rematch, create a new game and have the joiner resolve the code again.

The code works immediately. Before the first saved move, **GET `/games/{gameid}`** returns 404 even when the lobby exists. For a game you just created or resolved, show an empty board until a move is saved. Resolving a code only looks up the game UUID. The frontend coordinates player roles, turns and win detection.

## Save each move

Call **POST `/games/save`** after each legal move. Send the shared `gameid` and the moving player's resolved `playerid` and name. Omit `lobbycode`. Saving a move leaves lobby mappings unchanged.

```json
{
  "gameid": "00000000-0000-4000-8000-000000000001",
  "playerid": "aaaaaaaa-0000-4000-8000-000000000001",
  "playername": "Alex Lee",
  "symbol": "X",
  "location": 1,
  "datesave": "2026-12-16 12:02:00"
}
```

All six fields are required. Use full hyphenated UUIDs, a nonblank name without commas or line breaks, uppercase `X` or `O`, and an integer cell index from `0` through `8`. Use a valid calendar timestamp in `yyyy-MM-dd HH:mm:ss` format with no timezone or milliseconds. Use the same time convention throughout the app.

Success returns HTTP 200 with `{"msg":"Record saved."}`. An occupied cell returns 400. Avoid blind retries after a network failure because the move may already have been saved. Check the game first.

## History and replay

1. Add a **History** link. Call **GET `/players/{playerid}/games`** and display one row per game. A game appears in a player's history once that player saves a move. The list contains only game IDs.

   ```json
   {"list":[{"gameid":"00000000-0000-4000-8000-000000000001"}],"msg":"Records found.","page":1,"total":13}
   ```

2. On row selection, call **GET `/games/{gameid}`**. The API returns moves in file order. Each item has the same six fields as the `/games/save` body.

   ```json
   {"list":[{"gameid":"00000000-0000-4000-8000-000000000001","playerid":"aaaaaaaa-0000-4000-8000-000000000001","playername":"Alex Lee","symbol":"X","location":1,"datesave":"2026-12-16 12:02:00"}],"msg":"Records found.","page":1,"total":6}
   ```

3. Collect all pages and sort moves by `datesave` ascending for display. The fixed-width strings sort chronologically. Preserve response order for ties. For optional replay, start with an empty board, apply one move every two seconds and provide a Replay button. Never POST replayed moves.

**Pagination** applies to all list endpoints. The examples above use `?page=1&limit=1`. Defaults are `page=1` and `limit=10`. Both must be positive integers. `total` counts all matching items. Fetch another page while `page * limit < total`. A page beyond the end returns an empty `list`.

## Other endpoints

- **GET `/players`** lists players with saved game history. Each item includes both fields, for example `{"playerid":"aaaaaaaa-0000-4000-8000-000000000001","playername":"Alex Lee"}`. The registered username takes precedence. For older players, the API uses a matching saved move. If neither source has a name, `playername` is `null`.
- **GET `/health`** returns HTTP 200 with `{"msg":"OK"}`.

## Error handling

Check `response.ok` after `fetch`. For API errors, display the returned JSON `msg` verbatim. Handle network failures separately because the browser may have no response body.

| HTTP | Cause | Exact `msg` |
|---|---|---|
| 400 | Invalid player name or lobby code, missing or invalid JSON body, occupied cell, or page/limit below 1 | Record could not be saved. |
| 403 | CORS preflight from a disallowed origin | Origin is not allowed. |
| 404 | Unknown lobby code, game with no saved moves, or player with no saved games | Record not found. |
| 404 | Malformed UUID in the path | The server ran into an unexpected exception. |
| 500 | Unexpected server or file error | The server ran into an unexpected exception. |
