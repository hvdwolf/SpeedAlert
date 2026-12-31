# SpeedAlert Settings Explained

This guide describes the settings currently available in **More > Settings**. Defaults below apply to a fresh installation; previously saved choices are kept when the app is updated.

## Overlay Settings

- **Show overlay speedometer** — Shows or hides the floating speed display. Default: on.
- **Use road-sign style speed overlay** — Displays the speed limit in a road-sign layout instead of the text layout. Default: off.
- **Use vertical sign layout** — Arranges the road-sign overlay vertically. This is available only when road-sign style is enabled. Default: off.
- **Display current speed?** — Chooses when the current speed appears in the overlay:
  - **Show current speed** (default)
  - **Only show when overspeeding**
  - **Don't show current speed**
- **Show units when displaying current speed** — Adds `km/h` or `mph` to speed text; the text layout also adds the unit to its speed-limit text. Default: off.
- **Overlay transparency** — Adjusts the overlay background alpha from transparent to opaque. Default: 200 of 255.
- **Overlay text brightness** — Adjusts the normal text brightness from 0 to 100. Default: 100. Overspeed text uses its warning color.
- **Overlay text size** — Scales overlay text from 50% to 300% in 25% steps. Default: 100%.
- **Preview** — Shows how the transparency setting looks; it is not an additional setting.

## Speed & Units

- **Use mph instead of km/h for GPS speed** — Selects the preferred display unit. SpeedAlert converts GPS speed and road speed limits as needed so both use the selected unit. Default: off (km/h). The **Read this!** button opens an explanation further explaining this setting.

## Overspeed Warning

- **Use percentage overspeed / Use fixed overspeed (km/h)** — Chooses how much above the posted limit the vehicle can travel before SpeedAlert considers it overspeeding. Percentage mode is selected by default.
- **Overspeed tolerance** — In percentage mode, sets the allowance from 0% to 30%. Default: 10%.
- **Overspeed** — In fixed mode, sets the allowance from 0 to 20 km/h. Default: 5 km/h. The percentage and fixed values are remembered separately when switching modes.
- **Use country fallback speeds when no maxspeed tag** — Allows SpeedAlert to use a country-based fallback when no usable road speed limit is found. Default: on.

## Audio

- **Beep volume** — Sets the volume for SpeedAlert's generated alert sounds from 0% to 100%. Default: 100%. **Test** plays a sample beep.
- **Show speaker/mute button in overlay** — Shows the overlay control for muting and unmuting alerts. Default: on. Turning it off hides the control and clears a saved mute state.
- **Only beep once when overspeeding** — When on, beeps once for a continuous overspeed event. When off, repeats the beep every 10 seconds while overspeeding. Default: off.
- **Speak TTS speed camera warning** — Uses a spoken warning when approaching a speed camera instead of the standard first-stage camera alert sound. Default: on.
- **Test TTS output** — Tests the spoken camera warning when TTS warnings are enabled.
- **Only speak once when approaching speed camera** — Avoids the later repeated camera-warning stages when TTS is enabled. Default: off.
- **Select audio output channel** — Chooses the Android audio stream: Media (default), Notification, Alarm, Ring, System, or Navigation.

## TomTom API Key

- **Personal TomTom API key** — Saves the key used for TomTom speed-limit and speed-camera lookups. Default: empty (TomTom lookups are disabled). The Settings screen links to instructions for requesting a key.

TomTom speed-limit lookups are automatic rather than separately configurable: after the initial lookup, the app checks no more often than every 3 seconds and after more than 25 meters of movement. A TomTom reverse-geocoding request also requires speed above 20 km/h and a change to the OSM road. Other fallback network speed-limit lookups require a speed of at least 25 in the selected display unit.

## Download Speed Limit Databases

- **Download and install database** — Opens the database download page. Select the relevant countries and download the available speed-limit or speed-camera database files; SpeedAlert installs the downloaded archive.
- **Database download warning** — The text below the button explains how to select countries. Open a continent entry and choose countries; do not download the entire continent archive.

## GPS Logger

- **Autostart GPS recording when SpeedAlert service starts** — Starts a GPX recording whenever the service starts. Default: off.
- **Recording interval (seconds)** — Chooses how often a point is recorded: 1, 2, 3, 4, or 5 seconds. Default: 2 seconds. Shorter intervals record more points and use more storage; the screen notes that at 100 km/h the vehicle travels about 28 meters in one second.

## Advanced

- **Enable media broadcast** — Intended to control speed-update broadcasts containing speed, speed limit, overspeed status, and GPS accuracy. Default: on. The current service sends its package-restricted broadcast regardless of this switch, so changing it currently has no effect.
- **Start service on opening SpeedAlert** — Starts the driving service when the app opens. Default: off. Android location permission is required.
- **Minimize app** — Sends the app automatically to the background after the service is started automatically. This option is shown only when **Start service on opening SpeedAlert** is enabled. Default: off.
