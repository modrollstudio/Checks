# Changelog

## 0.2.7 — 2026-12-23 (alpha)

Update clients and the server together.

- A new class of our own: the **Artificer**, a tinkerer. Hit Die d8, Constitution and Intelligence saves, two skills, and a starting kit: a crossbow and 20 arrows, or a pistol and 20 bullets with Critfall: Treasury. No abilities of its own yet.
- For packs and other mods: a class file can list a `training`, what the class is trained with, and a `kit`, like a background's. A kit entry can name a second item in `or`, for when the first belongs to a mod that is not installed. Every shipped class lists its weapon and armor training.
- For other mods: `ChecksApi.isTrained(player, training)`. Checks itself does nothing with a training yet.
- Updated hand drawn mod icon.

## 0.2.6 — 2026-12-15 (alpha)

- `/checks get` shows another player's or a mob's scores to ops only, as `/checks roll` for a target already was. Players may name themselves.
- `commands.view_others` in `config/checks/scores.json` (default `false`) lets any player use `/checks get` on others.
- `/checks get` with no target shows your own scores.

## 0.2.5 — 2026-12-14 (alpha)

- A player guide for new players, in `docs/player-guide.md` and on modroll.studio.
- New hand drawn mod icon.

## 0.2.4 — 2026-12-02 (alpha)

Requires Critfall 0.2.20 or newer.

- For other mods: `ChecksApi.shortRest(player)` gives a player a short rest's benefits at once, as Critfall: Spells' Prayer of Healing does: Hit Dice are spent as at a campfire, and `onRest` listeners hear a short rest. It does nothing while `rest.short_rest.enabled` is `false`.

## 0.2.3 — 2026-11-19 (alpha)

Requires Critfall 0.2.20 or newer.

- The character sheet's Armor Class is the AC attacks roll against, read from Critfall, so what other mods add to AC shows on it, such as a Shield or Mage Armor spell. Its tooltip has a line for their part, `Spells and effects: +5`. While Critfall's own `modifier_providers.enabled` is `false`, Critfall counts neither DEX nor other mods' AC, and the sheet leaves the row out.
- With `rest.hit_dice.enabled: false`, a rest at a lit campfire is still a short rest: it heals nothing and ends with `Short rest: done.`, and other mods hear it, so what they give back on a short rest, such as a Warlock's spell slots, still comes back. Before, campfires were left to vanilla; `rest.short_rest.enabled: false` still does that.
- Other mods can add a button to the Level up! panel, such as **Spells (3)**, that opens their own screen. While it has picks waiting, the sheet's button reads **Level up!**. `level_up_choices.enabled: false` hides these buttons.
- For other mods: `ChecksApi.characterClass(player)` reads a player's class id, such as `checks:wizard`; it is empty for a Custom class or no character.
- For other mods: `ChecksApi.onRest(listener)` is called when a short or long rest is done, with the player and the kind of rest, such as to give spell slots back.
- For other mods: `ChecksApi.onCharacterChanged(listener)` is called when a character is made or reset, such as to give a new caster their first spells or clear a reset character's.
- For other mods: `LevelUpChoices.register(id, choice)`, on the client, adds the Level up! panel button.
- Checks now uses only Critfall's public API: the AC without body armor comes from `RollService.armorClassBreakdown(entity, slot)`.
- A 0.2.3 client and a 0.2.2 server (or the other way round) refuse to connect when joining.

## 0.2.2 — 2026-11-18 (alpha)

Requires Critfall 0.2.18 or newer.

- Extra Attack: a Fighter makes 2 attacks with one Attack action at level 5, 3 at 11 and 4 at 20; a Barbarian, Monk, Paladin or Ranger 2 from level 5 (`levelling.extra_attack.class_levels`, each level listed adds one). Checks only reports the number; real time combat is unchanged, and Initiative uses it on a player's turn.
- The character sheet's Body block shows Attacks, with what Extra Attack adds and the level your class gets its next one at. The Level up! panel lists Extra Attack at the levels that raise it.
- `levelling.extra_attack.enabled: false` turns it off: everyone makes 1 attack, and the sheet shows no Attacks row.
- For other mods: `ChecksApi.attacksPerAction(entity)`, 1 for anyone without Extra Attack, mobs included.
- A 0.2.2 client and a 0.2.1 server (or the other way round) refuse to connect when joining.

## 0.2.1 — 2026-11-10 (alpha)

Requires Critfall 0.2.18 or newer.

- `/checks roll <ability/skill> [dc]` rolls for the player who runs it, such as `/checks roll stealth 15`, and players without op can use it. The dice still go through Critfall. Rolling for a target (`/checks roll <target> <ability/skill> [dc]`) stays op only; players may name themselves.
- A player's own roll shows to them and to every player within 16 blocks, with their name (`player_rolls.radius`).
- `player_rolls.enabled: false` makes `/checks roll` op only again.

## 0.2.0 — 2026-11-04 (alpha)

Requires Critfall 0.2.18 or newer.

- Hit points per level are on: each level after the first adds your class's hit die (a d10 is 6) plus your CON modifier, at least 1, times 0.2, rounded down. A level 20 d8 character with CON 10 has 38 max health, a d12 with CON 16 has 64. The die is your current class's for every level, so levels gained before you made your character count too; a Custom class or none uses a d8. Existing `scores.json` files are moved to `format_version` 2 once, with a line in the log, which turns `health.per_level.enabled` on; set it back to `false` for the old rule.
- Dwarven Toughness is 5e's one hit point per level, scaled like the other per level hit points: one more every five levels.
- Fighters earn extra ability score improvements at levels 6 and 14, Rogues at 10 (`levelling.ability_improvements.class_levels`). Only as many improvements apply as your level and class earn, so changing class can set one aside until you are that class again.
- Expertise: Rogues pick two skills they are proficient in at levels 1 and 6, Bards at 3 and 10, and their proficiency bonus counts twice on them (`levelling.expertise`).
- Hit Dice: one per level, your class's die. Use a lit campfire with an empty hand for a short rest of about 50 seconds. When it is done it spends Hit Dice for you, one at a time, until you are at full health or out of dice; each heals its roll plus your CON modifier, at least 1, and one chat line says how many were spent and how much they healed. The rest breaks if you take damage, attack, leave the fire, the fire goes out, a monster comes near, or another mod says you are in a fight (`ChecksApi.addRestBlocker`, for Initiative's encounters).
- Sleeping through the night is a long rest, as in the 2024 rules: it heals you fully, gives back all your spent Hit Dice and readies once-a-day traits such as Relentless Endurance. `rest.long_rest.regain_fraction: 0.5` gives back half instead, as in the 2014 rules. The Hit Dice tooltip says what sleeping does on your server.
- Max health from Checks is rounded down to whole hearts, so the last heart is never half empty (`health.whole_hearts`).
- The character sheet shows your Hit Dice next to your hit points, and the hit points tooltip names your class's hit die.
- The Level up! panel lists what each level gave (max health, a Hit Die, proficiency bonus, improvements, Expertise), with a button for each choice waiting. Without one waiting, the sheet's button reads Levels.
- For other mods: `ChecksApi.addRestBlocker` and `ChecksApi.hitDiceLeft`.
- A 0.2.0 client and a 0.1.4 server (or the other way round) refuse to connect when joining.

## 0.1.4 — 2026-11-03 (alpha)

Requires Critfall 0.2.18 or newer.

- Armor class follows Critfall 0.2.18's armor rule: 10, plus a quarter of your armor and a quarter of your toughness, each rounded down, then your DEX.
- The Armor Class tooltip takes its numbers from Critfall itself, so it always matches the AC attacks roll against, even when a pack changes Critfall's `armor_ac_divisor` or `toughness_ac_divisor`. Its armor and toughness lines read `Armor 13: +3`.
- Putting on armor never lowers your AC. When a chestplate's DEX cap would leave you below your AC without it, you keep the higher one: DEX 20 in a chainmail chestplate is AC 15, not 13. The Armor Class tooltip shows the difference on its own line, e.g. `Never below your AC without body armor: +2`.
- A 0.1.4 client and a 0.1.3 server (or the other way round) refuse to connect when joining, with a message naming the version to install.

## 0.1.3 — 2026-10-20 (alpha)

Requires Critfall 0.2.14 or newer.

- Armor class: only body armor (the chestplate) limits DEX now, as in 5e. A helmet, leggings or boots never lower your AC.
- The Armor Class tooltip shows where the number comes from: base 10, what your armor and toughness points add, and your DEX.
- Athletics leaps only ever add to a jump. A made check pushes you further; no roll can stop or shorten a jump.
- Every Athletics leap rolls, even right after another: the two-second leap cooldown, which reused the last result without a roll or a readout, is gone. A leap rolls once and the next waits until you land. The old `leap.cooldown_ticks` setting is ignored.
- One roll per hit: a Fire Aspect hit that Critfall rolled for no longer also calls for a DEX save against catching fire.
- Mismatched versions: a client and a server whose Checks can't talk to each other, such as 0.1.3 and 0.1.2, now refuse to connect when joining, with a message naming the version to install, instead of failing later. Works on NeoForge and Fabric.

## 0.1.2 — 2026-10-14 (alpha)

Requires Critfall 0.2.14 or newer.

- Luck (halfling) now rerolls a natural 1 on Critfall hazard saves and attack rolls too.
- A trait `roll_bonus` now adds its flat bonus to hazard saves, not just its advantage or disadvantage.
- Datapack bonus sources on saves now apply to hazard saves: their bonus, advantage and disadvantage.

## 0.1.1 — 2026-10-13 (alpha)

Requires Critfall 0.2.13 or newer.

- Checks now counts against Critfall hazards, such as Dungeon Crawl's traps and other mods' hazards.
- A hazard save uses your ability modifier, plus your proficiency bonus if you're proficient in that save.
- The six `critfall:<ability>` save keys are mapped by default. Existing configs get them without changes.
- Dwarven Resilience gives advantage on saves against any hazard whose damage type is tagged `c:is_poison`.
- Gnomish Cunning gives advantage on INT, WIS and CHA hazard saves.
- One roll per hit: if a Critfall attack roll or hazard save already decided the damage, it no longer also triggers Checks' DEX save against explosions or Acrobatics landing check.

## 0.1.0 — 2026-10-09 (alpha)

First release. Requires Critfall 0.2.10 or newer on NeoForge or Fabric, Minecraft 1.21.1.

### Abilities, skills and saves

- Six ability scores (STR, DEX, CON, INT, WIS, CHA) with their modifiers for every living entity.
- Mobs, modded ones included, get scores from their attributes out of the box.
- The 18 standard skills with passive scores, plus any skill a datapack adds.
- A proficiency bonus, skill proficiency and expertise, and saving-throw proficiency.

### Character creation

- A first-join screen walks you through species, background, class, ability scores and skills.
- Set scores with the standard array, point buy, 4d6 drop lowest or hardcore 3d6, rolled through Critfall.
- The nine SRD species, eight backgrounds (four SRD, four Minecraft-flavoured) and twelve SRD classes.
- Backgrounds hand out ability bonuses, two skills and a starting kit; classes give save proficiencies and a skill list.
- The Confirm page tells your character's story before you lock it in.

### Levelling

- Levels 1–20 from vanilla XP and advancements, announced in chat.
- Proficiency grows with your level, from +2 to +6.
- Ability score improvements at levels 4, 8, 12, 16 and 19, chosen from a Level up! button.

### Stat screen

- A character sheet on a key (K by default) with Overview and Skills tabs.
- Hover any value for a breakdown of every bonus behind it.

### Combat and body

- Attacks roll with STR (melee) or DEX (ranged) plus proficiency, and add that modifier to damage.
- DEX adds to your Armor Class by the light, medium and heavy armor rules.
- CON raises your max health.
- Species set your size, from a half-size Halfling to a towering Goliath.
- STR, DEX and CON tweak knockback, mining speed, bow draw, crossbow reload, breath and exhaustion.
- Critfall spell saves use your Checks save modifier.

### Saves against the world

- DEX saves halve explosion damage and can keep you from catching fire.
- CON saves halve poison, wither and hunger.
- STR saves halve big knockback, and WIS saves halve the Warden's darkness.

### Species traits

- 23 working traits: darkvision, save advantage, resistances, rerolls, a once-a-day last stand, mobs that ignore you and more.

### Social skills

- Press G at a villager, wandering trader or piglin to Persuade, Deceive, Intimidate or Pickpocket.
- Prices, refusals, gossip and iron golems react to how it goes.
- Caught? Witnesses turn on you, golems call for backup, and you can Plead or Lie your way out.
- Intimidate weak hostile mobs into running, or Calm an angry wolf, bee, enderman or golem.
- Passive Insight marks mobs that are after you and warns you of a lit creeper.
- Play a note block or goat horn for a Performance check that charms villagers and piglins.
- Speech bubbles, voices, animations and particles bring every reaction to life.

### Exploration skills

- Athletics for long leaps, tearing through cobwebs and faster climbing.
- Acrobatics to halve fall damage.
- Stealth lets you sneak closer before mobs notice you.
- Perception spots tripwires, and Sleight of Hand disarms them.
- Investigation finds one more item in an already looted chest.
- Nature, Arcana and Religion recall lore about every mob; History about villagers and structures.
- Animal Handling helps you tame, Survival slows hunger, and Medicine shortens poison and other ailments.

### Story and feedback

- Roll results show above the hotbar with a flavor line for every outcome.
- Story death messages when a failed check gets you killed.

### Commands

- `/checks get` for everyone, `/checks help` for a list of commands.
- `/checks set`, `prof`, `roll`, `check`, `level`, `xp` and `reset` for ops.
- `/checks check` and `/checks roll` work with `execute store` in datapack functions.

### Datapacks and config

- Entity profiles set scores, skill bonuses and proficiency per entity type, tag or namespace.
- Species, backgrounds, classes, traits and skills are datapack JSON packs can add, replace or remove.
- Bonus sources: items, armor and effects that give bonuses, advantage or disadvantage.
- Check triggers: use a block, entity or item to roll a check and run a function or loot table.
- Every feature can be switched off on its own in `config/checks/scores.json`.
- Clients without Checks see English text instead of raw translation keys.

### For mod and pack authors

- `ChecksApi` for scores, modifiers, checks, saves and contests, all rolled through Critfall.
- Check events to change or cancel any roll, and levelling events.
- Other mods can add their own sections to the stat screen.
- KubeJS scripts can drive the API; examples in `docs/examples/kubejs/`.
