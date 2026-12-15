/**
 * ============================================================================
 * RECONSTRUCT ITINERARY - STUDY NOTES
 * ============================================================================
 *
 * 1. CLARIFYING QUESTIONS (To ask the interviewer)
 * ------------------------------------------------
 * Q: Are there multiple identical tickets (e.g., two flights from JFK to LHR)?
 *    -> Why: Determines if our graph representation needs to handle parallel edges (multigraph).
 * Q: Is it guaranteed that an itinerary exists utilizing EVERY ticket exactly once?
 *    -> Why: Confirms we are looking for a true Eulerian Path and don't need to return "No solution" or handle disjoint graphs.
 * Q: Can there be cycles in the flight paths?
 *    -> Why: Clarifies graph structure. A naive Depth-First Search might get trapped in an infinite loop if edges aren't strictly consumed.
 * Q: If two destinations are identical in lexical order, does it matter which one we pick first?
 *    -> Why: Confirms that identical tickets are interchangeable.
 * 
 * 
 * 2. THE REASONING JOURNEY
 * ------------------------------------------------
 * The Core Challenge: We need to traverse a directed graph and consume EVERY edge exactly once (an Eulerian Path), 
 * starting at "JFK". Because we must pick the lexicographically smallest path when branching, a greedy choice 
 * might lead us into a dead-end terminal airport BEFORE we've used all our tickets, stranding us.
 * 
 * Approach 1: Greedy DFS with Backtracking
 * - What I'd naturally try: Build an adjacency list where destinations are sorted. Start at JFK, pick the 
 *   first (smallest) destination, remove the ticket, and recurse. If I reach an airport with no outgoing flights 
 *   but I haven't used all tickets, I undo the choice (backtrack) and try the next lexicographical destination.
 * - Why it works: It exhaustively searches all valid paths in lexicographical order. The first one that consumes 
 *   all edges is guaranteed to be the lexicographically smallest valid itinerary.
 * - Why it's too slow: Backtracking discards massive amounts of work. If we make a wrong greedy choice early on, 
 *   we might traverse hundreds of flights perfectly, hit a dead end, and have to unwind the entire journey just 
 *   to swap one early ticket.
 * - Time Complexity: O(E^d) — because in the worst case (a dense graph with many dead ends), we explore an 
 *   exponential number of invalid path permutations before finding the one that uses all E edges.
 * - Space Complexity: O(V + E) — because we store the graph O(E) and the recursion stack can go O(E) deep.
 * 
 * Approach 2: Hierholzer's Algorithm for Eulerian Paths (The Optimum)
 * - What work is being repeated: Exploring valid sub-cycles and backtracking out of them just because they were 
 *   explored in the "wrong" order relative to a dead-end.
 * - What property removes the bottleneck: The graph has a guaranteed Eulerian path. In such a graph, if you get 
 *   stuck at a dead-end airport, it absolutely MUST be the final destination of the entire itinerary! 
 *   Instead of backtracking and saying "I shouldn't have come here yet", we can say "I will process this node 
 *   LAST". We do a Post-Order DFS: traverse all outgoing edges first, and only add the current airport to our 
 *   itinerary list when it has NO MORE outgoing edges.
 * - What I'd try: Build an adjacency list using a `PriorityQueue` for destinations (to handle lexical sorting 
 *   and O(log E) removals). DFS from "JFK". While the current airport has tickets, `poll()` the smallest one 
 *   and recurse. When the while loop finishes, push the airport to the *front* of the final itinerary list.
 * - Time Complexity: O(E log E) — because we process exactly E edges. Inserting and polling each edge from 
 *   a PriorityQueue takes O(log E) time. The traversal itself touches each edge once.
 * - Space Complexity: O(V + E) — because we store V airports and E edges in the hash map, and the DFS 
 *   recursion stack will go exactly E frames deep in the worst case. This is lean enough to be optimal.
 * - Decision: Approach 2 is exactly what I'd write in an interview. It's concise, relies on a beautiful 
 *   graph theory concept, and eliminates the nasty exponential time of backtracking.
 * 
 * 
 * 3. EDGE CASES
 * ------------------------------------------------
 * - The Early Dead-End Trap: JFK goes to A (dead end) and B (cycle back to JFK). Lexicographically, A is first. 
 *   If we add to our list pre-order, we fail. Post-order DFS handles this perfectly by bottoming out at A, 
 *   putting A at the end of the itinerary, and then seamlessly processing the B cycle.
 * - Duplicate Tickets: Multiple `["JFK", "LHR"]` tickets. A PriorityQueue handles duplicates naturally and 
 *   will just pop them sequentially.
 * - A Single Massive Cycle: e.g., JFK -> A -> B -> JFK. Post-order will unwind perfectly back to the start.
 * 
 * 
 * 4. KEY INSIGHT, DIAGRAM & DRY RUN
 * ------------------------------------------------
 * Key Insight: "Dead ends belong at the end." 
 * By using a Post-Order traversal, we let the DFS drill down until it gets stuck. Because a valid path using 
 * all tickets is guaranteed, getting stuck means we've successfully found the final node of the trip. As the 
 * recursion unwinds, we prepend the nodes, naturally arranging the cycles *before* the dead end.
 * 
 * ASCII Diagram (The Early Dead-End Trap):
 * Tickets: [JFK, NRT], [JFK, KUL], [NRT, JFK]
 * Lexical Priority at JFK: KUL (then) NRT.
 * 
 *      +----(2)----+
 *      v           |
 *     JFK --(3)--> NRT
 *      |
 *     (1)
 *      v
 *     KUL (Dead End!)
 * 
 * Dry Run (Hierholzer's Post-Order DFS):
 * Graph: 
 * JFK -> [KUL, NRT] (PriorityQueue orders KUL first)
 * NRT -> [JFK]
 * KUL -> []
 * 
 * dfs("JFK"):
 *   - Polls "KUL". Calls dfs("KUL").
 *     - dfs("KUL"): No outgoing edges. 
 *     - Add "KUL" to front of itinerary. -> List: [KUL]
 *   - Polls "NRT". Calls dfs("NRT").
 *     - dfs("NRT"): Polls "JFK". Calls dfs("JFK").
 *       - dfs("JFK"): No more outgoing edges.
 *       - Add "JFK" to front of itinerary. -> List: [JFK, KUL]
 *     - Add "NRT" to front of itinerary. -> List: [NRT, JFK, KUL]
 *   - Add "JFK" to front of itinerary. -> List: [JFK, NRT, JFK, KUL]
 * 
 * Result: ["JFK", "NRT", "JFK", "KUL"]. (Notice how KUL, the lexical favorite but logical dead-end, 
 * was gracefully pushed to the back!)
 * 
 * Pitfalls:
 * - Sorting a standard `List` and using `.remove(0)`. In Java, removing from the front of an `ArrayList` 
 *   is O(E). This bumps the time complexity up to O(E^2). Always use a `PriorityQueue` or sort descending 
 *   and remove from the back.
 * - Pre-order traversal. Adding the airport to the list *before* exploring its children requires manual 
 *   backtracking to fix dead-end traps, entirely defeating the elegance of the algorithm.
 * 
 * Pattern Recognition: 
 * - When you see: "Use EVERY edge exactly once" in a graph.
 * - Think: Eulerian Path / Hierholzer's Algorithm.
 * - Transfers to: "Valid Arrangement of Pairs", "Crack the Safe".
 * 
 * Interview Script:
 * "Since we need to use every ticket exactly once, this is fundamentally an Eulerian Path problem. If we 
 * just use greedy DFS, we might follow a lexicographically smaller path into a dead end too early, forcing 
 * expensive backtracking. Instead, I'll use Hierholzer's algorithm. I'll map each airport to a PriorityQueue 
 * of destinations to naturally handle lexical sorting. Then, I'll use a post-order DFS: I'll exhaust all 
 * outgoing flights from an airport before adding that airport to the front of my final itinerary. This 
 * guarantees that dead-ends are safely pushed to the end of the trip. That gives us O(E log E) time and O(E) space."
 * 
 * 
 * 5. FOLLOW-UPS
 * ------------------------------------------------
 * F1: What if a valid itinerary is NOT guaranteed? How do we know an Eulerian Path exists?
 *  -> Before traversing, we would calculate the in-degree and out-degree of every node. An Eulerian Path 
 *     exists if and only if at most one node has (out-degree - in-degree == 1) [the start], at most one node 
 *     has (in-degree - out-degree == 1) [the end], and all other nodes have equal in/out degrees.
 * 
 * F2: What if E is absolutely massive (e.g., 10 million) and DFS causes a StackOverflowError?
 *  -> We can convert the recursive DFS into an iterative one using an explicit `Stack<String>`. 
 *     We peek the stack, and if the top airport has tickets, we pop a ticket and push the destination. 
 *     If it has no tickets, we pop the airport from the stack and add it to our final itinerary.
 * 
 * 
 * 6. SUMMARY
 * ------------------------------------------------
 * - Core pattern: Eulerian Path via Hierholzer's Algorithm (Post-Order DFS).
 * - Key observation: Getting stuck in a graph with a guaranteed Eulerian path means you are at the final destination.
 * - Memorize: Post-order DFS + PriorityQueue adjacency list.
 * - Most common trap: Using `ArrayList.remove(0)`, ruining the time complexity.
 */

import java.util.*;

public class ReconstructItinerary {

    /**
     * OPTIMAL APPROACH: Hierholzer's Algorithm (Post-Order DFS)
     * Time Complexity: O(E log E) — E is the number of tickets. Building the graph takes O(E log E) due to PriorityQueue insertions. The DFS visits each edge exactly once, popping from the PQ in O(log E) time.
     * Space Complexity: O(V + E) — The HashMap stores V airports and E edges. The recursion stack reaches a maximum depth of E+1.
     */
    public List<String> findItinerary(List<List<String>> tickets) {
        // Step 1: Build the Adjacency List
        // Map: Source Airport -> PriorityQueue of Destination Airports
        // PriorityQueue automatically sorts the destinations lexicographically.
        Map<String, PriorityQueue<String>> flightGraph = new HashMap<>();
        
        for (List<String> ticket : tickets) {
            String from = ticket.get(0);
            String to = ticket.get(1);
            
            flightGraph.computeIfAbsent(from, k -> new PriorityQueue<>()).offer(to);
        }
        
        // LinkedList allows O(1) insertions at the front (addFirst), perfect for post-order appending.
        LinkedList<String> itinerary = new LinkedList<>();
        
        // Step 2: Traverse using Post-Order DFS
        dfs("JFK", flightGraph, itinerary);
        
        return itinerary;
    }

    private void dfs(String currentAirport, Map<String, PriorityQueue<String>> flightGraph, LinkedList<String> itinerary) {
        // Get the queue of next available destinations from this airport
        PriorityQueue<String> nextAirports = flightGraph.get(currentAirport);
        
        // While there are still outgoing flights from this airport...
        while (nextAirports != null && !nextAirports.isEmpty()) {
            // Greedily pick the lexicographically smallest destination, REMOVE it, and recurse.
            String nextDestination = nextAirports.poll();
            dfs(nextDestination, flightGraph, itinerary);
        }
        
        // POST-ORDER ACTION: 
        // We only add the current airport to the itinerary AFTER exploring all its outgoing flights.
        // By adding to the front, the very first airport to "bottom out" (the dead end) becomes the LAST element in the final list.
        itinerary.addFirst(currentAirport);
    }

    // ============================================================================
    // MAIN METHOD - TEST CASES
    // ============================================================================
    public static void main(String[] args) {
        ReconstructItinerary solver = new ReconstructItinerary();

        System.out.println("--- Testing Reconstruct Itinerary ---");

        // Test Case 1: Simple linear path
        List<List<String>> tickets1 = Arrays.asList(
            Arrays.asList("MUC", "LHR"),
            Arrays.asList("JFK", "MUC"),
            Arrays.asList("SFO", "SJC"),
            Arrays.asList("LHR", "SFO")
        );
        // Expected: ["JFK", "MUC", "LHR", "SFO", "SJC"]
        System.out.println("Test Case 1: " + solver.findItinerary(tickets1));

        // Test Case 2: Lexicographical Tie-breaking
        List<List<String>> tickets2 = Arrays.asList(
            Arrays.asList("JFK", "SFO"),
            Arrays.asList("JFK", "ATL"),
            Arrays.asList("SFO", "ATL"),
            Arrays.asList("ATL", "JFK"),
            Arrays.asList("ATL", "SFO")
        );
        // Expected: ["JFK", "ATL", "JFK", "SFO", "ATL", "SFO"]
        // (JFK -> ATL is smaller than JFK -> SFO)
        System.out.println("Test Case 2: " + solver.findItinerary(tickets2));

        // Test Case 3: The Early Dead-End Trap (From Study Notes Dry Run)
        List<List<String>> tickets3 = Arrays.asList(
            Arrays.asList("JFK", "NRT"),
            Arrays.asList("JFK", "KUL"),
            Arrays.asList("NRT", "JFK")
        );
        // Expected: ["JFK", "NRT", "JFK", "KUL"]
        // If greedy pre-order was used, it would try JFK -> KUL and get stuck.
        System.out.println("Test Case 3: " + solver.findItinerary(tickets3));

        // Test Case 4: Duplicate Tickets
        List<List<String>> tickets4 = Arrays.asList(
            Arrays.asList("JFK", "LHR"),
            Arrays.asList("JFK", "LHR"),
            Arrays.asList("LHR", "JFK")
        );
        // Expected: ["JFK", "LHR", "JFK", "LHR"]
        System.out.println("Test Case 4: " + solver.findItinerary(tickets4));
    }
}


















































import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * LeetCode 332 - Reconstruct Itinerary
 *
 * Java 21+
 *
 * =====================================================================================
 * 1. PROBLEM STATEMENT
 * =====================================================================================
 *
 * Given a list of airline tickets:
 *
 *      tickets[i] = [from, to]
 *
 * Every ticket represents one DIRECTED flight:
 *
 *      from -----> to
 *
 * We must reconstruct an itinerary satisfying:
 *
 *      1. The itinerary MUST start at "JFK".
 *
 *      2. Every ticket must be used exactly once.
 *
 *      3. A ticket can be used only in its specified direction.
 *
 *      4. If multiple valid itineraries exist, return the
 *         LEXICOGRAPHICALLY SMALLEST itinerary.
 *
 *
 * EXAMPLE:
 *
 *      tickets = [
 *          ["MUC", "LHR"],
 *          ["JFK", "MUC"],
 *          ["SFO", "SJC"],
 *          ["LHR", "SFO"]
 *      ]
 *
 *      Output:
 *
 *          ["JFK", "MUC", "LHR", "SFO", "SJC"]
 *
 *
 * IMPORTANT:
 *
 * This problem does NOT ask for:
 *
 *      - The shortest path.
 *      - The shortest number of flights.
 *      - The path with the smallest total cost.
 *      - A path that visits every airport once.
 *
 * It asks for a path that uses EVERY TICKET EXACTLY ONCE.
 *
 * An airport can appear multiple times.
 *
 * A ticket is an edge, not a vertex.
 *
 *
 * =====================================================================================
 * 2. GRAPH MODELING
 * =====================================================================================
 *
 * Model the problem as a DIRECTED MULTIGRAPH.
 *
 * VERTICES:
 *
 *      Airports.
 *
 * EDGES:
 *
 *      Flight tickets.
 *
 *      from -> to
 *
 * IMPORTANT:
 *
 * We use a MULTIGRAPH because multiple tickets may connect
 * the same pair of airports.
 *
 * For example:
 *
 *      ["JFK", "SFO"]
 *      ["JFK", "SFO"]
 *
 * These represent TWO different tickets.
 *
 * We must preserve both edges.
 *
 *
 * GRAPH PROPERTIES:
 *
 *      1. Directed graph.
 *      2. Eulerian path problem.
 *      3. Every edge must be used exactly once.
 *      4. Vertices may be visited multiple times.
 *      5. Multiple valid Eulerian paths may exist.
 *      6. We need the lexicographically smallest valid path.
 *
 *
 * =====================================================================================
 * 3. THE MOST IMPORTANT OBSERVATION: EULERIAN PATH
 * =====================================================================================
 *
 * There are two important types of graph traversal:
 *
 *
 * HAMILTONIAN PATH:
 *
 *      Visit every VERTEX exactly once.
 *
 *      Example:
 *
 *          A -> B -> C -> D
 *
 *      Every airport is visited once.
 *
 *
 * EULERIAN PATH:
 *
 *      Traverse every EDGE exactly once.
 *
 *      Vertices may be visited multiple times.
 *
 *      Example:
 *
 *          A -> B -> C -> A -> D
 *
 *      Edges are used exactly once, but airport A appears twice.
 *
 *
 * THIS PROBLEM IS AN EULERIAN PATH PROBLEM.
 *
 *
 * WHY?
 *
 *      Every ticket must be used exactly once.
 *
 *      Every ticket is a directed edge.
 *
 * Therefore:
 *
 *      Reconstruct Itinerary = Directed Eulerian Path.
 *
 *
 * The appropriate graph algorithm is:
 *
 *      HIERHOLZER'S ALGORITHM
 *
 * Hierholzer's algorithm constructs an Eulerian circuit or trail
 * by traversing unused edges and adding vertices to the result
 * after exhausting their outgoing edges.
 *
 *
 * =====================================================================================
 * 4. EULERIAN PATH CONDITIONS
 * =====================================================================================
 *
 * For a directed graph to have an Eulerian path:
 *
 * CASE 1: EULERIAN TRAIL
 *
 *      Exactly one vertex has:
 *
 *          outDegree = inDegree + 1
 *
 *      This is the starting vertex.
 *
 *      Exactly one vertex has:
 *
 *          inDegree = outDegree + 1
 *
 *      This is the ending vertex.
 *
 *      Every other vertex has:
 *
 *          inDegree = outDegree
 *
 *
 * CASE 2: EULERIAN CIRCUIT
 *
 *      Every vertex with edges has:
 *
 *          inDegree = outDegree
 *
 *      The traversal can start and end at the same vertex.
 *
 *
 * ADDITIONAL CONDITION:
 *
 *      All vertices with nonzero degree must belong to one
 *      connected component when edge directions are ignored.
 *
 *
 * FOR THIS PROBLEM:
 *
 *      We are guaranteed that a valid itinerary exists and
 *      that it starts at JFK.
 *
 * Therefore, we do not need to explicitly validate all
 * Eulerian path conditions.
 *
 *
 * =====================================================================================
 * 5. THE MOST IMPORTANT CHALLENGE: LEXICOGRAPHICAL ORDER
 * =====================================================================================
 *
 * Suppose:
 *
 *      tickets = [
 *          ["JFK", "SFO"],
 *          ["JFK", "ATL"],
 *          ["SFO", "ATL"],
 *          ["ATL", "JFK"],
 *          ["ATL", "SFO"]
 *      ]
 *
 *
 * From JFK, we have two choices:
 *
 *      JFK -> ATL
 *
 *      JFK -> SFO
 *
 * Since:
 *
 *      "ATL" < "SFO"
 *
 * We should prefer ATL.
 *
 * However, choosing the smallest immediate destination and
 * permanently committing to it is NOT sufficient.
 *
 *
 * IMPORTANT QUESTION:
 *
 * What if the lexicographically smallest outgoing edge leads
 * to a dead end while other unused tickets still need to be used?
 *
 * We cannot simply discard that edge.
 *
 * We also cannot permanently commit to a greedy route that
 * fails to consume all tickets.
 *
 *
 * THIS IS WHY WE NEED HIERHOLZER'S ALGORITHM.
 *
 * It uses:
 *
 *      1. Lexicographically ordered outgoing edges.
 *
 *      2. DFS traversal.
 *
 *      3. POSTORDER insertion.
 *
 *      4. Final reversal of the postorder result.
 *
 *
 * =====================================================================================
 * 6. APPROACH SUMMARY
 * =====================================================================================
 *
 * Let:
 *
 *      V = Number of distinct airports.
 *
 *      E = Number of tickets.
 *
 *      E <= 300.
 *
 * +------+--------------------------------+-------------------------+------------------+
 * | #    | Approach                       | Time Complexity         | Space Complexity |
 * +------+--------------------------------+-------------------------+------------------+
 * | 1    | Backtracking - Brute Force      | O(E! * E), upper bound  | O(V + E)         |
 * | 2    | DFS + Min Heap                  | O(E log E)              | O(V + E)         |
 * | 3    | Iterative Hierholzer + Min Heap | O(E log E)              | O(V + E)         |
 * | 4    | Hierholzer + Reverse Sorting    | O(E log E)              | O(V + E)         |
 * | 5    | Hierholzer + TreeMap Counts     | O(E log E)              | O(V + E)         |
 * +------+--------------------------------+-------------------------+------------------+
 *
 * RECOMMENDED INTERVIEW ORDER:
 *
 *      1. Brute-force DFS with backtracking.
 *
 *      2. Identify that every ticket must be used exactly once.
 *
 *      3. Recognize the Eulerian path pattern.
 *
 *      4. Introduce Hierholzer's algorithm.
 *
 *      5. Use a min-heap to maintain lexical ordering.
 *
 *      6. Explain why POSTORDER is necessary.
 *
 *
 * =====================================================================================
 * 7. APPROACH 1: BRUTE FORCE - DFS + BACKTRACKING
 * =====================================================================================
 *
 * IDEA:
 *
 * Try every possible valid itinerary starting from JFK.
 *
 * At each airport:
 *
 *      1. Consider all outgoing unused tickets.
 *
 *      2. Choose one ticket.
 *
 *      3. Move to the destination airport.
 *
 *      4. Mark that ticket as used.
 *
 *      5. Recursively continue.
 *
 *      6. Backtrack if the route cannot use all tickets.
 *
 *
 * IMPORTANT:
 *
 * We must track USED TICKETS, not visited airports.
 *
 * Why?
 *
 * An airport may be visited multiple times.
 *
 * Example:
 *
 *      JFK -> ATL -> JFK -> SFO
 *
 * JFK appears twice.
 *
 * That is completely valid.
 *
 * However, the same ticket cannot be used twice.
 *
 *
 * DATA STRUCTURES:
 *
 *      Map<String, List<Ticket>>
 *
 *      boolean[] used
 *
 *      List<String> currentItinerary
 *
 *
 * WHY DOES EACH TICKET NEED AN ID?
 *
 * Consider:
 *
 *      tickets = [
 *          ["JFK", "SFO"],
 *          ["JFK", "SFO"]
 *      ]
 *
 * Both tickets have identical airport endpoints.
 *
 * But they represent two separate tickets.
 *
 * We therefore assign:
 *
 *      Ticket(id=0, from=JFK, to=SFO)
 *
 *      Ticket(id=1, from=JFK, to=SFO)
 *
 * Then:
 *
 *      used[0]
 *      used[1]
 *
 * independently track both tickets.
 *
 *
 * HOW DO WE GET THE LEXICOGRAPHICALLY SMALLEST RESULT?
 *
 * Sort all outgoing tickets from every airport by destination.
 *
 * Explore them in ascending lexical order.
 *
 * DFS examines complete itineraries in lexicographical order.
 *
 * Return the FIRST itinerary that successfully uses all tickets.
 *
 * WHY?
 *
 * The first point at which two itineraries differ is the
 * destination selected by one outgoing ticket.
 *
 * Since we explore smaller destinations first, the first
 * complete itinerary is lexicographically smallest.
 *
 *
 * TIME COMPLEXITY:
 *
 *      We may explore many permutations of E tickets.
 *
 *      Coarse upper bound:
 *
 *          O(E! * E)
 *
 *      The exact complexity depends on the branching structure
 *      and number of valid partial itineraries.
 *
 * SPACE COMPLEXITY:
 *
 *      Graph:          O(V + E)
 *      Used array:     O(E)
 *      Current route:  O(E)
 *      Recursion:      O(E)
 *
 *      Total: O(V + E)
 *
 *
 * WHY NOT THE FINAL SOLUTION?
 *
 * It explores potentially factorially many ticket arrangements.
 *
 * We can solve the problem in O(E log E) with Hierholzer's algorithm.
 *
 *
 * =====================================================================================
 * 8. APPROACH 2: HIERHOLZER'S ALGORITHM + MIN HEAP + RECURSIVE DFS
 * =====================================================================================
 *
 * THIS IS THE STANDARD OPTIMAL SOLUTION.
 *
 *
 * STEP 1: BUILD THE DIRECTED ADJACENCY LIST
 * -----------------------------------------
 *
 * For every ticket:
 *
 *      from -> to
 *
 * Store:
 *
 *      graph[from].add(to)
 *
 *
 * STEP 2: MAINTAIN LEXICOGRAPHICAL ORDER
 * --------------------------------------
 *
 * Use:
 *
 *      PriorityQueue<String>
 *
 * for every airport's outgoing destinations.
 *
 * Java PriorityQueue<String> uses natural String ordering.
 *
 * Therefore, poll() returns the lexicographically smallest airport.
 *
 *
 * Example:
 *
 *      JFK -> SFO
 *      JFK -> ATL
 *      JFK -> LAX
 *
 * PriorityQueue:
 *
 *      [ATL, LAX, SFO]
 *
 * Poll order:
 *
 *      ATL
 *      LAX
 *      SFO
 *
 *
 * STEP 3: START DFS FROM JFK
 * --------------------------
 *
 * For the current airport:
 *
 *      1. Get its smallest unused outgoing destination.
 *
 *      2. Remove that ticket from the priority queue.
 *
 *      3. Recursively visit the destination.
 *
 *      4. Continue until no outgoing tickets remain.
 *
 *
 * STEP 4: POSTORDER INSERTION
 * ---------------------------
 *
 * This is the MOST IMPORTANT part.
 *
 * When an airport has no remaining outgoing tickets:
 *
 *      Add the airport to the result.
 *
 * Do not add it immediately when first visiting it.
 *
 *
 * WHY POSTORDER?
 *
 * Because a lexicographically smaller outgoing edge can lead
 * to a dead end while other tickets must still be consumed.
 *
 * Hierholzer handles these situations by constructing cycles
 * and splicing them into the final Eulerian trail.
 *
 *
 * EXAMPLE:
 *
 *      tickets = [
 *          ["JFK", "KUL"],
 *          ["JFK", "NRT"],
 *          ["NRT", "JFK"]
 *      ]
 *
 * From JFK, the lexicographically smaller choice is KUL.
 *
 * Suppose we greedily commit:
 *
 *      JFK -> KUL
 *
 * KUL has no outgoing edge.
 *
 * But NRT and JFK tickets are still unused.
 *
 * A naive greedy algorithm gets stuck.
 *
 *
 * HIERHOLZER:
 *
 *      Visit JFK -> KUL.
 *
 *      KUL has no outgoing tickets.
 *
 *      Add KUL to postorder.
 *
 *      Backtrack to JFK.
 *
 *      Continue with JFK -> NRT -> JFK.
 *
 *      Final postorder:
 *
 *          [KUL, JFK, NRT, JFK]
 *
 *      Reverse:
 *
 *          [JFK, NRT, JFK, KUL]
 *
 * This uses all tickets and is the valid itinerary.
 *
 *
 * KEY INSIGHT:
 *
 * We do not permanently commit to an edge merely because
 * it is lexicographically smallest.
 *
 * We traverse it, complete its route, and insert airports
 * only when their outgoing edges have been exhausted.
 *
 *
 * STEP 5: REVERSE THE RESULT
 * --------------------------
 *
 * DFS produces the itinerary in reverse postorder.
 *
 * Reverse the list to obtain the actual travel order.
 *
 *
 * TIME COMPLEXITY:
 *
 * Let:
 *
 *      E = Number of tickets.
 *
 * Building the adjacency heaps:
 *
 *      O(E log E)
 *
 * Each ticket is polled exactly once.
 *
 * A priority queue operation costs:
 *
 *      O(log E)
 *
 * Across all tickets:
 *
 *      O(E log E)
 *
 * Reversing the result:
 *
 *      O(E)
 *
 * Overall:
 *
 *      O(E log E)
 *
 *
 * SPACE COMPLEXITY:
 *
 *      Adjacency lists and heaps: O(V + E)
 *
 *      Recursion stack:           O(E)
 *
 *      Itinerary:                 O(E)
 *
 *      Total:                     O(V + E)
 *
 *
 * IMPORTANT:
 *
 * The problem has E <= 300, so recursive DFS is safe here.
 *
 *
 * =====================================================================================
 * 9. APPROACH 3: ITERATIVE HIERHOLZER + MIN HEAP
 * =====================================================================================
 *
 * Same algorithm, but without recursive DFS.
 *
 *
 * WHY ITERATIVE?
 *
 * Recursive DFS depth depends on the number of tickets.
 *
 * For much larger graphs, recursion can cause:
 *
 *      StackOverflowError
 *
 * Iterative Hierholzer uses an explicit stack.
 *
 *
 * DATA STRUCTURES:
 *
 *      Map<String, PriorityQueue<String>>
 *
 *      Deque<String> stack
 *
 *      List<String> reversedItinerary
 *
 *
 * ALGORITHM:
 *
 *      1. Push JFK onto the stack.
 *
 *      2. Look at the airport at the top of the stack.
 *
 *      3. If it has an unused outgoing ticket:
 *
 *              Remove its lexicographically smallest destination.
 *
 *              Push that destination onto the stack.
 *
 *      4. Otherwise:
 *
 *              Pop the airport from the stack.
 *
 *              Add it to reversedItinerary.
 *
 *      5. Repeat until the stack is empty.
 *
 *      6. Reverse the itinerary.
 *
 *
 * WHY POP ONLY WHEN NO OUTGOING EDGE REMAINS?
 *
 * This is equivalent to the postorder insertion of recursive DFS.
 *
 * An airport is added to the result only after every outgoing ticket
 * that can be consumed from it has been explored.
 *
 *
 * EXAMPLE:
 *
 *      Stack starts:
 *
 *          [JFK]
 *
 *      Choose ATL:
 *
 *          [JFK, ATL]
 *
 *      Choose JFK:
 *
 *          [JFK, ATL, JFK]
 *
 *      Choose SFO:
 *
 *          [JFK, ATL, JFK, SFO]
 *
 *      Choose ATL:
 *
 *          [JFK, ATL, JFK, SFO, ATL]
 *
 *      Choose SFO:
 *
 *          [JFK, ATL, JFK, SFO, ATL, SFO]
 *
 *      SFO has no remaining outgoing tickets.
 *
 *      Pop SFO and append to result.
 *
 *      Continue popping airports when no outgoing edges remain.
 *
 *
 * TIME COMPLEXITY:
 *
 *      O(E log E)
 *
 * SPACE COMPLEXITY:
 *
 *      O(V + E)
 *
 *
 * INTERVIEW / PRODUCTION RECOMMENDATION:
 *
 * This is the safest implementation because it avoids recursion
 * while preserving the same Hierholzer logic.
 *
 *
 * =====================================================================================
 * 10. APPROACH 4: HIERHOLZER + REVERSE-SORTED ADJACENCY LIST
 * =====================================================================================
 *
 * Instead of using PriorityQueue for every airport, we can:
 *
 *      1. Store outgoing destinations in ArrayList.
 *
 *      2. Sort each adjacency list in DESCENDING lexical order.
 *
 *      3. Always remove the LAST element.
 *
 *
 * WHY DESCENDING ORDER?
 *
 * Suppose:
 *
 *      neighbors = [ATL, LAX, SFO]
 *
 * Sort descending:
 *
 *      [SFO, LAX, ATL]
 *
 * Remove the last element:
 *
 *      ATL
 *
 * This gives the lexicographically smallest available destination.
 *
 *
 * WHY IS REMOVING THE LAST ARRAYLIST ELEMENT EFFICIENT?
 *
 *      list.remove(list.size() - 1)
 *
 * Runs in O(1).
 *
 * We avoid shifting all remaining elements.
 *
 *
 * COMPARISON:
 *
 * PriorityQueue:
 *
 *      - Each insertion: O(log degree).
 *      - Each removal:   O(log degree).
 *
 * Reverse-sorted ArrayList:
 *
 *      - Build lists.
 *      - Sort once.
 *      - Remove last in O(1).
 *
 *
 * TIME COMPLEXITY:
 *
 *      Sorting:
 *
 *          O(sum(degree * log(degree)))
 *
 *      Traversal:
 *
 *          O(E)
 *
 *      Overall:
 *
 *          O(E log E)
 *
 * SPACE COMPLEXITY:
 *
 *      O(V + E)
 *
 *
 * THIS IS ALSO AN EXCELLENT INTERVIEW SOLUTION.
 *
 *
 * =====================================================================================
 * 11. APPROACH 5: HIERHOLZER + TREE MAP / FREQUENCY COUNTS
 * =====================================================================================
 *
 * An alternative is to store:
 *
 *      Map<String, Map<String, Integer>>
 *
 * Meaning:
 *
 *      For each source airport, store the frequency of every
 *      outgoing destination.
 *
 * Example:
 *
 *      JFK -> ATL : 2
 *      JFK -> SFO : 1
 *
 * Use a TreeMap for destination ordering.
 *
 * When taking an edge:
 *
 *      1. Get the lexicographically smallest destination.
 *
 *      2. Decrease its count.
 *
 *      3. Remove the destination when its count becomes zero.
 *
 * This explicitly handles duplicate tickets.
 *
 * Complexity:
 *
 *      O(E log E)
 *
 *      Space: O(V + E)
 *
 * It is more complicated than a PriorityQueue or sorted ArrayList.
 *
 * Usually, it is unnecessary for LeetCode 332.
 *
 *
 * =====================================================================================
 * 12. WHY A GREEDY DFS WITHOUT POSTORDER IS WRONG
 * =====================================================================================
 *
 * Consider:
 *
 *      tickets = [
 *          ["JFK", "KUL"],
 *          ["JFK", "NRT"],
 *          ["NRT", "JFK"]
 *      ]
 *
 * If we always take the smallest outgoing edge and immediately
 * commit to the resulting itinerary:
 *
 *      JFK -> KUL
 *
 * We get stuck.
 *
 * But a valid itinerary exists:
 *
 *      JFK -> NRT -> JFK -> KUL
 *
 *
 * THE DIFFERENCE:
 *
 * NAIVE GREEDY:
 *
 *      Select smallest destination.
 *
 *      Permanently commit to the route.
 *
 *      Can get stuck before all tickets are used.
 *
 *
 * HIERHOLZER:
 *
 *      Select smallest unused edge.
 *
 *      Continue traversal.
 *
 *      Add a node to the final result only when its outgoing
 *      edges are exhausted.
 *
 *      Reverse postorder.
 *
 * This is how Hierholzer correctly handles cycles and dead ends.
 *
 *
 * =====================================================================================
 * 13. WHY NOT BFS?
 * =====================================================================================
 *
 * BFS solves shortest paths in unweighted graphs.
 *
 * This problem does not ask for the shortest path.
 *
 * It asks for an Eulerian trail that uses EVERY edge exactly once.
 *
 * BFS does not naturally guarantee:
 *
 *      - Every ticket is used exactly once.
 *
 *      - A valid Eulerian itinerary is constructed.
 *
 *      - Lexicographical minimality is maintained.
 *
 * Therefore:
 *
 *      BFS is not the appropriate algorithm.
 *
 *
 * =====================================================================================
 * 14. JAVA IMPLEMENTATION
 * =====================================================================================
 */
public class Solution {

    /**
     * Each ticket receives a unique ID.
     *
     * Why?
     *
     * Duplicate tickets are possible.
     *
     * Example:
     *
     *      ["JFK", "SFO"]
     *      ["JFK", "SFO"]
     *
     * These are separate tickets and must both be consumed.
     *
     * id:
     *      Unique identity of the ticket.
     *
     * from:
     *      Departure airport.
     *
     * to:
     *      Arrival airport.
     *
     * A record is appropriate because a ticket is an immutable
     * data carrier.
     */
    private record Ticket(
            int id,
            String from,
            String to
    ) {
    }


    // =================================================================================
    // COMMON CONSTANTS
    // =================================================================================

    private static final String START_AIRPORT = "JFK";


    // =================================================================================
    // COMMON HELPER 1: INPUT VALIDATION
    // =================================================================================

    /**
     * Validates the provided tickets.
     *
     * Checks:
     *
     *      1. tickets is not null.
     *      2. Every ticket contains exactly two airport codes.
     *      3. Airport codes are non-null.
     *      4. Every airport code has exactly three uppercase letters.
     *      5. Departure and arrival airports are different.
     *
     * The LeetCode constraints guarantee these conditions.
     *
     * For malformed input, we throw IllegalArgumentException.
     *
     * An empty ticket list is accepted as a generalized case.
     *
     * In that case, the itinerary is simply:
     *
     *      ["JFK"]
     *
     * Time Complexity:  O(E)
     * Space Complexity: O(1)
     */
    private void validateTickets(
            List<List<String>> tickets
    ) {

        if (tickets == null) {

            throw new IllegalArgumentException(
                    "Tickets must not be null."
            );
        }

        for (List<String> ticket : tickets) {

            if (ticket == null || ticket.size() != 2) {

                throw new IllegalArgumentException(
                        "Every ticket must contain exactly two airports."
                );
            }

            String from = ticket.get(0);

            String to = ticket.get(1);

            if (!isValidAirportCode(from)
                    || !isValidAirportCode(to)) {

                throw new IllegalArgumentException(
                        "Airport codes must contain exactly three uppercase letters."
                );
            }

            if (from.equals(to)) {

                throw new IllegalArgumentException(
                        "Departure and arrival airports must be different."
                );
            }
        }
    }


    /**
     * Checks whether an airport code contains exactly three
     * uppercase English letters.
     *
     * Examples:
     *
     *      JFK -> valid
     *      SFO -> valid
     *      LHR -> valid
     *
     *      JF  -> invalid
     *      JFK1 -> invalid
     *      jfk -> invalid
     *
     * Time:  O(1)
     * Space: O(1)
     */
    private boolean isValidAirportCode(String airport) {

        if (airport == null || airport.length() != 3) {
            return false;
        }

        for (int index = 0; index < airport.length(); index++) {

            char character = airport.charAt(index);

            if (character < 'A' || character > 'Z') {
                return false;
            }
        }

        return true;
    }


    // =================================================================================
    // COMMON HELPER 2: BUILD GRAPH USING PRIORITY QUEUES
    // =================================================================================

    /**
     * Builds a directed adjacency list using a min-heap per airport.
     *
     * Representation:
     *
     *      Map<DepartureAirport, PriorityQueue<ArrivalAirport>>
     *
     *
     * EXAMPLE:
     *
     *      tickets = [
     *          ["JFK", "SFO"],
     *          ["JFK", "ATL"],
     *          ["JFK", "LAX"]
     *      ]
     *
     * Result:
     *
     *      graph["JFK"] = PriorityQueue:
     *
     *          ATL
     *          LAX
     *          SFO
     *
     * Polling returns:
     *
     *          ATL
     *          LAX
     *          SFO
     *
     *
     * IMPORTANT:
     *
     * Do not use a Set.
     *
     * Multiple identical tickets must be preserved.
     *
     * PriorityQueue supports duplicate elements.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(E log E)
     *
     * SPACE COMPLEXITY:
     *
     *      O(V + E)
     */
    private Map<String, PriorityQueue<String>> buildMinHeapGraph(
            List<List<String>> tickets
    ) {

        Map<String, PriorityQueue<String>> graph =
                new HashMap<>();

        for (List<String> ticket : tickets) {

            String from = ticket.get(0);

            String to = ticket.get(1);

            /*
             * Create the outgoing min-heap if this is the first
             * ticket leaving this airport.
             *
             * Add the destination to the heap.
             */
            graph.computeIfAbsent(
                    from,
                    ignored -> new PriorityQueue<>()
            ).offer(to);
        }

        return graph;
    }


    // =================================================================================
    // COMMON HELPER 3: REVERSE THE POSTORDER RESULT
    // =================================================================================

    /**
     * Reverses the postorder traversal and verifies that every
     * ticket was consumed.
     *
     * Expected itinerary length:
     *
     *      Number of tickets + 1
     *
     * WHY +1?
     *
     * Every ticket connects two consecutive airports.
     *
     * If we use E tickets, we must visit E+1 airport positions.
     *
     * Example:
     *
     *      JFK -> ATL -> SFO
     *
     *      2 tickets.
     *
     *      3 airport entries.
     *
     *
     * The problem guarantees a valid itinerary.
     *
     * This verification is defensive.
     */
    private List<String> finalizeItinerary(
            List<String> postorder,
            int ticketCount
    ) {

        if (postorder.size() != ticketCount + 1) {

            throw new IllegalArgumentException(
                    "The supplied tickets do not form a valid itinerary starting at JFK."
            );
        }

        /*
         * Hierholzer produces the itinerary in reverse postorder.
         *
         * Reverse it to obtain the actual travel sequence.
         */
        Collections.reverse(postorder);

        return postorder;
    }


    // =================================================================================
    // APPROACH 1: BRUTE FORCE - DFS + BACKTRACKING
    // =================================================================================

    /**
     * Brute-force solution using backtracking.
     *
     *
     * IDEA:
     *
     * Explore every possible itinerary beginning at JFK.
     *
     * Return the first complete itinerary that uses all tickets.
     *
     *
     * LEXICOGRAPHICAL STRATEGY:
     *
     * Sort every airport's outgoing tickets by destination.
     *
     * Explore destinations in ascending order.
     *
     * DFS therefore explores complete candidate itineraries
     * in lexical order.
     *
     * The first complete itinerary is the lexicographically
     * smallest valid itinerary.
     *
     *
     * WHY TRACK TICKET IDS?
     *
     * Because duplicate tickets must remain independent.
     *
     * A boolean[] used array tracks ticket usage.
     *
     *
     * WHY NOT TRACK VISITED AIRPORTS?
     *
     * Airports can be visited multiple times.
     *
     * We must track used EDGES, not visited VERTICES.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(E! * E) coarse upper bound.
     *
     * SPACE COMPLEXITY:
     *
     *      O(V + E)
     *
     *
     * THIS IS ONLY THE EDUCATIONAL BRUTE-FORCE SOLUTION.
     */
    public List<String> findItineraryBruteForce(
            List<List<String>> tickets
    ) {

        validateTickets(tickets);

        int ticketCount = tickets.size();

        /*
         * With no tickets, the itinerary contains only the
         * mandatory starting airport.
         */
        if (ticketCount == 0) {
            return new ArrayList<>(List.of(START_AIRPORT));
        }

        /*
         * Build adjacency lists containing ticket objects.
         *
         * Ticket IDs distinguish duplicate flights.
         */
        Map<String, List<Ticket>> graph = new HashMap<>();

        for (int ticketId = 0;
             ticketId < ticketCount;
             ticketId++) {

            List<String> ticket = tickets.get(ticketId);

            String from = ticket.get(0);

            String to = ticket.get(1);

            Ticket ticketEntry = new Ticket(
                    ticketId,
                    from,
                    to
            );

            graph.computeIfAbsent(
                    from,
                    ignored -> new ArrayList<>()
            ).add(ticketEntry);
        }

        /*
         * Sort outgoing tickets lexicographically.
         *
         * If two tickets have the same destination, ticket ID
         * provides deterministic ordering.
         */
        Comparator<Ticket> ticketComparator =
                Comparator.comparing(Ticket::to)
                        .thenComparingInt(Ticket::id);

        for (List<Ticket> outgoingTickets : graph.values()) {

            outgoingTickets.sort(ticketComparator);
        }

        /*
         * Tracks whether each individual ticket has been used.
         */
        boolean[] used = new boolean[ticketCount];

        /*
         * Current candidate itinerary.
         *
         * Start at JFK.
         */
        List<String> currentItinerary = new ArrayList<>();

        currentItinerary.add(START_AIRPORT);

        boolean itineraryFound = backtrackItinerary(
                START_AIRPORT,
                ticketCount,
                graph,
                used,
                currentItinerary
        );

        if (!itineraryFound) {

            throw new IllegalArgumentException(
                    "No valid itinerary uses all supplied tickets from JFK."
            );
        }

        /*
         * The current itinerary is already the lexicographically
         * smallest complete route because DFS explores sorted
         * destinations in ascending order.
         */
        return currentItinerary;
    }


    /**
     * Recursive brute-force helper.
     *
     * currentAirport:
     *      Airport where we are currently positioned.
     *
     * ticketCount:
     *      Total number of tickets.
     *
     * graph:
     *      Airport -> sorted outgoing ticket list.
     *
     * used:
     *      Tracks tickets already consumed.
     *
     * currentItinerary:
     *      Current route under construction.
     *
     * Return:
     *
     *      true if a complete itinerary using all tickets is found.
     */
    private boolean backtrackItinerary(
            String currentAirport,
            int ticketCount,
            Map<String, List<Ticket>> graph,
            boolean[] used,
            List<String> currentItinerary
    ) {

        /*
         * BASE CASE:
         *
         * If the route contains E+1 airports, then it has used
         * exactly E tickets.
         *
         * Every ticket has been consumed once.
         */
        if (currentItinerary.size() == ticketCount + 1) {
            return true;
        }

        /*
         * Get all outgoing tickets from the current airport.
         *
         * If no outgoing ticket exists, this branch may be a dead end.
         */
        List<Ticket> outgoingTickets =
                graph.getOrDefault(
                        currentAirport,
                        List.of()
                );

        /*
         * Explore outgoing tickets in lexical order.
         */
        for (Ticket ticket : outgoingTickets) {

            int ticketId = ticket.id();

            /*
             * This ticket was already used by the current path.
             */
            if (used[ticketId]) {
                continue;
            }

            /*
             * Choose this ticket.
             */
            used[ticketId] = true;

            /*
             * Add its destination to the itinerary.
             */
            currentItinerary.add(ticket.to());

            /*
             * Recursively continue from the destination airport.
             */
            boolean found = backtrackItinerary(
                    ticket.to(),
                    ticketCount,
                    graph,
                    used,
                    currentItinerary
            );

            /*
             * If a complete itinerary was found, return immediately.
             *
             * Since choices were explored in lexical order,
             * this is the smallest complete itinerary.
             */
            if (found) {
                return true;
            }

            /*
             * BACKTRACK:
             *
             * This ticket did not lead to a complete itinerary.
             *
             * Undo the choice and try the next available ticket.
             */
            currentItinerary.remove(
                    currentItinerary.size() - 1
            );

            used[ticketId] = false;
        }

        /*
         * None of the available outgoing tickets led to a
         * complete itinerary.
         */
        return false;
    }


    // =================================================================================
    // APPROACH 2: HIERHOLZER - RECURSIVE DFS + MIN HEAP
    // =================================================================================

    /**
     * STANDARD OPTIMAL SOLUTION.
     *
     * Hierholzer's algorithm using recursive DFS and a min-heap.
     *
     *
     * MAIN IDEA:
     *
     *      1. Build an adjacency list using PriorityQueue.
     *
     *      2. Start DFS from JFK.
     *
     *      3. Always consume the smallest outgoing unused ticket.
     *
     *      4. Add the current airport to the result only after
     *         all of its outgoing tickets have been consumed.
     *
     *      5. Reverse the final postorder result.
     *
     *
     * WHY POSTORDER?
     *
     * Because selecting an edge does not mean we should
     * immediately commit that edge to its final itinerary position.
     *
     * We must finish the route reachable through that edge first.
     *
     * Hierholzer handles dead ends and cycles by adding airports
     * only when their outgoing edges have been exhausted.
     *
     *
     * EXAMPLE:
     *
     *      JFK -> KUL
     *      JFK -> NRT
     *      NRT -> JFK
     *
     * KUL is lexicographically smaller than NRT.
     *
     * Recursive DFS visits KUL first.
     *
     * KUL has no outgoing ticket, so it is added to postorder.
     *
     * DFS returns to JFK and consumes the remaining tickets.
     *
     * Reversing postorder places KUL at the correct final position.
     *
     *
     * WHY DOES THIS USE ALL TICKETS?
     *
     * Every ticket is removed from its source's priority queue
     * exactly once.
     *
     * A ticket cannot be consumed a second time because it is
     * physically removed from the adjacency structure.
     *
     *
     * TIME COMPLEXITY:
     *
     *      Build adjacency heaps: O(E log E)
     *
     *      Consume E tickets:
     *
     *          O(E log E)
     *
     *      Reverse result:
     *
     *          O(E)
     *
     *      Total: O(E log E)
     *
     * SPACE COMPLEXITY:
     *
     *      Graph:             O(V + E)
     *      Recursion stack:   O(E)
     *      Itinerary:         O(E)
     *
     *      Total: O(V + E)
     *
     *
     * CONSTRAINT:
     *
     *      E <= 300
     *
     * Recursive DFS depth is safe for the given problem.
     */
    public List<String> findItineraryHierholzerRecursive(
            List<List<String>> tickets
    ) {

        validateTickets(tickets);

        if (tickets.isEmpty()) {
            return new ArrayList<>(List.of(START_AIRPORT));
        }

        /*
         * STEP 1:
         *
         * Build the directed adjacency list with min-heaps.
         */
        Map<String, PriorityQueue<String>> graph =
                buildMinHeapGraph(tickets);

        /*
         * Stores vertices in reverse itinerary order.
         *
         * This is postorder traversal.
         */
        List<String> postorder = new ArrayList<>(
                tickets.size() + 1
        );

        /*
         * STEP 2:
         *
         * Start Hierholzer DFS from JFK.
         */
        visitAirportRecursive(
                START_AIRPORT,
                graph,
                postorder
        );

        /*
         * STEP 3:
         *
         * Reverse postorder and verify all tickets were consumed.
         */
        return finalizeItinerary(
                postorder,
                tickets.size()
        );
    }


    /**
     * Recursive Hierholzer DFS.
     *
     * currentAirport:
     *      Current airport.
     *
     * graph:
     *      Min-heap adjacency list.
     *
     * postorder:
     *      Stores airports after all outgoing tickets are exhausted.
     *
     *
     * CORE LOGIC:
     *
     *      while outgoing ticket exists:
     *
     *          Take smallest destination.
     *
     *          Recursively visit destination.
     *
     *      Add current airport to postorder.
     */
    private void visitAirportRecursive(
            String currentAirport,
            Map<String, PriorityQueue<String>> graph,
            List<String> postorder
    ) {

        /*
         * Get the outgoing min-heap for this airport.
         *
         * An airport may appear only as a destination and may
         * therefore have no adjacency entry.
         */
        PriorityQueue<String> outgoingAirports =
                graph.get(currentAirport);

        /*
         * Continue until no unused outgoing ticket remains.
         */
        while (outgoingAirports != null
                && !outgoingAirports.isEmpty()) {

            /*
             * Remove the lexicographically smallest destination.
             *
             * This physically consumes the ticket.
             */
            String nextAirport = outgoingAirports.poll();

            /*
             * Explore the route from that destination.
             */
            visitAirportRecursive(
                    nextAirport,
                    graph,
                    postorder
            );
        }

        /*
         * POSTORDER INSERTION:
         *
         * Add the current airport only after every outgoing
         * ticket has been consumed.
         *
         * The resulting list is in reverse itinerary order.
         */
        postorder.add(currentAirport);
    }


    // =================================================================================
    // APPROACH 3: ITERATIVE HIERHOLZER - MIN HEAP + STACK
    // =================================================================================

    /**
     * OPTIMAL ITERATIVE SOLUTION.
     *
     * This is the recommended final implementation.
     *
     *
     * WHY ITERATIVE?
     *
     * Recursive Hierholzer is elegant, but a larger graph may
     * produce a deep recursion stack.
     *
     * Iterative traversal avoids StackOverflowError.
     *
     *
     * DATA STRUCTURES:
     *
     *      Map<String, PriorityQueue<String>> graph
     *
     *      Deque<String> stack
     *
     *      List<String> reversedItinerary
     *
     *
     * ALGORITHM:
     *
     *      1. Push JFK onto the stack.
     *
     *      2. Inspect the airport at stack.peek().
     *
     *      3. If it has an unused outgoing ticket:
     *
     *              Poll the smallest destination.
     *
     *              Push that destination onto the stack.
     *
     *      4. Otherwise:
     *
     *              Pop the airport from the stack.
     *
     *              Add it to reversedItinerary.
     *
     *      5. Continue until the stack becomes empty.
     *
     *      6. Reverse the resulting list.
     *
     *
     * IMPORTANT:
     *
     * The stack represents the current traversal path.
     *
     * An airport is removed from the stack only when all its
     * outgoing tickets have already been consumed.
     *
     *
     * WHY IS THIS EQUIVALENT TO RECURSIVE DFS?
     *
     * Recursive implementation:
     *
     *      Call next airport.
     *
     *      Return after its outgoing tickets are exhausted.
     *
     *      Add current airport to postorder.
     *
     *
     * Iterative implementation:
     *
     *      Push next airport.
     *
     *      Pop current airport after its outgoing tickets are exhausted.
     *
     *      Add popped airport to reverse itinerary.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(E log E)
     *
     * SPACE COMPLEXITY:
     *
     *      O(V + E)
     *
     *
     * RECOMMENDED FOR LEETCODE:
     *
     *      This is the method used by the main entry point.
     */
    public List<String> findItineraryHierholzerIterative(
            List<List<String>> tickets
    ) {

        validateTickets(tickets);

        if (tickets.isEmpty()) {
            return new ArrayList<>(List.of(START_AIRPORT));
        }

        /*
         * STEP 1:
         *
         * Build the adjacency list.
         */
        Map<String, PriorityQueue<String>> graph =
                buildMinHeapGraph(tickets);

        /*
         * STEP 2:
         *
         * Initialize the explicit stack with JFK.
         *
         * ArrayDeque is preferred over Stack:
         *
         *      - Stack is a legacy synchronized class.
         *      - ArrayDeque is generally more efficient.
         *      - ArrayDeque supports push, pop and peek.
         */
        Deque<String> stack = new ArrayDeque<>();

        stack.push(START_AIRPORT);

        /*
         * STEP 3:
         *
         * Store airports in reverse itinerary order.
         */
        List<String> reversedItinerary =
                new ArrayList<>(tickets.size() + 1);

        /*
         * STEP 4:
         *
         * Iterative Hierholzer traversal.
         */
        while (!stack.isEmpty()) {

            /*
             * Inspect the airport at the top of the stack.
             */
            String currentAirport = stack.peek();

            /*
             * Get its available outgoing tickets.
             */
            PriorityQueue<String> outgoingAirports =
                    graph.get(currentAirport);

            /*
             * CASE 1:
             *
             * There is an unused outgoing ticket.
             *
             * Select the lexicographically smallest destination.
             */
            if (outgoingAirports != null
                    && !outgoingAirports.isEmpty()) {

                /*
                 * Consume one ticket.
                 */
                String nextAirport = outgoingAirports.poll();

                /*
                 * Move forward by pushing the destination.
                 */
                stack.push(nextAirport);
            }

            /*
             * CASE 2:
             *
             * No unused outgoing ticket remains.
             *
             * We have completed the route from this airport
             * as far as possible.
             *
             * This is the iterative equivalent of recursive
             * postorder insertion.
             */
            else {

                /*
                 * Remove the airport from the current path.
                 */
                String completedAirport = stack.pop();

                /*
                 * Append it to the reverse itinerary.
                 */
                reversedItinerary.add(completedAirport);
            }
        }

        /*
         * STEP 5:
         *
         * Reverse postorder to produce the actual itinerary.
         */
        return finalizeItinerary(
                reversedItinerary,
                tickets.size()
        );
    }


    // =================================================================================
    // APPROACH 4: HIERHOLZER - REVERSE-SORTED ADJACENCY LIST
    // =================================================================================

    /**
     * Iterative Hierholzer using ArrayList instead of PriorityQueue.
     *
     *
     * IDEA:
     *
     * Instead of maintaining a min-heap for every airport:
     *
     *      1. Build List<String> adjacency lists.
     *
     *      2. Sort every list in DESCENDING lexical order.
     *
     *      3. Always remove the LAST element.
     *
     *
     * EXAMPLE:
     *
     *      Original:
     *
     *          [SFO, ATL, LAX]
     *
     *      Descending sort:
     *
     *          [SFO, LAX, ATL]
     *
     *      Remove last:
     *
     *          ATL
     *
     *      This gives the smallest destination.
     *
     *
     * WHY REMOVE FROM THE END?
     *
     * ArrayList.remove(lastIndex) takes O(1).
     *
     * Removing from index 0 would require shifting the remaining
     * elements and could cost O(degree).
     *
     *
     * ALGORITHM:
     *
     *      Exactly the same as iterative Hierholzer.
     *
     *      Only the adjacency structure and edge extraction differ.
     *
     *
     * TIME COMPLEXITY:
     *
     *      Build adjacency lists: O(E)
     *
     *      Sort all adjacency lists:
     *
     *          O(sum(degree * log(degree)))
     *
     *          <= O(E log E)
     *
     *      Consume all edges:
     *
     *          O(E)
     *
     *      Reverse itinerary:
     *
     *          O(E)
     *
     *      Total: O(E log E)
     *
     *
     * SPACE COMPLEXITY:
     *
     *      O(V + E)
     *
     *
     * INTERVIEW VALUE:
     *
     * This is a very good alternative to the PriorityQueue solution.
     *
     * It often has lower constant-factor overhead.
     */
    public List<String> findItineraryHierholzerSortedAdjacency(
            List<List<String>> tickets
    ) {

        validateTickets(tickets);

        if (tickets.isEmpty()) {
            return new ArrayList<>(List.of(START_AIRPORT));
        }

        /*
         * Build ordinary adjacency lists.
         *
         * Every duplicate ticket is inserted separately.
         */
        Map<String, List<String>> graph = new HashMap<>();

        for (List<String> ticket : tickets) {

            String from = ticket.get(0);

            String to = ticket.get(1);

            graph.computeIfAbsent(
                    from,
                    ignored -> new ArrayList<>()
            ).add(to);
        }

        /*
         * Sort every adjacency list in REVERSE lexical order.
         *
         * We will remove elements from the end.
         */
        for (List<String> destinations : graph.values()) {

            destinations.sort(
                    Comparator.reverseOrder()
            );
        }

        /*
         * Explicit Hierholzer stack.
         */
        Deque<String> stack = new ArrayDeque<>();

        stack.push(START_AIRPORT);

        /*
         * Stores reverse postorder.
         */
        List<String> reversedItinerary =
                new ArrayList<>(tickets.size() + 1);

        while (!stack.isEmpty()) {

            String currentAirport = stack.peek();

            List<String> destinations = graph.get(currentAirport);

            /*
             * If outgoing tickets remain, consume the smallest.
             *
             * Because the list is sorted descending, the smallest
             * element is at the final index.
             */
            if (destinations != null && !destinations.isEmpty()) {

                String nextAirport =
                        destinations.remove(destinations.size() - 1);

                stack.push(nextAirport);
            }

            /*
             * Otherwise, append this airport in postorder.
             */
            else {

                reversedItinerary.add(stack.pop());
            }
        }

        return finalizeItinerary(
                reversedItinerary,
                tickets.size()
        );
    }


    // =================================================================================
    // APPROACH 5: HIERHOLZER - TREE MAP + FREQUENCY COUNTS
    // =================================================================================

    /**
     * Another valid implementation that explicitly counts duplicate tickets.
     *
     *
     * GRAPH REPRESENTATION:
     *
     *      Map<String, Map<String, Integer>>
     *
     * For every source:
     *
     *      Store destination -> number of tickets.
     *
     *
     * EXAMPLE:
     *
     *      tickets = [
     *          ["JFK", "SFO"],
     *          ["JFK", "SFO"],
     *          ["JFK", "ATL"]
     *      ]
     *
     * Representation:
     *
     *      JFK:
     *
     *          ATL -> 1
     *          SFO -> 2
     *
     * Use TreeMap to maintain destinations in lexical order.
     *
     *
     * WHEN CONSUMING A TICKET:
     *
     *      1. Obtain the smallest destination.
     *
     *      2. Decrement its count.
     *
     *      3. Remove the destination if count becomes zero.
     *
     *
     * TIME:
     *
     *      O(E log E)
     *
     * SPACE:
     *
     *      O(V + E)
     *
     *
     * WHY IS THIS NOT THE DEFAULT?
     *
     * PriorityQueue is simpler.
     *
     * This implementation is useful when we explicitly need
     * multiplicity counts rather than storing every duplicate
     * destination separately.
     */
    public List<String> findItineraryHierholzerTreeMap(
            List<List<String>> tickets
    ) {

        validateTickets(tickets);

        if (tickets.isEmpty()) {
            return new ArrayList<>(List.of(START_AIRPORT));
        }

        /*
         * Source -> lexicographically sorted destination frequencies.
         *
         * TreeMap automatically maintains destination ordering.
         */
        Map<String, java.util.TreeMap<String, Integer>> graph =
                new HashMap<>();

        /*
         * Build the frequency-based adjacency map.
         */
        for (List<String> ticket : tickets) {

            String from = ticket.get(0);

            String to = ticket.get(1);

            graph.computeIfAbsent(
                    from,
                    ignored -> new java.util.TreeMap<>()
            ).merge(to, 1, Integer::sum);
        }

        Deque<String> stack = new ArrayDeque<>();

        stack.push(START_AIRPORT);

        List<String> reversedItinerary =
                new ArrayList<>(tickets.size() + 1);

        while (!stack.isEmpty()) {

            String currentAirport = stack.peek();

            java.util.TreeMap<String, Integer> destinations =
                    graph.get(currentAirport);

            if (destinations != null && !destinations.isEmpty()) {

                /*
                 * Obtain the lexicographically smallest destination.
                 */
                Map.Entry<String, Integer> smallestEntry =
                        destinations.firstEntry();

                String nextAirport = smallestEntry.getKey();

                int remainingCount = smallestEntry.getValue();

                /*
                 * Consume one occurrence of this ticket.
                 */
                if (remainingCount == 1) {

                    destinations.remove(nextAirport);

                } else {

                    destinations.put(
                            nextAirport,
                            remainingCount - 1
                    );
                }

                stack.push(nextAirport);
            }

            else {

                reversedItinerary.add(stack.pop());
            }
        }

        return finalizeItinerary(
                reversedItinerary,
                tickets.size()
        );
    }


    // =================================================================================
    // 15. LEETCODE ENTRY POINT
    // =================================================================================

    /**
     * LeetCode-compatible method:
     *
     *      public List<String> findItinerary(List<List<String>> tickets)
     *
     *
     * RECOMMENDED SOLUTION:
     *
     *      Iterative Hierholzer + Min Heap.
     *
     *
     * WHY THIS IMPLEMENTATION?
     *
     *      1. Uses every ticket exactly once.
     *
     *      2. Handles repeated airport visits.
     *
     *      3. Handles duplicate tickets.
     *
     *      4. Maintains lexicographical ordering.
     *
     *      5. Handles cycles and dead ends.
     *
     *      6. Uses postorder insertion to construct a valid Eulerian trail.
     *
     *      7. Avoids recursive stack usage.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(E log E)
     *
     * SPACE COMPLEXITY:
     *
     *      O(V + E)
     */
    public List<String> findItinerary(
            List<List<String>> tickets
    ) {

        return findItineraryHierholzerIterative(tickets);
    }


    // =================================================================================
    // 16. EXAMPLE 1 - COMPLETE DRY RUN
    // =================================================================================

    /*
     *
     * INPUT:
     *
     *      tickets = [
     *          ["MUC", "LHR"],
     *          ["JFK", "MUC"],
     *          ["SFO", "SJC"],
     *          ["LHR", "SFO"]
     *      ]
     *
     *
     * STEP 1: BUILD THE GRAPH
     * ----------------------
     *
     *      JFK -> MUC
     *
     *      MUC -> LHR
     *
     *      LHR -> SFO
     *
     *      SFO -> SJC
     *
     *
     * STEP 2: START FROM JFK
     * ----------------------
     *
     *      Stack:
     *
     *          [JFK]
     *
     *
     * STEP 3: FOLLOW AVAILABLE EDGES
     * ------------------------------
     *
     *      JFK -> MUC
     *
     *      Stack:
     *
     *          [JFK, MUC]
     *
     *
     *      MUC -> LHR
     *
     *      Stack:
     *
     *          [JFK, MUC, LHR]
     *
     *
     *      LHR -> SFO
     *
     *      Stack:
     *
     *          [JFK, MUC, LHR, SFO]
     *
     *
     *      SFO -> SJC
     *
     *      Stack:
     *
     *          [JFK, MUC, LHR, SFO, SJC]
     *
     *
     * STEP 4: REACH DEAD END
     * ---------------------
     *
     *      SJC has no outgoing tickets.
     *
     *      Pop SJC.
     *
     *      reversedItinerary = [SJC]
     *
     *
     *      SFO has no outgoing tickets.
     *
     *      Pop SFO.
     *
     *      reversedItinerary = [SJC, SFO]
     *
     *
     *      LHR has no outgoing tickets.
     *
     *      Pop LHR.
     *
     *      reversedItinerary = [SJC, SFO, LHR]
     *
     *
     *      MUC has no outgoing tickets.
     *
     *      Pop MUC.
     *
     *      reversedItinerary = [SJC, SFO, LHR, MUC]
     *
     *
     *      JFK has no outgoing tickets.
     *
     *      Pop JFK.
     *
     *      reversedItinerary = [SJC, SFO, LHR, MUC, JFK]
     *
     *
     * STEP 5: REVERSE
     * ---------------
     *
     *      ["JFK", "MUC", "LHR", "SFO", "SJC"]
     *
     *
     * OUTPUT:
     *
     *      ["JFK", "MUC", "LHR", "SFO", "SJC"]
     *
     *
     * =====================================================================================
     * 17. EXAMPLE 2 - COMPLETE DRY RUN
     * =====================================================================================
     *
     * INPUT:
     *
     *      tickets = [
     *          ["JFK", "SFO"],
     *          ["JFK", "ATL"],
     *          ["SFO", "ATL"],
     *          ["ATL", "JFK"],
     *          ["ATL", "SFO"]
     *      ]
     *
     *
     * STEP 1: BUILD THE PRIORITY QUEUE GRAPH
     * --------------------------------------
     *
     *      JFK:
     *
     *          [ATL, SFO]
     *
     *      ATL:
     *
     *          [JFK, SFO]
     *
     *      SFO:
     *
     *          [ATL]
     *
     *
     * STEP 2: START AT JFK
     * --------------------
     *
     *      Stack:
     *
     *          [JFK]
     *
     *
     * STEP 3: FOLLOW THE SMALLEST UNUSED DESTINATION
     * -----------------------------------------------
     *
     *      JFK -> ATL
     *
     *      Stack:
     *
     *          [JFK, ATL]
     *
     *
     *      ATL -> JFK
     *
     *      Stack:
     *
     *          [JFK, ATL, JFK]
     *
     *
     *      JFK -> SFO
     *
     *      Stack:
     *
     *          [JFK, ATL, JFK, SFO]
     *
     *
     *      SFO -> ATL
     *
     *      Stack:
     *
     *          [JFK, ATL, JFK, SFO, ATL]
     *
     *
     *      ATL -> SFO
     *
     *      Stack:
     *
     *          [JFK, ATL, JFK, SFO, ATL, SFO]
     *
     *
     * STEP 4: DEAD END AND POSTORDER
     * -----------------------------
     *
     * SFO has no outgoing ticket.
     *
     * Pop SFO:
     *
     *      [SFO]
     *
     *
     * Pop ATL:
     *
     *      [SFO, ATL]
     *
     *
     * Pop SFO:
     *
     *      [SFO, ATL, SFO]
     *
     *
     * Pop JFK:
     *
     *      [SFO, ATL, SFO, JFK]
     *
     *
     * Pop ATL:
     *
     *      [SFO, ATL, SFO, JFK, ATL]
     *
     *
     * Pop JFK:
     *
     *      [SFO, ATL, SFO, JFK, ATL, JFK]
     *
     *
     * STEP 5: REVERSE
     * ---------------
     *
     *      ["JFK", "ATL", "JFK", "SFO", "ATL", "SFO"]
     *
     *
     * OUTPUT:
     *
     *      ["JFK", "ATL", "JFK", "SFO", "ATL", "SFO"]
     *
     *
     * ALTERNATIVE VALID ITINERARY:
     *
     *      ["JFK", "SFO", "ATL", "JFK", "ATL", "SFO"]
     *
     *
     * WHICH ONE IS LEXICOGRAPHICALLY SMALLER?
     *
     * Compare:
     *
     *      Expected:
     *
     *          JFK, ATL, ...
     *
     *      Alternative:
     *
     *          JFK, SFO, ...
     *
     * The first airports are equal:
     *
     *      JFK == JFK
     *
     * At the second airport:
     *
     *      ATL < SFO
     *
     * Therefore, the expected itinerary is smaller.
     *
     *
     * =====================================================================================
     * 18. EXAMPLE 3 - THE DEAD-END CASE
     * =====================================================================================
     *
     * INPUT:
     *
     *      tickets = [
     *          ["JFK", "KUL"],
     *          ["JFK", "NRT"],
     *          ["NRT", "JFK"]
     *      ]
     *
     *
     * GRAPH:
     *
     *      JFK -> KUL
     *
     *      JFK -> NRT
     *
     *      NRT -> JFK
     *
     *
     * IMPORTANT:
     *
     * The smallest destination from JFK is KUL.
     *
     * But KUL has no outgoing tickets.
     *
     *
     * NAIVE GREEDY:
     *
     *      JFK -> KUL
     *
     *      Stuck.
     *
     *      NRT and JFK tickets remain unused.
     *
     *
     * HIERHOLZER:
     *
     *      Visit KUL first.
     *
     *      KUL reaches a dead end.
     *
     *      Append KUL to postorder.
     *
     *      Backtrack to JFK.
     *
     *      Continue:
     *
     *          JFK -> NRT -> JFK
     *
     *      Postorder:
     *
     *          [KUL, JFK, NRT, JFK]
     *
     *      Reverse:
     *
     *          [JFK, NRT, JFK, KUL]
     *
     *
     * OUTPUT:
     *
     *      ["JFK", "NRT", "JFK", "KUL"]
     *
     *
     * THIS IS WHY POSTORDER INSERTION IS ESSENTIAL.
     *
     *
     * =====================================================================================
     * 19. EXAMPLE 4 - DUPLICATE TICKETS
     * =====================================================================================
     *
     * INPUT:
     *
     *      tickets = [
     *          ["JFK", "SFO"],
     *          ["JFK", "SFO"],
     *          ["SFO", "JFK"],
     *          ["SFO", "JFK"]
     *      ]
     *
     *
     * OUTPUT:
     *
     *      ["JFK", "SFO", "JFK", "SFO", "JFK"]
     *
     *
     * WHY DOES THIS WORK?
     *
     * The adjacency priority queue contains two separate entries
     * for SFO and two separate entries for JFK.
     *
     * Each poll consumes exactly one ticket.
     *
     * No Set is used, so duplicates are preserved.
     *
     *
     * =====================================================================================
     * 20. IMPORTANT EDGE CASES
     * =====================================================================================
     *
     *
     * CASE 1: ONE TICKET
     * -----------------
     *
     *      tickets = [
     *          ["JFK", "SFO"]
     *      ]
     *
     *      Output:
     *
     *          ["JFK", "SFO"]
     *
     *
     * CASE 2: ONE AIRPORT APPEARS MULTIPLE TIMES
     * ------------------------------------------
     *
     *      tickets = [
     *          ["JFK", "ATL"],
     *          ["ATL", "JFK"],
     *          ["JFK", "SFO"]
     *      ]
     *
     *      Valid itinerary:
     *
     *          ["JFK", "ATL", "JFK", "SFO"]
     *
     *
     * CASE 3: EULERIAN CIRCUIT
     * ------------------------
     *
     *      tickets = [
     *          ["JFK", "ATL"],
     *          ["ATL", "SFO"],
     *          ["SFO", "JFK"]
     *      ]
     *
     *      Output:
     *
     *          ["JFK", "ATL", "SFO", "JFK"]
     *
     * The starting and ending airport are the same.
     *
     *
     * CASE 4: MULTIPLE OUTGOING DESTINATIONS
     * --------------------------------------
     *
     *      tickets = [
     *          ["JFK", "SFO"],
     *          ["JFK", "ATL"]
     *      ]
     *
     * This is not a valid complete itinerary unless the remaining
     * flights provide a way to consume both tickets in one route.
     *
     * The problem guarantees a valid itinerary.
     *
     *
     * CASE 5: DUPLICATE TICKETS
     * ------------------------
     *
     * Multiple identical flights are stored and consumed separately.
     *
     *
     * CASE 6: AIRPORT HAS NO OUTGOING TICKETS
     * ---------------------------------------
     *
     * It can still be part of the itinerary as a destination.
     *
     * A missing adjacency entry is treated as an empty outgoing list.
     *
     *
     * CASE 7: EMPTY TICKET LIST
     * -------------------------
     *
     * Not part of the problem constraints.
     *
     * Generalized output:
     *
     *      ["JFK"]
     *
     *
     * CASE 8: NULL TICKETS
     * -------------------
     *
     * Defensive implementation throws IllegalArgumentException.
     *
     *
     * CASE 9: INVALID AIRPORT CODE
     * ----------------------------
     *
     * The implementation throws IllegalArgumentException.
     *
     *
     * IMPORTANT EDGE-CASE CHECKLIST:
     *
     *      [x] One ticket.
     *      [x] Multiple outgoing destinations.
     *      [x] Multiple valid itineraries.
     *      [x] Lexical ordering.
     *      [x] Dead-end airport.
     *      [x] Cycles.
     *      [x] Eulerian circuit.
     *      [x] Eulerian trail.
     *      [x] Duplicate tickets.
     *      [x] Repeated airport visits.
     *      [x] Airport with no outgoing tickets.
     *      [x] Empty input (generalized).
     *      [x] Null input.
     *      [x] Invalid airport codes.
     *
     *
     * =====================================================================================
     * 21. WHY HIERHOLZER'S ALGORITHM IS CORRECT
     * =====================================================================================
     *
     * We need to establish two properties:
     *
     *      1. The algorithm uses every ticket exactly once.
     *
     *      2. The resulting itinerary is lexicographically smallest.
     *
     *
     * PROPERTY 1: EVERY TICKET IS USED EXACTLY ONCE
     * ---------------------------------------------
     *
     * Every ticket is stored as one outgoing entry in the adjacency list.
     *
     * Whenever the algorithm traverses an edge:
     *
     *      It removes that edge from the adjacency structure.
     *
     * Therefore:
     *
     *      An edge cannot be traversed twice.
     *
     * The algorithm continues until every reachable outgoing edge
     * has been consumed.
     *
     * Under the valid Eulerian itinerary guarantee, all tickets
     * are reachable from JFK through the traversal.
     *
     * The final itinerary contains:
     *
     *      E + 1 airports.
     *
     * Therefore, all E tickets have been used exactly once.
     *
     *
     * PROPERTY 2: EULERIAN TRAIL CONSTRUCTION
     * ---------------------------------------
     *
     * Hierholzer's algorithm adds a vertex to the result only when
     * no unused outgoing edges remain.
     *
     * If an edge leads to another cycle or a route that later
     * reconnects to an already visited airport, that route is
     * completed and inserted at the appropriate position during
     * the final reversal.
     *
     * This splices all traversed cycles into a single Eulerian trail.
     *
     *
     * PROPERTY 3: LEXICOGRAPHICAL MINIMALITY
     * -------------------------------------
     *
     * Every airport's outgoing tickets are consumed in
     * ascending lexical order.
     *
     * The algorithm does not prematurely finalize an airport
     * when first entering it.
     *
     * Instead, it completes the available route and inserts the
     * airport in postorder.
     *
     * This ensures that lexicographically smaller choices are
     * explored first without allowing dead-end branches to
     * invalidate the final Eulerian trail.
     *
     * The resulting Eulerian itinerary is the lexicographically
     * smallest valid itinerary.
     *
     *
     * =====================================================================================
     * 22. COMPLEXITY ANALYSIS IN DETAIL
     * =====================================================================================
     *
     * Let:
     *
     *      V = Number of distinct airports.
     *
     *      E = Number of tickets.
     *
     *
     * BRUTE FORCE:
     * ------------
     *
     * We explore possible ticket orderings using DFS.
     *
     * Worst-case number of possibilities:
     *
     *      O(E!)
     *
     * Each candidate may require O(E) work.
     *
     * Therefore, a coarse upper bound is:
     *
     *      O(E! * E)
     *
     *
     * HIERHOLZER WITH PRIORITY QUEUE:
     * ------------------------------
     *
     * Building graph:
     *
     *      O(E log E)
     *
     * Every ticket is removed exactly once.
     *
     * Each removal costs:
     *
     *      O(log E)
     *
     * Total ticket removal:
     *
     *      O(E log E)
     *
     * Reversing result:
     *
     *      O(E)
     *
     * Therefore:
     *
     *      O(E log E)
     *
     *
     * SPACE:
     *
     *      Adjacency structure: O(V + E)
     *
     *      DFS recursion / explicit stack: O(E)
     *
     *      Itinerary: O(E)
     *
     *      Total: O(V + E)
     *
     *
     * =====================================================================================
     * 23. IMPORTANT DIFFERENCES: DFS, EULERIAN DFS, HIERHOLZER
     * =====================================================================================
     *
     * ORDINARY DFS:
     *
     *      Visits reachable vertices.
     *
     *      Commonly uses visited[] to avoid revisiting vertices.
     *
     *      Does not guarantee every edge is used exactly once.
     *
     *
     * DFS + BACKTRACKING:
     *
     *      Enumerates possible paths.
     *
     *      Tracks used edges.
     *
     *      Can find the lexicographically smallest itinerary.
     *
     *      Potentially exponential.
     *
     *
     * HIERHOLZER:
     *
     *      Specifically constructs an Eulerian path/circuit.
     *
     *      Every edge is used exactly once.
     *
     *      Uses postorder insertion.
     *
     *      Runs in O(E) when adjacency traversal is O(1) per edge.
     *
     *      With lexical ordering using sorting or heaps:
     *
     *          O(E log E)
     *
     *
     * =====================================================================================
     * 24. WHY NOT USE A VISITED ARRAY?
     * =====================================================================================
     *
     * In many graph problems, we use:
     *
     *      boolean[] visited
     *
     * But that is not appropriate for this problem.
     *
     * WHY?
     *
     * An airport may need to appear multiple times.
     *
     * Example:
     *
     *      JFK -> ATL -> JFK -> SFO
     *
     * If we permanently mark JFK visited, we might incorrectly
     * prevent the itinerary from returning to JFK.
     *
     *
     * WHAT SHOULD WE TRACK?
     *
     *      Used tickets / edges.
     *
     * Hierholzer simplifies this by removing every consumed edge
     * from its adjacency structure.
     *
     * Therefore, a separate visited array is not necessary.
     *
     *
     * =====================================================================================
     * 25. WHY DOES THE RESULT NEED TO BE REVERSED?
     * =====================================================================================
     *
     * This is an important implementation detail.
     *
     * Consider:
     *
     *      JFK -> ATL -> SFO
     *
     * Recursive calls:
     *
     *      visit(JFK)
     *          visit(ATL)
     *              visit(SFO)
     *
     * SFO has no outgoing edge.
     *
     * Postorder:
     *
     *      SFO
     *      ATL
     *      JFK
     *
     * But actual itinerary:
     *
     *      JFK
     *      ATL
     *      SFO
     *
     * Therefore, we reverse postorder.
     *
     *
     * ITERATIVE EQUIVALENT:
     *
     *      When no outgoing tickets remain:
     *
     *          airport = stack.pop()
     *
     *          reversedItinerary.add(airport)
     *
     * The result is still reverse itinerary order.
     *
     * Therefore:
     *
     *      Collections.reverse(reversedItinerary)
     *
     *
     * =====================================================================================
     * 26. INTERVIEW REASONING: HOW TO DERIVE THE SOLUTION
     * =====================================================================================
     *
     * STEP 1: IDENTIFY THE GRAPH.
     *
     *      Airports are vertices.
     *
     *      Tickets are directed edges.
     *
     *
     * STEP 2: IDENTIFY THE REQUIREMENT.
     *
     *      Every ticket must be used exactly once.
     *
     *
     * STEP 3: RECOGNIZE THE PATTERN.
     *
     *      Every edge exactly once = Eulerian path.
     *
     *
     * STEP 4: CHOOSE THE ALGORITHM.
     *
     *      Directed Eulerian path = Hierholzer's algorithm.
     *
     *
     * STEP 5: HANDLE LEXICAL ORDER.
     *
     *      Use PriorityQueue<String> for outgoing destinations.
     *
     *      Always extract the smallest destination.
     *
     *
     * STEP 6: EXPLAIN THE POSTORDER.
     *
     *      Add an airport only when it has no unused outgoing tickets.
     *
     *      This correctly handles dead ends and cycles.
     *
     *
     * STEP 7: REVERSE THE RESULT.
     *
     *      Convert reverse postorder into the actual itinerary.
     *
     *
     * STEP 8: STATE COMPLEXITY.
     *
     *      Time: O(E log E)
     *
     *      Space: O(V + E)
     *
     *
     * =====================================================================================
     * 27. COMPARISON WITH YOUR PREVIOUS GRAPH PROBLEMS
     * =====================================================================================
     *
     * +--------------------------------------+-------------------------------+
     * | Problem                              | Main Pattern                  |
     * +--------------------------------------+-------------------------------+
     * | 1091. Shortest Path Binary Matrix     | BFS                           |
     * | 909. Snakes and Ladders               | BFS / Unweighted Shortest Path|
     * | 1197. Minimum Knight Moves            | BFS / Implicit Graph          |
     * | 743. Network Delay Time               | Dijkstra                      |
     * | 1514. Maximum Probability             | Modified Dijkstra             |
     * | 1293. Obstacle Elimination             | BFS + Expanded State          |
     * | 2858. Minimum Edge Reversals           | Tree Rerooting DP             |
     * | 332. Reconstruct Itinerary             | Eulerian Path / Hierholzer    |
     * +--------------------------------------+-------------------------------+
     *
     *
     * IMPORTANT:
     *
     * This problem introduces a different category of graph traversal.
     *
     * Most of the previous problems involved finding a shortest
     * or maximum-quality path.
     *
     * This problem is about constructing a path that consumes
     * every edge exactly once.
     *
     * Recognize the distinction:
     *
     *      Shortest path:
     *
     *          Find an optimal route between vertices.
     *
     *      Eulerian path:
     *
     *          Use every edge exactly once.
     *
     *
     * =====================================================================================
     * 28. OTHER IMPORTANT EULERIAN PATH PROBLEMS
     * =====================================================================================
     *
     * These problems are useful for mastering the same pattern:
     *
     *
     * 1. LeetCode 332 - Reconstruct Itinerary
     *
     *      Directed Eulerian path + lexical ordering.
     *
     *      Hierholzer's algorithm.
     *
     *
     * 2. LeetCode 753 - Cracking the Safe
     *
     *      De Bruijn sequence construction.
     *
     *      Eulerian cycle on a specially constructed graph.
     *
     *
     * 3. LeetCode 2097 - Valid Arrangement of Pairs
     *
     *      Directed Eulerian path.
     *
     *      Hierholzer's algorithm.
     *
     *
     * 4. Eulerian Circuit / Eulerian Path in Undirected Graphs
     *
     *      Degree conditions and connectivity.
     *
     *
     * 5. Directed Eulerian Circuit
     *
     *      In-degree/out-degree balance.
     *
     *
     * =====================================================================================
     * 29. WHICH SOLUTIONS SHOULD YOU PROPOSE IN AN INTERVIEW?
     * =====================================================================================
     *
     * FIRST:
     *
     *      Brute-force DFS + backtracking.
     *
     *      Explain:
     *
     *          - Why tickets need unique IDs.
     *          - Why airports can be revisited.
     *          - Why lexical ordering requires sorted choices.
     *
     *
     * SECOND:
     *
     *      Identify the Eulerian path pattern.
     *
     *      Explain why every ticket must be used exactly once.
     *
     *
     * THIRD:
     *
     *      Propose Hierholzer's algorithm.
     *
     *      Explain:
     *
     *          - Directed adjacency list.
     *          - Min-heap for lexical ordering.
     *          - Consuming edges exactly once.
     *          - Postorder insertion.
     *          - Reversing the result.
     *
     *
     * FOURTH:
     *
     *      Present iterative Hierholzer to avoid recursion.
     *
     *
     * =====================================================================================
     * 30. FINAL INTERVIEW TAKEAWAY
     * =====================================================================================
     *
     * Recognize this pattern:
     *
     *      Directed Graph
     *           +
     *      Use every edge exactly once
     *           +
     *      Construct one valid route
     *           |
     *           v
     *      EULERIAN PATH
     *           |
     *           v
     *      HIERHOLZER'S ALGORITHM
     *
     *
     * When lexical ordering is required:
     *
     *      Use a min-heap for outgoing destinations.
     *
     *      Add nodes in postorder.
     *
     *      Reverse the final result.
     *
     *
     * RECOMMENDED FINAL SOLUTION:
     *
     *      Iterative Hierholzer + PriorityQueue.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(E log E)
     *
     * SPACE COMPLEXITY:
     *
     *      O(V + E)
     *
     *
     * MOST IMPORTANT CONCEPTS TO MASTER:
     *
     *      1. Eulerian path versus Hamiltonian path.
     *
     *      2. Directed Eulerian path degree conditions.
     *
     *      3. Hierholzer's algorithm.
     *
     *      4. Why vertices can be revisited.
     *
     *      5. Why edges must be consumed exactly once.
     *
     *      6. Min-heap for lexical ordering.
     *
     *      7. Postorder insertion.
     *
     *      8. Reverse postorder.
     *
     *      9. Handling dead ends and cycles.
     *
     *      10. Recursive versus iterative Hierholzer.
     *
     *
     * THE BIGGEST LESSON:
     *
     *      When a problem says "use every edge exactly once",
     *      immediately consider an EULERIAN PATH and
     *      HIERHOLZER'S ALGORITHM.
     *
     * =====================================================================================
     */
}
