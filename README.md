# Project: UNKNOWN (Milestone 2)
Minecraft 1.21.11, Fabric, Java 21.

**Status: written but never compiled or run.**

## Setup on macOS
1. Install Java 21: download the Temurin 21 `.pkg` from https://adoptium.net
2. Go to https://fabricmc.net/develop/template, choose Minecraft 1.21.11, download and unzip.
   You only need it for the Gradle "wrapper" (the tool that builds the project).
3. Copy the file `gradlew` and the folder `gradle` from that template into this `projectunknown` folder.
4. Open Terminal, type `cd ` (with a space), drag this folder onto the window, press Return.
5. Run:

       chmod +x gradlew
       ./gradlew runClient

The first run downloads Minecraft and can take several minutes.

If Gradle complains about its version, open `gradle/wrapper/gradle-wrapper.properties`.
The Gradle version there must be 9.4 or newer.

## Test checklist
- [ ] The log says `Project: UNKNOWN loaded`
- [ ] In a world, pressing U opens the terminal
- [ ] All ten tabs switch
- [ ] Dashboard shows world, position, time and activity log
- [ ] Esc closes it
- [ ] Changing the key in Options > Controls works

## Build the mod JAR
`./gradlew build`, then look in `build/libs/` (use the jar without `sources` in its name).
Installing it needs Fabric Loader and Fabric API for 1.21.11.

## Where things are
- `src/main/java`: shared and server code (permissions, networking)
- `src/client/java`: keybind and screens
- `gradle.properties`: version numbers
