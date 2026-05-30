package by.beschastnov.algorithms;

import java.util.HashMap;
import java.util.Map;

/**
 * Дан массив целых чисел nums и целое число target. Верните индексы этих двух чисел, сумма которых равна target.
 * Можно предположить, что для каждого входного значения существует ровно одно решение, и нельзя использовать один и тот же элемент дважды.
 * Вы можете вернуть ответ в любом порядке.
 *
 * Пример 1:
 *
 * Входные данные: nums = [2,7,11,15], target = 9
 *  Выходные данные: [0,1]
 *  Пояснение: Поскольку nums[0] + nums[1] == 9, мы возвращаем [0, 1].
 * Пример 2:
 *
 * Входные данные: nums = [3,2,4], target = 6
 *  Выходные данные: [1,2]
 * Пример 3:
 *
 * Входные данные: nums = [3,3], target = 6
 *  Выходные данные: [0,1]
 *
 * Ограничения:
 *
 * 2 <= nums.length <= 104
 * -109 <= nums[i] <= 109
 * -109 <= target <= 109
 * Существует только один правильный ответ.
 */
public class TwoSum {
    public static void main(String[] args) {
        int[] nums = new int[]{2, 7, 11, 15};
        int target = 9;
        int[] result = new TwoSum().twoSum(nums, target);
        System.out.println(result[0] + " " + result[1]);
    }
    public int[] twoSum(int[] nums, int target) {
        Map<Integer, Integer> masMap = new HashMap<>();
        for(int i =0; i<nums.length; i++) {
            masMap.put(nums[i], i);
        }
        for(int j = 0; j<nums.length; j++) {
            Integer keyMap = target-nums[j];
            Integer result = masMap.get(keyMap);
            if(result!=null&&j!=result){
                return new int[]{j, result};
            }
        }
        return null;
    }
}