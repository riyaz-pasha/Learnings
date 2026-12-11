import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * PROBLEM STATEMENT: Solving Questions With Brainpower (LeetCode 2140)
 * You are given a 0-indexed 2D integer array `questions` where
 * `questions[i] = [points_i, brainpower_i]`.
 * 
 * The array describes the questions of an exam, where you must process the
 * questions in order (starting from question 0) and decide whether to SOLVE
 * or SKIP each question:
 *   - SOLVE question `i`: Earn `points_i` points, but you are forced to skip
 *     the next `brainpower_i` questions (the next question you can consider
 *     is at index `i + brainpower_i + 1`).
 *   - SKIP question `i`: Earn 0 points from question `i`, and move directly to
 *     decision-making on question `i + 1`.
 * 
 * Return the maximum points you can earn for the exam.
 * 
 * Constraints:
 * 1 <= questions.length <= 10^5
 * questions[i].length == 2
 * 1 <= points_i, brainpower_i <= 10^5
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 1. INTERVIEW APPROACH & CLARIFYING QUESTIONS
 * ----------------------------------------------------------------------------
 * In an L4/L5 interview, this problem tests whether you recognize a variable-jump
 * House Robber pattern, handle 64-bit integer overflow, and identify why
 * Right-to-Left (Suffix) Tabulation is far more natural than Left-to-Right DP.
 * 
 * Q: "Can the maximum total score exceed the capacity of a 32-bit signed `int`?"
 * A: CRITICAL SENIOR INSIGHT — 64-BIT INTEGER OVERFLOW:
 *    Look at the upper constraints: `questions.length <= 10^5` and
 *    `points_i <= 10^5`. If `brainpower_i == 1` for every question, we can
 *    solve half of all questions (`5 * 10^4` questions), earning:
 *      `5 * 10^4 * 10^5 = 5 * 10^9` points!
 *    That exceeds `Integer.MAX_VALUE` (`~2.14 * 10^9`), which is why the method
 *    signature returns a 64-bit `long`. Every DP array, memo table, and score
 *    accumulator MUST use `long` rather than `int`.
 * 
 * Q: "Why do we iterate BACKWARD (from `n - 1` down to `0`) in Bottom-Up DP?"
 * A: CRITICAL SENIOR INSIGHT — DEPENDENCY DIRECTION:
 *    At question `i`, your future options depend on `i + 1` (if you skip) and
 *    `i + brainpower_i + 1` (if you solve). Because both dependencies lie
 *    STRICTLY TO THE RIGHT of index `i`, computing `dp[i]` from right to left
 *    guarantees that every future subproblem is already finalized before we
 *    read it!
 *    (By contrast, iterating left-to-right requires "Forward-Push DP", where
 *    index `i` pushes its best score forward onto future indices.)
 * 
 * Q: "Can we optimize memory from O(N) down to O(1) like standard House Robber?"
 * A: No! In standard House Robber (LC 198), the jump distance is fixed at `2`
 *    (`i + 2`), so only 2 rolling variables are needed. Here, `brainpower_i`
 *    varies dynamically per question up to `10^5`, meaning `dp[i]` can jump to
 *    arbitrary future indices across the entire suffix—requiring O(N) storage.
 *
 * ----------------------------------------------------------------------------
 * 2. RESTATING THE PROBLEM & IDENTIFYING THE SOLUTION
 * ----------------------------------------------------------------------------
 * "Define `maxPointsFrom[index]` as the maximum points achievable starting from
 * question `index` through the end of the exam (`totalQuestions - 1`).
 * 
 * - BASE CASE:
 *   For any `index >= totalQuestions`, no questions remain on the exam, so:
 *     `maxPointsFrom[index] = 0`
 * 
 * - RECURRENCE (for `index` from `totalQuestions - 1` down to `0`):
 *   Let `pointsEarned = questions[index][0]` and `cooldownCount = questions[index][1]`.
 *   1. Choice A — SOLVE question `index`:
 *      We collect `pointsEarned` and jump past `cooldownCount` blocked questions
 *      to `nextAvailableIndex = index + cooldownCount + 1`:
 *        `scoreIfSolved = pointsEarned + maxPointsFrom[nextAvailableIndex]`
 *        (where `maxPointsFrom[nextAvailableIndex] = 0` if `nextAvailableIndex >= totalQuestions`).
 *   2. Choice B — SKIP question `index`:
 *      We earn 0 points now and transition directly to `index + 1`:
 *        `scoreIfSkipped = maxPointsFrom[index + 1]`
 * 
 *   Take the better of the two decisions:
 *     `maxPointsFrom[index] = Math.max(scoreIfSolved, scoreIfSkipped)`
 * 
 * The answer for the entire exam is `maxPointsFrom[0]`."
 *
 * ----------------------------------------------------------------------------
 * 3. VISUALIZATION & TRACING (Right-to-Left Suffix Tabulation)
 * ----------------------------------------------------------------------------
 * Example: questions = [[3, 2], [4, 3], [4, 4], [2, 5]]  (totalQuestions = 4)
 * Allocate `dp` of size `totalQuestions + 1 = 5`, where `dp[4] = 0` (end of exam).
 * 
 * Index 3: [points = 2, brainpower = 5]
 *   - nextAvailableIndex = 3 + 5 + 1 = 9 (clamped to 4 -> dp[4] = 0)
 *   - Solve: 2 + dp[4] = 2 + 0 = 2
 *   - Skip:  dp[4] = 0
 *   -> dp[3] = max(2, 0) = 2
 * 
 * Index 2: [points = 4, brainpower = 4]
 *   - nextAvailableIndex = 2 + 4 + 1 = 7 (clamped to 4 -> dp[4] = 0)
 *   - Solve: 4 + dp[4] = 4 + 0 = 4
 *   - Skip:  dp[3] = 2
 *   -> dp[2] = max(4, 2) = 4
 * 
 * Index 1: [points = 4, brainpower = 3]
 *   - nextAvailableIndex = 1 + 3 + 1 = 5 (clamped to 4 -> dp[4] = 0)
 *   - Solve: 4 + dp[4] = 4 + 0 = 4
 *   - Skip:  dp[2] = 4
 *   -> dp[1] = max(4, 4) = 4
 * 
 * Index 0: [points = 3, brainpower = 2]
 *   - nextAvailableIndex = 0 + 2 + 1 = 3 (within bounds -> dp[3] = 2)
 *   - Solve: 3 + dp[3] = 3 + 2 = 5
 *   - Skip:  dp[1] = 4
 *   -> dp[0] = max(5, 4) = 5!
 * 
 * Final DP array: [ 5, 4, 4, 2, 0 ] -> Answer: dp[0] = 5.
 */
public class SolvingQuestionsWithBrainpower {

    /**
     * ========================================================================
     * APPROACH 1: Plain Recursion (Brute Force)
     * ========================================================================
     * Idea: Starting at question `0`, explore both decisions at each index:
     *   1. Solve `questions[currentIndex]` and jump to `currentIndex + brainpower + 1`.
     *   2. Skip `questions[currentIndex]` and advance to `currentIndex + 1`.
     * Return the larger total score.
     * 
     * TIME COMPLEXITY REASONING: O(2^N)
     * - Let `N = questions.length`.
     * - In the worst case (e.g., when `brainpower_i == 1` for every question),
     *   each call at `i` branches into `(i + 1)` and `(i + 2)`, forming a
     *   Fibonacci-like binary recursion tree of depth `N` with O(2^N) total
     *   recursive calls and O(1) arithmetic work per call.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - No auxiliary heap data structures are allocated.
     * - The deepest path skips every question one by one (`0 -> 1 -> ... -> N`),
     *   creating a maximum recursion call stack depth of `N` frames -> O(N) stack space.
     */
    public long mostPointsRecursive(int[][] questions) {
        // Defensive guard for null or empty exam arrays
        if (questions == null || questions.length == 0) {
            return 0L;
        }

        // Begin decision-making at question index 0
        return solveFromQuestionRecursive(questions, 0);
    }

    /**
     * Recursive helper returning the maximum points achievable from
     * `questions[currentIndex ... end]`.
     */
    private long solveFromQuestionRecursive(int[][] questions, int currentIndex) {
        int totalQuestions = questions.length;

        // BASE CASE: Past the last question on the exam; zero additional points can be earned
        if (currentIndex >= totalQuestions) {
            return 0L;
        }

        // Unpack current question's reward and cooldown penalty into descriptive variables
        long pointsEarned = questions[currentIndex][0];
        int skippedQuestionCount = questions[currentIndex][1];

        // Decision 1 (SOLVE): Earn `pointsEarned` and jump past `skippedQuestionCount` questions
        int nextAvailableIndex = currentIndex + skippedQuestionCount + 1;
        long remainingPointsAfterSolving = solveFromQuestionRecursive(questions, nextAvailableIndex);
        long totalScoreIfSolved = pointsEarned + remainingPointsAfterSolving;

        // Decision 2 (SKIP): Earn 0 points now and move directly to the immediately following question
        int immediateNextIndex = currentIndex + 1;
        long totalScoreIfSkipped = solveFromQuestionRecursive(questions, immediateNextIndex);

        // Return whichever choice produces the higher cumulative score
        return Math.max(totalScoreIfSolved, totalScoreIfSkipped);
    }

    /**
     * ========================================================================
     * APPROACH 2: Top-Down Dynamic Programming (Memoization)
     * ========================================================================
     * Idea: Different combinations of solving and skipping earlier questions
     * frequently land on the exact same `currentIndex`. By caching the maximum
     * score from `currentIndex` to the end of the exam in `memoTable[currentIndex]`,
     * each question index is solved at most once.
     * 
     * TIME COMPLEXITY REASONING: O(N)
     * - There are `N` distinct states (`currentIndex` from `0` to `N - 1`).
     * - Thanks to `memoTable`, the body of `solveFromQuestionMemo` executes at
     *   most once per index and returns in O(1) time on all subsequent visits.
     * - Each state performs O(1) work (two recursive lookups, one addition, and
     *   one `Math.max`) -> O(N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - `memoTable` allocates a 1D primitive `long[]` array of size `N` -> O(N) heap space.
     * - The recursion call stack reaches a maximum depth of `N` frames -> O(N) stack space.
     * - Combined auxiliary space is O(N) + O(N) = O(N).
     */
    public long mostPointsMemo(int[][] questions) {
        if (questions == null || questions.length == 0) {
            return 0L;
        }

        int totalQuestions = questions.length;

        // memoTable[i] caches the maximum points achievable from question `i` onward
        long[] memoTable = new long[totalQuestions];

        // Initialize with -1L to mark every index as uncomputed (all valid scores are >= 1)
        Arrays.fill(memoTable, -1L);

        return solveFromQuestionMemo(questions, 0, memoTable);
    }

    /**
     * Top-down memoized helper returning the maximum points from `currentIndex` onward.
     */
    private long solveFromQuestionMemo(int[][] questions, int currentIndex, long[] memoTable) {
        int totalQuestions = questions.length;

        // Base Case: Reached or jumped past the end of the exam
        if (currentIndex >= totalQuestions) {
            return 0L;
        }

        // Cache Hit: Return the already-computed optimal suffix score in O(1) time
        if (memoTable[currentIndex] != -1L) {
            return memoTable[currentIndex];
        }

        long pointsEarned = questions[currentIndex][0];
        int skippedQuestionCount = questions[currentIndex][1];

        // Choice 1: Solve current question and jump to `currentIndex + skippedQuestionCount + 1`
        int nextAvailableIndex = currentIndex + skippedQuestionCount + 1;
        long totalScoreIfSolved = pointsEarned + solveFromQuestionMemo(questions, nextAvailableIndex, memoTable);

        // Choice 2: Skip current question and evaluate `currentIndex + 1`
        long totalScoreIfSkipped = solveFromQuestionMemo(questions, currentIndex + 1, memoTable);

        long bestScoreFromHere = Math.max(totalScoreIfSolved, totalScoreIfSkipped);

        // Store the finalized result in `memoTable` before returning
        memoTable[currentIndex] = bestScoreFromHere;
        return bestScoreFromHere;
    }

    /**
     * ========================================================================
     * APPROACH 3: Bottom-Up Dynamic Programming (Suffix Tabulation — L4/L5 Target)
     * ========================================================================
     * Idea: Eliminate recursion stack overhead (which could risk StackOverflowError
     * in deeply nested JVM configurations at `N = 10^5`) by computing
     * `maxPointsFrom[index]` iteratively from `totalQuestions - 1` down to `0`.
     * 
     * Allocating `maxPointsFrom` with size `totalQuestions + 1` sets
     * `maxPointsFrom[totalQuestions] = 0L` automatically, allowing any out-of-bounds
     * jump index (`>= totalQuestions`) to be clamped cleanly with `Math.min`.
     * 
     * TIME COMPLEXITY REASONING: O(N)
     * - Allocating the `long[]` array takes O(N) time.
     * - The single backward `for` loop executes `N` iterations (`index` from
     *   `N - 1` down to `0`), performing a constant number of O(1) array reads,
     *   additions, and `Math.max` comparisons per iteration -> O(N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - `maxPointsFrom` allocates a single 1D primitive `long[]` array of size
     *   `N + 1` (~800 KB for N = 10^5) -> O(N) heap space.
     * - Unlike Memoization, recursion call stack space is strictly O(1).
     */
    public long mostPointsTabulation(int[][] questions) {
        if (questions == null || questions.length == 0) {
            return 0L;
        }

        int totalQuestions = questions.length;

        // maxPointsFrom[i] = maximum points obtainable from question `i` through `totalQuestions - 1`.
        // Extra sentinel slot `maxPointsFrom[totalQuestions]` stays `0L` by default in Java.
        long[] maxPointsFrom = new long[totalQuestions + 1];

        // Sweep backward from the final question down to question 0
        for (int index = totalQuestions - 1; index >= 0; index--) {
            long pointsEarned = questions[index][0];
            int skippedQuestionCount = questions[index][1];

            // Compute the next solvable index if we solve question `index`.
            // Clamp to `totalQuestions` so any jump past the end reads the 0L sentinel.
            int rawJumpIndex = index + skippedQuestionCount + 1;
            int clampedNextIndex = Math.min(totalQuestions, rawJumpIndex);

            // Option 1 (Solve): Current question points + best suffix score after cooldown
            long scoreIfSolved = pointsEarned + maxPointsFrom[clampedNextIndex];

            // Option 2 (Skip): Inherit best suffix score starting from the very next question
            long scoreIfSkipped = maxPointsFrom[index + 1];

            // Record the optimal decision for index `i`
            maxPointsFrom[index] = Math.max(scoreIfSolved, scoreIfSkipped);
        }

        // Index 0 holds the maximum points achievable across the entire exam
        return maxPointsFrom[0];
    }

    /**
     * ========================================================================
     * APPROACH 4: Forward-Push Left-to-Right DP (Alternative L4/L5 Perspective)
     * ========================================================================
     * Idea: What if an interviewer asks: "Can you solve this moving LEFT-TO-RIGHT
     * (from question `0` to `n - 1`) instead of right-to-left?"
     * 
     * Yes! Define `maxPointsBefore[i]` as the maximum points earned strictly
     * BEFORE arriving at question `i` (ready to make a decision at `i`).
     * At index `i`:
     *   1. If we SKIP question `i`, we arrive at `i + 1` with at least
     *      `maxPointsBefore[i]` points:
     *        `maxPointsBefore[i + 1] = Math.max(maxPointsBefore[i + 1], maxPointsBefore[i])`
     *   2. If we SOLVE question `i`, we earn `pointsEarned` and arrive at
     *      `clampedNextIndex = Math.min(totalQuestions, i + brainpower + 1)` with:
     *        `maxPointsBefore[clampedNextIndex] = Math.max(
     *            maxPointsBefore[clampedNextIndex],
     *            maxPointsBefore[i] + pointsEarned
     *        )`
     * 
     * After processing all `N` questions, `maxPointsBefore[totalQuestions]` holds
     * the maximum score accumulated upon finishing the exam!
     * 
     * TIME COMPLEXITY REASONING: O(N)
     * - Single forward pass of `N` iterations doing O(1) updates per question -> O(N).
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - Allocates a single 1D primitive `long[]` array of size `N + 1` -> O(N).
     */
    public long mostPointsForwardPushDP(int[][] questions) {
        if (questions == null || questions.length == 0) {
            return 0L;
        }

        int totalQuestions = questions.length;

        // maxPointsBefore[i] = max points accumulated upon reaching question `i`
        long[] maxPointsBefore = new long[totalQuestions + 1];

        for (int index = 0; index < totalQuestions; index++) {
            long currentAccumulatedScore = maxPointsBefore[index];
            long pointsEarned = questions[index][0];
            int skippedQuestionCount = questions[index][1];

            // Push 1 (Skip): Carry current score forward to the immediately next question
            int immediateNextIndex = index + 1;
            if (currentAccumulatedScore > maxPointsBefore[immediateNextIndex]) {
                maxPointsBefore[immediateNextIndex] = currentAccumulatedScore;
            }

            // Push 2 (Solve): Add `pointsEarned` and push forward past cooldown questions
            int rawJumpIndex = index + skippedQuestionCount + 1;
            int clampedNextIndex = Math.min(totalQuestions, rawJumpIndex);
            long scoreAfterSolving = currentAccumulatedScore + pointsEarned;

            if (scoreAfterSolving > maxPointsBefore[clampedNextIndex]) {
                maxPointsBefore[clampedNextIndex] = scoreAfterSolving;
            }
        }

        // `maxPointsBefore[totalQuestions]` contains the best score upon completing the exam
        return maxPointsBefore[totalQuestions];
    }

    /**
     * ========================================================================
     * MAIN METHOD FOR TESTING
     * ========================================================================
     */
    public static void main(String[] args) {
        var solver = new SolvingQuestionsWithBrainpower();

        record TestCase(int[][] questions, long expected) {}

        List<TestCase> testCases = Arrays.asList(
            new TestCase(new int[][]{{3, 2}, {4, 3}, {4, 4}, {2, 5}}, 5L),                 // Example 1: solve 0 and 3
            new TestCase(new int[][]{{1, 1}, {2, 2}, {3, 3}, {4, 4}, {5, 5}}, 7L),         // Example 2: solve 1 and 4
            new TestCase(new int[][]{{100, 10}}, 100L),                                     // Single question edge case
            new TestCase(new int[][]{{10, 1}, {10, 1}, {10, 1}, {10, 1}}, 20L),             // Alternating House-Robber pattern
            new TestCase(new int[][]{{100000, 1}, {100000, 1}, {100000, 1}}, 200000L),      // High point values
            new TestCase(new int[][]{{21, 5}, {92, 3}, {74, 2}, {39, 4}, {58, 2}, {5, 5}, {49, 4}, {65, 3}}, 157L)
        );

        int caseNum = 1;
        for (TestCase tc : testCases) {
            System.out.println("---- Test Case " + caseNum++ + " ----");
            System.out.println("Questions : " + Arrays.deepToString(tc.questions));
            System.out.println("Expected  : " + tc.expected);

            // Guard plain recursion against exponential O(2^N) blowup on larger inputs
            if (tc.questions.length <= 20) {
                System.out.println("Recursive (Brute)  : " + solver.mostPointsRecursive(tc.questions));
            } else {
                System.out.println("Recursive (Brute)  : Skipped (Exponential O(2^N) for N > 20)");
            }

            System.out.println("Memoization        : " + solver.mostPointsMemo(tc.questions));
            System.out.println("Tabulation (Suffix): " + solver.mostPointsTabulation(tc.questions));
            System.out.println("Forward-Push DP    : " + solver.mostPointsForwardPushDP(tc.questions));
            System.out.println();
        }
    }
}








































import java.util.Arrays;

public class SolvingQuestionsWithBrainpower {

    /*
     * LeetCode 2140: Solving Questions With Brainpower
     *
     * At every question, we have two choices:
     *
     * 1. Solve the question:
     *      Earn points.
     *      Skip the next brainpower questions.
     *
     * 2. Skip the question:
     *      Earn nothing.
     *      Move to the next question.
     *
     * The objective is to maximize total points.
     *
     * Pattern:
     *      Dynamic Programming
     *      Take or Skip
     *      Suffix DP
     *
     * Recommended:
     *      Bottom-up tabulation
     *
     * Time Complexity:  O(n)
     * Space Complexity: O(n)
     */


    // ============================================================
    // APPROACH 1: PURE RECURSION
    // ============================================================
    //
    // STATE:
    //
    // solve(questionIndex)
    //
    // Returns the maximum points obtainable starting
    // from questionIndex and continuing to the end.
    //
    // CHOICE 1: SOLVE
    //
    // Earn points from current question.
    //
    // If brainpower = 2, the next two questions cannot
    // be solved, so the next decision is at index:
    //
    // questionIndex + 2 + 1
    //
    // General formula:
    //
    // nextQuestionIndex = questionIndex + brainpower + 1
    //
    // CHOICE 2: SKIP
    //
    // Move to the next question:
    //
    // questionIndex + 1
    //
    // TRANSITION:
    //
    // max(
    //     points + solve(nextQuestionIndex),
    //     solve(questionIndex + 1)
    // )
    //
    // BASE CASE:
    //
    // If questionIndex >= n, no questions remain.
    // Return 0.
    //
    // Time Complexity:  O(2^n) worst case
    // Space Complexity: O(n) recursion stack

    public static long mostPointsRecursion(int[][] questions) {

        return solveRecursion(questions, 0);
    }

    private static long solveRecursion(
            int[][] questions,
            int questionIndex) {

        int numberOfQuestions = questions.length;

        // No questions remain.
        if (questionIndex >= numberOfQuestions) {
            return 0;
        }

        int questionPoints = questions[questionIndex][0];

        int brainpowerRequired = questions[questionIndex][1];


        // --------------------------------------------------------
        // CHOICE 1: SOLVE THE CURRENT QUESTION
        // --------------------------------------------------------
        //
        // We earn the current question's points.
        //
        // Then we skip the next brainpowerRequired questions.
        //
        // The next decision is:
        //
        // questionIndex + brainpowerRequired + 1

        int nextQuestionAfterSolving =
                questionIndex + brainpowerRequired + 1;

        long solveCurrentQuestion =
                questionPoints
                + solveRecursion(
                        questions,
                        nextQuestionAfterSolving
                );


        // --------------------------------------------------------
        // CHOICE 2: SKIP THE CURRENT QUESTION
        // --------------------------------------------------------
        //
        // We earn no points from this question.
        //
        // We are allowed to decide about the next question.

        long skipCurrentQuestion =
                solveRecursion(
                        questions,
                        questionIndex + 1
                );


        // Choose whichever decision gives us more points.
        return Math.max(
                solveCurrentQuestion,
                skipCurrentQuestion
        );
    }


    // ============================================================
    // APPROACH 2: TOP-DOWN MEMOIZATION
    // ============================================================
    //
    // Time Complexity:  O(n)
    // Space Complexity: O(n) memo + O(n) recursion stack
    //
    // The recursive state is only questionIndex.
    //
    // There are n possible question indices.
    //
    // memo[i] = maximum points obtainable starting from question i.
    //
    // Each state is computed only once.
    //
    // We use -1 to represent an uncomputed state.
    //
    // Since the maximum score is non-negative,
    // -1 is a safe sentinel.

    public static long mostPointsMemoization(int[][] questions) {

        int numberOfQuestions = questions.length;

        long[] memo = new long[numberOfQuestions];

        Arrays.fill(memo, -1);

        return solveMemoization(
                questions,
                0,
                memo
        );
    }

    private static long solveMemoization(
            int[][] questions,
            int questionIndex,
            long[] memo) {

        int numberOfQuestions = questions.length;

        // No questions remain.
        if (questionIndex >= numberOfQuestions) {
            return 0;
        }

        // Return the previously computed result.
        if (memo[questionIndex] != -1) {
            return memo[questionIndex];
        }

        int questionPoints = questions[questionIndex][0];

        int brainpowerRequired = questions[questionIndex][1];


        // Choice 1: Solve current question.
        int nextQuestionAfterSolving =
                questionIndex + brainpowerRequired + 1;

        long solveCurrentQuestion =
                questionPoints
                + solveMemoization(
                        questions,
                        nextQuestionAfterSolving,
                        memo
                );


        // Choice 2: Skip current question.
        long skipCurrentQuestion =
                solveMemoization(
                        questions,
                        questionIndex + 1,
                        memo
                );


        // Store the optimal result for this state.
        memo[questionIndex] = Math.max(
                solveCurrentQuestion,
                skipCurrentQuestion
        );

        return memo[questionIndex];
    }


    // ============================================================
    // APPROACH 3: BOTTOM-UP TABULATION
    // ============================================================
    //
    // Time Complexity:  O(n)
    // Space Complexity: O(n)
    //
    // STATE:
    //
    // dp[i] = maximum points obtainable starting from
    //         question i and continuing to the end.
    //
    // BASE CASE:
    //
    // dp[n] = 0
    //
    // No questions remain, so no more points can be earned.
    //
    // TRANSITION:
    //
    // Solve:
    //
    // points[i] + dp[i + brainpower[i] + 1]
    //
    // Skip:
    //
    // dp[i + 1]
    //
    // Therefore:
    //
    // dp[i] = max(solve, skip)
    //
    // ITERATION ORDER:
    //
    // We process from right to left.
    //
    // Why?
    //
    // dp[i] depends on dp[i + 1] and possibly
    // dp[i + brainpower[i] + 1].
    //
    // Both are future states, so they must be computed first.

    public static long mostPointsTabulation(int[][] questions) {

        int numberOfQuestions = questions.length;

        // dp has one extra position for the base case.
        //
        // dp[numberOfQuestions] = 0
        //
        // Java initializes it to 0 automatically.

        long[] dp = new long[numberOfQuestions + 1];


        // Process questions from right to left.
        for (int questionIndex = numberOfQuestions - 1;
             questionIndex >= 0;
             questionIndex--) {

            int questionPoints = questions[questionIndex][0];

            int brainpowerRequired = questions[questionIndex][1];


            // ----------------------------------------------------
            // CHOICE 1: SOLVE THE CURRENT QUESTION
            // ----------------------------------------------------
            //
            // After solving, skip brainpowerRequired questions.
            //
            // The next decision index is:
            //
            // questionIndex + brainpowerRequired + 1

            int nextQuestionAfterSolving =
                    questionIndex + brainpowerRequired + 1;


            // If the jump exceeds n, no questions remain.
            //
            // We clamp the index to n because dp[n] is the
            // base state representing the end of the exam.

            int safeNextQuestionIndex = Math.min(
                    nextQuestionAfterSolving,
                    numberOfQuestions
            );

            long solveCurrentQuestion =
                    questionPoints
                    + dp[safeNextQuestionIndex];


            // ----------------------------------------------------
            // CHOICE 2: SKIP THE CURRENT QUESTION
            // ----------------------------------------------------
            //
            // Move to the next question without earning points.

            long skipCurrentQuestion =
                    dp[questionIndex + 1];


            // ----------------------------------------------------
            // OPTIMAL DECISION
            // ----------------------------------------------------

            dp[questionIndex] = Math.max(
                    solveCurrentQuestion,
                    skipCurrentQuestion
            );
        }

        // dp[0] represents the maximum points obtainable
        // when starting the exam from question 0.
        return dp[0];
    }


    // ============================================================
    // MAIN METHOD FOR LOCAL TESTING
    // ============================================================

    public static void main(String[] args) {

        int[][] firstExample = {
                {3, 2},
                {4, 3},
                {4, 4},
                {2, 5}
        };

        System.out.println(
                mostPointsTabulation(firstExample)
        ); // 5


        int[][] secondExample = {
                {1, 1},
                {2, 2},
                {3, 3},
                {4, 4},
                {5, 5}
        };

        System.out.println(
                mostPointsTabulation(secondExample)
        ); // 7


        int[][] thirdExample = {
                {100000, 0},
                {1, 1},
                {100000, 0}
        };

        System.out.println(
                mostPointsTabulation(thirdExample)
        ); // 200000
    }
}



















































import java.util.Arrays;

class SolveQuestionsWithBrainPower {

    public long mostPoints(int[][] questions) {
        int n = questions.length;
        long[] memo = new long[n];
        Arrays.fill(memo, -1);
        return helper(questions, 0, memo);
    }

    private long helper(int[][] questions, int i, long[] memo) {
        if (i >= questions.length) {
            return 0;
        }
        if (memo[i] != -1) {
            return memo[i];
        }
        long solve = questions[i][0] + helper(questions, i + questions[i][1] + 1, memo);
        long skip = helper(questions, i + 1, memo);
        memo[i] = Math.max(solve, skip);
        return memo[i];
    }

}

class SolveQuestionsWithBrainPower2 {

    public long mostPoints(int[][] questions) {
        int n = questions.length;
        long[] dp = new long[n + questions[n - 1][1] + 1];
        long pick, skip;
        long prev;
        for (int i = n - 1; i >= 0; i--) {
            prev = ((i + questions[i][1] + 1) < n) ? dp[i + questions[i][1] + 1] : 0;
            pick = questions[i][0] + prev;
            skip = dp[i + 1];
            dp[i] = Math.max(pick, skip);
        }
        return dp[0];
    }

    // Time: O(n), where n = number of questions
    // Space: O(n)
    public long mostPoints2(int[][] questions) {
        int n = questions.length;
        long[] dp = new long[n + 1];

        for (int i = n - 1; i >= 0; i--) {
            int next = i + questions[i][1] + 1;
            long solve = questions[i][0] + (next < n ? dp[next] : 0);
            long skip = dp[i + 1];
            dp[i] = Math.max(solve, skip);
        }

        return dp[0];
    }

    // questions = {{3,2},{4,3},{4,4},{2,1}}

    // dp array of size 5: [0, 0, 0, 0, 0]
    // dp[i] = max points starting from question i

    // Loop from i = n - 1 down to 0
    // i = 3 (last question: {2,1})
    //   points = questions[3][0] = 2
    //   skip = questions[3][1] = 1
    //   next = i + skip + 1 = 3 + 1 + 1 = 5

    //   Option 1: solve the current question (question 3)
    //     solve = points + (next < n ? dp[next] : 0)
    //     solve = 2 + (5 < 4 ? dp[5] : 0) = 2 + 0 = 2 (since 5 is not < 4, dp[5] is out of bounds, so it's 0)

    //   Option 2: skip the current question (question 3)
    //     skipQ = dp[i + 1] = dp[3 + 1] = dp[4] = 0

    //   Take the max of both options
    //   dp[3] = Math.max(solve, skipQ) = Math.max(2, 0) = 2
    //   dp array: [0, 0, 0, 2, 0]

    // i = 2 (question: {4,4})
    //   points = questions[2][0] = 4
    //   skip = questions[2][1] = 4
    //   next = i + skip + 1 = 2 + 4 + 1 = 7

    //   Option 1: solve the current question (question 2)
    //     solve = points + (next < n ? dp[next] : 0)
    //     solve = 4 + (7 < 4 ? dp[7] : 0) = 4 + 0 = 4

    //   Option 2: skip the current question (question 2)
    //     skipQ = dp[i + 1] = dp[2 + 1] = dp[3] = 2

    //   Take the max of both options
    //   dp[2] = Math.max(solve, skipQ) = Math.max(4, 2) = 4
    //   dp array: [0, 0, 4, 2, 0]

    // i = 1 (question: {4,3})
    //   points = questions[1][0] = 4
    //   skip = questions[1][1] = 3
    //   next = i + skip + 1 = 1 + 3 + 1 = 5

    //   Option 1: solve the current question (question 1)
    //     solve = points + (next < n ? dp[next] : 0)
    //     solve = 4 + (5 < 4 ? dp[5] : 0) = 4 + 0 = 4

    //   Option 2: skip the current question (question 1)
    //     skipQ = dp[i + 1] = dp[1 + 1] = dp[2] = 4

    //   Take the max of both options
    //   dp[1] = Math.max(solve, skipQ) = Math.max(4, 4) = 4
    //   dp array: [0, 4, 4, 2, 0]

    // i = 0 (question: {3,2})
    //   points = questions[0][0] = 3
    //   skip = questions[0][1] = 2
    //   next = i + skip + 1 = 0 + 2 + 1 = 3

    //   Option 1: solve the current question (question 0)
    //     solve = points + (next < n ? dp[next] : 0)
    //     solve = 3 + (3 < 4 ? dp[3] : 0) = 3 + dp[3] = 3 + 2 = 5

    //   Option 2: skip the current question (question 0)
    //     skipQ = dp[i + 1] = dp[0 + 1] = dp[1] = 4

    //   Take the max of both options
    //   dp[0] = Math.max(solve, skipQ) = Math.max(5, 4) = 5
    //   dp array: [5, 4, 4, 2, 0]

}
