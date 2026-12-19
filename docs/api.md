# API reference

Base path: `/api/v1`. All endpoints except the auth entry points require
`Authorization: Bearer <access-token>`. Errors use a consistent envelope:

```json
{
  "timestamp": "2026-12-15T10:00:00Z",
  "status": 404,
  "code": "NOT_FOUND",
  "message": "Item not found",
  "path": "/api/v1/items/…",
  "correlationId": "…",
  "fieldErrors": [{ "field": "email", "message": "must be a well-formed email address" }]
}
```

## Auth

| Method | Endpoint | Notes |
|--------|----------|-------|
| POST | `/auth/register` | Body `{email, displayName, password}`. 201. Sets refresh cookie, returns access token + user. |
| POST | `/auth/login` | Body `{email, password}`. Returns access token + user; sets refresh cookie. |
| POST | `/auth/refresh` | Uses the HttpOnly `refresh_token` cookie; rotates it; returns a new access token. |
| POST | `/auth/logout` | Revokes the refresh token and clears the cookie. |
| GET | `/auth/me` | Current user profile. |

The refresh token lives in an HttpOnly, SameSite cookie scoped to `/api/v1/auth`.
The access token is returned in the body and sent as a Bearer header by clients.

## Items

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/items` | Save a URL. Body `{url, title?, note?, tags?[], collectionId?}`. 201 new / 200 duplicate. |
| GET | `/items` | List. Query: `q, status, source, type, tag, collectionId, starred, archived, from, to, sort, page, size`. |
| GET | `/items/{id}` | Detail (with tags & collections). |
| PATCH | `/items/{id}` | Update `{title?, description?, note?, readingStatus?}`. |
| DELETE | `/items/{id}` | Soft-delete. |
| POST | `/items/{id}/archive` · `/restore` | Archive / unarchive. |
| POST | `/items/{id}/star` · DELETE | Star / unstar. |
| POST | `/items/{id}/retry-processing` | Re-enqueue metadata extraction. |
| POST/DELETE | `/items/{id}/tags/{tagId}` | Add / remove tag membership. |
| POST/DELETE | `/items/{id}/collections/{collectionId}` | Add / remove collection membership. |

## Collections & tags

| Method | Endpoint |
|--------|----------|
| GET/POST | `/collections` |
| GET/PATCH/DELETE | `/collections/{id}` |
| GET/POST | `/tags` |
| PATCH/DELETE | `/tags/{id}` |
| GET | `/tags/suggest?q=` |

## Search

| Method | Endpoint | Purpose |
|--------|----------|---------|
| GET | `/search` | Same filters as `/items`; defaults to relevance sort when `q` is present. |

## List response envelope

```json
{ "content": [ … ], "page": 0, "size": 20, "totalElements": 42, "totalPages": 3, "hasNext": true }
```
