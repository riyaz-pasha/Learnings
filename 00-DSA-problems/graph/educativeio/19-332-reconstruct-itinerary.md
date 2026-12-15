# **332. Reconstruct Itinerary**

**Difficulty:** Hard\
**Topics:** Graph, DFS, Eulerian Path, Priority Queue, Greedy, Hierholzer's Algorithm

## **0. Simplify the problem statement**

We are given a collection of flight tickets.

Each ticket represents a directed edge:

```
[from, to]
```

We need to reconstruct a valid travel itinerary satisfying three conditions:

1. Always start from `"JFK"`.
2. Use every ticket exactly once.
3. If multiple valid itineraries exist, return the lexicographically smallest one.

**Important observation:** We are not required to visit every airport exactly once. We are required to use every flight exactly once.

That distinction is extremely important.

An airport can appear multiple times in the itinerary.

### **Example**

```
tickets = [
    ["JFK", "SFO"],
    ["JFK", "ATL"],
    ["SFO", "ATL"],
    ["ATL", "JFK"],
    ["ATL", "SFO"]
]
```

One valid itinerary is:

```
JFK -> SFO -> ATL -> JFK -> ATL -> SFO
```

Another valid itinerary is:

```
JFK -> ATL -> JFK -> SFO -> ATL -> SFO
```

Both use every ticket exactly once.

But the second itinerary is lexicographically smaller.

**Expected output:**

```
["JFK", "ATL", "JFK", "SFO", "ATL", "SFO"]
```

# **1. Clarifying questions to ask the interviewer**

Before implementing, clarify the following:

**Q1. Can an airport appear multiple times?**

Why ask?

Because this is not a Hamiltonian Path problem. We need to use every edge exactly once, not visit every vertex exactly once.

The answer is yes.

**Q2. Can multiple tickets have the same source and destination?**

Why ask?

Because duplicate tickets represent separate flights. We must preserve their multiplicity.

For example:

```
JFK -> ATL
JFK -> ATL
```

These are two different tickets and both must be used.

**Q3. Is the graph guaranteed to have a valid itinerary starting from JFK?**

Why ask?

This determines whether we need to handle impossible cases.

The problem guarantees at least one valid itinerary.

**Q4. What does lexicographically smallest mean?**

Why ask?

We need to know whether to prioritize the next airport or optimize the complete itinerary.

The answer is to compare the entire airport sequence lexicographically.

**Q5. Are airport names fixed-length strings?**

Why ask?

String comparison is relevant to ordering.

The constraints guarantee that every airport code contains exactly three uppercase English letters.

# **2. Core idea and intuition**

## **Recognize the graph problem**

Represent the problem as a directed graph.

- Airports = vertices.
- Tickets = directed edges.
- Starting vertex = JFK.
- Every edge must be visited exactly once.

What graph problem does this describe?

**Eulerian Path.**

An Eulerian Path is a path that traverses every edge exactly once.

This is different from:

| Problem          | What must be visited exactly once? |
| ---------------- | ---------------------------------- |
| Hamiltonian Path | Every vertex                       |
| Eulerian Path    | Every edge                         |

We need an Eulerian Path starting from JFK.

## **The important challenge: Lexicographical ordering**

Suppose we have:

```
JFK -> ATL
JFK -> SFO
```

Since `ATL < SFO`, we might think we should always visit ATL first.

We can use a min-priority queue to ensure that outgoing destinations are processed in lexicographical order.

However, there is a catch.

Consider:

```
JFK -> KUL
JFK -> NRT
NRT -> JFK
```

If we greedily choose the smallest destination:

```
JFK -> KUL
```

we get stuck because KUL has no outgoing edges.

But a valid itinerary exists:

```
JFK -> NRT -> JFK -> KUL
```

Therefore:

**Choosing the smallest available edge does not mean immediately committing it to the final itinerary.**

We need an algorithm that can handle dead ends and backtrack correctly.

This is where Hierholzer's Algorithm comes in.

## **Hierholzer's Algorithm**

Hierholzer's Algorithm constructs an Eulerian Path or Circuit.

The central idea:

1. Start DFS from JFK.
2. While the current airport has unused outgoing tickets, consume the lexicographically smallest ticket.
3. Continue recursively.
4. When an airport has no unused outgoing tickets, add it to the result.
5. Reverse the result at the end.

Why do we add airports when we cannot travel further?

Because an airport with no remaining outgoing edges represents the completion of that part of the Eulerian traversal.

The reverse postorder construction allows us to correctly insert cycles and paths that were discovered later.

### **Visual example**

Consider:

```
JFK -> KUL
JFK -> NRT
NRT -> JFK
```

Start DFS:

```
JFK
 |
 +---- KUL
 |
 +---- NRT -> JFK
```

Lexicographically, KUL is explored first.

But KUL cannot continue.

So we append KUL to our result.

Then we explore NRT:

```
JFK -> NRT -> JFK -> KUL
```

The recursive completion order is:

```
KUL, JFK, NRT, JFK
```

Reverse it:

```
JFK, NRT, JFK, KUL
```

Correct!

# **3. Approach 1: Brute Force — Try Every Possible Itinerary**

## **Intuition**

We can use backtracking to generate all possible itineraries.

At every airport:

1. Try every unused outgoing ticket.
2. Mark that ticket as used.
3. Recursively explore the next airport.
4. Undo the choice when returning.
5. Keep the lexicographically smallest complete itinerary.

This directly explores all possible valid paths.

## **Java 24 implementation**

```java
import java.util.*;

class Solution {

    private List<String> best;
    private boolean[] used;

    public List<String> findItinerary(List<List<String>> tickets) {

        int n = tickets.size();

        used = new boolean[n];
        best = null;

        // Build adjacency list.
        Map<String, List<Integer>> graph = new HashMap<>();

        for (int i = 0; i < n; i++) {

            String from = tickets.get(i).get(0);

            graph.computeIfAbsent(
                from,
                k -> new ArrayList<>()
            ).add(i);
        }

        // Sort tickets by destination to explore
        // lexicographically smaller choices first.
        for (List<Integer> edges : graph.values()) {

            edges.sort(
                Comparator.comparing(
                    i -> tickets.get(i).get(1)
                )
            );
        }

        List<String> path = new ArrayList<>();

        path.add("JFK");

        backtrack(
            "JFK",
            tickets,
            graph,
            path,
            0
        );

        return best;
    }

    private void backtrack(
        String airport,
        List<List<String>> tickets,
        Map<String, List<Integer>> graph,
        List<String> path,
        int usedCount
    ) {

        int n = tickets.size();

        // A complete itinerary must use every ticket.
        if (usedCount == n) {

            // Keep the lexicographically smallest itinerary.
            if (best == null ||
                compare(path, best) < 0) {

                best = new ArrayList<>(path);
            }

            return;
        }

        // Get all outgoing tickets from the current airport.
        for (int ticketId :
                graph.getOrDefault(
                    airport,
                    Collections.emptyList()
                )) {

            // Every ticket can be used only once.
            if (used[ticketId]) {
                continue;
            }

            String next =
                tickets.get(ticketId).get(1);

            // Choose.
            used[ticketId] = true;
            path.add(next);

            // Explore.
            backtrack(
                next,
                tickets,
                graph,
                path,
                usedCount + 1
            );

            // Undo.
            path.remove(path.size() - 1);
            used[ticketId] = false;
        }
    }

    private int compare(
        List<String> a,
        List<String> b
    ) {

        for (int i = 0; i < a.size(); i++) {

            int comparison =
                a.get(i).compareTo(b.get(i));

            if (comparison != 0) {
                return comparison;
            }
        }

        return 0;
    }
}
```

### **Complexity**

- **Time:** \\(O(E! \cdot E)\\) in the worst case, where E is the number of tickets. There can be factorially many ticket permutations, and comparing a completed itinerary takes O(E).
- **Space:** \\(O(E + V)\\) auxiliary space for the recursion stack, path, used array, and graph, excluding the potentially large collection of candidate solutions explored over time. The best itinerary itself takes O(E).

This approach is correct but inefficient.

We need a better approach.

# **4. Approach 2: DFS with Sorted Adjacency List + Hierholzer's Algorithm**

This is the optimal conceptual approach.

## **Intuition**

Instead of generating every possible itinerary, we construct the Eulerian Path directly.

We maintain an adjacency list where outgoing destinations are sorted lexicographically.

For every airport:

1. Pick the smallest available destination.
2. Remove that edge.
3. Recursively visit the destination.
4. Once no outgoing edges remain, append the current airport to the result.

Finally, reverse the result.

## **Why does this work?**

Consider this graph:

```
JFK -> KUL
JFK -> NRT
NRT -> JFK
```

We explore the smallest destination first.

```
JFK -> KUL
```

KUL has no outgoing edges, so we append KUL.

Next:

```
JFK -> NRT -> JFK
```

We append airports during DFS completion.

The result is:

```
KUL, JFK, NRT, JFK
```

Reverse:

```
JFK, NRT, JFK, KUL
```

The key insight is that DFS completion order is the reverse of the final Eulerian traversal.

## **Java 24 implementation**

```java
import java.util.*;

class Solution {

    public List<String> findItinerary(List<List<String>> tickets) {

        /*
         * ============================================================
         * STEP 1: BUILD THE DIRECTED GRAPH
         * ============================================================
         *
         * Each ticket [from, to] represents a directed edge.
         *
         * We use a PriorityQueue for every airport so that the
         * smallest lexicographical destination is always processed
         * first.
         *
         * Example:
         *
         * JFK -> [ATL, SFO]
         *
         * ATL is removed before SFO.
         *
         * Why PriorityQueue?
         * Because we need efficient access to the smallest
         * destination.
         *
         * ============================================================
         */

        Map<String, PriorityQueue<String>> graph =
            new HashMap<>();

        for (List<String> ticket : tickets) {

            String from = ticket.get(0);
            String to = ticket.get(1);

            graph.computeIfAbsent(
                from,
                k -> new PriorityQueue<>()
            ).offer(to);
        }

        /*
         * ============================================================
         * STEP 2: RUN HIERHOLZER'S ALGORITHM
         * ============================================================
         *
         * Start from JFK.
         *
         * Whenever an airport has outgoing edges:
         *
         * 1. Remove the smallest destination.
         * 2. Recursively visit that destination.
         *
         * When no outgoing edges remain:
         *
         * Add the airport to the result.
         *
         * This is reverse postorder traversal.
         *
         * ============================================================
         */

        LinkedList<String> itinerary = new LinkedList<>();

        dfs("JFK", graph, itinerary);

        /*
         * ============================================================
         * STEP 3: REVERSE POSTORDER
         * ============================================================
         *
         * Airports were inserted when DFS completed.
         *
         * Therefore, they are stored in reverse itinerary order.
         *
         * We used addFirst() inside DFS, so the result is already
         * in forward order.
         *
         * ============================================================
         */

        return itinerary;
    }

    private void dfs(
        String airport,
        Map<String, PriorityQueue<String>> graph,
        LinkedList<String> itinerary
    ) {

        PriorityQueue<String> destinations =
            graph.get(airport);

        /*
         * Keep consuming outgoing tickets until none remain.
         *
         * poll() both retrieves and removes the smallest destination.
         *
         * Removing the edge ensures that every ticket is used
         * exactly once.
         */

        while (destinations != null &&
               !destinations.isEmpty()) {

            String next = destinations.poll();

            dfs(next, graph, itinerary);
        }

        /*
         * IMPORTANT:
         *
         * We do NOT add the airport before exploring its edges.
         *
         * We add it only after all outgoing edges are consumed.
         *
         * This is the essential property of Hierholzer's Algorithm.
         *
         * addFirst() directly constructs the final itinerary
         * in forward order.
         */

        itinerary.addFirst(airport);
    }
}
```

### **Complexity analysis**

Let:

- E = number of tickets.
- V = number of distinct airports.

**Time Complexity:**

Building the graph:

\\[ O(E \log E) \\]

Each ticket is inserted into a PriorityQueue.

Each ticket is removed exactly once:

\\[ O(E \log E) \\]

DFS traversal:

\\[ O(E + V) \\]

Each edge is processed once, and each reachable airport is visited.

Therefore:

\\[ \boxed{O(E \log E + V)} \\]

Since V is at most E + 1 for this problem:

\\[ \boxed{O(E \log E)} \\]

**Space Complexity:**

- Adjacency list: O(E).
- Priority queues: O(E).
- DFS recursion stack: O(E) in the worst case.
- Itinerary: O(E).

Total:

\\[ \boxed{O(E + V)} \\]

The recursion stack can become O(E) because the itinerary can contain E + 1 airports.

# **5. Approach 3: Iterative Hierholzer's Algorithm**

The recursive implementation is elegant, but there is a potential concern.

**What if the graph is extremely deep?**

Java does not guarantee unlimited recursion depth. A sufficiently long itinerary can cause `StackOverflowError`.

We can eliminate recursion using an explicit stack.

## **Intuition**

Instead of using the Java call stack:

- Maintain our own stack.
- Push the next lexicographically smallest destination.
- If the current airport has no outgoing edges, pop it and add it to the result.
- Reverse the result.

This is exactly the same algorithm, but iterative.

## **Java 24 implementation**

```java
import java.util.*;

class Solution {

    public List<String> findItinerary(List<List<String>> tickets) {

        /*
         * ============================================================
         * STEP 1: BUILD THE GRAPH
         * ============================================================
         *
         * Each airport maps to a min-priority queue of destinations.
         *
         * This guarantees lexicographically smallest edge selection.
         */

        Map<String, PriorityQueue<String>> graph =
            new HashMap<>();

        for (List<String> ticket : tickets) {

            String from = ticket.get(0);
            String to = ticket.get(1);

            graph.computeIfAbsent(
                from,
                k -> new PriorityQueue<>()
            ).offer(to);
        }

        /*
         * ============================================================
         * STEP 2: INITIALIZE STACK
         * ============================================================
         *
         * Start from JFK.
         *
         * The stack simulates recursive DFS.
         */

        Deque<String> stack = new ArrayDeque<>();

        stack.push("JFK");

        /*
         * This stores airports in reverse itinerary order.
         */

        LinkedList<String> result = new LinkedList<>();

        /*
         * ============================================================
         * STEP 3: ITERATIVE HIERHOLZER'S ALGORITHM
         * ============================================================
         */

        while (!stack.isEmpty()) {

            String airport = stack.peek();

            PriorityQueue<String> destinations =
                graph.get(airport);

            /*
             * If unused outgoing edges exist:
             *
             * Consume the smallest destination and move forward.
             */

            if (destinations != null &&
                !destinations.isEmpty()) {

                String next = destinations.poll();

                stack.push(next);

            } else {

                /*
                 * No outgoing edges remain.
                 *
                 * We have completed this airport's traversal.
                 *
                 * Pop it and add it to the beginning of the result.
                 */

                result.addFirst(stack.pop());
            }
        }

        /*
         * The result is now in forward itinerary order.
         *
         * Every edge has been consumed exactly once.
         */

        return result;
    }
}
```

### **Complexity analysis**

**Time Complexity:**

- Graph construction: O(E log E).
- Each edge is removed once: O(E log E).
- Stack operations: O(E + V).

Total:

\\[ \boxed{O(E \log E + V)} \\]

**Space Complexity:**

- Graph: O(E).
- Explicit stack: O(E).
- Result: O(E).

Total:

\\[ \boxed{O(E + V)} \\]

This is the implementation I would recommend in a production Java environment when recursion depth is a concern.

# **6. Dry Run of the Optimal Approach**

Let's dry-run Example 2.

Input:

```
tickets = [
    ["JFK", "SFO"],
    ["JFK", "ATL"],
    ["SFO", "ATL"],
    ["ATL", "JFK"],
    ["ATL", "SFO"]
];
```

### **Step 1: Build adjacency list**

After sorting destinations:

```
JFK -> [ATL, SFO]
ATL -> [JFK, SFO]
SFO -> [ATL]
```

### **Step 2: Start DFS from JFK**

We always select the smallest available destination.

```
JFK -> ATL
```

Then:

```
ATL -> JFK
```

Then:

```
JFK -> SFO
```

Then:

```
SFO -> ATL
```

Then:

```
ATL -> SFO
```

Now SFO has no outgoing edges.

### **Step 3: Backtracking / postorder insertion**

Let's track the recursive calls:

| Current airport | Remaining outgoing edges | Action    |
| --------------- | ------------------------ | --------- |
| JFK             | ATL, SFO                 | Visit ATL |
| ATL             | JFK, SFO                 | Visit JFK |
| JFK             | SFO                      | Visit SFO |
| SFO             | ATL                      | Visit ATL |
| ATL             | SFO                      | Visit SFO |
| SFO             | Empty                    | Add SFO   |
| ATL             | Empty                    | Add ATL   |
| SFO             | Empty                    | Add SFO   |
| JFK             | Empty                    | Add JFK   |
| ATL             | Empty                    | Add ATL   |
| JFK             | Empty                    | Add JFK   |

Using `addFirst()`, the itinerary is constructed as:

```
JFK
ATL
JFK
SFO
ATL
SFO
```

Final answer:

```
["JFK", "ATL", "JFK", "SFO", "ATL", "SFO"]
```

# **7. Edge Cases to Watch Out For**

### **Case 1: Only one ticket**

```
tickets = [
    ["JFK", "SFO"]
];
```

Output:

```
["JFK", "SFO"]
```

### **Case 2: Multiple identical tickets**

```
tickets = [
    ["JFK", "ATL"],
    ["JFK", "ATL"]
];
```

Output:

```
["JFK", "ATL"]
```

Actually, this input cannot form a valid itinerary using both tickets because ATL has no outgoing edge.

The problem guarantees a valid itinerary, so this particular input violates that guarantee.

This is a useful reminder that duplicate tickets must be preserved individually.

### **Case 3: A cycle**

```
tickets = [
    ["JFK", "ATL"],
    ["ATL", "JFK"]
];
```

Output:

```
["JFK", "ATL", "JFK"]
```

### **Case 4: Lexicographically smaller edge leads to a dead end**

```
tickets = [
    ["JFK", "KUL"],
    ["JFK", "NRT"],
    ["NRT", "JFK"]
];
```

Output:

```
["JFK", "NRT", "JFK", "KUL"]
```

This is the most important test case for understanding why ordinary greedy traversal is insufficient.

### **Case 5: Airport appears multiple times**

```
tickets = [
    ["JFK", "ATL"],
    ["ATL", "JFK"],
    ["JFK", "ATL"]
];
```

Output:

```
["JFK", "ATL", "JFK", "ATL"]
```

Repeated airports are perfectly valid.

# **8. Why can't we simply use ordinary DFS?**

This is a common interviewer question.

Consider:

```
JFK -> KUL
JFK -> NRT
NRT -> JFK
```

Ordinary DFS that permanently chooses the first available edge produces:

```
JFK -> KUL
```

It gets stuck.

But the valid itinerary is:

```
JFK -> NRT -> JFK -> KUL
```

The difference:

- Ordinary DFS explores graph connectivity.
- Hierholzer's Algorithm constructs a path that uses every edge exactly once.
- The reverse postorder insertion handles cycles and dead ends correctly.

# **9. Interviewer Follow-up Questions**

### **Q1. What graph algorithm does this problem use?**

**Answer:** Hierholzer's Algorithm for finding an Eulerian Path in a directed graph.

### **Q2. Why do we use a PriorityQueue?**

**Answer:** To process outgoing destinations in lexicographical order.

Calling `poll()` retrieves the smallest available destination.

### **Q3. Why do we add airports after exploring all outgoing edges?**

**Answer:** Because Hierholzer's Algorithm constructs the Eulerian traversal in reverse postorder. Adding an airport after consuming its outgoing edges ensures that subpaths and cycles are correctly incorporated.

### **Q4. Why do we reverse the result?**

**Answer:** Because airports are discovered in completion order, which is opposite to their final itinerary order.

Using `addFirst()` instead of `add()` avoids a separate reversal.

### **Q5. Why is a visited array unnecessary in the optimal solution?**

**Answer:** We remove each ticket from its PriorityQueue using `poll()`.

Once removed, that ticket cannot be used again.

### **Q6. Can we use a normal sorted ArrayList instead of PriorityQueue?**

**Answer:** Yes.

We can sort every adjacency list and maintain an index or remove elements from the end.

However, repeatedly removing the first element from an ArrayList takes O(E) per removal because the remaining elements shift.

A PriorityQueue provides O(log E) insertion and removal.

### **Q7. What if multiple identical tickets exist?**

**Answer:** Each ticket is inserted separately into the PriorityQueue.

Therefore, duplicate destinations are preserved and consumed independently.

### **Q8. Why is the algorithm O(E log E)?**

**Answer:**

Each of the E tickets is:

- Inserted into a priority queue once: O(log E).
- Removed from a priority queue once: O(log E).

Thus:

\\[ O(E \log E) \\]

DFS itself takes O(E + V).

### **Q9. Is this a greedy algorithm?**

**Answer:** It uses lexicographically greedy edge selection, but it is not ordinary greedy path construction.

Hierholzer's Algorithm uses postorder insertion to ensure that choosing a locally smallest edge does not incorrectly finalize the itinerary.

### **Q10. Can we solve this using BFS?**

**Answer:** Ordinary BFS does not naturally construct an Eulerian Path because it does not preserve the required edge traversal order and backtracking structure.

Hierholzer's Algorithm is the appropriate approach.

# **10. Final Comparison of Approaches**

| Approach                             | Time Complexity | Space Complexity   | Recommendation                 |
| ------------------------------------ | --------------- | ------------------ | ------------------------------ |
| Brute-force backtracking             | O(E! × E)       | O(E + V) auxiliary | Not practical                  |
| Recursive Hierholzer + PriorityQueue | O(E log E + V)  | O(E + V)           | Best for concise code          |
| Iterative Hierholzer + PriorityQueue | O(E log E + V)  | O(E + V)           | Best for production robustness |

## **My recommendation for interviews**

I would present the solution in this order:

1. Recognize that every ticket must be used exactly once.
2. Identify the problem as a directed Eulerian Path.
3. Introduce Hierholzer's Algorithm.
4. Explain why lexicographical ordering requires a min-priority queue.
5. Explain why we append airports after exhausting outgoing edges.
6. Implement the iterative version to avoid Java recursion-depth issues.

**The one concept to remember:**

> When a graph problem asks you to traverse every edge exactly once, think Eulerian Path and Hierholzer's Algorithm. When it additionally asks for lexicographically smallest traversal, combine Hierholzer's Algorithm with ordered adjacency lists.

That combination is the key to solving LeetCode 332.
