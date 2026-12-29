# Riftborn SMP (Paper 26.3, Java 25)

## Build the jar
- On your computer: install JDK 25 and Maven, run `mvn package` in this folder. The jar is in `target/`.
- No installs: upload the contents of this folder (including `.github`) to a new GitHub repo,
  open the Actions tab, and download the `Riftborn` artifact from the finished run.

Put the jar in your server's `plugins` folder and restart.

## How it plays
- Everyone gets a random Rift on first join, and starts with 2 shards (max 5).
- 0 shards: no powers. 1+: passive and F. 3+: Sneak+F. 5: ultimate (Sneak+F looking up, or `/rift ult`).
- Tier II (Rift Upgrader): stronger abilities, shorter cooldowns, less Instability, permanent Resistance I.
  It stays with you if you reroll.
- Killing a player steals 1 shard. The same victim only counts once every 30 minutes.
- Each ability adds Instability. At 70%+ your next cast is Overcharged (stronger, may backfire).
  Reaching 100% collapses your Rift: damage and a long lockout.
- Every 45 minutes (2+ players online) a Rift Tear opens. Hold it alone for 30s to win a shard.

| Rift | F | Sneak+F | Ultimate | Passive |
|---|---|---|---|---|
| Ember | Flame Dash | Cinder Nova | Supernova | Fire immunity |
| Tide | Riptide Pull | Healing Surge | Tsunami | Water breathing, fast swim |
| Gale | Updraft | Cyclone | Tempest | No fall damage |
| Stone | Bulwark | Quake | Titan | Resistance while sneaking |
| Void | Blink | Blackout | Event Horizon | Invisible while sneaking |
| Storm | Overdrive | Skyfall | Thunderstorm | Speed |
| Frost | Ice Shard | Frost Nova | Absolute Zero | Freeze immunity, slows attackers |
| Blood | Lunge | Siphon | Crimson Feast | Melee lifesteal |
| Nature | Vine Snare | Bloom | Wrath of the Wild | Regen on grass and moss |
| Soul | Wither Bolt | Soul Scream | Reaping | Night vision |

## Recipes
    Reroll Core          Rift Upgrader
    D A D                N D N
    A N A                D S D
    D A D                N D N
    D = Diamond Block, A = Amethyst Block, N = Netherite Ingot, S = Nether Star

## Commands
- Players: `/rift info`, `list`, `ult`, `withdraw`, `keys`, `help`
- Admin: `/rift set|shards|tier <player> <value>`, `/rift reroll|reset <player>`
- Admin: `/rift give <player> <shard|core|upgrader> [amount]`
- Admin: `/rift tear`, `/rift tear here`, `/rift tear <x> <z>`, `/rift tear stop`, `/rift reload`

Balance settings are in `plugins/Riftborn/config.yml`.
