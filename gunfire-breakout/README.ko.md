# Gunfire Breakout / 枪火突围

[**中文版**](README.md) **| 한국어**

> 2026학년도 2학기 Java 프로그래밍 기말 프로젝트  
> 작성자: 오이청(Ouicheng) · 학번: 24143954  
> GitHub: https://github.com/ouicheng/ostep-codespace-lab)  
> 난이도: 중간 · 1인 플레이 · 2D 탑다운 슈팅  
> 버전: v2.0 (6개 스테이지 + 3지선다 강화 + 무한 모드)

!\[메인 메뉴](docs/images/menu.png)

## 프로젝트 개요

Gunfire Breakout(枪火突围)은 Java Swing과 Java2D로 제작한 2D 탑다운 슈팅 게임입니다. 플레이어는 6개의 봉쇄 구역을 차례로 돌파하며 세 종류의 무기, 대시, 엄폐물, 그리고 스테이지 클리어 후 얻는 강화를 활용해 최종 보스까지 도달해야 합니다.

v2.0에서는 기존의 단일 5웨이브 구성을 다음과 같이 확장했습니다.

* 6개의 대형 스테이지. 스테이지마다 고유한 엄폐물 배치, 색상 테마, 웨이브 구성이 있습니다.
* 스테이지를 하나 완료할 때마다 3장의 강화 카드 중 1장을 선택합니다.
* 돌진병, 방패병, 저격병, 최종 보스 '종언 코어'가 추가되었습니다.
* 메인 메뉴에서 진입하는 별도의 무한 모드가 추가되었습니다.
* 캠페인과 무한 모드의 최고 점수, 최고 스테이지/웨이브를 각각 저장합니다.

외부 라이브러리, 이미지 파일, 오디오 파일, 게임 엔진을 사용하지 않았습니다. 캐릭터, 배경, 이펙트, HUD, 메뉴, 강화 화면은 모두 Java2D로 실시간 렌더링합니다.

### 주요 특징

* 6개 캠페인 스테이지, 스테이지당 2웨이브, 총 96명의 적
* 캠페인 모드와 무한 모드
* 스테이지 또는 무한 웨이브 클리어 후 3지선다 강화
* 중첩 가능한 10종 강화(영구 능력 + 즉시 사용 아이템)
* 3종 무기, 6종 일반 적, 2종 보스
* 엄폐물에 의한 이동·탄환·시야 차단
* 스테이지별로 다른 맵 레이아웃과 테마 색상
* 보스 체력 바, 웨이브 진행도, 보유 강화 수, 최고 기록 HUD
* 외부 리소스가 필요 없는 벡터 그래픽

## 프로젝트 정보

|항목|내용|
|-|-|
|작성자|오이청(Ouicheng)|
|학번|24143954|
|GitHub|[github.com/ouicheng](https://github.com/ouicheng)|
|과목|2026학년도 2학기 Java 프로그래밍|
|프로젝트 유형|개인 기말 프로젝트|
|난이도|중간|
|게임 모드|캠페인 모드(6개 스테이지) / 무한 모드|
|실행 환경|JDK 17 이상, Windows / macOS / Linux|
|GUI|Java Swing + Java2D|
|문서 언어|한국어 / 中文|
|외부 의존성|없음|
|저장 파일|`\~/.gunfire-breakout/save.txt`|
|코드 규모|Java 파일 34개, 약 5,300줄(공백 제외, 주석 포함)|

## 실행 방법

### 요구 사항

* JDK 17 이상
* 키보드와 마우스
* 1024 × 680 이상의 화면 해상도

Maven이나 Gradle 없이 `javac`와 `jar`만 사용합니다.

### Windows

프로젝트 루트에서 다음을 실행합니다.

```bat
build.bat
run.bat
```

`run.bat`은 빌드 결과물이 없으면 자동으로 `build.bat`을 실행합니다. 빌드 결과물은 다음 경로에 생성됩니다.

```text
build\\GunfireBreakout.jar
```

직접 실행할 경우:

```bat
java -jar build\\GunfireBreakout.jar
```

### macOS / Linux

```sh
chmod +x build.sh run.sh
./run.sh
```

또는 `./build.sh` 실행 후 `java -jar build/GunfireBreakout.jar`로 실행할 수 있습니다.

### IntelliJ IDEA

1. 프로젝트 루트를 IDEA로 엽니다.
2. `src/main/java`를 Sources Root로 지정합니다.
3. Project SDK를 JDK 17 이상으로 설정합니다.
4. `com.gunfire.Main`을 실행합니다.

빌드 스크립트는 UTF-8 인코딩을 명시합니다. IDE에서 한글이나 중국어가 깨져 보이면 프로젝트 인코딩을 UTF-8로 설정하면 됩니다.

## 조작법

### 메인 메뉴

|조작|동작|
|-|-|
|`1` / `Enter` / `Space`|캠페인 모드 시작|
|`2` / `E`|무한 모드 시작|
|모드 카드 마우스 클릭|해당 모드 시작|
|`H`|조작 설명 열기|

### 전투

|조작|키|
|-|-|
|이동|`W` `A` `S` `D`|
|조준|마우스 이동|
|사격|마우스 왼쪽 버튼 유지|
|대시|`Space` (대시 중 무적, 사격 불가)|
|재장전|`R`|
|무기 전환|`1` / `2` / `3` 또는 마우스 휠|
|일시정지|`Esc` 또는 `P`|

### 강화 선택

|조작|동작|
|-|-|
|`1` / `2` / `3`|해당 위치의 강화 선택|
|카드 마우스 클릭|해당 강화 선택|

### 결산 화면

|조작|동작|
|-|-|
|`R` / `Enter`|같은 모드로 다시 시작|
|`Esc`|메인 메뉴로 이동|

게임 창이 포커스를 잃으면 자동으로 일시정지됩니다.

!\[조작 설명](docs/images/help.png)

## 1\. 주제 선정 이유

### 1.1 배경

기말 프로젝트는 한 학기 동안 배운 Java 문법과 라이브러리를 실제로 사용해 완성도 있는 프로그램을 만드는 것이 목표였습니다. 게임은 그래픽, 이벤트 처리, 애니메이션 루프, 컬렉션, 상속, 다형성, 파일 입출력을 한 번에 연습하기에 적합합니다.

2D 탑다운 슈팅을 선택한 이유는 다음과 같습니다.

1. 조작과 피드백이 직관적이어서 플레이어가 규칙을 빠르게 이해할 수 있습니다.
2. 플레이어, 무기, 적, 탄환, 웨이브, UI의 역할이 비교적 명확하게 분리됩니다.
3. 규칙의 조합만으로 난이도와 콘텐츠를 확장할 수 있어 개인 프로젝트에 적합합니다.

### 1.2 v2.0으로 확장한 이유

처음 만든 버전은 5웨이브와 1명의 보스로 구성되어 있었습니다. 한 번 클리어한 뒤에는 맵, 적 순서, 공략이 거의 동일해서 다시 플레이할 이유가 부족했습니다.

그래서 v2.0에서는 두 가지를 중심으로 확장했습니다.

* **한 판 안에서의 성장**: 6개 스테이지로 나누고 스테이지마다 3지선다 강화를 제공했습니다.
* **반복 플레이**: 무한 모드를 추가하고, 웨이브가 올라갈수록 적의 수와 능력치가 증가하도록 만들었습니다.

이 방식은 네트워크, 3D, 물리 엔진 같은 범위를 늘리지 않으면서도 게임의 볼륨과 완성도를 높일 수 있었습니다.

### 1.3 중간 난이도로 설정한 이유

프로젝트에는 온라인 기능, 3D 렌더링, 외부 게임 엔진, 리소스 로더가 없습니다. 대신 Java 표준 라이브러리만 사용해 다음을 직접 구현했습니다.

* 게임 루프와 상태 관리
* 플레이어 이동, 조준, 사격, 충돌
* 적 종류별 AI와 탄막 패턴
* 6개 스테이지의 데이터와 진행 구조
* 3지선다 강화와 능력치 중첩
* 무한 모드의 웨이브 생성과 난이도 스케일링
* HUD, 메뉴, 일시정지, 결산 화면
* 캠페인/무한 모드별 최고 기록 저장

기능 수는 적지 않지만, 각 시스템은 현재 코드와 보고서로 충분히 설명할 수 있는 범위 안에 있습니다.

### 1.4 과목 내용과의 연결

|과목 내용|프로젝트에서의 사용|
|-|-|
|클래스, 객체, 상속, 다형성|`Enemy` 추상 클래스와 8개 구체 적 클래스|
|컬렉션과 제네릭|적, 탄환, 강화 후보, 파티클 목록|
|열거형|게임 모드, 게임 상태, 웨이브 단계, 적 종류, 강화|
|Swing 이벤트|키보드, 마우스, 창 포커스, 메뉴/강화 선택|
|Java2D|맵, 캐릭터, HUD, 메뉴, 강화 카드, 보스 체력 바|
|예외 처리|저장 파일 읽기/쓰기 실패 시 게임 속행|
|파일 입출력|캠페인/무한 모드 최고 기록 저장|
|기본 알고리즘|원·사각형·선분 충돌, 국소 회피, 능력치 스케일링|

### 1.5 목표

* 첫 스테이지부터 최종 보스까지 이어지는 완전한 캠페인을 만든다.
* 강화 선택이 실제 전투 수치와 플레이 스타일을 바꾸도록 한다.
* 무한 모드에서 명확한 난이도 상승 곡선을 만든다.
* 메뉴, HUD, 강화, 결산 화면의 디자인을 통일한다.
* 저장소를 clone한 뒤 JDK만으로 빌드하고 실행할 수 있게 한다.

## 2\. 관련 연구

### 2.1 탑다운 슈팅과 웨이브 구조

탑다운 슈팅은 이동과 조준을 분리하는 경우가 많습니다. 《Robotron: 2084》(1982)는 이동과 사격 방향을 분리한 초기 아케이드 게임이고, 《Geometry Wars: Retro Evolved》(2005)는 파티클, 콤보, 점수 경쟁을 강화했습니다.

웨이브 생존 게임은 전투를 짧은 구간으로 나눕니다. 《Vampire Survivors》와 《Brotato》는 웨이브 사이의 성장을 통해 반복 플레이를 유도합니다. 본 프로젝트도 각 스테이지를 2개의 웨이브로 나누고, 스테이지 종료 시 강화를 제공하는 구조를 참고했습니다.

### 2.2 3지선다와 빌드 다양성

3지선다는 로그라이트 계열에서 자주 사용되는 선택 방식입니다. 《Hades》의 축복 선택과 《Slay the Spire》의 카드 보상은 제한된 후보 중 하나를 고르게 하여 매 판의 흐름을 다르게 만듭니다.

본 프로젝트는 카드 덱이나 무기 옵션 대신 10종의 중첩 가능한 강화를 사용합니다. 공격력, 생명력, 연사 속도, 재장전, 이동 속도, 대시 쿨다운, 피해 감소, 흡혈, 아이템 획득 범위, 즉시 보급이 서로 다른 방식으로 전투에 영향을 줍니다. 플레이어는 공격적인 빌드와 생존형 빌드 중에서 선택할 수 있습니다.

### 2.3 게임 루프와 게임 감각(Game Feel)

Nystrom의 《Game Programming Patterns》\[4]은 게임 루프, 업데이트 메서드, 오브젝트 풀 등의 패턴을 설명합니다. 본 프로젝트는 Swing Timer를 루프 드라이버로 사용하고, 매 프레임 실제 경과 시간을 계산하여 플레이어, 적, 탄환, 보급, 파티클, 웨이브 상태를 순서대로 갱신합니다.

Swink의 《Game Feel》\[6]은 입력 반응, 애니메이션, 파티클 등이 게임의 손맛을 만든다고 설명합니다. 본 프로젝트에는 사운드가 없기 때문에 총구 화염, 탄피, 피격 섬광, 파괴 파티클, 보스 체력 바, 크로스헤어 히트 마커, 피격 시 붉은 비네트를 통해 시각적 피드백을 보강했습니다.

### 2.4 적 이동과 회피

Reynolds의 군집 모델\[5]은 seek, separation과 같은 조향 행동을 설명합니다. 본 프로젝트는 적이 플레이어를 추적하고, 적끼리 겹치지 않도록 분리 벡터를 적용하며, 엄폐물에 막히면 접선 방향으로 우회하도록 구현했습니다.

방패병은 플레이어를 향해 천천히 회전하도록 했습니다. 따라서 정면에서는 방패 피해 감소가 적용되지만, 플레이어가 측면이나 후면으로 돌아가면 일반 피해를 줄 수 있습니다.

### 2.5 난이도와 실패 경험

Csikszentmihalyi의 몰입 이론\[8]은 도전과 능력의 균형이 중요하다고 설명합니다. 본 프로젝트는 새로운 적을 단계적으로 소개하고, 스테이지 사이에 회복과 강화 기회를 제공합니다.

Juul의 《The Art of Failure》\[9]는 실패를 이해할 수 있어야 재도전으로 이어진다고 설명합니다. 그래서 결산 화면에 도달 스테이지/웨이브, 처치 수, 명중률, 생존 시간, 최고 기록을 표시합니다.

### 2.6 참고 작품과 차이점

|참고 작품|참고한 요소|본 프로젝트의 선택|
|-|-|-|
|Robotron: 2084|이동과 조준 분리, 아레나 전투|이동/마우스 조준 분리|
|Geometry Wars|파티클, 점수 중심 플레이|파티클과 점수, 콤보는 제외|
|Vampire Survivors|웨이브, 성장 선택|웨이브 클리어 후 3지선다 강화|
|Brotato|짧은 웨이브, 회복과 성장|스테이지 보급과 강화, 상점 제외|
|Hades / Slay the Spire|선택에 따른 빌드 차이|10종 중첩 강화, 카드 덱 제외|
|Enter the Gungeon|대시, 무기 전환, 보스전|대시와 무기 전환, 방 생성 제외|

참고 작품의 코드, 이미지, 사운드, 레벨 데이터를 복사하지 않았습니다. 메커니즘 수준의 아이디어만 참고했습니다.

### 2.7 기술 자료

Swing의 사용자 정의 그리기\[1], EDT와 Swing Timer\[2], Java2D API\[3]를 참고했습니다. README 구성은 GitHub 문서\[11]를 참고했습니다.

## 3\. 프로그램 설계

### 3.1 요구 사항

|모듈|요구 사항|
|-|-|
|모드 선택|메인 메뉴에서 캠페인/무한 모드 선택|
|캠페인|6개 스테이지, 스테이지당 2웨이브|
|스테이지 보상|스테이지 완료 후 3지선다 강화|
|강화|3개 후보 중 1개 선택, 같은 판에서 중첩 적용|
|무한 모드|무한 웨이브, 웨이브마다 강화, 점점 강해지는 적|
|플레이어|이동, 조준, 사격, 대시, 피격, 생명력, 무기 전환, 재장전|
|무기|권총, 산탄총, 전술 소총|
|적|일반 적 6종, 보스 2종, 각기 다른 행동|
|맵|스테이지별 엄폐물 배치, 이동·탄환·시야 차단|
|웨이브|준비, 전투, 클리어, 보상 단계|
|보급|체력 보급, 탄약 보급, 획득 범위와 만료|
|저장|캠페인 및 무한 모드 최고 기록 분리 저장|
|UI|메뉴, 도움말, HUD, 강화 카드, 일시정지, 결산|

비기능 요구 사항:

* 외부 라이브러리와 외부 리소스 없이 실행
* 1024 × 680 고정 캔버스
* Swing 이벤트 스레드에서만 게임 상태 갱신
* 프레임 간격 상한으로 충돌 터널링 방지
* 저장 실패가 게임 진행을 막지 않음
* 창 포커스 상실 시 자동 일시정지

### 3.2 프로젝트 구조

```text
gunfire-breakout/
├── src/main/java/com/gunfire/
│   ├── Main.java
│   ├── GameFrame.java
│   ├── GamePanel.java
│   ├── GameConfig.java
│   ├── GameState.java
│   ├── GameMode.java
│   ├── InputState.java
│   ├── Collision.java
│   ├── SaveData.java
│   ├── World.java
│   ├── LevelDefinition.java
│   ├── LevelCatalog.java
│   ├── WaveDefinition.java
│   ├── EndlessDirector.java
│   ├── Upgrade.java
│   ├── entity/
│   │   ├── Player.java
│   │   ├── Weapon.java
│   │   ├── WeaponType.java
│   │   ├── Bullet.java
│   │   ├── Enemy.java
│   │   ├── EnemyKind.java
│   │   ├── Runner.java
│   │   ├── Shooter.java
│   │   ├── Tank.java
│   │   ├── Charger.java
│   │   ├── Aegis.java
│   │   ├── Sniper.java
│   │   ├── Commander.java
│   │   ├── Overlord.java
│   │   ├── Pickup.java
│   │   ├── PickupType.java
│   │   ├── Particle.java
│   │   └── Obstacle.java
│   └── render/
│       └── GameRenderer.java
├── docs/images/
├── build.bat / build.sh
├── run.bat / run.sh
├── README.md
└── README.ko.md
```

### 3.3 전체 구조

```mermaid
classDiagram
    class GamePanel
    class World
    class Player
    class Enemy
    class Runner
    class Shooter
    class Tank
    class Charger
    class Aegis
    class Sniper
    class Commander
    class Overlord
    class Weapon
    class WeaponType
    class Bullet
    class Pickup
    class Particle
    class Obstacle
    class LevelDefinition
    class LevelCatalog
    class WaveDefinition
    class EndlessDirector
    class Upgrade
    class GameRenderer
    class InputState
    class SaveData
    class GameMode

    GamePanel --> World
    GamePanel --> GameRenderer
    GamePanel --> InputState
    GamePanel --> SaveData
    GamePanel --> GameMode
    World --> LevelCatalog
    World --> LevelDefinition
    World --> WaveDefinition
    World --> EndlessDirector
    World --> Upgrade
    World "1" o-- "1" Player
    World "1" o-- "0..\*" Enemy
    World "1" o-- "0..\*" Bullet
    World "1" o-- "0..\*" Pickup
    World "1" o-- "0..\*" Particle
    LevelDefinition "1" o-- "2" WaveDefinition
    LevelDefinition "1" o-- "4..6" Obstacle
    Player "1" \*-- "3" Weapon
    Weapon --> WeaponType
    Enemy <|-- Runner
    Enemy <|-- Shooter
    Enemy <|-- Tank
    Enemy <|-- Charger
    Enemy <|-- Aegis
    Enemy <|-- Sniper
    Enemy <|-- Commander
    Enemy <|-- Overlord
```

`GamePanel`은 창 루프와 상태 전환을 담당하고, `World`는 전투와 진행을 담당합니다. 스테이지 데이터는 `LevelCatalog`에, 무한 모드 생성은 `EndlessDirector`에 분리했습니다. 이 구조 덕분에 스테이지를 추가할 때 `World` 코드를 크게 수정하지 않아도 됩니다.

### 3.4 게임 상태

```mermaid
stateDiagram-v2
    \[\*] --> MENU
    MENU --> PLAYING: 1 / 2 / 모드 카드 클릭
    MENU --> MENU: H 도움말
    PLAYING --> PAUSED: Esc / P
    PAUSED --> PLAYING: Esc / P
    PLAYING --> UPGRADE: 스테이지 또는 웨이브 클리어
    UPGRADE --> PLAYING: 강화 선택 후 다음 스테이지/웨이브
    UPGRADE --> VICTORY: 6번째 스테이지 강화 완료
    PLAYING --> GAME\_OVER: 생명력 0
    GAME\_OVER --> PLAYING: R / Enter
    GAME\_OVER --> MENU: Esc
    VICTORY --> PLAYING: R / Enter
    VICTORY --> MENU: Esc
```

`World` 내부에는 별도의 웨이브 상태가 있습니다.

* `PREPARING`: 다음 웨이브 대기
* `FIGHTING`: 전투 진행
* `CLEARING`: 적 탄환 제거, 보급 생성, 점수 정산
* `REWARD`: 3지선다 강화 대기

### 3.5 6개 캠페인 스테이지

|스테이지|코드|이름|추가 위협|적 수|
|-|-|-|-|-:|
|1|A-01|외곽 통로|없음|12|
|2|B-02|폐기 창고|돌진병|18|
|3|C-03|원자로 하층|방패병|15|
|4|D-04|정비 터널|저격병|15|
|5|E-05|지휘 본부|중장갑 지휘관|15|
|6|F-06|봉쇄 코어|종언 코어|21|

각 스테이지는 2웨이브로 구성되며 총 96명의 적이 등장합니다. 스테이지가 바뀌면 엄폐물 배치와 테마 색상도 바뀝니다.

### 3.6 웨이브 구성

|스테이지|1웨이브|2웨이브|
|-|-|-|
|A-01|돌격병 4|돌격병 5 + 사수 3|
|B-02|돌격병 4 + 사수 2 + 돌진병 2|돌격병 4 + 사수 2 + 돌진병 4|
|C-03|돌격병 2 + 사수 3 + 방패병 2|사수 2 + 돌진병 3 + 방패병 2 + 중장갑병 1|
|D-04|돌격병 3 + 돌진병 2 + 저격병 2|돌진병 3 + 방패병 1 + 저격병 2 + 중장갑병 2|
|E-05|사수 3 + 돌진병 2 + 방패병 2 + 중장갑병 1|돌진병 2 + 방패병 2 + 저격병 2 + 지휘관|
|F-06|돌진병 3 + 방패병 3 + 저격병 3 + 중장갑병 2|사수 4 + 돌진병 3 + 방패병 2 + 종언 코어|

### 3.7 적 종류

|적|체력|이동 속도|접촉 피해|점수|행동|
|-|-:|-:|-:|-:|-|
|돌격병(Runner)|35|132|9|100|추적 및 약한 지그재그 이동|
|사수(Shooter)|55|84|6|150|190–300px 거리 유지, 시야 확보 후 0.42초 조준 사격|
|중장갑병(Tank)|190|56|18|300|느리게 접근하는 고체력 근접형|
|돌진병(Charger)|70|94|14|220|0.55초 예비 동작 후 470px/s로 0.28초 돌진|
|방패병(Aegis)|120|62|12|280|방패 2.4초/과부하 1.5초, 정면 피해 65% 감소, 회전 느림|
|저격병(Sniper)|65|72|7|230|0.9초 적색 조준선 후 1120px/s, 18피해 탄환 발사|
|중장갑 지휘관(Commander)|640|47|22|1500|7발 부채꼴과 16발 원형 탄막 교대|
|종언 코어(Overlord)|1700|42|30|4000|부채꼴, 원형, 5회 나선 탄막, 체력 50% 이하 시 공격 가속|

### 3.8 무기

|무기|피해|탄창|초기 예비 탄약|발사 간격|재장전|특징|
|-|-:|-:|-:|-:|-:|-|
|권총|20|12|무한|0.18초|1.15초|안정적, 예비 탄약 무한|
|산탄총|12 × 7|6|18|0.80초|1.60초|근거리 폭발력, 7발 확산|
|전술 소총|10|30|90|0.09초|1.70초|중장거리 지속 화력|

산탄총은 탄환 7개가 각각 피해와 명중 판정을 가집니다. 무기를 바꾸면 진행 중이던 재장전은 취소됩니다.

### 3.9 강화 시스템

스테이지 또는 무한 웨이브 클리어 시 10종 중 3종을 무작위로 제시합니다. 선택한 강화는 이번 판 동안 중첩됩니다.

|강화|분류|효과|
|-|-|-|
|관통 탄두|능력|모든 무기 피해 +15%|
|강화 장갑|능력|최대 생명력 +20, 생명력 20 회복|
|고속 방아쇠|능력|연사 속도 +8%|
|신속 재장전|능력|재장전 속도 +15%|
|경량 외골격|능력|이동 속도 +7%|
|대시 커패시터|능력|대시 쿨다운 -12%|
|복합 방어구|능력|받는 피해 -8% (곱연산)|
|흡혈 탄두|능력|적 처치 시 생명력 +2|
|자기 회수|능력|보급 획득 범위 +25|
|전장 보급|아이템|모든 탄약 충전, 생명력 25 회복|

강화 화면에는 현재 생명력, 피해 배율, 연사, 재장전, 이동 속도, 피해 감소율이 표시됩니다.

캠페인에서 다음 스테이지로 넘어갈 때는 최대 생명력의 20%를 회복하고 모든 예비 탄약을 보충합니다. 무한 모드에서는 자동 회복이 없으므로 보급 아이템과 강화 선택으로 상태를 관리해야 합니다.

### 3.10 무한 모드

무한 모드에서는 웨이브가 올라갈수록 적 종류가 해금됩니다.

|웨이브|해금|
|-|-|
|1|돌격병|
|2|사수|
|3|돌진병|
|4|방패병|
|5|저격병, 중장갑 지휘관(5웨이브 보스)|
|6|중장갑병|
|10|종언 코어(10웨이브 보스)|

난이도 규칙:

* 웨이브 예산: `5 + 웨이브 × 2`, 최대 28
* 일반 적 수 상한: 20
* 체력 배율: `1 + 0.085 × (웨이브 - 1)`, 최대 7배
* 이동 속도 배율: `1 + 0.009 × (웨이브 - 1)`, 최대 1.35배
* 피해 배율: `1 + 0.04 × (웨이브 - 1)`, 최대 3.4배
* 5, 15, 25… 웨이브: 중장갑 지휘관
* 10, 20, 30… 웨이브: 종언 코어
* 웨이브 클리어마다 3지선다 강화
* 무한 모드는 승리 조건이 없으며, 최고 점수와 최고 웨이브를 기록합니다.

무한 모드에서는 웨이브마다 6개 스테이지의 맵 레이아웃과 테마 색상이 순환합니다.

### 3.11 점수와 저장

점수는 다음으로 구성됩니다.

1. 적 처치 점수
2. 캠페인 웨이브 클리어 보너스: `200 + 스테이지 번호 × 80 + 웨이브 번호 × 40`
3. 스테이지 마지막 웨이브 추가 보너스: `스테이지 번호 × 250`
4. 무한 모드 웨이브 클리어 보너스: `250 + 웨이브 × 70`

캠페인 이론상 최고 점수는 35,350점입니다.

최고 기록은 `\~/.gunfire-breakout/save.txt`에 저장됩니다.

```text
campaignBest=35350
campaignBestLevel=6
endlessBest=33230
endlessBestWave=13
```

캠페인과 무한 모드는 각각 점수와 진행도를 저장합니다. 이전 버전의 `best=` 키만 있는 저장 파일은 캠페인 점수로 호환됩니다.

## 4\. 프로그램 구현

### 4.1 게임 루프와 입력

`GamePanel`의 `javax.swing.Timer`가 16ms 간격으로 갱신을 시작합니다. 매 tick마다 `System.nanoTime()`으로 경과 시간을 구하고, 0.05초를 상한으로 제한합니다.

```java
long now = System.nanoTime();
double dt = (now - lastFrameNanos) / 1\_000\_000\_000.0;
lastFrameNanos = now;
dt = Math.max(0, Math.min(0.05, dt));
```

입력은 `InputState`가 관리합니다.

* 이동과 연속 사격은 눌림 상태를 확인합니다.
* 대시, 재장전, 무기 전환, 일시정지는 단일 프레임 입력을 확인합니다.
* 프레임 종료 시 단일 프레임 입력을 지웁니다.
* 창 포커스를 잃으면 모든 입력을 초기화합니다.

### 4.2 캠페인과 무한 모드 진행

`World`는 `GameMode`에 따라 진행 방식을 바꿉니다.

* `startCampaign()`: 상태 초기화, 플레이어 생성, 1스테이지 로드
* `startEndless()`: 플레이어 생성, `beginEndlessWave(1)` 호출
* `loadCampaignLevel()`: 엄폐물, 테마, 웨이브, HUD 데이터 교체
* `beginEndlessWave()`: 무한 웨이브 생성, 능력치 배율 적용, 맵 순환

스테이지의 두 웨이브를 모두 끝내면 `beginUpgrade()`가 호출됩니다. 무한 모드는 매 웨이브 종료 시 같은 흐름을 사용합니다.

### 4.3 강화 적용

강화는 다음 순서로 동작합니다.

1. `World.beginUpgrade()`가 무작위로 3개의 서로 다른 강화를 선택하고 `upgradePending`을 true로 설정합니다.
2. `GamePanel`이 이를 감지해 `GameState.UPGRADE`로 전환하고 전투 갱신을 멈춥니다.
3. 플레이어가 카드나 숫자 키로 선택하면 `World.chooseUpgrade(index)`가 호출됩니다.
4. `Player.applyUpgrade()`가 실제 능력치를 변경합니다.
5. 캠페인이면 다음 스테이지, 무한 모드이면 다음 웨이브로 이동합니다. 6번째 스테이지 강화 선택 후에는 승리합니다.

```java
case DAMAGE:
    damageMultiplier \*= 1.15;
    break;
case VITALITY:
    maxHealth += 20;
    heal(20);
    break;
case FIRE\_RATE:
    fireRateMultiplier \*= 1.08;
    break;
case ARMOR:
    damageTakenMultiplier \*= 0.92;
    break;
```

무기 쿨다운과 재장전은 `Weapon.fire(cooldownScale)`, `Weapon.startReload(speedMultiplier)`에 배율을 전달하여 처리합니다. 무기마다 별도의 강화 코드를 만들지 않아도 됩니다.

### 4.4 사격과 충돌

총알은 플레이어 중심에서 7px 앞에서 생성됩니다. 총구 위치에서 바로 생성하면 적이 총구와 플레이어 중심 사이에 있을 때 빗나갈 수 있기 때문입니다. 시각적인 총구 화염은 기존처럼 총구 끝에 그립니다.

충돌은 현재 위치만 검사하지 않고 이전 위치와 현재 위치를 잇는 선분을 사용합니다.

```java
public static boolean segmentCircle(double x1, double y1, double x2, double y2,
                                    double cx, double cy, double radius) {
    return Line2D.ptSegDistSq(x1, y1, x2, y2, cx, cy) <= radius \* radius;
}
```

고속 탄환이 한 프레임 동안 적을 지나칠 수 있는 문제를 막기 위해서입니다. 엄폐물 충돌에도 선분-사각형 검사를 사용합니다.

방패병은 공격 방향을 추가로 전달받습니다. 정면에서 온 공격이고 방패가 활성화되어 있으면 피해를 35%만 받습니다.

### 4.5 적 AI

* `Runner`: 플레이어 추적과 약한 지그재그
* `Shooter`: 거리 유지와 시야 확보 후 조준 사격
* `Tank`: 느린 추적과 높은 접촉 피해
* `Charger`: 예비 동작 후 방향을 고정하고 돌진
* `Aegis`: 방패 활성/과부하 주기, 느린 회전
* `Sniper`: 원거리 유지, 적색 조준선, 고속 탄환
* `Commander`: 부채꼴/원형 탄막 교대
* `Overlord`: 부채꼴, 원형, 나선 탄막, 50% 이하에서 공격 가속

적끼리 겹치지 않도록 분리 벡터를 적용합니다. 엄폐물에 막히면 x/y축 슬라이드를 시도하고, 유효 이동량이 부족하면 접선 방향으로 0.9초간 우회합니다.

### 4.6 무한 모드 스케일링

`EndlessDirector`가 웨이브를 생성하고 배율을 제공합니다. 적 생성 직후 다음을 적용합니다.

```java
enemy.scaleStats(healthScale, speedScale, damageScale);
```

적 탄환 피해는 `World.spawnEnemyBullet()`에서 `enemyDamageMultiplier`를 곱해 일괄 처리합니다. 새로운 적 클래스도 같은 스케일링 규칙을 자동으로 따릅니다.

### 4.7 화면과 HUD

모든 비엔티티 UI는 `GameRenderer`가 그립니다.

* 플레이어: 원형 몸체, 어깨 장갑, 총열, 이동 위상에 따른 발
* 돌격병: 다이아몬드 외골격과 발톱
* 사수: 보라색 육각형 장갑과 충전 표시
* 중장갑병: 궤도, 팔각형 장갑, 체력 바
* 돌진병: 노란 쐐기형 장갑과 돌진 잔상
* 방패병: 파란 장갑과 전방 아크 방패
* 저격병: 긴 총열과 적색 조준선
* 지휘관: 붉은 중장갑 링과 금색 코어
* 종언 코어: 회전 기어 링과 격노 상태 광원

스테이지별 강조색이 지면, 위험 표시, HUD 라벨에 적용됩니다. 무한 모드에서는 웨이브마다 배치와 색상이 바뀝니다.

HUD는 생명력, 대시 충전, 보유 강화 수, 스테이지/웨이브, 남은 적, 점수, 보스 체력 바를 표시합니다. 강화 화면은 현재 빌드 수치를 함께 보여줍니다.

### 4.8 저장과 포커스 처리

`SaveData`는 캠페인 최고 점수/최고 스테이지, 무한 최고 점수/최고 웨이브를 각각 저장합니다. 저장 위치는 사용자 홈 디렉터리이며 저장소를 오염시키지 않습니다.

창이 비활성화되면 `GameFrame`이 `GamePanel.onWindowDeactivated()`를 호출합니다. 전투 중이면 자동 일시정지하고 입력을 초기화합니다.

## 5\. 실행 및 결과

### 5.1 테스트 환경

|항목|값|
|-|-|
|운영체제|Windows 11|
|JDK|Oracle JDK 21.0.12|
|컴파일 대상|Java 17|
|빌드|`javac --release 17` + `jar`|
|창 크기|1024 × 680|
|결과물|`build/GunfireBreakout.jar`|

`build.bat`으로 jar 생성을 확인했고, `Main-Class`는 `com.gunfire.Main`입니다.

### 5.2 실행 화면

메인 메뉴:

!\[메인 메뉴](docs/images/menu.png)

캠페인 5스테이지 보스전:

!\[캠페인 전투](docs/images/gameplay.png)

스테이지 클리어 후 3지선다 강화:

!\[강화 선택](docs/images/upgrade.png)

무한 모드 10웨이브:

!\[무한 모드](docs/images/endless.png)

최종 클리어 결산:

!\[클리어 결산](docs/images/victory.png)

조작 설명:

!\[조작 설명](docs/images/help.png)

### 5.3 기능 테스트

|번호|테스트|기대 결과|결과|
|-|-|-|-|
|1|실행 및 메인 메뉴|두 모드 카드 표시|통과|
|2|모드 선택|1/2 또는 카드 클릭으로 진입|통과|
|3|플레이어 이동|WASD 이동, 맵/엄폐물 통과 불가|통과|
|4|조준과 사격|마우스 방향 조준, 크로스헤어/탄도 일치|통과|
|5|무기 3종|숫자/휠 전환, HUD 동기화|통과|
|6|강화 적용|능력치와 전투 결과 즉시 변화|통과|
|7|스테이지 보상|3장의 서로 다른 강화 카드 표시|통과|
|8|캠페인 승리|6스테이지 완료 후 승리|통과|
|9|무한 모드|웨이브 증가, 매 웨이브 강화|통과|
|10|돌진병|예비 동작 후 돌진, 회피 가능|통과|
|11|방패병|정면 피해 감소, 측면/과부하 시 정상 피해|통과|
|12|저격병|조준선 이후 사격, 엄폐물에 차단|통과|
|13|보스|지휘관/종언 코어 체력 바와 탄막|통과|
|14|일시정지/포커스|수동 및 자동 일시정지|통과|
|15|저장|두 모드의 최고 기록 유지|통과|

### 5.4 자동 회귀 테스트

자동 입력 스크립트로 흐름을 검증했습니다. 테스트 중에는 무작위 사망을 막기 위해 플레이어 생명력을 고정했습니다.

**캠페인**

* 6개 스테이지, 12개 웨이브 완료
* 96명의 적 처치
* 6회 강화 선택
* 최종 점수 35,350
* 승리 조건 정상 발생

**무한 모드**

* 12개 웨이브 클리어 후 13웨이브 진입
* 107명 처치
* 12회 강화 선택
* 5웨이브 지휘관, 10웨이브 종언 코어 정상 등장
* 최고 점수 33,230

이 결과는 고정 생명력 상태의 흐름 검증이며, 실제 난이도는 플레이어의 회피와 강화 선택에 따라 달라집니다.

### 5.5 성능

1024 × 680 오프스크린 캔버스에서 종언 코어 보스전을 포함한 600프레임의 “업데이트 + 렌더링”을 측정했습니다. 평균 약 14.5ms/frame으로, 60 FPS 예산인 16.7ms 이내였습니다.

### 5.6 개발 중 해결한 문제

**근접 적 명중 불가**  
총구 위치에서 탄환을 생성하면 적이 총구와 플레이어 사이에 있을 때 빗나갔습니다. 탄환 생성 위치를 플레이어 중심에서 7px 앞으로 옮겼습니다.

**엄폐물 모서리에 끼는 적**  
x/y축 슬라이드만으로는 모서리에서 멈췄습니다. 접선 방향 우회 상태를 추가하고 0.9초간 유지하도록 했습니다.

**방패병이 너무 강함**  
항상 정면을 바라보는 방패는 사실상 상시 피해 감소였습니다. 방패 활성/과부하 주기와 느린 회전을 추가해 측면 공격과 타이밍 공격이 가능해졌습니다.

**무한 모드 밸런스**  
웨이브 수만 늘리면 강화를 얻은 플레이어가 너무 쉬워지고, 체력만 무한히 늘리면 적이 지나치게 단단해집니다. 수량 예산과 체력/피해 배율 상한, 주기적 보스로 완화했습니다.

**강화 화면에서 전투가 계속됨**  
보상 화면에서도 탄환이 날아와 플레이어가 죽을 수 있었습니다. `GameState.UPGRADE`와 `World`의 `REWARD` 단계를 추가해 전투 갱신을 멈췄습니다.

**한글/중국어 글꼴 깨짐**  
일부 영어용 고정폭 글꼴에서 중국어가 네모로 표시되었습니다. 키캡과 라벨에 CJK 여부를 확인해 적절한 글꼴을 선택하도록 수정했습니다.

**Alt+Tab 후 입력 고정**  
포커스 상실 시 키 해제 이벤트가 오지 않을 수 있었습니다. 창 및 키보드 포커스 상실 시 입력을 초기화하고 자동 일시정지하도록 했습니다.

## 6\. 결과 분석 및 토론

### 6.1 완성도

* 6개 스테이지와 12개 웨이브
* 6종 일반 적과 2종 보스
* 10종 중첩 강화
* 캠페인과 무한 모드
* 모드별 최고 기록
* 메뉴, HUD, 강화, 일시정지, 결산 UI
* 외부 의존성 없는 빌드

기말 프로젝트의 필수 내용인 주제 선정 이유, 관련 연구, 프로그램 설계, 구현, 실행과 결과, 결과 분석, 참고문헌, 소스 코드와 주석을 모두 포함했습니다.

### 6.2 난이도와 밸런스

초반에는 적 수가 적고 강화 선택지가 단순합니다. 2스테이지에서 돌진병, 3스테이지에서 방패병, 4스테이지에서 저격병이 등장하면서 요구되는 대응이 달라집니다. 5스테이지의 지휘관과 6스테이지의 종언 코어는 단순한 엄폐 사격보다 지속적인 이동과 탄막 회피를 요구합니다.

무한 모드는 체력·속도·피해 배율을 함께 올리고 주기적으로 보스를 배치해, 강화가 누적되어도 긴장감이 유지되도록 했습니다. 자동 테스트에서는 12웨이브까지 진행되었지만, 실제 플레이에서는 강화 선택과 회피 능력에 따라 도달 웨이브가 크게 달라질 수 있습니다.

### 6.3 부족한 점

1. **사운드가 없습니다.** 총성, 피격음, 폭발음이 없어 전투 피드백이 약합니다.
2. **게임 내 UI가 중국어로 되어 있습니다.** 보고서는 한국어판을 제공하지만, 인게임 텍스트의 한국어화는 아직 포함하지 않았습니다.
3. **맵이 고정되어 있습니다.** 스테이지별 배치는 다르지만, 한 스테이지 안에서는 매번 같은 레이아웃입니다.
4. **적 회피는 전역 경로 탐색이 아닙니다.** 단순한 사각형 엄폐물에서는 충분하지만, 더 복잡한 맵에는 A\*나 내비게이션 메시가 필요합니다.
5. **강화에 희귀도나 시너지 표시가 없습니다.** 10종 모두 같은 확률로 등장하며, 조합 정보를 별도로 보여주지 않습니다.
6. **고정 해상도입니다.** 화면 크기 조절이나 전체 화면 모드가 없습니다.
7. **자동 테스트가 저장소에 포함되어 있지 않습니다.** 개발 중 임시 스크립트로 흐름을 검증했지만, JUnit 기반의 재현 가능한 테스트는 아닙니다.
8. **영구 성장 요소가 없습니다.** 강화는 한 판 안에서만 유지되며, 새 게임에서는 초기화됩니다.

### 6.4 향후 개선 방향

* 음악과 효과음 추가
* 인게임 UI의 한국어/영어 다국어 지원
* A\* 또는 내비게이션 메시 기반 적 이동
* 스테이지별 랜덤 변형, 엘리트 적, 특수 이벤트
* 강화 희귀도, 시너지, 리롤 기능
* 영구 해금 요소와 도전 모드
* 해상도 스케일링, 키 재설정, 마우스 감도 설정
* JUnit 기반 충돌/저장/웨이브 단위 테스트
* 데모 영상 촬영 및 공개 링크 추가

### 6.5 소감

이번 확장에서 가장 어려웠던 부분은 새로운 기능 자체보다 **상태의 경계**를 정하는 일이었습니다. 강화 화면이 열릴 때 전투를 멈춰야 하고, 선택 후에는 다음 스테이지로 정확히 넘어가야 하며, 무한 모드에서는 같은 로직이 매 웨이브 반복되어야 합니다. 스테이지 데이터와 전투 로직을 분리한 뒤에야 이런 흐름을 안정적으로 관리할 수 있었습니다.

또한 “기능을 많이 넣는 것”보다 “한 판의 흐름을 완성하는 것”이 더 중요하다는 것을 배웠습니다. 6개 스테이지와 강화, 무한 모드를 모두 넣되, 각 요소가 실제로 플레이에 영향을 주도록 만드는 데 초점을 맞췄습니다.

## 7\. 참고문헌

\[1] Oracle. Trail: Creating a GUI With Swing — Performing Custom Painting\[EB/OL]. https://docs.oracle.com/javase/tutorial/uiswing/painting/, accessed 2026-12-04.

\[2] Oracle. Trail: Creating a GUI With Swing — Concurrency in Swing\[EB/OL]. https://docs.oracle.com/javase/tutorial/uiswing/concurrency/, accessed 2026-12-04.

\[3] Oracle. Java 2D API\[EB/OL]. https://docs.oracle.com/javase/8/docs/technotes/guides/2d/, accessed 2026-12-04.

\[4] NYSTROM R. Game Programming Patterns\[M]. Genever Benning, 2014. https://gameprogrammingpatterns.com/.

\[5] REYNOLDS C W. Flocks, Herds and Schools: A Distributed Behavioral Model\[C]//Proceedings of SIGGRAPH '87. 1987: 25-34. DOI: 10.1145/37401.37406.

\[6] SWINK S. Game Feel: A Game Designer's Guide to Virtual Sensation\[M]. Burlington: Morgan Kaufmann, 2008.

\[7] FULLERTON T. Game Design Workshop: A Playcentric Approach to Creating Innovative Games\[M]. 4th ed. Boca Raton: CRC Press, 2018.

\[8] CSIKSZENTMIHALYI M. Flow: The Psychology of Optimal Experience\[M]. New York: Harper \& Row, 1990.

\[9] JUUL J. The Art of Failure: An Essay on the Pain of Playing Video Games\[M]. Cambridge: MIT Press, 2013.

\[10] SCHELL J. The Art of Game Design: A Book of Lenses\[M]. 3rd ed. Boca Raton: CRC Press, 2019.

\[11] GitHub Docs. About READMEs\[EB/OL]. https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/customizing-your-repository/about-readmes, accessed 2026-12-04.

## 8\. 소스 코드, 주석, 독창성

### 8.1 주요 소스

* 진입점: [`Main.java`](src/main/java/com/gunfire/Main.java)
* 창과 루프: [`GameFrame.java`](src/main/java/com/gunfire/GameFrame.java), [`GamePanel.java`](src/main/java/com/gunfire/GamePanel.java)
* 핵심 월드: [`World.java`](src/main/java/com/gunfire/World.java)
* 스테이지 데이터: [`LevelCatalog.java`](src/main/java/com/gunfire/LevelCatalog.java), [`LevelDefinition.java`](src/main/java/com/gunfire/LevelDefinition.java), [`WaveDefinition.java`](src/main/java/com/gunfire/WaveDefinition.java)
* 무한 모드: [`EndlessDirector.java`](src/main/java/com/gunfire/EndlessDirector.java)
* 강화: [`Upgrade.java`](src/main/java/com/gunfire/Upgrade.java), [`Player.java`](src/main/java/com/gunfire/entity/Player.java)
* 적: [`Enemy.java`](src/main/java/com/gunfire/entity/Enemy.java) 및 하위 클래스
* 렌더링: [`GameRenderer.java`](src/main/java/com/gunfire/render/GameRenderer.java)
* 저장: [`SaveData.java`](src/main/java/com/gunfire/SaveData.java)
* 빌드: [`build.bat`](build.bat), [`build.sh`](build.sh), [`run.bat`](run.bat), [`run.sh`](run.sh)

모든 소스에는 클래스 또는 메서드 수준의 주석이 있으며, 선분 충돌, 웨이브 전환, 장애물 회피, 강화 적용, 저장 처리 부분에 추가 설명이 있습니다.

### 8.2 독창성

이 프로젝트는 Java SE 표준 라이브러리 외의 외부 라이브러리를 사용하지 않았고, 외부 이미지·오디오·폰트 파일도 사용하지 않았습니다. 캐릭터, 배경, 파티클, HUD, 메뉴, 강화 카드, 결산 화면은 모두 Java2D로 직접 그렸습니다.

코드, 화면 구성, 본 보고서는 이 과목 프로젝트를 위해 직접 작성했습니다. 게임 메커니즘은 참고문헌과 공개된 게임에서 영감을 받았지만, 해당 작품의 코드, 리소스, 레벨 데이터를 복사하지 않았습니다.

추후 외부 코드나 공개 자료를 추가할 경우 README와 해당 소스에 출처, 라이선스, 수정 부분을 명시할 것입니다.

## 9\. 커밋 기록

프로젝트는 개발 단계별로 여러 차례 커밋되었습니다.

1. 프로젝트 구조, 입력 상태, 기초 데이터 계층 구성
2. 플레이어, 무기, 적, 탄환, 초기 5웨이브 전투 구현
3. 창, HUD, 메뉴, 도움말, 결산 화면 구현
4. 초기 버전의 빌드 스크립트, 실행 화면, 문서 추가
5. 6개 스테이지 캠페인, 3지선다 강화, 신규 적, 무한 모드 확장
6. v2.0 실행 화면, 빌드 스크립트, 프로젝트 문서 업데이트
7. 한국어 프로젝트 보고서 추가

빌드 결과물, IDE 설정, 로컬 저장 파일은 `.gitignore`로 제외했습니다.

