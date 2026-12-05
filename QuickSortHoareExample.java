public class QuickSortHoareExample {

    /*
     * ====================================================================
     * 1. ДОКАЗАТЕЛЬСТВО КОРРЕКТНОСТИ РЕКУРСИВНЫХ ВЫЗОВОВ (quickSort)
     * ====================================================================
     *
     * Тройка Хоара:
     * {P: arr != null и 0 <= low и high < arr.length}
     *   quickSort(arr, low, high)
     * {Q: для всех k из отрезка [low, high - 1]: arr[k] <= arr[k + 1]
     *     и arr[low..high] является перестановкой исходных элементов}
     *
     * Предусловие P: индексы low и high не выходят за пределы непустого массива arr.
     * Постусловие Q: подмассив arr[low..high] отсортирован по неубыванию и сохраняет исходный набор элементов.
     *
     * Доказательство по математической индукции по длине подмассива n = high - low + 1:
     *
     * 1. Базовый случай (low >= high, длина подмассива n <= 1):
     *    Условие if (low < high) ложно, функция завершается без изменений.
     *    Подмассив из 0 или 1 элемента тривиально отсортирован. Постусловие Q выполняется.
     *
     * 2. Индукционный шаг (low < high, длина подмассива n > 1):
     *    Индукционное предположение: quickSort корректно сортирует любой подмассив длиной строго меньше n.
     *
     *    - Шаг 1 (Разделение): вызывается pivotIndex = partition(arr, low, high).
     *      По постусловию partition, элемент arr[pivotIndex] занимает окончательную позицию:
     *      для всех k из отрезка [low, pivotIndex - 1]: arr[k] <= arr[pivotIndex],
     *      для всех k из отрезка [pivotIndex + 1, high]: arr[k] > arr[pivotIndex].
     *
     *    - Шаг 2 (Левый рекурсивный вызов):
     *      {low <= pivotIndex} quickSort(arr, low, pivotIndex - 1) {arr[low..pivotIndex - 1] отсортирован}
     *      Длина левого подмассива равна (pivotIndex - 1) - low + 1 = pivotIndex - low < n.
     *      По предположению индукции левая часть корректно отсортируется.
     *
     *    - Шаг 3 (Правый рекурсивный вызов):
     *      {pivotIndex <= high} quickSort(arr, pivotIndex + 1, high) {arr[pivotIndex + 1..high] отсортирован}
     *      Длина правого подмассива равна high - (pivotIndex + 1) + 1 = high - pivotIndex < n.
     *      По предположению индукции правая часть корректно отсортируется.
     *
     *    - Композиция результатов: так как левая часть отсортирована и её элементы <= arr[pivotIndex],
     *      а правая часть отсортирована и её элементы > arr[pivotIndex], весь отрезок arr[low..high]
     *      является отсортированным. Постусловие Q выполнено.
     */
    public static void quickSort(int[] arr, int low, int high) {
        if (low < high) {
            int pivotIndex = partition(arr, low, high);
            quickSort(arr, low, pivotIndex - 1);
            quickSort(arr, pivotIndex + 1, high);
        }
    }

    /*
     * ====================================================================
     * 2. ДОКАЗАТЕЛЬСТВО КОРРЕКТНОСТИ ОСНОВНОГО ЦИКЛА (partition)
     * ====================================================================
     *
     * Тройка Хоара:
     * {P: arr != null и 0 <= low < high < arr.length}
     *   partition(arr, low, high)
     * {Q: low <= pivotIndex <= high
     *     и для всех k из отрезка [low, pivotIndex - 1]: arr[k] <= arr[pivotIndex]
     *     и для всех k из отрезка [pivotIndex + 1, high]: arr[k] > arr[pivotIndex]
     *     и arr[low..high] является перестановкой исходных элементов}
     *
     * Предусловие P: передан непустой массив и границы подмассива с минимум двумя элементами (low < high).
     * Постусловие Q: возвращается индекс pivotIndex так, что элементы слева <= опорного, справа > опорного.
     *
     * Инвариант основного цикла for (int j = low; j < high; j++):
     * I: low - 1 <= i < j <= high
     *    и для всех k из отрезка [low, i]: arr[k] <= pivot
     *    и для всех k из отрезка [i + 1, j - 1]: arr[k] > pivot
     *    и arr[high] = pivot
     */
    private static int partition(int[] arr, int low, int high) {
        int pivot = arr[high];
        int i = low - 1;

        /*
         * Доказательство инварианта цикла I:
         *
         * 1. Инициализация (перед первой итерацией, j = low):
         *    i = low - 1, j = low. Отрезки [low, low - 1] и [low, low - 1] пусты,
         *    поэтому условия для всех k выполняются тривиально. Условие low - 1 <= i < j <= high
         *    истинно, так как low < high. Инвариант I выполняется.
         *
         * 2. Процесс (сохранение инварианта на итерации при j < high):
         *    - Если arr[j] <= pivot: i увеличивается на 1, arr[i] и arr[j] меняются местами.
         *      Новый элемент в позиции i не больше pivot (зона [low, i] расширилась корректно),
         *      а прежний элемент arr[i] (при i != j) принадлежал зоне [i, j - 1] и был > pivot,
         *      поэтому после обмена он корректно попадает в зону > pivot на позицию j.
         *    - Если arr[j] > pivot: обменов нет, i не меняется, arr[j] автоматически расширяет
         *      правую зону [i + 1, j] элементов, строго больших pivot.
         *    После инкремента j = j + 1 инвариант I снова истинен.
         *
         * 3. Завершение (выход из цикла при j = high):
         *    Инвариант I гарантирует, что на отрезке [low, i] все элементы <= pivot,
         *    а на отрезке [i + 1, high - 1] все элементы > pivot.
         */
        for (int j = low; j < high; j++) {
            if (arr[j] <= pivot) {
                i++;
                int temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
            }
        }

        // Обмен arr[i + 1] и arr[high] ставит опорный элемент pivot на позицию pivotIndex = i + 1:
        // слева [low, pivotIndex - 1] остаются элементы <= pivot, справа [pivotIndex + 1, high] — > pivot.
        // Постусловие Q для функции partition полностью выполнено.
        int temp = arr[i + 1];
        arr[i + 1] = arr[high];
        arr[high] = temp;

        return i + 1;
    }

    public static void main(String[] args) {
        int[] arr = {10, 7, 8, 9, 1, 5};
        quickSort(arr, 0, arr.length - 1);
        for (int num : arr) {
            System.out.print(num + " "); // 1 5 7 8 9 10
        }
    }
}
