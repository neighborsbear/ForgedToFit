# Forged to Fit

바닐라에 어울리는 무기를 더하고, 인챈트와 모루를 덜 답답하게 고치는 모드입니다. 무기마다 싸우는 방법이 다릅니다. Minecraft 1.21.1 NeoForge용이며, 서버와 클라이언트에 모두 설치합니다. 기능마다 설정에서 끌 수 있습니다.

Weapons that fit in with the vanilla ones, each with its own way to fight, and enchantments and anvils that get in the way less. For Minecraft 1.21.1 on NeoForge, installed on both server and client. Every feature can be turned off.

## 무기

- **단검**: 우클릭하면 바로 던집니다(약 12칸). 뒤에서 찌르면 더 아프고, 양손에 하나씩 들면 빨라집니다. 사거리는 2칸입니다.
- **단검집**: 단검을 64자루까지 넣습니다. 던져서 빈 손을 채워 주고, 주운 단검은 다시 들어갑니다. 휠로 다음에 나올 것을 고릅니다.
- **건틀릿**: 가장 빠르고 가장 짧습니다. 우클릭을 누르고 있으면 받는 피해가 절반이 됩니다.
- **레이피어**: 상대의 갑옷이 두꺼울수록 더 많이 뚫습니다.
- **낫**: 앞의 적을 모두 벱니다. 방패에 막히면 그 뒤는 못 벱니다. 풀과 다 자란 작물은 3x3으로 베입니다.
- **봉**: 우클릭을 누르고 있으면 돌려서 사방의 적을 밀어냅니다.
- **망치**: 만들 수 있는, 철퇴보다 약한 무기입니다.
- **베개**: 아무도 다치지 않습니다. 자는 사람을 깨웁니다.
- **머스킷**: 종이 탄약 세 발을 한 번에 장전해 원할 때 쏩니다. 웅크리고 우클릭하면 빈 만큼 채웁니다. 물속에서는 못 쏩니다.
- **방패**: 나무, 금, 구리, 다이아몬드, 네더라이트. 현수막 무늬를 넣을 수 있습니다.
- 만들 수 없고 찾아야만 얻는 무기도 있습니다.

석궁은 도끼처럼 방패를 뚫습니다.

## 창과 삼지창

- [Backported Spears](https://modrinth.com/mod/backported-spears)나 VanillaBackport 가운데 하나가 있으면 창을 던질 수 있고, 삼지창으로도 찌르고 돌격합니다. 인챈트도 서로 나눠 씁니다.
- **급류**는 웅크릴 때만 날아가고, 아니면 그냥 던집니다. 집전, 충성과 함께 붙습니다.
- **집전**은 3단계까지 있습니다. 뇌우, 비, 마른하늘 순서입니다.
- Trident Spear Backport의 기능이 모두 들어 있으므로 함께 설치하지 않습니다.

## 인챈트와 모루

- **책무**: 던진 창으로 내가 날아갑니다. 던지면 손에 창의 그림자가 남고, 우클릭하면 날아갑니다. 그림자를 버리거나 옮기면 창이 돌아옵니다.
- **타격**: 건틀릿, 봉, 망치, 철퇴의 날카로움입니다.
- **암습**: 단검으로 뒤에서 찌를 때 더 아픕니다.
- **추가 장전**: 머스킷에 들어가는 발 수가 늘어납니다.
- **냉기**(활, 석궁)와 **빙결**(근접 무기): 가루눈처럼 얼립니다.
- 석궁에 무한과 화염, 방패에 가시, 양동이에 무한(모루에서만)이 붙습니다.
- 바닐라에서 함께 못 붙던 인챈트가 함께 붙습니다. 강타, 살충, 찌르기는 하나만 됩니다.
- 모루는 쓸수록 비싸지지 않고 40레벨 한도가 없습니다.

## 다른 모드

모두 없어도 됩니다.

- **Farmer's Delight**: 단검이 식칼 일을 하고, 식칼도 던져집니다. 암습은 Farmer's Delight의 것 하나만 씁니다. 식칼의 공격 사거리는 2칸이 됩니다.
- **Curios**: 건틀릿을 손 칸에 낍니다. 도구를 들면 보이기만 하고, 맨손이면 건틀릿으로 싸웁니다.
- **MineColonies**: 대장장이가 만들 수 있게 태그를 넣었습니다. 아직 게임에서 시험하지 않았습니다.

## 다른 모드에서 쓰기

`DaggerItem`, `GauntletItem`, `RapierItem`, `ScytheItem`, `HammerItem`, `StaffItem`, `GunItem`, `TieredShieldItem`을 상속하고 `forgedtofit:daggers` 같은 태그에 넣으면 같은 규칙으로 움직입니다. 총은 발 수, 피해, 장전 시간을 메서드로 바꿉니다.

## 만들기

```
./gradlew build
./gradlew runGameTestServer          # 시험
./gradlew runGameTestServer -Ppack   # 다른 모드와 함께
./gradlew runTour                    # 화면 사진, 먼저 tools/tour-options.txt를 run-tour/options.txt로 복사
python3 tools/make_data.py           # 모델, 이름, 조합법, 태그, 인챈트
python3 tools/make_textures.py       # 그림
```

## 라이선스

MIT. 자유롭게 가져다 쓰세요.
