# Use a TomTom api key to retrieve speed limits and speed camera's

For this to function you need to copy your TomTom API key into the "Settings -> TomTom API-key" section and copy it in.

If you do not have an account yetm, you first need to register at TomTom and create a "My First API key".

- Go to:  https://my.tomtom.com
- Register yourself
- After registration, go into your MyTomTom screen to "keys -> API & SDK keys" and click/tap "Create Key +" to create your "My First API key".
- Copy (tap it) that key into "Settings -> TomTom API-key" section.

<BR>As this is an evalution key, it has limitations: 
- Request rate: Default limits range from 5 to 50 requests per second, depending on the API.
- Quota exceeded: Requests return HTTP 429 when usage limits are exceeded.

<BR>API free requests per month
- Reverse Geocoding API: 20,000
- Search API (legacy): 2,500

**Note:** The lookup has been changed. Speed-limit fetching now uses a fixed 3-second interval and requires more than 25 meters of movement. TomTom reverse-geocoding is requested only above 20 km/h and only when the OSM way (OSM ID) changes.
All speed camera lookups, (Tomtom, local DB or else) are every 8 seconds or when moved more than 100 meters, and when driving over 25 kmh or 25 mph.

