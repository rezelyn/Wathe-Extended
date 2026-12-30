# Changelog

> [!NOTE]
> All notable changes to this project will be documented in this file. Changelogs from version
> [stable-3.5.132](#stable-35132---sep-3-2026) onward also document changes made to the modpack. <br>
> *The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres
> to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).*

## [Unreleased]

### Added

- New modifiers: *(more information in-game)*
    - **Haunted** (@Albarnie)
        - **Voices Maximum Audible Distance Multiplier** (Default: 50%)
          - *Multiplier for how far away dead players can be heard.*
        - **Allow Killers To Haunt** (Default: Enabled)
          - *Whether dead killers and other non-innocent players can be heard.*
- New role options:
    - **Necromancer**
        - **Ability cooldown** (Default: 180s)
          - *How long the Necromancer must wait after reviving a player.*
    - **Avaricious**
        - **Ability cooldown** (Default: 60s)
          - *How long the Avaricious must wait after using Pickpocket.*
        - **Ability range** (Default: 5.5)
          - *The radius in blocks in which players are counted for Pickpocket.*
        - **Base Income** (Default: 30)
          - *The default amount of coins the Avaricious gains per player within the effective range.*
        - **Income Multiplier** (Default: 0.5)
          - *How much the default multiplier (1x) increases as fewer innocents remain alive.*
    - **Physician**
        - **Self Heal** (Default: Enabled)
          - *Choose whether the Physician can cure themselves from poison. Self-healing doubles the configured Medical Kit cooldown.*
    - **Thief**
        - **Ability cooldown** (Default: 90s)
          - *How long the Thief must wait after stealing an item. Failed attempts apply half of this cooldown.*
- New ability tips HUD:
    - **Necromancer**
        - Shows available revives count
        - Displays cooldown & ready states
    - **Detective**
        - Displays cooldown & ready states
    - **Judge**
        - Displays required price
        - Displays cooldown & ready states
    - **Swapper**
        - Displays cooldown & ready states
    - **Voodoo**
        - Displays cooldown & ready states
        - Displays the currently selected player
    - **Vulture**
        - Shows bodies eaten count
        - Displays cooldown & ready states
- New configurable options:
    - **Trap Visibility** (Default: Enabled)
      - *Traps (Role Mine & Capture Device) are now visible to everyone by default. When disabled, they are hidden from everyone, even their owner.*
    - **Reset Template Area** map variable (#129)
- New pride drinks (requires [WathExtras](https://modrinth.com/mod/wathextras) to be installed):
    - *Ace of Shades* (Asexual)
    - *Passionfruit Ring* (Intersex)
- New custom username prefixes for OP players:
    - Permission level 1-2 have the "HOST" prefix
    - Permission level 3-4 have the "ADMIN" prefix
- New "Streamer Mode" client option, adds a "LIVE" prefix to your username to let other players know that you're livestreaming
- New spectator highlights when using Instinct, the same for every dead player regardless of the role they had:
    - Living players are highlighted in their role color
    - Dead bodies are highlighted in dark red
    - Items and miscelanious stuff are highlighted in orange
- New spatialized audio cues:
    - Abilities that play a sound on activation can now be heard by anyone near the player using them. This can be configured per role that has audio cues, and is subject to the "Suppress Ability Effects" option
    - Guidebook interaction sounds can now be heard by nearby players
    - New audio cues for the **Physician**'s poison alert and the **Arsonist**'s doused notification, only heard by the notified player
    - The **Vulture**, **Thief** and **Arsonist** abilities are now part of these audio cues
    - Trap activation beeps are now played spatially, at the position where the trap is placed
- Username and pronouns labels next to Simple Voice Chat's group icons
- "Killer Exclusive" notice on killer-only modifier entries in the Guidebook
- Version check when joining a server, players whose Wathe: Extended version differs from the server are now denied with a message telling them which version to install
- Spectators-only chat, dead players can now send chat messages that are only shown to other spectators
- Veil support and dependency (WIP)

### Changed

- Changed some configuration screen option controllers, mostly enum cycles to enum dropdowns for accessibility purposes
- Prone keybind now has a 1s cooldown in Toggle mode to prevent spamming
- Role abilities & HUD tips improvements:
    - Now show the remaining cooldown or required coin price above a "Not Ready" label
    - Abilities that require specific conditions to be triggered stay gray until their conditions are met, then turn green
    - The **Detective** ability now uses <kbd>RMB</kbd> instead of the default ability key, making it similar to the **Thief**, **Necromancer** and **Vulture** abilities
- *Revolvers* no longer drop after shooting at players having a ***Defense Shield*** or at the **Cook**'s *Pan*
- Players in *Psycho Mode* can no longer buy anything in the shop until it ends
- Sounds improvements:
    - Gunshots, *Firecrackers* and *Grenades* are now directional, and can be heard from up to 40 blocks
    - Shield breaks are now corectly directional and played at the victim's position, for the victim and anyone within 16 blocks
    - Players near the **Dreamer** can now hear an imprinted player being teleported to them
    - The **Bodymaker**'s fake *Knife* and *Bat* kills now play their matching sounds and can be heard by nearby players
    - Plushies sounds now play at the same pitch and volume for everyone
- Reworked **Avaricious** role:
    - Use the ability key to activate ***Pickpocket*** and earn coins for each nearby living innocent
    - The income increases as fewer innocents remain alive. At the default settings, each nearby innocent pays **30 coins** while more than 2/3 of the starting innocents are alive, **45 coins** at or below 2/3, and **60 coins** at or below 1/3
    - New ability HUD replaces the action-bar timer with the bound key and remaining cooldown
- OreLib now fully handles saving client and server settings and keeping gameplay settings in sync. Players receive them on join and whenever an OP player changes them
- Guidebook entries now update while the screen is open
- Player row page controls are now hidden when there is only one page, and arrows textures are now using the player's role color
- Roleplay Items are now all disabled by default
- Temporarily disabled the Ultra Performance Mode option inside the configuration screen, as it currently doesn't work properly
- Merged Wathe: Extended commands into Wathe's commands:
    - Moved `lobbyArea` and `readyAreaSpawnPosition` setters to `/wathe:mapVariables set`
    - Moved the RTP controls under `/wathe:gameSettings rtp`
- `/pronouns` command can now be executed through the console
- Out of bounds items now only return to the nearest eligible player or body inside the play area. When no destination is available, the item stays in place for a later check
- Spectators no longer see the transparent heads and nametags of other spectators
- `LICENSE.md` now covers the mod, OreLib and the modpack separately
- Updated Gradle to `9.9.4`

### Removed

- Wathe: Extended game configuration commands, in favor of the configuration screen options
- Redundant methods and unused public entry points (may break mods that depended on them!)

### Fixed

- **Licensed Villain** triggering **Jester** psychosis instead of killing them on sight (#122)
- Players joining mid-round not being placed at the spectator spawn point and added to the spectators' voice chat group (#123)
- Dead players staying in the spectators' voice chat group after being revived (or when switching gamemode)
- Players briefly seeing inside each other's heads when swapped by the **Swapper** (#124)
- Sleeping players staying asleep after getting swapped by the **Swapper** and returning to the bed position when waking up
- Players revived by the **Necromancer** briefly appearing where they were spectating before reappearing at their body (#124)
- Dead players appearing in player pickers: (#125)
    - **Guesser**
    - **Voodoo** (including the previously selected Voodoo Doll)
    - **Judge** (who could also use their ability on them)
- **Guesser** player picker missing its labels, pagination system and role picker list for the **Necromancer** when its shop is disabled
- Civilian Guessers not being able to guess killer roles
- **Voodoo** player picker row not using its custom colored slot textures
- Various wrong defaults and broken options in the configuration screen
- Ability tips not being properly hidden when the "Show HUD" option is disabled and when spectating
- *Pan* held in the main hand & active ***Defense Shield*** not blocking incoming shots
- **Allergic**'s shield not protecting them from their own allergic poisoning
- Players briefly receiving **Lovers** at round start before it switched to someone else when **Forbidden Lovers** triggered
- **Forbidden Lovers** being able to win without being the last two players alive, regardless of the regular **Lovers** win condition settings
- Potion effect particles being visible, they are now completely hidden
- **Starstruck** ability particles showing for dead players
- Dream Imprint sound playing when the Imprint Notification option was disabled or when Suppress Ability Effects was enabled
- **Dreamer** seeing the "Player has left a mark on you" action-bar tip, only the imprinted player sees it now
- **Dreamer** being assigned the **Stealthy** modifier
- **Dreamer**, **Infected** and **Awesome Binglus** not being able to use or see highlighted players through walls when spectating
- Spectators seeing different highlight colors depending on the role they had, such as **Jester** seeing every player in pink
- *Dream Imprint* not teleporting imprinted players to the **Dreamer** while they are in *Psycho Mode*
- Purchasing *Psycho Mode* with a full hotbar putting it on cooldown and deducting coins, even though the purchase failed
- *Psycho Mode* staying active on clients after the player was killed
- Incorrect item entries in the Guidebook for some specific roles
- Guidebook screen size on narrow screens
- Players being able to pick up multiple food and drink items from platters/trays at once, including items from starting loadouts or shop purchases
- **Phantom** username (and pronouns) being visible to other players while being invisible
- **Amnesiac** inheriting the real role of a fake body instead of the fake role set by the **Bodymaker**
- **Initiate**'s *Knife* not being removed after converting to **Amnesiac**
- Role announcement showing the wrong role after a conversion, or being shown to players who just died
- Custom item prices and cooldowns not applying to newly converted killers
- **Amnesiac** & **Vulture** not receiving a *Phone* upon turning into a killer while a **Hacker** is in play
- Dead players receiving the **Hacker**'s cooldown refresh notifications and sounds
- Players not hearing the *Knife*, *Hunting Knife* and *Pan* hits they receive
- *Bat* hits not registering when fully charged, because of lag, after swinging at a block or with a dead body in the way
- Knives stabs not registering at the edge of their range, on stairs or against moving players
- Knives stabs still killing after the attacker died, or being used up on players who just died
- Dead players being able to shoot their *Derringer*
- Shooters being punished for shooting an innocent who just died
- *Revolver* being duplicated or losing its supporter skin when dropped after shooting an innocent, and the *Derringer* disappearing from the shooter's inventory
- Sound Physics Remastered echoes being cut off on servers that do not have it installed
- Configured time bonus being applied on blocked hits, repeated hits on spectators and killer deaths. It is now applied once, when a civilian dies
- **Taxed** counting absorbed or otherwise unsuccessful kill attempts towards the tax threshold
- Players leaving the ready area after the horn rang or auto-start triggered still being randomly teleported into the game. Their teleportation is now canceled and they are counted as spectators
- Last Stand being canceled when the targeted player disconnects. The countdown now keeps going while they are offline, and rejoining restores the remaining time or resolves the pending death
- *Knife* and *Revolver* skin tooltips being suppressed
- Held item tooltips not fading out after 5 seconds
- Conductor's key and *Medical Kit* disguises counting every player on the server instead of only the current players count at the start of a round
- Various audio cues being played twice instead of once
- Perspective keybind not being available to creative/spectator players while a game is active, resulting in some players being stuck in third-person while spectating
- Certain block interactions not working as intended when World Protection was on (such as opening doors with placeable items in hand)

## [4.0.0-h1.4] - TBD

<!-- THIS IS THE CHANGELOG FOR THE STABLE RELEASE, IT CONTAINS RELEVANT ENTRIES FROM PRE-RELEASES AND SHOULD BE UPDATED ALONGSIDE BETA RELEASES -->

> [!WARNING]
> **This update will break older instances of the modpack!**
> A fresh installation of the modpack is required, for both clients and dedicated servers.
> Client and server configurations and presets from prior versions are not compatible.

### Added

- New configuration screen:
    - **Migrated the configuration screen from YetAnotherConfigLib to OreLib.**
    - Players can edit their personal settings under **Client**. Server operators also have access to **Game**, **Map**, **Items**, **Roles**, and **Modifiers**.
    - Replaced the custom preset screens with OreLib's preset manager. Operators can save, load, overwrite, and delete server presets. Entering a name and description and pressing **Save** submits the preset immediately. Server presets capture the currently applied settings, so apply pending edits first if they belong in the preset.
    - OreLib now handles saving client and server settings and keeping gameplay settings in sync. Players receive them on join and whenever an OP player changes them.
- New modifiers: *(more information in-game)*
    - **Haunted** (@Albarnie)
        - **Voices Maximum Audible Distance Multiplier** (Default: 50%)
          - *Multiplier for how far away dead players can be heard.*
        - **Allow Killers To Haunt** (Default: Enabled)
          - *Whether dead killers and other non-innocent players can be heard.*
- New role options:
    - **Dreamer**
        - **Imprint notification** (Default: Enabled)
          - *Displays a message in the action bar whenever a player is imprinted by the Dreamer.*
    - **Arsonist**
        - **Doused notification** (Default: Enabled)
          - *Displays a message in the action bar whenever a player is doused by the Arsonist.*
        - **Doused notification delay** (Default: 10s)
          - *Sets how long to wait before the message is sent to the doused player.*
    - **Physician** (#63)
        - **Medical Kit Visible Player Count** (Default: 10)
          - *Sets the minimum number of players required for the Medical Kit to look like a Medical Kit instead of a Lockpick.*
        - **Hide Death Info** (Default: Disabled)
          - *Enables or disables the Physician's Autopsy ability, hiding the death reason and time of death when looking at a dead body.*
        - **Self Heal** (Default: Enabled)
          - *Choose whether the Physician can cure themselves from poison. Self-healing doubles the configured Medical Kit cooldown.*
    - **Amnesiac**
        - **Keeps the game going** (Default: Enabled)
          - *When enabled, the game won't end while the Amnesiac is still alive, meaning the Amnesiac can still pick a role even after all Killers are dead.*
    - **Avaricious**
        - **Ability cooldown** (Default: 60s)
          - *How long the Avaricious must wait after using Pickpocket.*
        - **Ability range** (Default: 5.5)
          - *The radius in blocks in which players are counted for Pickpocket.*
        - **Base Income** (Default: 30)
          - *The default amount of coins the Avaricious gains per player within the effective range.*
        - **Income Multiplier** (Default: 0.5)
          - *How much the default multiplier (1x) increases as fewer innocents remain alive.*
    - **Necromancer**
        - **Ability cooldown** (Default: 180s)
          - *How long the Necromancer must wait after reviving a player.*
- New configurable options:
    - **Prevent sprinting while depressed** (Default: Enabled)
    - **Disable role abilities while depressed** after a configurable delay in seconds (Default: Enabled, 0s)
    - **Per role/modifiers appearance chance percentage** (@Albarnie)
    - **Trap Visibility** (Default: Enabled)
      - *Traps (Role Mine & Capture Device) are now visible to everyone by default. When disabled, they are hidden from everyone, even their owner.*
    - **Reset Template Area** map variable (#129)
- New ability tips HUD:
    - **Necromancer**
        - Shows available revives count
        - Displays cooldown & ready states
    - **Detective**
        - Displays cooldown & ready states
    - **Judge**
        - Displays required price
        - Displays cooldown & ready states
    - **Swapper**
        - Displays cooldown & ready states
    - **Voodoo**
        - Displays cooldown & ready states
        - Displays the currently selected player
- New proning mechanic, allowing players to crawl on the ground with the <kbd>C</kbd> key, with a configurable keybind option to switch between **Hold** and **Toggle** modes (Default: Toggle)
- New unified player name renderer, replacing the separate Wathe and HarpyModLoader name overlays:
    - Spectators can see the current role, modifier(s), player name, pronouns, Killer Cohort label, and some role/modifier-specific labels, all in one shared adaptive overlay
- New inventory ability row pagination system
    - Instead of splitting player picker rows into multiple lines, rows now fold into multiple pages when there are more than 12 players, keeping them on a single line. This should fix rows going off-screen, notably the **Guesser** player picker row
- New creative item:
    - **Copy Position** (@yoy333)
        - Left-click to switch between point and box modes
        - Right-click to copy positions to the clipboard for easy pasting into configs
- New pride drinks (requires [WathExtras](https://modrinth.com/mod/wathextras) to be installed):
    - *Ace of Shades* (Asexual)
    - *Passionfruit Ring* (Intersex)
- New plushies (they're mostly my friends who are helping me on the mod :3)
- New custom username prefixes for OP players:
    - Permission level 1-2 have the "HOST" prefix
    - Permission level 3-4 have the "ADMIN" prefix
- New "Streamer Mode" client option, adds a "LIVE" prefix to your username to let other players know that you're livestreaming
- New spectator highlights when using Instinct, the same for every dead player regardless of the role they had:
    - Living players are highlighted in their role color
    - Dead bodies are highlighted in dark red
    - Items and miscelanious stuff are highlighted in orange
- New spatialized audio cues:
    - Abilities that play a sound on activation can now be heard by anyone near the player using them. This can be configured per role that has audio cues, and is subject to the "Suppress Ability Effects" option
    - Guidebook interaction sounds can now be heard by nearby players
    - New audio cues for the **Physician**'s poison alert and the **Arsonist**'s doused notification, only heard by the notified player
    - The **Vulture**, **Thief** and **Arsonist** abilities are now part of these audio cues
    - Trap activation beeps are now played spatially, at the position where the trap is placed
- Username and pronouns labels next to Simple Voice Chat's group icons
- "Killer Exclusive" notice on killer-only modifier entries in the Guidebook
- Version check when joining a server, players whose Wathe: Extended version differs from the server are now kicked with a message telling them which version to install
- Spectators-only chat, dead players can now send chat messages that are only shown to other spectators
- Wathe-themed textures for Simple Voice Chat GUIs
- Restored the ability to change perspective (<kbd>F5</kbd>) when the game is not active, or while in creative/spectator mode
- Pressing the inventory key while spectating now opens the Guidebook screen
- Visual debugger showing every configured spawn position (Lobby, Ready Area, and Play Area)
- GitHub issue templates and contributor guidelines
- Veil support and dependency (WIP)

### Changed

- Switched to pretty-printed JSON configuration files. Old config files and saved presets are no longer supported
- Refactored a large part of the project's codebase and packages to improve maintainability and readability, and removed unused public entry points, which may break other mods that depend on Wathe: Extended's code
- Improved optional add-on compatibility: mixins for optional add-ons are now skipped when the corresponding mod is absent, fixing related crashes (#100)
- Reworked **Avaricious** role:
    - Use the ability key to activate ***Pickpocket*** and earn coins for each nearby living innocent
    - The income increases as fewer innocents remain alive. At the default settings, each nearby innocent pays **30 coins** while more than 2/3 of the starting innocents are alive, **45 coins** at or below 2/3, and **60 coins** at or below 1/3
    - New ability HUD replaces the action-bar timer with the bound key and remaining cooldown
- Role abilities & HUD tips improvements:
    - Now show the remaining cooldown or required coin price above a "Not Ready" label
    - Abilities that require specific conditions to be triggered stay gray until their conditions are met, then turn green
    - The **Detective** ability now uses <kbd>RMB</kbd> instead of the default ability key, making it similar to the **Thief**, **Necromancer** and **Vulture** abilities
- World protection improvements:
    - Players can no longer break or place blocks inside the lobby, ready, and play area boundaries
    - Added Wathe's Privacy Glasses and the blocks from [Wathe Extra Items](https://modrinth.com/mod/watheextraitems) and [WathExtras](https://modrinth.com/mod/wathextras) to the list of protected blocks
- Improved and added new visual effects:
    - A vignette now darkens the screen edges of the **Introverted** when inside a crowd of players
    - A vignette now darkens the screen edges of depressed players, increasing in intensity over time while depressed and disappearing once the player is no longer depressed
    - Improved Last Stand vignette rendering and coloring
- Merged Wathe: Extended commands into Wathe's commands:
    - Moved `lobbyArea` and `readyAreaSpawnPosition` setters to `/wathe:mapVariables set`
    - Moved the RTP controls under `/wathe:gameSettings rtp`
- `/pronouns` command improvements:
    - It can now be executed through the console
    - OP players can now select a target with `/pronouns set <field> [target]`, primarily made for testing
- Abstracted custom slot texture replacements to use one shared grayscale texture, tinted with a color mask based on the current role's color
- Set an ordering on lobby items and creative utility items: the Guidebook is always given in the first slot, followed by the Teleport to Ready Area item. Creative items are now always given on the opposite side of the hotbar
- The **Morphling** ability row now stays visible when the ability is triggered; its buttons are grayed out and not interactable
- Spectators no longer see the transparent heads and nametags of other spectators, so they can't block the view anymore
- Out of bounds items now only return to the nearest eligible player or body inside the play area. When no destination is available, the item stays in place for a later check
- *Revolvers* no longer drop after shooting at players having a ***Defense Shield*** or at the **Cook**'s *Pan*
- Players in *Psycho Mode* can no longer buy anything in the shop until it ends
- Sounds improvements:
    - Gunshots, *Firecrackers* and *Grenades* are now directional, and can be heard from up to 40 blocks
    - Shield breaks are now corectly directional and played at the victim's position, for the victim and anyone within 16 blocks
    - Tearing off *Tape* is now as loud as applying it
    - Players near the **Dreamer** can now hear an imprinted player being teleported to them
    - The **Bodymaker**'s fake *Knife* and *Bat* kills now play their matching sounds, heard by nearby players
- Presets now save map variables, allowing for multiple map presets within the same world (#78)
- Role and modifier group headers in the configuration screen now show an enabled or disabled icon that updates as soon as the toggle changes (@Albarnie)
- Guidebook entries now update while the screen is open
- Roleplay Items are now all disabled by default
- Temporarily disabled the Ultra Performance Mode option inside the configuration screen, as it currently doesn't work properly
- Custom plushie sounds now use a randomized pitch when squashed (yes, even Ish's meow)
- Updated Chinese translation (@haiman233)
- Updated Gradle to `9.9.4`
- Updated Fabric Loader to `0.20.1`
- Updated Fabric Loom to `1.19.7`
- Updated Fabric API support to `0.116.17`
- Updated Stupid Express support to `2026.10.1-h1.4`
- `LICENSE.md` now covers the mod, OreLib and the modpack separately
- Changed versioning format

### Removed

- Mood HUD shaking animations when the **Introverted** was inside a crowd of players
- Reverted mixin patches for Stupid Express stale imports and the **Lovers** modifier spectator crash
- RTP management creative items (**Create RTP Slot** and **Trigger RTP**) in favor of the **Copy Position** item
- Custom Minecraft asset textures, in favor of them being bundled within the modpack rather than the mod itself
- Redundant methods and unused public entry points (may break mods that depended on them!)
- Wathe: Extended game configuration commands, in favor of the configuration screen options
- YACL integration and dependency

### Fixed

- Configured map effects not applying correctly at game start, and the default gamemode not being restored correctly after Secret Murder rounds and server restarts
- Secret Murder chance option not being synced with Wathe's world NBT setting; it now follows that setting
- Killer Cohort overlay appearing for roles that shouldn't see it (**Arsonist**, **Executioner**, **Jester**, **Mimic**, **Awesome Binglus**, etc.) (#99, #105)
- **Dreamer** having access to Instinct
- **Dreamer** seeing the "Player has left a mark on you" action-bar tip, only the imprinted player sees it now
- **Dreamer** being assigned the **Stealthy** modifier
- **Dreamer**, **Infected** and **Awesome Binglus** not being able to use or see highlighted players through walls when spectating
- Spectators seeing different highlight colors depending on the role they had, such as **Jester** seeing every player in pink
- *Dream Imprint* not teleporting imprinted players to the **Dreamer** while they are in *Psycho Mode*
- **Licensed Villain** dropping their *Revolver* when shooting innocents
- **Licensed Villain** compatibility with the Limited Instinct mechanic
- **Licensed Villain** triggering **Jester** psychosis instead of killing them on sight (#122)
- **Introverted** modifier being assigned to the **Licensed Villain**
- **Recaller** ability not teleporting them if they were seated
- **Swapper** ability not teleporting one of the selected players if they were seated
- Players briefly seeing inside each other's heads when swapped by the **Swapper** (#124)
- Sleeping players staying asleep after getting swapped by the **Swapper** and returning to the bed position when waking up
- Players revived by the **Necromancer** briefly appearing where they were spectating before reappearing at their body (#124)
- Players' stamina not being reset to maximum when a game starts
- Players sitting outside the ready area when a game starts being put into the game instead of being set as spectators (#84)
- Players leaving the ready area after the horn rang or auto-start triggered still being randomly teleported into the game. Their teleportation is now canceled and they are counted as spectators
- Players joining mid-round not being placed at the spectator spawn point and added to the spectators' voice chat group (#123)
- Dead players staying in the spectators' voice chat group after being revived (or when switching gamemode)
- Wathe Extra Items mixin that randomizes enabled items at round start not being applied (@yoy333)
- `poisonedTicks` and `initialPoisonedTicks` not being triggered and updated upon consuming poisoned drinks or food, which broke poison methods (#102)
- **Physician** Poison Sense ability not working with players that have been infected by the **Infected** (#114)
- Guidebook Game Guide tab state icons being drawn next to entries
- Various wrong, outdated and missing Guidebook entries (#116)
- Guidebook screen size on narrow screens
- Lobby items (Guidebook, Teleport to Ready Area) and creative utility items being duplicated when picking them up with the cursor
- Newly converted killers (including the **Amnesiac** & **Vulture**) and players revived by the **Necromancer** missing their *Phone* when a **Hacker** is in play (#115)
- Dead players appearing in the **Guesser** player picker or remaining selected after dying (#125)
- **Guesser** player picker missing its labels and role picker list for the **Necromancer** when its shop is disabled
- Civilian Guessers not being able to guess killer roles
- **Voodoo** being able to see dead players in its player picker
- Previously selected Voodoo Doll not being unselected after its death
- **Judge** being able to use its ability on dead players
- Dead players receiving the **Hacker**'s cooldown refresh notifications and sounds
- Players not hearing the *Knife*, *Hunting Knife* and *Pan* hits they receive
- *Bat* hits not registering when fully charged, because of lag, after swinging at a block or with a dead body in the way
- Knives stabs not registering at the edge of their range, on stairs or against moving players
- Knives stabs still killing after the attacker died, or being used up on players who just died
- Dead players being able to shoot their *Derringer*
- Shooters being punished for shooting an innocent who just died
- *Revolver* being duplicated or losing its supporter skin when dropped after shooting an innocent, and the *Derringer* disappearing from the shooter's inventory
- Sound Physics Remastered echoes being cut off on servers that do not have it installed
- **Starstruck** ability particles showing for dead players
- *Pan* held in the main hand & active ***Defense Shield*** not blocking incoming shots
- **Allergic**'s shield not protecting them from their own allergic poisoning
- Ability tips not being properly hidden when the "Show HUD" option is disabled and when spectating
- Players briefly receiving **Lovers** at round start before it switched to someone else when **Forbidden Lovers** triggered
- **Forbidden Lovers** being able to win without being the last two players alive, regardless of the regular **Lovers** win condition settings
- Potion effect particles being visible, they are now completely hidden
- Purchasing *Psycho Mode* with a full hotbar putting it on cooldown and deducting coins, even though the purchase failed
- *Psycho Mode* staying active on clients after the player was killed, keeping their name scrambled
- Players being able to pick up multiple food and drink items from platters/trays at once, including items from starting loadouts or shop purchases
- **Amnesiac** inheriting the real role of a fake body instead of the fake role set by the **Bodymaker**
- **Initiate**'s *Knife* not being removed after converting to **Amnesiac**
- Role announcement showing the wrong role after a conversion, or being shown to players who just died
- Custom item prices and cooldowns not applying to newly converted killers
- Configured time bonus being applied on blocked hits, repeated hits on spectators and killer deaths. It is now applied once, when a civilian dies
- **Taxed** counting absorbed or otherwise unsuccessful kill attempts towards the tax threshold
- Last Stand being canceled when the targeted player disconnects. The countdown now keeps going while they are offline, and rejoining restores the remaining time or resolves the pending death
- *Knife* and *Revolver* skin tooltips being suppressed
- Conductor's key disguise counting every player on the server instead of only the current players count at the start of a round
- Held item tooltips not fading out after 5 seconds

## [stable-3.8.141] - Sep 27, 2026

### Added

- Filter in the Guidebook to show only enabled role and modifier entries (@yoy333)
- Settings for gamemode selection and map effects, available under the Map category:
    - **Gamemode** (Murder (Modded), Secret Murder (Modded), Murder, Loose Ends, Secret Murder, Discovery)
    - **In-Game Time** (Day, Night, Sundown)
    - **Lobby Time** (Day, Night, Sundown)
    - **Game Duration** (Default: 10m)
    - **Use Generic Map Effect** (Default: False)
      *Intended for use with custom maps.*
- New configurable option:
    - **Secret Murder Rounds Chance** (Default: 0%)
- Preset manager improvements:
    - Button to directly overwrite an existing preset
    - Hovering over a preset group now displays metadata listing every enabled and disabled role and modifier
- Extra context in the custom ability UI counter text for the **Vulture** and **Dreamer**
- Compatibility between the custom ability UI and the **Infected** from Noelle's Roles

### Changed

- Secret Murder rounds now inherit the Modded ruleset by default when the active gamemode is Murder (Modded). If the base Murder gamemode is active instead, Secret Murder rounds are played without modded roles or modifiers
- Instinct configuration values are now defined in ticks and displayed as seconds (previously percentages) in the configuration screen
- Fog, Snowflakes, and HUD settings are now fully client-side and can be adjusted between rounds by any player via the Client configuration category

### Fixed

- **Phantom** ability cooldown defaulting to 0 seconds instead of 60 seconds
- **Dreamer** not receiving a new *Dream Imprint* after successfully saving a player from a hit, which could prevent them from converting into a Killer role when more than 2 players needed to be imprinted
- **Dreamer** role conversion always resulting in **Cleaner**; it now correctly converts into a random enabled Killer role
- Ability UI text still being displayed while spectating
- "Killer Cohorts" text not being drawn when looking at other Killers and some Killer-aligned Neutrals
- **Thief** not being affected by the Limited Instinct mechanic
- **Recaller** ability UI text
- Pronoun text fade animations not applying correctly
- **Introverted** modifier being assigned to the **Vulture** and the **Infected**
- **Infected** being unable to see players they've infected through walls

## [stable-3.7.141] - Sep 18, 2026

### Added

- Configuration preset manager, found in the configuration screen under the "Presets" category:
    - Presets store every value from the current config file, meaning anything under the "Map" or "Client" categories is excluded
    - Presets are stored server-side, so any player with full access to the configuration screen can load or delete them
- **Game Guide** tab in the Guidebook, providing an in-game reference for the game's mechanics, features, and how gameplay works
- Option to change the Instinct keybind activation method: **Hold** or **Toggle** (Default: Hold)
- Reworked Instinct mechanic, so it now plays a meaningful role for Killers and Neutrals:
    - Instinct is no longer unlimited (Default: 60s)
    - Instinct depletes over time while active (Default: -3s/s)
    - Instinct regenerates over time while unused (Default: +1s/s)
    - Added new ambience sound effects that play while Instinct is active
    - Added a new (configurable) HUD element displaying the current Instinct capacity
- Shooter punishment modes with refined logic:

|        Mode        | Action                                                                                                                                    |
|:------------------:|:------------------------------------------------------------------------------------------------------------------------------------------|
|    **Default**     | **Target** is killed. **Shooter** drops their *Revolver* and cannot pick it back up, but can still pick up guns dropped by other players. |
| **Prevent Pickup** | **Target** is killed. **Shooter** drops their *Revolver* and cannot pick up any more *Revolvers* for the rest of the game.                |
|  **Kill Shooter**  | **Target** survives. **Shooter** is killed instead and drops their *Revolver*.                                                            |
|   **Kill Both**    | **Target** and **Shooter** are both killed, and the *Revolver* is dropped.                                                                |

- Missing French and Simplified Chinese translations

### Changed

- Updated Wathe to `1.4.1-1.21.1`
    - [Wathe Changelog](https://modrinth.com/mod/wathe/version/1.4-1.21.1)
- Updated the "Backfire Chance" configuration screen option to be compatible with the new backfire-per-innocent-kill mechanic
- Replaced some raw **float** / **integer** settings with **sliders** on the configuration screen, which are slightly less flexible but more accessible
- Updated `README.md`

### Fixed

- Various typos and outdated information in some item lore descriptions
- Various default configuration screen values being outdated or different from the defaults set by the mod
- **Violator** modifier not being able to jump in-game (#84, #83)
- Jump Mode option not being applied correctly in-game
- Crash when sleeping in a poisoned bed (#86)
- Outdated and missing Guidebook entries for various roles (#84, #83)
- Players being unable to pick up dropped *Revolvers* (#73)
- Compatibility issues between Stupid Express and Wathe 1.4
- Compatibility issues between Kin's Wathe and Wathe 1.4

## [stable-3.6.132] - Sep 3, 2026

### Added

- Creative, OP-only items to help set up and test a map:
    - **Create RTP Slot**
        - Saves your current position and rotation as a new random teleportation slot, as long as you are standing inside the Ready Area
    - **Trigger RTP**
        - Teleports every player to the registered teleportation slots
        - Useful when players are slow to board the train
    - **Add Players** / **Remove Players**
        - Spawns and despawns fake players to test the game with (requires the [Carpet](https://modrinth.com/mod/carpet) mod)
- New configurable options:
    - **Passive Income**
        - **Base Passive Income**
          *Changes the amount of coins granted by the vanilla passive income.*
        - **Adjust Passive Income**
          *When enabled, passive income scales with the distance to the nearest player (applies to non-Innocents only).*
        - **Max Passive Income Distance** (Default: 10)
          *Distance in blocks from the nearest player at which the scaled passive income drops to zero.*
        - **Minimum Passive Income** (Default: 0)
          *Lower bound applied to the scaled passive income, so distant players still earn something.*
    - **Morphling**
        - **Morph Psychosis**
          *Insane players see morphed players as their real selves.*
    - **Bartender**
        - **Defense Vial Price** and **Defense Maximum Time**
    - **Trapper**
        - **Sees Names** and **Role Mine Price**
    - **Guesser**
        - **Can Use Instinct**
    - **Infected**
        - **Kill Time** and **Cough Chance**
    - **Recon**
        - **Sees Names**
    - **Executioner**
        - **Can Pick Up Gun**
- New Guidebook entries:
    - **Infected**
    - **Introvert**
    - **Stealthy**

### Changed

- Updated Noelle's Roles to `1.7.1-h1.3`
    - [Noelle's Roles Changelog](https://modrinth.com/mod/noelles-roles-tmm/version/1.7.1-h1.3)

### Fixed

- Sitting or sleeping players not getting randomly teleported at game start (@ItsSyfe)
- **Vulture** Guidebook entry wrongly claiming it has the Instinct and Athletic abilities

## [stable-3.5.132] - Sep 3, 2026

### Added

- **Items** tab inside the Wathe: Extended configuration screen, letting you view and edit the prices and cooldowns of every usable item from Wathe and supported add-ons
- `/pronouns clear <targets>` command, allowing OP players to clear other players' pronouns (@Basinity)
- **Teleport to Scenery** item for creative OP players, teleporting them to the Spectator Spawn Position upon use
- Moquette block color variants
- HUD elements for the **Arsonist**, now showing the number of doused players required before being able to ignite
- New configurable options:
    - **Kill Increase Time**
      *Changes the number of seconds added to the timer when a Killer gets a kill.*
    - **Jump Mode**
      *Changes the behavior of the jump restriction mechanic: **Default**, **Lobby Only**, or **Everywhere**.*
    - **Item Prices & Cooldowns**
      *Configurable prices and cooldowns for every shop item from Wathe and supported add-ons (see the "Items" tab in the configuration screen).*
    - **Role Abilities**
        - **Cancel Ability** for the **Phantom** and **Morphling**
          *Allows them to cancel their ability at any time by pressing the ability key again, instead of waiting for the full duration to end.*
        - **Ability duration** for the **Phantom** and **Morphling**
        - **Ability cooldown** for the **Phantom** and **Morphling**
- New optional mechanic: **Last Stand**
    - If enabled, this changes the behavior of any remote death mechanic (e.g. a correct **Guesser** guess, a **Voodoo** trigger on a Voodoo Doll, or **Lovers** heartbreak).
      Instead of being killed immediately, the damned player is notified and has a short period of time before they actually die (Default: 30s)
- New Guidebook entries:
    - **Awesome Binglus**
    - **The Insane Damned Paranoid Killer**
    - **Better Vigilante**
- New roles: *(more information in-game)*
    - **Technician**

### Changed

- Major rework of the configuration screen:
    - Role- and modifier-specific options are now grouped into their own groups within the "Roles" and "Modifiers" tabs, instead of being mixed together in the "Game" category
    - Several visual and readability improvements
    - Renamed some options and descriptions to make it clearer what they do
- Using the inventory key while inside the Guidebook screen now closes it
- Improved item tooltips: they now explain more clearly what an item does and how to use it, and show styled cooldowns where applicable
- Gameplay balancing:
    - Roles:
        - **Hunter**
            - Can no longer buy the default Knife, Poison Vial, and Scorpion from the shop
        - **Kidnapper**
            - Can no longer buy the Crowbar from the shop
        - **Physician**
            - The Pill is now invisible in hand to other players
        - **Cleaner**
            - No longer receives bonus coins by default for using the Sulfuric Acid Barrel on dead bodies (configurable)
            - The bonus coin value for using the Sulfuric Acid Barrel on dead bodies is now configurable (Default: 50 coins)
        - **Awesome Binglus**
            - Now starts with 4 Notes
            - Gains 50 coins per completed task
            - Can buy Notes in the shop
            - Can stack up to 64 Notes
            - Can see Notes through walls using Instinct
        - **Morphling**
            - Can now cancel their ability at any time by pressing the ability key again, instead of waiting for the full duration to end
        - **Phantom**
            - Can now cancel their ability at any time by pressing the ability key again, instead of waiting for the full duration to end
    - Items:
        - **Grenade**
            - Is now put on cooldown after being thrown, preventing players from spamming it (Default: 1m30s)

### Removed

- [WathExtras](https://modrinth.com/mod/wathextras)' LGBTQIA+ Pride-themed cocktail assets. Make sure to check out their mod!

### Fixed

- Missing localization entries for some blocks added in the previous update
- Tasks not being completed even though the player had performed the required action
- *Grenade* not being put on cooldown after being thrown
- **Guesser** player picker row having a gap if the **Mimic** was present in a game
- **Guesser** player picker row not wrapping into multiple rows when there were too many players in a game, causing it to overflow off-screen
- **Initiate** not correctly converting to **Amnesiac** when the other Initiate died from self-inflicted causes or was killed by a non-Initiate, and the surviving **Initiate** not converting either in those cases (#52, #58)
- Neutral roles converting into Killer roles that were disabled in the configuration (#60, #68)
- Role announcement displaying a different role than the one the player actually has after converting into a different role
- Role announcement displaying a different role than the one the player actually has when using the `/forceRole` command
- Pronouns not switching to the morphed player's pronouns when using the **Morphling** ability (#69)
- **Introverted** modifier effect being active before receiving the first task of a game
- Moquette block face culling issues (#57)
- Color formatting issues in the Guidebook

## [stable-3.4.132] - Mar 23, 2026

### Added

- French translation (@math730)
- Panel variants for some of Wathe's blocks:
    - Black Hull Panel
    - Black Hull Sheets Panel
    - Bubinga Bookshelf Panel
    - Bubinga Herringbone Panel
    - Bubinga Planks Panel
    - Dark Steel Panel
    - Ebony Bookshelf Panel
    - Ebony Herringbone Panel
    - Ebony Planks Panel
    - Gold Panel
    - Mahogany Bookshelf Panel
    - Mahogany Herringbone Panel
    - Mahogany Planks Panel
    - Marble Tiles Panel
    - Metal Sheet Panel
    - Pristine Gold Panel
    - Stainless Steel Panel
    - Tarnished Gold Panel
- Moquette block color variants:
    - Black Moquette
    - Green Moquette
    - Purple Moquette
- HUD effects when the **Introverted** modifier is inside a crowd of players
- Optional setting to disable ability VFX/SFX (currently only supports **Starstruck**, **Robot**, and **Bellringer**)
- New roles: *(more information in-game)*
    - **Hacker**

### Changed

- Improved inventory ability UIs:
    - New slot textures for each role's ability rows, depending on the role
    - **Bodymaker** and **Guesser** UIs now show a clickable list of *every available* role you can choose from, instead of requiring you to type them
    - Rows are now split into multiple rows when they start to overflow off-screen
    - Updated row placements to avoid overlapping with other UI elements (e.g. the **Guesser** row overlapping with the player's role ability row)
    - Added labels above each ability row to clarify what the row is for inside the inventory screen
    - Updated in-game HUD ability tip text styles to be more consistent and simple (e.g. cooldown, price, ready state)
- Improved Kin's Wathe stamina bar visuals
- Centralized the creative tab for Wathe: Extended blocks and items
- Gameplay balancing:
    - **Morph Psychosis** is now disabled by default
    - Roles:
        - **Cleaner**
            - The Deep Cleaning ability is now completely disabled under 10 players by default
        - **Bodymaker**
            - Fake Noisemaker bodies now glow when created
            - The sound matching the chosen death reason is now played when the body is created (e.g. Revolver sound, Grenade sound)
        - **Bartender**
            - Default Maximum Defense Vials is now 1
            - Default Defense Vial price is now 200 coins
        - **Physician**
            - Default Pill cooldown is now 3 minutes
        - **Amnesiac**
            - No longer glows a different color to Killers by default
        - **Arsonist**
            - By default, the game now continues even after all Killers have been eliminated, and victory requires eliminating every player
    - Modifiers:
        - **Lovers**
            - When the **Forbidden Lovers** option is enabled, the chance of having Lovers in the next game is reduced by 75% (configurable)
            - Lovers now see each other glowing through walls by default
        - **Taxed**
            - Tax no longer affects passive income
            - Tax is now applied if the player kills more than 1 player within the same minute
            - Default tax is now -50% of the player's kill income

### Fixed

- Various Guidebook entries that had missing or inaccurate information
- Pronouns overlapping the player's role when looking at them in spectator mode
- Pronouns still being rendered when looking at invisible players
- Pronouns being rendered on Psycho Mode players when looking at them (#50)
- Pronouns being rendered when Morph Psychosis is active and the player's mood is depressed (#50)
- **Introverted** modifier being assigned to the **Robot**, **Dreamer**, and **Thief**
- **Introverted** modifier not working properly with the **Starstruck** ability
- Infinite coins bug when the **Introverted** modifier was combined with roles that have passive income
- **Adaptive** modifier being assigned to non-Killers
- Kin's Wathe stamina bar overlapping issues
- **Bartender**'s use of *Defense Vials* alerting the **Drugmaker**'s and **Physician**'s Poison Sense abilities
- Crash caused by Wathe conflicting with Iris
- Ability to pick up more than one food or drinkable item from different trays
- **Guesser** modifier being able to guess the **Mimic** (#51)

## [stable-3.3.132] - Mar 17, 2026

### Fixed

- Non-operator players getting stuck inside beds when trying to sleep during a game (#41)

## [stable-3.2.132] - Mar 17, 2026

### Added

- Chinese translation (@haiman233)
- Player pronouns that show up above usernames when looking at a player
    - Pronouns are customizable through the configuration screen or the `/pronouns` command
- **Show Chat During Game** toggle in the configuration screen
    - Players cannot open the chat input or send messages/commands while in a game
    - Server admins (Permission Level >= 2) retain full chat and command access during a game
- A new ***very special*** plushie :3 (thanks to [@Celemimphar](https://github.com/celemimphar/) for the amazing model and texture!)
- New modifiers:
    - **Introverted** (suggested by @koniri.)
    - **Taxed** (suggested by @shxnji)
    - **Adaptive** (suggested by @koniri.)
- **Lovers**: new configurable alternative option, **Forbidden Lovers** (suggested by @.anisla.)
  *The Lovers pair is always one Killer and one non-Killer when this option is enabled.*
- **Starstruck**: new ability effect particles and a new particle trail while the ability is active

### Changed

- **Guidebook UI overhaul:**
    - New sprites and textures for the book, tabs, and navigation buttons
    - Added proper tab buttons to switch between Roles and Modifiers
    - Various layout improvements and fixes
    - Page scrolling now uses right-click instead of left-click (mouse wheel scrolling is still available)
- **Muzzler**
    - Tape now replaces the Revolver in the shop
    - Tape application sound effects are now client-side

### Fixed

- **Initiate** converting into a Killer when the other Initiate is attacked while protected by a Defense Shield (#17)
- **Executioner** converting into a Killer when their target is attacked while protected by a Defense Shield (#18)
- Dead players being automatically revived when disconnecting and reconnecting during an active game (#33)
- Current task being reset to a new one when a player disconnects and reconnects (#34)
- Role and modifier Enabled/Disabled icons in the Guidebook not being synchronized correctly for non-operator players (#36)
- Revived players not receiving their role's starting items when revived by the **Necromancer** (#40)
- Roles such as **Executioner** and **Initiate** (and any other role that converts into a Killer role based on its goal or condition) being able to convert into a Killer role that is disabled in the configuration (@mikrokimos)
- Players being able to pick up a second gun from the ground by moving their existing gun with the cursor via the inventory screen
- Status effects persisting after a game ended
- Blood particles remaining after using Body Bags

## [stable-3.1.132] - Mar 8, 2026

### Added

- Client-side options category within the configuration screen, accessible by anyone through the pause menu
- Server-side options categories within the configuration screen, accessible by server admins (Permission Level 2) through the pause menu
- **Close** button in the Guidebook
- **Lobby Area** map variable
- Visual debuggers that can be enabled to show boundaries and placement (#26):
    - Map Variables (playArea, readyArea, lobbyArea)
    - Key Assignments
    - RTP Slots
- Exposed many values from various add-ons so they can be modified directly through the configuration screen:
    - Enable/Disable **Morph Psychosis**
    - Enable/Disable **Safe Preparation Time**
    - View/Edit **Safe Preparation Cooldown**
    - View/Edit the maximum number of modifiers players can have
    - View/Edit the **Modifier Multiplier** relative to the Killer Dividend
    - **Wathe Tweaks:**
        - Initial Civilian Income
        - Initial Neutral Income
        - Initial Killer Income
        - Enable/Disable Killer Drop Revolver
        - Revolver Shooting Punishment Mode
    - **Role Options:**
        - Ability Prices
        - Ability Cooldowns
        - Item Prices
        - Player Limit
        - ...and more role-specific rules
- New icons for role abilities in the Guidebook
- **Killer**, **Vigilante**, and **Civilian** roles are now shown inside the Guidebook

### Changed

- The **Hunter** can now buy the default Knife alongside the Hunting Knife
- The **Cleaner** now receives coins when using the Sulfuric Acid Barrel
- The **Kidnapper** now gains additional coins if they personally kill the player they've dazed
- The **Thief** can now steal more items, including:
    - *Pan*
    - *Blowgun*
    - *Poison Injector*
    - *Pill*
    - *Delusion Vial*
    - *Defense Vial*
    - *Tape*
- Coroner Instinct and Conductor Instinct are now disabled by default
- Reworked the configuration screen layout to be more intuitive and better organized
- Improved the World Protection function, which now applies only within the MapVariables areas (playArea, lobbyArea, readyArea)
- RTP slots can now only be created inside the readyArea
- Improved RTP slot management: IDs are now constant and no longer change when other slots are deleted
- Reworked the Wathe: Extended command tree parents
- **Guidebook UI improvements:**
    - Role item lists are now fully complete, covering everything a role can purchase or receive at the start of a game
    - Rewrote many entry descriptions to be more accurate and easier to understand, better explaining what roles and modifiers do
- Improved hit detection for the *Blowgun*, *Hunting Knife*, and *Pan*

### Removed

- Items tab from the Guidebook, in favor of per-role item pages

### Fixed

- Depressed players seeing hallucination items on invisible players, such as the **Phantom** (#5)
- Crash triggered when one of the two **Lovers** disconnected during a game, which caused the disconnected Lover's
  name to incorrectly appear on the other one's dead body Coroner HUD for spectators (#23)
- Default map's room 2 door not being correctly assigned to the "Room 2" key (#24)
- Missing Guidebook entries for some roles (#32)
- Simple Voice Chat icons not being shown by default (#25)
- **Feather** modifier's Slow Falling effect no longer being applied (#28)
- **Graverobber** modifier's Coroner HUD not showing up when looking at dead bodies
- Noelle's Roles bonus roles not being shown in the configuration screen
- Spectators not automatically joining the spectators' voice group when joining mid-game
- **Judge**'s ability being usable on dead players; it can now only be used on living players
- Teleportation effect from the *Dream Imprint* affecting players in Psycho Mode
- Poisoned effect persisting after death; it is now cleared automatically
- Many typos and grammatical issues within the Guidebook and the configuration screen

## [stable-3.0.132] - Feb 28, 2026

Stable release! This update introduces a wide range of new content, improvements, and fixes, including the brand-new **Wathe: Extended** mod.

> [!WARNING]
> **This update may break older instances of the modpack!**
> A fresh reinstall is recommended, and the same applies to dedicated servers.
> I'm still actively learning Java and the Fabric modding environment. If you encounter any issues, please open an
> issue on GitHub. I'll do my best to provide support and fix bugs!

### Added

- New cocktails, new blocks, and refreshed models for existing ones! **(WIP)**
- Current role and any active modifier (s) are now shown at the top of the inventory screen
- Safe preparation time at the start of each game to prevent spawn-killing and other unfair abuses
- Configurable options available through the Wathe: Extended configuration screen:
    - **Toggle Player Collisions**
    - **Toggle Random Teleportation at Game Start**
    - **Toggle Interaction Safeguards**
    - **Toggle Roles and Modifiers**
    - **Toggle OOB Items Recovery**
    - **View and Edit Map Variables**
- New roles: *(more information in-game)*
    - **Bellringer**
    - **Bodymaker**
    - **Cleaner**
    - **Cook**
    - **Detective**
    - **Dreamer**
    - **Drugmaker**
    - **Hunter**
    - **Judge**
    - **Kidnapper**
    - **Licensed Villain**
    - **Physician**
    - **Robot**
    - **Thief**
- New modifiers: *(more information in-game)*
    - **Magnate**
    - **Taskmaster**
    - **Violator**

### Changed

- The default Letter item and Starry Express's Guidebook have been replaced with a brand new, redesigned Guidebook item and UI **(WIP)**
- Improved logic for randomized player teleportation at the start of a game
- Gameplay balancing:
    - **Amnesiac**
        - Can now see the dead bodies' glowing effect
        - No longer glows a different color to Killers
    - **Lovers**
        - Lovers can now see each other glowing through walls
        - If one Lover leaves the game, their partner also dies
    - **Arsonist**
        - Victory now requires eliminating every player
        - The game now continues even after all Killers have been eliminated
    - Removed *Poison* from the **Executioner** and **Vulture** upon converting into a Killer
    - Players who drop their Revolver after shooting an innocent can no longer pick up another one for the rest of the game

### Fixed

- **Amnesiac** and **Initiate** incorrectly glowing for non-Killer roles
- **Initiate** displaying the wrong glow color to non-Killers
- **Initiate** retaining their knife after the other Initiate's death
- **Initiate** spawning with items belonging to other Neutral roles
- **Necromancer** being able to revive disabled roles
- **Lovers** being assigned to both the **Executioner** and their designated target
- Revived players remaining in the Train Spectators voice chat group
- *Delusion Vials* incorrectly checking the poisoned player's role rather than the poisoner's
- Spectators being able to access the inventory screen
- Train reset failing to apply in time at game start, which caused visual bugs
- Killer Instinct night vision not functioning correctly

[Unreleased]: https://github.com/rezelyn/Wathe-Extended/compare/main...dev/4.0.0-h1.4
[4.0.0-h1.4]: https://github.com/rezelyn/Wathe-Extended/compare/3.8.141...dev/4.0.0-h1.4
[stable-3.8.141]: https://github.com/rezelyn/Wathe-Extended/compare/3.7.141...3.8.141
[stable-3.7.141]: https://github.com/rezelyn/Wathe-Extended/compare/3.6.132...3.7.141
[stable-3.6.132]: https://github.com/rezelyn/Wathe-Extended/compare/3.5.132...3.6.132
[stable-3.5.132]: https://github.com/rezelyn/Wathe-Extended/compare/3.4.132...3.5.132
[stable-3.4.132]: https://github.com/rezelyn/Wathe-Extended/compare/3.3.132...3.4.132
[stable-3.3.132]: https://github.com/rezelyn/Wathe-Extended/compare/3.2.132...3.3.132
[stable-3.2.132]: https://github.com/rezelyn/Wathe-Extended/compare/3.1.132...3.2.132
[stable-3.1.132]: https://github.com/rezelyn/Wathe-Extended/compare/916f60441ec08ed071c4f8c6b125e27b78e32779...3.1.132
[stable-3.0.132]: https://github.com/rezelyn/Wathe-Extended/tree/916f60441ec08ed071c4f8c6b125e27b78e32779
