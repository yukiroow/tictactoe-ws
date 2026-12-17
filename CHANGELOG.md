# API changelog

## Unreleased — Distinct players in each game

**Breaking change for the frontend.** Both lobby requests now require the current player's `playerid` in a JSON body. Update the create and join flows together. All paths below are relative to `/tictactoe-ws/api/v1`.

### Request changes

| Endpoint | Previous request | New request |
| --- | --- | --- |
| `POST /games/create` | JSON with `lobbycode` | JSON with `lobbycode` and the creator's `playerid` |
| `POST /games/{lobbyCode}/resolve` | Empty body | JSON with the joiner's `playerid` |
| `POST /games/save` | Six move fields | Same fields, with one player UUID per symbol for the entire game |

### Frontend migration

1. **Resolve the local player first.** Call `POST /players/{playerName}/resolve` without a body. Use `encodeURIComponent(playerName.trim())` in the path. Save the returned `playerid` with that player's name. Resolving the same name returns the same UUID, so the two players need distinct names.
2. **Send the local player's UUID** with `Content-Type: application/json` on both lobby requests. Use the examples below for the creator and joiner.
3. **Keep the returned game ID for the round.** The creator should use the ID from creation directly. Calling the join endpoint with the creator's ID returns HTTP 400. For a rematch, create a new game and have the other player resolve the code again.

#### Creator — `POST /games/create`

```json
{
  "lobbycode": "DEMO42",
  "playerid": "aaaaaaaa-0000-4000-8000-000000000001"
}
```

#### Joiner — `POST /games/DEMO42/resolve`

```json
{
  "playerid": "bbbbbbbb-0000-4000-8000-000000000002"
}
```

Use `encodeURIComponent(lobbyCode.trim())` for the path segment. Codes are case-sensitive. If a code is reused, the joiner gets the latest game.

Both requests return HTTP 200 with the same response shape.

```json
{"gameid":"00000000-0000-4000-8000-000000000001"}
```

### Move validation and errors

Keep each player's `playerid` and `symbol` paired across turns. A player's first saved move binds that UUID to X or O for that game. Lobby resolution does not reserve a symbol or assign the creator X. A player can move again with the same symbol on a free cell.

| HTTP status | When it happens | Frontend action |
| --- | --- | --- |
| 400 | Invalid player UUID, invalid lobby code, or the creator tries to join their own game | Keep the form open. Check the code and player identity before retrying. |
| 400 | A player switches symbols, takes another player's symbol, uses the game UUID as their player UUID, or selects an occupied cell | Discard the rejected move and refresh the board from `GET /games/{gameid}`. |
| 404 | The joiner submits an unknown lobby code | Ask the joiner to check the code. |

The validation failures above share `{"msg":"Record could not be saved."}`. Show a specific duplicate-player message only when the frontend can confirm both IDs match. An unknown lobby returns `{"msg":"Record not found."}`.

**Older lobbies.** Entries created before this change lack a creator UUID. They still resolve, but the server can enforce distinct players only when moves are saved. Create a fresh lobby to apply the creator check immediately.
