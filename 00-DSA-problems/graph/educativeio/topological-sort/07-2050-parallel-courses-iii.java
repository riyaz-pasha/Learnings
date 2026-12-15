import java.util.*;
import java.util.stream.IntStream;

/**
 * ============================================================================
 * PARALLEL COURSES III (LeetCode 2050)
 * ============================================================================
 * 
 * STATEMENT:
 * You are tasked with determining the minimum time required to complete a set 
 * of 'n' courses, labeled from 1 to n. 
 * You are given a 2D array 'relations' where relations[j] = [prevCourse, nextCourse], 
 * meaning prevCourse must be completed before nextCourse.
 * You are also given an array 'time', where time[i] specifies the number of 
 * months required to complete the course labeled i + 1.
 * You can take multiple courses simultaneously if prerequisites are met.
 * Calculate the minimum months needed to finish all courses.
 * Note: The graph is guaranteed to be a Directed Acyclic Graph (DAG).
 * 
 * ----------------------------------------------------------------------------
 * RESTATING THE PROBLEM:
 * We need to find the "Critical Path" in a network of tasks. Since we can run 
 * tasks in parallel, the total time to finish all tasks isn't the sum of all 
 * task times, but rather the length of the *longest path* through the dependency 
 * graph. The longest path dictates the minimum time required because we cannot 
 * finish the final task until its longest chain of prerequisites is fully complete.
 * 
 * ----------------------------------------------------------------------------
 * CLARIFYING QUESTIONS FOR THE INTERVIEWER (4-10):
 * 1. Q: What if the 'relations' array is empty?
 *    A: Then all courses can be taken simultaneously, and the answer is simply 
 *       the maximum value in the 'time' array.
 * 2. Q: Are there multiple independent components (disconnected courses)?
 *    A: Yes, we must evaluate all courses, as the answer will be the maximum 
 *       completion time across any independent sub-graphs.
 * 3. Q: Is there a risk of a cycle in the prerequisites?
 *    A: No, the problem explicitly guarantees it will be a Directed Acyclic Graph.
 * 4. Q: Can the time for a course be zero?
 *    A: The constraints specify time[i] >= 1, so every course takes at least 1 month.
 * 5. Q: With 'n' up to 50,000, can the total time exceed a 32-bit integer?
 *    A: 50,000 courses taking 10,000 months sequentially would take 500,000,000 
 *       months, which easily fits within a standard signed 32-bit int (max ~2.1B).
 * 6. Q: Can the recursion depth of DFS cause a StackOverflow for n = 50,000?
 *    A: In Java, a deep chain of 50,000 nodes might trigger a StackOverflowError. 
 *       Therefore, an iterative BFS (Kahn's) is safer for production systems.
 * 
 * ----------------------------------------------------------------------------
 * HOW TO APPROACH THIS PROBLEM IN INTERVIEWS:
 * 1. Acknowledge the core concept aloud: "This is a Longest Path / Critical Path 
 *    problem on a Directed Acyclic Graph (DAG)."
 * 2. Compare with previous topological sort problems: "Unlike basic Topological Sort 
 *    where we just count levels (unweighted edges), here edges/nodes have weights. 
 *    We must maintain a tracking array of the maximum time taken to reach the end 
 *    of each course."
 * 3. Discuss BFS (Kahn's): 
 *    We propagate the maximum time from prerequisites to dependent courses.
 *    completionTime[next] = max(completionTime[next], completionTime[curr] + time[next])
 * 4. Discuss DFS + Memoization:
 *    The max time to complete a course is its own time plus the max time of all 
 *    its subsequent paths.
 * 5. Provide Time/Space complexity upfront (both are O(V + E)). Mention the Java 
 *    StackOverflow edge-case for DFS, demonstrating deep language expertise.
 * 
 * ============================================================================
 */
public class ParallelCoursesIII {

    /**
     * ========================================================================
     * SOLUTION 1: KAHN'S ALGORITHM (Iterative BFS - Recommended)
     * ========================================================================
     * 
     * IDEA & INTUITION:
     * We keep an array `maxTime` where `maxTime[i]` stores the earliest possible 
     * month we can finish course `i`.
     * 
     * 1. If a course has no prerequisites, its earliest finish time is just its 
     *    own duration. We add it to our BFS queue.
     * 2. As we process a course, we "unlock" its dependents. Because a dependent 
     *    course cannot START until ALL its prerequisites FINISH, the dependent 
     *    course's finish time must be updated to the maximum incoming path.
     *    formula: maxTime[next] = Math.max(maxTime[next], maxTime[curr] + time[next-1])
     * 3. Once a dependent course's in-degree hits 0, ALL its prerequisites have 
     *    been evaluated, meaning its `maxTime` is completely accurate. We then 
     *    push it to the queue.
     * 
     * VISUAL TRACING & BREAKDOWN:
     * n = 3, relations = [[1,3], [2,3]], time = [3, 2, 5]
     * 
     * Graph:
     * [1] (takes 3) ----> [3] (takes 5)
     * [2] (takes 2) ----> [3]
     * 
     * Initial States:
     * In-Degrees: [1]=0, [2]=0, [3]=2
     * maxTime:    [0, 3, 2, 0] (Courses 1 and 2 only take their own time)
     * Queue:      [1, 2]
     * 
     * Step 1: Pop 1.
     * - Evaluate neighbor 3: maxTime[3] = max(0, maxTime[1] + time[3-1]) 
     *                                   = max(0, 3 + 5) = 8.
     * - Reduce In-Degree[3] to 1.
     * 
     * Step 2: Pop 2.
     * - Evaluate neighbor 3: maxTime[3] = max(8, maxTime[2] + time[3-1]) 
     *                                   = max(8, 2 + 5) = 8.
     * - Reduce In-Degree[3] to 0. Add 3 to Queue.
     * 
     * Step 3: Pop 3. No neighbors.
     * 
     * Result: The answer is the absolute maximum in maxTime -> 8.
     * 
     * COMPLEXITY:
     * Time Complexity: O(V + E) or O(n + relations.length). We process every node 
     * and every edge exactly once.
     * Space Complexity: O(V + E). Adjacency list takes O(V + E), inDegree and 
     * maxTime arrays take O(V), Queue takes O(V).
     */
    public int minimumTimeBFS(int n, int[][] relations, int[] time) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i <= n; i++) {
            adj.add(new ArrayList<>());
        }
        
        int[] inDegree = new int[n + 1];
        
        // Build graph
        for (int[] relation : relations) {
            int prev = relation[0];
            int next = relation[1];
            adj.get(prev).add(next);
            inDegree[next]++;
        }
        
        Queue<Integer> queue = new LinkedList<>();
        int[] maxTime = new int[n + 1]; // Tracks completion time for each course
        
        // Initialize base courses
        for (int i = 1; i <= n; i++) {
            if (inDegree[i] == 0) {
                queue.offer(i);
                maxTime[i] = time[i - 1]; 
            }
        }
        
        // Process graph
        while (!queue.isEmpty()) {
            int currentCourse = queue.poll();
            
            for (int nextCourse : adj.get(currentCourse)) {
                // The time to complete the next course is the max of its current 
                // calculated time, OR the time it takes for this prerequisite path 
                // to finish + the next course's own time.
                maxTime[nextCourse] = Math.max(
                    maxTime[nextCourse], 
                    maxTime[currentCourse] + time[nextCourse - 1]
                );
                
                inDegree[nextCourse]--;
                if (inDegree[nextCourse] == 0) {
                    queue.offer(nextCourse);
                }
            }
        }
        
        // The answer is the time taken by the course that finishes absolutely last
        int totalMinimumMonths = 0;
        for (int t : maxTime) {
            totalMinimumMonths = Math.max(totalMinimumMonths, t);
        }
        
        return totalMinimumMonths;
    }

    /**
     * ========================================================================
     * SOLUTION 2: DFS WITH MEMOIZATION (Longest Path Extraction)
     * ========================================================================
     * 
     * IDEA & INTUITION:
     * Instead of pushing times forward like in BFS, we can pull times backward 
     * using DFS. 
     * The total time required from any specific course `u` to the very end of 
     * its dependency chain is:
     * dfs(u) = time[u] + MAX(dfs(v) for all v that depend on u)
     * 
     * We calculate this recursively and cache (memoize) the results in an array. 
     * We query all nodes from 1 to n, and return the absolute maximum result.
     * 
     * COMPLEXITY:
     * Time Complexity: O(V + E) - Each node and its edges are computed exactly once.
     * Space Complexity: O(V + E) - For graph representation + O(V) for Memoization 
     * array + O(V) for the Call Stack. (Note: May StackOverflow on massive chains).
     */
    public int minimumTimeDFS(int n, int[][] relations, int[] time) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i <= n; i++) {
            adj.add(new ArrayList<>());
        }
        
        for (int[] relation : relations) {
            adj.get(relation[0]).add(relation[1]);
        }
        
        int[] memo = new int[n + 1];
        int maxMonths = 0;
        
        // Check Longest Path starting from every node (memoization prevents repeated work)
        for (int i = 1; i <= n; i++) {
            maxMonths = Math.max(maxMonths, dfs(i, adj, time, memo));
        }
        
        return maxMonths;
    }
    
    private int dfs(int node, List<List<Integer>> adj, int[] time, int[] memo) {
        // Return cached result if already computed
        if (memo[node] != 0) {
            return memo[node];
        }
        
        int maxChildPath = 0;
        
        // Find the longest path among all dependents
        for (int nextNode : adj.get(node)) {
            maxChildPath = Math.max(maxChildPath, dfs(nextNode, adj, time, memo));
        }
        
        // The total time from this node onward is its own time + the longest subsequent path
        memo[node] = time[node - 1] + maxChildPath;
        
        return memo[node];
    }

    /**
     * ========================================================================
     * MAIN METHOD & TESTING (Using modern Java Records & Streams)
     * ========================================================================
     */
    
    record TestCase(int n, int[][] relations, int[] time, int expected, String description) {}

    public static void main(String[] args) {
        ParallelCoursesIII solver = new ParallelCoursesIII();

        var testCases = List.of(
            new TestCase(
                3, 
                new int[][]{{1, 3}, {2, 3}}, 
                new int[]{3, 2, 5},
                8, 
                "Standard Parallel Merge (1 and 2 -> 3)"
            ),
            new TestCase(
                5, 
                new int[][]{{1, 5}, {2, 5}, {3, 5}, {3, 4}, {4, 5}}, 
                new int[]{1, 2, 3, 4, 5},
                12, 
                "Complex branching with critical path (3 -> 4 -> 5)"
            ),
            new TestCase(
                4, 
                new int[][]{}, 
                new int[]{10, 20, 30, 40},
                40, 
                "No Dependencies (All taken simultaneously)"
            ),
            new TestCase(
                4, 
                new int[][]{{1, 2}, {2, 3}, {3, 4}}, 
                new int[]{1, 1, 1, 1},
                4, 
                "Strict Sequential Chain"
            )
        );

        System.out.println("Running test cases for Parallel Courses III...");
        System.out.println("-".repeat(75));

        IntStream.range(0, testCases.size()).forEach(i -> {
            var tc = testCases.get(i);
            
            int resBFS = solver.minimumTimeBFS(tc.n(), tc.relations(), tc.time());
            int resDFS = solver.minimumTimeDFS(tc.n(), tc.relations(), tc.time());
            
            boolean bfsPassed = (resBFS == tc.expected());
            boolean dfsPassed = (resDFS == tc.expected());
            
            System.out.printf("Test Case %d: %s\n", i + 1, tc.description());
            System.out.printf("Expected: %d | BFS Result: %d | DFS Result: %d\n", 
                              tc.expected(), resBFS, resDFS);
            System.out.printf("BFS Status: %s | DFS Status: %s\n", 
                              bfsPassed ? "✅ PASSED" : "❌ FAILED", 
                              dfsPassed ? "✅ PASSED" : "❌ FAILED");
            System.out.println("-".repeat(75));
        });
    }
}









































/*
 * LeetCode 2050 - Parallel Courses III
 *
 * Difficulty: Hard
 *
 * ========================================================================
 * PROBLEM STATEMENT
 * ========================================================================
 *
 * We are given:
 *
 *     n
 *         Number of courses, labeled from 1 to n.
 *
 *     relations
 *         relations[i] = [u, v]
 *
 *         Course u must be completed before course v can start.
 *
 *     time
 *         time[i] = Number of months required to complete course i + 1.
 *
 * RULES:
 *
 *     1. A course can start as soon as all its prerequisites are completed.
 *
 *     2. Any number of courses can be taken simultaneously.
 *
 *     3. A course can only be started after all its prerequisites finish.
 *
 * Return the minimum number of months required to complete every course.
 *
 * The graph is guaranteed to be a Directed Acyclic Graph (DAG).
 *
 *
 * CONSTRAINTS:
 *
 *     1 <= n <= 50,000
 *     0 <= relations.length <= 50,000
 *     1 <= time[i] <= 10,000
 *
 *
 * ========================================================================
 * 1. UNDERSTANDING THE PROBLEM
 * ========================================================================
 *
 * The most important thing to understand:
 *
 *     COURSES CAN RUN IN PARALLEL.
 *
 * We are NOT required to complete courses one after another.
 *
 * We only need to respect prerequisite dependencies.
 *
 *
 * EXAMPLE 1:
 *
 *     n = 3
 *
 *     relations = [
 *         [1, 3],
 *         [2, 3]
 *     ]
 *
 *     time = [3, 2, 5]
 *
 * Dependencies:
 *
 *         1 ----\
 *                \
 *                 3
 *                /
 *         2 ----/
 *
 * Course durations:
 *
 *     Course 1 = 3 months
 *     Course 2 = 2 months
 *     Course 3 = 5 months
 *
 * Course 1 and Course 2 have no prerequisites.
 *
 * Therefore, both can start at month 0.
 *
 * Timeline:
 *
 *     Month 0:
 *         Start Course 1 and Course 2.
 *
 *     Month 2:
 *         Course 2 finishes.
 *
 *     Month 3:
 *         Course 1 finishes.
 *
 *     Month 3:
 *         Both prerequisites of Course 3 are now complete.
 *         Start Course 3.
 *
 *     Month 8:
 *         Course 3 finishes.
 *
 * Total = 8 months.
 *
 * Answer = 8.
 *
 * Notice:
 *
 *     3 + 2 + 5 = 10
 *
 * But the answer is NOT 10 because Course 1 and Course 2 run in parallel.
 *
 *
 * EXAMPLE 2:
 *
 *     n = 5
 *
 *     relations = [
 *         [1, 5],
 *         [2, 5],
 *         [3, 5],
 *         [3, 4],
 *         [4, 5]
 *     ]
 *
 *     time = [1, 2, 3, 4, 5]
 *
 * Dependencies:
 *
 *         1 --------\
 *                    \
 *         2 ----------> 5
 *                    /
 *         3 ---> 4 -/
 *
 * Course durations:
 *
 *     Course 1 = 1
 *     Course 2 = 2
 *     Course 3 = 3
 *     Course 4 = 4
 *     Course 5 = 5
 *
 * We can start Courses 1, 2, and 3 at month 0.
 *
 * Timeline:
 *
 *     Month 0:
 *         Start Courses 1, 2, and 3.
 *
 *     Month 1:
 *         Course 1 finishes.
 *
 *     Month 2:
 *         Course 2 finishes.
 *
 *     Month 3:
 *         Course 3 finishes.
 *         Course 4 can start.
 *
 *     Month 7:
 *         Course 4 finishes.
 *
 *         All prerequisites of Course 5 are now complete:
 *
 *             Course 1 -> Finished at month 1
 *             Course 2 -> Finished at month 2
 *             Course 3 -> Finished at month 3
 *             Course 4 -> Finished at month 7
 *
 *         Course 5 can start at month 7.
 *
 *     Month 12:
 *         Course 5 finishes.
 *
 * Answer = 12.
 *
 *
 * ========================================================================
 * 2. GRAPH MODELING
 * ========================================================================
 *
 * This problem is a DIRECTED ACYCLIC GRAPH (DAG) problem.
 *
 * Model it as:
 *
 *     Vertex = Course
 *
 *     Directed edge u -> v:
 *
 *         Course u must finish before Course v can start.
 *
 *     Vertex weight = Duration of that course.
 *
 * Example:
 *
 *     relations = [
 *         [1, 3],
 *         [2, 3]
 *     ]
 *
 * Graph:
 *
 *         1 ----\
 *                \
 *                 3
 *                /
 *         2 ----/
 *
 * We need to calculate the minimum overall completion time.
 *
 * In graph terminology, this is the:
 *
 *     WEIGHTED LONGEST PATH PROBLEM IN A DAG.
 *
 * More specifically, it is the critical path / project scheduling problem.
 *
 *
 * ========================================================================
 * 3. THE MOST IMPORTANT OBSERVATION - MAX, NOT SUM
 * ========================================================================
 *
 * Consider a course that has multiple prerequisites.
 *
 *     1 ----\
 *            \
 *     2 ------> 4
 *            /
 *     3 ----/
 *
 * Suppose:
 *
 *     Course 1 takes 4 months.
 *     Course 2 takes 2 months.
 *     Course 3 takes 5 months.
 *     Course 4 takes 3 months.
 *
 * All three prerequisite courses can start at month 0.
 *
 * They finish at:
 *
 *     Course 1 -> Month 4
 *     Course 2 -> Month 2
 *     Course 3 -> Month 5
 *
 * When can Course 4 start?
 *
 * It must wait until ALL prerequisites are completed.
 *
 * Therefore:
 *
 *     earliestStart[4] = max(4, 2, 5)
 *
 *                     = 5
 *
 * Course 4 takes 3 months.
 *
 * Therefore:
 *
 *     earliestFinish[4] = 5 + 3
 *
 *                      = 8
 *
 * IMPORTANT:
 *
 * We take the MAXIMUM completion time among prerequisites.
 *
 * We do NOT add all prerequisite durations.
 *
 * Why?
 *
 * Because prerequisites can be completed simultaneously.
 *
 *
 * ========================================================================
 * 4. CORE FORMULA - EARLIEST START AND FINISH TIMES
 * ========================================================================
 *
 * For every course u, maintain:
 *
 *     earliestStart[u]
 *
 *         The earliest month at which course u can start.
 *
 *     earliestFinish[u]
 *
 *         The earliest month at which course u can finish.
 *
 *
 * FORMULA 1: EARLIEST START
 *
 *     earliestStart[u] =
 *
 *         max(
 *             earliestFinish[p]
 *             for every prerequisite p of u
 *         )
 *
 * If a course has no prerequisites:
 *
 *     earliestStart[u] = 0
 *
 *
 * FORMULA 2: EARLIEST FINISH
 *
 *     earliestFinish[u] =
 *
 *         earliestStart[u] + time[u]
 *
 *
 * COMBINING BOTH:
 *
 *     earliestFinish[u] =
 *
 *         max(earliestFinish[p]) + time[u]
 *
 *         for every prerequisite p of u.
 *
 *
 * WHAT IS THE FINAL ANSWER?
 *
 * We need to complete all courses.
 *
 * Different courses may finish at different times.
 *
 * Therefore:
 *
 *     answer = max(earliestFinish[u])
 *
 * This is the overall project completion time.
 *
 *
 * ========================================================================
 * 5. WHY DO WE NEED TOPOLOGICAL SORT?
 * ========================================================================
 *
 * Consider:
 *
 *     1 -> 3 -> 5
 *     2 -> 4 -> 5
 *
 * To calculate the earliest finish time of Course 5, we need the
 * completion times of Courses 3 and 4.
 *
 * To calculate Course 3's completion time, we need Course 1.
 *
 * To calculate Course 4's completion time, we need Course 2.
 *
 * Therefore, dependencies must be processed before the courses
 * that depend on them.
 *
 * This is exactly what TOPOLOGICAL SORT guarantees.
 *
 * In a topological ordering:
 *
 *     For every directed edge u -> v:
 *
 *         u appears before v.
 *
 * Example valid topological ordering:
 *
 *     1, 2, 3, 4, 5
 *
 * Another valid ordering might be:
 *
 *     2, 1, 4, 3, 5
 *
 * Both respect the dependencies.
 *
 * Once we have a topological ordering, we can calculate the earliest
 * completion time of every course using Dynamic Programming.
 *
 *
 * ========================================================================
 * 6. APPROACH 1: KAHN'S ALGORITHM + DYNAMIC PROGRAMMING
 * ========================================================================
 *
 * THIS IS THE RECOMMENDED SOLUTION.
 *
 * Kahn's algorithm uses INDEGREE and a QUEUE to perform topological sort.
 *
 *
 * WHAT IS INDEGREE?
 *
 *     indegree[v] = Number of prerequisites of course v.
 *
 * Example:
 *
 *     1 -> 3
 *     2 -> 3
 *
 * Indegrees:
 *
 *     Course 1: 0
 *     Course 2: 0
 *     Course 3: 2
 *
 * Courses with indegree 0 have no prerequisites.
 *
 * They can be started immediately.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 1: BUILD THE ADJACENCY LIST
 * ------------------------------------------------------------------------
 *
 * Java arrays are zero-indexed, but courses are labeled from 1 to n.
 *
 * Convert:
 *
 *     Course 1 -> Node 0
 *     Course 2 -> Node 1
 *     ...
 *     Course n -> Node n - 1
 *
 * For every relation:
 *
 *     [u, v]
 *
 * Convert to:
 *
 *     u - 1 -> v - 1
 *
 * Build:
 *
 *     graph[u].add(v)
 *
 *     indegree[v]++
 *
 *
 * ------------------------------------------------------------------------
 * STEP 2: INITIALIZE COMPLETION TIMES
 * ------------------------------------------------------------------------
 *
 * Maintain:
 *
 *     earliestFinish[u]
 *
 * We can initialize:
 *
 *     earliestFinish[u] = time[u]
 *
 * Why?
 *
 * Every course could theoretically start at month 0.
 *
 * If it has prerequisites, its completion time will be increased
 * when we process those prerequisites.
 *
 * Example:
 *
 *     Course 1 takes 3 months.
 *     Course 3 takes 5 months.
 *
 *     1 -> 3
 *
 * Initial:
 *
 *     earliestFinish[1] = 5
 *
 * After processing Course 1:
 *
 *     earliestFinish[3] =
 *         max(5, earliestFinish[1] + time[3])
 *
 *     earliestFinish[3] =
 *         max(5, 3 + 5)
 *
 *     earliestFinish[3] = 8
 *
 * This initialization works because all durations are positive.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 3: ADD ALL ZERO-INDEGREE COURSES TO THE QUEUE
 * ------------------------------------------------------------------------
 *
 * These courses have no prerequisites.
 *
 * They can all start at month 0.
 *
 * Example:
 *
 *     Queue = [Course 1, Course 2]
 *
 *
 * ------------------------------------------------------------------------
 * STEP 4: PROCESS COURSES USING KAHN'S ALGORITHM
 * ------------------------------------------------------------------------
 *
 * While queue is not empty:
 *
 *     currentCourse = queue.poll()
 *
 *     Update overall answer:
 *
 *         answer = max(answer, earliestFinish[currentCourse])
 *
 *     For every nextCourse in graph[currentCourse]:
 *
 *         Update earliest completion:
 *
 *             earliestFinish[nextCourse] =
 *
 *                 max(
 *                     earliestFinish[nextCourse],
 *                     earliestFinish[currentCourse] + time[nextCourse]
 *                 )
 *
 *         Remove currentCourse from nextCourse's prerequisites:
 *
 *             indegree[nextCourse]--
 *
 *         If indegree[nextCourse] == 0:
 *
 *             Add nextCourse to queue.
 *
 *
 * WHY DO WE UPDATE THE NEXT COURSE BEFORE DECREASING INDEGREE?
 *
 * Because the current course contributes to the earliest start time
 * of the next course.
 *
 * We must incorporate that contribution before deciding whether
 * every prerequisite has been processed.
 *
 * When indegree[nextCourse] becomes 0:
 *
 *     Every prerequisite has been processed.
 *
 * Therefore, earliestFinish[nextCourse] contains its final value.
 *
 * It is now safe to process that course.
 *
 *
 * ------------------------------------------------------------------------
 * DRY RUN - EXAMPLE 1
 * ------------------------------------------------------------------------
 *
 * Input:
 *
 *     n = 3
 *
 *     relations = [
 *         [1, 3],
 *         [2, 3]
 *     ]
 *
 *     time = [3, 2, 5]
 *
 *
 * STEP 1: BUILD GRAPH
 *
 * Using zero-based indexes:
 *
 *     Course 1 = Node 0
 *     Course 2 = Node 1
 *     Course 3 = Node 2
 *
 * Edges:
 *
 *     0 -> 2
 *     1 -> 2
 *
 * Adjacency list:
 *
 *     graph[0] = [2]
 *     graph[1] = [2]
 *     graph[2] = []
 *
 *
 * STEP 2: CALCULATE INDEGREE
 *
 *     indegree[0] = 0
 *     indegree[1] = 0
 *     indegree[2] = 2
 *
 *
 * STEP 3: INITIALIZE EARLIEST FINISH
 *
 *     earliestFinish = [3, 2, 5]
 *
 * Why?
 *
 *     Each course could start at month 0 initially.
 *
 *
 * STEP 4: INITIALIZE QUEUE
 *
 *     Queue = [0, 1]
 *
 * These represent Courses 1 and 2.
 *
 *
 * ITERATION 1:
 *
 *     Remove Course 1 (Node 0).
 *
 *     earliestFinish[0] = 3
 *
 *     Overall answer = max(0, 3) = 3
 *
 *     Its neighbor is Course 3 (Node 2).
 *
 *     Update:
 *
 *         earliestFinish[2] =
 *
 *             max(
 *                 earliestFinish[2],
 *                 earliestFinish[0] + time[2]
 *             )
 *
 *         = max(5, 3 + 5)
 *
 *         = 8
 *
 *     Decrement:
 *
 *         indegree[2] = 2 - 1 = 1
 *
 *     Course 3 still has one prerequisite.
 *
 *     Do not enqueue it yet.
 *
 *     Queue = [1]
 *
 *     earliestFinish = [3, 2, 8]
 *
 *
 * ITERATION 2:
 *
 *     Remove Course 2 (Node 1).
 *
 *     earliestFinish[1] = 2
 *
 *     Overall answer = max(3, 2) = 3
 *
 *     Its neighbor is Course 3 (Node 2).
 *
 *     Update:
 *
 *         earliestFinish[2] =
 *
 *             max(
 *                 earliestFinish[2],
 *                 earliestFinish[1] + time[2]
 *             )
 *
 *         = max(8, 2 + 5)
 *
 *         = max(8, 7)
 *
 *         = 8
 *
 *     Notice:
 *
 *         Course 3 already has an estimated completion of 8.
 *
 *         Course 2 finishes earlier than Course 1.
 *
 *         It does not delay Course 3.
 *
 *     Decrement:
 *
 *         indegree[2] = 1 - 1 = 0
 *
 *     Now all prerequisites of Course 3 are complete.
 *
 *     Add Course 3 to the queue.
 *
 *     Queue = [2]
 *
 *     earliestFinish = [3, 2, 8]
 *
 *
 * ITERATION 3:
 *
 *     Remove Course 3 (Node 2).
 *
 *     earliestFinish[2] = 8
 *
 *     Overall answer = max(3, 8) = 8
 *
 *     Course 3 has no outgoing edges.
 *
 *     Queue becomes empty.
 *
 *
 * FINAL ANSWER:
 *
 *     8
 *
 *
 * ------------------------------------------------------------------------
 * DRY RUN - EXAMPLE 2
 * ------------------------------------------------------------------------
 *
 * Input:
 *
 *     n = 5
 *
 *     relations = [
 *         [1, 5],
 *         [2, 5],
 *         [3, 5],
 *         [3, 4],
 *         [4, 5]
 *     ]
 *
 *     time = [1, 2, 3, 4, 5]
 *
 * Convert to zero-based indexes:
 *
 *     0 -> 4
 *     1 -> 4
 *     2 -> 4
 *     2 -> 3
 *     3 -> 4
 *
 * Initial indegrees:
 *
 *     [0, 0, 0, 1, 4]
 *
 * Initial earliest finish:
 *
 *     [1, 2, 3, 4, 5]
 *
 * Initial queue:
 *
 *     [0, 1, 2]
 *
 *
 * Process Node 0:
 *
 *     Course 1 finishes at month 1.
 *
 *     Course 5 candidate completion:
 *
 *         1 + 5 = 6
 *
 *     earliestFinish[4] = max(5, 6) = 6
 *
 *     indegree[4] = 3
 *
 *
 * Process Node 1:
 *
 *     Course 2 finishes at month 2.
 *
 *     Course 5 candidate completion:
 *
 *         2 + 5 = 7
 *
 *     earliestFinish[4] = max(6, 7) = 7
 *
 *     indegree[4] = 2
 *
 *
 * Process Node 2:
 *
 *     Course 3 finishes at month 3.
 *
 *     Update Course 5:
 *
 *         3 + 5 = 8
 *
 *     earliestFinish[4] = max(7, 8) = 8
 *
 *     indegree[4] = 1
 *
 *     Update Course 4:
 *
 *         3 + 4 = 7
 *
 *     earliestFinish[3] = max(4, 7) = 7
 *
 *     indegree[3] = 0
 *
 *     Add Course 4 to the queue.
 *
 *
 * Process Node 3:
 *
 *     Course 4 finishes at month 7.
 *
 *     Update Course 5:
 *
 *         7 + 5 = 12
 *
 *     earliestFinish[4] = max(8, 12) = 12
 *
 *     indegree[4] = 0
 *
 *     Add Course 5 to the queue.
 *
 *
 * Process Node 4:
 *
 *     Course 5 finishes at month 12.
 *
 *
 * FINAL ANSWER:
 *
 *     12
 *
 *
 * ========================================================================
 * 7. WHY DOES KAHN'S ALGORITHM + DP WORK?
 * ========================================================================
 *
 * We can prove correctness using topological ordering.
 *
 * 1. Every course is processed only after all its prerequisites.
 *
 *    Kahn's algorithm adds a course to the queue only after its indegree
 *    becomes zero.
 *
 *    This means every incoming edge has already been processed.
 *
 * 2. Consider a course v.
 *
 *    Every prerequisite u of v contributes:
 *
 *        earliestFinish[u] + time[v]
 *
 *    The course cannot start until all prerequisites are finished.
 *
 *    Therefore, its earliest completion time must be:
 *
 *        max(earliestFinish[u]) + time[v]
 *
 * 3. We process every incoming dependency before processing v.
 *
 *    Therefore, by the time v leaves the queue, we have already
 *    considered every prerequisite's contribution.
 *
 * 4. The computed completion time of every course is therefore optimal.
 *
 * 5. The overall project completes when the last course finishes:
 *
 *        answer = max(earliestFinish[u])
 *
 * Thus, the algorithm returns the minimum possible total time.
 *
 *
 * ========================================================================
 * 8. TIME AND SPACE COMPLEXITY
 * ========================================================================
 *
 * Let:
 *
 *     V = n
 *
 *     E = relations.length
 *
 *
 * BUILD ADJACENCY LIST:
 *
 *     Every relation is processed once.
 *
 *     O(V + E)
 *
 *     The O(V) part is initializing adjacency lists.
 *
 *
 * CALCULATE INDEGREE:
 *
 *     Already calculated while building the graph.
 *
 *     No additional traversal is required.
 *
 *
 * INITIALIZE QUEUE:
 *
 *     We inspect every node once.
 *
 *     O(V)
 *
 *
 * KAHN'S ALGORITHM:
 *
 *     Every node enters and leaves the queue at most once.
 *
 *         O(V)
 *
 *     Every directed edge is processed exactly once.
 *
 *         O(E)
 *
 *
 * TOTAL TIME COMPLEXITY:
 *
 *     O(V + E)
 *
 * Since V = n:
 *
 *     O(n + relations.length)
 *
 *
 * SPACE COMPLEXITY:
 *
 * Adjacency list:
 *
 *     O(V + E)
 *
 * Indegree:
 *
 *     O(V)
 *
 * Earliest finish:
 *
 *     O(V)
 *
 * Queue:
 *
 *     O(V)
 *
 * Total:
 *
 *     O(V + E)
 *
 * This is optimal because every course and dependency must be examined.
 *
 *
 * ========================================================================
 * 9. APPROACH 2: TOPOLOGICAL SORT + REVERSE DP
 * ========================================================================
 *
 * This is another way to think about the same critical-path problem.
 *
 * In Approach 1, we calculate the earliest completion time of each
 * course by processing its prerequisites.
 *
 * Here, we first generate a topological ordering and then process
 * that ordering in REVERSE.
 *
 *
 * DEFINE:
 *
 *     longestFromCourse[u]
 *
 * Meaning:
 *
 *     The maximum total duration of a dependency path that starts
 *     at course u and continues to some ending course.
 *
 *
 * WHAT IS THE RECURRENCE?
 *
 * Suppose course u has outgoing neighbors:
 *
 *     u -> v1
 *     u -> v2
 *     u -> v3
 *
 * Course u must be completed before any of these courses can start.
 *
 * If we choose the longest dependency chain after u, then:
 *
 *     longestFromCourse[u] =
 *
 *         time[u] +
 *
 *         max(
 *             longestFromCourse[v1],
 *             longestFromCourse[v2],
 *             longestFromCourse[v3]
 *         )
 *
 * If u has no outgoing edges:
 *
 *     longestFromCourse[u] = time[u]
 *
 *
 * WHY PROCESS IN REVERSE TOPOLOGICAL ORDER?
 *
 * The recurrence for u depends on its outgoing neighbors.
 *
 * Those neighbors must already have their DP values computed.
 *
 * In a normal topological order:
 *
 *     u appears before v for edge u -> v.
 *
 * Therefore, in reverse topological order:
 *
 *     v appears before u.
 *
 * This guarantees that all successor DP values are ready when
 * we calculate longestFromCourse[u].
 *
 *
 * FINAL ANSWER:
 *
 * We can start at any course that has no prerequisites.
 *
 * Therefore:
 *
 *     answer = max(longestFromCourse[u])
 *
 * across all courses.
 *
 * Equivalently, because every node is considered:
 *
 *     answer = max(longestFromCourse[u])
 *
 * across all u.
 *
 * This computes the maximum weighted path in the DAG.
 *
 *
 * EXAMPLE 1:
 *
 *     1 -> 3
 *     2 -> 3
 *
 *     time = [3, 2, 5]
 *
 * Reverse DP:
 *
 *     longestFromCourse[3] = 5
 *
 *     longestFromCourse[1] = 3 + 5 = 8
 *
 *     longestFromCourse[2] = 2 + 5 = 7
 *
 * Answer:
 *
 *     max(8, 7, 5) = 8
 *
 *
 * IMPORTANT:
 *
 * This is the weighted LONGEST PATH in a DAG.
 *
 * It may look like we are selecting only one dependency chain.
 *
 * That is correct:
 *
 *     The total project duration is determined by the longest
 *     prerequisite chain, because independent branches can run
 *     simultaneously.
 *
 *
 * TIME COMPLEXITY:
 *
 *     Topological sort: O(V + E)
 *
 *     Reverse DP:       O(V + E)
 *
 *     Total:            O(V + E)
 *
 * SPACE COMPLEXITY:
 *
 *     O(V + E)
 *
 *
 * ========================================================================
 * 10. APPROACH 3: DFS + MEMOIZATION
 * ========================================================================
 *
 * We can also solve the longest-path problem using DFS and memoization.
 *
 * Define:
 *
 *     dfs(u)
 *
 * Returns the maximum total duration of a path starting at course u.
 *
 *
 * RECURRENCE:
 *
 *     dfs(u) =
 *
 *         time[u] +
 *
 *         max(dfs(v))
 *
 *         for every outgoing neighbor v.
 *
 * If u has no outgoing neighbor:
 *
 *     dfs(u) = time[u]
 *
 *
 * FINAL ANSWER:
 *
 *     max(dfs(u)) for every course u.
 *
 *
 * WHY DOES MEMOIZATION HELP?
 *
 * Consider:
 *
 *         1
 *        / \
 *       2   3
 *        \ /
 *         4
 *
 * Courses 2 and 3 both depend on Course 1, and Course 4 depends on
 * both Courses 2 and 3.
 *
 * Different DFS paths may reach the same course.
 *
 * Without memoization, we could recompute its longest remaining path.
 *
 * With memoization:
 *
 *     Once dfs(u) is calculated, store it.
 *
 *     Future calls return the stored result.
 *
 *
 * TIME COMPLEXITY:
 *
 *     Every node is computed once.
 *
 *     Every edge is considered once.
 *
 *     O(V + E)
 *
 *
 * SPACE COMPLEXITY:
 *
 *     Memoization array: O(V)
 *
 *     Recursion stack:   O(V) in the worst case.
 *
 *     Graph:             O(V + E)
 *
 *
 * IMPORTANT JAVA WARNING:
 *
 * The maximum number of courses is 50,000.
 *
 * A dependency chain could contain all 50,000 courses:
 *
 *     1 -> 2 -> 3 -> ... -> 50,000
 *
 * Recursive DFS could therefore create 50,000 nested calls.
 *
 * Java may throw StackOverflowError.
 *
 * So although DFS + memoization is theoretically correct and O(V + E),
 * I do NOT recommend recursive DFS for the given constraints.
 *
 * Kahn's algorithm avoids this recursion risk.
 *
 *
 * ========================================================================
 * 11. APPROACH COMPARISON
 * ========================================================================
 *
 * Approach                         Time         Space
 * -----------------------------------------------------------
 * Kahn + earliest-finish DP        O(V + E)     O(V + E)
 *
 * Topological sort + reverse DP    O(V + E)     O(V + E)
 *
 * DFS + memoization                O(V + E)     O(V + E)
 *
 *
 * RECOMMENDATION:
 *
 * 1. Use Kahn's algorithm + earliest-finish DP.
 *
 *    It is iterative, efficient, and naturally processes prerequisites.
 *
 * 2. Understand reverse topological DP.
 *
 *    It directly represents the longest weighted path in a DAG.
 *
 * 3. Know DFS + memoization as another way to express the recurrence,
 *    but avoid recursive DFS with n = 50,000 in Java.
 *
 *
 * ========================================================================
 * 12. IMPORTANT EDGE CASES
 * ========================================================================
 *
 * CASE 1: No dependencies
 *
 *     n = 3
 *
 *     relations = []
 *
 *     time = [2, 5, 3]
 *
 * All courses can start simultaneously.
 *
 *     Course 1 finishes at month 2.
 *     Course 2 finishes at month 5.
 *     Course 3 finishes at month 3.
 *
 * Answer = 5.
 *
 *
 * CASE 2: One course
 *
 *     n = 1
 *
 *     relations = []
 *
 *     time = [7]
 *
 * Answer = 7.
 *
 *
 * CASE 3: A simple chain
 *
 *     1 -> 2 -> 3
 *
 *     time = [2, 3, 4]
 *
 * Courses must be completed sequentially.
 *
 * Answer = 2 + 3 + 4 = 9.
 *
 *
 * CASE 4: Multiple independent starting courses
 *
 *     1 -> 3
 *     2 -> 3
 *
 *     time = [3, 2, 5]
 *
 * Course 1 and 2 start together.
 *
 * Course 3 waits for the slower prerequisite.
 *
 * Answer = max(3, 2) + 5 = 8.
 *
 *
 * CASE 5: Multiple branches
 *
 *         1 -> 3 -> 5
 *         2 -> 4 -> 6
 *
 * Both branches run independently.
 *
 * The answer is the maximum duration of the two chains,
 * not their sum.
 *
 *
 * CASE 6: A course with many prerequisites
 *
 *     1 ----\
 *     2 -----\
 *     3 ------> 5
 *     4 -----/
 *
 * Course 5 can start only after all four prerequisites finish.
 *
 * Its earliest start is the maximum completion time among those courses.
 *
 *
 * ========================================================================
 * 13. INTEGER OVERFLOW CONSIDERATION
 * ========================================================================
 *
 * Constraints:
 *
 *     n <= 50,000
 *
 *     time[i] <= 10,000
 *
 * The longest possible dependency chain contains at most n courses.
 *
 * Maximum possible duration:
 *
 *     50,000 * 10,000
 *
 *     = 500,000,000
 *
 * Java int maximum:
 *
 *     2,147,483,647
 *
 * Therefore, int is sufficient for this particular problem.
 *
 * We can safely use:
 *
 *     int[] earliestFinish
 *
 * A long[] would also work, but is not required by these constraints.
 *
 *
 * ========================================================================
 * 14. FINAL INTERVIEW TAKEAWAY
 * ========================================================================
 *
 * Whenever you see:
 *
 *     - Courses with prerequisites.
 *     - Tasks with dependencies.
 *     - Jobs that can execute in parallel.
 *     - Different task durations.
 *     - Minimum total time to complete all tasks.
 *
 * Think:
 *
 *     DAG + TOPOLOGICAL SORT + CRITICAL PATH DP.
 *
 *
 * THE CENTRAL RECURRENCE:
 *
 *     earliestFinish[v] =
 *
 *         max(
 *             earliestFinish[u] + time[v]
 *             for every prerequisite u of v
 *         )
 *
 *
 * FINAL ANSWER:
 *
 *     max(earliestFinish[v]) across every course.
 *
 *
 * WHY KAHN'S ALGORITHM?
 *
 *     It guarantees that all prerequisites are processed before
 *     the dependent course.
 *
 *     This makes it a natural way to calculate the DP values.
 *
 * COMPLEXITY:
 *
 *     Time:  O(V + E)
 *     Space: O(V + E)
 *
 * This is the optimal asymptotic complexity for the problem.
 */


import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;


class Solution {


    /*
     * =====================================================================
     * APPROACH 1: KAHN'S ALGORITHM + EARLIEST-FINISH DYNAMIC PROGRAMMING
     * =====================================================================
     *
     * RECOMMENDED SOLUTION.
     *
     * Time Complexity:
     *
     *     O(V + E)
     *
     * Space Complexity:
     *
     *     O(V + E)
     *
     *
     * LeetCode method:
     *
     *     minimumTime(int n, int[][] relations, int[] time)
     */
    public int minimumTime(
            int n,
            int[][] relations,
            int[] time) {

        /*
         * ---------------------------------------------------------------
         * STEP 1: BUILD THE DIRECTED GRAPH
         * ---------------------------------------------------------------
         *
         * Courses are labeled from 1 to n.
         *
         * Java arrays are zero-indexed.
         *
         * So:
         *
         *     Course 1 -> Node 0
         *     Course 2 -> Node 1
         *     ...
         *     Course n -> Node n - 1
         *
         * For a relation:
         *
         *     [u, v]
         *
         * We add:
         *
         *     graph[u - 1].add(v - 1)
         *
         * This means:
         *
         *     u must be completed before v can start.
         */
        @SuppressWarnings("unchecked")
        List<Integer>[] graph = new ArrayList[n];

        /*
         * Initialize the adjacency list for every course.
         *
         * Even courses without outgoing edges need an empty list.
         */
        for (int course = 0; course < n; course++) {

            graph[course] = new ArrayList<>();
        }


        /*
         * indegree[course]:
         *
         * Number of prerequisites of this course.
         *
         * Example:
         *
         *     1 -> 3
         *     2 -> 3
         *
         *     indegree[3] = 2
         *
         * We store the value using zero-based indexes.
         */
        int[] indegree = new int[n];


        /*
         * Process every prerequisite relationship.
         */
        for (int[] relation : relations) {

            /*
             * Convert course labels to zero-based indexes.
             */
            int previousCourse = relation[0] - 1;

            int nextCourse = relation[1] - 1;


            /*
             * Add directed edge:
             *
             *     previousCourse -> nextCourse
             */
            graph[previousCourse].add(nextCourse);


            /*
             * nextCourse has one additional prerequisite.
             */
            indegree[nextCourse]++;
        }


        /*
         * ---------------------------------------------------------------
         * STEP 2: INITIALIZE EARLIEST FINISH TIME
         * ---------------------------------------------------------------
         *
         * earliestFinish[course]:
         *
         * Minimum month at which this course can finish.
         *
         * Initially, assume every course can start at month 0.
         *
         * Therefore:
         *
         *     earliestFinish[course] = time[course]
         *
         * Courses with prerequisites will receive larger values
         * when we process their prerequisite edges.
         *
         * Example:
         *
         *     Course 1 takes 3 months.
         *     Course 3 takes 5 months.
         *
         *     1 -> 3
         *
         * Initial:
         *
         *     earliestFinish[3] = 5
         *
         * After processing Course 1:
         *
         *     earliestFinish[3] =
         *
         *         max(5, 3 + 5)
         *
         *     = 8
         *
         * Note:
         *
         * We could instead maintain earliestStart[] initialized to zero.
         * Both representations are valid.
         *
         * This implementation stores earliestFinish directly.
         */
        int[] earliestFinish = time.clone();


        /*
         * ---------------------------------------------------------------
         * STEP 3: INITIALIZE THE KAHN QUEUE
         * ---------------------------------------------------------------
         *
         * Every course with indegree 0 has no prerequisites.
         *
         * These courses can start at month 0.
         *
         * Add all of them to the queue.
         *
         * This is the starting point for topological sorting.
         */
        Queue<Integer> queue = new ArrayDeque<>();

        for (int course = 0; course < n; course++) {

            if (indegree[course] == 0) {

                queue.offer(course);
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 4: PROCESS COURSES IN TOPOLOGICAL ORDER
         * ---------------------------------------------------------------
         *
         * Since the graph is guaranteed to be a DAG, Kahn's algorithm
         * will process every course.
         *
         * We calculate the earliest completion time while performing
         * topological sorting.
         */
        int minimumTotalMonths = 0;


        while (!queue.isEmpty()) {

            /*
             * Remove a course whose prerequisites have all been
             * completed and processed.
             */
            int currentCourse = queue.poll();


            /*
             * -----------------------------------------------------------
             * UPDATE THE GLOBAL ANSWER
             * -----------------------------------------------------------
             *
             * This course can finish at earliestFinish[currentCourse].
             *
             * The entire project cannot finish before this course
             * finishes if this is the latest-finishing course so far.
             *
             * We take the maximum over all courses.
             */
            minimumTotalMonths = Math.max(
                    minimumTotalMonths,
                    earliestFinish[currentCourse]
            );


            /*
             * -----------------------------------------------------------
             * PROCESS ALL DEPENDENT COURSES
             * -----------------------------------------------------------
             *
             * Every outgoing neighbor depends on currentCourse.
             *
             * If:
             *
             *     currentCourse -> nextCourse
             *
             * then nextCourse cannot start before currentCourse finishes.
             */
            for (int nextCourse : graph[currentCourse]) {

                /*
                 * -------------------------------------------------------
                 * UPDATE EARLIEST FINISH TIME
                 * -------------------------------------------------------
                 *
                 * Course nextCourse can start after currentCourse
                 * completes.
                 *
                 * Candidate completion time:
                 *
                 *     earliestFinish[currentCourse] + time[nextCourse]
                 *
                 * However, nextCourse may have other prerequisites
                 * that finish later.
                 *
                 * Therefore, preserve the maximum candidate.
                 *
                 * Formula:
                 *
                 *     earliestFinish[nextCourse] =
                 *
                 *         max(
                 *             earliestFinish[nextCourse],
                 *             earliestFinish[currentCourse]
                 *                 + time[nextCourse]
                 *         )
                 *
                 *
                 * EXAMPLE:
                 *
                 *     Course 1 finishes at month 3.
                 *     Course 2 finishes at month 2.
                 *     Both are prerequisites of Course 3.
                 *
                 *     Course 3 takes 5 months.
                 *
                 * After Course 1:
                 *
                 *     earliestFinish[3] = max(5, 3 + 5) = 8
                 *
                 * After Course 2:
                 *
                 *     earliestFinish[3] = max(8, 2 + 5) = 8
                 *
                 * Course 3 must wait for the slower prerequisite.
                 *
                 * We use MAX, not SUM, because prerequisites can
                 * complete in parallel.
                 */
                earliestFinish[nextCourse] = Math.max(
                        earliestFinish[nextCourse],
                        earliestFinish[currentCourse] + time[nextCourse]
                );


                /*
                 * -------------------------------------------------------
                 * REMOVE THE COMPLETED PREREQUISITE
                 * -------------------------------------------------------
                 *
                 * currentCourse has now been processed.
                 *
                 * It no longer needs to be counted as an outstanding
                 * prerequisite of nextCourse.
                 */
                indegree[nextCourse]--;


                /*
                 * -------------------------------------------------------
                 * CHECK WHETHER ALL PREREQUISITES ARE COMPLETED
                 * -------------------------------------------------------
                 *
                 * When indegree[nextCourse] reaches zero:
                 *
                 *     Every prerequisite of nextCourse has been processed.
                 *
                 * Its earliestFinish value is now final.
                 *
                 * We can safely add it to the queue.
                 */
                if (indegree[nextCourse] == 0) {

                    queue.offer(nextCourse);
                }
            }
        }


        /*
         * The graph is guaranteed to be acyclic.
         *
         * Therefore, every course is processed.
         *
         * minimumTotalMonths contains the latest completion time
         * across all courses.
         */
        return minimumTotalMonths;
    }


    /*
     * =====================================================================
     * APPROACH 2: TOPOLOGICAL SORT + REVERSE DYNAMIC PROGRAMMING
     * =====================================================================
     *
     * This approach calculates the longest weighted path starting
     * from every course.
     *
     * Instead of calculating:
     *
     *     Earliest completion time of a course based on prerequisites.
     *
     * We calculate:
     *
     *     Maximum duration from a course to an ending course.
     *
     *
     * DP DEFINITION:
     *
     *     longestFromCourse[u]:
     *
     *     Maximum total duration of a dependency path starting
     *     at course u.
     *
     *
     * RECURRENCE:
     *
     *     longestFromCourse[u] =
     *
     *         time[u] +
     *
     *         max(longestFromCourse[v])
     *
     *         for every edge u -> v.
     *
     * If u has no outgoing edges:
     *
     *     longestFromCourse[u] = time[u].
     *
     *
     * WHY REVERSE TOPOLOGICAL ORDER?
     *
     * For edge u -> v:
     *
     *     DP value of u depends on DP value of v.
     *
     * In normal topological order, u appears before v.
     *
     * Therefore, process the ordering backward so that v is
     * already calculated before u.
     *
     *
     * Time Complexity:
     *
     *     O(V + E)
     *
     * Space Complexity:
     *
     *     O(V + E)
     */
    public int minimumTimeUsingReverseTopologicalDP(
            int n,
            int[][] relations,
            int[] time) {

        /*
         * ---------------------------------------------------------------
         * STEP 1: BUILD GRAPH AND INDEGREE
         * ---------------------------------------------------------------
         */
        @SuppressWarnings("unchecked")
        List<Integer>[] graph = new ArrayList[n];

        for (int course = 0; course < n; course++) {

            graph[course] = new ArrayList<>();
        }

        int[] indegree = new int[n];

        for (int[] relation : relations) {

            int previousCourse = relation[0] - 1;

            int nextCourse = relation[1] - 1;

            graph[previousCourse].add(nextCourse);

            indegree[nextCourse]++;
        }


        /*
         * ---------------------------------------------------------------
         * STEP 2: GENERATE A TOPOLOGICAL ORDER
         * ---------------------------------------------------------------
         *
         * We use Kahn's algorithm.
         *
         * This time, instead of calculating DP values immediately,
         * we store the topological ordering in an array.
         */
        Queue<Integer> queue = new ArrayDeque<>();

        for (int course = 0; course < n; course++) {

            if (indegree[course] == 0) {

                queue.offer(course);
            }
        }


        /*
         * topoOrder contains every course in topological order.
         *
         * For every edge u -> v:
         *
         *     indexOf(u) < indexOf(v)
         */
        int[] topoOrder = new int[n];

        int topologicalSize = 0;


        while (!queue.isEmpty()) {

            int currentCourse = queue.poll();

            /*
             * Save this course in the topological ordering.
             */
            topoOrder[topologicalSize++] = currentCourse;


            /*
             * Process outgoing edges.
             */
            for (int nextCourse : graph[currentCourse]) {

                indegree[nextCourse]--;

                if (indegree[nextCourse] == 0) {

                    queue.offer(nextCourse);
                }
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 3: REVERSE TOPOLOGICAL DP
         * ---------------------------------------------------------------
         *
         * longestFromCourse[u]:
         *
         * Maximum duration of a path starting at u.
         */
        int[] longestFromCourse = new int[n];


        /*
         * Process courses in reverse topological order.
         *
         * This guarantees that the DP values of all outgoing neighbors
         * are already available.
         */
        for (int index = topologicalSize - 1;
             index >= 0;
             index--) {

            int currentCourse = topoOrder[index];


            /*
             * If currentCourse has no outgoing edges:
             *
             *     longestFromCourse[currentCourse] = time[currentCourse]
             *
             * Otherwise, we add its duration to the maximum path
             * starting at one of its dependent courses.
             */
            int longestFollowingPath = 0;


            for (int nextCourse : graph[currentCourse]) {

                longestFollowingPath = Math.max(
                        longestFollowingPath,
                        longestFromCourse[nextCourse]
                );
            }


            /*
             * Complete recurrence:
             *
             *     longestFromCourse[currentCourse] =
             *
             *         time[currentCourse] + longestFollowingPath
             */
            longestFromCourse[currentCourse] =
                    time[currentCourse] + longestFollowingPath;
        }


        /*
         * ---------------------------------------------------------------
         * STEP 4: FIND THE MAXIMUM PATH
         * ---------------------------------------------------------------
         *
         * The overall project completion time is the maximum duration
         * among all dependency paths.
         *
         * We can consider starting from every course because a path
         * starting at a course with prerequisites is already included
         * as a suffix of a longer path starting at one of its ancestors.
         *
         * Therefore, taking the maximum over every node is valid.
         */
        int minimumTotalMonths = 0;

        for (int course = 0; course < n; course++) {

            minimumTotalMonths = Math.max(
                    minimumTotalMonths,
                    longestFromCourse[course]
            );
        }

        return minimumTotalMonths;
    }


    /*
     * =====================================================================
     * APPROACH 3: DFS + MEMOIZATION
     * =====================================================================
     *
     * This is a recursive expression of the same longest-path recurrence.
     *
     * IMPORTANT:
     *
     * This method is included for learning.
     *
     * Do NOT prefer it for the maximum constraint n = 50,000.
     *
     * A graph containing a chain of 50,000 courses can create 50,000
     * recursive calls and may cause StackOverflowError in Java.
     *
     *
     * DP:
     *
     *     memo[u] = Maximum duration of a path starting at u.
     *
     * Recurrence:
     *
     *     memo[u] =
     *
     *         time[u] + max(memo[v])
     *
     *         for every outgoing neighbor v.
     *
     *
     * Time Complexity:
     *
     *     O(V + E)
     *
     * Space Complexity:
     *
     *     O(V + E), including graph and recursion stack.
     */
    public int minimumTimeUsingDfsMemoization(
            int n,
            int[][] relations,
            int[] time) {

        /*
         * Build adjacency list.
         */
        @SuppressWarnings("unchecked")
        List<Integer>[] graph = new ArrayList[n];

        for (int course = 0; course < n; course++) {

            graph[course] = new ArrayList<>();
        }

        for (int[] relation : relations) {

            int previousCourse = relation[0] - 1;

            int nextCourse = relation[1] - 1;

            graph[previousCourse].add(nextCourse);
        }


        /*
         * memo[course]:
         *
         * Maximum duration of a dependency path starting at course.
         *
         * Zero means that we have not computed this course yet.
         *
         * Since every course duration is at least 1, every calculated
         * result is positive.
         */
        int[] memo = new int[n];


        /*
         * Calculate the longest path starting from every course.
         */
        int minimumTotalMonths = 0;

        for (int course = 0; course < n; course++) {

            minimumTotalMonths = Math.max(
                    minimumTotalMonths,
                    dfsLongestPath(course, graph, time, memo)
            );
        }

        return minimumTotalMonths;
    }


    /*
     * Returns the maximum duration of a dependency path starting
     * at currentCourse.
     *
     * This method uses memoization.
     */
    private int dfsLongestPath(
            int currentCourse,
            List<Integer>[] graph,
            int[] time,
            int[] memo) {

        /*
         * If this course has already been computed, reuse its result.
         */
        if (memo[currentCourse] != 0) {

            return memo[currentCourse];
        }


        /*
         * The course itself contributes its own duration.
         *
         * If there are no outgoing edges, this is the complete answer
         * for this course.
         */
        int longestFollowingPath = 0;


        /*
         * Explore all dependent courses.
         */
        for (int nextCourse : graph[currentCourse]) {

            /*
             * Recursively calculate the longest path starting
             * from the dependent course.
             *
             * Since the graph is a DAG, recursive traversal eventually
             * reaches a course with no outgoing edges.
             */
            int candidatePath = dfsLongestPath(
                    nextCourse,
                    graph,
                    time,
                    memo
            );


            /*
             * We choose the longest possible continuation.
             *
             * Different dependent branches can execute in parallel.
             * We are finding the critical path, so we take MAX.
             */
            longestFollowingPath = Math.max(
                    longestFollowingPath,
                    candidatePath
            );
        }


        /*
         * Store the result:
         *
         *     Current course duration
         *     +
         *     Longest dependent path.
         */
        memo[currentCourse] =
                time[currentCourse] + longestFollowingPath;


        return memo[currentCourse];
    }


    /*
     * =====================================================================
     * FINAL APPROACH COMPARISON
     * =====================================================================
     *
     * APPROACH 1:
     *
     *     Kahn's Algorithm + Earliest-Finish DP
     *
     *     Time:  O(V + E)
     *     Space: O(V + E)
     *
     *     Best choice for LeetCode and interviews.
     *
     *
     * APPROACH 2:
     *
     *     Topological Sort + Reverse DP
     *
     *     Time:  O(V + E)
     *     Space: O(V + E)
     *
     *     Best for understanding the weighted longest-path recurrence.
     *
     *
     * APPROACH 3:
     *
     *     DFS + Memoization
     *
     *     Time:  O(V + E)
     *     Space: O(V + E)
     *
     *     Conceptually simple, but recursive depth can reach 50,000.
     *     Avoid this implementation in Java for the maximum constraints.
     *
     *
     * =====================================================================
     * WHAT TO SAY IN AN INTERVIEW
     * =====================================================================
     *
     * "This is a critical-path problem on a DAG.
     *
     *  Since courses can run in parallel, we cannot simply add all
     *  course durations.
     *
     *  For each course, I calculate its earliest completion time.
     *
     *  A course can start only after all its prerequisites have finished,
     *  so its earliest start is the maximum completion time among
     *  its prerequisites.
     *
     *  The recurrence is:
     *
     *      earliestFinish[v] =
     *
     *          max(earliestFinish[u] + time[v])
     *
     *          over all prerequisites u of v.
     *
     *  I use Kahn's algorithm to process courses in topological order.
     *
     *  When a course is processed, I update the earliest completion
     *  time of its dependent courses and decrement their indegrees.
     *
     *  Once a course's indegree becomes zero, all its prerequisites
     *  have been processed, so it is ready to enter the queue.
     *
     *  Finally, the answer is the maximum earliest completion time
     *  across all courses.
     *
     *  The time complexity is O(V + E), and the space complexity
     *  is O(V + E)."
     */
}
