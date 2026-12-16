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
| `<gameId>.txt`   | The moves of one game. One move per line.      | Comma-delimited, in this order: `gameId`, `playerId`, `symbol`, `location`, `datesave` |
| `<playerId>.txt` | The games of one player. One game ID per line. | `gameId`                                                                               |

### Fields

| Field      | Data Type                              | Description                         | Sample                                 |
|------------|----------------------------------------|-------------------------------------|----------------------------------------|
| `gameId`   | text (UUID)                            | ID of the game                      | `e35f5f93-51f7-4854-af72-fccc6f13bb55` |
| `playerId` | text (UUID)                            | ID of the player who made the move  | `5a1c2f0e-8b7d-4c3a-9e6f-2d4b8a7c1e90` |
| `symbol`   | text                                   | Symbol used by the player           | `X` or `O`                             |
| `location` | number                                 | Cell number of the move on the grid | `4`                                    |
| `dateSave` | datetime (text, `yyyy-MM-dd HH:mm:ss`) | Timestamp when the move was saved   | `2021-11-11 01:00:00`                  |

Example: `records/e35f5f93-51f7-4854-af72-fccc6f13bb55.txt`

```text
e35f5f93-51f7-4854-af72-fccc6f13bb55,5a1c2f0e-8b7d-4c3a-9e6f-2d4b8a7c1e90,X,4,2021-11-11 01:00:00
e35f5f93-51f7-4854-af72-fccc6f13bb55,b7e2d9c4-3f1a-4e8b-a6d5-90c3f2e1a4b7,O,0,2021-11-11 01:00:05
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
- Path parameters are shown in braces, for example `{playerId}`.
- Authorization: none.
- Every response body contains a `message` field. When a call fails, the web application shows the UI message listed for that status code.

### Endpoint Summary

| Method | Path                        | Purpose                    |
|--------|-----------------------------|----------------------------|
| POST   | `/games/save`               | Save one move of a game    |
| GET    | `/players/{playerId}/games` | List the games of a player |
| GET    | `/games/{gameId}`           | Return the moves of a game |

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
| `gameId`   | text (UUID)     | ID of the game                      | `e35f5f93-51f7-4854-af72-fccc6f13bb55` |
| `playerId` | text (UUID)     | ID of the player                    | `5a1c2f0e-8b7d-4c3a-9e6f-2d4b8a7c1e90` |
| `symbol`   | text            | Symbol used by the player           | `X` or `O`                             |
| `location` | number          | Cell number of the move             | `4`                                    |
| `dateSave` | datetime (text) | Timestamp when the record was saved | `2021-11-11 01:00:00`                  |

Example request body

```json
{
  "gameId": "e35f5f93-51f7-4854-af72-fccc6f13bb55",
  "playerId": "5a1c2f0e-8b7d-4c3a-9e6f-2d4b8a7c1e90",
  "symbol": "X",
  "location": 4,
  "dateSave": "2021-11-11 01:00:00"
}
```

Responses

| Code | Meaning               | When                                                                       | Response Body                                                 | UI Message                                   |
|------|-----------------------|----------------------------------------------------------------------------|---------------------------------------------------------------|----------------------------------------------|
| 200  | OK                    | The record was saved.                                                      | `{"message": "Record saved."}`                                | None                                         |
| 400  | Bad Request           | The request body is missing or a field is invalid.                         | `{"message": "Record could not be saved."}`                   | Record could not be saved.                   |
| 500  | Internal Server Error | An unexpected exception occurred, for example a file could not be written. | `{"message": "The server ran into an unexpected exception."}` | The server ran into an unexpected exception. |

Process

1. Using `playerId`, check the `/records` folder for a file named `<playerId>.txt`. If it does not exist, create it.
2. Write the `gameId` value to `<playerId>.txt`, one record per line.
3. Using `gameId`, check the `/records` folder for a file named `<gameId>.txt`. If it does not exist, create it.
4. Write the move to `<gameId>.txt` as one comma-delimited line, in the format given in Section 2.
5. Return the response described above.

### 3.2 Get a Player's Games

`GET /players/{playerId}/games` · Get records

Example URI

```http
GET https://{host}:{port}/{context-root}/api/v1/players/5a1c2f0e-8b7d-4c3a-9e6f-2d4b8a7c1e90/games
```

Request

| Item           | Value                                     |
|----------------|-------------------------------------------|
| Header         | `Accept: application/json`                |
| Path parameter | `playerId` (text, UUID): ID of the player |
| Request body   | None                                      |

Responses

| Code | Meaning               | When                              | Response Body                                             | UI Message                                   |
|------|-----------------------|-----------------------------------|-----------------------------------------------------------|----------------------------------------------|
| 200  | OK                    | The player file was found.        | See the example below.                                    | None                                         |
| 404  | Not Found             | `<playerId>.txt` does not exist.  | `{"msg": "Record not found."}`                            | Record not found.                            |
| 500  | Internal Server Error | An unexpected exception occurred. | `{"msg": "The server ran into an unexpected exception."}` | The server ran into an unexpected exception. |

Example 200 response body

```json
{
  "data": [
    {
      "gameId": "e35f5f93-51f7-4854-af72-fccc6f13bb55"
    },
    {
      "gameId": "0c6a4e2b-7d9f-4b1e-8a3c-5f2e9d7b6a14"
    }
  ],
  "message": "Records found."
}
```

Process

1. Using `playerId`, check the `/records` folder for a file named `<playerId>.txt`. If it does not exist, return 404.
2. Read the contents of `<playerId>.txt` and return them as JSON in the format shown above.

### 3.3 Get Game Details

`GET /games/{gameId}` · Return the game details

Example URI

```http
GET https://{host}:{port}/{context-root}/api/v1/games/e35f5f93-51f7-4854-af72-fccc6f13bb55
```

Request

| Item           | Value                                 |
|----------------|---------------------------------------|
| Header         | `Accept: application/json`            |
| Path parameter | `gameId` (text, UUID): ID of the game |
| Request body   | None                                  |

Responses

| Code | Meaning               | When                              | Response Body                                             | UI Message                                   |
|------|-----------------------|-----------------------------------|-----------------------------------------------------------|----------------------------------------------|
| 200  | OK                    | The game file was found.          | See the example below.                                    | None                                         |
| 404  | Not Found             | `<gameId>.txt` does not exist.    | `{"msg": "Record not found."}`                            | Record not found.                            |
| 500  | Internal Server Error | An unexpected exception occurred. | `{"msg": "The server ran into an unexpected exception."}` | The server ran into an unexpected exception. |

Example 200 response body

```json
{
  "data": [
    {
      "gameId": "e35f5f93-51f7-4854-af72-fccc6f13bb55",
      "playerId": "5a1c2f0e-8b7d-4c3a-9e6f-2d4b8a7c1e90",
      "symbol": "X",
      "location": 4,
      "dateSave": "2021-11-11 01:00:00"
    },
    {
      "gameId": "e35f5f93-51f7-4854-af72-fccc6f13bb55",
      "playerId": "b7e2d9c4-3f1a-4e8b-a6d5-90c3f2e1a4b7",
      "symbol": "O",
      "location": 0,
      "dateSave": "2021-11-11 01:00:05"
    }
  ],
  "message": "Records found."
}
```

Process

1. Using `gameId`, check the `/records` folder for a file named `<gameId>.txt`. If it does not exist, return 404.
2. Read the contents of `<gameId>.txt` and return them as JSON in the format shown above.

## 4. Web Application Requirements

Modify the current Tic Tac Toe web application as follows.

1. After every move by a player, call `POST /v1/games/save` to save that move.
2. Create a screen that lists all previous games of the player using `GET /v1/players/{playerId}/games`. The screen is accessible from a link labeled **History** on at least one page of the web application.
3. List each retrieved game in a table on that screen.
4. When a listed game is selected, call `GET /v1/games/{gameId}`.
5. Using the retrieved information, display the move records in ascending order of `dateSave`.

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
