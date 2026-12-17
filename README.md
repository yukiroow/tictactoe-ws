# XOxO API

This repository contains my JAX RS Java EE 8 REST API implementation for the Webservices training module.

## Getting Started

1. Clone Repository
```shell
git clone https://github.com/yukiroow/tictactoe-ws.git
```

2. Build and Package the project
```shell
mvn clean package
```

3. Deploy to Payara5
```shell
asadmin deploy target/tictactoe-ws-1.0.0.war
```
> Make sure your Payara5 instance is running `asadmin start-domain`

## Configuration

Runtime configuration is read from `src/main/webapp/WEB-INF/web.xml` at startup (there are no `.properties` files):

- `corsAllowedOrigins` - comma-separated list of allowed origins.
- `recordsPath` - flat-file directory. Relative values resolve against the Payara instance root (`domain1/records` by default).

Edit the deployed `WEB-INF/web.xml` and restart the Payara domain to apply changes, no rebuild is required. Both parameters are mandatory; startup fails if either is missing.

## Player usernames

Send `POST /tictactoe-ws/api/v1/players/{playerName}/resolve` without a request body. URL-encode the name as a single path segment. For example, use `/players/Alex%20Lee/resolve` for `harrydom`. The first request creates a UUID. Later requests return the same `{"playerid":"..."}`. Names are case-sensitive and trimmed. Blank names, commas and line breaks are rejected.

Use the returned ID and name when saving moves. Once players have game history, `GET /tictactoe-ws/api/v1/players` lists their `playerid` and `playername`. Players are sorted by ascending UUID text before pagination. For players without a registered name, the API checks saved moves and returns `null` if no name is available.

The application stores usernames in `tempdb/players.txt` beside the records directory (`domain1/tempdb/players.txt` by default). Each UTF-8 line contains `<USER_UUID>,<PLAYER_NAME>`. If the file is missing, startup creates `tempdb` and copies the previous `players.txt` beside the records directory or uses `WEB-INF/tempdb/players.txt` from the WAR. Subsequent deployments preserve the runtime file.

## Joining a game

The creator sends `POST /tictactoe-ws/api/v1/games/create` with the JSON body `{"lobbycode":"DEMO42","playerid":"aaaaaaaa-0000-4000-8000-000000000001"}`. Each request generates a new game UUID and returns HTTP 200 with `{"gameid":"..."}`. Codes are trimmed and case-sensitive. Blank codes, commas, slashes and line breaks are rejected.

The joiner sends `POST /tictactoe-ws/api/v1/games/DEMO42/resolve` with the JSON body `{"playerid":"bbbbbbbb-0000-4000-8000-000000000002"}`. Resolve each player name first. A creator attempting to join their own game receives HTTP 400. URL-encode the code as a single path segment. A successful lookup returns HTTP 200 with `{"gameid":"00000000-0000-4000-8000-000000000001"}`. Use that UUID for history and subsequent moves. An unknown code returns HTTP 404 with `{"msg":"Record not found."}`.

Each create request appends one row to `tempdb/lobbies.txt` in the format `<lobbyCode>,<gameUUID>,<timestampCreated>,<creatorUUID>`. The server records creation time in UTC. Reusing a code resolves to the newest game, with the last appended row winning a timestamp tie. The code is available immediately. Both players use the returned UUID in `/games/save`. Game history becomes available after the first move. Each symbol belongs to a single player UUID for the game. Switching symbols or taking another player?s symbol returns HTTP 400. Older three-field lobby records lack a creator ID, so only move validation can enforce distinct players for those games.

## Global game history

Use `GET /tictactoe-ws/api/v1/games?page=1&limit=10` to list unique game IDs across all players. Each game appears after its first saved move. The response includes `list`, `msg`, `page` and `total`.

## Postman collection

Import `postman/tictactoe-ws.postman_collection.json` and set `baseUrl` to your test deployment. Run the full collection in order (Health, Players, Games, History, Error simulations). The requests share IDs within the run and work with an empty database. Each run resolves two test players, creates two lobbies under one code and saves two moves in the newest game. The server retains these records.

## Original Project Specifications

The full specification for this project is maintained in [project.md](project.md).
