OdeClient (Fabric, Minecraft 1.21.11)

BUILD A JAR - pick ONE
  A) IntelliJ IDEA (JDK 21): open this folder, let Gradle import, run the "build" task.
  B) No install: make a free GitHub repo, upload ALL these files (including the
     .github folder), open the Actions tab, wait for "build" to finish, download the
     "OdeClient-jar" artifact and unzip it.
  The mod is build/libs/odeclient-1.0.0.jar

INSTALL (copy and paste)
  The logo is built into the jar and shows automatically on the main menu, the HUD and the mod list.
  1. Install Fabric Loader for 1.21.11 (launch the Fabric profile once).
  2. Put odeclient-1.0.0.jar AND Fabric API (1.21.11) in the mods folder.
  3. Join a world, press Right Shift (no other screen open).

MODULES
  HUD:    Watermark, Info HUD, Speed HUD, Direction HUD, Item Counter, Spotify HUD (Windows),
          Staff List, Keystrokes, Armor HUD, Module List
  Movement: Auto Sprint
  On first launch these are ON automatically: Watermark, Info HUD, Speed HUD, Direction HUD, Armor HUD, Module List
  Render: Fullbright
  World:  Base Finder
  Settings are saved to config/odeclient.json

COMMANDS
  /ode staff add <name> | remove <name> | list
  /ode bases clear

ADD YOUR OWN MODULE
  Copy modules/Fullbright.java, change name/logic, add it in ModuleManager.init().

If it does not show up, send logs/latest.log from your game folder.
