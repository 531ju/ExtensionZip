# View·Snackbar·애니메이션

[문서 목록](README.md) · 소스: [ViewExtension](../../extension/src/main/java/com/kjj/extension/view/ViewExtension.kt), [ViewAnimationExtension](../../extension/src/main/java/com/kjj/extension/view/ViewAnimationExtension.kt), [SnackbarExtension](../../extension/src/main/java/com/kjj/extension/component/SnackbarExtension.kt)

## 왜 사용하나요?

연속 탭으로 인한 중복 동작, 반복적인 Snackbar 표시, View 표시·크기·색상 전환 코드를 줄입니다. Android View가 생성된 뒤 메인 스레드에서 호출하세요.

| API | 매개변수·반환값 | 동작·제약 |
| --- | --- | --- |
| `View.onSingleClick(action)` | 콜백 → Unit | 첫 클릭 즉시 실행, 이후 마지막 허용 클릭으로부터 400ms 초과일 때 실행. 기존 클릭 listener 대체 |
| `View.getMaterialColor(colorRes)` | attr ID → 색상 Int | 매개변수 이름과 달리 color 리소스가 아닌 테마 속성 |
| `ViewGroup.findEditChild()` | 첫 EditText? | 자식 인덱스 순서의 깊이 우선 탐색으로 중첩 ViewGroup까지 검색. 없으면 null |
| `View.showSnackBar(msg, dismissToSwipe)` | 문자열, Boolean 기본 true → Unit | LENGTH_SHORT, 최대 10줄. true면 자체 가로 스와이프 처리 추가 |
| `Snackbar.swipeOut(delaX)` | 가로 이동량 Float → Unit | 부호에 따른 방향으로 이동·투명도 250ms 전환 후 dismiss |
| `Snackbar.swipeIn(deltaX)` | Float → Unit | 위치 0, alpha 1로 250ms 복귀. 현재 구현에서 유한 deltaX의 크기는 동작을 바꾸지 않음 |
| `View.fadeOut(animationEndListener)` | nullable 콜백 기본 null → Unit | alpha 1 → 0, 종료 시 alpha가 0이면 GONE |
| `View.fadeIn(animationEndListener)` | nullable 콜백 기본 null → Unit | 먼저 VISIBLE·alpha 0, 이후 alpha 1 |
| `View.expand(duration)` | 밀리초 Long 기본 100 → Unit | 자식 너비 조건으로 측정, 높이 0에서 목표 높이까지 펼치고 마지막 WRAP_CONTENT |
| `View.collapse(duration)` | 밀리초 Long 기본 100 → Unit | 현재 measuredHeight를 줄인 뒤 GONE, 원래 layoutParams.height 복원 |
| `View.getCurrentBackgroundColor()` | 색상 Int? | 배경이 ColorDrawable이면 색상, 그 외 null |
| `View.changeColorAnimation(animDuration, endColor)` | 밀리초 Long, color 리소스 ID → Unit | 현재 단색 배경이면 색상 전환, 아니면 즉시 배경색 설정 |

## 클릭과 메시지

화면의 `binding`이 유효한 시점에 호출합니다.

```kotlin
import com.kjj.extension.view.onSingleClick
import com.kjj.extension.view.showSnackBar

binding.saveButton.onSingleClick {
    binding.root.showSnackBar("저장을 요청했습니다.")
}
binding.root.showSnackBar("안내 메시지", dismissToSwipe = false)
```

`onSingleClick`은 시스템 날짜·시간 변경의 영향을 받지 않는 `SystemClock.elapsedRealtime()`(절전 시간 포함)을 기준으로 간격을 계산합니다. 첫 클릭은 즉시 허용하고, 마지막 허용 클릭 이후 399ms와 정확히 400ms의 클릭은 차단하며 401ms부터 허용합니다. 차단된 클릭은 기준 시각을 갱신하지 않습니다. 상태는 각 리스너에 독립적이며, 같은 View에 다시 등록하면 기존 리스너를 대체하고 첫 클릭부터 새로 시작합니다.

400ms 간격 제한은 네트워크 요청 완료까지 잠그는 기능이 아닙니다. 요청 중 중복 방지는 별도 상태로 처리해야 합니다. `showSnackBar`는 Snackbar 객체를 반환하지 않습니다. true인 경우 너비 절반 초과 이동 또는 빠른 가로 이동으로 dismiss하며, false는 이 함수의 커스텀 터치 처리를 추가하지 않는다는 뜻입니다.

Snackbar 객체를 직접 관리할 때:

```kotlin
import android.view.View
import com.google.android.material.snackbar.Snackbar
import com.kjj.extension.component.swipeIn
import com.kjj.extension.component.swipeOut

fun restoreSnackbar(snackbar: Snackbar) {
    snackbar.swipeIn(0f)
}
fun dismissSnackbarToRight(snackbar: Snackbar) {
    snackbar.swipeOut(1f) // 오른쪽 방향. 왼쪽은 음수
}
```

Snackbar를 표시하고 레이아웃이 끝나 너비가 정해진 뒤 사용하세요. 이 함수들은 자체적으로 제스처를 감지하지 않습니다.

## 애니메이션

```kotlin
import android.view.View
import com.kjj.extension.view.changeColorAnimation
import com.kjj.extension.view.collapse
import com.kjj.extension.view.expand
import com.kjj.extension.view.fadeIn
import com.kjj.extension.view.fadeOut
import com.kjj.extension.view.getCurrentBackgroundColor

fun showPanel(panel: View) {
    panel.fadeIn()
}
fun hidePanel(panel: View, onHidden: () -> Unit) {
    panel.fadeOut { onHidden() }
}
fun expandPanel(panel: View) {
    panel.expand(duration = 200L)
}
fun collapsePanel(panel: View) {
    panel.collapse(duration = 200L)
}
fun recolorPanel(panel: View) {
    val current: Int? = panel.getCurrentBackgroundColor()
    panel.changeColorAnimation(200L, android.R.color.holo_blue_light)
}
```

- fade 시간은 시스템의 `config_mediumAnimTime`입니다. ViewPropertyAnimator의 기존 listener·애니메이션과 간섭할 수 있습니다.
- expand는 부모가 View여야 하며 부모의 레이아웃이 끝나 너비가 결정된 뒤 메인 스레드에서 호출해야 합니다. collapse도 측정 이후에 사용하세요.
- expand의 목표 높이는 높이 제한 없이 측정합니다. 너비는 부모의 실제 너비를 EXACTLY 기준으로 삼아 `ViewGroup.getChildMeasureSpec`으로 계산합니다. 양수 고정 너비는 그대로 EXACTLY, MATCH_PARENT는 부모의 좌우 padding과 자식의 해석된 좌우 margin을 뺀 EXACTLY, WRAP_CONTENT는 같은 가용 너비의 AT_MOST입니다. 상대 margin(start/end)은 레이아웃 방향에 따라 해석된 물리 margin(left/right)을 사용합니다.
- 너비가 0인 경우에는 호환성을 위해 기존처럼 부모 전체 너비의 EXACTLY 측정을 유지합니다. 이는 0dp·weight·ConstraintLayout 제약을 해결한다는 뜻이 아닙니다. 이 함수는 부모의 자체 측정 로직(형제 공간 배분, weight, 제약, 커스텀 레이아웃 등)을 재현하지 않으므로 그런 경우의 최종 높이를 보장하지 않습니다. 부모 너비가 아직 0이거나 애니메이션 도중 바뀌는 경우도 지원하지 않습니다.
- expand는 기존과 같이 VISIBLE로 전환하고 높이를 0부터 변경하며, 종료 시 높이를 WRAP_CONTENT로 바꿉니다. 원래 고정 높이를 복원하는 함수는 아닙니다.
- collapse는 애니메이션 중에만 높이를 픽셀 값으로 줄이고, 정상 완료로 GONE이 될 때 호출 시점의 `layoutParams.height`를 그대로 복원합니다(WRAP_CONTENT·MATCH_PARENT·고정 높이 포함). 이후 `visibility = View.VISIBLE` 또는 `fadeIn()`으로 다시 표시하면 부모가 원래 높이 조건으로 재측정할 수 있습니다. 취소·중첩 실행 정책은 바꾸지 않습니다.
- `changeColorAnimation`의 `endColor`에는 `Color.BLUE` 같은 실제 색상 Int가 아닌 color 리소스 ID를 전달합니다. 내부의 시작/끝 동일성 비교는 색상 Int와 리소스 ID를 비교하므로 동일 색상 애니메이션이 생략된다고 보장하지 않습니다.
- 함수들은 Animator/Job 핸들을 반환하지 않습니다. 중첩 실행·취소 정책은 호출 측에서 관리하세요.

## 입력 뷰 검색과 Material 색상

```kotlin
import android.view.View
import com.kjj.extension.view.getMaterialColor

fun resolvePrimary(view: View): Int =
    view.getMaterialColor(com.google.android.material.R.attr.colorPrimary)
```

`findEditChild`는 자식 인덱스 순서로 깊이 우선 탐색하여 첫 번째 EditText를 반환합니다. 중첩 ViewGroup의 하위 트리를 다음 형제보다 먼저 검색하며, 입력 뷰가 없는 하위 트리는 건너뜁니다. 전체 하위 트리에 EditText가 없거나 자식이 없으면 null을 반환합니다. Android View가 생성된 뒤 메인 스레드에서 호출하세요.
