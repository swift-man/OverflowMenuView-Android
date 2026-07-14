# AGENTS.md

## 프로젝트 기준

이 저장소는 Android용 Jetpack Compose overflow menu 컴포넌트인
`OverflowMenuUI`를 제공합니다. Kotlin Multiplatform은 도입하지 않습니다.

## 설계 원칙

- public API와 내부 구조는 SOLID 설계 원칙을 따릅니다.
- 각 타입은 상태, 표현, 레이아웃, 이벤트 중 하나의 책임에 집중합니다.
- 실제 복잡도를 줄이거나 소유 경계를 명확히 할 때만 타입을 분리합니다.
- 기존 호출부를 깨는 변경보다 슬롯 API, 설정값, 작은 전용 타입을 통한
  확장을 우선합니다.
- public API는 안정적으로 유지하고 KDoc을 함께 관리합니다.
- 커스터마이징 옵션을 추가할 때는 기존 기본 동작을 보존합니다.
- 제스처와 애니메이션은 검증된 AndroidX Compose API를 우선 사용합니다.
- 요청 범위 밖의 대규모 리팩터링은 피합니다.

## Android 프로젝트 규칙

- `overflow-menu` 모듈은 재사용 가능한 라이브러리만 포함합니다.
- 앱 전용 화면과 사용 예시는 `sample` 모듈에 둡니다.
- 프로젝트 요구사항이 바뀌기 전까지 Android API 23 이상과 JDK 17을
  대상으로 합니다.
- `.gradle/`, `.kotlin/`, `.idea/`, `**/build/`, `docs/` 같은 생성 산출물은
  커밋하지 않습니다.
- 동작 변경에는 회귀 테스트를 추가하고 네트워크에 의존하는 테스트를
  작성하지 않습니다.

## 문서화 및 검증 규칙

- public API, Gradle 설정, 배포 동작이 바뀌면 README와 KDoc을 함께
  업데이트합니다.
- Dokka 결과물은 `overflow-menu/build/dokka/html`에 생성하며 커밋하지
  않습니다.
- 문서 관련 변경을 배포하기 전에는 아래 명령으로 결과를 검증합니다.

```bash
./gradlew :overflow-menu:dokkaGeneratePublicationHtml
```

- 코드 변경 후에는 다음 명령을 실행합니다.

```bash
./gradlew test
./gradlew lint
./gradlew assembleDebug
./gradlew :overflow-menu:publishToMavenLocal
```

## 브랜치, 커밋, PR 규칙

- 브랜치명과 PR 제목은 `feat.`, `fix.`, `docs.`, `chore.`, `hotfix.`,
  `env.`처럼 의미 있는 prefix를 사용합니다.
- 브랜치명, PR 제목, PR 본문에는 `codex`를 사용하지 않습니다.
- 커밋 메시지와 PR 설명은 한국어로 작성하고 변경 의도와 검증 내용을
  리뷰어가 이해할 수 있게 자세히 적습니다.
- PR은 사용자가 별도로 요청하지 않는 한 즉시 Ready 상태로 생성합니다.
- PR 병합 후에는 작업 브랜치를 삭제합니다.
- 리뷰 의견은 실제 코드와 대조하고 수정 필요 또는 오탐 여부를 근거와 함께
  댓글로 남깁니다.
