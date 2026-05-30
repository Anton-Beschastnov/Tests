package by.beschastnov.algorithms;

/**
 * Вам даны два непустых связанных списка, представляющих два неотрицательных целых числа. Цифры хранятся в обратном порядке,
 * и каждый из их узлов содержит одну цифру. Сложите два числа и верните сумму в виде связанного списка.
 * Можно предположить, что эти два числа не содержат ведущих нулей, за исключением самого числа 0.
 * <p>
 * Входные данные: l1 = [2,4,3], l2 = [5,6,4]
 * Выходные данные: [7,0,8]
 * Пояснение: 342 + 465 = 807.
 * Пример 2:
 * <p>
 * Вход: l1 = [0], l2 = [0]
 * Выход: [0]
 * Пример 3:
 * <p>
 * Вход: l1 = [9,9,9,9,9,9,9], l2 = [9,9,9,9]
 * Выход: [8,9,9,9,0,0,0,1]
 * <p>
 * Ограничения:
 * Количество узлов в каждом связанном списке находится в заданном диапазоне [1, 100].
 * 0 <= Node.val <= 9
 * Гарантируется, что список представляет собой число, не имеющее ведущих нулей.
 * <p>
 * Definition for singly-linked list.
 * public class ListNode {
 * int val;
 * ListNode next;
 * ListNode() {}
 * ListNode(int val) { this.val = val; }
 * ListNode(int val, ListNode next) { this.val = val; this.next = next; }
 * }
 */
public class AddTwoNumbers {
    public static void main(String[] args) {
        int[] nums1 = new int[]{9, 9, 9, 9, 9, 9, 9};
        int[] nums2 = new int[]{9, 9, 9, 9};
        ListNode result = addTwoNumbers(getListNodes(nums1), getListNodes(nums2));
        System.out.println(getNumber(result));
    }

    public static ListNode addTwoNumbers(ListNode l1, ListNode l2) {
        ListNode result = new ListNode(0);
        if (l1 == null && l2 == null) {
            return result;
        }
        ListNode currentNode = result;
        int des = 0;
        while (l1 != null || l2 != null) {
            int a = l1 == null ? 0 : l1.val;
            int b = l2 == null ? 0 : l2.val;
            int sum = a + b + des;
            currentNode.next = new ListNode(sum % 10);
            currentNode = currentNode.next;
            des = sum / 10;
            if (l1 != null) {
                l1 = l1.next;
            }
            if (l2 != null) {
                l2 = l2.next;
            }
        }
        if (des != 0) {
            currentNode.next = new ListNode(des);
        }
        return result.next;
    }

    static class ListNode {
        int val;
        ListNode next;

        ListNode() {
        }

        ListNode(int val) {
            this.val = val;
        }

        ListNode(int val, ListNode next) {
            this.val = val;
            this.next = next;
        }
    }

    private static ListNode getListNodes(int[] nums) {
        ListNode result = new ListNode(0);
        ListNode currentNode = result;
        for (int i : nums) {
            currentNode.next = new ListNode(i);
            currentNode = currentNode.next;
        }
        return result.next;
    }

    private static String getNumber(ListNode result) {
        StringBuffer sb = new StringBuffer();
        while (result != null) {
            sb.append(result.val);
            result = result.next;
        }
        return sb.toString();
    }

}