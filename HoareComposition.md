**1. Функция abs(x)**
Тройка Хоара: {P1: x = n} abs(x) {Q1: res = |n|}
```Java
public static int abs(int x) {
        // {P1: x = n}
        if (x < 0) {
            // {x = n и n < 0}
            // Возвращаем -x; так как n < 0, то -n = |n| -> {res = |n|}
            return -x;
        }
        // {x = n и n >= 0}
            // Возвращаем x; так как n >= 0, то n = |n| -> {res = |n|}
        return x;
    }
```
Объединение веток if-return гарантирует постусловие: {Q1: res = |n|}

**2. Функция max(a, b)**
Тройка Хоара: {P2: a = u и b = v} max(a, b) {Q2: res = max(u, v)}
```Java
public static int max(int a, int b) {
        // {P2: a = u и b = v}
        if (a >= b) {
            // {a = u и b = v и u >= v}
            // Так как u >= v, максимальным является u -> {res = max(u, v)}
            return a;
        }
        // {a = u и b = v и u < v}
        // Так как u < v, максимальным является v -> {res = max(u, v)}
        return b;
    }
```
Объединение веток гарантирует постусловие: {Q2: res = max(u, v)}

**3. Композиция функций: maxAbs(a, b) = max(abs(a), abs(b))**

Правило композиции троек Хоара:
Если {P} C1 {R1}, {R1} C2 {R2} и {R2} C3 {Q},
то {P} C1; C2; C3 {Q}.

Итоговая тройка Хоара:
{P: a = x и b = y} maxAbs(a, b) {Q: res = max(|x|, |y|)}
```Java
public static int maxAbs(int a, int b) {
        // {P: a = x и b = y}

        // Шаг C1: вызываем abs(a)
        // По тройке {a = x} abs(a) {absA = |x|}
        int absA = abs(a);
        // Промежуточное утверждение R1: {absA = |x| и b = y}

        // Шаг C2: вызываем abs(b) (значение absA не изменяется)
        // По тройке {b = y} abs(b) {absB = |y|}
        int absB = abs(b);
        // Промежуточное утверждение R2: {absA = |x| и absB = |y|}

        // Шаг C3: вызываем max(absA, absB), где R2 выступает пред-условием P2
        // По тройке {absA = u и absB = v} max(absA, absB) {res = max(u, v)}
        // Подставляем u = |x| и v = |y|:
        int result = max(absA, absB);
        // {Q: result = max(|x|, |y|)}

        return result;
    }
```

**Применение:**
```Java
public static void main(String[] args) {
        System.out.println("maxAbs(-15, 7) = " + maxAbs(-15, 7));   // 15
        System.out.println("maxAbs(-4, -12) = " + maxAbs(-4, -12)); // 12
    }
```

