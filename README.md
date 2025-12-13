# Soul Anchor
Soul Anchor is a paper plugin that implements 2 features from the game Rust.

The players entity always remains in the world. In normal game play when you join a server, your player entity spawns where you last were. When you disconnect your player entity despawns. This plugin changes this in that when you disconnect your player entity stays alive. Upon disconnecting, your player entity will be given a red name tag and will assume the sleeping pose. Other players can interact with your sleeping corpse by right clicking on you to roll you onto your front or back. They can also peek at your inventory & equipment to steal or give you items!

Respawning works differently by allowing the player to 'claim' a bed or an anchor as a respawn location. On death, the player will be given a list of their claimed respawn locations. After selecting one to respawn to a cooldown commences which must completely elapse before being able to use that respawn location again. 

## Features
* Persistent player entity regardless if they're online or offline
* Can peek and steal player entity when player is offline
* Multiple respawn locations with a configurable cooldown

## Installation
There is no installation for this type of application. Downloading the source code or release binary is all you need.

## Usage
1. Download and un-zip source code.
2. Compile using Paper API
3. Place it in your 'plugins' folder
4. Run your server

Alternatively;

1. Download the correct release for your server version in releases
2. Place it in your 'plugins' folder
3. Run your server

## Compatibility
The table below displays the compatibility between the plugin, Minecraft, and the Java version to run it.

* **SoulAnchor** = Version of SoulAnchor
* **Minecraft** = Version of Minecraft
* **Java** = Version of Java required to run this module with
* **Platform** = Supported platforms this plugin will run on (others may work but not tested)
* **Binary** = Name of the binary file for this version

**LavsVault** | **Minecraft** | **Java** | **Platform** | **Binary**
---------- | --------- | ---- | ---- | ----
1.0 | 1.21.10 | Java 21 | Paper | SoulAnchor-1.21.10-1.0.0.jar

## Version
v1.0

## Dependencies
* Paper API
* Paper server (or fork of paper)

## System Requirements
* Windows 10/11, Debain Linux (Other environments may work but not tested)
* Java 21 (or better)

## Contributors
* Laeven

## License
[GNU General Public v3.0](https://www.gnu.org/licenses/gpl-3.0.en.html)
