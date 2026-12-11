import java.util.Arrays;

/**
 * LeetCode 72: Edit Distance
 *
 * Problem:
 * Given two strings word1 and word2, return the minimum number
 * of operations required to convert word1 into word2.
 *
 * Allowed Operations:
 *
 *     1. Insert    -> Insert a character into word1.
 *     2. Delete    -> Delete a character from word1.
 *     3. Replace   -> Replace a character in word1 with another.
 *
 * Every operation has a cost of 1.
 *
 * Example:
 *
 *     word1 = "horse"
 *     word2 = "ros"
 *
 *     horse -> rorse  (Replace 'h' with 'r')
 *     rorse -> rose   (Delete 'r')
 *     rose  -> ros    (Delete 'e')
 *
 *     Answer = 3
 *
 * Dynamic Programming Approaches:
 *
 *     1. Recursion (Top-Down, Without Memoization)
 *     2. Recursion + Memoization (Top-Down DP)
 *     3. Tabulation (Bottom-Up DP)
 *     4. Space-Optimized Tabulation (1D DP)
 *
 * ---------------------------------------------------------------
 * CORE DP DEFINITION
 * ---------------------------------------------------------------
 *
 * Let:
 *
 *     dp[i][j] = minimum operations required to convert
 *                the first i characters of word1
 *                into the first j characters of word2.
 *
 * Important:
 *
 *     i and j represent LENGTHS of prefixes,
 *     not character indices.
 *
 *     Therefore:
 *
 *         word1 character = word1.charAt(i - 1)
 *         word2 character = word2.charAt(j - 1)
 *
 * BASE CASES:
 *
 *     dp[0][j] = j
 *
 *     Converting an empty string into a string of length j
 *     requires j INSERTIONS.
 *
 *     dp[i][0] = i
 *
 *     Converting a string of length i into an empty string
 *     requires i DELETIONS.
 *
 * TRANSITIONS:
 *
 * If the current characters are equal:
 *
 *     dp[i][j] = dp[i - 1][j - 1]
 *
 * No operation is required for the current character.
 *
 * If the current characters are different:
 *
 *     INSERT:
 *         dp[i][j - 1] + 1
 *
 *     DELETE:
 *         dp[i - 1][j] + 1
 *
 *     REPLACE:
 *         dp[i - 1][j - 1] + 1
 *
 * Therefore:
 *
 *     dp[i][j] = 1 + min(
 *         dp[i - 1][j],       // Delete
 *         dp[i][j - 1],       // Insert
 *         dp[i - 1][j - 1]    // Replace
 *     )
 *
 * Final Answer:
 *
 *     dp[word1.length()][word2.length()]
 */
class EditDistance {

    // ================================================================
    // APPROACH 1: RECURSION (TOP-DOWN WITHOUT MEMOIZATION)
    // ================================================================

    /**
     * Start from the beginning of both strings.
     *
     * The recursive function determines the minimum operations
     * required to convert the remaining suffix of word1
     * into the remaining suffix of word2.
     *
     * Recursive State:
     *
     *     minOperations(i, j)
     *
     * Meaning:
     *
     *     Minimum operations required to convert:
     *
     *         word1.substring(i)
     *
     *     into:
     *
     *         word2.substring(j)
     *
     * BASE CASES:
     *
     * 1. word1 is exhausted:
     *
     *        i == word1.length()
     *
     *    We must insert all remaining characters of word2.
     *
     *        Answer = word2.length() - j
     *
     * 2. word2 is exhausted:
     *
     *        j == word2.length()
     *
     *    We must delete all remaining characters of word1.
     *
     *        Answer = word1.length() - i
     *
     * RECURSIVE CASE:
     *
     * If current characters match:
     *
     *        word1.charAt(i) == word2.charAt(j)
     *
     *    No operation is required.
     *
     *        minOperations(i, j) =
     *            minOperations(i + 1, j + 1)
     *
     * If current characters differ:
     *
     *    INSERT:
     *
     *        Insert word2.charAt(j) into word1.
     *
     *        minOperations(i, j + 1) + 1
     *
     *        Why i remains unchanged?
     *
     *        We inserted the required character into word1,
     *        so the current word1 character is still waiting
     *        to be processed.
     *
     *        But we have matched one character of word2.
     *
     *    DELETE:
     *
     *        Delete word1.charAt(i).
     *
     *        minOperations(i + 1, j) + 1
     *
     *        Why j remains unchanged?
     *
     *        We removed the current word1 character.
     *        The current word2 character is still waiting
     *        to be matched.
     *
     *    REPLACE:
     *
     *        Replace word1.charAt(i) with word2.charAt(j).
     *
     *        minOperations(i + 1, j + 1) + 1
     *
     *        Both current characters are now matched.
     *
     * TIME COMPLEXITY:
     *
     *     O(3^(m + n))
     *
     * Explanation:
     *
     *     Every mismatch can generate three recursive calls:
     *
     *         1. Insert
     *         2. Delete
     *         3. Replace
     *
     *     The same states are recalculated many times.
     *
     *     This is an exponential upper bound.
     *
     * SPACE COMPLEXITY:
     *
     *     O(m + n)
     *
     * Explanation:
     *
     *     Each recursive call advances at least one pointer.
     *
     *     The maximum recursion depth is m + n.
     *
     *     Space is used by the recursion call stack.
     */
    public int minDistanceRecursion(String word1, String word2) {

        int word1Length = word1.length();
        int word2Length = word2.length();

        // Start processing both strings from index 0.
        return calculateEditDistanceRecursively(
                word1,
                word2,
                0,
                0
        );
    }

    /**
     * Returns the minimum operations required to convert
     * word1.substring(i) into word2.substring(j).
     */
    private int calculateEditDistanceRecursively(
            String word1,
            String word2,
            int i,
            int j
    ) {

        // ------------------------------------------------------------
        // BASE CASE 1: WORD1 IS EXHAUSTED
        // ------------------------------------------------------------

        // There are no characters remaining in word1.
        //
        // To construct the remaining word2 suffix,
        // we must insert every remaining character.
        //
        // Example:
        //
        //     word1 = ""
        //     word2 = "abc"
        //
        //     Required insertions = 3
        if (i == word1.length()) {
            return word2.length() - j;
        }

        // ------------------------------------------------------------
        // BASE CASE 2: WORD2 IS EXHAUSTED
        // ------------------------------------------------------------

        // There are no characters remaining in word2.
        //
        // We must delete every remaining character from word1.
        //
        // Example:
        //
        //     word1 = "abc"
        //     word2 = ""
        //
        //     Required deletions = 3
        if (j == word2.length()) {
            return word1.length() - i;
        }

        // ------------------------------------------------------------
        // CASE 1: CURRENT CHARACTERS MATCH
        // ------------------------------------------------------------

        // If both current characters are equal,
        // we do not need to perform any operation.
        //
        // We simply move forward in both strings.
        if (word1.charAt(i) == word2.charAt(j)) {

            return calculateEditDistanceRecursively(
                    word1,
                    word2,
                    i + 1,
                    j + 1
            );
        }

        // ------------------------------------------------------------
        // CASE 2: CURRENT CHARACTERS DO NOT MATCH
        // ------------------------------------------------------------

        // INSERT:
        //
        // Insert word2.charAt(j) into word1.
        //
        // Now the current word2 character is matched.
        //
        // But word1.charAt(i) is still waiting to be processed.
        //
        // Therefore:
        //
        //     i remains unchanged
        //     j moves forward
        //
        // Cost = 1
        int insertCost =
                1 + calculateEditDistanceRecursively(
                        word1,
                        word2,
                        i,
                        j + 1
                );

        // DELETE:
        //
        // Delete word1.charAt(i).
        //
        // The current word1 character is removed.
        //
        // But word2.charAt(j) is still waiting to be matched.
        //
        // Therefore:
        //
        //     i moves forward
        //     j remains unchanged
        //
        // Cost = 1
        int deleteCost =
                1 + calculateEditDistanceRecursively(
                        word1,
                        word2,
                        i + 1,
                        j
                );

        // REPLACE:
        //
        // Replace word1.charAt(i) with word2.charAt(j).
        //
        // Now both current characters are matched.
        //
        // Therefore:
        //
        //     i moves forward
        //     j moves forward
        //
        // Cost = 1
        int replaceCost =
                1 + calculateEditDistanceRecursively(
                        word1,
                        word2,
                        i + 1,
                        j + 1
                );

        // Select the operation that results in the minimum
        // total number of operations.
        return Math.min(
                insertCost,
                Math.min(
                        deleteCost,
                        replaceCost
                )
        );
    }


    // ================================================================
    // APPROACH 2: TOP-DOWN DP (RECURSION + MEMOIZATION)
    // ================================================================

    /**
     * Improve the recursive solution by storing the result
     * of every state in a memoization table.
     *
     * Memoization Definition:
     *
     *     memo[i][j] =
     *         minimum operations required to convert
     *         word1.substring(i) into word2.substring(j)
     *
     * State Meaning:
     *
     *     i = current index in word1
     *     j = current index in word2
     *
     * Initialization:
     *
     *     -1 -> State has not been calculated.
     *
     *     0 or greater -> Calculated minimum edit distance.
     *
     * IMPORTANT:
     *
     *     We create a (m + 1) x (n + 1) table.
     *
     *     Why?
     *
     *     Because the recursive function can reach:
     *
     *         i == m
     *         j == n
     *
     *     These are valid BASE CASE STATES.
     *
     *     A table of size m x n cannot store these states.
     *
     * TIME COMPLEXITY:
     *
     *     O(m * n)
     *
     * Explanation:
     *
     *     There are at most (m + 1) * (n + 1) distinct states.
     *
     *     Each state performs constant work apart from
     *     its recursive calls.
     *
     *     Every state is calculated only once.
     *
     * SPACE COMPLEXITY:
     *
     *     O(m * n)
     *
     * Explanation:
     *
     *     Memoization table requires O(m * n) space.
     *
     *     Recursion stack requires O(m + n) additional space.
     *
     *     Total:
     *
     *         O(m * n) + O(m + n)
     *         = O(m * n)
     */
    public int minDistanceMemoization(String word1, String word2) {

        int word1Length = word1.length();
        int word2Length = word2.length();

        // Memoization table.
        //
        // memo[i][j] stores the minimum edit distance
        // between the remaining suffixes:
        //
        //     word1.substring(i)
        //     word2.substring(j)
        //
        // Extra row and column are required for the
        // exhausted-string base cases.
        int[][] memo = new int[word1Length + 1][word2Length + 1];

        // Java initializes int arrays with zero.
        //
        // But zero is a valid edit distance.
        //
        // Therefore, initialize all states to -1
        // to indicate that they have not been calculated yet.
        for (int row = 0; row <= word1Length; row++) {
            Arrays.fill(memo[row], -1);
        }

        // Start processing both strings from index 0.
        return calculateEditDistanceWithMemoization(
                word1,
                word2,
                0,
                0,
                memo
        );
    }

    /**
     * Recursive function with memoization.
     *
     * Returns the minimum operations required to convert
     * word1.substring(i) into word2.substring(j).
     */
    private int calculateEditDistanceWithMemoization(
            String word1,
            String word2,
            int i,
            int j,
            int[][] memo
    ) {

        // ------------------------------------------------------------
        // BASE CASE 1: WORD1 IS EXHAUSTED
        // ------------------------------------------------------------

        // We must insert all remaining characters of word2.
        if (i == word1.length()) {
            return word2.length() - j;
        }

        // ------------------------------------------------------------
        // BASE CASE 2: WORD2 IS EXHAUSTED
        // ------------------------------------------------------------

        // We must delete all remaining characters of word1.
        if (j == word2.length()) {
            return word1.length() - i;
        }

        // ------------------------------------------------------------
        // MEMOIZATION CHECK
        // ------------------------------------------------------------

        // If this state was already calculated,
        // return its cached result.
        //
        // This prevents repeated recursive calculations.
        if (memo[i][j] != -1) {
            return memo[i][j];
        }

        // ------------------------------------------------------------
        // CASE 1: CURRENT CHARACTERS MATCH
        // ------------------------------------------------------------

        // Matching characters do not require any operation.
        //
        // Move forward in both strings.
        if (word1.charAt(i) == word2.charAt(j)) {

            memo[i][j] =
                    calculateEditDistanceWithMemoization(
                            word1,
                            word2,
                            i + 1,
                            j + 1,
                            memo
                    );

        } else {

            // --------------------------------------------------------
            // CASE 2: INSERT
            // --------------------------------------------------------

            // Insert word2.charAt(j) into word1.
            //
            // The current word1 character still needs to be processed.
            //
            // Therefore:
            //
            //     i remains unchanged
            //     j moves forward
            int insertCost =
                    1 + calculateEditDistanceWithMemoization(
                            word1,
                            word2,
                            i,
                            j + 1,
                            memo
                    );

            // --------------------------------------------------------
            // CASE 3: DELETE
            // --------------------------------------------------------

            // Delete word1.charAt(i).
            //
            // The current word2 character still needs to be matched.
            //
            // Therefore:
            //
            //     i moves forward
            //     j remains unchanged
            int deleteCost =
                    1 + calculateEditDistanceWithMemoization(
                            word1,
                            word2,
                            i + 1,
                            j,
                            memo
                    );

            // --------------------------------------------------------
            // CASE 4: REPLACE
            // --------------------------------------------------------

            // Replace word1.charAt(i) with word2.charAt(j).
            //
            // Both characters are now matched.
            //
            // Therefore:
            //
            //     i moves forward
            //     j moves forward
            int replaceCost =
                    1 + calculateEditDistanceWithMemoization(
                            word1,
                            word2,
                            i + 1,
                            j + 1,
                            memo
                    );

            // Select the operation with the minimum cost.
            memo[i][j] = Math.min(
                    insertCost,
                    Math.min(
                            deleteCost,
                            replaceCost
                    )
            );
        }

        // Return the calculated and cached result.
        return memo[i][j];
    }


    // ================================================================
    // APPROACH 3: BOTTOM-UP DP (TABULATION)
    // ================================================================

    /**
     * Convert the recursive solution into an iterative solution.
     *
     * Instead of solving suffixes recursively,
     * we solve prefixes iteratively.
     *
     * DP Definition:
     *
     *     dp[i][j] =
     *         minimum operations required to convert
     *         the first i characters of word1
     *         into the first j characters of word2
     *
     * TABLE DIMENSIONS:
     *
     *     (m + 1) x (n + 1)
     *
     *     Extra row represents an empty word1 prefix.
     *
     *     Extra column represents an empty word2 prefix.
     *
     * BASE CASES:
     *
     *     dp[0][j] = j
     *
     *     Convert empty string to word2 prefix of length j
     *     by inserting j characters.
     *
     *     dp[i][0] = i
     *
     *     Convert word1 prefix of length i to empty string
     *     by deleting i characters.
     *
     * TRANSITION:
     *
     * If characters match:
     *
     *     dp[i][j] = dp[i - 1][j - 1]
     *
     * Otherwise:
     *
     *     dp[i][j] = 1 + min(
     *         dp[i - 1][j],       // Delete
     *         dp[i][j - 1],       // Insert
     *         dp[i - 1][j - 1]    // Replace
     *     )
     *
     * TIME COMPLEXITY:
     *
     *     O(m * n)
     *
     * Explanation:
     *
     *     Every cell is visited exactly once.
     *
     * SPACE COMPLEXITY:
     *
     *     O(m * n)
     *
     * Explanation:
     *
     *     We create a DP table containing (m + 1) * (n + 1)
     *     integer values.
     *
     *     The input strings are not counted as auxiliary space.
     */
    public int minDistanceTabulation(String word1, String word2) {

        int word1Length = word1.length();
        int word2Length = word2.length();

        // dp[i][j] stores the minimum operations required
        // to convert word1.substring(0, i)
        // into word2.substring(0, j).
        //
        // Extra row and column represent empty prefixes.
        int[][] dp = new int[word1Length + 1][word2Length + 1];

        // ------------------------------------------------------------
        // INITIALIZE FIRST COLUMN
        // ------------------------------------------------------------

        // Converting a word1 prefix into an empty string
        // requires deleting every character.
        //
        // Example:
        //
        //     "abc" -> ""
        //
        //     Delete 'a', 'b', 'c'.
        //
        //     Cost = 3
        for (int word1PrefixLength = 0;
             word1PrefixLength <= word1Length;
             word1PrefixLength++) {

            dp[word1PrefixLength][0] = word1PrefixLength;
        }

        // ------------------------------------------------------------
        // INITIALIZE FIRST ROW
        // ------------------------------------------------------------

        // Converting an empty string into a word2 prefix
        // requires inserting every character.
        //
        // Example:
        //
        //     "" -> "abc"
        //
        //     Insert 'a', 'b', 'c'.
        //
        //     Cost = 3
        for (int word2PrefixLength = 0;
             word2PrefixLength <= word2Length;
             word2PrefixLength++) {

            dp[0][word2PrefixLength] = word2PrefixLength;
        }

        // ------------------------------------------------------------
        // FILL THE REMAINING DP TABLE
        // ------------------------------------------------------------

        // Start from prefix length 1 because prefix length 0
        // is already handled by the base cases.
        for (int word1PrefixLength = 1;
             word1PrefixLength <= word1Length;
             word1PrefixLength++) {

            for (int word2PrefixLength = 1;
                 word2PrefixLength <= word2Length;
                 word2PrefixLength++) {

                // ----------------------------------------------------
                // GET CURRENT CHARACTERS
                // ----------------------------------------------------

                // Prefix length is 1-based.
                //
                // Therefore, the character at the end of the
                // current word1 prefix is at index i - 1.
                char word1Character =
                        word1.charAt(word1PrefixLength - 1);

                // The character at the end of the
                // current word2 prefix is at index j - 1.
                char word2Character =
                        word2.charAt(word2PrefixLength - 1);

                // ----------------------------------------------------
                // CASE 1: CHARACTERS MATCH
                // ----------------------------------------------------

                // If both characters are equal,
                // we do not need an additional operation.
                //
                // The answer is the edit distance between
                // the two previous prefixes.
                if (word1Character == word2Character) {

                    dp[word1PrefixLength][word2PrefixLength] =
                            dp[word1PrefixLength - 1]
                              [word2PrefixLength - 1];

                } else {

                    // ------------------------------------------------
                    // CASE 2: DELETE
                    // ------------------------------------------------

                    // Delete the last character of word1's prefix.
                    //
                    // Now we need to convert:
                    //
                    //     word1 prefix of length i - 1
                    //
                    // into:
                    //
                    //     word2 prefix of length j
                    //
                    // Cost:
                    //
                    //     dp[i - 1][j] + 1
                    int deleteCost =
                            dp[word1PrefixLength - 1]
                              [word2PrefixLength] + 1;

                    // ------------------------------------------------
                    // CASE 3: INSERT
                    // ------------------------------------------------

                    // Insert the last character of word2's prefix
                    // into word1.
                    //
                    // Now we need to convert:
                    //
                    //     word1 prefix of length i
                    //
                    // into:
                    //
                    //     word2 prefix of length j - 1
                    //
                    // Cost:
                    //
                    //     dp[i][j - 1] + 1
                    int insertCost =
                            dp[word1PrefixLength]
                              [word2PrefixLength - 1] + 1;

                    // ------------------------------------------------
                    // CASE 4: REPLACE
                    // ------------------------------------------------

                    // Replace the last character of word1's prefix
                    // with the last character of word2's prefix.
                    //
                    // Now we need to convert:
                    //
                    //     word1 prefix of length i - 1
                    //
                    // into:
                    //
                    //     word2 prefix of length j - 1
                    //
                    // Cost:
                    //
                    //     dp[i - 1][j - 1] + 1
                    int replaceCost =
                            dp[word1PrefixLength - 1]
                              [word2PrefixLength - 1] + 1;

                    // ------------------------------------------------
                    // SELECT MINIMUM OPERATION COST
                    // ------------------------------------------------

                    // Choose the operation that results
                    // in the minimum edit distance.
                    dp[word1PrefixLength][word2PrefixLength] =
                            Math.min(
                                    deleteCost,
                                    Math.min(
                                            insertCost,
                                            replaceCost
                                    )
                            );
                }
            }
        }

        // The final cell represents converting the complete
        // word1 into the complete word2.
        return dp[word1Length][word2Length];
    }


    // ================================================================
    // APPROACH 4: BOTTOM-UP DP (SPACE OPTIMIZED)
    // ================================================================

    /**
     * Optimize the 2D DP table into a single 1D array.
     *
     * OBSERVATION:
     *
     * While calculating dp[i][j], we only need:
     *
     *     1. dp[i - 1][j]
     *        -> Previous row, same column.
     *
     *     2. dp[i][j - 1]
     *        -> Current row, previous column.
     *
     *     3. dp[i - 1][j - 1]
     *        -> Previous row, previous column.
     *
     * We do not need the complete DP table.
     *
     * Therefore, we can use a single array:
     *
     *     dp[j] = minimum edit distance for the current row
     *             and the first j characters of word2.
     *
     * BEFORE UPDATING dp[j]:
     *
     *     dp[j] contains dp[i - 1][j].
     *
     *     dp[j - 1] contains dp[i][j - 1],
     *     because it has already been updated in the current row.
     *
     *     previousDiagonal contains dp[i - 1][j - 1].
     *
     * AFTER UPDATING dp[j]:
     *
     *     dp[j] contains dp[i][j].
     *
     * Therefore, we must preserve the old dp[j] value
     * before overwriting it.
     *
     * MATCH:
     *
     *     dp[j] = previousDiagonal
     *
     * MISMATCH:
     *
     *     dp[j] = 1 + min(
     *         dp[j],              // Delete
     *         dp[j - 1],          // Insert
     *         previousDiagonal    // Replace
     *     )
     *
     * TIME COMPLEXITY:
     *
     *     O(m * n)
     *
     * Explanation:
     *
     *     Every cell is processed exactly once.
     *
     * SPACE COMPLEXITY:
     *
     *     O(n)
     *
     * Explanation:
     *
     *     We maintain one array of size n + 1.
     *
     *     No additional DP table is required.
     *
     *     If we swap the two strings so that word2 is the shorter
     *     string, the space complexity becomes:
     *
     *         O(min(m, n))
     *
     *     The edit distance is symmetric:
     *
     *         distance(word1, word2) = distance(word2, word1)
     */
    public int minDistanceSpaceOptimized(String word1, String word2) {

        int word1Length = word1.length();
        int word2Length = word2.length();

        // ------------------------------------------------------------
        // OPTIONAL OPTIMIZATION: KEEP THE DP ARRAY SMALLER
        // ------------------------------------------------------------

        // Edit distance is symmetric:
        //
        //     distance(word1, word2) == distance(word2, word1)
        //
        // Therefore, we can swap the strings if word2 is longer.
        //
        // This ensures that our DP array is based on
        // the shorter string.
        //
        // Final auxiliary space:
        //
        //     O(min(word1Length, word2Length))
        if (word2Length > word1Length) {

            String temporary = word1;
            word1 = word2;
            word2 = temporary;

            word1Length = word1.length();
            word2Length = word2.length();
        }

        // ------------------------------------------------------------
        // CREATE 1D DP ARRAY
        // ------------------------------------------------------------

        // dp[j] stores the edit distance between:
        //
        //     The current prefix of word1
        //
        // and:
        //
        //     The first j characters of word2.
        //
        // Initially, it represents the empty word1 prefix.
        int[] dp = new int[word2Length + 1];

        // ------------------------------------------------------------
        // INITIALIZE FIRST ROW
        // ------------------------------------------------------------

        // Convert an empty word1 prefix into word2's prefix
        // of length j by inserting j characters.
        //
        // Therefore:
        //
        //     dp[j] = j
        for (int word2PrefixLength = 0;
             word2PrefixLength <= word2Length;
             word2PrefixLength++) {

            dp[word2PrefixLength] = word2PrefixLength;
        }

        // ------------------------------------------------------------
        // PROCESS EVERY WORD1 PREFIX
        // ------------------------------------------------------------

        // Each iteration represents a new row in the original 2D DP.
        //
        // word1PrefixLength is the length of the current
        // word1 prefix being processed.
        for (int word1PrefixLength = 1;
             word1PrefixLength <= word1Length;
             word1PrefixLength++) {

            // --------------------------------------------------------
            // PRESERVE THE OLD DP[0]
            // --------------------------------------------------------

            // Before updating the current row:
            //
            //     dp[0] = dp[i - 1][0]
            //
            // This represents deleting all characters
            // from the previous word1 prefix.
            //
            // For the current word1 prefix of length i,
            // converting it into an empty word2 prefix
            // requires i deletions.
            dp[0] = word1PrefixLength;

            // --------------------------------------------------------
            // PREVIOUS DIAGONAL
            // --------------------------------------------------------

            // previousDiagonal initially stores:
            //
            //     dp[i - 1][0]
            //
            // Before updating dp[1], this is the old dp[0].
            //
            // We preserve it because the REPLACE transition
            // requires the previous row's diagonal value.
            int previousDiagonal = word1PrefixLength - 1;

            // --------------------------------------------------------
            // PROCESS WORD2 PREFIXES
            // --------------------------------------------------------

            // Process from left to right.
            //
            // This ensures dp[j - 1] already contains
            // the current row's value.
            for (int word2PrefixLength = 1;
                 word2PrefixLength <= word2Length;
                 word2PrefixLength++) {

                // ----------------------------------------------------
                // PRESERVE VALUE FROM ABOVE
                // ----------------------------------------------------

                // Before updating dp[j]:
                //
                //     dp[j] = dp[i - 1][j]
                //
                // This is the previous row's value.
                //
                // We need to preserve it because it becomes
                // previousDiagonal for the next column.
                int previousRowSameColumn = dp[word2PrefixLength];

                // ----------------------------------------------------
                // GET CURRENT CHARACTERS
                // ----------------------------------------------------

                // The current character in word1's prefix.
                char word1Character =
                        word1.charAt(word1PrefixLength - 1);

                // The current character in word2's prefix.
                char word2Character =
                        word2.charAt(word2PrefixLength - 1);

                // ----------------------------------------------------
                // CASE 1: CHARACTERS MATCH
                // ----------------------------------------------------

                // No operation is required.
                //
                // The current edit distance is the previous
                // diagonal's edit distance.
                if (word1Character == word2Character) {

                    dp[word2PrefixLength] = previousDiagonal;

                } else {

                    // ------------------------------------------------
                    // DELETE
                    // ------------------------------------------------

                    // Delete the current character from word1.
                    //
                    // dp[j] still contains the previous row's value.
                    //
                    // Cost:
                    //
                    //     previousRowSameColumn + 1
                    int deleteCost =
                            previousRowSameColumn + 1;

                    // ------------------------------------------------
                    // INSERT
                    // ------------------------------------------------

                    // Insert the current character from word2.
                    //
                    // dp[j - 1] already contains the current row's
                    // value because we process left to right.
                    //
                    // Cost:
                    //
                    //     dp[j - 1] + 1
                    int insertCost =
                            dp[word2PrefixLength - 1] + 1;

                    // ------------------------------------------------
                    // REPLACE
                    // ------------------------------------------------

                    // Replace the current word1 character
                    // with the current word2 character.
                    //
                    // previousDiagonal contains the previous row's
                    // previous column value.
                    //
                    // Cost:
                    //
                    //     previousDiagonal + 1
                    int replaceCost =
                            previousDiagonal + 1;

                    // ------------------------------------------------
                    // SELECT MINIMUM
                    // ------------------------------------------------

                    // Choose the operation with the minimum cost.
                    dp[word2PrefixLength] =
                            Math.min(
                                    deleteCost,
                                    Math.min(
                                            insertCost,
                                            replaceCost
                                    )
                            );
                }

                // ----------------------------------------------------
                // UPDATE PREVIOUS DIAGONAL
                // ----------------------------------------------------

                // After processing this column:
                //
                // previousDiagonal must become the OLD value
                // of dp[j], not the newly calculated value.
                //
                // This old value is the diagonal required
                // when calculating the next column.
                previousDiagonal = previousRowSameColumn;
            }
        }

        // After processing all word1 characters,
        // dp[word2Length] contains the edit distance
        // between the complete strings.
        return dp[word2Length];
    }
}
















































import java.util.Arrays;

class EditDistance {
    public int minDistance(String s1, String s2) {
        int m = s1.length();
        int n = s2.length();
        int[][] memo = new int[m][n];
        for (int i = 0; i < s1.length(); i++) {
            Arrays.fill(memo[i], -1);
        }
        return helper(s1, s2, 0, 0, memo);
    }

    private int helper(String s1, String s2, int i, int j, int[][] memo) {
        if (memo[i][j] != -1)
            return memo[i][j];
        if (i >= s1.length()) {
            return s2.length() - j;
        }
        if (j >= s2.length()) {
            return s1.length() - i;
        }
        if (s1.charAt(i) == s2.charAt(j)) {
            memo[i][j] = helper(s1, s2, i + 1, j + 1, memo);
        } else {
            int insert = helper(s1, s2, i, j + 1, memo);
            int delete = helper(s1, s2, i + 1, j, memo);
            int replace = helper(s1, s2, i + 1, j + 1, memo);
            memo[i][j] = Math.min(insert, Math.min(delete, replace));
        }
        return memo[i][j];
    }

    // 🧠 Time and Space Complexity:
    // Time: O(m * n)
    // Space: O(m * n) (can be optimized to O(n) with rolling arrays)
    public int minDistance2(String word1, String word2) {
        int m = word1.length();
        int n = word2.length();
        int[][] dp = new int[m + 1][n + 1];

        // Fill base cases
        for (int i = 0; i <= m; i++) {
            dp[i][0] = i; // Deleting all characters from word1
        }
        for (int j = 0; j <= n; j++) {
            dp[0][j] = j; // Inserting all characters into word1
        }

        // Build the table
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1]; // No operation
                } else {
                    dp[i][j] = 1 + Math.min(
                            dp[i - 1][j], // Delete
                            Math.min(dp[i][j - 1], // Insert
                                    dp[i - 1][j - 1]) // Replace
                    );
                }
            }
        }
        return dp[m][n];
    }
}
