/**
 * LeetCode 96: Unique Binary Search Trees
 *
 * Problem:
 * Given an integer n, return the number of structurally unique
 * BSTs containing exactly n nodes with values from 1 to n.
 *
 * A BST satisfies:
 *
 *     All values in the left subtree  < root
 *     All values in the right subtree > root
 *
 * We only need to COUNT the structurally unique BSTs.
 * We do not need to construct the actual trees.
 *
 * Example:
 *
 *     n = 3
 *
 *     Possible roots:
 *
 *         Root = 1
 *         Left  = 0 nodes
 *         Right = 2 nodes
 *         Ways  = 1 * 2 = 2
 *
 *         Root = 2
 *         Left  = 1 node
 *         Right = 1 node
 *         Ways  = 1 * 1 = 1
 *
 *         Root = 3
 *         Left  = 2 nodes
 *         Right = 0 nodes
 *         Ways  = 2 * 1 = 2
 *
 *     Total = 2 + 1 + 2 = 5
 *
 * ---------------------------------------------------------------
 * CORE DP INTUITION
 * ---------------------------------------------------------------
 *
 * Let:
 *
 *     dp[n] = number of structurally unique BSTs
 *             containing n nodes.
 *
 * Base Cases:
 *
 *     dp[0] = 1
 *     dp[1] = 1
 *
 * Why dp[0] = 1?
 *
 *     An empty subtree represents exactly one possibility:
 *     no tree.
 *
 *     This is important because an empty left or right subtree
 *     must still contribute one combination.
 *
 * Why dp[1] = 1?
 *
 *     A single node can form exactly one BST.
 *
 * Recurrence:
 *
 *     dp[n] = SUM(
 *         dp[leftNodes] * dp[rightNodes]
 *     )
 *
 * For every possible root:
 *
 *     leftNodes  = root - 1
 *     rightNodes = n - root
 *
 * Therefore:
 *
 *     dp[n] = SUM(
 *         dp[root - 1] * dp[n - root]
 *     )
 *
 *     where root ranges from 1 to n.
 *
 * Equivalent recurrence:
 *
 *     dp[n] = SUM(
 *         dp[leftNodes] * dp[n - 1 - leftNodes]
 *     )
 *
 *     where leftNodes ranges from 0 to n - 1.
 *
 * This is the Catalan Number recurrence.
 *
 * Approaches:
 *
 *     1. Recursion (Top-Down without Memoization)
 *     2. Top-Down DP (Recursion + Memoization)
 *     3. Bottom-Up DP (Tabulation)
 *     4. Catalan Number Formula (O(1) Auxiliary Space)
 */
class UniqueBinarySearchTrees {

    // ================================================================
    // APPROACH 1: RECURSION (TOP-DOWN WITHOUT MEMOIZATION)
    // ================================================================

    /**
     * Calculate the number of unique BSTs containing n nodes.
     *
     * Recursive State:
     *
     *     countUniqueBSTs(n)
     *
     * Meaning:
     *
     *     Number of structurally unique BSTs that can be constructed
     *     using n distinct values.
     *
     * IMPORTANT OBSERVATION:
     *
     *     We do not actually need the values 1, 2, 3, ... n.
     *
     *     For a chosen root, the number of nodes on the left
     *     and right completely determines the number of BSTs.
     *
     *     The actual values can be shifted without changing
     *     the structure of the BST.
     *
     * BASE CASE:
     *
     *     n == 0 -> 1
     *
     *     An empty subtree contributes one possibility.
     *
     * RECURSIVE CASE:
     *
     *     For every possible root:
     *
     *         leftNodes  = root - 1
     *         rightNodes = n - root
     *
     *         leftCount  = countUniqueBSTs(leftNodes)
     *         rightCount = countUniqueBSTs(rightNodes)
     *
     *         total += leftCount * rightCount
     *
     * WHY MULTIPLICATION?
     *
     *     Every possible left subtree can be paired with
     *     every possible right subtree.
     *
     *     If left has 2 structures and right has 3 structures:
     *
     *         Total combinations = 2 * 3 = 6
     *
     * TIME COMPLEXITY:
     *
     *     O(4^n)
     *
     * Explanation:
     *
     *     This is a conservative exponential upper bound
     *     for the recursive implementation.
     *
     *     The same subtree sizes are calculated repeatedly.
     *
     *     The actual number of recursive calls follows
     *     a tighter exponential recurrence.
     *
     * SPACE COMPLEXITY:
     *
     *     O(n)
     *
     * Explanation:
     *
     *     The maximum recursion depth is n.
     *
     *     Space is used by the recursion call stack.
     *
     *     No memoization or DP array is used.
     */
    public int numTreesRecursion(int n) {

        // Calculate the number of unique BSTs
        // containing n nodes.
        return countUniqueBSTsRecursively(n);
    }

    /**
     * Returns the number of structurally unique BSTs
     * that can be formed using nodeCount nodes.
     */
    private int countUniqueBSTsRecursively(int nodeCount) {

        // ------------------------------------------------------------
        // BASE CASE: ZERO NODES
        // ------------------------------------------------------------

        // An empty subtree represents exactly one possibility:
        // no tree.
        //
        // This is important because an empty left or right subtree
        // must still contribute one combination.
        //
        // Example:
        //
        //     Root = 1
        //     Left subtree = empty
        //
        //     Total combinations = 1 * rightCount
        if (nodeCount == 0) {
            return 1;
        }

        // ------------------------------------------------------------
        // RECURSIVE CASE
        // ------------------------------------------------------------

        // Stores the total number of structurally unique BSTs
        // possible with nodeCount nodes.
        int totalUniqueBSTs = 0;

        // Try every possible node as the root.
        //
        // We only care about the number of nodes on each side.
        //
        // rootNodeCount represents the number of nodes
        // assigned to the left subtree.
        //
        // rightNodeCount = remaining nodes for the right subtree.
        //
        // Example:
        //
        //     nodeCount = 3
        //
        //     rootNodeCount = 0
        //         left  = 0 nodes
        //         right = 3 nodes
        //
        //     rootNodeCount = 1
        //         left  = 1 node
        //         right = 2 nodes
        //
        //     rootNodeCount = 2
        //         left  = 2 nodes
        //         right = 1 node
        //
        //     rootNodeCount = 3
        //         left  = 3 nodes
        //         right = 0 nodes
        //
        // Equivalent to trying every possible root from 1 to n.
        for (int leftNodeCount = 0;
             leftNodeCount < nodeCount;
             leftNodeCount++) {

            // Number of nodes assigned to the right subtree.
            int rightNodeCount =
                    nodeCount - 1 - leftNodeCount;

            // --------------------------------------------------------
            // CALCULATE LEFT SUBTREE POSSIBILITIES
            // --------------------------------------------------------

            // Recursively calculate how many unique BST structures
            // can be formed using leftNodeCount nodes.
            int leftSubtreeCount =
                    countUniqueBSTsRecursively(leftNodeCount);

            // --------------------------------------------------------
            // CALCULATE RIGHT SUBTREE POSSIBILITIES
            // --------------------------------------------------------

            // Recursively calculate how many unique BST structures
            // can be formed using rightNodeCount nodes.
            int rightSubtreeCount =
                    countUniqueBSTsRecursively(rightNodeCount);

            // --------------------------------------------------------
            // COMBINE LEFT AND RIGHT SUBTREES
            // --------------------------------------------------------

            // Every possible left subtree can be combined
            // with every possible right subtree.
            //
            // Therefore:
            //
            //     combinations = leftCount * rightCount
            //
            // Add these combinations to the total.
            totalUniqueBSTs +=
                    leftSubtreeCount * rightSubtreeCount;
        }

        // Return the total number of unique BST structures.
        return totalUniqueBSTs;
    }


    // ================================================================
    // APPROACH 2: TOP-DOWN DP (RECURSION + MEMOIZATION)
    // ================================================================

    /**
     * Improve the recursive solution by storing the result
     * for every node count.
     *
     * Memoization Definition:
     *
     *     memo[nodeCount] =
     *         number of unique BSTs with nodeCount nodes.
     *
     * Initialization:
     *
     *     -1 -> State has not been calculated yet.
     *
     *      0 or greater -> Calculated number of unique BSTs.
     *
     * Why a 1D array?
     *
     *     The recursive state only depends on the number of nodes.
     *
     *     We do not need to track the actual values
     *     or root position.
     *
     * TIME COMPLEXITY:
     *
     *     O(n^2)
     *
     * Explanation:
     *
     *     There are n + 1 distinct states:
     *
     *         count(0), count(1), ... count(n)
     *
     *     Each state iterates through all possible
     *     left subtree sizes.
     *
     *     Therefore:
     *
     *         O(n states * n choices)
     *         = O(n^2)
     *
     *     Every state is calculated only once.
     *
     * SPACE COMPLEXITY:
     *
     *     O(n)
     *
     * Explanation:
     *
     *     Memoization array requires O(n) space.
     *
     *     Recursion stack requires O(n) additional space.
     *
     *     Total auxiliary space remains O(n).
     */
    public int numTreesMemoization(int n) {

        // memo[nodeCount] stores the number of unique BSTs
        // possible with nodeCount nodes.
        //
        // We need n + 1 entries because nodeCount can be zero.
        int[] memo = new int[n + 1];

        // Java initializes int arrays with zero.
        //
        // But zero is a valid result for some states
        // in many DP problems, so we use -1 as the
        // "not calculated" marker.
        Arrays.fill(memo, -1);

        // Calculate the answer using memoization.
        return countUniqueBSTsWithMemoization(n, memo);
    }

    /**
     * Recursive function with memoization.
     *
     * Returns the number of unique BST structures
     * possible with nodeCount nodes.
     */
    private int countUniqueBSTsWithMemoization(
            int nodeCount,
            int[] memo
    ) {

        // ------------------------------------------------------------
        // BASE CASE: ZERO NODES
        // ------------------------------------------------------------

        // An empty subtree contributes exactly one possibility.
        if (nodeCount == 0) {
            return 1;
        }

        // ------------------------------------------------------------
        // MEMOIZATION CHECK
        // ------------------------------------------------------------

        // If this node count has already been calculated,
        // return the cached result.
        //
        // This avoids recalculating the same subtree sizes.
        if (memo[nodeCount] != -1) {
            return memo[nodeCount];
        }

        // ------------------------------------------------------------
        // RECURSIVE CASE
        // ------------------------------------------------------------

        // Total unique BSTs possible with nodeCount nodes.
        int totalUniqueBSTs = 0;

        // Try every possible number of nodes in the left subtree.
        //
        // The right subtree receives the remaining nodes
        // after allocating one node for the root.
        for (int leftNodeCount = 0;
             leftNodeCount < nodeCount;
             leftNodeCount++) {

            int rightNodeCount =
                    nodeCount - 1 - leftNodeCount;

            // Number of possible left subtree structures.
            int leftSubtreeCount =
                    countUniqueBSTsWithMemoization(
                            leftNodeCount,
                            memo
                    );

            // Number of possible right subtree structures.
            int rightSubtreeCount =
                    countUniqueBSTsWithMemoization(
                            rightNodeCount,
                            memo
                    );

            // Combine every possible left subtree
            // with every possible right subtree.
            totalUniqueBSTs +=
                    leftSubtreeCount * rightSubtreeCount;
        }

        // ------------------------------------------------------------
        // STORE THE RESULT
        // ------------------------------------------------------------

        // Store the calculated number of unique BSTs
        // so future recursive calls can reuse it.
        memo[nodeCount] = totalUniqueBSTs;

        return memo[nodeCount];
    }


    // ================================================================
    // APPROACH 3: BOTTOM-UP DP (TABULATION)
    // ================================================================

    /**
     * Instead of recursively calculating subtree counts,
     * calculate them iteratively from smaller node counts
     * toward larger node counts.
     *
     * DP Definition:
     *
     *     dp[nodeCount] =
     *         number of structurally unique BSTs
     *         possible with nodeCount nodes.
     *
     * BASE CASES:
     *
     *     dp[0] = 1
     *     dp[1] = 1
     *
     * TRANSITION:
     *
     *     dp[nodeCount] =
     *         SUM(
     *             dp[leftNodeCount] *
     *             dp[rightNodeCount]
     *         )
     *
     *     where:
     *
     *         leftNodeCount ranges from 0 to nodeCount - 1
     *
     *         rightNodeCount =
     *             nodeCount - 1 - leftNodeCount
     *
     * WHY BOTTOM-UP?
     *
     *     To calculate dp[3], we need:
     *
     *         dp[0], dp[1], dp[2]
     *
     *     To calculate dp[2], we need:
     *
     *         dp[0], dp[1]
     *
     *     Therefore, smaller node counts must be calculated
     *     before larger node counts.
     *
     * TIME COMPLEXITY:
     *
     *     O(n^2)
     *
     * Explanation:
     *
     *     The outer loop processes node counts from 2 to n.
     *
     *     The inner loop tries every possible left subtree size.
     *
     *     Total operations:
     *
     *         1 + 2 + 3 + ... + n
     *
     *         = n * (n + 1) / 2
     *
     *         = O(n^2)
     *
     * SPACE COMPLEXITY:
     *
     *     O(n)
     *
     * Explanation:
     *
     *     We maintain a single DP array of size n + 1.
     *
     *     No recursion stack is required.
     */
    public int numTreesTabulation(int n) {

        // dp[nodeCount] stores the number of unique BSTs
        // possible with nodeCount nodes.
        //
        // We need n + 1 entries to include dp[0].
        int[] dp = new int[n + 1];

        // ------------------------------------------------------------
        // BASE CASE: ZERO NODES
        // ------------------------------------------------------------

        // An empty subtree contributes exactly one possibility.
        //
        // This is important when a root has no left subtree
        // or no right subtree.
        dp[0] = 1;

        // ------------------------------------------------------------
        // BASE CASE: ONE NODE
        // ------------------------------------------------------------

        // A single node can form exactly one BST.
        if (n >= 1) {
            dp[1] = 1;
        }

        // ------------------------------------------------------------
        // BUILD DP FROM SMALLER NODE COUNTS TO LARGER NODE COUNTS
        // ------------------------------------------------------------

        // Calculate the number of unique BSTs for every
        // node count from 2 up to n.
        //
        // Smaller states are already calculated
        // before we calculate the current state.
        for (int nodeCount = 2;
             nodeCount <= n;
             nodeCount++) {

            // Total number of unique BST structures
            // possible with the current node count.
            int totalUniqueBSTs = 0;

            // --------------------------------------------------------
            // TRY EVERY POSSIBLE ROOT
            // --------------------------------------------------------

            // We try every possible left subtree size.
            //
            // For each choice:
            //
            //     root uses 1 node
            //     left subtree uses leftNodeCount nodes
            //     right subtree uses remaining nodes
            //
            // This covers every possible root position.
            for (int leftNodeCount = 0;
                 leftNodeCount < nodeCount;
                 leftNodeCount++) {

                // One node is reserved for the root.
                //
                // All remaining nodes are split between
                // the left and right subtrees.
                int rightNodeCount =
                        nodeCount - 1 - leftNodeCount;

                // ----------------------------------------------------
                // LEFT SUBTREE COUNT
                // ----------------------------------------------------

                // Number of unique BST structures that can be formed
                // using leftNodeCount nodes.
                //
                // This state has already been calculated
                // because leftNodeCount < nodeCount.
                int leftSubtreeCount =
                        dp[leftNodeCount];

                // ----------------------------------------------------
                // RIGHT SUBTREE COUNT
                // ----------------------------------------------------

                // Number of unique BST structures that can be formed
                // using rightNodeCount nodes.
                //
                // This state has already been calculated
                // because rightNodeCount < nodeCount.
                int rightSubtreeCount =
                        dp[rightNodeCount];

                // ----------------------------------------------------
                // COMBINE LEFT AND RIGHT SUBTREES
                // ----------------------------------------------------

                // Every left subtree can be paired
                // with every right subtree.
                //
                // Therefore:
                //
                //     combinations = leftCount * rightCount
                //
                // Add these combinations to the total.
                totalUniqueBSTs +=
                        leftSubtreeCount * rightSubtreeCount;
            }

            // --------------------------------------------------------
            // STORE RESULT FOR CURRENT NODE COUNT
            // --------------------------------------------------------

            // After trying every possible root,
            // dp[nodeCount] contains the total number
            // of structurally unique BSTs.
            dp[nodeCount] = totalUniqueBSTs;
        }

        // Return the number of unique BSTs containing n nodes.
        return dp[n];
    }


    // ================================================================
    // APPROACH 4: CATALAN NUMBER FORMULA
    // ================================================================

    /**
     * Unique Binary Search Trees follow the Catalan Number sequence.
     *
     * Catalan Numbers:
     *
     *     C0 = 1
     *     C1 = 1
     *     C2 = 2
     *     C3 = 5
     *     C4 = 14
     *     C5 = 42
     *     C6 = 132
     *     ...
     *
     * The recurrence is:
     *
     *     Cn = SUM(Ci * C(n - 1 - i))
     *
     * The mathematical closed form is:
     *
     *     Cn = (2n)! / ((n + 1)! * n!)
     *
     * We can calculate Catalan numbers using the following
     * multiplicative recurrence:
     *
     *     Cn = C(n - 1) * 2 * (2n - 1) / (n + 1)
     *
     * Example:
     *
     *     C0 = 1
     *
     *     C1 = C0 * 2 * (2 * 1 - 1) / (1 + 1)
     *
     *        = 1 * 2 * 1 / 2
     *
     *        = 1
     *
     *     C2 = C1 * 2 * (2 * 2 - 1) / (2 + 1)
     *
     *        = 1 * 2 * 3 / 3
     *
     *        = 2
     *
     *     C3 = C2 * 2 * (2 * 3 - 1) / (3 + 1)
     *
     *        = 2 * 2 * 5 / 4
     *
     *        = 5
     *
     * TIME COMPLEXITY:
     *
     *     O(n)
     *
     * Explanation:
     *
     *     We calculate each Catalan number sequentially
     *     from C1 to Cn.
     *
     *     Each iteration performs constant work.
     *
     * SPACE COMPLEXITY:
     *
     *     O(1)
     *
     * Explanation:
     *
     *     We only maintain a single variable.
     *
     *     No DP array or recursion stack is required.
     *
     * IMPORTANT:
     *
     *     The multiplication is performed using long
     *     to avoid intermediate integer overflow.
     *
     *     For the given constraint n <= 19,
     *     the final Catalan number fits in an int.
     */
    public int numTreesCatalanFormula(int n) {

        // C0 = 1
        //
        // Initially, we have zero nodes.
        // There is exactly one empty BST structure.
        long catalanNumber = 1;

        // Calculate C1, C2, ... Cn sequentially.
        for (int nodeCount = 1;
             nodeCount <= n;
             nodeCount++) {

            // --------------------------------------------------------
            // Cn = C(n - 1) * 2 * (2n - 1) / (n + 1)
            // --------------------------------------------------------

            // Calculate the next Catalan number using
            // the previous Catalan number.
            //
            // long is used because the multiplication
            // may exceed the range of int before division.
            catalanNumber =
                    catalanNumber
                            * 2
                            * (2L * nodeCount - 1)
                            / (nodeCount + 1);
        }

        // For n <= 19, the result fits in an int.
        return (int) catalanNumber;
    }
}

















































import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * PROBLEM STATEMENT: Unique Binary Search Trees (LeetCode 96)
 * Given an integer `n`, return the number of structurally unique BSTs 
 * (binary search trees) that store exactly `n` nodes with unique values 
 * from `1` to `n`.
 * 
 * Constraints:
 * 1 <= n <= 19
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 1. INTERVIEW APPROACH & CLARIFYING QUESTIONS
 * ----------------------------------------------------------------------------
 * In an L4/L5 interview, this problem tests whether you recognize structural 
 * symmetry in Binary Search Trees and can reduce a range-based interval problem 
 * down to a 1D count-based recurrence.
 * 
 * Q: "Does the exact range of values (e.g., {1, 2, 3} vs. {4, 5, 6}) change 
 *     the number of structurally unique BSTs?"
 * A: No! Because BST validity depends strictly on the relative ordering of 
 *    keys, any set of `k` distinct sorted numbers produces the exact same 
 *    number of structurally unique BSTs as `{1, 2, ..., k}`. This key insight 
 *    collapses a 2D interval state `(startVal, endVal)` into a single 1D 
 *    integer state `nodeCount`.
 * 
 * Q: "Why is the upper constraint set specifically to `n <= 19`?"
 * A: CRITICAL SENIOR INSIGHT — 32-BIT INTEGER OVERFLOW BOUNDARY:
 *    The count of unique BSTs follows the Catalan number sequence. For `n = 19`, 
 *    the 19th Catalan number is `1,767,263,190`, which is the largest Catalan 
 *    number that fits inside a signed 32-bit `int` (max `2,147,483,647`). 
 *    For `n = 20`, the answer jumps to `6,564,120,420`, overflowing `int`. 
 *    Furthermore, when computing the closed-form Catalan recurrence iteratively, 
 *    intermediate products exceed `2^31 - 1`, so we must use `long` during 
 *    intermediate arithmetic before casting back to `int`.
 *
 * ----------------------------------------------------------------------------
 * 2. RESTATING THE PROBLEM & IDENTIFYING THE SOLUTION
 * ----------------------------------------------------------------------------
 * "To build a unique BST with `totalNodes` sorted values `{1, 2, ..., totalNodes}`:
 *  1. Pick every possible value `rootValue` from `1` to `totalNodes` to serve 
 *     as the root of the tree.
 *  2. Because of the BST invariant, all values strictly smaller than `rootValue` 
 *     (`rootValue - 1` nodes) MUST form the left subtree.
 *  3. All values strictly larger than `rootValue` (`totalNodes - rootValue` nodes) 
 *     MUST form the right subtree.
 *  4. Because the left and right subtrees are structurally independent, the 
 *     number of unique BSTs rooted at `rootValue` is the Cartesian product:
 *       `ways(leftSubtreeNodes) * ways(rightSubtreeNodes)`
 *  5. Summing this product across all valid choices of `rootValue` gives the 
 *     total count of structurally unique BSTs."
 *
 * ----------------------------------------------------------------------------
 * 3. VISUALIZATION & TRACING (Bottom-Up 1D Tabulation)
 * ----------------------------------------------------------------------------
 * Base Cases:
 *   dp[0] = 1  (An empty subtree is 1 valid structural configuration: null)
 *   dp[1] = 1  (A single node has 1 valid structural configuration)
 * 
 * n = 2 (values {1, 2}):
 *   - Root = 1: left has 0 nodes, right has 1 node -> dp[0] * dp[1] = 1 * 1 = 1
 *   - Root = 2: left has 1 node,  right has 0 nodes -> dp[1] * dp[0] = 1 * 1 = 1
 *   Total dp[2] = 1 + 1 = 2
 * 
 * n = 3 (values {1, 2, 3}):
 *   - Root = 1: left = 0 nodes, right = 2 nodes -> dp[0] * dp[2] = 1 * 2 = 2
 *   - Root = 2: left = 1 node,  right = 1 node  -> dp[1] * dp[1] = 1 * 1 = 1
 *   - Root = 3: left = 2 nodes, right = 0 nodes -> dp[2] * dp[0] = 2 * 1 = 2
 *   Total dp[3] = 2 + 1 + 2 = 5
 */
public class UniqueBinarySearchTrees {

    /**
     * ========================================================================
     * APPROACH 1: Plain Recursion (Brute Force)
     * ========================================================================
     * Idea: For a tree of size `nodeCount`, try every node position from `1` 
     * to `nodeCount` as the root, recursively compute the number of unique 
     * left subtrees and right subtrees, multiply them together, and sum the 
     * results across all root choices.
     * 
     * TIME COMPLEXITY REASONING: O(4^N / N^(3/2)) (Exponential — Catalan Growth)
     * - Without caching, the recursion tree recomputes smaller subproblems 
     *   repeatedly. Specifically, the recurrence T(N) = 2 * sum_{i=0..N-1} T(i) 
     *   expands roughly as O(3^N) to O(4^N / sqrt(N)), making plain recursion 
     *   exponential and impractical once N exceeds ~15.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - No heap data structures are allocated.
     * - Each recursive step reduces `nodeCount` by at least 1, resulting in a 
     *   maximum recursion call stack depth of `N` frames -> O(N) stack space.
     */
    public int numTreesRecursive(int totalNodes) {
        // Defensive check for non-positive node counts
        if (totalNodes <= 0) {
            return 0;
        }

        return countUniqueTreesRecursive(totalNodes);
    }

    /**
     * Recursive helper returning the count of structurally unique BSTs 
     * that can be built using `nodeCount` distinct sorted keys.
     */
    private int countUniqueTreesRecursive(int nodeCount) {
        // BASE CASE:
        // - If `nodeCount == 0`, an empty subtree (null pointer) counts as 1 valid way.
        // - If `nodeCount == 1`, a single leaf node forms 1 valid BST.
        if (nodeCount <= 1) {
            return 1;
        }

        int totalUniqueTrees = 0;

        // Try placing each node value `rootPosition` (from 1 to nodeCount) at the root
        for (int rootPosition = 1; rootPosition <= nodeCount; rootPosition++) {
            // All values strictly smaller than `rootPosition` belong to the left subtree
            int leftSubtreeNodeCount = rootPosition - 1;

            // All values strictly greater than `rootPosition` belong to the right subtree
            int rightSubtreeNodeCount = nodeCount - rootPosition;

            // Recursively count structurally unique configurations for both subtrees
            int leftSubtreeWays = countUniqueTreesRecursive(leftSubtreeNodeCount);
            int rightSubtreeWays = countUniqueTreesRecursive(rightSubtreeNodeCount);

            // Every valid left subtree can pair with every valid right subtree
            int combinationsForThisRoot = leftSubtreeWays * rightSubtreeWays;

            // Accumulate combinations across all possible root choices
            totalUniqueTrees += combinationsForThisRoot;
        }

        return totalUniqueTrees;
    }

    /**
     * ========================================================================
     * APPROACH 2: Top-Down Dynamic Programming (Memoization)
     * ========================================================================
     * Idea: Notice that `countUniqueTreesRecursive(3)` is queried multiple times 
     * (once as a right subtree when root = 1 in N=4, once as a left subtree when 
     * root = 4 in N=4, etc.). By caching the answer for every `nodeCount` in a 
     * 1D `memoTable`, each distinct subproblem size is solved at most once.
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - There are `N + 1` distinct states (`nodeCount` from `0` to `N`).
     * - Each state is computed once and cached in `memoTable`.
     * - Computing a single state `k` runs a loop of `k` iterations (`rootPosition` 
     *   from `1` to `k`), doing O(1) work per iteration.
     * - Summing work across all states: 1 + 2 + ... + N = N * (N + 1) / 2 = O(N^2).
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - `memoTable` allocates a 1D integer array of length `N + 1` -> O(N) heap space.
     * - The recursion call stack reaches a maximum depth of `N` -> O(N) stack space.
     * - Combined auxiliary space is O(N) + O(N) = O(N).
     */
    public int numTreesMemo(int totalNodes) {
        if (totalNodes <= 0) {
            return 0;
        }

        // Allocate a 1D cache where `memoTable[k]` stores the number of unique BSTs for `k` nodes
        int[] memoTable = new int[totalNodes + 1];

        // Fill with -1 to indicate that no subproblem size has been computed yet
        Arrays.fill(memoTable, -1);

        return countUniqueTreesMemo(totalNodes, memoTable);
    }

    /**
     * Top-down memoized helper to compute unique BST count for `nodeCount` nodes.
     */
    private int countUniqueTreesMemo(int nodeCount, int[] memoTable) {
        // Base Case: 0 nodes (empty tree) or 1 node (single node) has 1 structural form
        if (nodeCount <= 1) {
            return 1;
        }

        // Cache Hit: Return the already-computed count in O(1) time
        if (memoTable[nodeCount] != -1) {
            return memoTable[nodeCount];
        }

        int totalUniqueTrees = 0;

        for (int rootPosition = 1; rootPosition <= nodeCount; rootPosition++) {
            int leftSubtreeNodeCount = rootPosition - 1;
            int rightSubtreeNodeCount = nodeCount - rootPosition;

            int leftSubtreeWays = countUniqueTreesMemo(leftSubtreeNodeCount, memoTable);
            int rightSubtreeWays = countUniqueTreesMemo(rightSubtreeNodeCount, memoTable);

            int combinationsForThisRoot = leftSubtreeWays * rightSubtreeWays;
            totalUniqueTrees += combinationsForThisRoot;
        }

        // Cache the computed result before returning
        memoTable[nodeCount] = totalUniqueTrees;
        return totalUniqueTrees;
    }

    /**
     * ========================================================================
     * APPROACH 3: Bottom-Up Dynamic Programming (1D Tabulation — L4/L5 DP Target)
     * ========================================================================
     * Idea: Eliminate recursion stack overhead by iteratively building `uniqueTreesDP[k]` 
     * for every tree size `k` from `2` up to `totalNodes`. When computing `k`, 
     * all smaller subtree sizes `0 .. k - 1` are already finalized in the table.
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - The outer loop runs `N - 1` times (`currentTreeSize` from `2` to `N`).
     * - For each `currentTreeSize = k`, the inner loop runs `k` times 
     *   (`rootPosition` from `1` to `k`), performing O(1) array lookups and 
     *   arithmetic per iteration.
     * - Total iterations = sum_{k=2..N} k = N * (N + 1) / 2 - 1 = O(N^2).
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - `uniqueTreesDP` is a single 1D primitive `int[]` array of size `N + 1` -> O(N).
     * - Unlike Memoization, there is no recursion call stack overhead (O(1) stack).
     * - Note: Because `uniqueTreesDP[k]` depends on ALL prior entries `0 .. k - 1` 
     *   simultaneously (`dp[0]*dp[k-1] + dp[1]*dp[k-2] + ...`), we cannot collapse 
     *   this 1D array into O(1) variables via standard DP rolling windows.
     */
    public int numTreesTabulation(int totalNodes) {
        if (totalNodes <= 0) {
            return 0;
        }

        // uniqueTreesDP[k] = number of structurally unique BSTs with `k` nodes
        int[] uniqueTreesDP = new int[totalNodes + 1];

        // Base Case 1: Empty subtree (0 nodes) has 1 valid structural representation
        uniqueTreesDP[0] = 1;

        // Base Case 2: Single-node tree (1 node) has 1 valid structural representation
        uniqueTreesDP[1] = 1;

        // Iteratively compute the answer for each tree size from 2 up to `totalNodes`
        for (int currentTreeSize = 2; currentTreeSize <= totalNodes; currentTreeSize++) {
            int waysForCurrentSize = 0;

            // Consider each index `rootPosition` (1 to currentTreeSize) as the root node
            for (int rootPosition = 1; rootPosition <= currentTreeSize; rootPosition++) {
                // Number of nodes strictly smaller than the chosen root
                int leftSubtreeSize = rootPosition - 1;

                // Number of nodes strictly larger than the chosen root
                int rightSubtreeSize = currentTreeSize - rootPosition;

                // Look up precomputed counts for the left and right subtrees
                int leftSubtreeWays = uniqueTreesDP[leftSubtreeSize];
                int rightSubtreeWays = uniqueTreesDP[rightSubtreeSize];

                // Multiply independent left and right configurations and add to running sum
                int combinationsWithThisRoot = leftSubtreeWays * rightSubtreeWays;
                waysForCurrentSize += combinationsWithThisRoot;
            }

            // Record the finalized count for `currentTreeSize`
            uniqueTreesDP[currentTreeSize] = waysForCurrentSize;
        }

        return uniqueTreesDP[totalNodes];
    }

    /**
     * ========================================================================
     * APPROACH 4: Catalan Number Recurrence (L5 Closed-Form Optimal Target)
     * ========================================================================
     * Idea: The sequence generated by `G(n) = sum_{i=1..n} G(i - 1) * G(n - i)` 
     * is the famous **Catalan Number** sequence:
     *   C_0 = 1
     *   C_n = (1 / (n + 1)) * C(2n, n)
     * 
     * Using the multiplicative recurrence between consecutive Catalan numbers:
     *   C_{i + 1} = C_i * [ 2 * (2 * i + 1) ] / (i + 2)
     * we can compute C_n directly in a single linear pass using O(1) space!
     * 
     * TIME COMPLEXITY REASONING: O(N)
     * - The loop runs `N` iterations (`step` from `0` to `N - 1`), executing a 
     *   constant number of integer multiplications and divisions per step -> O(N).
     * 
     * SPACE COMPLEXITY REASONING: O(1)
     * - Uses only scalar primitive variables (`long catalanValue` and loop counters) 
     *   with zero heap allocations -> O(1) space.
     */
    public int numTreesCatalan(int totalNodes) {
        if (totalNodes <= 0) {
            return 0;
        }

        // Start with C_0 = 1. Use 64-bit `long` because intermediate products 
        // (up to ~3.5 * 10^10 for n = 19) exceed 32-bit `int` capacity before division.
        long catalanValue = 1L;

        // Advance from C_0 to C_totalNodes one step at a time
        for (int step = 0; step < totalNodes; step++) {
            // Numerator factor: 2 * (2 * step + 1)
            long numeratorMultiplier = 2L * (2L * step + 1L);

            // Denominator factor: step + 2
            long denominatorDivisor = step + 2L;

            // Multiply first, then divide (exact integer division holds at every step)
            catalanValue = (catalanValue * numeratorMultiplier) / denominatorDivisor;
        }

        return (int) catalanValue;
    }

    /**
     * ========================================================================
     * MAIN METHOD FOR TESTING
     * ========================================================================
     */
    public static void main(String[] args) {
        var solver = new UniqueBinarySearchTrees();

        record TestCase(int n, int expected) {}

        List<TestCase> testCases = Arrays.asList(
            new TestCase(1, 1),               // Example 2: Single node
            new TestCase(2, 2),               // Two nodes: root 1 or root 2
            new TestCase(3, 5),               // Example 1: 5 unique BSTs
            new TestCase(4, 14),              // 4th Catalan number
            new TestCase(5, 42),              // 5th Catalan number
            new TestCase(10, 16796),          // 10th Catalan number
            new TestCase(19, 1767263190)      // Max constraint (tests intermediate long overflow)
        );

        int caseNum = 1;
        for (TestCase tc : testCases) {
            System.out.println("---- Test Case " + caseNum++ + " ----");
            System.out.println("Nodes (n) : " + tc.n);
            System.out.println("Expected  : " + tc.expected);

            // Guard plain recursion against exponential blowup for larger n
            if (tc.n <= 14) {
                System.out.println("Recursive (Brute)  : " + solver.numTreesRecursive(tc.n));
            } else {
                System.out.println("Recursive (Brute)  : Skipped (Exponential Catalan growth for n > 14)");
            }

            System.out.println("Memoization        : " + solver.numTreesMemo(tc.n));
            System.out.println("Tabulation 1D      : " + solver.numTreesTabulation(tc.n));
            System.out.println("Catalan Math O(N)  : " + solver.numTreesCatalan(tc.n));
            System.out.println();
        }
    }
}
















































// Given an integer n, return the number of structurally unique BST's (binary search trees)
// which has exactly n nodes of unique values from 1 to n.

/**
 * Solution 1: Dynamic Programming (Bottom-up)
 * Time: O(n²), Space: O(n)
 */
class Solution1 {

    public int numTrees(int n) {
        // dp[i] represents number of unique BSTs with i nodes
        int[] dp = new int[n + 1];
        dp[0] = 1; // Empty tree
        dp[1] = 1; // Single node tree

        // For each number of nodes from 2 to n
        for (int nodes = 2; nodes <= n; nodes++) {
            // Try each value as root (1 to nodes)
            for (int root = 1; root <= nodes; root++) {
                // Left subtree has (root-1) nodes
                // Right subtree has (nodes-root) nodes
                int leftTrees = dp[root - 1];
                int rightTrees = dp[nodes - root];
                dp[nodes] += leftTrees * rightTrees;
            }
        }

        return dp[n];
    }

}

/**
 * Solution 2: Memoized Recursion (Top-down)
 * Time: O(n²), Space: O(n)
 */
class Solution2 {

    private Integer[] memo;

    public int numTrees(int n) {
        memo = new Integer[n + 1];
        return helper(n);
    }

    private int helper(int n) {
        if (n <= 1)
            return 1;
        if (memo[n] != null)
            return memo[n];

        int result = 0;
        for (int i = 1; i <= n; i++) {
            result += helper(i - 1) * helper(n - i);
        }

        memo[n] = result;
        return result;
    }

}

/**
 * Solution 3: Mathematical Formula (Catalan Number)
 * Time: O(n), Space: O(1)
 * 
 * The nth Catalan number: C(n) = (2n)! / ((n+1)! * n!)
 * Or: C(n) = C(n-1) * 2(2n-1) / (n+1)
 */
class Solution3 {

    public int numTrees(int n) {
        long catalan = 1;

        for (int i = 0; i < n; i++) {
            catalan = catalan * 2 * (2 * i + 1) / (i + 2);
        }

        return (int) catalan;
    }

}

/**
 * Solution 4: Clean DP with explanation
 * Time: O(n²), Space: O(n)
 */
class Solution4 {

    public int numTrees(int n) {
        int[] G = new int[n + 1];
        G[0] = G[1] = 1;

        for (int i = 2; i <= n; ++i) {
            for (int j = 1; j <= i; ++j) {
                G[i] += G[j - 1] * G[i - j];
            }
        }

        return G[n];
    }

}

/*
 * EXPLANATION:
 * 
 * The problem asks for the number of structurally unique BSTs with n nodes
 * containing values 1 to n.
 * 
 * Key insight: For any root value i (1 ≤ i ≤ n):
 * - Left subtree contains values 1 to i-1 (i-1 nodes)
 * - Right subtree contains values i+1 to n (n-i nodes)
 * - Total combinations = (ways to arrange left) × (ways to arrange right)
 * 
 * This gives us the recurrence:
 * G(n) = Σ(i=1 to n) G(i-1) × G(n-i)
 * 
 * Where G(n) is the number of unique BSTs with n nodes.
 * 
 * Base cases:
 * - G(0) = 1 (empty tree)
 * - G(1) = 1 (single node)
 * 
 * Examples:
 * - n=1: [1] → 1 tree
 * - n=2: [1,2] and [2,1] → 2 trees
 * - n=3: 5 trees with different structures
 * 
 * This sequence follows Catalan numbers: 1, 1, 2, 5, 14, 42, ...
 * 
 * Time Complexities:
 * - DP Solutions: O(n²) - we fill n entries, each taking O(n) time
 * - Catalan Formula: O(n) - direct calculation
 * - Space: O(n) for DP array, O(1) for formula approach
 */


// Tracing for n = 4:
// dp array initialized: [1, 1, 0, 0, 0]

// For each number of nodes from 2 to n
// nodes = 2:
//   root = 1:
//     leftTrees = dp[0] = 1
//     rightTrees = dp[1] = 1
//     dp[2] += 1 * 1 = 1
//     dp array: [1, 1, 1, 0, 0]
//   root = 2:
//     leftTrees = dp[1] = 1
//     rightTrees = dp[0] = 1
//     dp[2] += 1 * 1 = 1
//     dp array: [1, 1, 2, 0, 0] (dp[2] is now 2)

// nodes = 3:
//   root = 1:
//     leftTrees = dp[0] = 1
//     rightTrees = dp[2] = 2
//     dp[3] += 1 * 2 = 2
//     dp array: [1, 1, 2, 2, 0]
//   root = 2:
//     leftTrees = dp[1] = 1
//     rightTrees = dp[1] = 1
//     dp[3] += 1 * 1 = 1
//     dp array: [1, 1, 2, 3, 0] (dp[3] is now 3)
//   root = 3:
//     leftTrees = dp[2] = 2
//     rightTrees = dp[0] = 1
//     dp[3] += 2 * 1 = 2
//     dp array: [1, 1, 2, 5, 0] (dp[3] is now 5)

// nodes = 4:
//   root = 1:
//     leftTrees = dp[0] = 1
//     rightTrees = dp[3] = 5
//     dp[4] += 1 * 5 = 5
//     dp array: [1, 1, 2, 5, 5]
//   root = 2:
//     leftTrees = dp[1] = 1
//     rightTrees = dp[2] = 2
//     dp[4] += 1 * 2 = 2
//     dp array: [1, 1, 2, 5, 7] (dp[4] is now 7)
//   root = 3:
//     leftTrees = dp[2] = 2
//     rightTrees = dp[1] = 1
//     dp[4] += 2 * 1 = 2
//     dp array: [1, 1, 2, 5, 9] (dp[4] is now 9)
//   root = 4:
//     leftTrees = dp[3] = 5
//     rightTrees = dp[0] = 1
//     dp[4] += 5 * 1 = 5
//     dp array: [1, 1, 2, 5, 14] (dp[4] is now 14)

// Returns dp[4] = 14
