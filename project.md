# Tic Tac Toe Web Service Specification

Software Ventures International · Web Service Training · Trainee Project

Game records saved to flat files and integrated into the Tic Tac Toe web application.

## 1. Overview

This document describes the web service paths and methods used by the Tic Tac Toe application. The web services allow the Tic Tac Toe web application to save game information, including each player move, to flat files, and to retrieve that information to show a player's game history.

### Requirements

1. Create the three web services described in Section 3, Web Service API.
2. Store all records as flat files in the `/records` folder, in the formats described in Section 2, Data Model.
3. Modify the current Tic Tac Toe web application to use the web services, as described in Section 4, Web Application Requirements.

## 2. Data Model

All records are plain text files stored in the `/records` folder. Two file types are used.

| File             | Content                                        | Format                                                                                 |
|------------------|------------------------------------------------|----------------------------------------------------------------------------------------|
| `<gameid>.txt`   | The moves of one game. One move per line.      | Comma-delimited, in this order: `gameid`, `playerid`, `playername`, `symbol`, `location`, `datesave` |
| `<playerid>.txt` | The games of one player. One game ID per line. | `gameid`                                                                               |

### Fields

| Field      | Data Type                              | Description                         | Sample                                 |
|------------|----------------------------------------|-------------------------------------|----------------------------------------|
| `gameid`   | text (UUID)                            | ID of the game                      | `e35f5f93-51f7-4854-af72-fccc6f13bb55` |
| `playerid` | text (UUID)                            | ID of the player who made the move  | `5a1c2f0e-8b7d-4c3a-9e6f-2d4b8a7c1e90` |
| `playername` | text                                 | Name of the player who made the move | `Alice`                                |
| `symbol`   | text                                   | Symbol used by the player           | `X` or `O`                             |
| `location` | number                                 | Cell number of the move on the grid | `4`                                    |
| `datesave` | datetime (text, `yyyy-MM-dd HH:mm:ss`) | Timestamp when the move was saved   | `2021-11-11 01:00:00`                  |

Example: `records/e35f5f93-51f7-4854-af72-fccc6f13bb55.txt`

```text
e35f5f93-51f7-4854-af72-fccc6f13bb55,5a1c2f0e-8b7d-4c3a-9e6f-2d4b8a7c1e90,Alice,X,4,2021-11-11 01:00:00
e35f5f93-51f7-4854-af72-fccc6f13bb55,b7e2d9c4-3f1a-4e8b-a6d5-90c3f2e1a4b7,Bob,O,0,2021-11-11 01:00:05
```

Example: `records/5a1c2f0e-8b7d-4c3a-9e6f-2d4b8a7c1e90.txt`

```text
e35f5f93-51f7-4854-af72-fccc6f13bb55
0c6a4e2b-7d9f-4b1e-8a3c-5f2e9d7b6a14
```

## 3. Web Service API

### Conventions

- Base URL: `https://{host}:{port}/{context-root}/api/v1`. All paths below are relative to the base URL.
- Request and response bodies are JSON. Field names match the Data Model exactly.
- Path parameters are shown in braces, for example `{playerid}`.
- Authorization: none.
- Every response body contains a `msg` field. When a call fails, the web application shows the UI msg listed for that status code.
- Path parameters `gameid` and `playerid` must be UUIDs. A malformed UUID cannot address a resource and returns HTTP 404 with `{"msg": "The server ran into an unexpected exception."}`; a well-formed UUID with no matching record returns HTTP 404 with `{"msg": "Record not found."}`. This is the JAX-RS default conversion behaviour and is intentional.
- List endpoints are paginated with the query parameters `page` (default `1`) and `limit` (default `10`). `page` starts at 1. List responses append `page` (the requested page) and `total` (the number of items before pagination) metadata to the response wrapper alongside `list` and `msg`. A `page` or `limit` below 1 returns HTTP 400 with `{"msg": "Record could not be saved."}`.

### Endpoint Summary

| Method | Path                        | Purpose                    |
|--------|-----------------------------|----------------------------|
| POST   | `/games/save`               | Save one move of a game    |
| GET    | `/players/{playerid}/games` | List the games of a player |
| GET    | `/games/{gameid}`           | Return the moves of a game |

### 3.1 Save a Move

`POST /games/save` · Save the record

Example URI

```http
POST https://{host}:{port}/{context-root}/api/v1/games/save
```

Request Headers

| Header       | Value              |
|--------------|--------------------|
| Content-Type | `application/json` |
| Accept       | `application/json` |

Request Body

| Field      | Data Type       | Description                         | Sample                                 |
|------------|-----------------|-------------------------------------|----------------------------------------|
| `gameid`   | text (UUID)     | ID of the game                      | `e35f5f93-51f7-4854-af72-fccc6f13bb55` |
| `playerid` | text (UUID)     | ID of the player                    | `5a1c2f0e-8b7d-4c3a-9e6f-2d4b8a7c1e90` |
| `playername` | text (required) | Name of the player                | `Alice`                                |
| `symbol`   | text            | Symbol used by the player           | `X` or `O`                             |
| `location` | number          | Cell number of the move             | `4`                                    |
| `datesave` | datetime (text) | Timestamp when the record was saved; must be a valid calendar date/time in `yyyy-MM-dd HH:mm:ss` format | `2021-11-11 01:00:00` |

Example request body

```json
{
  "gameid": "e35f5f93-51f7-4854-af72-fccc6f13bb55",
  "playerid": "5a1c2f0e-8b7d-4c3a-9e6f-2d4b8a7c1e90",
  "playername": "Alice",
  "symbol": "X",
  "location": 4,
  "datesave": "2021-11-11 01:00:00"
}
```

Responses

| Code | Meaning               | When                                                                       | Response Body                                                 | UI Message                                   |
|------|-----------------------|----------------------------------------------------------------------------|---------------------------------------------------------------|----------------------------------------------|
| 200  | OK                    | The record was saved.                                                      | `{"msg": "Record saved."}`                                | None                                         |
| 400  | Bad Request           | The request body is missing or a field is invalid.                         | `{"msg": "Record could not be saved."}`                   | Record could not be saved.                   |
| 500  | Internal Server Error | An unexpected exception occurred, for example a file could not be written. | `{"msg": "The server ran into an unexpected exception."}` | The server ran into an unexpected exception. |

Process

1. Using `playerid`, check the `/records` folder for a file named `<playerid>.txt`. If it does not exist, create it.
2. Write the `gameid` value to `<playerid>.txt`, one record per line.
3. Using `gameid`, check the `/records` folder for a file named `<gameid>.txt`. If it does not exist, create it.
4. Write the move to `<gameid>.txt` as one comma-delimited line, in the format given in Section 2.
5. Return the response described above.

### 3.2 Get a Player's Games

`GET /players/{playerid}/games` · Get records

Example URI

```http
GET https://{host}:{port}/{context-root}/api/v1/players/5a1c2f0e-8b7d-4c3a-9e6f-2d4b8a7c1e90/games
```

Request

| Item           | Value                                     |
|----------------|-------------------------------------------|
| Header         | `Accept: application/json`                |
| Path parameter | `playerid` (text, UUID): ID of the player |
| Query parameters | `page` (default `1`), `limit` (default `10`) |
| Request body   | None                                      |

Responses

| Code | Meaning               | When                              | Response Body                                             | UI Message                                   |
|------|-----------------------|-----------------------------------|-----------------------------------------------------------|----------------------------------------------|
| 200  | OK                    | The player file was found.        | See the example below.                                    | None                                         |
| 404  | Not Found             | `<playerid>.txt` does not exist.  | `{"msg": "Record not found."}`                            | Record not found.                            |
| 404  | Not Found             | `playerid` is not a valid UUID.   | `{"msg": "The server ran into an unexpected exception."}` | The server ran into an unexpected exception. |
| 500  | Internal Server Error | An unexpected exception occurred. | `{"msg": "The server ran into an unexpected exception."}` | The server ran into an unexpected exception. |

Example 200 response body

```json
{
  "list": [
    {
      "gameid": "e35f5f93-51f7-4854-af72-fccc6f13bb55"
    },
    {
      "gameid": "0c6a4e2b-7d9f-4b1e-8a3c-5f2e9d7b6a14"
    }
  ],
  "msg": "Records found.",
  "page": 1,
  "total": 2
}
```

Process

1. Using `playerid`, check the `/records` folder for a file named `<playerid>.txt`. If it does not exist, return 404.
2. Read the contents of `<playerid>.txt`, apply the `page`/`limit` slice, and return them as JSON in the format shown above (`total` is the full count before slicing).

### 3.3 Get Game Details

`GET /games/{gameid}` · Return the game details

Example URI

```http
GET https://{host}:{port}/{context-root}/api/v1/games/e35f5f93-51f7-4854-af72-fccc6f13bb55
```

Request

| Item           | Value                                 |
|----------------|---------------------------------------|
| Header         | `Accept: application/json`            |
| Path parameter | `gameid` (text, UUID): ID of the game |
| Query parameters | `page` (default `1`), `limit` (default `10`) |
| Request body   | None                                  |

Responses

| Code | Meaning               | When                              | Response Body                                             | UI Message                                   |
|------|-----------------------|-----------------------------------|-----------------------------------------------------------|----------------------------------------------|
| 200  | OK                    | The game file was found.          | See the example below.                                    | None                                         |
| 404  | Not Found             | `<gameid>.txt` does not exist.    | `{"msg": "Record not found."}`                            | Record not found.                            |
| 404  | Not Found             | `gameid` is not a valid UUID.     | `{"msg": "The server ran into an unexpected exception."}` | The server ran into an unexpected exception. |
| 500  | Internal Server Error | An unexpected exception occurred. | `{"msg": "The server ran into an unexpected exception."}` | The server ran into an unexpected exception. |

Example 200 response body

```json
{
  "list": [
    {
      "gameid": "e35f5f93-51f7-4854-af72-fccc6f13bb55",
      "playerid": "5a1c2f0e-8b7d-4c3a-9e6f-2d4b8a7c1e90",
      "playername": "Alice",
      "symbol": "X",
      "location": 4,
      "datesave": "2021-11-11 01:00:00"
    },
    {
      "gameid": "e35f5f93-51f7-4854-af72-fccc6f13bb55",
      "playerid": "b7e2d9c4-3f1a-4e8b-a6d5-90c3f2e1a4b7",
      "playername": "Bob",
      "symbol": "O",
      "location": 0,
      "datesave": "2021-11-11 01:00:05"
    }
  ],
  "msg": "Records found.",
  "page": 1,
  "total": 2
}
```

Process

1. Using `gameid`, check the `/records` folder for a file named `<gameid>.txt`. If it does not exist, return 404.
2. Read the contents of `<gameid>.txt`, apply the `page`/`limit` slice, and return them as JSON in the format shown above (`total` is the full count before slicing).

## 4. Web Application Requirements

Modify the current Tic Tac Toe web application as follows.

1. After every move by a player, call `POST /v1/games/save` to save that move.
2. Create a screen that lists all previous games of the player using `GET /v1/players/{playerid}/games`. The screen is accessible from a link labeled **History** on at least one page of the web application.
3. List each retrieved game in a table on that screen.
4. When a listed game is selected, call `GET /v1/games/{gameid}`.
5. Using the retrieved information, display the move records in ascending order of `datesave`.

### Optional (5 points)

Recreate the game display and moves on the grid. Update the grid with the next move every 2 seconds until the game is finished. Add a button that replays the animation.

## 5. Evaluation Criteria

- **Web Services (30%)**: How completely and correctly the three web services follow the paths, methods, and request and response formats in this specification.
- **Flat-File Records (15%)**: How accurately records are written to and read from the `/records` folder in the formats defined in the Data Model.
- **Status Codes and Error Handling (15%)**: How correctly each web service returns the specified status codes and messages, and how the web application shows the matching UI messages.
- **Web Application Integration (25%)**: How well the web application saves every move and provides the History screen, the games table, and the game details in ascending date order.
- **Code Quality (10%)**: How readable, organized, and consistent the code is.
- **Presentation (5%)**: How clearly the working project is demonstrated and explained.
- **Optional Replay (+5 points)**: How well the replay recreates the game on the grid, shows a move every 2 seconds, and replays the animation on request.
