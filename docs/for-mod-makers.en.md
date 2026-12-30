# For mod makers

[한국어](for-mod-makers.md)

## With tags alone

No code and no dependency. Put one file in your mod or data pack; without Forged to Fit it does nothing.

`data/forgedtofit/tags/item/scythes.json`

```json
{ "values": ["yourmod:bone_scythe"] }
```

| Tag | What it gives |
| --- | --- |
| `forgedtofit:scythes` | Hits everyone in front until a shield stops it. Cuts grass and ripe crops 3×3. |
| `forgedtofit:daggers` | Thrown with a right click, harder from behind, faster in pairs, goes in the sheath. |
| `forgedtofit:rapiers` | Ignores more armour the more the target has. |
| `forgedtofit:gauntlets` | Quick hits all count, and holding the right button halves damage. With Curios it also fights from the hands slot (add it to `curios:hands` too). |
| `forgedtofit:hammers` | Smashes from a fall like a mace, as strongly as its tier allows. |
| `forgedtofit:staves` | Holding the right button spins it and pushes everyone away. |
| `forgedtofit:pillows` | Shoves without hurting. |
| `forgedtofit:sheathable` | Goes in the sheath. |
| `forgedtofit:keeps_own_rules` | None of the above, not even when known by its name. |

- Damage, speed, reach and looks stay those of your weapon.
- A right click that already does something is left alone.
- Common tags such as `c:tools/scythe`, `c:tools/dagger`, `c:tools/rapier` and `c:tools/gauntlet` count as well.
- A `TieredItem` whose id ends in `scythe`, `dagger` or `rapier` is recognised without a tag. The setting `other_mods` turns that off.
- The enchantments for each weapon follow the same tags.

## Shields

How many seconds an axe takes a shield out of use:

`data/forgedtofit/data_maps/item/shield_downtime.json`

```json
{ "values": { "yourmod:bone_shield": 4.0 } }
```

## With code

`com.neighborsbear.forgedtofit.api.Weapon` tells how an item fights: `Weapon.SCYTHE.is(stack)`.

`ScytheItem`, `DaggerItem`, `RapierItem`, `GauntletItem`, `HammerItem`, `StaffItem`, `GunItem` and `TieredShieldItem` in the `item` package can be extended. Put such items in the tags above too. Guns need `GunItem`; rounds, damage and loading time are methods to override.

Run `./gradlew publishToMavenLocal` in this repository, then:

```groovy
repositories { mavenLocal() }
dependencies { implementation 'com.neighborsbear.forgedtofit:forgedtofit:1.21.1-0.2.0' }
```

MIT licensed. Classes may change during 0.x; tag names will not.
