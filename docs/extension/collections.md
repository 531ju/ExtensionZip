# 컬렉션 확장 함수

## 연속한 동일 키 묶기: Iterable.chunkedBy()

시간순 이벤트에서 연속된 같은 상태나 작성자별 구간을 만들 때 사용합니다. 표준 `groupBy`처럼 떨어진 동일 키를 합치지 않고, `chunked(size)`처럼 고정 크기로 나누지도 않습니다. `A, A, B, A`는 `[[A, A], [B], [A]]`로 나뉩니다. 외부 의존성을 추가하지 않습니다.

```kotlin
import com.kjj.extension.value.chunkedBy

val chunks = listOf("A", "A", "B", "A").chunkedBy { it }
check(chunks == listOf(listOf("A", "A"), listOf("B"), listOf("A")))
val nullable = listOf(null, null, "A", null).chunkedBy { it }
check(nullable == listOf(listOf(null, null), listOf("A"), listOf(null)))
```

- API: `fun <T, K> Iterable<T>.chunkedBy(keySelector: (T) -> K): List<List<T>>`
- 유한한 입력의 `iterator()`를 한 번만 얻어 단일 순회합니다. `keySelector`는 입력 순서대로 원소마다 정확히 한 번 호출하며, 크기를 미리 계산하거나 다시 순회하지 않습니다.
- 직전 원소의 키와 현재 키를 Kotlin의 구조적 동등성 `==`로 비교합니다. 참조 동일성이나 해시값으로 비교하지 않으며, 키가 달라질 때 새 그룹을 시작합니다. 순회 중 키를 변경하지 마세요.
- 그룹 순서와 그룹 내부 원소 순서를 모두 보존합니다. 빈 입력은 빈 목록이며 selector를 호출하지 않습니다. 단일 원소는 그룹 하나, 모든 키가 같으면 그룹 하나, 인접한 키가 모두 다르면 원소별 그룹을 반환합니다. 빈 그룹은 만들지 않습니다.
- null 키와 null 원소를 지원합니다. 연속한 null 키끼리는 같은 그룹이며 null과 다른 키 사이에서는 나눕니다. nullable 원소를 사용하는 selector는 null을 직접 처리해야 합니다.
- 입력을 변경하지 않고 새 그룹 목록을 만듭니다. 원소 객체 자체는 복사하지 않습니다. 반환 타입은 읽기 전용 `List`이며 깊은 불변성을 보장하지 않습니다. 단일 사용 입력의 반복자는 소비됩니다.
- selector와 반복자의 예외는 그대로 전달하고 부분 결과는 반환하지 않습니다. selector가 실패한 이후 원소는 읽지 않습니다.
- selector·키 비교가 O(1)일 때 시간 O(n), 결과를 포함한 추가 공간 O(n)입니다. 무한 입력이나 순회 중 변경되는 입력에는 사용하지 마세요. Android 권한·메인 스레드가 필요하지 않습니다.

## 길이가 같은 입력을 짝짓기: Iterable.zipExact()

ID 목록과 값 목록처럼 같은 개수여야 하는 두 입력을 검증하며 짝지을 때 사용합니다. 표준 `zip`은 짧은 쪽 길이까지만 반환하지만, `zipExact`는 길이가 다르면 `IllegalArgumentException`을 던져 누락을 숨기지 않습니다. 별도 라이브러리가 필요하지 않습니다.

```kotlin
import com.kjj.extension.value.zipExact

val pairs = listOf(3, 1, 2).zipExact(listOf("셋", "하나", "둘"))
check(pairs == listOf(3 to "셋", 1 to "하나", 2 to "둘"))
check(listOf<Int?>(null).zipExact(listOf<String?>(null)) == listOf(null to null))
// listOf(1, 2).zipExact(listOf("하나")) // IllegalArgumentException
```

- API: `fun <T, R> Iterable<T>.zipExact(other: Iterable<R>): List<Pair<T, R>>`
- 두 입력 모두 유한한 `Iterable`이어야 합니다. 각 입력의 `iterator()`를 한 번만 얻고 단일 순회합니다. 크기를 미리 계산하거나 입력을 다시 순회하지 않습니다.
- 각 위치의 원소를 입력 순서대로 묶고, 양쪽의 null과 중복 원소를 보존합니다. 두 입력이 모두 비어 있으면 빈 리스트를 반환합니다.
- 길이가 다르면 부분 결과를 반환하지 않습니다. 매 쌍을 읽기 전에 양쪽 `hasNext()`를 확인하므로 긴 쪽의 남은 원소에는 `next()`를 호출하지 않습니다. 한쪽만 비어 있어도 같은 규칙을 따릅니다.
- 길이 불일치 예외 메시지는 `Iterable lengths differ.`이며 입력 값을 포함하거나 문자열로 변환하지 않습니다. 입력 반복자 자체의 예외는 그대로 전달됩니다.
- 입력을 변경하지 않고 새 읽기 전용 `List`를 반환합니다. 원소 객체를 복사하지 않으며 불변 컬렉션을 보장하지 않습니다. 단일 사용 입력의 반복자는 소비됩니다.
- 길이가 n으로 같으면 시간·추가 공간 O(n), 길이가 다르면 짧은 입력 길이 m에 대해 시간 O(m + 1), 추가 공간 O(m)입니다. 무한 입력에 사용하거나 순회 중 원본을 변경하지 마세요.
- `:extension` 모듈 의존성 외에 Android 권한이나 메인 스레드는 필요하지 않습니다.

## 리스트 항목 이동: List.moved()

목록 드래그 정렬, 즐겨찾기 순서 변경, 화면 상태의 리스트 갱신에 사용합니다. Kotlin 표준 라이브러리의 `toMutableList()`, `removeAt()`, `add()` 조합을 캡슐화하며 별도 라이브러리가 필요하지 않습니다.

`:extension` 모듈 의존성을 추가하고 다음과 같이 호출합니다.

```kotlin
import com.kjj.extension.value.moved

val original = listOf("첫째", "둘째", "셋째")
val reordered = original.moved(fromIndex = 0, toIndex = 2)
check(reordered == listOf("둘째", "셋째", "첫째"))
check(original == listOf("첫째", "둘째", "셋째"))
```

- API: `fun <T> List<T>.moved(fromIndex: Int, toIndex: Int): List<T>`
- 두 인덱스 모두 원본의 `indices` 범위여야 합니다. `toIndex`는 이동 후 최종 위치입니다. 끝으로 이동하려면 `lastIndex`를 사용합니다.
- 원본은 변경하지 않고 새 리스트를 반환합니다. 동일 인덱스도 복사하며, 원소 객체 자체는 복사하지 않는 얕은 복사입니다. 반환 타입은 읽기 전용 `List`이며 불변 컬렉션을 보장하지 않습니다.
- 음수·크기 이상인 인덱스 및 빈 리스트의 모든 호출은 `IndexOutOfBoundsException`을 던집니다.
- null 원소·중복 원소를 지원하며 다른 원소의 상대 순서를 유지합니다. 시간·추가 공간 복잡도는 O(n)입니다.
- Android 권한이나 메인 스레드가 필요하지 않습니다. 단, 호출 중 다른 스레드에서 원본을 변경하지 마세요.

## 중복 키 검사: 왜 사용하는가

사용자 ID, 목록 항목 식별자 등에서 중복 키를 찾아 입력 검증이나 오류 표시를 할 때 사용합니다. `groupBy`로 모든 항목을 보관하지 않고 한 번 순회합니다.

## API 및 준비

저장소 모듈 의존성 `implementation(project(":extension"))`을 추가합니다. Android 권한은 필요하지 않습니다.

```kotlin
import com.kjj.extension.value.duplicateKeysBy

fun <T, K> Iterable<T>.duplicateKeysBy(selector: (T) -> K): Set<K>
```

- 수신 객체: 유한한 `Iterable<T>`.
- `selector`: 각 원소에서 키를 추출하며 원소마다 정확히 한 번 호출됩니다.
- 반환: 두 번 이상 등장한 키를 하나씩 담은 새 집합. 두 번째 등장 시점 순서를 유지합니다.

## 사용 예제

```kotlin
import com.kjj.extension.value.duplicateKeysBy

val repeated = listOf("a", "b", "b", "a", "a").duplicateKeysBy { it }
check(repeated.toList() == listOf("b", "a"))
```

위 예제의 결과는 단위 테스트로 검증합니다. 빈 입력과 중복 없는 입력은 빈 집합이며 null 키도 정상 처리합니다. 키 비교는 `equals`/`hashCode`를 사용하므로 순회 도중 키를 변경하지 마세요. selector 예외는 그대로 전달합니다. 원본은 변경하지 않으며 평균 시간 O(n), 공간 O(k) (서로 다른 키 수)입니다. 무한 입력에는 사용하지 마세요.

## 중복 없는 키로 맵 만들기: Iterable.associateByUnique()

사용자 ID 등으로 조회용 맵을 만들면서 중복 식별자를 즉시 거부할 때 사용합니다. 표준 `associateBy`는 같은 키의 마지막 원소로 덮어쓰지만, `associateByUnique`는 첫 중복 키에서 `IllegalArgumentException`을 던집니다. `duplicateKeysBy`는 전체 입력을 순회해 중복 키 집합을 반환하며 기존 동작을 유지합니다.

```kotlin
import com.kjj.extension.value.associateByUnique

val byLength = listOf("bbb", "a", "cc").associateByUnique { it.length }
check(byLength.keys.toList() == listOf(3, 1, 2))
check(byLength[1] == "a")
// listOf("a", "b").associateByUnique { it.length } // IllegalArgumentException
```

- API: `fun <T, K> Iterable<T>.associateByUnique(keySelector: (T) -> K): Map<K, T>`
- 수신 객체: 유한한 `Iterable<T>`. 단일 순회하며 `keySelector`는 방문한 원소마다 정확히 한 번 호출됩니다. 첫 중복 이후의 원소는 읽지 않습니다.
- 반환: 입력 순서를 유지하는 새 맵. 빈 입력은 빈 맵이며, 원본과 원소 객체는 변경하지 않습니다. 반환 타입은 읽기 전용 `Map`이며 불변 컬렉션을 보장하지 않습니다.
- null 키와 null 원소(맵 값)를 지원합니다. null 키도 중복 검사하며, 기존 값이 null이어도 `containsKey`로 중복을 감지합니다. 예외 메시지에는 중복 키 값을 포함하지 않습니다.
- 키 비교는 `equals`/`hashCode`를 사용하므로 순회 도중 키를 변경하지 마세요. `keySelector` 예외는 그대로 전달합니다. 평균 시간 O(n), 추가 공간 O(k) (방문한 서로 다른 키 수)입니다. 무한 입력에는 사용하지 마세요.
- 별도 라이브러리·Android 권한이나 메인 스레드가 필요하지 않습니다.

## 조건에 맞는 첫 항목 갱신하기 — List.updatedFirst()

알림을 눌렀을 때 해당 행만 읽음으로 바꾸려면 다음처럼 새 목록을 만들어
`ListAdapter.submitList()`에 전달할 수 있습니다.

```kotlin
import com.kjj.extension.value.updatedFirst

data class Notice(val id: Long, val read: Boolean)

val notices = listOf(Notice(1L, false), Notice(2L, false))
val updated = notices.updatedFirst({ it.id == 2L }) { it.copy(read = true) }

check(updated == listOf(Notice(1L, false), Notice(2L, true)))
check(!notices[1].read)
```

- `predicate`가 처음 참이 되는 위치에서 검색을 멈추고 해당 항목에만 `transform`을 한 번 적용합니다. 같은 ID가 더 있어도 이후 항목은 유지됩니다.
- 빈 목록이거나 일치하는 항목이 없으면 변환을 건너뛰고 원본 목록을 그대로 반환합니다.
- 일치하면 목록을 얕게 복사합니다. 항목 자체를 수정하면 원본에도 영향을 줄 수 있으므로 예제처럼 새 값을 반환하세요.

## 변환 성공과 실패 분리: Iterable.mapNotNullPartitioned()

입력값을 파싱하면서 실패한 원본을 오류 표시나 재입력에 활용할 때 사용합니다. 표준 `mapNotNull`은 null 결과에 해당하는 원본을 버리지만 이 함수는 두 목록을 함께 반환합니다.

```kotlin
import com.kjj.extension.value.mapNotNullPartitioned

val (numbers, invalid) = listOf("12", "잘못된 값", "3").mapNotNullPartitioned { it.toIntOrNull() }
check(numbers == listOf(12, 3))
check(invalid == listOf("잘못된 값"))
```

- 유한한 입력을 한 번 순회하고 각 원소에 변환을 한 번 적용합니다. 성공 결과와 실패 원본은 각각 입력 순서를 유지합니다.
- 변환 결과가 null이면 실패로 간주합니다. null 원본도 지원하며 변환 함수에서 처리해야 합니다. 빈 입력은 빈 목록 두 개를 반환합니다.
- 변환 또는 반복자 예외는 그대로 전달하며 부분 결과는 반환하지 않습니다. 원본은 변경하지 않고 읽기 전용 목록을 새로 만들지만 원소를 깊은 복사하지 않습니다.
- 시간과 결과 공간은 O(n)이며 무한 입력에는 사용할 수 없습니다.

## 조건을 만족하는 앞부분과 나머지 분리: Iterable.spanWhile()

시간순 이벤트에서 기준 시각보다 이른 앞부분과 나머지를 함께 처리할 때 사용합니다. `takeWhile`과 `dropWhile`을 각각 호출하는 대신 입력을 한 번 순회하므로 단일 사용 반복자에도 적용할 수 있습니다.

```kotlin
import com.kjj.extension.value.spanWhile

val (processed, pending) = listOf(1, 2, 5, 3).spanWhile { it < 5 }
check(processed == listOf(1, 2))
check(pending == listOf(5, 3))
```

- 조건은 첫 불일치 원소까지 호출하며 이후 원소는 검사하지 않습니다. 불일치 원소는 나머지에 포함됩니다. 모두 일치하면 나머지가 비고, 첫 원소가 불일치하거나 입력이 비면 앞부분이 빕니다.
- null 원소는 조건에서 직접 처리합니다. 두 결과는 입력 순서를 보존하는 새 읽기 전용 목록이며 원소를 깊게 복사하지 않습니다. 조건 및 반복자 예외는 그대로 전달합니다.
- 유한한 입력을 한 번 소비합니다. 시간과 결과 공간은 O(n)입니다.

## 두 입력 교차하기: Iterable.interleave()

두 종류의 카드나 이벤트를 번갈아 표시하면서 한쪽이 먼저 끝나면 나머지도 표시할 때 사용합니다. 표준 `zip`은 짧은 입력의 길이까지만 쌍을 만들지만, 이 함수는 모든 원소를 하나의 목록에 보존합니다.

```kotlin
import com.kjj.extension.value.interleave

val cards = listOf("뉴스 1", "뉴스 2", "뉴스 3").interleave(listOf("추천 1", "추천 2"))
check(cards == listOf("뉴스 1", "추천 1", "뉴스 2", "추천 2", "뉴스 3"))
```

- 수신 객체부터 번갈아 읽고, 한 입력이 끝나면 다른 입력의 나머지를 순서대로 덧붙입니다. 빈 입력, null 및 중복 원소를 지원합니다.
- 각 유한한 입력을 한 번씩 순회하며 단일 사용 반복자도 지원합니다. 두 인수는 독립적으로 순회할 수 있어야 합니다. 입력과 원소를 변경하지 않고 새 읽기 전용 목록을 반환하며 원소는 깊게 복사하지 않습니다.
- 반복자 예외는 그대로 전달합니다. 시간과 결과 공간은 두 입력 길이의 합에 비례하며 무한 입력에는 사용할 수 없습니다.
