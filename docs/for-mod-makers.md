# 모드 제작자용 설명서

[English](for-mod-makers.en.md)

## 태그만으로 쓰기

코드도, Forged to Fit을 필수로 만들 필요도 없습니다. 모드나 데이터팩에 파일 하나를 넣으면 됩니다. Forged to Fit이 없으면 아무 일도 일어나지 않습니다.

`data/forgedtofit/tags/item/scythes.json`

```json
{ "values": ["yourmod:bone_scythe"] }
```

| 태그 | 적용되는 것 |
| --- | --- |
| `forgedtofit:scythes` | 앞의 적을 모두 벱니다. 방패에 막히면 그 뒤는 못 벱니다. 풀과 다 자란 작물을 3×3으로 벱니다. |
| `forgedtofit:daggers` | 우클릭으로 던지고, 뒤에서 찌르면 더 아프고, 양손에 들면 빨라지고, 단검집에 들어갑니다. |
| `forgedtofit:rapiers` | 상대의 방어력이 높을수록 더 많이 뚫습니다. |
| `forgedtofit:gauntlets` | 빠른 연타가 모두 들어가고, 우클릭을 누르는 동안 피해를 절반만 받습니다. Curios가 있으면 손 칸에서도 싸웁니다(칸에 넣으려면 `curios:hands` 태그도 필요합니다). |
| `forgedtofit:hammers` | 떨어지며 때리면 철퇴처럼 내려찍습니다. 세기는 재료 등급을 따릅니다. |
| `forgedtofit:staves` | 우클릭을 누르는 동안 돌리며 주위를 밀어냅니다. |
| `forgedtofit:pillows` | 다치게 하지 않고 밀치기만 합니다. |
| `forgedtofit:sheathable` | 단검집에 들어갑니다. |
| `forgedtofit:keeps_own_rules` | 위의 어떤 것도 적용하지 않습니다. 이름으로 알아보는 것도 막습니다. |

- 무기의 피해, 속도, 사거리, 모습은 바꾸지 않습니다.
- 우클릭에 이미 다른 기능이 있는 무기는 우클릭 기능을 건드리지 않습니다.
- `c:tools/scythe`, `c:tools/dagger`, `c:tools/rapier`, `c:tools/gauntlet` 같은 공용 태그에 있으면 따로 넣지 않아도 됩니다.
- 재료 등급이 있는 무기(`TieredItem`) 가운데 이름이 `scythe`, `dagger`, `rapier`로 끝나는 것은 태그가 없어도 알아봅니다. 이 기능은 설정 `other_mods`로 끌 수 있습니다.
- 무기마다 어울리는 인챈트도 같은 태그를 따릅니다.

## 방패

도끼에 맞은 뒤 몇 초 동안 못 쓰는지 정합니다.

`data/forgedtofit/data_maps/item/shield_downtime.json`

```json
{ "values": { "yourmod:bone_shield": 4.0 } }
```

## 코드로 쓰기

`com.neighborsbear.forgedtofit.api.Weapon`으로 어떤 아이템이 어느 무기로 싸우는지 물어볼 수 있습니다.

```java
if (Weapon.SCYTHE.is(stack)) { ... }
```

`item` 패키지의 `ScytheItem`, `DaggerItem`, `RapierItem`, `GauntletItem`, `HammerItem`, `StaffItem`, `GunItem`, `TieredShieldItem`은 상속해서 쓸 수 있습니다. 상속한 무기도 위의 태그에 넣어 주세요. 총은 `GunItem`을 상속해야만 만들 수 있고, 발 수, 피해, 장전 시간을 메서드로 바꿉니다.

개발 환경에 넣으려면 이 저장소에서 `./gradlew publishToMavenLocal`을 실행한 뒤 다음을 더합니다.

```groovy
repositories { mavenLocal() }
dependencies { implementation 'com.neighborsbear.forgedtofit:forgedtofit:1.21.1-0.2.0' }
```

라이선스는 MIT입니다. 소스를 가져다 고쳐 써도 됩니다. 0.x 동안에는 클래스 모양이 바뀔 수 있지만 태그 이름은 유지합니다.
