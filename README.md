# Occasions
Occasions is a mod that adds occasions which just happen.

### Installation
Occasions is a mod built for both the [Fabric Loader](https://fabricmc.net/) and [NeoForge](https://neoforged.net/).

- **Fabric:** requires [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) and [Cloth Config API](https://www.curseforge.com/minecraft/mc-mods/cloth-config) to be installed separately.
- **NeoForge:** requires [Cloth Config API](https://www.curseforge.com/minecraft/mc-mods/cloth-config) to be installed separately.

### License
#### Source Code
The source code in this repository is licensed under the MIT License.
See the LICENSE file for details.

#### Assets
All assets (including but not limited to images, audio, models, and other media)
are **All Rights Reserved** and may not be used, modified, or redistributed
without explicit permission from the copyright holder.

### Datapacks
Modifiers are data-driven and can get added, changed or removed via datapacks.  
If you don't know how to create a datapack check out [Data Pack Wiki](https://minecraft.wiki/w/Data_Pack)
website and try to create your first one for the vanilla game.  
If you know how to create one, the folder path has to be ```data\NAMESPACE\occasions\modifier\YOURFILE.json```
To overwrite an existing modifier, use the same namespace and file name, like `data\occasions\occasions\modifier\berserk.json`.  
To disable an existing modifier, overwrite it and set its `weight` to `0`.  

#### Modifier
A mob can only get one modifier. When a mob spawns, there is a configurable chance that it gets one; the modifier gets
picked randomly among all modifiers which fit the mob, weighted by their `weight`. The level gets picked randomly
between 1 and `max_level`, weighted by `level_weight`.

While an occasion is active, it can replace this chance (see [Occasion](#occasion)).

A modifier requires:
- entities: one entity type, a list of entity types or an entity type tag starting with `#`, like `#minecraft:zombies`
- weight (integer): determines the chance to get selected compared to the other fitting modifiers, `0` disables the modifier

A modifier can include:
- max_level (integer): determines the max level of the modifier, default `1`
- level_weight (level based value): determines the chance of each level compared to the other levels, every level has the same chance by default
- occasions: one occasion, a list of occasions or an occasion tag starting with `#`, like `occasions:crimson_phase`. The modifier only appears while one of them is active, by default it always can appear
- dimensions: one dimension or a list of dimensions, like `minecraft:the_end`. The modifier only appears in one of them, by default it can appear in every dimension. The dimension also has to be enabled in the config
- color (string): hex color like `#C0302A`, used to tint the mob and the screen border, default `#FFFFFF`
- attributes: attribute modifiers which get added to the mob on spawn
  - attribute (string): attribute id (vanilla existing ones can be found below)
  - operation (string): determines the mathematical operation how to add "amount" (`add_value`, `add_multiplied_base`, `add_multiplied_total`)
  - amount (level based value): value which gets added, can scale with the level (see below)
- effects: effects which get triggered on specific occasions (see below)
- experience (level based value): extra experience which gets dropped when a player kills the mob, default `0`
- loot_table (string): additional loot table which gets dropped on death, like `mypack:entities/frost_loot` (see below)

```json
{
  "entities": "#occasions:zombies",
  "max_level": 5,
  "level_weight": {
    "type": "minecraft:lookup",
    "values": [16, 8, 4, 2, 1],
    "fallback": 1
  },
  "weight": 20,
  "color": "#C0302A",
  "experience": {
    "type": "minecraft:linear",
    "base": 5,
    "per_level_above_first": 5
  },
  "loot_table": "occasions:modifier/berserk",
  "attributes": [
    {
      "attribute": "minecraft:attack_damage",
      "operation": "add_value",
      "amount": {
        "type": "minecraft:linear",
        "base": 1,
        "per_level_above_first": 0.5
      }
    },
    {
      "attribute": "minecraft:armor",
      "operation": "add_value",
      "amount": {
        "type": "minecraft:linear",
        "base": 1,
        "per_level_above_first": 1
      }
    },
    {
      "attribute": "minecraft:scale",
      "operation": "add_multiplied_base",
      "amount": {
        "type": "minecraft:linear",
        "base": 0.05,
        "per_level_above_first": 0.05
      }
    }
  ],
  "effects": {
    "tick": [
      {
        "interval": 40,
        "effect": {
          "type": "occasions:aura",
          "radius": 8,
          "entities": "#minecraft:zombies",
          "effect": {
            "type": "occasions:apply_mob_effect",
            "to_apply": "minecraft:speed",
            "min_duration": 3,
            "max_duration": 3,
            "min_amplifier": 0,
            "max_amplifier": 0,
            "show_particles": false
          }
        }
      }
    ]
  }
}
```

##### Level Based Values
Every attribute `amount`, `level_weight`, `experience`, the aura `radius`, the values of `occasions:heal`, `occasions:push`, `occasions:drain_experience`, `occasions:random_teleport` and `occasions:item_cooldown` and the numeric values of the vanilla effects can be a plain number or scale with the modifier level, like the values of vanilla
enchantments. Level 1 always uses the `base` value.
- plain number like `2.5`: same value on every level
- `minecraft:linear`: `base` + `per_level_above_first` for each level above 1
- `minecraft:levels_squared`: level² + `added`
- `minecraft:clamped`: a nested `value` limited between `min` and `max`
- `minecraft:fraction`: a nested `numerator` divided by a nested `denominator`
- `minecraft:exponent`: a nested `base` to the power of a nested `power`
- `minecraft:lookup`: a list of `values` per level and a `fallback` for higher levels

```json
"amount": {
  "type": "minecraft:lookup",
  "values": [2, 4, 7],
  "fallback": 10
}
```

##### Level Chance
`level_weight` makes higher levels rarer. With the following values, level 1 has a chance of about 52%, level 2 26%, level 3 13%,
level 4 6% and level 5 3%:

```json
"level_weight": {
  "type": "minecraft:lookup",
  "values": [16, 8, 4, 2, 1],
  "fallback": 1
}
```

A level with a weight of `0` or below never gets picked.

##### Loot
The `loot_table` is a normal entity loot table, which gets dropped in addition to the usual loot of the mob. Inside of loot
tables, `occasions:modifier_level` returns the modifier level of the killed mob, or `0` if it has no modifier. It can include a
level based value as `amount`, by default it returns the level itself.

It can be used directly for decimal values, like the `chance` of `minecraft:random_chance`. For whole numbers, like the `count`
of `minecraft:set_count`, it has to be wrapped in `minecraft:from_float`:

```json
{
  "type": "minecraft:entity",
  "pools": [
    {
      "rolls": 1,
      "condition": {
        "type": "minecraft:random_chance",
        "chance": {
          "type": "occasions:modifier_level",
          "amount": {
            "type": "minecraft:linear",
            "base": 0.5,
            "per_level_above_first": 0.1
          }
        }
      },
      "entries": [
        {
          "type": "minecraft:item",
          "name": "minecraft:gold_nugget",
          "modifier": {
            "type": "minecraft:set_count",
            "count": {
              "type": "minecraft:from_float",
              "input": {
                "type": "occasions:modifier_level"
              }
            }
          }
        }
      ]
    }
  ]
}
```

##### Effects
Effects get triggered on the following occasions:
- `spawn`: once when the mob spawned
- `tick`: every `interval` ticks (default `20`, which is one second)
- `post_attack`: after the mob damaged another entity
- `post_hurt`: after the mob got damaged
- `death`: when the mob dies
- `kill`: when the mob killed another entity

Each occasion is a list of entries. An entry requires:
- effect: the effect which gets applied (all effect types can be found below)

An entry can include:
- affected (string): `self` applies the effect to the modified mob, `other` to the other entity, default `self`
  - `post_attack`: the damaged entity
  - `post_hurt`: the attacker
  - `death`: the killer
  - `kill`: the killed entity
  - `spawn` and `tick` have no other entity and always use `self`
- requirements: a vanilla loot condition which has to pass, like `minecraft:random_chance` or `minecraft:entity_properties`
- interval (integer): only for `tick`, determines how often the effect gets applied

Inside `requirements`, the level of the modifier is the enchantment level, so a `minecraft:random_chance` can scale with the
level by wrapping a level based value in `minecraft:enchantment_level`, like in the example below. For `spawn`, `tick` and `death` the `this` entity is the modified mob, for `post_attack` and `kill` it is the damaged
entity and for `post_hurt` it is the modified mob with the attacker as `attacker`.

```json
"post_hurt": [
  {
    "affected": "other",
    "requirements": {
      "type": "minecraft:random_chance",
      "chance": {
        "type": "minecraft:enchantment_level",
        "amount": {
          "type": "minecraft:linear",
          "base": 0.1,
          "per_level_above_first": 0.05
        }
      }
    },
    "effect": {
      "type": "minecraft:ignite",
      "duration": 4
    }
  }
]
```

##### Effect Types
All vanilla enchantment entity effects can be used, they work the same way as in vanilla
[enchantment definitions](https://minecraft.wiki/w/Enchantment_definition#Entity_effects).
- `minecraft:all_of`: applies a list of `effects`
- `minecraft:apply_exhaustion`
- `minecraft:apply_impulse`
- `minecraft:apply_mob_effect`
- `minecraft:change_item_damage`: damages the item in the main hand of the modified mob
- `minecraft:damage_entity`
- `minecraft:explode`
- `minecraft:ignite`
- `minecraft:play_sound`
- `minecraft:replace_block`
- `minecraft:replace_disk`
- `minecraft:run_function`
- `minecraft:set_block_properties`
- `minecraft:spawn_particles`
- `minecraft:summon_entity`
- `occasions:apply_mob_effect`: same as `minecraft:apply_mob_effect` with an additional `show_particles`
- `occasions:aura`: applies a nested effect to all fitting entities around the affected entity
- `occasions:drain_experience`: removes experience from the affected player
- `occasions:heal`: heals the affected entity, also works on undead mobs
- `occasions:item_cooldown`: puts items on cooldown for the affected player
- `occasions:push`: pushes the affected entity away from the modified mob, pulls it closer or tosses it up
- `occasions:random_teleport`: teleports the affected entity to a random place with solid ground nearby
- `occasions:swap`: swaps the places of the affected entity and the modified mob, only if there is safe ground below the mob

`occasions:apply_mob_effect` has the same fields as the vanilla one and can include:
- show_particles (boolean): `false` hides the particles of the status effect, default `true`

`occasions:drain_experience` requires:
- amount (level based value): experience points to remove

`occasions:heal` requires:
- amount (level based value): health to heal, `2` is one heart

`occasions:item_cooldown` requires:
- items: one item, a list of items or an item tag starting with `#`, like `minecraft:ender_pearl`
- duration (level based value): cooldown in seconds

`occasions:random_teleport` requires:
- radius (level based value): max distance in blocks in each direction

`occasions:push` can include:
- horizontal (level based value): strength away from the modified mob, a negative value pulls towards it, default `0`
- vertical (level based value): strength upwards, default `0`

An aura requires:
- radius (level based value): radius in blocks around the affected entity
- effect: the effect which gets applied to every entity inside the radius

An aura can include:
- targets (string): which entities get affected, default `players` or `living` if `entities` is set
  - `players`: players which are not in creative or spectator mode
  - `monsters`: hostile mobs
  - `mobs`: all mobs
  - `living`: all living entities
- entities: one entity type, a list of entity types or an entity type tag starting with `#`, only these entities get affected
- include_self (boolean): `true` also affects the modified mob itself, regardless of `targets` and `entities`, default `false`
- line_of_sight (boolean): `true` only affects entities which are not behind blocks, default `false`

If both `targets` and `entities` are set, an entity has to fit both.

```json
"tick": [
  {
    "interval": 60,
    "effect": {
      "type": "occasions:aura",
      "radius": {
        "type": "minecraft:linear",
        "base": 6,
        "per_level_above_first": 2
      },
      "entities": "#minecraft:zombies",
      "include_self": true,
      "effect": {
        "type": "occasions:apply_mob_effect",
        "to_apply": "minecraft:strength",
        "min_duration": 4,
        "max_duration": 4,
        "min_amplifier": 0,
        "max_amplifier": 0,
        "show_particles": false
      }
    }
  }
]
```

##### Attribute Types
- `minecraft:armor`
- `minecraft:armor_toughness`
- `minecraft:attack_damage`
- `minecraft:attack_knockback`
- `minecraft:burning_time`
- `minecraft:explosion_knockback_resistance`
- `minecraft:fall_damage_multiplier`
- `minecraft:flying_speed`
- `minecraft:follow_range`
- `minecraft:gravity`
- `minecraft:jump_strength`
- `minecraft:knockback_resistance`
- `minecraft:max_absorption`
- `minecraft:max_health`
- `minecraft:movement_efficiency`
- `minecraft:movement_speed`
- `minecraft:oxygen_bonus`
- `minecraft:safe_fall_distance`
- `minecraft:scale`
- `minecraft:spawn_reinforcements`
- `minecraft:step_height`
- `minecraft:water_movement_efficiency`

The mob gets healed to its new max health after the attributes got added.

#### Occasion
An occasion can change how many mobs spawn with a modifier, how fast crops grow, how much experience players get, how cold it is and how often lightning strikes while it is active. The path to those files is
`data/<namespace>/occasions/occasion/<name>.json`, where the namespace and name are the ones of the occasion, like
`data/occasions/occasions/occasion/crimson_phase.json` for `occasions:crimson_phase`.

An occasion can include:
- modifier_chance (decimal): chance from `0` to `1` that a mob spawns with a modifier, replaces the chance of the config. Without it, the chance of the config gets used
- crop_growth (decimal): growth speed multiplier from `0` to `64` for crops, `2` doubles the speed and `0` stops the growth. Without it, crops grow at normal speed
- experience (decimal): multiplier from `0` to `64` for the experience of picked up experience orbs, `1.5` gives 50% more. Without it, players get the normal amount
- max_biome_temperature (decimal): biomes with a higher temperature count as this temperature, colder biomes stay as they are. Only has an effect with EnvironmentZ, where a biome is cold below `0.4` and very cold below `0.2` by default. Without it, biomes keep their temperature
- lightning (decimal): multiplier from `0` to `1000` for how often lightning strikes during a thunderstorm, `20` strikes 20 times as often and `0` stops it. Does not start a thunderstorm. Without it, lightning strikes at the normal rate

```json
{
  "modifier_chance": 0.4
}
```

To only let a modifier appear during an occasion, use the `occasions` field of the modifier.

The crops which get affected by `crop_growth` are set by the block tag `occasions:boosted_crops`. With FarmZ, the fixed timed crop growth gets multiplied too.

### Commands

`/occasions modifier summon entity [modifier] [level] [pos]`
- Summon a mob with a modifier. Without a modifier, a random one which fits the mob, the dimension and the active occasion gets picked by weight, without a level, a random level gets picked. The spawn settings of the config get ignored

`/occasions modifier apply targets modifier [level]`
- Give existing mobs a modifier and heal them to their max health. An existing modifier gets replaced, targets which do not fit the modifier get skipped

`/occasions modifier clear targets`
- Remove the modifier and its attributes from mobs. A mob which already killed a player still does not despawn

`/occasions modifier info target`
- Print the modifier, level and attributes of a mob and whether it can not despawn

`/occasions modifier list [entity]`
- Print all loaded modifiers with their weight and max level. With an entity, only the fitting modifiers and their current chance to get picked get printed, modifiers which need another occasion or dimension have a chance of 0%

Modifiers with a `weight` of `0` never spawn naturally, but can still be used with `summon` and `apply`.  
Modified mobs can also get selected in vanilla commands, for example to remove all berserk mobs:  
`/kill @e[nbt={"occasions:modifier":{id:"occasions:berserk"}}]`
