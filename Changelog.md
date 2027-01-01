## Changelog 2.10 (x-01-2027)

- Implement TomTom API lookups of speed limits and speed camera's. This requires a (free) Tomtom "My First API"key (See [here](./docs/Use_tomtom_key.md)). Lookup priority: tomtom API lookup (if key available) -> local Database (if installed), Overpass API lookup. Other fallback network speed-limit lookups remain gated below 25 in the selected display unit.
- Speed-limit fetching now uses a fixed 3-second interval and requires more than 25 meters of movement. TomTom reverse-geocoding is requested only above 20 km/h and only when the OSM way (OSM ID) changes.
- All speed camera lookups, Tomtom, local DB or else) are every 8 seconds or when moved more than 100 meters, and when driving over 25 kmh or 25 mph.
- Removed Setting of speed limit request interval and speed limit request data.
- Move all documentation for this app in the top-right "More" menu into its own sub-menu "Documents".
- Added a "Settings Explained" document to the website and App.
- All informational documents from the **More menu** were linking to my gihub repository. They are now available as internal documents.


**Changelog 2.9.1 (29-12-2026)**

- App and database update checks, now run at app startup and are repeated every 30 minutes. Before the app only checked at startup, but when the app starts when Android starts or "wakes up", WiFi (via hotspot) is not always up yet, so the app can't check.
- Call to navigation channel improved (for notifications).
- Fix: "Autostart on startup SpeedAlert" did not work on Android 16+.
- Fix: Restore setting to "minimize on starting SpeedAlert" (but only when "Start service on startup" is enabled).


**Changelog 2.9.0 (08-12-2026)**

- Added a vertical sign overlay. It is identical to the horizontal sign overlay but displays from top to bottom the speed sign, optionally the sound on/off icon and optionally the current speed.
- Updated Europe, Asia and Australia_Oceania databases to 202612 (only for continents with downloads)

**Changelog 2.8.0 (03-12-2026)**

- SpeedAlert is as of version 2.8 "self installing". When finding a new version (>2.8) SpeedAlert will ask you to download it. When updating from inside SpeedAlert, Android may first ask you to allow SpeedAlert to install apps from this source in system settings. Android will then show its normal installation confirmation; the update is not installed silently. Google Play Protect may also scan the APK separately.
- On the first launch after installation/update, SpeedAlert asks whether you want to view the changelog.

**Changelog 2.7.0 (01-12-2026)**

 - Added a warning under "Download speed limit databases" in the Menu -> Settings, being: "Do not tap on the "Downloads" icon below &lt;continent&gt;-&lt;YearMonth&gt;. Tap &lt;continent&gt;-&lt;YearMonth&gt; to open that continent and select the relevant countries. SpeedAlert can only install selected countries, not the entire continent ZIP".
 - Changed the sharing and delete options for GPX files. Now one combined button opening a screen showing your GPx files, allowing you to select one, multiple or all files and share them, share selection as zip or delete them. *Note*: Sharing to Gmail sometimes doesn't work, as in those cases no gpx or zip is attached. And then suddenly it works again. I don't know why.
  - Added menu entries to the top-right "more menu" with "Display Changelog" and "Database working explained". This will simply open the relevant pages in my github SpeedAlert repository.
  - Add another menu entry "Edit OSM speed limits" that links to the new document "[Add or Modify road speed limits in OpenStreetMap](https://github.com/hvdwolf/SpeedAlert/blob/main/docs/Add_or_Modify_road_speedlimits_in_OpenStreetMap.md)". It explains how you can add or modify a speed limit for a certain road in [OpenStreetMap](https://www.openstreetmap.org). Please do that and help making [OpenStreetMap](https://www.openstreetmap.org) even better.
  - (Finally) Fix many compilation warnings. Not a problem or bug, just "ugly".
  <br><br>

**Changelog 2.6.0 (22-11-2026)**

 - When new databases are discovered online, you now get a popup for those DBs with the options to: "Download and Install" and "Not now".
 - Fix: Copy of log file (Debug screen) failed after changing file paths in other code parts. Log file is now copied to (/storage/emulated/0/)Android/media/xyz.hvdw.speedalert/.
 - Fix: "Show all settings" was still a hard coded string.


**Changelog 2.5.1 (15-11-2026)**

 - Add option to do a manual update check on both app and databases. If the app is set to autostart AND minimize, the timing is sometimes such that the update warning for a possible database update is not displayed.
 - Remove "About", "Settings", "Debug screen" buttons from main screen. Replace with a top-right "More" menu vertical 3-dot image button. Behind this "More" menu you will now find "Settings", "Debug screen", "Check on Updates" (bullet 1) and "About".
 - Fix: Database updates for australia and oceania checked on "australia-oceania" instead of "australia_oceania".
 - Fix: Slow loading debug screen. For 2 hours driving time per day, it can grow from ~20MB to ~65MB in a month. I did read the entire logfile, which makes it slow above ~2-3MB, and very slow above ~10MB. Now the entire logfile is saved, but only up to 64Kb of the last lines is read. When the logfile exceeds 5MB, it will be emptied on next debug screen start (which will automatically fix it for users with huge log files).


**Changelog 2.5 (06-11-2026)**

 - **GPS Logger**: As GPS-position, time, speed, elevation are needed for the app and therefore readily available, it was very logical to implement a GPS Logger with a new Settings section.
      ![](https://github.com/hvdwolf/SpeedAlert/blob/main/images/Settings_gpx.png)
 - Added new buttons on the main screen to start/stop gps logging, and share and delete the recorded GPX files.
      ![](https://github.com/hvdwolf/SpeedAlert/blob/main/images/main_screen_2.5.png)
 - Correct Korean language ISO-identifier
 - Added Japanese language (**Big thanks to chihilock**)
 - Added mechanism that warns when a database update is available for countries installed on your device. It will show a non-blocking toast.
 - New database files created on 31 October (Europe) and 3 November (other regions)

**Note:** You can share the GPX files from the app, but if you want to be in control yourself, you can use a file manager. Everything is stored in the media folder accessible for everyone. The databases are installed on internal memory inside "Android/media/xyz.hvdw.speedalert"  ("/storage/emulated/0/Android/media/xyz.hvdw.speedalert").
The gpx files are in sub-folder "tracks".
![](https://github.com/hvdwolf/SpeedAlert/blob/main/images/speedalert_folder.jpg)


**Changelog 2.4 (25-10-2026)**

 - Resize text size when km/h or mph is 100 or above.
 - Option added to "Only speak once when approaching speed camera". (Settings -> Audio)
 - Fix no longer working "Info" (About) button.


**Changelog 2.3 (13 Apr 2026)**

**When you use databases and update to 2.2 or now to 2.3, you MUST update the databases to the April version(s) released with version 2.2**

* two new audio Settings: 
   1. Add option to speak a TTS voice message when approaching a speed camera or traffic light camera (*"Watch out. Speed or traffic light camera ahead."*, currently 14 languages supported). When you select this option, you will no longer hear the double speed-camera beep.
   2. Add Setting to select the output channel (media, navigation, ring, etcetera)
   * ![](https://github.com/hvdwolf/SpeedAlert/blob/main/images/NewAudioSettings.png)<br><br>


**Changelog 2.2 (08 Apr 2026)**

**When you use databases and update to 2.2, you MUST update the databases to the April version(s)**

 - **Databases changed and improved.** Add "Google encoded polylines". The app not only checks on the "bounding box", but also if the GPS coordinates are on or near the closest polyline (see explained in [Bounding boxes and Polylines](https://github.com/hvdwolf/SpeedAlert/blob/main/BoundingBoxes_vs_Polylines.md)). This to prevent errors with parallel roads. Also change the kotlin code. **This means that if you upgrade to 2.2 or higher, you must also update your databases**.
 - Overlay (text) scale sizes were from 60% to 180%. They are now from 50% to 300%.
 - Add speed camera "toast" again. It was called from main program but that doesn't function when in the background. It is now a temporary overlay as "toast", warning you. Text goes to red within 100 meters of camera. Text follows "scaling" options.
 - \[Settings\] Change "Don't show current speed" switch to a dropdown-spinner allowing to select "Show current speed", "Only show when overspeeding" and "Don’t show current speed".
 - \[Settings\] New switch: "Show units when displaying current speed (kmh or mph)". If you prefer to see the current speed, you can chose to append the units or only see the digits.
 - Add Australia-Oceania countries to list of downloadable databases. They were completely forgotten at first March creation/release.
 - Set typeface in overlay from bold to normal to make it look "sharper". Set normal speed text from "white" to green as "white" is hardly readable on a transparent background ranging from approx. 25-70%.

**Changelog 2.1 (01 Apr 2026)**

 - Due to a growing number of settings, the Settings screen has become pretty long and requires scrolling. Changed to CardView and grouped settings.
 - Create a new repository for the databases (SpeedAlert_Databases) to cleanly separate apk releases from database releases.
 - Settings screen in the "Speed Limit Fetching" section: Add option to download and install speed limit and camera databases (calls local browser). 
  - Fix minor rounding error in main screen GPS accuracy.
 - Option added to "Only beep once when overspeeding".
 - Add chosen speed and camera database to settings (if any), so it/they can be displayed with "Show All Settings" (Debug screen).
 - Add two bigger scales to text sizes in the overlay. Replace textual labels (..., smaller, default, bigger, ...) to range from 60% - 180%.



**Changelog 2.0 (20 Mar 2026)**

 - fix mph/kmh conversion (hopefully for the last time).
 - (fix) fallback should only be used (or grey sign/empty speed text) if no gps fix or speed limit was found. In 2 latest versions, fallback always ran (due to "race condition"). Also GPS fix time out was too short (when compared to Google Maps / Waze).
 - Add button in Debug screen to list all settings used in the program (in case of errors)
 - Add option for local speed limit databases. See [Local DataBases](./LocalDatabases.md). This works much faster and more reliable than an internet call, provided the road has speed tags. The databases themselves can be found under [this github release page](https://github.com/hvdwolf/SpeedAlert_Databases/tags).
 - Add option for local speed camera databases (note: speed cameras only work with local database). See [Local DataBases](./LocalDatabases.md). The databases themselves can be found under [this github release page](https://github.com/hvdwolf/SpeedAlert_Databases/tags).
 - Replace mp3 sounds with coded sounds to prevent latency.
 - Add a setting to hide/display speaker mute button in overlay (the one that can be tapped to mute/unmute).
 - Make camera alert toast resizable like text in overlay.


**Changelog 1.9 (08 Mar 2026)**

 - Fix (again, sorry) kmh/mph and mph fallback.
 - Give background an option to go from solid to fully transparent in all overlay modes. This is a live setting and will be applied once the "main loop" has done its gps and speed limit lookup.
 - Scale the road sign size equally with the text size.
 - Add "tap" action to both text and speed sign overlay: tap to mute/unmute the beep. The overlay will also show a small status speaker icon. You do not need to tap the small speaker icon. The entire overlay is "tap sensitive". Upon "tap" also a small toast (floating popup) wil be displayed indicating the status. *Note: If using high transparency values, the speaker icon will hardly be visible on a white background.*
 - Optimize calls to Overpass. Some of the latest versions hardly returned results. This was due to the fact that the function was called too often and we got blocked by the Overpass server(s) (like mentioned some time ago: These are open-source servers and quite easily overloaded). The calls have now been optimized (not up to 5x per second) and the 5 Overpass servers are now shuffled and randomized before every call, to make sure that we not always start with the first and overload it.
 - Removed one Overpass server as it was stopped end of 2025, thereby only giving errors.
 - "Beep" sound: I used the notification channel, which doesn't work with FYT/DuDu builtin FM app and Media player as FYT uses it's own audio stack. Then I tried to use the alarm sound channel (after all it is an alarm to warn the user), but FYT blocks the alarm stream totally. So now I use the navigation stream just like Google Maps/Waze and other nav apps are doing.


**Changelog 1.8.1 (02 Mar 2026)**

- Fix regression bug in kmh/mph.
- Fallback speeds GB/US on file are in mph, but considered by the code as kmh and therefore converted incorrectly to mph (which is not necessary). Convert GB/US to kmh  and make file "kmh only" and do indeed convert to mph, as that's so much simpler for only 2 countries than adapting the code and giving all 27 fallbacks (currently) an identifier.
- Fix  "dead" switch for "Use country fallback speed when no maxspeed tag". Switch listener was missing.
- Debug screen updates far too often. Use buffering and "once per second" gui writing to prevent ANRs (Application Not Responding)


**Changelog 1.8 (01 Mar 2026)**

- Make country fallback speeds an option: Currently if the app can't get a max speed tag for the road, it will use a country fallback (city/urban, rural, divided and motorway). That sometimes gives weird max. speeds. Sometimes too high, sometimes too low. The first is of course undesirable as you might get a ticket for overspeeding.  In some countries it might be better not to use them -> so make it an option.
- Add option for a road sign speed limit.<br>![speedsign_night](./images/Speedsign_night.jpg)
- When the option for road sign has been chosen, a second option appears to only show the speed sign and not the current speed.<br>![setting speedsign only](./images/Setting_speedsign_only.png)<br>![speedsign only](images/SpeedSign_only.png)

**Changelog V1.7 (22 Feb 2026)**

 - Currently the app simply measures every 4 seconds. In this version added options to influence the performance: 
   - Minimum Distance option (0m, 10m, 25m, 50m)
   - Interval: 2 seconds (4–8 MB/hour), 4 seconds (2–4 MB/hour), 8 seconds (1–2 MB/hour)
 - When you select "Start service on opening app", you now have a second switch to minimize the app (after starting the service).
 - Add a "checkForNewVersion" at startup with a dialog: "A newer version X.Y is available. Open download page?"  _(Of course this will only start working as of next release)_
 - Add Portuguese, Korean, simplified Chinese (China) and tradional Chinese (Taiwan) language.


**Changelog V1.6 (18 Feb 2026)**

**Use hybrid form of location positioning:**
In version 1.5, I switched from locationmanager to FusedLocationProviderClient, which is supposed to be the way forward on Android 14/15/16, but it gives away a lot of control.

- If Android "thinks" you do not need GPS, you do not get GPS.
- If Android "thinks" that  WiFi/cell (A-GPS) location is good enough, you don't get GPS.
- And you need to very strict use "ignore battery optimization".

In these cases you see "no GPS" or very bad accuracy.

Locationmanager uses only GPS (GNSS) and is faster. Only in cities with high buildings, FusedLocationProviderClient can combine a bad GPS signal with a not so accurate GPS/cell signal and thereby improve the position.

So I switched back to locationmanager that will continue to function till Android 17, with fallback to FusedLocationProviderClient if for some reason the locationmanager functionality does not deleiver a valid GPS signal.

**Changelog V1.5 (16 Feb 2026)**

- Fix crash on startup of app on (real) Android 14/15/16.
- Switch from LocationManager and LocationListener (Android 13 and down) to Android 14+ FusedLocationProviderClient.
- Add country speedlimit fallbacks for a number of countries. Currently: NL, BE, DE, FR, GB, DK, RU, PL, UA, IL, NO, SE, IT, ES, PT, US (in general, no state specifics), VN, KR, JP, TR, BR, AU, CA, IE, CN, IN, TW. This will use the country defaults when the road has no speed limit tag. As this is a ["data source code"](https://github.com/hvdwolf/SpeedAlert/blob/main/app/src/main/java/xyz/hvdw/speedalert/CountrySpeedFallbacks.kt) file, your country can easily be added when it is missing.

**Changelog V1.4 (15 Feb 2026)**

- Add switch in Settings to start service on start of SpeedAlert.
- With regard to the Beep: Replace mediaplayer use for soundpool. This should not interfere with (BT) music and is also lighter on resources.

**Changelog V1.3  (14 Feb 2026)**

- Fix: return of mph/kmh switch with "Read this!" button. What does it do:
  - SpeedAlert can convert both GPS speed and road speed limits.
  - If you drive in a km/h country but prefer mph, both values are converted.
  - If you drive in an mph country but prefer km/h, both values are converted.
  - If your preference matches the country, no conversion is done.
  - This ensures the display always matches your chosen unit.
 - Bring all the settings to a separate Settings screen.
 - Add an About button with alertdialog.
 - Button colors did not switch to night mode. Now they do.
 - Do some further AI translations of strings added after V1.0

**Changelog V1.2  (13 Feb 2026)**

- Add volume slider to decrease "beep" volume.
- Play beep immediately and then only every 10 seconds on continuous overspeeding.
- Make "Day" background from pure white to light grey.
- Move speed lookup test to Debug screen
- Move check overlay permission to debug screen
- Overlay text:
  - Make white "normal" text follow day-night mode as well (day-> white; night -> grey)
  - Make a slider to reduce text brightness in the overlay from pure white to very dim.
  - Make a slider to change overlay text in 5 steps: smallest, smaller, default, bigger, biggest.
- Completely remove kmh / mph switch. It was used for speed conversions, but that is nonsence. "mph countries"  (United States, United Kingdom, Liberia, Myanmar, Bahamas, Belize, Cayman Islands) have road speeds already in mph.  No conversion necessary. Only use the nominatim country identifier and inside an mph country only change the extension: 50 kmh or 50 mph.
- Switch to dynamic speedlimit radius depending on GPS accuracy to increase "get_speed_limit". The higher the GPS accuracy, the smaller the search circle to prevent mismatches (GPS accuracy <= 2.5m -> r=10m;  gps acc <= 5m  -> r=15m;  gps acc <=10m -> r=20m; else r=25m)


**Changelog V1.1  (10 Feb 2026)**

- Add kmh (default) to mph switch.
- Add overspeed tolerance slider with percentage and real speed (kmh or mph) switch. The overlay will still turn red when overspeeding, but the alarm "beep-beep-beep" will only trigger on overspeed setting (percentage or kmh/mph).
- Overlay can now be dragged anywhere on screen and it remembers its position.
- Change Kalman filter: This is used to smoothen "spikes" in the GPS chip measurements.
  1.  The GPS chips in Chinese head units are not that good, but the chip in the Dudu7 is very good. So the accuracy tolerance in the code has been decreased (less miss-matches on parallel roads, viaducts/crossovers, etcetera)
  2.  The Kalman filter has been set from "conservative" to "aggressive" (Google Maps settings). Speed changes will be reflected immediately and no longer be "smoothened" out.
- GPS-location and "get_speed_limit" ran sequentially in one loop. GPS location is immediate (200ms), but internet speed limit call can take up to max. 10 seconds, which suspends also speed updates in the overlay. They now run in their own parallel co-routines/threads.
- Move Debug scrollview (debug log) and the copy/share/empty buttons to a separate Debug screen via the new "Debug Screen" button.

**Changelog V1.0  (8 Feb 2026)**

A simple tool that uses an overlay to display speed and max speed and plays an alarm sound when you exceed the speed limit.<br>
See the [Readme](https://github.com/hvdwolf/SpeedAlert/blob/main/README.md).
