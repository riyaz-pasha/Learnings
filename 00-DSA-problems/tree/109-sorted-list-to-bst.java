class SortedListToBST {

    private ListNode current;

    public TreeNode sortedListToBST(ListNode head) {
        int size = getSize(head);
        this.current = head;
        return buildBST(0, size - 1);
    }

    private int getSize(ListNode node) {
        int size = 0;
        while (node != null) {
            size++;
            node = node.next;
        }
        return size;
    }

    private TreeNode buildBST(int left, int right) {
        if (left > right) {
            return null;
        }
        int mid = left + (right - left) / 2;
        TreeNode leftChild = buildBST(left, mid - 1);

        TreeNode root = new TreeNode(current.val);
        current = current.next;

        TreeNode rightChild = buildBST(mid + 1, right);

        root.left = leftChild;
        root.right = rightChild;

        return root;
    }
}

















































public class SortedListToBST {

    // ================================================================
    // SUPPORTING DATA STRUCTURES
    // ================================================================

    /*
     * Singly Linked List Node.
     *
     * Example:
     * 1 -> 2 -> 3 -> 4 -> 5 -> null
     */
    public static class ListNode {

        int val;
        ListNode next;

        ListNode(int val) {
            this.val = val;
        }

        ListNode(int val, ListNode next) {
            this.val = val;
            this.next = next;
        }
    }

    /*
     * Binary Tree Node.
     */
    public static class TreeNode {

        int val;
        TreeNode left;
        TreeNode right;

        TreeNode(int val) {
            this.val = val;
        }
    }

    /*
     * Shared linked-list cursor.
     *
     * Java passes object references by value.
     *
     * Wrapping the ListNode reference inside an object allows
     * recursive calls to advance the same shared cursor.
     *
     * Used by Solution 1.
     */
    private static class ListCursor {

        ListNode node;

        ListCursor(ListNode node) {
            this.node = node;
        }
    }


    // ================================================================
    // COMMON HELPER METHODS
    // ================================================================

    /*
     * Calculate the total number of nodes in the linked list.
     *
     * Time Complexity: O(n)
     * - We visit every linked-list node exactly once.
     *
     * Space Complexity: O(1)
     * - Only one pointer and one counter are maintained.
     */
    private int getSize(ListNode head) {

        int size = 0;

        ListNode current = head;

        while (current != null) {

            size++;

            current = current.next;
        }

        return size;
    }


    /*
     * Calculate the middle index of an inclusive array/index range.
     *
     * Range: [left, right]
     *
     * chooseUpperMiddle = false:
     *
     *     Lower middle.
     *
     *     Example: [0, 1, 2, 3]
     *     Result:  1
     *
     *
     * chooseUpperMiddle = true:
     *
     *     Upper middle.
     *
     *     Example: [0, 1, 2, 3]
     *     Result:  2
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     */
    private int getMiddleIndex(
            int left,
            int right,
            boolean chooseUpperMiddle
    ) {

        if (chooseUpperMiddle) {

            // Upper middle.
            return left + (right - left + 1) / 2;
        }

        // Lower middle.
        return left + (right - left) / 2;
    }


    // ################################################################
    // SOLUTION 1: INORDER TRAVERSAL + LINKED LIST CURSOR
    // ################################################################

    /*
     * RECOMMENDED APPROACH: OPTIMAL SOLUTION
     *
     * Time Complexity:  O(n)
     * Auxiliary Space:  O(log n)
     *
     * WHY O(n) TIME?
     *
     * 1. Calculate linked-list size:
     *       O(n)
     *
     * 2. Construct the BST:
     *       Every linked-list node is consumed exactly once.
     *       Every tree node is created exactly once.
     *       Therefore, O(n).
     *
     * Total:
     *       O(n) + O(n) = O(n)
     *
     *
     * WHY O(log n) SPACE?
     *
     * The BST is constructed by repeatedly dividing the index range
     * approximately into two halves.
     *
     * Therefore, the maximum recursion depth is O(log n).
     *
     * Each recursive stack frame uses O(1) local space.
     *
     * Hence, auxiliary space = O(log n).
     *
     * The returned BST itself occupies O(n) memory, which is output
     * space and is excluded from auxiliary-space complexity.
     *
     *
     * CORE INTUITION:
     *
     * Inorder traversal of a BST produces sorted values.
     *
     * Given a sorted linked list, we can construct a BST by consuming
     * the linked-list elements in inorder sequence.
     *
     * Instead of repeatedly finding the middle linked-list node,
     * let the recursive structure determine the position of each node.
     *
     * Recursion order:
     *
     *       LEFT SUBTREE -> ROOT -> RIGHT SUBTREE
     *
     * The linked-list cursor advances naturally in this order.
     *
     * NO middle-node searching.
     * NO linked-list modification.
     * Every linked-list node is visited once.
     */


    /*
     * VARIANT 1A: LOWER MIDDLE
     *
     * Default LeetCode-compatible implementation.
     *
     * Example:
     *
     * Input:
     * 1 -> 2 -> 3 -> 4
     *
     * Lower middle = 2
     *
     *          2
     *         / \
     *        1   3
     *             \
     *              4
     */
    public TreeNode sortedListToBST(ListNode head) {

        // Step 1: Calculate the number of linked-list nodes.
        //
        // Time: O(n)
        // Space: O(1)
        int size = getSize(head);

        // Step 2: Create a shared cursor.
        //
        // Initially, it points to the first linked-list node.
        ListCursor cursor = new ListCursor(head);

        // Step 3: Build the BST over the complete index range.
        //
        // false = choose lower middle.
        //
        // For an empty list:
        // left = 0, right = -1.
        // The recursive base case returns null.
        return buildInOrder(
                cursor,
                0,
                size - 1,
                false
        );
    }


    /*
     * VARIANT 1B: UPPER MIDDLE
     *
     * Exactly the same algorithm.
     *
     * Only the middle-index calculation changes.
     *
     * Example:
     *
     * Input:
     * 1 -> 2 -> 3 -> 4
     *
     * Upper middle = 3
     *
     *          3
     *         / \
     *        2   4
     *       /
     *      1
     */
    public TreeNode sortedListToBSTUpperMiddle(ListNode head) {

        int size = getSize(head);

        ListCursor cursor = new ListCursor(head);

        // true = choose upper middle.
        return buildInOrder(
                cursor,
                0,
                size - 1,
                true
        );
    }


    /*
     * Recursive helper for Solution 1.
     *
     * Parameters:
     *
     * cursor:
     *     Shared linked-list cursor.
     *
     * left:
     *     Starting index of the current subtree.
     *
     * right:
     *     Ending index of the current subtree.
     *
     * chooseUpperMiddle:
     *     Determines lower or upper middle selection.
     *
     *
     * IMPORTANT:
     *
     * We are using indices only to determine the shape of the BST.
     *
     * We DO NOT use these indices to access linked-list elements.
     *
     * The cursor provides the actual values.
     */
    private TreeNode buildInOrder(
            ListCursor cursor,
            int left,
            int right,
            boolean chooseUpperMiddle
    ) {

        // Base case:
        //
        // No elements are available for the current subtree.
        if (left > right) {
            return null;
        }

        // Step 1: Determine the middle index.
        //
        // This decides how many elements belong to the left
        // and right subtrees.
        int mid = getMiddleIndex(
                left,
                right,
                chooseUpperMiddle
        );

        // Step 2: Construct the left subtree FIRST.
        //
        // This is important.
        //
        // The left subtree must consume all its linked-list elements
        // before we consume the element belonging to the root.
        //
        // The shared cursor advances automatically during recursion.
        TreeNode leftChild = buildInOrder(
                cursor,
                left,
                mid - 1,
                chooseUpperMiddle
        );

        // Step 3: The cursor now points to the current root's value.
        //
        // We don't search for the middle linked-list node.
        //
        // The recursive structure has already determined which
        // element belongs at this position.
        TreeNode root = new TreeNode(cursor.node.val);

        // Step 4: Consume the current linked-list node.
        //
        // Move the cursor to the next element.
        cursor.node = cursor.node.next;

        // Step 5: Construct the right subtree.
        //
        // The cursor now starts from the next unconsumed element.
        TreeNode rightChild = buildInOrder(
                cursor,
                mid + 1,
                right,
                chooseUpperMiddle
        );

        // Step 6: Connect the left and right subtrees.
        root.left = leftChild;
        root.right = rightChild;

        return root;

        /*
         * COMPLEXITY OF THIS RECURSIVE METHOD:
         *
         * Time: O(n)
         *
         * Every tree node corresponds to exactly one recursive call
         * that creates a node.
         *
         * There are n node-creating calls and O(n) base-case calls.
         * Each call performs O(1) work.
         *
         * Therefore, total work = O(n).
         *
         * Stack Space: O(log n)
         *
         * Each recursive call divides the current index range
         * approximately in half.
         *
         * Maximum recursion depth:
         *
         *     n -> n/2 -> n/4 -> n/8 -> ... -> 1
         *
         * Number of divisions = log2(n).
         *
         * Therefore, stack space = O(log n).
         */
    }


    // ################################################################
    // SOLUTION 2: CONVERT LINKED LIST TO ARRAY + RECURSION
    // ################################################################

    /*
     * OPTIMAL TIME COMPLEXITY: O(n)
     *
     * Auxiliary Space: O(n)
     *
     * APPROACH:
     *
     * Linked lists do not support random access.
     *
     * Accessing an arbitrary element requires traversing the list.
     *
     * Arrays support O(1) random access.
     *
     * Therefore:
     *
     * 1. Convert the linked list into an integer array.
     *
     * 2. Use the standard sorted-array-to-BST algorithm.
     *
     * 3. Select the middle element as the root.
     *
     * 4. Recursively construct the left and right subtrees.
     *
     *
     * TIME COMPLEXITY:
     *
     * Calculate list size:        O(n)
     * Copy linked list to array:  O(n)
     * Construct BST from array:   O(n)
     *
     * Total: O(n).
     *
     *
     * SPACE COMPLEXITY:
     *
     * Array allocation: O(n)
     *
     * Recursion stack: O(log n)
     *
     * Total auxiliary space:
     *
     *     O(n) + O(log n) = O(n)
     *
     * This approach is simple and efficient but requires additional
     * memory to store all linked-list values.
     *
     * The output BST additionally occupies O(n) memory.
     */


    /*
     * VARIANT 2A: LOWER MIDDLE
     */
    public TreeNode sortedListToBSTByArray(ListNode head) {

        // Step 1: Calculate linked-list size.
        //
        // Time: O(n)
        int size = getSize(head);

        // Step 2: Allocate an array.
        //
        // Space: O(n)
        int[] values = new int[size];

        // Step 3: Copy linked-list values into the array.
        //
        // Each node is visited exactly once.
        //
        // Time: O(n)
        ListNode current = head;

        for (int i = 0; i < size; i++) {

            values[i] = current.val;

            current = current.next;
        }

        // Step 4: Construct BST using the sorted array.
        //
        // false = lower middle.
        return buildFromArray(
                values,
                0,
                size - 1,
                false
        );
    }


    /*
     * VARIANT 2B: UPPER MIDDLE
     */
    public TreeNode sortedListToBSTByArrayUpperMiddle(ListNode head) {

        int size = getSize(head);

        int[] values = new int[size];

        ListNode current = head;

        for (int i = 0; i < size; i++) {

            values[i] = current.val;

            current = current.next;
        }

        // true = upper middle.
        return buildFromArray(
                values,
                0,
                size - 1,
                true
        );
    }


    /*
     * Standard sorted-array-to-BST recursive implementation.
     *
     * IMPORTANT DIFFERENCE FROM SOLUTION 1:
     *
     * Here we can directly access:
     *
     *     values[mid]
     *
     * Because array random access takes O(1) time.
     */
    private TreeNode buildFromArray(
            int[] values,
            int left,
            int right,
            boolean chooseUpperMiddle
    ) {

        // Base case: Empty range.
        if (left > right) {
            return null;
        }

        // Step 1: Find the middle index.
        //
        // O(1) calculation.
        int mid = getMiddleIndex(
                left,
                right,
                chooseUpperMiddle
        );

        // Step 2: Create the root using the middle array element.
        //
        // Array access takes O(1).
        TreeNode root = new TreeNode(values[mid]);

        // Step 3: Construct left subtree.
        root.left = buildFromArray(
                values,
                left,
                mid - 1,
                chooseUpperMiddle
        );

        // Step 4: Construct right subtree.
        root.right = buildFromArray(
                values,
                mid + 1,
                right,
                chooseUpperMiddle
        );

        return root;

        /*
         * COMPLEXITY:
         *
         * Time: O(n)
         *
         * Every array element becomes exactly one tree node.
         *
         * Each recursive call performs O(1) work:
         *
         * - Calculate middle index.
         * - Access array element.
         * - Create tree node.
         *
         * There are O(n) total recursive calls.
         *
         * Therefore, O(n) time.
         *
         *
         * Recursion stack: O(log n)
         *
         * The index range is divided approximately in half
         * at every recursive level.
         *
         * Therefore, maximum recursion depth is O(log n).
         *
         *
         * Total auxiliary space:
         *
         * Array = O(n)
         * Stack = O(log n)
         *
         * O(n) + O(log n) = O(n).
         */
    }


    // ################################################################
    // SOLUTION 3: FAST/SLOW POINTERS + PHYSICAL LIST SPLITTING
    // ################################################################

    /*
     * APPROACH:
     *
     * 1. Find the middle linked-list node using fast and slow pointers.
     *
     * 2. Make the middle node the BST root.
     *
     * 3. Split the original linked list into independent portions:
     *
     *        Left half | Middle | Right half
     *
     * 4. Recursively construct the left and right subtrees.
     *
     *
     * TIME COMPLEXITY: O(n log n)
     *
     * WHY?
     *
     * Finding the middle of a linked list with k nodes costs O(k).
     *
     * We repeat middle searching for every recursive subtree.
     *
     * Recurrence:
     *
     *     T(n) = 2T(n/2) + O(n)
     *
     * At each recursion level, the total number of nodes
     * scanned across all sublists is O(n).
     *
     * The number of levels is O(log n), because every list
     * is divided approximately in half.
     *
     * Therefore:
     *
     *     T(n) = O(n) * O(log n)
     *
     *     T(n) = O(n log n)
     *
     *
     * SPACE COMPLEXITY:
     *
     * Maximum recursion depth = O(log n).
     *
     * Every recursive call uses only a constant number of pointers.
     *
     * Therefore, auxiliary space = O(log n).
     *
     * The returned BST occupies O(n) additional output memory.
     *
     *
     * IMPORTANT:
     *
     * This approach modifies the original linked list.
     */


    /*
     * VARIANT 3A: UPPER MIDDLE
     *
     * fast starts at head.
     *
     * For an even-sized list, the upper middle is selected.
     *
     * Example:
     *
     * 1 -> 2 -> 3 -> 4
     *
     * slow = 3
     */
    public TreeNode sortedListToBSTBySplitting(ListNode head) {

        return buildBySplitting(head, true);
    }


    /*
     * VARIANT 3B: LOWER MIDDLE
     *
     * fast starts at head.next.
     *
     * For an even-sized list, the lower middle is selected.
     *
     * Example:
     *
     * 1 -> 2 -> 3 -> 4
     *
     * slow = 2
     */
    public TreeNode sortedListToBSTBySplittingLowerMiddle(
            ListNode head
    ) {

        return buildBySplitting(head, false);
    }


    /*
     * Recursive helper for Solution 3.
     *
     * chooseUpperMiddle = true:
     *
     *     fast = head
     *
     * chooseUpperMiddle = false:
     *
     *     fast = head.next
     *
     *
     * WHY DO WE NEED prev?
     *
     * Suppose the linked list is:
     *
     *     1 -> 2 -> 3 -> 4 -> 5
     *
     * After fast/slow traversal:
     *
     *     prev = 2
     *     slow = 3
     *
     * We need:
     *
     *     prev.next = null
     *
     * Otherwise, the left recursive call can continue traversing
     * into the middle node and the right half.
     *
     *
     * WHY DO WE NEED THE SINGLE-NODE BASE CASE?
     *
     * For a single-node list:
     *
     *     1 -> null
     *
     * The fast and slow pointers cannot advance.
     *
     * Without the single-node base case, the recursive method
     * would repeatedly receive the same list.
     *
     * This results in infinite recursion.
     */
    private TreeNode buildBySplitting(
            ListNode head,
            boolean chooseUpperMiddle
    ) {

        // Base case 1: Empty list.
        if (head == null) {
            return null;
        }

        // Base case 2: Single-node list.
        if (head.next == null) {
            return new TreeNode(head.val);
        }

        // Step 1: Initialize slow and fast pointers.
        ListNode slow = head;

        // Upper middle: fast starts at head.
        //
        // Lower middle: fast starts at head.next.
        ListNode fast = chooseUpperMiddle
                ? head
                : head.next;

        // Previous node of slow.
        //
        // Required to disconnect the left portion.
        ListNode prev = null;

        // Step 2: Find the middle node.
        //
        // slow moves one step.
        // fast moves two steps.
        //
        // When fast reaches the end, slow is at the desired middle.
        //
        // Time: O(k), where k is the current list size.
        while (fast != null && fast.next != null) {

            prev = slow;

            slow = slow.next;

            fast = fast.next.next;
        }

        // Step 3: Save the right half BEFORE modifying pointers.
        //
        // slow is the middle node.
        // slow.next is the first node of the right half.
        ListNode rightHead = slow.next;

        // Step 4: Disconnect the left half.
        //
        // Normally, prev is the node immediately before slow.
        //
        // However, when selecting the lower middle of a 2-node
        // list, slow is equal to head and prev is null.
        //
        // Example:
        //
        // 1 -> 2
        //
        // Lower middle = 1
        //
        // Left half  = empty
        // Root       = 1
        // Right half = 2
        //
        // Therefore, handle prev == null separately.
        if (prev == null) {

            // No nodes belong to the left subtree.
            head = null;

        } else {

            // Terminate the left half.
            prev.next = null;
        }

        // Step 5: Detach the middle node from the right half.
        //
        // We already saved slow.next in rightHead.
        //
        // Now the middle node is independent.
        slow.next = null;

        // Step 6: Create the root.
        TreeNode root = new TreeNode(slow.val);

        // Step 7: Construct the left subtree.
        //
        // head now represents only the left portion.
        root.left = buildBySplitting(
                head,
                chooseUpperMiddle
        );

        // Step 8: Construct the right subtree.
        //
        // rightHead represents the right portion.
        root.right = buildBySplitting(
                rightHead,
                chooseUpperMiddle
        );

        return root;
    }


    // ################################################################
    // SOLUTION 4: FAST/SLOW POINTERS + EXCLUSIVE RANGE
    // ################################################################

    /*
     * APPROACH:
     *
     * Similar to Solution 3.
     *
     * We find the middle using fast and slow pointers.
     *
     * However, we DO NOT physically split or modify the linked list.
     *
     * Instead, we pass boundaries to recursive calls.
     *
     *
     * Each recursive call receives:
     *
     *     start
     *         First node belonging to the current subtree.
     *
     *     endExclusive
     *         First node that DOES NOT belong to the current subtree.
     *
     *
     * We use a half-open range:
     *
     *     [start, endExclusive)
     *
     * The start node is included.
     * The endExclusive node is excluded.
     *
     *
     * EXAMPLE:
     *
     * Original list:
     *
     * 1 -> 2 -> 3 -> 4 -> 5 -> 6 -> 7 -> null
     *
     * Suppose 4 becomes the root.
     *
     * Left subtree:
     *
     *     [1, 4)
     *
     *     Represents:
     *     1 -> 2 -> 3
     *
     * Right subtree:
     *
     *     [5, null)
     *
     *     Represents:
     *     5 -> 6 -> 7
     *
     * No next pointers are modified.
     *
     *
     * TIME COMPLEXITY: O(n log n)
     *
     * Why?
     *
     * Finding the middle of a range containing k nodes takes O(k).
     *
     * We repeat this for the left and right subranges.
     *
     * Recurrence:
     *
     *     T(n) = 2T(n/2) + O(n)
     *
     * At each recursion level, all middle searches combined
     * examine O(n) nodes.
     *
     * The number of levels is O(log n), since each range is
     * divided approximately in half.
     *
     * Therefore:
     *
     *     T(n) = O(n log n).
     *
     *
     * SPACE COMPLEXITY:
     *
     * Recursion depth = O(log n).
     *
     * Each call maintains a constant number of pointers.
     *
     * Auxiliary space = O(log n).
     *
     * Returned BST output space = O(n).
     *
     *
     * ADVANTAGE OVER SOLUTION 3:
     *
     * The original linked list remains unchanged.
     *
     * DISADVANTAGE:
     *
     * Repeated middle-node searching still costs O(n log n).
     *
     * If we need both optimal time and no input modification,
     * Solution 1 is preferable.
     */


    /*
     * VARIANT 4A: UPPER MIDDLE
     */
    public TreeNode sortedListToBSTByRange(ListNode head) {

        return buildByRange(
                head,
                null,
                true
        );
    }


    /*
     * VARIANT 4B: LOWER MIDDLE
     */
    public TreeNode sortedListToBSTByRangeLowerMiddle(
            ListNode head
    ) {

        return buildByRange(
                head,
                null,
                false
        );
    }


    /*
     * Recursive helper for Solution 4.
     *
     * Current range:
     *
     *     [start, endExclusive)
     *
     *
     * IMPORTANT BASE CASE:
     *
     * If start == endExclusive, the range is empty.
     *
     * Example:
     *
     *     start = null
     *     endExclusive = null
     *
     *     Empty range.
     *
     * Or:
     *
     *     start = node3
     *     endExclusive = node3
     *
     *     Empty range.
     *
     *
     * WHY DO WE NOT NEED prev?
     *
     * Because we don't modify the linked list.
     *
     * The endExclusive boundary ensures that each recursive
     * call considers only its own portion of the list.
     */
    private TreeNode buildByRange(
            ListNode start,
            ListNode endExclusive,
            boolean chooseUpperMiddle
    ) {

        // Base case:
        //
        // No nodes exist in the current half-open range.
        if (start == endExclusive) {
            return null;
        }

        // Step 1: Initialize fast and slow pointers.
        ListNode slow = start;

        // Upper middle: fast starts at start.
        //
        // Lower middle: fast starts at start.next.
        ListNode fast = chooseUpperMiddle
                ? start
                : start.next;

        // Step 2: Find the middle within the current range.
        //
        // IMPORTANT:
        //
        // We must not cross endExclusive.
        //
        // fast != endExclusive:
        //     Fast pointer has not reached the exclusive boundary.
        //
        // fast != null:
        //     Additional safety check for the end of the list.
        //
        // fast.next != endExclusive:
        //     The next jump must not cross the exclusive boundary.
        //
        // fast.next != null:
        //     Fast pointer must have another valid node to advance.
        //
        // Time: O(k), where k is the number of nodes in this range.
        while (
                fast != endExclusive
                && fast != null
                && fast.next != endExclusive
                && fast.next != null
        ) {

            slow = slow.next;

            fast = fast.next.next;
        }

        // Step 3: The slow pointer is at the selected middle node.
        //
        // Create the root.
        TreeNode root = new TreeNode(slow.val);

        // Step 4: Construct the left subtree.
        //
        // Left range:
        //
        //     [start, slow)
        //
        // slow is excluded because it belongs to the root.
        //
        // We do not modify any linked-list pointers.
        root.left = buildByRange(
                start,
                slow,
                chooseUpperMiddle
        );

        // Step 5: Construct the right subtree.
        //
        // Right range:
        //
        //     [slow.next, endExclusive)
        //
        // slow itself belongs to the root, so we start at slow.next.
        root.right = buildByRange(
                slow.next,
                endExclusive,
                chooseUpperMiddle
        );

        return root;
    }


    // ################################################################
    // COMPLEXITY SUMMARY
    // ################################################################

    /*
     * Let n = number of linked-list nodes.
     *
     * ---------------------------------------------------------------
     * SOLUTION 1: INORDER + LIST CURSOR
     * ---------------------------------------------------------------
     *
     * Time:
     *
     *     Get list size:       O(n)
     *     Build BST:           O(n)
     *     Total:               O(n)
     *
     * Auxiliary space:
     *
     *     Recursion stack:     O(log n)
     *     Cursor object:       O(1)
     *     Total:               O(log n)
     *
     * Original linked list modified: NO
     *
     *
     * ---------------------------------------------------------------
     * SOLUTION 2: LINKED LIST TO ARRAY
     * ---------------------------------------------------------------
     *
     * Time:
     *
     *     Get list size:       O(n)
     *     Copy to array:       O(n)
     *     Build BST:           O(n)
     *     Total:               O(n)
     *
     * Auxiliary space:
     *
     *     Array:               O(n)
     *     Recursion stack:     O(log n)
     *     Total:               O(n)
     *
     * Original linked list modified: NO
     *
     *
     * ---------------------------------------------------------------
     * SOLUTION 3: FAST/SLOW + PHYSICAL SPLITTING
     * ---------------------------------------------------------------
     *
     * Time:
     *
     *     Recurrence:
     *
     *         T(n) = 2T(n/2) + O(n)
     *
     *     Recursion levels: O(log n)
     *     Work per level:   O(n)
     *
     *     Total: O(n log n)
     *
     * Auxiliary space:
     *
     *     Recursion stack: O(log n)
     *
     * Original linked list modified: YES
     *
     *
     * ---------------------------------------------------------------
     * SOLUTION 4: FAST/SLOW + EXCLUSIVE RANGE
     * ---------------------------------------------------------------
     *
     * Time:
     *
     *     Recurrence:
     *
     *         T(n) = 2T(n/2) + O(n)
     *
     *     Total: O(n log n)
     *
     * Auxiliary space:
     *
     *     Recursion stack: O(log n)
     *
     * Original linked list modified: NO
     *
     *
     * ---------------------------------------------------------------
     * IMPORTANT: OUTPUT SPACE VS AUXILIARY SPACE
     * ---------------------------------------------------------------
     *
     * All four solutions construct n tree nodes.
     *
     * Therefore, the resulting BST always needs O(n) memory.
     *
     * This is OUTPUT SPACE.
     *
     * Auxiliary space measures additional working memory,
     * excluding the returned BST.
     *
     *
     * FINAL COMPARISON:
     *
     * +-------------------------------+------------+-------------+
     * | Approach                      | Time       | Aux Space   |
     * +-------------------------------+------------+-------------+
     * | Inorder + cursor              | O(n)       | O(log n)    |
     * | Linked list to array          | O(n)       | O(n)        |
     * | Fast/slow + physical splitting| O(n log n) | O(log n)    |
     * | Fast/slow + exclusive range   | O(n log n) | O(log n)    |
     * +-------------------------------+------------+-------------+
     *
     *
     * INTERVIEW RECOMMENDATION:
     *
     * Master Solution 1.
     *
     * The important observation is:
     *
     * "We know that inorder traversal produces sorted values.
     *  Since our linked list is already sorted, we can construct
     *  the tree while consuming the linked list in inorder order."
     *
     * This avoids repeatedly finding the middle node and reduces
     * the time complexity from O(n log n) to O(n).
     */
}





















































/*
 * Assumes the platform provides:
 *
 * class ListNode {
 *     int val;
 *     ListNode next;
 * }
 *
 * class TreeNode {
 *     int val;
 *     TreeNode left;
 *     TreeNode right;
 *
 *     TreeNode(int val) {
 *         this.val = val;
 *     }
 * }
 *
 * Problem: Convert a sorted singly linked list into a height-balanced BST.
 *
 * Let n = number of nodes in the linked list.
 *
 * The standard approaches are:
 * 1. Copy the list into an array, then build the BST.
 * 2. Simulate inorder traversal using a moving list pointer.
 * 3. Repeatedly find the middle node using slow/fast pointers and split the list.
 */


/* ================================================================
   SOLUTION 1: CONVERT LINKED LIST TO ARRAY, THEN BUILD BST
   ================================================================

   Idea:
   - A sorted array allows O(1) access to its middle element.
   - Pick the middle element as the root.
   - Recursively build the left and right subtrees.

   Why it works:
   - The middle element divides the sorted values into two balanced halves.
   - Every value on the left is smaller than the root.
   - Every value on the right is greater than or equal to the root.

   Time Complexity:
   - Copy linked list into array: O(n).
   - Construct BST: O(n), because every array element is processed once.
   - Total: O(n).

   Auxiliary Space Complexity:
   - Array: O(n).
   - Recursion stack: O(log n), because the BST is balanced.
   - Total: O(n).

   Advantage:
   - Simple and easy to understand.
   - Does not modify the original linked list.

   Disadvantage:
   - Requires O(n) additional memory for the array.
*/
class SortedListToBSTUsingArray {

    public TreeNode sortedListToBST(ListNode head) {

        // First pass: calculate the list size.
        int size = 0;

        for (ListNode node = head; node != null; node = node.next) {
            size++;
        }

        // Second pass: copy values into an array.
        int[] values = new int[size];
        int index = 0;

        for (ListNode node = head; node != null; node = node.next) {
            values[index++] = node.val;
        }

        // Build a balanced BST from the sorted array.
        return buildBST(values, 0, size - 1);
    }

    private TreeNode buildBST(int[] values, int left, int right) {

        if (left > right) {
            return null;
        }

        // Middle element becomes the root of this subtree.
        int middle = left + (right - left) / 2;

        TreeNode root = new TreeNode(values[middle]);

        // Elements before the middle form the left subtree.
        root.left = buildBST(values, left, middle - 1);

        // Elements after the middle form the right subtree.
        root.right = buildBST(values, middle + 1, right);

        return root;
    }
}


/* ================================================================
   SOLUTION 2: INORDER SIMULATION USING A MOVING LIST POINTER
   ================================================================

   Idea:
   - Do not convert the list into an array.
   - First calculate the number of nodes.
   - Pretend the linked list is an array with indexes [0, n - 1].
   - Recursively build the left subtree first.
   - The current list node is then the root.
   - Move the list pointer to the next node.
   - Finally, build the right subtree.

   The important observation:
   Inorder traversal visits nodes in this order:

       Left Subtree -> Root -> Right Subtree

   A sorted linked list already stores values in exactly this order.

   Time Complexity:
   - Calculate list size: O(n).
   - Build BST: O(n), because the pointer advances exactly once per node.
   - Total: O(n).

   Auxiliary Space Complexity:
   - Recursion stack: O(log n), because the tree is balanced.
   - Cursor object: O(1).
   - Total: O(log n).

   Advantage:
   - O(n) time without copying the list.
   - Does not modify the original linked list.
   - Only O(log n) auxiliary space, excluding the output tree.

   Important:
   - The left subtree must be built before consuming the current list node.
   - The cursor is passed as an object instead of using a class-level field.
   - This avoids shared mutable instance state.
*/
class SortedListToBSTInorderSimulation {

    // Mutable wrapper that allows recursive calls to share the current node.
    private static class ListCursor {
        ListNode current;

        ListCursor(ListNode head) {
            this.current = head;
        }
    }

    public TreeNode sortedListToBST(ListNode head) {

        int size = getSize(head);

        ListCursor cursor = new ListCursor(head);

        return buildBST(cursor, 0, size - 1);
    }

    private int getSize(ListNode node) {

        int size = 0;

        while (node != null) {
            size++;
            node = node.next;
        }

        return size;
    }

    private TreeNode buildBST(ListCursor cursor, int left, int right) {

        if (left > right) {
            return null;
        }

        int middle = left + (right - left) / 2;

        // 1. Build the left subtree first.
        TreeNode leftChild = buildBST(cursor, left, middle - 1);

        // 2. The current list node becomes the root.
        TreeNode root = new TreeNode(cursor.current.val);

        // Consume this list node and advance the cursor.
        cursor.current = cursor.current.next;

        // 3. Build the right subtree using the remaining list nodes.
        TreeNode rightChild = buildBST(cursor, middle + 1, right);

        root.left = leftChild;
        root.right = rightChild;

        return root;
    }
}


/* ================================================================
   SOLUTION 3: SLOW AND FAST POINTERS + LINKED LIST SPLITTING
   ================================================================

   Idea:
   - Find the middle node using slow and fast pointers.
   - The middle node becomes the root.
   - Disconnect the left half from the middle node.
   - Recursively build the left and right subtrees.

   Pointer movement:
   - Slow moves one step.
   - Fast moves two steps.
   - When fast reaches the end, slow is at the middle.

   Important:
   - The left half must be disconnected using previous.next = null.
   - Otherwise, the left recursion would continue traversing into the
     right half and would not terminate correctly.

   Time Complexity:
   - Finding the middle of a list of size n: O(n).
   - The same operation happens recursively on smaller lists.
   - Recurrence:

       T(n) = T(n / 2) + T(n / 2) + O(n)

   - There are O(log n) levels, and each level processes O(n) nodes.
   - Total: O(n log n).

   Auxiliary Space Complexity:
   - Recursion stack: O(log n), because each split creates balanced halves.
   - No additional array or data structure is required.
   - Total: O(log n).

   Advantage:
   - Does not require an additional array.
   - Directly uses the linked list.

   Disadvantages:
   - Slower than inorder simulation.
   - Modifies the original linked list by disconnecting its halves.
*/
class SortedListToBSTBySplitting {

    // Default version: selects the right middle for even-sized lists.
    public TreeNode sortedListToBST(ListNode head) {
        return buildUsingRightMiddle(head);
    }

    public TreeNode sortedListToBSTUsingRightMiddle(ListNode head) {
        return buildUsingRightMiddle(head);
    }

    private TreeNode buildUsingRightMiddle(ListNode head) {

        if (head == null) {
            return null;
        }

        // A single node is already a valid BST.
        if (head.next == null) {
            return new TreeNode(head.val);
        }

        ListNode previous = null;
        ListNode slow = head;
        ListNode fast = head;

        // Slow moves one step; fast moves two steps.
        while (fast != null && fast.next != null) {
            previous = slow;
            slow = slow.next;
            fast = fast.next.next;
        }

        // Slow is the middle node.
        // Previous marks the end of the left half.
        previous.next = null;

        TreeNode root = new TreeNode(slow.val);

        // Build the left half and the remaining right half.
        root.left = buildUsingRightMiddle(head);
        root.right = buildUsingRightMiddle(slow.next);

        return root;
    }


    /*
     * Alternative middle selection:
     *
     * Selects the left middle for even-sized lists.
     *
     * Example:
     *
     *   1 -> 2 -> 3 -> 4
     *
     * Right-middle version chooses 3.
     * Left-middle version chooses 2.
     *
     * Both produce valid height-balanced BSTs.
     */
    public TreeNode sortedListToBSTUsingLeftMiddle(ListNode head) {
        return buildUsingLeftMiddle(head);
    }

    private TreeNode buildUsingLeftMiddle(ListNode head) {

        if (head == null) {
            return null;
        }

        if (head.next == null) {
            return new TreeNode(head.val);
        }

        ListNode previous = null;
        ListNode slow = head;
        ListNode fast = head;

        // Stop before slow advances past the left middle.
        while (fast.next != null && fast.next.next != null) {
            previous = slow;
            slow = slow.next;
            fast = fast.next.next;
        }

        // Save the right half before modifying the left half.
        ListNode rightHead = slow.next;

        ListNode leftHead;

        if (previous == null) {
            // For a two-node list, the left middle is the first node.
            leftHead = null;
        } else {
            // Disconnect the left half from the middle node.
            previous.next = null;
            leftHead = head;
        }

        TreeNode root = new TreeNode(slow.val);

        root.left = buildUsingLeftMiddle(leftHead);
        root.right = buildUsingLeftMiddle(rightHead);

        return root;
    }
}


/* ================================================================
   COMPLEXITY SUMMARY
   ================================================================

   Let n be the number of linked-list nodes.

   Approach                         Time          Auxiliary Space
   ----------------------------------------------------------------
   1. Convert to array              O(n)          O(n)
   2. Inorder simulation            O(n)          O(log n)
   3. Slow/fast + splitting         O(n log n)    O(log n)

   Middle selection in Solution 3:
   - Right middle: fast != null && fast.next != null
   - Left middle:  fast.next != null && fast.next.next != null

   Both middle-selection variants create height-balanced BSTs.

   RECOMMENDATION FOR INTERVIEWS:
   - Use Solution 2 when you want optimal O(n) time without O(n) array
     storage.
   - Use Solution 1 when simplicity and readability are priorities.
   - Use Solution 3 when you specifically want to practice linked-list
     middle detection and splitting.

   Space complexity above excludes the O(n) memory required for the
   output BST itself.
*/










































































public class SortedListToBST {

    // ================================================================
    // SUPPORTING DATA STRUCTURES
    // ================================================================

    /*
     * Singly Linked List Node.
     *
     * Example:
     *
     * 1 -> 2 -> 3 -> 4 -> 5 -> null
     */
    public static class ListNode {

        int val;
        ListNode next;

        ListNode(int val) {
            this.val = val;
        }

        ListNode(int val, ListNode next) {
            this.val = val;
            this.next = next;
        }
    }

    /*
     * Binary Tree Node.
     */
    public static class TreeNode {

        int val;
        TreeNode left;
        TreeNode right;

        TreeNode(int val) {
            this.val = val;
        }
    }

    /*
     * Wrapper around the current linked-list pointer.
     *
     * Why do we need this?
     *
     * Java passes object references by value.
     *
     * If we directly pass a ListNode reference to a recursive method,
     * advancing the reference inside that method does not update the
     * reference held by the caller.
     *
     * By wrapping the reference inside this object, all recursive
     * calls can advance the same cursor.
     *
     * This is useful in Solution 1.
     */
    private static class ListCursor {

        ListNode node;

        ListCursor(ListNode node) {
            this.node = node;
        }
    }


    // ================================================================
    // COMMON HELPER METHODS
    // ================================================================

    /*
     * Returns the number of nodes in the linked list.
     *
     * Time Complexity:  O(n)
     * Space Complexity: O(1)
     */
    private int getSize(ListNode head) {

        int size = 0;

        ListNode current = head;

        while (current != null) {

            size++;

            current = current.next;
        }

        return size;
    }


    /*
     * Returns the middle index of an inclusive range [left, right].
     *
     * chooseUpperMiddle = false:
     *     Select the lower middle.
     *
     * chooseUpperMiddle = true:
     *     Select the upper middle.
     *
     * Example:
     *
     * Index range: 0, 1, 2, 3
     *
     * Lower middle = 1
     * Upper middle = 2
     */
    private int getMiddleIndex(
            int left,
            int right,
            boolean chooseUpperMiddle
    ) {

        if (chooseUpperMiddle) {

            // Upper middle.
            return left + (right - left + 1) / 2;
        }

        // Lower middle.
        return left + (right - left) / 2;
    }


    // ################################################################
    // SOLUTION 1: INORDER TRAVERSAL + LINKED LIST CURSOR
    // ################################################################

    /*
     * APPROACH:
     *
     * Instead of finding the middle node repeatedly, construct the BST
     * by simulating an inorder traversal.
     *
     * Important observation:
     *
     * Inorder traversal of a BST produces values in sorted order.
     *
     * Given a sorted linked list, we can construct a balanced BST
     * while consuming linked-list nodes in their original order.
     *
     * Steps:
     *
     * 1. Calculate the linked list size.
     *
     * 2. Construct a BST using the index range [0, size - 1].
     *
     * 3. Recursively construct the left subtree first.
     *
     * 4. Once the left subtree is constructed, the cursor points to
     *    the next linked-list node.
     *
     * 5. Create the root using the cursor's current value.
     *
     * 6. Advance the cursor.
     *
     * 7. Recursively construct the right subtree.
     *
     *
     * WHY DOES THIS WORK?
     *
     * Consider:
     *
     * Linked List:
     *
     * 1 -> 2 -> 3 -> 4 -> 5 -> 6 -> 7
     *
     * We know we need a balanced tree.
     *
     * So we first calculate the middle index.
     *
     * The recursive structure determines where the root belongs.
     *
     * However, we don't access the middle linked-list node directly.
     *
     * Instead, we recursively build the left subtree.
     *
     * The cursor naturally advances through the linked list.
     *
     * Once the left subtree is completed, the cursor reaches the
     * element that belongs at the root.
     *
     * Then we continue with the right subtree.
     *
     *
     * IMPORTANT:
     *
     * No linked-list modification.
     * No repeated middle-node searching.
     * Every linked-list node is visited exactly once.
     */


    /*
     * VARIANT 1A: LOWER MIDDLE
     *
     * For an even number of nodes, select the lower middle.
     *
     * Example:
     *
     * 1 -> 2 -> 3 -> 4
     *
     * Lower middle = 2
     *
     *                 2
     *                / \
     *               1   3
     *                    \
     *                     4
     */
    public TreeNode sortedListToBSTInOrder(ListNode head) {

        // Step 1: Calculate the number of linked-list nodes.
        int size = getSize(head);

        // Step 2: Create a shared cursor.
        ListCursor cursor = new ListCursor(head);

        // Step 3: Construct the BST over the complete index range.
        //
        // false means choose the lower middle.
        return buildInOrder(
                cursor,
                0,
                size - 1,
                false
        );
    }


    /*
     * VARIANT 1B: UPPER MIDDLE
     *
     * For an even number of nodes, select the upper middle.
     *
     * Example:
     *
     * 1 -> 2 -> 3 -> 4
     *
     * Upper middle = 3
     *
     *                 3
     *                / \
     *               2   4
     *              /
     *             1
     */
    public TreeNode sortedListToBSTInOrderUpperMiddle(ListNode head) {

        int size = getSize(head);

        ListCursor cursor = new ListCursor(head);

        return buildInOrder(
                cursor,
                0,
                size - 1,
                true
        );
    }


    /*
     * Recursive helper for Solution 1.
     *
     * Parameters:
     *
     * cursor:
     *     Shared reference to the current linked-list node.
     *
     * left:
     *     Starting index of the current subtree.
     *
     * right:
     *     Ending index of the current subtree.
     *
     * chooseUpperMiddle:
     *     Determines whether to choose lower or upper middle.
     *
     *
     * IMPORTANT RECURSION ORDER:
     *
     * Left subtree -> Root -> Right subtree
     *
     * This is exactly inorder traversal.
     */
    private TreeNode buildInOrder(
            ListCursor cursor,
            int left,
            int right,
            boolean chooseUpperMiddle
    ) {

        // Base case: No elements are available for this subtree.
        if (left > right) {
            return null;
        }

        // Step 1: Calculate the middle index.
        int mid = getMiddleIndex(
                left,
                right,
                chooseUpperMiddle
        );

        // Step 2: Construct the complete left subtree first.
        //
        // The cursor advances as the left subtree consumes
        // its linked-list elements.
        TreeNode leftChild = buildInOrder(
                cursor,
                left,
                mid - 1,
                chooseUpperMiddle
        );

        // Step 3: The cursor now points to the element
        // that should become the current root.
        //
        // We don't need to search for the middle node.
        TreeNode root = new TreeNode(cursor.node.val);

        // Step 4: Consume the current linked-list node.
        cursor.node = cursor.node.next;

        // Step 5: Construct the right subtree.
        TreeNode rightChild = buildInOrder(
                cursor,
                mid + 1,
                right,
                chooseUpperMiddle
        );

        // Step 6: Connect the children.
        root.left = leftChild;
        root.right = rightChild;

        return root;
    }


    // ################################################################
    // SOLUTION 2: FAST/SLOW POINTERS + PHYSICAL LIST SPLITTING
    // ################################################################

    /*
     * APPROACH:
     *
     * Find the middle node using fast and slow pointers.
     *
     * The middle node becomes the root.
     *
     * Split the original linked list into:
     *
     * 1. Left half.
     * 2. Middle node.
     * 3. Right half.
     *
     * Then recursively construct the left and right subtrees.
     *
     *
     * IMPORTANT:
     *
     * This approach modifies the original linked list.
     *
     * We disconnect the left and right portions so that recursive
     * calls cannot accidentally traverse into another subtree.
     *
     *
     * COMPLEXITY:
     *
     * Every recursive call needs to find the middle of its list.
     *
     * Therefore, the overall time complexity is O(n log n).
     */


    /*
     * VARIANT 2A: UPPER MIDDLE
     *
     * This is equivalent to your second implementation.
     *
     * Initialization:
     *
     * slow = head
     * fast = head
     *
     * For an even number of nodes, this selects the upper middle.
     *
     * Example:
     *
     * 1 -> 2 -> 3 -> 4
     *
     * Middle = 3
     */
    public TreeNode sortedListToBSTBySplitting(ListNode head) {

        return buildBySplitting(head, true);
    }


    /*
     * VARIANT 2B: LOWER MIDDLE
     *
     * Initialization:
     *
     * slow = head
     * fast = head.next
     *
     * For an even number of nodes, this selects the lower middle.
     *
     * Example:
     *
     * 1 -> 2 -> 3 -> 4
     *
     * Middle = 2
     */
    public TreeNode sortedListToBSTBySplittingLowerMiddle(ListNode head) {

        return buildBySplitting(head, false);
    }


    /*
     * Recursive helper for Solution 2.
     *
     * chooseUpperMiddle = true:
     *     fast starts at head.
     *
     * chooseUpperMiddle = false:
     *     fast starts at head.next.
     *
     *
     * WHY DO WE NEED THE SINGLE-NODE BASE CASE?
     *
     * Consider:
     *
     * 1 -> null
     *
     * If we don't handle this case, the slow and fast pointers
     * will not move.
     *
     * We would select 1 as the root and recursively call the
     * same method with the same head.
     *
     * That would result in infinite recursion.
     */
    private TreeNode buildBySplitting(
            ListNode head,
            boolean chooseUpperMiddle
    ) {

        // Base case 1: Empty linked list.
        if (head == null) {
            return null;
        }

        // Base case 2: Single node.
        if (head.next == null) {
            return new TreeNode(head.val);
        }

        // Step 1: Initialize slow and fast pointers.
        ListNode slow = head;

        ListNode fast = chooseUpperMiddle
                ? head
                : head.next;

        // Keep track of the node immediately before slow.
        //
        // We need this node to disconnect the left half.
        ListNode prev = null;

        // Step 2: Find the middle node.
        //
        // slow moves one step.
        // fast moves two steps.
        //
        // When fast reaches the end, slow is at the middle.
        while (fast != null && fast.next != null) {

            prev = slow;

            slow = slow.next;

            fast = fast.next.next;
        }

        // Step 3: Save the right half before modifying anything.
        //
        // slow is the middle node.
        // slow.next is the beginning of the right half.
        ListNode rightHead = slow.next;

        // Step 4: Disconnect the left half.
        //
        // Special case:
        //
        // When selecting the lower middle of a 2-node list,
        // slow is equal to head and prev is null.
        //
        // In this situation, the left half is simply empty.
        //
        // Example:
        //
        // 1 -> 2
        //
        // Lower middle = 1
        //
        // Left half  = empty
        // Root       = 1
        // Right half = 2
        //
        if (prev == null) {

            head = null;

        } else {

            prev.next = null;
        }

        // Step 5: Detach the middle node from the linked list.
        //
        // We already saved the right half in rightHead.
        //
        // This makes the three portions independent.
        slow.next = null;

        // Step 6: Create the root using the middle node.
        TreeNode root = new TreeNode(slow.val);

        // Step 7: Recursively construct the left subtree.
        root.left = buildBySplitting(
                head,
                chooseUpperMiddle
        );

        // Step 8: Recursively construct the right subtree.
        root.right = buildBySplitting(
                rightHead,
                chooseUpperMiddle
        );

        return root;
    }


    // ################################################################
    // SOLUTION 3: FAST/SLOW POINTERS + EXCLUSIVE RANGE
    // ################################################################

    /*
     * APPROACH:
     *
     * This is similar to Solution 2.
     *
     * We still find the middle using fast and slow pointers.
     *
     * However, we DO NOT physically split or modify the linked list.
     *
     * Instead, we maintain a boundary called endExclusive.
     *
     *
     * The recursive method receives:
     *
     * start:
     *     First node belonging to the current subtree.
     *
     * endExclusive:
     *     First node that does NOT belong to the current subtree.
     *
     *
     * This gives us a half-open range:
     *
     * [start, endExclusive)
     *
     *
     * Example:
     *
     * 1 -> 2 -> 3 -> 4 -> 5 -> 6 -> 7
     *
     * Suppose 4 is selected as the root.
     *
     * Left subtree:
     *
     * [1, 4)
     *
     * Which represents:
     *
     * 1 -> 2 -> 3
     *
     * Right subtree:
     *
     * [5, null)
     *
     * Which represents:
     *
     * 5 -> 6 -> 7
     *
     * We don't need to disconnect any linked-list nodes.
     *
     * The recursive boundary ensures that each call only considers
     * its own portion of the linked list.
     */


    /*
     * VARIANT 3A: UPPER MIDDLE
     *
     * For an even number of nodes, select the upper middle.
     */
    public TreeNode sortedListToBSTByRange(ListNode head) {

        return buildByRange(
                head,
                null,
                true
        );
    }


    /*
     * VARIANT 3B: LOWER MIDDLE
     *
     * For an even number of nodes, select the lower middle.
     */
    public TreeNode sortedListToBSTByRangeLowerMiddle(ListNode head) {

        return buildByRange(
                head,
                null,
                false
        );
    }


    /*
     * Recursive helper for Solution 3.
     *
     * The range is:
     *
     * [start, endExclusive)
     *
     * Notice that endExclusive is not included.
     *
     *
     * WHY IS THIS IMPORTANT?
     *
     * When constructing the left subtree, we pass:
     *
     * [start, middle)
     *
     * When constructing the right subtree, we pass:
     *
     * [middle.next, endExclusive)
     *
     * Therefore, we don't need to modify the original list.
     */
    private TreeNode buildByRange(
            ListNode start,
            ListNode endExclusive,
            boolean chooseUpperMiddle
    ) {

        // Base case:
        //
        // If start reaches endExclusive, there are no nodes
        // remaining in this range.
        if (start == endExclusive) {
            return null;
        }

        // Step 1: Initialize slow and fast pointers.
        ListNode slow = start;

        ListNode fast = chooseUpperMiddle
                ? start
                : start.next;

        // Step 2: Find the middle node within the current range.
        //
        // We must stop when fast reaches the exclusive boundary.
        //
        // The null checks additionally protect against attempting
        // to advance beyond the end of a well-formed list.
        while (
                fast != endExclusive
                && fast != null
                && fast.next != endExclusive
                && fast.next != null
        ) {

            slow = slow.next;

            fast = fast.next.next;
        }

        // Step 3: The middle node becomes the root.
        TreeNode root = new TreeNode(slow.val);

        // Step 4: Construct the left subtree.
        //
        // The left subtree begins at start and ends before slow.
        //
        // We do not modify slow.previous or any next pointers.
        root.left = buildByRange(
                start,
                slow,
                chooseUpperMiddle
        );

        // Step 5: Construct the right subtree.
        //
        // The right subtree starts immediately after slow.
        //
        // Its exclusive boundary remains unchanged.
        root.right = buildByRange(
                slow.next,
                endExclusive,
                chooseUpperMiddle
        );

        return root;
    }


    // ################################################################
    // SOLUTION 4: CONVERT LINKED LIST TO ARRAY + RECURSION
    // ################################################################

    /*
     * APPROACH:
     *
     * Linked lists don't support random access.
     *
     * Accessing the middle element requires traversing the list.
     *
     * An array, on the other hand, provides O(1) random access.
     *
     * Therefore:
     *
     * 1. Convert the linked list into an integer array.
     *
     * 2. Use the standard sorted-array-to-BST algorithm.
     *
     * 3. Select the middle array element as the root.
     *
     * 4. Recursively construct left and right subtrees.
     *
     *
     * TIME COMPLEXITY:
     *
     * Linked list to array: O(n)
     *
     * Array to BST:         O(n)
     *
     * Total:                O(n)
     *
     * AUXILIARY SPACE:
     *
     * Array:                O(n)
     * Recursion stack:      O(log n)
     *
     * Total:                O(n)
     *
     * This approach is simple and efficient, but requires an
     * additional array.
     */


    /*
     * VARIANT 4A: LOWER MIDDLE
     */
    public TreeNode sortedListToBSTByArray(ListNode head) {

        // Step 1: Calculate the list size.
        int size = getSize(head);

        // Step 2: Create an array to hold all linked-list values.
        int[] values = new int[size];

        // Step 3: Copy values from linked list to array.
        ListNode current = head;

        for (int i = 0; i < size; i++) {

            values[i] = current.val;

            current = current.next;
        }

        // Step 4: Build the BST using the sorted array.
        //
        // false means lower middle.
        return buildFromArray(
                values,
                0,
                size - 1,
                false
        );
    }


    /*
     * VARIANT 4B: UPPER MIDDLE
     */
    public TreeNode sortedListToBSTByArrayUpperMiddle(ListNode head) {

        int size = getSize(head);

        int[] values = new int[size];

        ListNode current = head;

        for (int i = 0; i < size; i++) {

            values[i] = current.val;

            current = current.next;
        }

        // true means upper middle.
        return buildFromArray(
                values,
                0,
                size - 1,
                true
        );
    }


    /*
     * Recursive helper for Solution 4.
     *
     * This is the standard sorted-array-to-BST algorithm.
     *
     * We can directly access the middle element using:
     *
     * values[mid]
     *
     * This is O(1) because arrays support random access.
     */
    private TreeNode buildFromArray(
            int[] values,
            int left,
            int right,
            boolean chooseUpperMiddle
    ) {

        // Base case: No elements remain.
        if (left > right) {
            return null;
        }

        // Step 1: Find the middle index.
        int mid = getMiddleIndex(
                left,
                right,
                chooseUpperMiddle
        );

        // Step 2: Create the root.
        TreeNode root = new TreeNode(values[mid]);

        // Step 3: Construct the left subtree.
        root.left = buildFromArray(
                values,
                left,
                mid - 1,
                chooseUpperMiddle
        );

        // Step 4: Construct the right subtree.
        root.right = buildFromArray(
                values,
                mid + 1,
                right,
                chooseUpperMiddle
        );

        return root;
    }
}

