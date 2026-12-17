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

Send `POST /tictactoe-ws/api/v1/players/{playerName}/resolve` without a request body. URL-encode the name as a single path segment. For example, use `/players/Alex%20Lee/resolve` for `Alex Lee`. The first request creates a UUID. Later requests return the same `{"playerid":"..."}`. Names are case-sensitive and trimmed. Blank names, commas and line breaks are rejected.

Use the returned ID and name when saving moves. Players appear in the player list once they have game history.

The application stores usernames in `tempdb/players.txt` beside the records directory (`domain1/tempdb/players.txt` by default). Each UTF-8 line contains `<USER_UUID>,<PLAYER_NAME>`. If the file is missing, startup creates `tempdb` and copies the previous `players.txt` beside the records directory or uses `WEB-INF/tempdb/players.txt` from the WAR. Subsequent deployments preserve the runtime file.

## Postman collection

`postman/tictactoe-ws.postman_collection.json` contains requests in four folders (Health, Players, Games, Error simulations). Update the `baseUrl` collection variable if the host, port or context root differs.

## Original Project Specifications

The full specification for this project is maintained in [project.md](project.md).
