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
between 1 and `max_level`.

A modifier requires:
- entities: one entity type, a list of entity types or an entity type tag starting with `#`, like `#minecraft:zombies`
- weight (integer): determines the chance to get selected compared to the other fitting modifiers, `0` disables the modifier

A modifier can include:
- max_level (integer): determines the max level of the modifier, default `1`
- color (string): hex color like `#C0302A`, used to tint the mob and the screen border, default `#FFFFFF`
- attributes: attribute modifiers which get added to the mob on spawn
  - attribute (string): attribute id (vanilla existing ones can be found below)
  - operation (string): determines the mathematical operation how to add "amount" (`add_value`, `add_multiplied_base`, `add_multiplied_total`)
  - amount (level based value): value which gets added, can scale with the level (see below)
- effects: effects which get triggered on specific occasions (see below)
- loot_table (string): additional loot table which gets dropped on death, like `mypack:entities/frost_loot`

```json
{
  "entities": "#minecraft:zombies",
  "max_level": 5,
  "weight": 20,
  "color": "#C0302A",
  "attributes": [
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
    "post_attack": [
      {
        "affected": "other",
        "requirements": {
          "type": "minecraft:random_chance",
          "chance": 0.3
        },
        "effect": {
          "type": "minecraft:apply_mob_effect",
          "to_apply": "minecraft:slowness",
          "min_duration": 3,
          "max_duration": 3,
          "min_amplifier": 0,
          "max_amplifier": {
            "type": "minecraft:linear",
            "base": 0,
            "per_level_above_first": 0.25
          }
        }
      }
    ],
    "tick": [
      {
        "interval": 40,
        "effect": {
          "type": "minecraft:apply_mob_effect",
          "to_apply": "minecraft:speed",
          "min_duration": 3,
          "max_duration": 3,
          "min_amplifier": 0,
          "max_amplifier": 0
        }
      }
    ]
  }
}
```

##### Level Based Values
Every attribute `amount`, the aura `radius` and the numeric values of the vanilla effects can be a plain number or scale with the modifier level, like the values of vanilla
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

`occasions:apply_mob_effect` has the same fields as the vanilla one and can include:
- show_particles (boolean): `false` hides the particles of the status effect, default `true`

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

### Commands

`/occasions modifier summon entity [modifier] [level] [pos]`
- Summon a mob with a modifier. Without a modifier, a random one which fits the mob gets picked by weight, without a level, a random level gets picked. The spawn settings of the config get ignored

`/occasions modifier apply targets modifier [level]`
- Give existing mobs a modifier and heal them to their max health. An existing modifier gets replaced, targets which do not fit the modifier get skipped

`/occasions modifier clear targets`
- Remove the modifier and its attributes from mobs. A mob which already killed a player still does not despawn

`/occasions modifier info target`
- Print the modifier, level and attributes of a mob and whether it can not despawn

`/occasions modifier list [entity]`
- Print all loaded modifiers with their weight and max level. With an entity, only the fitting modifiers and their chance to get picked get printed

Modifiers with a `weight` of `0` never spawn naturally, but can still be used with `summon` and `apply`.  
Modified mobs can also get selected in vanilla commands, for example to remove all berserk mobs:  
`/kill @e[nbt={"occasions:modifier":{id:"occasions:berserk"}}]`
