import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * PROBLEM DESCRIPTION:
 * You are given the head of a singly linked-list. The list can be represented as:
 * L0 → L1 → … → Ln - 1 → Ln
 * 
 * Reorder the list to be on the following form:
 * L0 → Ln → L1 → Ln - 1 → L2 → Ln - 2 → …
 * 
 * You may not modify the values in the list's nodes. Only nodes themselves may be changed.
 * 
 * EXAMPLES:
 * Example 1:
 * Input: head = [1,2,3,4]
 * Output: [1,4,2,3]
 * Visual:
 * 1 -> 2 -> 3 -> 4
 * |---------^    |
 *      |---------|
 * 
 * Example 2:
 * Input: head = [1,2,3,4,5]
 * Output: [1,5,2,4,3]
 */

class ListNode {
    int val;
    ListNode next;

    ListNode(int val) {
        this.val = val;
    }
}

public class ReorderListSolutions {

    /**
     * APPROACH 1: Optimal (Slow/Fast Pointers + Reverse + Merge)
     * Time Complexity: O(N)
     * Space Complexity: O(1)
     * 
     * EXPLANATION:
     * This is the most efficient approach as it modifies the list in-place 
     * without requiring any extra memory (like Arrays, Stacks, or Deques).
     * 
     * VISUALIZATION:
     * Input: 1 -> 2 -> 3 -> 4 -> 5
     * 
     * Step 1: Find Middle
     * slow       fast
     *  |          |
     *  v          v
     *  1 -> 2 ->  3  -> 4 -> 5
     * 
     * Step 2: Reverse Second Half
     *  1 -> 2 -> 3 -> null
     *            5 -> 4 -> null  (reversed from 4 -> 5)
     * 
     * Step 3: Merge Alternating
     *  first = 1, second = 5
     *  1 -> 5 -> 2 -> 4 -> 3
     */
    public void reorderListOptimal(ListNode head) {
        if (head == null || head.next == null) return;

        // Step 1: Find middle of the list
        ListNode slow = head;
        ListNode fast = head;

        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }

        // Step 2: Reverse second half
        ListNode second = reverse(slow.next);
        slow.next = null; // break the list to avoid cycles

        // Step 3: Merge both halves
        ListNode first = head;

        while (second != null) {
            // Save next nodes
            ListNode temp1 = first.next;
            ListNode temp2 = second.next;

            // Link first to second, and second to first's next
            first.next = second;
            second.next = temp1;

            // Move pointers forward
            first = temp1;
            second = temp2;
        }
    }

    // Helper method for Approach 1
    private ListNode reverse(ListNode head) {
        ListNode prev = null;
        ListNode curr = head;

        while (curr != null) {
            ListNode next = curr.next;
            curr.next = prev;
            prev = curr;
            curr = next;
        }
        return prev;
    }


    /**
     * APPROACH 2: Using a Deque (Double-Ended Queue)
     * Time Complexity: O(N)
     * Space Complexity: O(N) for storing node references
     * 
     * EXPLANATION:
     * A Deque allows us to pop elements from the front AND the back. 
     * We load all nodes into the deque, then rebuild the list by taking 
     * one from the front, then one from the back, repeatedly.
     * 
     * VISUALIZATION:
     * Input: 1 -> 2 -> 3 -> 4 -> 5
     * 
     * Deque: [1, 2, 3, 4, 5]
     * 
     * Iteration 1:
     * popFirst() -> 1
     * popLast()  -> 5
     * Link: 1 -> 5
     * Deque remaining: [2, 3, 4]
     * 
     * Iteration 2:
     * popFirst() -> 2
     * popLast()  -> 4
     * Link: 5 -> 2 -> 4
     * Deque remaining: [3]
     * 
     * Iteration 3:
     * popFirst() -> 3
     * Link: 4 -> 3 -> null
     */
    public void reorderListUsingDeque(ListNode head) {
        if (head == null || head.next == null) return;
        
        Deque<ListNode> deque = new ArrayDeque<>();
        ListNode curr = head;
        
        // Populate the deque
        while (curr != null) {
            deque.addLast(curr);
            curr = curr.next;
        }
        
        // Rebuild the list
        curr = head;
        while (!deque.isEmpty()) {
            // Take from front
            ListNode front = deque.pollFirst();
            // Take from back (if available)
            ListNode back = deque.pollLast();
            
            if (back != null) {
                front.next = back;
                back.next = deque.peekFirst(); // Point to the new front
            } else {
                front.next = null; // Odd number of elements, close the list
            }
        }
        
        // Ensure the last node points to null
        if (curr != null) {
            curr.next = null;
        }
    }


    /**
     * APPROACH 3: Using an ArrayList (Two Pointers)
     * Time Complexity: O(N)
     * Space Complexity: O(N) for the list of nodes
     * 
     * EXPLANATION:
     * Similar to the Deque approach, but we store references in a standard 
     * ArrayList and use two integer pointers (left and right) to weave 
     * the nodes together.
     * 
     * VISUALIZATION:
     * Array: [Node(1), Node(2), Node(3), Node(4), Node(5)]
     *         ^L                                ^R
     * 
     * L=0, R=4 -> Array[0].next = Array[4], Array[4].next = Array[1] (Next L)
     * L=1, R=3 -> Array[1].next = Array[3], Array[3].next = Array[2] (Next L)
     * L=2, R=2 -> Stop, set Array[2].next = null.
     */
    public void reorderListUsingArray(ListNode head) {
        if (head == null || head.next == null) return;
        
        List<ListNode> list = new ArrayList<>();
        ListNode curr = head;
        
        // Populate the list
        while (curr != null) {
            list.add(curr);
            curr = curr.next;
        }
        
        int left = 0;
        int right = list.size() - 1;
        
        // Weave them together
        while (left < right) {
            list.get(left).next = list.get(right);
            left++;
            
            if (left == right) {
                // Odd number of elements crossover point
                break;
            }
            
            list.get(right).next = list.get(left);
            right--;
        }
        
        // Terminate the list to prevent cycles
        list.get(left).next = null;
    }

    
    /**
     * UTILITY: Print List
     * Helper method to print the list and verify the results.
     */
    public static void printList(ListNode head) {
        ListNode curr = head;
        while (curr != null) {
            System.out.print(curr.val + (curr.next != null ? " -> " : " -> null\n"));
            curr = curr.next;
        }
    }

    
    /**
     * MAIN METHOD: Demonstrating the approaches.
     */
    public static void main(String[] args) {
        ReorderListSolutions solver = new ReorderListSolutions();
        
        // Test Case 1: Optimal
        ListNode head1 = new ListNode(1);
        head1.next = new ListNode(2);
        head1.next.next = new ListNode(3);
        head1.next.next.next = new ListNode(4);
        
        System.out.println("Original List 1: 1 -> 2 -> 3 -> 4 -> null");
        solver.reorderListOptimal(head1);
        System.out.print("Optimal Output:  ");
        printList(head1);
        System.out.println("-------------------------------------------------");
        
        // Test Case 2: Deque
        ListNode head2 = new ListNode(1);
        head2.next = new ListNode(2);
        head2.next.next = new ListNode(3);
        head2.next.next.next = new ListNode(4);
        head2.next.next.next.next = new ListNode(5);
        
        System.out.println("Original List 2: 1 -> 2 -> 3 -> 4 -> 5 -> null");
        solver.reorderListUsingDeque(head2);
        System.out.print("Deque Output:    ");
        printList(head2);
        System.out.println("-------------------------------------------------");

        // Test Case 3: ArrayList
        ListNode head3 = new ListNode(10);
        head3.next = new ListNode(20);
        head3.next.next = new ListNode(30);
        head3.next.next.next = new ListNode(40);
        head3.next.next.next.next = new ListNode(50);
        head3.next.next.next.next.next = new ListNode(60);
        
        System.out.println("Original List 3: 10 -> 20 -> 30 -> 40 -> 50 -> 60 -> null");
        solver.reorderListUsingArray(head3);
        System.out.print("Array Output:    ");
        printList(head3);
    }
}
















































/*
 * LeetCode 143: Reorder List
 *
 * Given a singly linked list:
 * L0 -> L1 -> L2 -> ... -> Ln-1 -> Ln
 *
 * Reorder it into:
 * L0 -> Ln -> L1 -> Ln-1 -> L2 -> Ln-2 -> ...
 *
 * IMPORTANT:
 * - Do not modify node values.
 * - Only modify node connections (next pointers).
 *
 * Example 1:
 * Input:  1 -> 2 -> 3 -> 4
 * Output: 1 -> 4 -> 2 -> 3
 *
 * Example 2:
 * Input:  1 -> 2 -> 3 -> 4 -> 5
 * Output: 1 -> 5 -> 2 -> 4 -> 3
 *
 * Node Definition:
 * public class ListNode {
 *     int val;
 *     ListNode next;
 *     ListNode() {}
 *     ListNode(int val) { this.val = val; }
 *     ListNode(int val, ListNode next) {
 *         this.val = val;
 *         this.next = next;
 *     }
 * }
 */

public class ReorderList {

    /*
     * APPROACH 1: Find Middle + Reverse Second Half + Merge (OPTIMAL)
     *
     * This is the standard interview solution.
     *
     * Three steps:
     *
     * STEP 1: Find the middle using Slow and Fast pointers.
     *
     * STEP 2: Reverse the second half of the linked list.
     *
     * STEP 3: Alternately merge the first and reversed second halves.
     *
     * Example:
     *
     * Original:
     * 1 -> 2 -> 3 -> 4 -> 5
     *
     * STEP 1: Find middle.
     *
     * First half:  1 -> 2 -> 3
     * Second half: 4 -> 5
     *
     * STEP 2: Reverse second half.
     *
     * First half:  1 -> 2 -> 3
     * Second half: 5 -> 4
     *
     * STEP 3: Merge alternately.
     *
     * 1 -> 5 -> 2 -> 4 -> 3
     *
     * WHY SLOW AND FAST POINTERS?
     *
     * slow moves one step at a time.
     * fast moves two steps at a time.
     *
     * When fast reaches the end, slow is at the middle.
     *
     * For an odd-length list:
     * 1 -> 2 -> 3 -> 4 -> 5
     *           ^
     *          slow
     *
     * For an even-length list:
     * 1 -> 2 -> 3 -> 4
     *       ^
     *      slow
     *
     * The condition:
     * fast != null && fast.next != null
     *
     * ensures that fast can safely move two steps.
     *
     * WHY REVERSE THE SECOND HALF?
     *
     * We need nodes in reverse order:
     *
     * Original second half: 3 -> 4 -> 5
     * Required order:        5 -> 4 -> 3
     *
     * Reversing makes the required nodes available sequentially.
     *
     * WHY USE FOUR POINTERS DURING MERGING?
     *
     * first      = Current node in the first half.
     * second     = Current node in the reversed second half.
     * firstNext  = Saves the next node in the first half.
     * secondNext = Saves the next node in the second half.
     *
     * We must save next pointers before modifying connections.
     * Otherwise, we can lose access to the remaining nodes.
     *
     * Time Complexity: O(n)
     *
     * Let n be the number of nodes.
     *
     * Step 1: Find middle.
     * - Slow and fast pointers traverse the list.
     * - Fast moves two nodes per iteration.
     * - The loop runs approximately n/2 times.
     * - Complexity: O(n).
     *
     * Step 2: Reverse second half.
     * - The second half contains approximately n/2 nodes.
     * - Each node is visited and its next pointer is changed once.
     * - Complexity: O(n/2) = O(n).
     *
     * Step 3: Merge both halves.
     * - Each node is processed at most once.
     * - Approximately n/2 merge iterations.
     * - Complexity: O(n).
     *
     * Total:
     * O(n) + O(n) + O(n) = O(3n) = O(n).
     *
     * Space Complexity: O(1)
     * - Only a fixed number of pointers are maintained.
     * - No arrays, collections, recursion, or additional nodes.
     * - All operations modify existing next pointers.
     * - Auxiliary space is constant regardless of n.
     */
    public void reorderList(ListNode head) {

        // Edge case: A list with 0, 1, or 2 nodes is already reordered.
        if (head == null || head.next == null || head.next.next == null) {
            return;
        }

        // STEP 1: Find the middle of the linked list.
        ListNode slow = head;
        ListNode fast = head;

        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }

        // For odd length, slow points to the exact middle.
        // For even length, slow points to the second middle.
        //
        // Disconnect the first half from the second half.
        ListNode second = slow.next;
        slow.next = null;

        // STEP 2: Reverse the second half.
        ListNode prev = null;
        ListNode current = second;

        while (current != null) {

            // Save the next node before reversing the connection.
            ListNode nextNode = current.next;

            // Reverse current node's pointer.
            current.next = prev;

            // Move both pointers forward.
            prev = current;
            current = nextNode;
        }

        // prev is the new head of the reversed second half.
        second = prev;

        // STEP 3: Merge the two halves alternately.
        ListNode first = head;

        while (second != null) {

            // Save the remaining nodes before changing connections.
            ListNode firstNext = first.next;
            ListNode secondNext = second.next;

            // Insert one node from the second half after first.
            first.next = second;
            second.next = firstNext;

            // Move to the next pair of nodes.
            first = firstNext;
            second = secondNext;
        }
    }

    /*
     * APPROACH 2: Find Middle + Reverse + Merge (Using Helper Methods)
     *
     * Same optimal algorithm as Approach 1, but decomposed into
     * separate methods.
     *
     * Advantages:
     * - Cleaner separation of responsibilities.
     * - Easier to understand and test individual operations.
     * - Reusable reverse and middle-finding methods.
     *
     * Disadvantage:
     * - Additional method calls, but these are O(1) overhead
     *   and do not change the asymptotic complexity.
     *
     * Time Complexity: O(n)
     * - Finding middle: O(n).
     * - Reversing second half: O(n/2) = O(n).
     * - Merging: O(n/2) = O(n).
     * - Total: O(n).
     *
     * Space Complexity: O(1)
     * - All helper methods are iterative.
     * - Only a constant number of references are used.
     */
    public void reorderListWithHelpers(ListNode head) {

        if (head == null || head.next == null) {
            return;
        }

        // STEP 1: Find the end of the first half.
        ListNode middle = findMiddle(head);

        // STEP 2: Separate the two halves.
        ListNode second = middle.next;
        middle.next = null;

        // STEP 3: Reverse the second half.
        second = reverse(second);

        // STEP 4: Merge both halves alternately.
        mergeAlternately(head, second);
    }

    /*
     * Returns the end of the first half.
     *
     * For odd length:
     * 1 -> 2 -> 3 -> 4 -> 5
     *           ^
     *          slow
     *
     * For even length:
     * 1 -> 2 -> 3 -> 4
     *       ^
     *      slow
     *
     * Time: O(n)
     * Space: O(1)
     */
    private ListNode findMiddle(ListNode head) {

        ListNode slow = head;
        ListNode fast = head;

        while (fast.next != null && fast.next.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }

        return slow;
    }

    /*
     * Reverses a linked list iteratively.
     *
     * Example:
     * 1 -> 2 -> 3 -> null
     *
     * Becomes:
     * 3 -> 2 -> 1 -> null
     *
     * Time: O(k), where k is the number of nodes.
     * - Every node is visited exactly once.
     *
     * Space: O(1)
     * - Uses prev, current, and nextNode references.
     */
    private ListNode reverse(ListNode head) {

        ListNode prev = null;
        ListNode current = head;

        while (current != null) {

            ListNode nextNode = current.next;

            current.next = prev;

            prev = current;
            current = nextNode;
        }

        return prev;
    }

    /*
     * Merges two lists alternately.
     *
     * First:  1 -> 2 -> 3
     * Second: 5 -> 4
     *
     * Result: 1 -> 5 -> 2 -> 4 -> 3
     *
     * Time: O(min(n1, n2))
     * - Processes one node from each list per iteration.
     *
     * Space: O(1)
     * - Only a fixed number of references are used.
     */
    private void mergeAlternately(ListNode first, ListNode second) {

        while (second != null) {

            ListNode firstNext = first.next;
            ListNode secondNext = second.next;

            first.next = second;
            second.next = firstNext;

            first = firstNext;
            second = secondNext;
        }
    }

    /*
     * APPROACH 3: Using an ArrayList (Extra Space)
     *
     * Idea:
     * Store references to all existing nodes in an ArrayList.
     *
     * Then use two pointers:
     * left  = First node.
     * right = Last node.
     *
     * Alternately connect:
     * left -> right -> next left -> next right.
     *
     * IMPORTANT:
     * We store node references, NOT node values.
     * This satisfies the requirement that node values must not change.
     *
     * Example:
     *
     * ArrayList:
     * [1, 2, 3, 4, 5]
     *
     * Reorder:
     * 1 -> 5 -> 2 -> 4 -> 3
     *
     * Time Complexity: O(n)
     *
     * 1. Store nodes:
     *    - Traverse all n nodes.
     *    - O(n).
     *
     * 2. Reorder:
     *    - Each node is accessed by index in O(1).
     *    - Each node is connected once.
     *    - O(n).
     *
     * 3. Terminate the list:
     *    - One pointer assignment.
     *    - O(1).
     *
     * Total: O(n).
     *
     * Space Complexity: O(n)
     * - ArrayList stores n node references.
     * - It does not duplicate the actual linked list nodes.
     * - Nevertheless, the additional reference storage grows
     *   linearly with the number of nodes.
     */
    public void reorderListUsingArrayList(ListNode head) {

        if (head == null || head.next == null) {
            return;
        }

        java.util.List<ListNode> nodes = new java.util.ArrayList<>();

        // Store references to existing nodes.
        ListNode current = head;

        while (current != null) {
            nodes.add(current);
            current = current.next;
        }

        int left = 0;
        int right = nodes.size() - 1;

        // Connect nodes alternately from both ends.
        while (left < right) {

            // Connect the left node to the right node.
            nodes.get(left).next = nodes.get(right);

            // Move left forward.
            left++;

            // If both pointers meet, avoid creating a cycle.
            if (left == right) {
                break;
            }

            // Connect the right node to the next left node.
            nodes.get(right).next = nodes.get(left);

            // Move right backward.
            right--;
        }

        // Important: Terminate the final node.
        // Without this, the old next pointer might create a cycle.
        nodes.get(left).next = null;
    }

    /*
     * APPROACH 4: Using an Array (Node References)
     *
     * Idea:
     * Same logic as Approach 3, but use a ListNode array
     * instead of ArrayList.
     *
     * Two passes:
     * 1. Count nodes.
     * 2. Store node references and reorder.
     *
     * Time Complexity: O(n)
     * - Counting nodes: O(n).
     * - Filling array: O(n).
     * - Reordering: O(n).
     * - Total: O(n).
     *
     * Space Complexity: O(n)
     * - The array stores n node references.
     * - No additional linked list nodes are created.
     */
    public void reorderListUsingArray(ListNode head) {

        if (head == null || head.next == null) {
            return;
        }

        // Count the total number of nodes.
        int size = 0;
        ListNode current = head;

        while (current != null) {
            size++;
            current = current.next;
        }

        // Store references to existing nodes.
        ListNode[] nodes = new ListNode[size];

        current = head;

        for (int i = 0; i < size; i++) {
            nodes[i] = current;
            current = current.next;
        }

        int left = 0;
        int right = size - 1;

        while (left < right) {

            nodes[left].next = nodes[right];
            left++;

            if (left == right) {
                break;
            }

            nodes[right].next = nodes[left];
            right--;
        }

        // Prevent a cycle by explicitly terminating the list.
        nodes[left].next = null;
    }

    /*
     * APPROACH 5: Recursive Reordering
     *
     * Idea:
     * Use recursion to process nodes from the end while maintaining
     * a pointer moving forward from the beginning.
     *
     * Maintain:
     * left = Pointer starting at the head.
     *
     * Recursion:
     * - Recurse until right reaches the end.
     * - On returning, right moves backward through the list.
     * - Insert right after left.
     * - Move left forward.
     *
     * Example:
     * 1 -> 2 -> 3 -> 4 -> 5
     *
     * Recursion reaches 5 first.
     *
     * During stack unwinding:
     * Insert 5 after 1.
     * Insert 4 after 2.
     *
     * Result:
     * 1 -> 5 -> 2 -> 4 -> 3
     *
     * IMPORTANT:
     * A stopping condition is required when left and right
     * pointers meet or cross.
     *
     * Otherwise, the algorithm can create cycles.
     *
     * Time Complexity: O(n)
     * - Every node is visited once during recursion.
     * - Each stack-unwinding step performs O(1) pointer updates.
     * - Total work is O(n).
     *
     * Space Complexity: O(n)
     * - Recursion creates approximately n stack frames.
     * - Each frame consumes constant stack space.
     * - Maximum recursion depth is O(n).
     *
     * WARNING:
     * For n up to 50,000, this approach can cause StackOverflowError
     * in Java. Prefer the iterative solution.
     */
    private ListNode recursiveLeft;

    public void reorderListRecursive(ListNode head) {

        recursiveLeft = head;
        reorderRecursive(head);
    }

    private void reorderRecursive(ListNode right) {

        // Base case: reached the end.
        if (right == null) {
            return;
        }

        // Process nodes from the end during stack unwinding.
        reorderRecursive(right.next);

        // Stop when the two pointers meet.
        // This also handles the even-length crossing case.
        if (recursiveLeft == null) {
            return;
        }

        if (recursiveLeft == right || recursiveLeft.next == right) {
            right.next = null;
            recursiveLeft = null;
            return;
        }

        // Insert the right node immediately after the left node.
        ListNode nextLeft = recursiveLeft.next;

        recursiveLeft.next = right;
        right.next = nextLeft;

        // Move left forward for the next insertion.
        recursiveLeft = nextLeft;
    }

    /*
     * APPROACH COMPARISON
     *
     * +---------------------------------------+----------+----------+
     * | Approach                              | Time     | Space    |
     * +---------------------------------------+----------+----------+
     * | Middle + Reverse + Merge              | O(n)     | O(1)     |
     * | Helper Methods                        | O(n)     | O(1)     |
     * | ArrayList of Node References           | O(n)     | O(n)     |
     * | Array of Node References               | O(n)     | O(n)     |
     * | Recursive                              | O(n)     | O(n)     |
     * +---------------------------------------+----------+----------+
     *
     * RECOMMENDATION:
     *
     * Use APPROACH 1 or APPROACH 2 in interviews.
     *
     * The standard optimal pattern is:
     *
     * 1. Slow/Fast Pointers -> Find Middle.
     * 2. Reverse Linked List -> Reverse Second Half.
     * 3. Merge Two Lists -> Alternate Nodes.
     *
     * This combines three fundamental linked-list patterns.
     *
     * IMPORTANT EDGE CASES:
     *
     * 1. Single node:
     *    [1] -> [1]
     *
     * 2. Two nodes:
     *    [1,2] -> [1,2]
     *
     * 3. Odd number of nodes:
     *    [1,2,3,4,5] -> [1,5,2,4,3]
     *
     * 4. Even number of nodes:
     *    [1,2,3,4] -> [1,4,2,3]
     *
     * 5. Three nodes:
     *    [1,2,3] -> [1,3,2]
     *
     * 6. Maximum constraints:
     *    n = 50,000.
     *    Iterative O(1) auxiliary space solution is safe.
     */
}
