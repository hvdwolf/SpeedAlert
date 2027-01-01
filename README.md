# Speed Alert
![logo](./images/logo.png)  

### Speed Alert is a tool that:
* Shows an overlay with the speed limit for that road (when a limit is available for that road).
* Can do that by internet calls or via a downloaded speed database for your country (downloadable from within the app).
* Can simultaneously show your current speed
    * constantly
    * only when overspeeding
    * or not at all
* Will switch the text to red when overspeeding.
* Will sound a 3-tone beep when overspeeding (can be muted when set to 0% volume)
* Upon approaching a speed camera or traffic light camera, will:
     * display a toast
     * sound a two-tone beep or speak a TTS warning "Watch out. Speed or traffic light camera ahead." *(currently 15 languages supported)*
* Allows the overlay to be dragged and dropped anywhere on the screen.
* Allows you to specify a font size from small to (very) big. The background, sign or rounded square, will size with it.
* Allows you to specify the transparency of the background from 100% solid to 0% full transparency (values 255 - 0).

## Speed Limits can be retrieved in 3 ways:
- Overpass network API calls from OpenStreetMap (quickly overloaded).
- From on device local databases (downloadable from within the app) from OpenStreetMap data. For Local Databases [Read This](https://github.com/hvdwolf/SpeedAlert/blob/main/docs/LocalDatabases.md).
- From TomTom using network API calls. This requires a (free) TomTom "My First API key". Read the [HowTo](https://github.com/hvdwolf/SpeedAlert/blob/main/docs/Use_tomtom_key.md)

## Speed camera's can be retrieved in 2 ways:
- From on device local databases (downloadable from within the app) from OpenStreetMap data. For Local Databases [Read This](https://github.com/hvdwolf/SpeedAlert/blob/main/docs/LocalDatabases.md).
- From TomTom using network API calls. This requires a (free) TomTom "My First API key". Read the [HowTo](https://github.com/hvdwolf/SpeedAlert/blob/main/docs/Use_tomtom_key.md)


### OpenStreetMap Data (Overpass or local Databases)
SpeedAlert can work without a database and only use GPS and internet Overpass for max speed limits, but downloading a database is highly recommended as the [Overpass API](https://wiki.openstreetmap.org/wiki/Overpass_API) internet servers from [OpenStreetMap](https://openstreetmap.org) are quickly overloaded.  To detect speed cameras you absolutely need to download the speed-camera database.  
Both types of databases can be downloaded from within the app. Working this way you work completely open-source using open-source coding and data. The local databases work much faster and more reliable than the Overpass internet calls.
Note that this app will only work if the GPS location is accurate and the road has assigned speed limits in the [OpenStreetMap](https://openstreetmap.org) database, but it will work world-wide as long as the street has an assigned speed limit.    

### TomTom API lookups
Using a Tomtom API key is another way to retrieve data and is in all honesty, the most complete data source when it comes to speed limits and speed camera's. But TomTom is not open-source although you can use a free "My First API" key.

**Legal Disclaimer:** It is not allowed to use speed camera databases in several countries. Despite the fact that the databases for these countries might be downloadable, you are the only person responsible for installing them.  You are not allowed to used speed camera warnings and data in the following countries: Germany, Switserland, Liechtenstein, Turkey, Cyprus, Macedonia, Bosnia-Herzegovina, Ireland and slovakia. Note also that some countries have "limitations" where and how you are allowed to use them.

### Note: You use this app entirely at your own risk. I am not responsible for incorrect functioning or incorrect use of the app. All responsibility for use, or incorrect use, lies entirely with you! Always follow the specified (temporary) speed limits and drive responsibly. Only use speed camera databases in countries where it is allowed.

**This app does not collect, store or share any personal information. It is 100% privacy friendly.**

## Requirements
Working GPS and working network connection to retrieve the online speed limit data. It doesn't matter whether you have a hot-spot via your phone or a SIM in your unit, just as long as you have a working internet connection.  
When using local databases you do not need an internet connection apart from app installs and updates, and database installs and updates. This can be done manually, but is by far not as user-friendly as doing it from the app.

## Required permissions
 - Background location - The app (Android) will ask: "Allow all the time", "Allow only when using the app", "Ask every time", "Deny". You need to select "Allow all the time", as the app needs to be able to run in the background. This means it can use background location as long as the app runs (not as long as your system runs). *Note that on some Android versions, you can only set this "Allow all the time" on second start of the apk.*
 - Overlay permission
 - Notification permission
 - Ignore Battery optimization (especially on Android 14/15/16)

## Settings Explained
This links to the [Settings Explained](https://github.com/hvdwolf/SpeedAlert/blob/main/Settings_Explained.md) document. This document is also available in the App under **More -> Documents**.

## Installation
Just download the apk from [Github](https://github.com/hvdwolf/SpeedAlert/releases/latest) and then side-load the application from your file manager.  
SpeedAlert is as of version 2.8 "self installing". When finding a new version, SpeedAlert will ask you to download it. When updating from inside SpeedAlert, Android may first ask you to allow SpeedAlert to install apps from this source in system settings. Android will then show its normal installation confirmation; the update is not installed silently. Google Play Protect may also scan the APK separately. On the first launch after installation, SpeedAlert asks whether you want to view the changelog.  (Note: When Google asks you to scan the app, then do so. My app is signed and should be absolutely secure and OK, but we live in dangerous times).  
If you have installed databases, they will also auto-update from within the app as of version 2.9.0.

## Releases
The releases are done via [my github](https://github.com/hvdwolf/SpeedAlert/releases/latest).  
The app should run on Android 10 to 16, but I only tested on my DuDu7 running Android 13/SDK33, on my Android emulator on Android 13 and on my Samsung S22 Ultra running Android 16.  
*(Technically it should also run on mtcd/mtce type units, all fyt units, all QCM6125/QCM6490 (Joying) units and TS10/TS18 units, and actually any Android device/phone as of Android 10+)*

## Translations
I used MS CoPilot and Claude to do an automatic translation of the strings. The default language is (US) English. Other abbreviated languages are (so far): us, de, es, fr, it, ja, ko, nl, pl, pt, ru, uk, zh-rCN and zh-rTW.  
If you want to have it in your own language, you need to download the [strings.xml](https://github.com/hvdwolf/SpeedAlert/blob/branch/main/app/src/main/res/values/strings.xml), and translate it (note the multi-line disclaimer and the dialog_fyt_message) and send it back to me. A good advice might be to select and copy the entire text and tell chatgpt, ms copilot, gemini, claude, duck.ai or whatever AI tool to "translate the following strings.xml to *my language*"  and then copy the text behind it. It saves you a lot of typing. Only some correcting if necessary.  
If you think your language is badly translated, download the strings.xml from your country folder [values-xx](https://github.com/hvdwolf/SpeedAlert/src/branch/main/app/src/main/res) and improve the translation, and in case of unclear translations, also download the US English version to compare. _(I think it did a pretty nice job for my own Dutch language. I only needed to change 1 string)_

<HR>

Copyleft 2026-2027 Harry van der Wolf (surfer63), MIT License.  

## MIT License
Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```