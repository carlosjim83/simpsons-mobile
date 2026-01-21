# The Simpsons API - Complete Documentation

Official documentation for **thesimpsonsapi.com** - A comprehensive RESTful API for The Simpsons universe.

---

## 📋 Table of Contents

1. [Overview](#overview)
2. [Authentication](#authentication)
3. [Base URL](#base-url)
4. [Endpoints](#endpoints)
   - [Characters](#characters)
   - [Episodes](#episodes)
   - [Locations](#locations)
5. [Images & CDN](#images--cdn)
6. [Pagination](#pagination)
7. [Response Format](#response-format)
8. [Examples](#examples)
9. [Rate Limits](#rate-limits)
10. [Error Handling](#error-handling)

---

## Overview

The Simpsons API provides access to:
- **1,182+ characters** from the series
- **768+ episodes** documented
- **477+ locations** in Springfield
- High-quality images via CDN
- Complete character information including phrases, occupation, age, status

**Key Features:**
- ✅ No authentication required
- ✅ RESTful architecture
- ✅ JSON responses
- ✅ CDN-optimized images
- ✅ Pagination support
- ✅ Free to use

---

## Authentication

**None required!** The API is completely open and free to use.

---

## Base URL

```
https://thesimpsonsapi.com/api
```

All API requests should be made to this base URL.

---

## Endpoints

### Characters

#### GET /characters

Get a paginated list of all characters.

**Endpoint:**
```
GET https://thesimpsonsapi.com/api/characters?page={page_number}
```

**Query Parameters:**
| Parameter | Type | Required | Default | Description |
|-----------|------|----------|---------|-------------|
| `page` | integer | No | 1 | Page number for pagination |

**Response (200 OK):**
```json
{
  "count": 1182,
  "next": "https://thesimpsonsapi.com/api/characters?page=2",
  "prev": null,
  "pages": 60,
  "results": [
    {
      "id": 1,
      "age": 39,
      "birthdate": "1956-05-12",
      "gender": "Male",
      "name": "Homer Simpson",
      "occupation": "Safety Inspector",
      "portrait_path": "/character/1.webp",
      "phrases": [
        "Doh!",
        "Why you little...!",
        "Woo-hoo!"
      ],
      "status": "Alive"
    }
  ]
}
```

**Response Fields:**
| Field | Type | Description |
|-------|------|-------------|
| `id` | integer | Unique character identifier |
| `name` | string | Full name of the character |
| `age` | integer/null | Age of the character |
| `birthdate` | string/null | Birth date in YYYY-MM-DD format |
| `gender` | string | "Male" or "Female" |
| `occupation` | string | Character's job or role |
| `portrait_path` | string | Relative path to character image |
| `phrases` | array | List of famous quotes/catchphrases |
| `status` | string | "Alive" or "Deceased" |

---

#### GET /characters/{id}

Get detailed information about a specific character.

**Endpoint:**
```
GET https://thesimpsonsapi.com/api/characters/{id}
```

**Path Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `id` | integer | Yes | Character ID |

**Response (200 OK):**
```json
{
  "id": 1,
  "age": 39,
  "birthdate": "1956-05-12",
  "description": "Homer Jay Simpson (born May 12, 1956) is a man from Springfield...",
  "first_appearance_ep_id": 1,
  "first_appearance_sh_id": 1,
  "gender": "Male",
  "name": "Homer Simpson",
  "occupation": "Safety Inspector",
  "phrases": [
    "Doh!",
    "Why you little...!",
    "Woo-hoo!"
  ],
  "portrait_path": "/character/1.webp",
  "status": "Alive",
  "first_appearance_ep": {
    "id": 1,
    "airdate": "1989-12-17",
    "description": "\"Simpsons Roasting on an Open Fire\"...",
    "episode_number": 1,
    "image_path": "/episode/1.webp",
    "name": "Simpsons Roasting on an Open Fire",
    "season": 1,
    "synopsis": "When Mr. Burns announces..."
  },
  "first_appearance_sh": {
    "id": 1,
    "airdate": "1987-04-19",
    "description": "Good Night is the first Simpsons short...",
    "episode_number": 1,
    "image_path": "/short/1.webp",
    "name": "Good Night",
    "season": 1,
    "synopsis": "Marge and Homer Simpson..."
  }
}
```

**Additional Fields (only in detail view):**
| Field | Type | Description |
|-------|------|-------------|
| `description` | string | Full character biography |
| `first_appearance_ep_id` | integer | ID of first episode appearance |
| `first_appearance_sh_id` | integer | ID of first short appearance |
| `first_appearance_ep` | object | Complete first episode details |
| `first_appearance_sh` | object | Complete first short details |

---

### Episodes

#### GET /episodes

Get a paginated list of all episodes.

**Endpoint:**
```
GET https://thesimpsonsapi.com/api/episodes?page={page_number}
```

**Query Parameters:**
| Parameter | Type | Required | Default | Description |
|-----------|------|----------|---------|-------------|
| `page` | integer | No | 1 | Page number for pagination |

**Response (200 OK):**
```json
{
  "count": 768,
  "next": "https://thesimpsonsapi.com/api/episodes?page=2",
  "prev": null,
  "pages": 39,
  "results": [
    {
      "id": 1,
      "airdate": "1989-12-17",
      "description": "\"Simpsons Roasting on an Open Fire\"...",
      "episode_number": 1,
      "image_path": "/episode/1.webp",
      "name": "Simpsons Roasting on an Open Fire",
      "season": 1,
      "synopsis": "When Mr. Burns announces..."
    }
  ]
}
```

**Response Fields:**
| Field | Type | Description |
|-------|------|-------------|
| `id` | integer | Unique episode identifier |
| `name` | string | Episode title |
| `airdate` | string | Air date in YYYY-MM-DD format |
| `description` | string | Full episode description |
| `episode_number` | integer | Episode number in season |
| `season` | integer | Season number |
| `synopsis` | string | Episode plot summary |
| `image_path` | string | Relative path to episode image |

---

#### GET /episodes/{id}

Get detailed information about a specific episode.

**Endpoint:**
```
GET https://thesimpsonsapi.com/api/episodes/{id}
```

**Path Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `id` | integer | Yes | Episode ID |

**Response:** Same structure as list, but for a single episode.

---

### Locations

#### GET /locations

Get a paginated list of all locations in Springfield.

**Endpoint:**
```
GET https://thesimpsonsapi.com/api/locations?page={page_number}
```

**Query Parameters:**
| Parameter | Type | Required | Default | Description |
|-----------|------|----------|---------|-------------|
| `page` | integer | No | 1 | Page number for pagination |

**Response (200 OK):**
```json
{
  "count": 477,
  "next": "https://thesimpsonsapi.com/api/locations?page=2",
  "prev": null,
  "pages": 24,
  "results": [
    {
      "id": 1,
      "name": "742 Evergreen Terrace",
      "image_path": "/location/1.webp",
      "town": "Springfield",
      "use": "Residential"
    }
  ]
}
```

**Response Fields:**
| Field | Type | Description |
|-------|------|-------------|
| `id` | integer | Unique location identifier |
| `name` | string | Location name |
| `town` | string | Town/city name (usually "Springfield") |
| `use` | string | Purpose/type (e.g., "Residential", "Bar", "School") |
| `image_path` | string | Relative path to location image |

---

## Images & CDN

All images are served through a high-performance CDN.

### CDN Base URL
```
https://cdn.thesimpsonsapi.com/{size}/{type}/{id}.webp
```

### Image Sizes
| Size | Width | Description |
|------|-------|-------------|
| `500` | 500px | Standard size (recommended) |

### Image Types
| Type | Description | Example |
|------|-------------|---------|
| `character` | Character portraits | `/character/1.webp` |
| `episode` | Episode screenshots | `/episode/1.webp` |
| `location` | Location images | `/location/1.webp` |
| `short` | Short episode images | `/short/1.webp` |

### Complete Image URLs

**Character Portrait:**
```
https://cdn.thesimpsonsapi.com/500/character/1.webp
```

**Episode Image:**
```
https://cdn.thesimpsonsapi.com/500/episode/1.webp
```

**Location Image:**
```
https://cdn.thesimpsonsapi.com/500/location/1.webp
```

**Short Image:**
```
https://cdn.thesimpsonsapi.com/500/short/1.webp
```

### Image Format
- Format: **WebP**
- Optimized for web performance
- Cached via CloudFront CDN
- Fast delivery worldwide

---

## Pagination

All list endpoints use the same pagination structure.

### Pagination Response Format
```json
{
  "count": 1182,
  "next": "https://thesimpsonsapi.com/api/characters?page=2",
  "prev": null,
  "pages": 60,
  "results": [...]
}
```

### Pagination Fields
| Field | Type | Description |
|-------|------|-------------|
| `count` | integer | Total number of items across all pages |
| `next` | string/null | URL to next page (null if last page) |
| `prev` | string/null | URL to previous page (null if first page) |
| `pages` | integer | Total number of pages |
| `results` | array | Array of items for current page |

### Pagination Rules
- **Items per page:** Fixed at **20 items**
- **Cannot be changed:** Page size is not configurable
- **Page numbering:** Starts at 1 (not 0)
- **Query parameter:** Use `?page=N` to access specific page

### Pagination Examples

**First page:**
```
GET /api/characters?page=1
```

**Specific page:**
```
GET /api/characters?page=5
```

**Last page (calculate from `pages` field):**
```
GET /api/characters?page=60
```

---

## Response Format

All responses are returned in JSON format with `Content-Type: application/json`.

### Success Response Structure

**Single Item:**
```json
{
  "id": 1,
  "field1": "value1",
  "field2": "value2"
}
```

**List of Items:**
```json
{
  "count": 1182,
  "next": "url",
  "prev": null,
  "pages": 60,
  "results": [
    { "id": 1, ... },
    { "id": 2, ... }
  ]
}
```

### HTTP Status Codes
| Code | Meaning | Description |
|------|---------|-------------|
| 200 | OK | Request successful |
| 404 | Not Found | Resource doesn't exist |
| 500 | Internal Server Error | Server error |

---

## Examples

### Example 1: Get Homer Simpson

**Request:**
```bash
curl https://thesimpsonsapi.com/api/characters/1
```

**Response:**
```json
{
  "id": 1,
  "name": "Homer Simpson",
  "age": 39,
  "occupation": "Safety Inspector",
  "phrases": ["Doh!", "Woo-hoo!"],
  "portrait_path": "/character/1.webp",
  "status": "Alive"
}
```

### Example 2: Get First Page of Characters

**Request:**
```bash
curl https://thesimpsonsapi.com/api/characters?page=1
```

**Response:**
```json
{
  "count": 1182,
  "next": "https://thesimpsonsapi.com/api/characters?page=2",
  "prev": null,
  "pages": 60,
  "results": [
    {
      "id": 1,
      "name": "Homer Simpson",
      "occupation": "Safety Inspector",
      "portrait_path": "/character/1.webp"
    }
  ]
}
```

### Example 3: Display Character Image

**HTML:**
```html
<img src="https://cdn.thesimpsonsapi.com/500/character/1.webp" alt="Homer Simpson">
```

**Android (Coil):**
```kotlin
AsyncImage(
    model = "https://cdn.thesimpsonsapi.com/500/character/1.webp",
    contentDescription = "Homer Simpson",
    modifier = Modifier.size(200.dp)
)
```

### Example 4: Get All Main Family Members

**Main Simpson Family IDs:**
- Homer: ID 1
- Marge: ID 2
- Bart: ID 3
- Lisa: ID 4
- Maggie: ID 5

**Request (multiple):**
```bash
curl https://thesimpsonsapi.com/api/characters/1
curl https://thesimpsonsapi.com/api/characters/2
curl https://thesimpsonsapi.com/api/characters/3
curl https://thesimpsonsapi.com/api/characters/4
curl https://thesimpsonsapi.com/api/characters/5
```

### Example 5: Get First Episode

**Request:**
```bash
curl https://thesimpsonsapi.com/api/episodes/1
```

**Response:**
```json
{
  "id": 1,
  "name": "Simpsons Roasting on an Open Fire",
  "airdate": "1989-12-17",
  "season": 1,
  "episode_number": 1,
  "synopsis": "When Mr. Burns announces...",
  "image_path": "/episode/1.webp"
}
```

---

## Rate Limits

**Current Status:** No explicit rate limits documented.

**Best Practices:**
- Cache responses when possible
- Don't make excessive concurrent requests
- Use CDN URLs for images (they're cached)
- Implement exponential backoff for retries

---

## Error Handling

### 404 Not Found

**Request:**
```bash
curl https://thesimpsonsapi.com/api/characters/999999
```

**Response:**
```
404 Not Found
```

### Best Practices for Error Handling

**In your app:**
```kotlin
try {
    val response = apiService.getCharacter(id)
    if (response.isSuccessful) {
        // Handle success
    } else {
        when (response.code()) {
            404 -> // Character not found
            500 -> // Server error
            else -> // Other error
        }
    }
} catch (e: Exception) {
    // Network error
}
```

---

## Data Quality Notes

### Nullable Fields

Some fields may be `null`:
- `age` - Not all characters have known ages
- `birthdate` - Not all characters have known birthdates

**Example:**
```json
{
  "id": 2,
  "name": "Marge Simpson",
  "age": 39,
  "birthdate": null  // ⚠️ Can be null
}
```

### Phrases Array

- Some characters have many phrases
- Others may have few or none
- Array is always present but can be empty

---

## Comparison with Other APIs

### thesimpsonsapi.com vs mockapi.io

| Feature | mockapi.io | thesimpsonsapi.com |
|---------|------------|-------------------|
| Characters | ~60 | **1,182** ✅ |
| Episodes | ❌ None | **768+** ✅ |
| Locations | ❌ None | **477+** ✅ |
| Image CDN | ❌ No | **Yes (CloudFront)** ✅ |
| Phrases | Single quote | **Multiple phrases** ✅ |
| Character Age | ❌ No | **Yes** ✅ |
| Character Status | ❌ No | **Alive/Deceased** ✅ |
| Pagination | ❌ No | **Yes** ✅ |
| Authentication | ❌ No | None needed ✅ |
| Documentation | ❌ Limited | **Complete** ✅ |

**Recommendation:** Use thesimpsonsapi.com for production apps.

---

## Official Resources

- **API Website:** https://thesimpsonsapi.com
- **Documentation:** https://thesimpsonsapi.com/#docs
- **GitHub:** https://github.com/Facug03/the-simpsons-api
- **Status Page:** https://status.thesimpsonsapi.com/
- **Data Source:** The Simpsons Wiki (CC BY-SA)

---

## License & Attribution

This API uses data from [The Simpsons Wiki](https://simpsons.fandom.com/wiki/Simpsons_Wiki) under the Creative Commons Attribution-ShareAlike License (CC BY-SA).

**Built by:** [FacuG03](https://github.com/Facug03)

---

## Quick Reference Card

### Most Common Endpoints

```bash
# Get all characters (page 1)
GET https://thesimpsonsapi.com/api/characters?page=1

# Get specific character
GET https://thesimpsonsapi.com/api/characters/{id}

# Get all episodes (page 1)
GET https://thesimpsonsapi.com/api/episodes?page=1

# Get specific episode
GET https://thesimpsonsapi.com/api/episodes/{id}

# Get all locations (page 1)
GET https://thesimpsonsapi.com/api/locations?page=1

# Character image (500px)
https://cdn.thesimpsonsapi.com/500/character/{id}.webp

# Episode image (500px)
https://cdn.thesimpsonsapi.com/500/episode/{id}.webp
```

### Key Numbers

- **Total Characters:** 1,182+
- **Total Episodes:** 768+
- **Total Locations:** 477+
- **Items per Page:** 20 (fixed)
- **Image Format:** WebP
- **Authentication:** None required

---

**Last Updated:** 2026-01-18  
**API Version:** 1.0  
**Documentation Version:** 1.0
