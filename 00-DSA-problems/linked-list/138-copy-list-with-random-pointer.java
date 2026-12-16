import java.util.HashMap;
import java.util.Map;

/*
 * A linked list of length n is given such that each node contains an additional
 * random pointer, which could point to any node in the list, or null.
 * 
 * Construct a deep copy of the list. The deep copy should consist of exactly n
 * brand new nodes, where each new node has its value set to the value of its
 * corresponding original node. Both the next and random pointer of the new
 * nodes should point to new nodes in the copied list such that the pointers in
 * the original list and copied list represent the same list state. None of the
 * pointers in the new list should point to nodes in the original list.
 * 
 * For example, if there are two nodes X and Y in the original list, where
 * X.random --> Y, then for the corresponding two nodes x and y in the copied
 * list, x.random --> y.
 * 
 * Return the head of the copied linked list.
 * 
 * The linked list is represented in the input/output as a list of n nodes. Each
 * node is represented as a pair of [val, random_index] where:
 * 
 * val: an integer representing Node.val
 * random_index: the index of the node (range from 0 to n-1) that the random
 * pointer points to, or null if it does not point to any node.
 * Your code will only be given the head of the original linked list.
 * 
 * Example 1:
 * Input: head = [[7,null],[13,0],[11,4],[10,2],[1,0]]
 * Output: [[7,null],[13,0],[11,4],[10,2],[1,0]]
 * 
 * Example 2:
 * Input: head = [[1,1],[2,1]]
 * Output: [[1,1],[2,1]]
 * 
 * Example 3:
 * Input: head = [[3,null],[3,0],[3,null]]
 * Output: [[3,null],[3,0],[3,null]]
 */

// Definition for a Node with random pointer
class Node {
    int val;
    Node next;
    Node random;

    public Node(int val) {
        this.val = val;
        this.next = null;
        this.random = null;
    }
}

class CopyRandomListSolution {

    // Solution 1: HashMap approach (Most intuitive)
    // Time Complexity: O(n), Space Complexity: O(n)
    public Node copyRandomList(Node head) {
        if (head == null)
            return null;

        Map<Node, Node> nodeMap = new HashMap<>();

        // First pass: Create all new nodes and store mapping
        Node current = head;
        while (current != null) {
            nodeMap.put(current, new Node(current.val));
            current = current.next;
        }

        // Second pass: Set next and random pointers
        current = head;
        while (current != null) {
            Node newNode = nodeMap.get(current);
            newNode.next = nodeMap.get(current.next);
            newNode.random = nodeMap.get(current.random);
            current = current.next;
        }

        return nodeMap.get(head);
    }

    // Solution 2: Interweaving approach (Most elegant - O(1) space)
    // Time Complexity: O(n), Space Complexity: O(1)
    public Node copyRandomListInterweave(Node head) {
        if (head == null)
            return null;

        // Step 1: Create new nodes and interweave them
        Node current = head;
        while (current != null) {
            Node newNode = new Node(current.val);
            newNode.next = current.next;
            current.next = newNode;
            current = newNode.next;
        }

        // Step 2: Set random pointers for new nodes
        current = head;
        while (current != null) {
            if (current.random != null) {
                current.next.random = current.random.next;
            }
            current = current.next.next;
        }

        // Step 3: Separate the two lists
        Node dummy = new Node(0);
        Node newCurrent = dummy;
        current = head;

        while (current != null) {
            newCurrent.next = current.next;
            current.next = current.next.next;

            current = current.next;
            newCurrent = newCurrent.next;
        }

        return dummy.next;
    }

    // Solution 3: Recursive approach with memoization
    // Time Complexity: O(n), Space Complexity: O(n)
    private Map<Node, Node> visited = new HashMap<>();

    public Node copyRandomListRecursive(Node head) {
        if (head == null)
            return null;

        // If we have already processed the current node, return the cloned version
        if (visited.containsKey(head)) {
            return visited.get(head);
        }

        // Create a new node with the same value
        Node node = new Node(head.val);

        // Save this value in the hash map. This is needed since there might be
        // loops during traversal due to randomness of random pointers and this would
        // help us avoid them.
        visited.put(head, node);

        // Recursively copy the remaining linked list starting once from the next
        // pointer
        // and then from the random pointer.
        node.next = copyRandomListRecursive(head.next);
        node.random = copyRandomListRecursive(head.random);

        return node;
    }

    // Solution 4: Two-pass approach with cleaner separation
    public Node copyRandomListTwoPass(Node head) {
        if (head == null)
            return null;

        Map<Node, Node> oldToNew = new HashMap<>();

        // First pass: create nodes and build next pointers
        Node current = head;
        Node newHead = null;
        Node newCurrent = null;

        while (current != null) {
            Node newNode = new Node(current.val);
            oldToNew.put(current, newNode);

            if (newHead == null) {
                newHead = newNode;
                newCurrent = newNode;
            } else {
                newCurrent.next = newNode;
                newCurrent = newNode;
            }

            current = current.next;
        }

        // Second pass: set random pointers
        current = head;
        newCurrent = newHead;

        while (current != null) {
            if (current.random != null) {
                newCurrent.random = oldToNew.get(current.random);
            }
            current = current.next;
            newCurrent = newCurrent.next;
        }

        return newHead;
    }
}

// Test class for demonstration and validation
class CopyRandomListTest {

    // Helper method to create a test list
    public static Node createTestList() {
        // Create nodes: [[7,null],[13,0],[11,4],[10,2],[1,0]]
        Node node1 = new Node(7);
        Node node2 = new Node(13);
        Node node3 = new Node(11);
        Node node4 = new Node(10);
        Node node5 = new Node(1);

        // Set next pointers
        node1.next = node2;
        node2.next = node3;
        node3.next = node4;
        node4.next = node5;

        // Set random pointers
        node1.random = null; // index null
        node2.random = node1; // index 0
        node3.random = node5; // index 4
        node4.random = node3; // index 2
        node5.random = node1; // index 0

        return node1;
    }

    // Helper method to create simple test list
    public static Node createSimpleTestList() {
        // Create nodes: [[1,1],[2,1]]
        Node node1 = new Node(1);
        Node node2 = new Node(2);

        node1.next = node2;
        node1.random = node2; // index 1
        node2.random = node2; // index 1 (self-reference)

        return node1;
    }

    // Helper method to print list structure
    public static void printList(Node head, String title) {
        System.out.println(title);
        Node current = head;
        int index = 0;
        Map<Node, Integer> nodeToIndex = new HashMap<>();

        // First pass: assign indices
        while (current != null) {
            nodeToIndex.put(current, index++);
            current = current.next;
        }

        // Second pass: print with random indices
        current = head;
        System.out.print("[");
        boolean first = true;
        while (current != null) {
            if (!first)
                System.out.print(",");

            Integer randomIndex = current.random != null ? nodeToIndex.get(current.random) : null;
            System.out.print("[" + current.val + "," + randomIndex + "]");

            current = current.next;
            first = false;
        }
        System.out.println("]");
    }

    // Validate that the copy is a deep copy
    public static boolean validateDeepCopy(Node original, Node copy) {
        if (original == null && copy == null)
            return true;
        if (original == null || copy == null)
            return false;

        Map<Node, Node> originalToCopy = new HashMap<>();
        Node origCurrent = original;
        Node copyCurrent = copy;

        // Build mapping and check values
        while (origCurrent != null && copyCurrent != null) {
            if (origCurrent.val != copyCurrent.val)
                return false;
            if (origCurrent == copyCurrent)
                return false; // Should be different objects

            originalToCopy.put(origCurrent, copyCurrent);
            origCurrent = origCurrent.next;
            copyCurrent = copyCurrent.next;
        }

        if (origCurrent != null || copyCurrent != null)
            return false;

        // Check random pointers
        origCurrent = original;
        copyCurrent = copy;

        while (origCurrent != null) {
            if (origCurrent.random == null) {
                if (copyCurrent.random != null)
                    return false;
            } else {
                if (copyCurrent.random != originalToCopy.get(origCurrent.random)) {
                    return false;
                }
            }
            origCurrent = origCurrent.next;
            copyCurrent = copyCurrent.next;
        }

        return true;
    }

    public static void main(String[] args) {
        CopyRandomListSolution solution = new CopyRandomListSolution();

        // Test Case 1: Complex list [[7,null],[13,0],[11,4],[10,2],[1,0]]
        System.out.println("=== Test Case 1 ===");
        Node original1 = createTestList();
        printList(original1, "Original:");

        Node copy1 = solution.copyRandomList(original1);
        printList(copy1, "HashMap Copy:");
        System.out.println("Is valid deep copy: " + validateDeepCopy(original1, copy1));

        Node copy1_interweave = solution.copyRandomListInterweave(createTestList());
        printList(copy1_interweave, "Interweave Copy:");
        System.out.println("Is valid deep copy: " + validateDeepCopy(createTestList(), copy1_interweave));

        // Test Case 2: Simple list [[1,1],[2,1]]
        System.out.println("\n=== Test Case 2 ===");
        Node original2 = createSimpleTestList();
        printList(original2, "Original:");

        Node copy2 = solution.copyRandomList(original2);
        printList(copy2, "Copy:");
        System.out.println("Is valid deep copy: " + validateDeepCopy(original2, copy2));

        // Test Case 3: Empty list
        System.out.println("\n=== Test Case 3 ===");
        Node copy3 = solution.copyRandomList(null);
        System.out.println("Empty list copy: " + (copy3 == null ? "null" : "not null"));

        // Test Case 4: Single node
        System.out.println("\n=== Test Case 4 ===");
        Node single = new Node(42);
        single.random = single; // Self-reference
        printList(single, "Single node original:");

        Node copySingle = solution.copyRandomList(single);
        printList(copySingle, "Single node copy:");
        System.out.println("Is valid deep copy: " + validateDeepCopy(single, copySingle));
        System.out.println("Self-reference preserved: " + (copySingle.random == copySingle));
    }

}











































import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/*
 * =================================================================================================
 * 138. COPY LIST WITH RANDOM POINTER — COMPLETE STUDY NOTE & MULTI-APPROACH JAVA IMPLEMENTATION
 * =================================================================================================
 *
 * -------------------------------------------------------------------------------------------------
 * 0. PROBLEM STATEMENT
 * -------------------------------------------------------------------------------------------------
 * Given the `head` of a singly linked list of length `n` where each node has:
 *   - `int val`
 *   - `Node next`   (points to the next node in the list, or `null`)
 *   - `Node random` (points to ANY node in the list, or `null`)
 *
 * Construct and return a DEEP COPY of the list:
 *   - Exactly `n` brand-new `Node` instances.
 *   - For every original node `X` and its copy `x`:
 *       - `x.val == X.val`
 *       - If `X.next == Y`, then `x.next == y` (the copy of `Y`)
 *       - If `X.random == Z`, then `x.random == z` (the copy of `Z`)
 *   - No pointer in the copied list may reference any node from the original list.
 *   - The original list must be restored to its exact initial state before returning.
 *
 * Constraints:
 *   - 0 <= n <= 1000
 *   - -10^4 <= Node.val <= 10^4
 *   - Node.random is `null` or points to some node in the linked list.
 *
 * -------------------------------------------------------------------------------------------------
 * 1. CLARIFYING QUESTIONS (Ask before coding in an interview)
 * -------------------------------------------------------------------------------------------------
 * 1. Can `head` be `null` (empty list, `n = 0`)?
 *    -> Why it matters: Must return `null` cleanly without null-pointer dereferences on `head.next`.
 * 2. Can `Node.val` contain duplicate values across different nodes (as in Example 3: `[3, 3, 3]`)?
 *    -> Why it matters: Proves we CANNOT map `val -> Node` in a HashMap; we must key by object
 *       identity (`Node` reference), not `node.val`.
 * 3. Can a node's `random` pointer point to itself (`X.random == X`) or backward to an earlier node?
 *    -> Why it matters: Backward or self-pointing `random` links mean a single left-to-right pass
 *       cannot immediately link `copy.random` unless target copies are either pre-created or
 *       created lazily via memoization/recursion.
 * 4. Is temporary in-place mutation of the original list's `next` pointers allowed during the
 *    algorithm, provided we restore the original list completely before returning?
 *    -> Why it matters: If mutation is allowed (single-threaded), we can achieve O(1) auxiliary
 *       space by interleaving copies; if the input is strictly read-only / shared across threads,
 *       we MUST use the O(N) HashMap approach.
 * 5. Can `random` point outside the list (e.g., to a detached node)?
 *    -> Why it matters: Constraints guarantee `random` points inside the list or `null`; if external
 *       nodes were possible, our graph/map traversal would copy nodes outside the `next` spine.
 *
 * -------------------------------------------------------------------------------------------------
 * 2. THE REASONING JOURNEY (From Brute Force to O(N) Time & O(1) Auxiliary Space)
 * -------------------------------------------------------------------------------------------------
 * Binding Constraint:
 * Unlike a standard singly linked list where cloning left-to-right works because `next` always
 * points forward, `random` can jump forward to a node we haven't cloned yet OR backward to a node
 * we already cloned. If we blindly create `new Node(curr.random.val)` on the fly, we will create
 * duplicate copies of the same target node instead of sharing one canonical copy!
 *
 * --- Approach A: Brute Force (Index-Based Distance / Linear Search per Random Pointer) ---
 *   - Idea:
 *       Pass 1: Clone the `next` spine normally, producing `copyHead`.
 *       Pass 2: For each pair `(origNode, copyNode)` walking in lockstep:
 *         - If `origNode.random == null`, set `copyNode.random = null`.
 *         - Otherwise, count `steps` from `head` to `origNode.random` (`0 <= steps < n`), then
 *           walk `steps` forward from `copyHead` to locate the exact matching `copyTarget`, and
 *           set `copyNode.random = copyTarget`.
 *   - Why it works: Node positions (`0 .. n-1`) uniquely identify every node even when `val` has
 *     duplicates, so walking the exact same step offset from `copyHead` lands on the true clone.
 *   - Why it's too slow: For each of the `n` nodes, finding `origNode.random`'s index and walking
 *     that same offset in the copied list scans up to `O(n)` nodes.
 *   - Repeated work: Re-walking from `head` and `copyHead` from index `0` for every single node's
 *     `random` pointer instead of remembering the `original -> copy` correspondence.
 *   - Time Complexity : O(N^2) — because Pass 1 takes O(N), and Pass 2 performs up to N steps
 *                       of pointer chasing for each of the N nodes.
 *   - Space Complexity: O(1) auxiliary — because no auxiliary maps or arrays are allocated beyond
 *                       a few loop pointers (excluding the O(N) output list required by the problem).
 *
 * --- Approach B: Two-Pass HashMap (`originalNode -> copiedNode`) ---
 *   - Idea: Eliminate the repeated O(N) offset search by storing a direct `Map<Node, Node>`
 *     mapping every original node reference to its cloned node reference:
 *       Pass 1: Walk `curr` from `head` to `null`; put `map.put(curr, new Node(curr.val))`.
 *       Pass 2: Walk `curr` from `head` to `null`; wire both pointers using O(1) map lookups:
 *               `map.get(curr).next   = map.get(curr.next)`   (note: `map.get(null)` returns `null`!)
 *               `map.get(curr).random = map.get(curr.random)`
 *   - Why it works: Because every node's clone already exists in `map` before Pass 2 begins,
 *     forward, backward, self-loop, and `null` random pointers all resolve immediately in O(1)
 *     to the single canonical clone.
 *   - Why it can still be improved: `HashMap` uses `O(N)` auxiliary heap memory (plus hash bucket
 *     array and `Map.Entry` wrapper object overhead).
 *   - What property removes the O(N) HashMap bottleneck:
 *     Notice what the HashMap is really doing: given an original node `X`, we want O(1) access to
 *     its clone `X'`. Where can we temporarily store the pointer to `X'` without a HashMap?
 *     Right inside `X.next`! By interleaving `X -> X' -> Y -> Y'`, every original node `X` sits
 *     immediately before its clone `X' = X.next`!
 *   - Time Complexity : O(N) — because two linear passes over `N` nodes each perform O(1)
 *                       HashMap `put`/`get` operations.
 *   - Space Complexity: O(N) auxiliary — because the `HashMap` stores `N` `(original, copy)` entries.
 *
 * --- Approach C: Recursive DFS + Memoization (Graph Cloning View) ---
 *   - Idea: View the linked list as a directed graph where each node has up to 2 outgoing edges
 *     (`next` and `random`). Recursively clone `head`, memoizing `visited.put(node, clone)` BEFORE
 *     recursing on `node.next` and `node.random` so cycles (e.g., `X.random == X` or mutual
 *     random loops) terminate immediately.
 *   - Trade-off vs. Approach B: Same O(N) time and O(N) space, but uses `O(N)` recursion call
 *     stack depth (risking `StackOverflowError` if `N` were 10^5 instead of 1000). Great conceptually
 *     because it is identical to LeetCode 133 (Clone Graph).
 *   - Time Complexity : O(N) — because each node is cloned once and each `next`/`random` edge is
 *                       traversed once.
 *   - Space Complexity: O(N) auxiliary — because of both the `O(N)` memoization map and the `O(N)`
 *                       recursion call stack along the `next` chain.
 *
 * --- Approach D: In-Place Node Interleaving / Weaving (Optimal O(N) Time, O(1) Auxiliary Space) ---
 *   - Idea: Replace the `HashMap<Node, Node>` with structural adjacency in 3 clean linear passes:
 *       Pass 1 (Interleave clones): Insert each clone `X'` immediately after its original `X`:
 *         `A -> A' -> B -> B' -> C -> C' -> null`
 *       Pass 2 (Wire random pointers): For each original node `X`:
 *         If `X.random != null`, its clone `X'` is `X.next`, and the clone of `X.random` is
 *         `X.random.next`! So: `X.next.random = X.random.next`.
 *       Pass 3 (Unweave / Split lists): Restore original `X.next` pointers and extract the
 *         cloned `X'.next` list cleanly.
 *   - Why it works: `X.next` acts as an implicit O(1) `map.get(X)` lookup during Pass 2, and
 *     Pass 3 completely restores the original list so the caller sees zero side effects.
 *   - Time Complexity : O(N) — because three sequential linear passes each visit `N` nodes and do
 *                       O(1) pointer reassignments per node.
 *   - Space Complexity: O(1) auxiliary — because no map, set, or recursion stack is used; only a
 *                       constant number of local `Node` pointers are allocated.
 *
 * --- Which approach to write in a 45-minute interview? ---
 *   - Lead with Approach B (Two-Pass HashMap) if the interviewer cares about thread-safety /
 *     immutability or wants clean, low-bug-risk code in 3 minutes.
 *   - Then proactively present and write Approach D (Interleaving) to hit the optimal `O(1)`
 *     auxiliary space follow-up—mentioning that you restore the original list in Pass 3.
 *
 * -------------------------------------------------------------------------------------------------
 * 3. EDGE CASES
 * -------------------------------------------------------------------------------------------------
 * - `head == null` (`n = 0`): Must return `null` immediately without throwing NPE.
 * - Single node (`n = 1`) with `random == null`: `[7, null]` -> new node `[7, null]`, `orig != copy`.
 * - Single node (`n = 1`) with self-loop `random == head`: `[7, 0]` -> `copy.random == copy`
 *   (and strictly NOT `copy.random == head`!).
 * - All duplicate values (`[3, null] -> [3, 0] -> [3, null]`): Confirms keying by node identity,
 *   not by `node.val`.
 * - `random` pointing to the very last node (`index n - 1`): Verifies Pass 3 unweaving doesn't
 *   break `curr.next.next` at the tail boundary.
 * - Mutual random cycle (`A.random = B` and `B.random = A`): Handled cleanly by both HashMap and
 *   Interleaving without infinite loops.
 *
 * -------------------------------------------------------------------------------------------------
 * 4. KEY INSIGHT, ASCII DIAGRAM, DRY RUN, PITFALLS & PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------------------
 * Key Insight (Question to ask yourself):
 *   "Why is cloning a list with `random` pointers harder than cloning a normal linked list, and
 *    what single invariant solves it?"
 *   -> Every original node `X` must have a 1-to-1 bijection `f(X) = X'` created BEFORE we resolve
 *      `random` edges, so `X'.random` can always look up `f(X.random)` in O(1). Approach B stores
 *      `f(X)` in a `HashMap`; Approach D stores `f(X)` physically at `X.next`!
 *
 * ASCII Diagram of Approach D (3-Pass Interleaving on `A(7) -> B(13) -> C(11)`, `B.random = A`):
 *
 *   Initial:
 *     [7] --------> [13] -------> [11] -> null
 *      ^             |
 *      +---random----+
 *
 *   After Pass 1 (Interleave clones `7'`, `13'`, `11'` right after their originals):
 *     [7] -> [7'] -> [13] -> [13'] -> [11] -> [11'] -> null
 *      ^              |
 *      +----random----+
 *
 *   After Pass 2 (Set `curr.next.random = curr.random.next`):
 *     For `curr = [13]`: `curr.next` is `[13']`, `curr.random` is `[7]`, so `curr.random.next` is `[7']`!
 *     [7] -> [7'] -> [13] -> [13'] -> [11] -> [11'] -> null
 *             ^               |
 *             +----random-----+
 *
 *   After Pass 3 (Unweave `curr.next` and `copy.next`):
 *     Original: [7]  -------> [13]  -------> [11]  -> null
 *     Copy:     [7'] -------> [13'] -------> [11'] -> null  (with `13'.random -> 7'`)
 *
 * Dry Run of Approach D on `[[7, null], [13, 0], [11, 4], [10, 2], [1, 0]]`:
 *   - Pass 1 creates: `7 -> 7' -> 13 -> 13' -> 11 -> 11' -> 10 -> 10' -> 1 -> 1' -> null`
 *   - Pass 2 walks `curr` by `curr = curr.next.next`:
 *       1. `curr = 7` : `7.random == null` -> skip (`7'.random` stays `null`)
 *       2. `curr = 13`: `13.random == 7`   -> `13'.random = 7.next` (`7'`)
 *       3. `curr = 11`: `11.random == 1`   -> `11'.random = 1.next` (`1'`)
 *       4. `curr = 10`: `10.random == 11`  -> `10'.random = 11.next` (`11'`)
 *       5. `curr = 1` : `1.random == 7`    -> `1'.random = 7.next` (`7'`)
 *   - Pass 3 unweaves using `copyHead = head.next` (`7'`):
 *       1. `curr = 7`,  `copy = 7'` : `7.next = 13`,   `7'.next = 13'`
 *       2. `curr = 13`, `copy = 13'`: `13.next = 11`,  `13'.next = 11'`
 *       3. `curr = 11`, `copy = 11'`: `11.next = 10`,  `11'.next = 10'`
 *       4. `curr = 10`, `copy = 10'`: `10.next = 1`,   `10'.next = 1'`
 *       5. `curr = 1`,  `copy = 1'` : `1.next = null`, `1'.next = null`
 *     Returns `7'`.
 *
 * Pitfalls:
 *   1. Keying a HashMap by `node.val` instead of `node` reference: Fails immediately when two nodes
 *      share the same value (e.g., `[3, null], [3, 0], [3, null]`).
 *   2. Combining Pass 2 and Pass 3 into a single loop:
 *      FATAL BUG! If you unweave `curr.next` as you go, a later node whose `random` points backward
 *      to an earlier node `Y` will read the ALREADY-RESTORED `Y.next` (an original node!) instead
 *      of `Y'` (the cloned node), silently violating the deep-copy invariant!
 *   3. Forgetting to restore the original list's `next` pointers at the end of Pass 3:
 *      LeetCode's judge explicitly verifies that the input list was not mutated!
 *
 * Pattern Recognition:
 *   - "Deep copy a pointer-rich / cyclic graph structure" -> Two-step `Map<OldRef, NewRef>`
 *     (create all shells first, wire edges second).
 *   - "Eliminate O(N) auxiliary map in a singly linked list" -> Interleave cloned nodes (`X -> X'`)
 *     so `X.next` serves as a zero-memory lookup table.
 *   - Transfers to: Clone Graph (LC 133), Clone Binary Tree With Random Pointer (LC 1485),
 *     Clone N-ary Tree (LC 1490).
 *
 * Interview Script:
 *   "The core challenge is that `random` pointers can jump forward or backward, so we can't clone
 *    in a single naive pass without duplicating target nodes. First, we can solve this cleanly in
 *    O(N) time and O(N) space using a HashMap from original node to cloned node: one pass to
 *    instantiate all clones, a second pass to wire `next` and `random`. To optimize space to
 *    O(1) auxiliary memory, we can replace the HashMap by interleaving each clone `X'` right
 *    after its original `X` (`X -> X' -> Y -> Y'`). Then `X.next.random = X.random.next` wires
 *    every random pointer in O(1), and a final pass separates the two lists cleanly. That gives
 *    us O(N) time and O(1) auxiliary space."
 *
 * -------------------------------------------------------------------------------------------------
 * 5. FOLLOW-UPS
 * -------------------------------------------------------------------------------------------------
 * Q1: What if the original linked list is immutable (`final` `next` fields) or read concurrently
 *     by multiple threads?
 * A1: Interleaving (Approach D) cannot be used because temporarily mutating `X.next` causes data
 *     races for concurrent readers. Use Approach B (`HashMap<Node, Node>`), which treats the
 *     input list as strictly read-only.
 *
 * Q2: How does this change if we are cloning a Binary Tree with a Random Pointer (LeetCode 1485)
 *     instead of a linked list?
 * A2: A tree node doesn't have a spare linear `next` spine to weave clones into without corrupting
 *     tree structure, so the `HashMap<Node, NodeCopy>` approach (DFS or BFS) is the standard
 *     optimal solution in O(N) time and O(N) space.
 *
 * Q3: What if `Node` implements a custom `equals`/`hashCode` based on `val` rather than object
 *     identity?
 * A3: Two distinct nodes with the same `val` would collide in a standard `HashMap`! Using
 *     `IdentityHashMap<Node, Node>` (which compares keys strictly with `==` and `System.identityHashCode`)
 *     guarantees every physical node instance maps to its own distinct clone.
 * =================================================================================================
 */
public class CopyListWithRandomPointer {

    // Definition for a Node matching LeetCode 138.
    static class Node {
        int val;
        Node next;
        Node random;

        public Node(int val) {
            this.val = val;
            this.next = null;
            this.random = null;
        }
    }

    // =============================================================================================
    // APPROACH 1 (OPTIMAL SPACE): In-Place Node Interleaving — O(N) Time, O(1) Auxiliary Space
    // =============================================================================================
    public static Node copyRandomListInterleaving(Node head) {
        if (head == null) {
            return null; // Edge case: empty input list
        }

        // -----------------------------------------------------------------------------------------
        // PASS 1: Interleave each cloned node immediately after its original node.
        // Example: [7] -> [13] -> null  becomes  [7] -> [7'] -> [13] -> [13'] -> null
        // Why: `curr.next` now acts as an O(1) lookup table mapping every original node to its copy.
        // -----------------------------------------------------------------------------------------
        Node curr = head;
        while (curr != null) {
            Node copy = new Node(curr.val);
            copy.next = curr.next; // Point clone forward to the next original node
            curr.next = copy;      // Splice clone immediately after current original node
            curr = copy.next;      // Advance to the next original node (skipping the clone we just added)
        }

        // -----------------------------------------------------------------------------------------
        // PASS 2: Assign `random` pointers for all cloned nodes.
        // Why: For every original node `curr`, its clone is `curr.next`, and the clone of
        //      `curr.random` is `curr.random.next` (because Pass 1 placed every clone right after
        //      its original!).
        // -----------------------------------------------------------------------------------------
        curr = head;
        while (curr != null) {
            if (curr.random != null) {
                curr.next.random = curr.random.next;
            }
            curr = curr.next.next; // Jump two steps to visit the next original node
        }

        // -----------------------------------------------------------------------------------------
        // PASS 3: Unweave (separate) the interleaved list back into Original and Copy lists.
        // Why: LeetCode requires the original list to remain unmodified AND the copied list to
        //      contain zero references to original nodes.
        // Note: Must be a separate pass AFTER Pass 2 finishes—unweaving earlier would break
        //       `curr.random.next` lookups for backward-pointing `random` pointers!
        // -----------------------------------------------------------------------------------------
        Node copyHead = head.next; // Head of the new deep-copied list
        curr = head;
        while (curr != null) {
            Node copy = curr.next;       // Grab the clone paired with `curr`
            curr.next = copy.next;       // Restore original node's `next` pointer
            if (copy.next != null) {
                copy.next = copy.next.next; // Advance clone's `next` pointer to the next clone
            }
            curr = curr.next;            // Move to the next restored original node
        }

        return copyHead;
    }

    // =============================================================================================
    // APPROACH 2 (READ-ONLY INPUT / CLEANEST): Two-Pass IdentityHashMap — O(N) Time, O(N) Space
    // =============================================================================================
    // Why `IdentityHashMap` (or `HashMap` when `equals`/`hashCode` aren't overridden):
    //   Keying by exact object identity (`==`) guarantees two nodes with identical `val` never
    //   collide. Also leaves the input list 100% untouched (safe for concurrent/immutable inputs).
    public static Node copyRandomListHashMap(Node head) {
        if (head == null) {
            return null;
        }

        // Example state for [7 -> 13]:
        // oldToNew = { Node(7) -> CopyNode(7), Node(13) -> CopyNode(13) }
        Map<Node, Node> oldToNew = new IdentityHashMap<>();

        // Pass 1: Create a shell clone for every original node so all targets exist beforehand.
        for (Node curr = head; curr != null; curr = curr.next) {
            oldToNew.put(curr, new Node(curr.val));
        }

        // Pass 2: Wire `next` and `random` on each clone via O(1) map lookups.
        // Note: `oldToNew.get(null)` safely returns `null`, so no extra null checks are needed!
        for (Node curr = head; curr != null; curr = curr.next) {
            Node copy = oldToNew.get(curr);
            copy.next = oldToNew.get(curr.next);
            copy.random = oldToNew.get(curr.random);
        }

        return oldToNew.get(head);
    }

    // =============================================================================================
    // APPROACH 3 (GRAPH DFS + MEMOIZATION): Recursive Clone — O(N) Time, O(N) Space + Call Stack
    // =============================================================================================
    // Treats the list as a directed graph with `next` and `random` edges.
    // Putting `visited.put(node, copy)` BEFORE recursing handles self-loops and random cycles.
    public static Node copyRandomListRecursive(Node head) {
        return cloneDfs(head, new IdentityHashMap<>());
    }

    private static Node cloneDfs(Node node, Map<Node, Node> visited) {
        if (node == null) {
            return null;
        }
        // If already cloned (e.g., reached earlier via a forward `random` pointer or cycle), reuse it
        Node existingCopy = visited.get(node);
        if (existingCopy != null) {
            return existingCopy;
        }

        Node copy = new Node(node.val);
        visited.put(node, copy); // Register BEFORE recursing to break cycles (e.g., node.random == node)
        copy.next = cloneDfs(node.next, visited);
        copy.random = cloneDfs(node.random, visited);
        return copy;
    }

    // =============================================================================================
    // 6. VERIFICATION HARNESS (Cross-checks all 3 implementations + deep-copy invariants)
    // =============================================================================================
    public static void main(String[] args) {
        // Test 1: LeetCode Example 1 -> [[7,null],[13,0],[11,4],[10,2],[1,0]]
        Integer[][] ex1 = {{7, null}, {13, 0}, {11, 4}, {10, 2}, {1, 0}};
        verifyAllApproaches("Example 1", ex1);

        // Test 2: LeetCode Example 2 (Mutual cycle) -> [[1,1],[2,1]]
        Integer[][] ex2 = {{1, 1}, {2, 1}};
        verifyAllApproaches("Example 2 (Cycle)", ex2);

        // Test 3: LeetCode Example 3 (All duplicate values) -> [[3,null],[3,0],[3,null]]
        Integer[][] ex3 = {{3, null}, {3, 0}, {3, null}};
        verifyAllApproaches("Example 3 (Duplicate vals)", ex3);

        // Test 4: Edge case — Empty list (`head == null`)
        verifyAllApproaches("Empty list", new Integer[0][0]);

        // Test 5: Edge case — Single node with self-loop random pointer -> [[42, 0]]
        Integer[][] selfLoop = {{42, 0}};
        verifyAllApproaches("Single node self-loop", selfLoop);

        System.out.println("All deep-copy invariants passed across Interleaving, HashMap, and Recursive!");
    }

    private static void verifyAllApproaches(String testName, Integer[][] spec) {
        Node orig1 = buildList(spec);
        Node copy1 = copyRandomListInterleaving(orig1);
        assertDeepCopyValid(testName + " [Interleaving]", orig1, copy1, spec);

        Node orig2 = buildList(spec);
        Node copy2 = copyRandomListHashMap(orig2);
        assertDeepCopyValid(testName + " [HashMap]", orig2, copy2, spec);

        Node orig3 = buildList(spec);
        Node copy3 = copyRandomListRecursive(orig3);
        assertDeepCopyValid(testName + " [Recursive]", orig3, copy3, spec);
    }

    private static Node buildList(Integer[][] spec) {
        if (spec.length == 0) return null;
        Node[] nodes = new Node[spec.length];
        for (int i = 0; i < spec.length; i++) {
            nodes[i] = new Node(spec[i][0]);
        }
        for (int i = 0; i < spec.length; i++) {
            if (i + 1 < spec.length) nodes[i].next = nodes[i + 1];
            if (spec[i][1] != null) nodes[i].random = nodes[spec[i][1]];
        }
        return nodes[0];
    }

    private static void assertDeepCopyValid(String label, Node origHead, Node copyHead, Integer[][] spec) {
        List<Node> origNodes = new ArrayList<>();
        List<Node> copyNodes = new ArrayList<>();
        for (Node c = origHead; c != null; c = c.next) origNodes.add(c);
        for (Node c = copyHead; c != null; c = c.next) copyNodes.add(c);

        assert origNodes.size() == spec.length : label + ": original list was corrupted!";
        assert copyNodes.size() == spec.length : label + ": copied list length mismatch!";

        Map<Node, Integer> copyIndex = new IdentityHashMap<>();
        for (int i = 0; i < copyNodes.size(); i++) {
            // Invariant 1: Every copied node must be a brand-new object instance
            assert origNodes.get(i) != copyNodes.get(i) : label + ": shared reference with original!";
            copyIndex.put(copyNodes.get(i), i);
        }

        for (int i = 0; i < spec.length; i++) {
            Node c = copyNodes.get(i);
            assert c.val == spec[i][0] : label + ": value mismatch at index " + i;
            Integer expectedRandomIdx = spec[i][1];
            if (expectedRandomIdx == null) {
                assert c.random == null : label + ": expected null random at index " + i;
            } else {
                // Invariant 2: `c.random` must point into `copyNodes` at the exact expected index
                assert copyIndex.containsKey(c.random) : label + ": random points outside copied list!";
                assert copyIndex.get(c.random).equals(expectedRandomIdx)
                    : label + ": random index mismatch at index " + i;
            }
        }
    }
}

/*
 * =================================================================================================
 * 7. SHORT SUMMARY
 * =================================================================================================
 * - Core Pattern       : Two-phase graph cloning (`create node mapping` -> `wire edges`),
 *                        optimized in-place via node interleaving (`X -> X' -> Y -> Y'`).
 * - Key Observation    : Placing each clone `X'` immediately after its original `X` turns `X.next`
 *                        into an O(1) lookup table (`X'.random = X.random.next`), eliminating the
 *                        O(N) HashMap.
 * - Memorize vs. Grasp : Understand *why* Pass 2 (wire randoms) and Pass 3 (unweave lists) CANNOT
 *                        be merged into one loop (backward `random` pointers would read restored
 *                        original `next` pointers); memorize the 3-pass order: Interleave -> Wire -> Unweave.
 * - Most Common Trap   : Using `Map<Integer, Node>` keyed by `node.val` (breaks on duplicate values)
 *                        or forgetting to restore the original list's `next` pointers in Pass 3.
 * - One-Line Trigger   : "Clone linked list with extra arbitrary pointers in O(1) extra space"
 *                        -> Interleave clones at `curr.next`, set `curr.next.random = curr.random.next`, unweave.
 * =================================================================================================
 */
