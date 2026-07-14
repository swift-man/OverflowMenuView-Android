# OverflowMenuUI Android

![Badge](https://img.shields.io/badge/Kotlin-2.2.21-7F52FF.svg?style=flat-square&logo=kotlin&logoColor=white)
![Badge](https://img.shields.io/badge/Jetpack_Compose-4285F4.svg?style=flat-square&logo=jetpackcompose&logoColor=white)
![Badge - Version](https://img.shields.io/badge/Version-0.1.0-1177AA?style=flat-square)
![Badge - Maven Central](https://img.shields.io/badge/Maven_Central-ready-orange?style=flat-square)
![Badge - Platform](https://img.shields.io/badge/Android-API_23+-3DDC84?style=flat-square&logo=android&logoColor=white)
![Badge - License](https://img.shields.io/badge/license-MIT-black?style=flat-square)

Android 앱에서 시작 가장자리의 슬라이드 메뉴와 기본 콘텐츠를 하나의
컨테이너로 구성하는 Jetpack Compose 라이브러리입니다.

[OverflowMenuUI for Apple platforms](https://github.com/swift-man/OverflowMenuView)의
공개 개념을 Android에 맞게 옮겼습니다. Kotlin Multiplatform을 사용하지 않으며
Android 소비자는 독립적인 Maven AAR을 사용합니다.

제공 기능:

- Material 3 드로어 제스처와 애니메이션
- 기본 햄버거 버튼 또는 완전한 사용자 정의 버튼 슬롯
- 탭하면 메뉴를 닫는 dim overlay
- `OverflowMenuState`를 통한 외부 상태 제어
- `OverflowMenuContext`를 통한 슬롯 내부 제어와 진행률 확인
- 열림 및 닫힘 생명주기 이벤트
- 시스템 라이트/다크 테마에 자동으로 맞는 상단 바와 버튼 색상
- 메뉴 상호작용 비활성화

## Requirements

- Android API 23+
- JDK 17
- Jetpack Compose와 Material 3

## API Documentation

`main` 브랜치에 병합되어 배포된 Dokka API 문서는
[docs.gorani.me/OverflowMenuView-Android](https://docs.gorani.me/OverflowMenuView-Android/)에서
확인할 수 있습니다.

## Installation

`0.1.0` 릴리스가 Maven Central에 게시된 후 앱 모듈에 추가합니다.

```kotlin
dependencies {
  implementation("me.gorani:overflow-menu:0.1.0")
}
```

## Basic Usage

`OverflowMenuView`의 모든 콘텐츠 슬롯은 현재 상태와 제어 함수를 가진
`OverflowMenuContext`를 받습니다.

```kotlin
@Composable
fun InboxScreen() {
  OverflowMenuView(
    title = {
      Text("Inbox", style = MaterialTheme.typography.titleMedium)
    },
    drawerContent = { context ->
      Column {
        Text("Menu", style = MaterialTheme.typography.headlineSmall)
        TextButton(onClick = context::closeMenu) {
          Text("Close menu")
        }
      }
    },
    mainContent = { context ->
      Button(onClick = context::openMenu) {
        Text("Open menu")
      }
    },
  )
}
```

## External State Control

부모 컴포저블에서 메뉴를 제어해야 하면 상태를 끌어올립니다.

```kotlin
@Composable
fun ControlledMenu() {
  val menuState = rememberOverflowMenuState()
  val scope = rememberCoroutineScope()

  OverflowMenuView(
    state = menuState,
    drawerContent = { Text("Drawer") },
    mainContent = {
      Button(onClick = { scope.launch { menuState.open() } }) {
        Text("Open from parent")
      }
    },
  )
}
```

`OverflowMenuState`는 다음 값을 제공합니다.

- `currentValue`: 마지막으로 정착한 `Closed` 또는 `Open` 값
- `targetValue`: 현재 이동 중인 목표 값
- `isMenuPresented`: 메뉴가 일부라도 화면에 표시되는지 여부
- `menuProgress`: `0f...1f` 범위의 드로어 진행률
- `open()`, `close()`, `toggle()`: coroutine에서 호출하는 제어 함수

## Custom Open-Close Button

기본 버튼을 교체하려면 `openCloseButton` 슬롯을 제공합니다.

```kotlin
OverflowMenuView(
  openCloseButton = { context ->
    TextButton(onClick = context::toggleMenu) {
      Text(if (context.isMenuPresented) "Close" else "Menu")
    }
  },
  drawerContent = { Text("Drawer") },
  mainContent = { Text("Main") },
)
```

패키지의 기본 컨트롤을 사용자 정의 슬롯 안에서 직접 재사용하려면
`OverflowMenuOpenCloseButton`을 사용합니다.

## Adaptive System Colors

상단 바의 기본 색상은 고정된 흰색이나 검은색이 아닙니다.
`MaterialTheme.colorScheme.surface`, `contentColorFor(surface)`,
`outlineVariant`를 사용하므로 앱이 제공하는 라이트/다크 색상 체계를 그대로
따릅니다. 기본 햄버거 버튼도 상단 바의 content color를 상속합니다.

색상을 직접 지정해야 할 때만 `OverflowMenuDefaults.topBarColors()`를
재정의합니다.

```kotlin
OverflowMenuView(
  topBarColors = OverflowMenuDefaults.topBarColors(
    containerColor = MaterialTheme.colorScheme.secondaryContainer,
  ),
  drawerContent = { Text("Drawer") },
  mainContent = { Text("Main") },
)
```

## Disabling Menu Interaction

같은 화면 구조를 유지하면서 드로어를 열지 못하게 하려면
`isMenuInteractionEnabled = false`를 사용합니다. 이미 열린 메뉴는 닫히며
제스처, 기본 버튼, 컨텍스트의 열기 동작이 비활성화됩니다.

## Lifecycle Events

`onEvent`는 다음 이벤트를 전달합니다.

- `WillOpen`
- `DidOpen`
- `WillClose`
- `DidClose`

```kotlin
OverflowMenuView(
  onEvent = { event -> Log.d("OverflowMenu", event.name) },
  drawerContent = { Text("Drawer") },
  mainContent = { Text("Main") },
)
```

## Customization

- `drawerWidth`: 드로어 너비, 최소 `1.dp`
- `maxDimOpacity`: dim overlay 최대 불투명도, `0f...1f`로 보정
- `verticalSpacing`: 상단 바와 메인 콘텐츠 간격
- `mainPadding`: safe drawing inset 안쪽의 메인 패딩
- `sidePadding`: safe drawing inset 안쪽의 드로어 패딩
- `drawerBackground`, `mainBackground`: 각 패널의 전체 배경 슬롯
- `topBarColors`: 상단 바 컨테이너, 콘텐츠, 테두리 색상

시작 방향 드래그는 RTL 레이아웃에서도 Material 3 규칙을 따릅니다. 열린
메뉴는 시스템 Back 동작이나 앱의 백그라운드 전환으로 닫힙니다.

## Development

```bash
./gradlew test
./gradlew lint
./gradlew assembleDebug
./gradlew :overflow-menu:publishToMavenLocal
./gradlew :overflow-menu:dokkaGeneratePublicationHtml
```

Dokka HTML은 `overflow-menu/build/dokka/html`에 생성되며 저장소에 커밋하지
않습니다. `Deploy Dokka` 워크플로는 `main` 변경 시 해당 출력을
`swift-man/docs` 저장소의 `OverflowMenuView-Android/` 경로에 배포합니다.

문서 배포를 위해 이 저장소에는 `swift-man/docs`에 쓰기 가능한 배포 키와
대응하는 `DOCS_DEPLOY_KEY` secret이 필요합니다. `keep_files: true`를 유지해
다른 패키지 문서를 삭제하지 않습니다.

## Release

GitHub Release를 발행하면 Maven Central 배포 워크플로가 실행됩니다. 릴리스
태그는 `v$(cat VERSION.txt)`와 같아야 하며 다음 repository secret이 필요합니다.

- `MAVEN_CENTRAL_USERNAME`
- `MAVEN_CENTRAL_PASSWORD`
- `MAVEN_SIGNING_KEY`
- `MAVEN_SIGNING_PASSWORD`

## License

MIT License. See [LICENSE](LICENSE).
