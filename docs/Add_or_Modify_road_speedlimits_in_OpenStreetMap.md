# How to Add or Correct Speed Limits in OpenStreetMap

If a road has an incorrect speed limit in OpenStreetMap, or its speed limit is missing, you can easily correct it.

### 1. Open OpenStreetMap

1. Go to [www.openstreetmap.org](https://www.openstreetmap.org).
2. Navigate to the road you want to edit.
3. Click **Edit** and select the **iD editor**.

You need to register the first time. This is completely free and OpenStreetMap will not share your data with anyone. If you don't want to type your account/password every time, you can "check" the checkbox.

### 2. Select the Road

1. Click on the road segment you want to correct.
2. In the left-hand panel, look for the **Maxspeed** field.
3. If the field already exists, change it to the correct speed limit.
4. If it is missing, add it using the **Add field** option and select `maxspeed`.

### 3. Enter the Speed Limit

Enter the speed limit in km/h, without the unit.

Examples:
- `30` – 30 km/h
- `50` – 50 km/h
- `80` – 80 km/h
- `100` – 100 km/h

Make sure you enter the actual **legal** speed limit, not the speed at which traffic normally travels.

- If the speed limit differs between directions, use the appropriate directional tags (`maxspeed:forward` and `maxspeed:backward`) instead of a general `maxspeed` tag.
- If the speed limit changes on different parts of the same road, look at "[Splitting a road segment when speed limits change](#splitting-a-road-segment-when-speed-limits-change)"

### 4. Save Your Changes

1. Click **Save** in the top-right corner.
2. Enter a short description of your changes, for example: `Corrected missing speed limit`.
3. Click **Upload** to submit your changes.

### Important

- Only add or change speed limits when you have reliable information, such as official road signs or local traffic regulations.
- Do not guess speed limits.
- If a road has different speed limits along its length, select and edit only the relevant road segments.
- Changes are not immediately visible in every application using OpenStreetMap. Applications and databases may need time to update.

## Splitting a Road Segment When Speed Limits Change

If only part of a road has a different speed limit, you must split the road into separate segments. This ensures that each segment can have its own speed limit.

1. Select the road at the exact location where the speed limit changes.
2. Press **P** on your keyboard (or use the Split tool in the editor).
3. The road will be split into two separate segments at that point.
4. Repeat this at the location where the speed limit changes again, if necessary.
5. Select each resulting road segment individually and enter the correct speed limit in the **Maxspeed** field.

**Example:**

Imagine a road where the speed limit changes from 80 km/h to 50 km/h and then back to 80 km/h.

You need to split the road at both transition points, creating three separate segments:

- First segment: `maxspeed=80`
- Second segment: `maxspeed=50`
- Third segment: `maxspeed=80`

**Important:** Only split the road where the actual speed limit changes. Make sure the new split points correspond as closely as possible to the locations of the real traffic signs or legal speed-limit boundaries.

In the iD editor, the shortcut P is the easiest way to split a selected road at a point.

**Thank you for helping improve OpenStreetMap!**