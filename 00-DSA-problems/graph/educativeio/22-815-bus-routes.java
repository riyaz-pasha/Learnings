/**
 * ============================================================================
 * BUS ROUTES - STUDY NOTES
 * ============================================================================
 *
 * 1. CLARIFYING QUESTIONS (To ask the interviewer)
 * ------------------------------------------------
 * Q: Is the cost based on the number of stations visited, or strictly the number of buses boarded?
 *    -> Why: This is the most crucial question. It completely changes the graph weights (1 cost per bus vs 1 cost per station).
 * Q: Can the source (src) and destination (dest) be the exact same station?
 *    -> Why: Confirms if we need a base case to instantly return 0 buses, bypassing any search.
 * Q: Are the bus routes bidirectional? Can I travel both forwards and backwards on the array?
 *    -> Why: Ensures we don't have to simulate directed circular queues or strictly forward traversal. (Rule: Yes, bidirectional).
 * Q: Can a bus route contain duplicate stations, or loop back on itself?
 *    -> Why: Dictates whether we should deduplicate a route's stations into a Set before processing to save time.
 * Q: What should be returned if the src or dest station doesn't exist in any route?
 *    -> Why: Establishes early exit conditions to prevent building complex graphs for impossible queries.
 *
 *
 * 2. THE REASONING JOURNEY
 * ------------------------------------------------
 * The Core Challenge: We need the shortest path in a network, which strongly suggests Breadth-First Search (BFS). 
 * However, the binding constraint is that the "cost" is incurred ONLY when we switch to a new bus, NOT when we 
 * move between stations. Standard BFS measures distance by edges traversed; if we treat stations as nodes and 
 * adjacent stations as edges, standard BFS will find the path with the fewest stations, not the fewest buses.
 *
 * Approach 1: Station-to-Station 0-1 BFS / Dijkstra (Brute Force)
 * - What I'd naturally try: Treat every station as a node. Build an adjacency list where an edge exists between 
 *   ANY two stations that share the same bus route. Since they share a bus, the cost to travel between them is 1. 
 *   If they share multiple buses, we have to carefully track state.
 * - Why it works: It correctly identifies that traveling anywhere on the same route costs exactly 1 bus trip.
 * - Why it's too slow: In the worst case, a single bus route has 100 stations. Connecting every station to every 
 *   other station on that route creates 100 * 99 = 9,900 edges for JUST ONE route. With 50 routes, this graph 
 *   explodes in size, leading to massive memory overhead and slow traversal times.
 * - Time Complexity: O(R * S^2) — because for each of the R routes, we create an edge between every pair of its S stations.
 * - Space Complexity: O(R * S^2) — because we store all of these dense connections in our adjacency list.
 *
 * Approach 2: Station-to-Bus Bipartite BFS (The Optimum)
 * - What work is being repeated: In Approach 1, checking connection between Station A and Station Z is redundant 
 *   if we simply know they both belong to Bus 1.
 * - What property removes the bottleneck: The cost of 1 is tied to the BUS, not the station. We can change our graph 
 *   structure so that Stations only connect to Buses, and Buses only connect to Stations (a Bipartite Graph). 
 * - How that observation leads to the next approach: We map `Station -> List of Buses`. We queue stations. When we 
 *   pop a station, we "board" every available bus at that station. For each bus boarded, we check all of its stations. 
 *   By tracking which *buses* we have already boarded, we guarantee we never evaluate the same route twice.
 * - Time Complexity: O(R * S) — because we process each of the R buses exactly ONCE. When a bus is processed, we 
 *   iterate over its S stations. The hash map building also takes O(R * S).
 * - Space Complexity: O(R * S) — because the mapping stores every station-to-bus relationship, and the Queue / Visited 
 *   Sets will hold at most all stations and all buses. This is incredibly lean compared to the dense O(R * S^2) graph.
 * - Decision: Approach 2 is exactly what I'd write in an interview. It's an elegant reframing of the graph that 
 *   drastically reduces time complexity and demonstrates strong data-modeling skills.
 *
 *
 * 3. EDGE CASES
 * ------------------------------------------------
 * - src == dest: The user is already at the destination. We must return 0 immediately before checking routes.
 * - src or dest not in network: If either station isn't mapped to any bus, it's unreachable. Handled gracefully if 
 *   our map returns null/empty.
 * - Disconnected network: A graph with two distinct clusters of buses that never share a transfer station. 
 *   The BFS will naturally exhaust its queue and return -1.
 * - Circular / Repeated Routes: e.g., Route = [1, 2, 3, 1]. Processing is handled safely by the `visitedStations` set.
 *
 *
 * 4. ADDITIONAL INSIGHTS
 * ------------------------------------------------
 * Key Insight: 
 * "What exactly incurs a cost?" In this problem, traversing 100 stations on one bus costs the same as traversing 
 * 2 stations on one bus. Therefore, nodes should represent the things that cost money: the Buses! Stations are 
 * merely the "edges" that allow us to jump between Bus nodes.
 *
 * ASCII Diagram (Bipartite Visualization):
 * Instead of routing Station 1 directly to Station 6, we route through the "Bus" hubs.
 * 
 *   (Station 1)        (Station 2)
 *        \                 /
 *         \               /
 *          ----[BUS 0]----  
 *                 |
 *                 | (Transfer Station 7)
 *                 |
 *          ----[BUS 1]----
 *         /               \
 *        /                 \
 *   (Station 3)        (Station 6)
 *
 * Dry Run: 
 * routes = [[1, 2, 7], [3, 6, 7]], src = 1, dest = 6
 * Initial state: map={1:[0], 2:[0], 7:[0,1], 3:[1], 6:[1]}. queue=[1]. visitedBuses=[]. busesTaken=0.
 * Level 1:
 *   - Pop Station 1. 
 *   - Get buses for 1 -> [Bus 0].
 *   - Board Bus 0 (mark visited). Add its stations to queue -> [2, 7].
 * Level 2:
 *   - Pop Station 2. 
 *   - Get buses for 2 -> [Bus 0]. Already visited. Skip.
 *   - Pop Station 7.
 *   - Get buses for 7 -> [Bus 0, Bus 1]. Bus 0 visited. Board Bus 1 (mark visited).
 *   - Add its stations -> [3, 6]. 
 *   - Wait, we see Station 6 matches `dest`! Return busesTaken + 1 = 2.
 *
 * Pitfalls:
 * - Tracking visited STATIONS but forgetting to track visited BUSES. If you don't mark the bus as visited, 
 *   you will iterate over its 100 stations every single time someone transfers at one of its stops, resulting in TLE.
 * - Building a full N x N adjacency matrix. With 10^6 max station ID, a matrix is an instant Memory Limit Exceeded (MLE).
 * 
 * Pattern Recognition: 
 * - When you see: "Minimize transfers", "Group memberships", or "Changing lines/routes".
 * - Think: Bipartite Graph BFS or "Group as Nodes" BFS.
 * - Transfers to: Word Ladder (where wildcard patterns like "h*t" act as the buses connecting "hot", "hat", "hit").
 * 
 * Interview Script:
 * "If we build a standard graph of stations, connecting all stations on a single route creates O(N^2) edges per route, 
 * which is too dense. Since the cost is strictly tied to changing buses, I'll model this as a bipartite graph. 
 * I'll map each station to a list of its Bus IDs. During BFS, I'll queue the stations, but the crucial optimization 
 * is tracking which BUSES I've already evaluated. When I process a station, I 'board' all its unvisited buses, mark 
 * them as visited, and queue all their stations. This guarantees each bus is processed exactly once, giving us an 
 * optimal O(R*S) time and space complexity."
 *
 *
 * 5. FOLLOW-UPS
 * ------------------------------------------------
 * F1: What if we want to minimize total *stops*, but use minimum buses as a tie-breaker?
 *  -> The unweighted BFS breaks. We would need Dijkstra's algorithm. The state for each station would be a tuple 
 *     `(buses_taken, stops_taken)`, and our PriorityQueue would sort primarily by stops, then by buses.
 * 
 * F2: What if the bus routes update dynamically throughout the day (e.g., a route closes)?
 *  -> A static BFS won't handle updates well. We would likely need to maintain the bipartite graph and re-run BFS 
 *     if queries are sparse. If queries are frequent and routes just drop offline, a fully dynamic graph connectivity 
 *     data structure might be needed, or we just dynamically check a `isBusActive(busId)` boolean during our BFS.
 */

import java.util.*;

public class BusRoutes {

    /**
     * OPTIMAL APPROACH: Station-to-Bus Bipartite BFS
     * Time Complexity: O(R * S) — R is number of routes, S is max stations per route. We process each bus exactly once.
     * Space Complexity: O(R * S) — For the stationToBuses map and the BFS queue.
     */
    public int numBusesToDestination(int[][] routes, int src, int dest) {
        // Edge Case 1: Already at the destination. Costs 0 buses.
        if (src == dest) {
            return 0;
        }

        // Map each station to a list of bus route indices that stop there.
        // e.g., if routes = [[1, 2, 7], [3, 6, 7]], then stationToBuses.get(7) -> [0, 1]
        Map<Integer, List<Integer>> stationToBuses = new HashMap<>();
        
        for (int busId = 0; busId < routes.length; busId++) {
            for (int station : routes[busId]) {
                stationToBuses.computeIfAbsent(station, k -> new ArrayList<>()).add(busId);
            }
        }

        // Edge Case 2: Source or Destination isn't in any route at all.
        if (!stationToBuses.containsKey(src) || !stationToBuses.containsKey(dest)) {
            return -1;
        }

        // BFS Queue to store the stations we are currently visiting.
        // Starts with the source station.
        Queue<Integer> queue = new LinkedList<>();
        queue.offer(src);

        // visitedBuses prevents us from iterating over the same bus route twice.
        // e.g., visitedBuses[0] = true means we've already boarded Bus 0 and added its stops to the queue.
        boolean[] visitedBuses = new boolean[routes.length];
        
        // visitedStations prevents us from re-evaluating stations we've already reached.
        Set<Integer> visitedStations = new HashSet<>();
        visitedStations.add(src);

        int busesTaken = 0;

        // Standard level-by-level BFS traversal
        while (!queue.isEmpty()) {
            // Every time we process a new level, it implies we had to transfer to a new set of buses.
            busesTaken++;
            
            int levelSize = queue.size();
            
            for (int i = 0; i < levelSize; i++) {
                int currentStation = queue.poll();
                
                // Get all buses that stop at this current station
                for (int busId : stationToBuses.get(currentStation)) {
                    
                    // If we've already ridden this bus, skip it to save O(S) work!
                    if (visitedBuses[busId]) {
                        continue;
                    }
                    
                    // Mark the bus as boarded
                    visitedBuses[busId] = true;
                    
                    // Add every station on this bus route to the BFS queue for the next level
                    for (int nextStation : routes[busId]) {
                        
                        // If we find the destination, we can exit immediately!
                        if (nextStation == dest) {
                            return busesTaken;
                        }
                        
                        // Only add the station to the queue if it's our first time seeing it
                        if (visitedStations.add(nextStation)) {
                            queue.offer(nextStation);
                        }
                    }
                }
            }
        }

        // If the queue exhausts and we never hit 'dest', it's unreachable.
        return -1;
    }

    // ============================================================================
    // MAIN METHOD - TEST CASES
    // ============================================================================
    public static void main(String[] args) {
        BusRoutes solver = new BusRoutes();
        
        System.out.println("--- Testing Bus Routes ---");

        // Test Case 1: Standard intersection (From ASCII Diagram)
        // Bus 0: 1->2->7, Bus 1: 3->6->7. Transfer at 7.
        int[][] routes1 = {{1, 2, 7}, {3, 6, 7}};
        int src1 = 1, dest1 = 6;
        System.out.println("Test Case 1 (Expected 2): " + solver.numBusesToDestination(routes1, src1, dest1));

        // Test Case 2: Source equals Destination
        int[][] routes2 = {{1, 2, 7}, {3, 6, 7}};
        int src2 = 7, dest2 = 7;
        System.out.println("Test Case 2 (Expected 0): " + solver.numBusesToDestination(routes2, src2, dest2));

        // Test Case 3: Disconnected graph / Unreachable
        // Bus 0: 1->2, Bus 1: 3->4. No shared stations.
        int[][] routes3 = {{1, 2}, {3, 4}};
        int src3 = 1, dest3 = 4;
        System.out.println("Test Case 3 (Expected -1): " + solver.numBusesToDestination(routes3, src3, dest3));

        // Test Case 4: Reaching target on the very first bus
        // Bus 0 goes directly from 1 to 5.
        int[][] routes4 = {{1, 5, 9}, {5, 6, 7}};
        int src4 = 1, dest4 = 5;
        System.out.println("Test Case 4 (Expected 1): " + solver.numBusesToDestination(routes4, src4, dest4));

        // Test Case 5: Missing source/dest in network
        int[][] routes5 = {{1, 2}, {3, 4}};
        int src5 = 1, dest5 = 99; // 99 doesn't exist
        System.out.println("Test Case 5 (Expected -1): " + solver.numBusesToDestination(routes5, src5, dest5));
    }
}













































/*
 * LeetCode 815 - Bus Routes
 *
 * Difficulty: Hard
 *
 * ========================================================================
 * PROBLEM STATEMENT
 * ========================================================================
 *
 * We are given an array of bus routes.
 *
 *     routes[i] = Stops visited by the i-th bus.
 *
 * Each bus repeats its route forever.
 *
 * For example:
 *
 *     routes[0] = [1, 5, 7]
 *
 * The bus travels:
 *
 *     1 -> 5 -> 7 -> 1 -> 5 -> 7 -> ...
 *
 * We start at bus stop 'source'. Initially, we are not on any bus.
 *
 * We want to reach bus stop 'target'.
 *
 * Return the minimum number of buses we must take.
 *
 * Return -1 if it is impossible.
 *
 *
 * Constraints:
 *
 *     1 <= routes.length <= 500
 *     1 <= routes[i].length <= 100,000
 *     Sum of all route lengths <= 100,000
 *     0 <= routes[i][j] < 1,000,000
 *     0 <= source, target < 1,000,000
 *
 *
 * ========================================================================
 * 1. UNDERSTANDING THE PROBLEM
 * ========================================================================
 *
 * The important thing is:
 *
 *     We need to minimize the NUMBER OF BUSES, not the number of stops.
 *
 * Consider:
 *
 *     routes = [
 *         [1, 2, 7],
 *         [3, 6, 7]
 *     ]
 *
 *     source = 1
 *     target = 6
 *
 * Route 0:
 *
 *     1 -> 2 -> 7 -> 1 -> ...
 *
 * Route 1:
 *
 *     3 -> 6 -> 7 -> 3 -> ...
 *
 * We can:
 *
 *     1. Board bus 0 at stop 1.
 *     2. Travel to stop 7.
 *     3. Get off bus 0.
 *     4. Board bus 1 at stop 7.
 *     5. Travel to stop 6.
 *
 * Total buses = 2.
 *
 * Result = 2.
 *
 * Notice that we visited three stops:
 *
 *     1 -> 7 -> 6
 *
 * But we took only two buses.
 *
 * This distinction is central to the problem.
 *
 *
 * ------------------------------------------------------------------------
 * IMPORTANT OBSERVATIONS
 * ------------------------------------------------------------------------
 *
 * 1. One bus route can contain many stops.
 *
 *    We can travel between ANY two stops on the same route by taking
 *    that bus. We do not need to count every intermediate stop.
 *
 * 2. We can transfer from one bus to another only at a common bus stop.
 *
 * 3. Boarding a bus increases our answer by exactly one.
 *
 * 4. The order of stops inside a route does not affect the minimum number
 *    of buses because every route repeats forever.
 *
 * 5. We need to minimize the number of bus changes / buses taken.
 *
 * Therefore, we should think in terms of BUS ROUTES rather than ordinary
 * stop-to-stop edges.
 *
 *
 * ========================================================================
 * 2. GRAPH MODELING
 * ========================================================================
 *
 * There are multiple ways to model this problem.
 *
 *
 * MODEL A: BUS STOPS AS NODES
 * --------------------------
 *
 * Every bus stop is a node.
 *
 * A route connects all the stops that it serves.
 *
 * However, consider:
 *
 *     Route = [1, 2, 3, 4]
 *
 * We can travel from stop 1 to stop 4 using only ONE bus.
 *
 * If we create ordinary edges:
 *
 *     1 -- 2
 *     2 -- 3
 *     3 -- 4
 *
 * BFS would count three edges, even though we take only one bus.
 *
 * We could connect every pair of stops in the route:
 *
 *     1 -- 2
 *     1 -- 3
 *     1 -- 4
 *     2 -- 3
 *     2 -- 4
 *     3 -- 4
 *
 * But that would create O(k^2) edges for a route containing k stops.
 *
 * It also would not correctly represent the bus-counting cost if every
 * edge is treated as one unit.
 *
 * So a normal stop-to-stop graph is not the best representation.
 *
 *
 * MODEL B: BUS ROUTES AS NODES - RECOMMENDED
 * ------------------------------------------
 *
 * Treat every bus route as a node in a new graph.
 *
 * Two route nodes are connected if the corresponding bus routes share
 * at least one bus stop.
 *
 * Example:
 *
 *     routes = [
 *         [1, 2, 7],  // Route 0
 *         [3, 6, 7],  // Route 1
 *         [8, 9, 10]  // Route 2
 *     ]
 *
 * Route 0 and Route 1 share stop 7.
 *
 * Therefore:
 *
 *     Route 0 <----> Route 1
 *
 * Route 2 does not share a stop with either route.
 *
 * So the route graph is:
 *
 *     Route 0 <----> Route 1
 *
 *     Route 2
 *
 * Now the problem becomes:
 *
 *     Find the minimum number of route nodes we need to visit,
 *     starting from a route containing source and ending at a route
 *     containing target.
 *
 * Every visited route represents taking one bus.
 *
 * This is a shortest-path problem in an unweighted graph.
 *
 * Therefore, BFS is appropriate.
 *
 *
 * IMPORTANT:
 *
 * We do not actually need to construct the complete route graph.
 *
 * Instead, we can construct a mapping:
 *
 *     stopToRoutes
 *
 * This tells us which bus routes serve each stop.
 *
 * We use this mapping to discover neighboring routes only when needed.
 *
 * This avoids constructing potentially unnecessary route-to-route edges.
 *
 *
 * ========================================================================
 * 3. APPROACH 1: BFS OVER BUS ROUTES - RECOMMENDED
 * ========================================================================
 *
 * CORE IDEA:
 *
 *     BFS nodes = Bus routes.
 *
 *     Starting nodes = All routes containing source.
 *
 *     Destination condition = A route contains target.
 *
 *     BFS level = Number of buses taken.
 *
 *
 * WHY ARE THERE MULTIPLE STARTING NODES?
 *
 * We are not initially on a bus.
 *
 * Suppose:
 *
 *     routes = [
 *         [1, 2, 3],
 *         [1, 5, 6],
 *         [1, 7, 8]
 *     ]
 *
 *     source = 1
 *
 * We can board ANY of these three buses directly at stop 1.
 *
 * Therefore, all three routes are valid starting nodes.
 *
 * This is called MULTI-SOURCE BFS.
 *
 * Each initial route represents taking one bus.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 1: BUILD STOP -> ROUTES MAPPING
 * ------------------------------------------------------------------------
 *
 * We need an efficient way to find all routes serving a particular stop.
 *
 * Use:
 *
 *     Map<Integer, List<Integer>> stopToRoutes
 *
 * Example:
 *
 *     routes = [
 *         [1, 2, 7],
 *         [3, 6, 7]
 *     ]
 *
 * Mapping:
 *
 *     Stop 1 -> [Route 0]
 *     Stop 2 -> [Route 0]
 *     Stop 7 -> [Route 0, Route 1]
 *     Stop 3 -> [Route 1]
 *     Stop 6 -> [Route 1]
 *
 * Java representation:
 *
 *     Map<Integer, List<Integer>> stopToRoutes = new HashMap<>();
 *
 * Build it:
 *
 *     for each route:
 *         for each stop in route:
 *             stopToRoutes[stop].add(routeId)
 *
 * This is the most important preprocessing step.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 2: HANDLE SPECIAL CASES
 * ------------------------------------------------------------------------
 *
 * Case 1:
 *
 *     source == target
 *
 * We are already at the destination.
 *
 * Result = 0.
 *
 * Case 2:
 *
 *     source does not appear in any route.
 *
 * We cannot board any bus.
 *
 * Result = -1.
 *
 * Case 3:
 *
 *     target does not appear in any route.
 *
 * No bus can take us to the destination.
 *
 * Result = -1.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 3: INITIALIZE MULTI-SOURCE BFS
 * ------------------------------------------------------------------------
 *
 * We need:
 *
 *     Queue<Integer> routeQueue
 *
 *     boolean[] visitedRoutes
 *
 *     Set<Integer> visitedStops
 *
 * Why do we need these?
 *
 *
 * visitedRoutes:
 *
 *     Ensures that each route is added to the queue only once.
 *
 *     A route might be reachable through multiple common stops.
 *
 *     We do not need to board and process the same route repeatedly.
 *
 *
 * visitedStops:
 *
 *     Ensures that we expand the routes serving a particular stop
 *     only once.
 *
 *     A stop might appear in multiple routes.
 *
 *     Once we have considered every route serving that stop, repeating
 *     this work is unnecessary.
 *
 *
 * Initialize the queue with every route serving source:
 *
 *     for routeId in stopToRoutes[source]:
 *         visitedRoutes[routeId] = true
 *         queue.offer(routeId)
 *
 * We already know that taking any of these buses costs one bus.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 4: BFS LEVEL BY LEVEL
 * ------------------------------------------------------------------------
 *
 * Initialize:
 *
 *     busesTaken = 0
 *
 * Each BFS level represents taking one additional bus.
 *
 * Example:
 *
 *     Level 1:
 *         All routes that can be boarded directly at source.
 *
 *         busesTaken = 1
 *
 *     Level 2:
 *         Routes reachable by transferring from a Level 1 route.
 *
 *         busesTaken = 2
 *
 *     Level 3:
 *         Routes reachable after another transfer.
 *
 *         busesTaken = 3
 *
 * Algorithm:
 *
 *     while queue is not empty:
 *
 *         levelSize = queue.size()
 *         busesTaken++
 *
 *         repeat levelSize times:
 *
 *             currentRoute = queue.poll()
 *
 *             for every stop in routes[currentRoute]:
 *
 *                 if stop == target:
 *                     return busesTaken
 *
 *                 if stop was already processed:
 *                     continue
 *
 *                 mark stop as processed
 *
 *                 for every nextRoute serving stop:
 *
 *                     if nextRoute is not visited:
 *
 *                         mark nextRoute visited
 *                         queue.offer(nextRoute)
 *
 *
 * WHY DO WE CHECK TARGET WHILE PROCESSING A ROUTE?
 *
 * Every stop in the current route can be reached using the current
 * number of buses.
 *
 * If the current route contains target, we have reached the destination
 * with busesTaken buses.
 *
 *
 * WHY DO WE MARK A STOP AS VISITED?
 *
 * Consider:
 *
 *     Route 0 = [1, 2, 7]
 *     Route 1 = [3, 6, 7]
 *     Route 2 = [7, 8, 9]
 *
 * All three routes contain stop 7.
 *
 * When we process stop 7 for the first time, we discover every route
 * serving stop 7.
 *
 * There is no reason to process stop 7 again when another route
 * containing it is processed later.
 *
 * All possible transfers through stop 7 have already been considered.
 *
 *
 * DRY RUN:
 *
 *     routes = [
 *         [1, 2, 7],
 *         [3, 6, 7]
 *     ]
 *
 *     source = 1
 *     target = 6
 *
 *
 * BUILD MAPPING:
 *
 *     1 -> [0]
 *     2 -> [0]
 *     7 -> [0, 1]
 *     3 -> [1]
 *     6 -> [1]
 *
 *
 * INITIALIZATION:
 *
 *     source = 1
 *
 *     Routes serving stop 1 = [0]
 *
 *     Queue = [Route 0]
 *
 *     visitedRoutes = [true, false]
 *
 *     busesTaken = 0
 *
 *
 * LEVEL 1:
 *
 *     queue size = 1
 *
 *     busesTaken = 1
 *
 *     Process Route 0:
 *
 *         Route 0 = [1, 2, 7]
 *
 *         Stop 1:
 *             Not target.
 *             Already considered as source.
 *
 *         Stop 2:
 *             Not target.
 *             No other route uses stop 2.
 *
 *         Stop 7:
 *             Not target.
 *
 *             Routes serving stop 7:
 *
 *                 Route 0
 *                 Route 1
 *
 *             Route 0 is already visited.
 *
 *             Route 1 is unvisited.
 *
 *             Mark Route 1 visited.
 *             Add Route 1 to queue.
 *
 *     Queue = [Route 1]
 *
 *     busesTaken = 1
 *
 *
 * LEVEL 2:
 *
 *     queue size = 1
 *
 *     busesTaken = 2
 *
 *     Process Route 1:
 *
 *         Route 1 = [3, 6, 7]
 *
 *         Stop 3:
 *             Not target.
 *
 *         Stop 6:
 *             This is target.
 *
 *             Return busesTaken = 2.
 *
 * RESULT = 2.
 *
 *
 * ------------------------------------------------------------------------
 * TIME COMPLEXITY
 * ------------------------------------------------------------------------
 *
 * Let:
 *
 *     R = Number of routes.
 *
 *     S = Total number of stop entries across all routes.
 *
 *         S = routes[0].length + routes[1].length + ...
 *
 * Given:
 *
 *     R <= 500
 *     S <= 100,000
 *
 *
 * 1. Building stopToRoutes:
 *
 *     We visit every stop entry once.
 *
 *     O(S)
 *
 * 2. Initializing the BFS queue:
 *
 *     At most R routes contain source.
 *
 *     O(R)
 *
 * 3. Processing routes:
 *
 *     Every route is added to the queue at most once.
 *
 *     All route stops are processed at most once per route.
 *
 *     Total route-stop entries:
 *
 *         O(S)
 *
 * 4. Processing stopToRoutes lists:
 *
 *     Because visitedStops ensures each stop is expanded at most once,
 *     each stop's list of serving routes is scanned at most once.
 *
 *     The total number of stop-route memberships is S.
 *
 *     Therefore:
 *
 *         O(S)
 *
 * Total expected time complexity:
 *
 *     O(R + S)
 *
 * HashMap and HashSet operations are expected O(1) on average.
 *
 *
 * ------------------------------------------------------------------------
 * SPACE COMPLEXITY
 * ------------------------------------------------------------------------
 *
 * stopToRoutes:
 *
 *     Stores every stop-route membership.
 *
 *     O(S)
 *
 * visitedRoutes:
 *
 *     O(R)
 *
 * visitedStops:
 *
 *     O(U), where U is the number of distinct stops.
 *
 *     U <= S.
 *
 * BFS queue:
 *
 *     O(R)
 *
 * Total auxiliary space:
 *
 *     O(R + S)
 *
 * This is efficient for the given constraints.
 *
 *
 * ========================================================================
 * 4. APPROACH 2: BFS OVER BUS STOPS
 * ========================================================================
 *
 * We can also perform BFS using bus stops as the queue elements.
 *
 * This is another valid and commonly used approach.
 *
 * CORE IDEA:
 *
 *     Queue nodes = Bus stops.
 *
 *     When processing a stop:
 *
 *         1. Find all routes serving that stop.
 *
 *         2. Board each route that has not been used before.
 *
 *         3. Visit every stop on that route.
 *
 *     BFS level = Number of buses taken to reach the current stops.
 *
 *
 * WHY DOES THIS WORK?
 *
 * Initially, we are at source without taking any bus.
 *
 *     Queue = [source]
 *
 *     busesTaken = 0
 *
 * When we process source:
 *
 *     We can board any bus serving source.
 *
 *     Taking one of those buses reaches all stops on that route.
 *
 *     All those stops are now reachable using one bus.
 *
 * Therefore:
 *
 *     busesTaken = 1
 *
 * On the next BFS level, we can board another bus from one of those
 * newly reached stops.
 *
 * This is exactly what ordinary BFS level processing does.
 *
 *
 * EXAMPLE:
 *
 *     routes = [
 *         [1, 2, 7],
 *         [3, 6, 7]
 *     ]
 *
 *     source = 1
 *     target = 6
 *
 * Initial:
 *
 *     Queue = [1]
 *     busesTaken = 0
 *
 * Level 1:
 *
 *     Process stop 1.
 *
 *     Route 0 serves stop 1.
 *
 *     Board Route 0.
 *
 *     Add stops 1, 2, 7 to the next level.
 *
 *     Queue = [2, 7]
 *
 *     busesTaken = 1
 *
 * Level 2:
 *
 *     Process stop 2:
 *         No new route.
 *
 *     Process stop 7:
 *         Route 1 serves stop 7.
 *
 *         Board Route 1.
 *
 *         Route 1 contains stop 6.
 *
 *         Target found.
 *
 *     Result = 2.
 *
 *
 * IMPORTANT:
 *
 * We still need:
 *
 *     visitedStops
 *
 *     visitedRoutes
 *
 * visitedStops prevents adding the same stop repeatedly.
 *
 * visitedRoutes prevents boarding and expanding the same route repeatedly.
 *
 *
 * TIME COMPLEXITY:
 *
 * Every route is expanded at most once.
 *
 * Every stop entry is examined at most once when its route is expanded.
 *
 * Every stop's route list is scanned at most once.
 *
 * Therefore:
 *
 *     O(R + S) expected.
 *
 * SPACE COMPLEXITY:
 *
 *     O(R + S)
 *
 *
 * WHEN TO USE WHICH?
 *
 * Route BFS:
 *
 *     The graph nodes are buses/routes.
 *
 *     Each BFS level directly means number of buses taken.
 *
 * Stop BFS:
 *
 *     The graph nodes are stops.
 *
 *     Processing a route adds all its stops to the next BFS level.
 *
 * Both are valid O(R + S) solutions.
 *
 * I prefer route BFS because the objective is explicitly to minimize
 * the number of buses, and each queue element directly represents a bus.
 *
 *
 * ========================================================================
 * 5. APPROACH 3: EXPLICIT BUS-ROUTE GRAPH
 * ========================================================================
 *
 * This is the direct implementation of the route-graph model.
 *
 * Create a graph where:
 *
 *     Every route is a vertex.
 *
 *     Two routes are connected if they share at least one stop.
 *
 * Then:
 *
 *     Starting vertices = Routes containing source.
 *
 *     Destination vertices = Routes containing target.
 *
 * Run multi-source BFS.
 *
 * Each visited route represents taking one bus.
 *
 *
 * HOW TO BUILD THE ROUTE GRAPH?
 *
 * First build:
 *
 *     stopToRoutes
 *
 * For every stop:
 *
 *     Get all routes serving that stop.
 *
 *     Connect every pair of those routes.
 *
 * For example:
 *
 *     Stop 7 -> [Route 0, Route 1, Route 2]
 *
 * This creates:
 *
 *     Route 0 <-> Route 1
 *     Route 0 <-> Route 2
 *     Route 1 <-> Route 2
 *
 * Use a Set for each route to avoid duplicate route-to-route edges.
 *
 *
 * COMPLEXITY:
 *
 * Let d(stop) be the number of routes serving a stop.
 *
 * Building route-to-route connections takes approximately:
 *
 *     O(sum(d(stop)^2))
 *
 * BFS then takes:
 *
 *     O(R + M)
 *
 * where M is the number of distinct route-to-route connections.
 *
 * Since R <= 500, the explicit graph may be manageable.
 *
 * However, building all these connections is unnecessary.
 *
 * The recommended route BFS explores route neighbors through shared stops
 * only when needed.
 *
 * That avoids the potentially expensive route-pair construction.
 *
 *
 * ========================================================================
 * 6. WHY NOT USE DIJKSTRA?
 * ========================================================================
 *
 * Every bus boarding costs exactly one.
 *
 * Therefore, all transitions have equal weight.
 *
 * BFS already finds the shortest path in an unweighted graph.
 *
 * Dijkstra would introduce unnecessary priority-queue overhead.
 *
 *
 * ========================================================================
 * 7. WHY NOT USE UNION-FIND?
 * ========================================================================
 *
 * Union-Find can tell us whether stops or routes belong to the same
 * connected component.
 *
 * But connectivity alone does not tell us the minimum number of buses.
 *
 * For example:
 *
 *     source -> Route A -> Route B -> target
 *
 * might require two buses.
 *
 * Another path could require three buses.
 *
 * Union-Find cannot distinguish these shortest-path lengths.
 *
 * BFS is required.
 *
 *
 * ========================================================================
 * 8. IMPORTANT EDGE CASES
 * ========================================================================
 *
 * Case 1: Source equals target
 *
 *     source = 5
 *     target = 5
 *
 *     Result = 0
 *
 *
 * Case 2: Source is not served by any bus.
 *
 *     Result = -1
 *
 *
 * Case 3: Target is not served by any bus.
 *
 *     Result = -1
 *
 *
 * Case 4: Source and target are on the same route.
 *
 *     routes = [[1, 2, 3, 4]]
 *
 *     source = 1
 *     target = 4
 *
 *     Result = 1
 *
 *
 * Case 5: Two routes share a transfer stop.
 *
 *     routes = [[1, 2, 7], [3, 6, 7]]
 *
 *     source = 1
 *     target = 6
 *
 *     Result = 2
 *
 *
 * Case 6: Several routes serve the source.
 *
 *     routes = [
 *         [1, 2, 3],
 *         [1, 4, 5],
 *         [1, 6, 7]
 *     ]
 *
 *     All three routes must be added as BFS starting nodes.
 *
 *
 * Case 7: Disconnected route components.
 *
 *     Routes that have no shared stops cannot be used to transfer
 *     between each other.
 *
 *
 * ========================================================================
 * 9. FINAL INTERVIEW TAKEAWAY
 * ========================================================================
 *
 * Whenever a problem asks for the minimum number of buses:
 *
 *     Think about BUS ROUTES as graph nodes.
 *
 *     Two routes are connected when they share a stop.
 *
 *     Start BFS from all routes containing source.
 *
 *     Return the first BFS level containing a route that visits target.
 *
 * The key preprocessing structure is:
 *
 *     stopToRoutes
 *
 * This lets us discover neighboring routes efficiently.
 *
 * Most importantly:
 *
 *     Do not build a stop-to-stop clique for every bus route.
 *
 *     Do not count intermediate stops as separate bus rides.
 *
 * Recommended complexity:
 *
 *     Time:  O(R + S) expected
 *     Space: O(R + S)
 */


import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;


class Solution {


    /*
     * =====================================================================
     * APPROACH 1: BFS OVER BUS ROUTES
     * =====================================================================
     *
     * RECOMMENDED SOLUTION
     *
     * Time Complexity:
     *
     *     O(R + S) expected
     *
     * Space Complexity:
     *
     *     O(R + S)
     *
     * Where:
     *
     *     R = Number of bus routes.
     *
     *     S = Total number of stops across all routes.
     *
     *
     * LeetCode method:
     *
     *     numBusesToDestination(int[][] routes, int source, int target)
     */
    public int numBusesToDestination(
            int[][] routes,
            int source,
            int target) {

        /*
         * SPECIAL CASE 1:
         *
         * We are already at the destination.
         *
         * We do not need to take any bus.
         */
        if (source == target) {
            return 0;
        }

        int numberOfRoutes = routes.length;

        /*
         * STEP 1: BUILD STOP -> ROUTES MAPPING
         *
         * Example:
         *
         *     routes = [
         *         [1, 2, 7],
         *         [3, 6, 7]
         *     ]
         *
         * Mapping:
         *
         *     1 -> [0]
         *     2 -> [0]
         *     7 -> [0, 1]
         *     3 -> [1]
         *     6 -> [1]
         *
         * This lets us efficiently find all routes that serve
         * a particular stop.
         */
        Map<Integer, List<Integer>> stopToRoutes =
                new HashMap<>();

        /*
         * Iterate through all routes.
         */
        for (int routeId = 0;
             routeId < numberOfRoutes;
             routeId++) {

            /*
             * Get all stops visited by the current route.
             */
            int[] currentRoute = routes[routeId];

            /*
             * Add the current route ID to the list of routes
             * serving each stop.
             */
            for (int stop : currentRoute) {

                stopToRoutes
                        .computeIfAbsent(
                                stop,
                                ignored -> new ArrayList<>()
                        )
                        .add(routeId);
            }
        }

        /*
         * SPECIAL CASE 2:
         *
         * If no route serves source, we cannot board any bus.
         */
        if (!stopToRoutes.containsKey(source)) {
            return -1;
        }

        /*
         * SPECIAL CASE 3:
         *
         * If no route serves target, we cannot reach it using buses.
         */
        if (!stopToRoutes.containsKey(target)) {
            return -1;
        }

        /*
         * STEP 2: INITIALIZE BFS
         *
         * We perform BFS over ROUTES, not stops.
         *
         * Every queue element represents a bus route.
         */
        Queue<Integer> queue = new ArrayDeque<>();

        /*
         * visitedRoutes[routeId]:
         *
         * true means that this route has already been added to the BFS.
         *
         * We must not add the same route repeatedly because it may share
         * multiple stops with routes that we have already processed.
         */
        boolean[] visitedRoutes = new boolean[numberOfRoutes];

        /*
         * visitedStops:
         *
         * We use this set to ensure that we expand the routes serving
         * a particular stop only once.
         *
         * Example:
         *
         *     Route 0 = [1, 2, 7]
         *     Route 1 = [3, 6, 7]
         *     Route 2 = [7, 8, 9]
         *
         * Stop 7 is shared by all three routes.
         *
         * Once we process stop 7, we have already discovered every route
         * that can be reached by transferring at stop 7.
         *
         * Processing stop 7 again is unnecessary.
         */
        Set<Integer> visitedStops = new HashSet<>();

        /*
         * We are starting at source.
         *
         * All routes serving source are already added to the initial queue.
         *
         * Therefore, there is no need to expand source again.
         */
        visitedStops.add(source);

        /*
         * MULTI-SOURCE BFS:
         *
         * Add all routes serving source.
         *
         * We can board any of these routes directly.
         *
         * All these routes belong to BFS Level 1 because taking any one
         * of them requires exactly one bus.
         */
        List<Integer> startingRoutes = stopToRoutes.get(source);

        for (int routeId : startingRoutes) {

            /*
             * Mark the route visited before adding it to the queue.
             *
             * This prevents duplicate insertion.
             */
            visitedRoutes[routeId] = true;

            queue.offer(routeId);
        }

        /*
         * Number of buses taken so far.
         *
         * Initially zero because we are not on a bus.
         */
        int busesTaken = 0;

        /*
         * STEP 3: BFS LEVEL BY LEVEL
         *
         * Every BFS level represents taking one additional bus.
         */
        while (!queue.isEmpty()) {

            /*
             * Number of routes in the current BFS level.
             *
             * All these routes require the same number of buses.
             */
            int levelSize = queue.size();

            /*
             * We are now processing routes that require one more bus
             * than the previous BFS level.
             *
             * Initial routes are Level 1.
             */
            busesTaken++;

            /*
             * Process exactly the routes belonging to this level.
             *
             * New routes discovered during this loop belong to the
             * next BFS level.
             */
            for (int i = 0; i < levelSize; i++) {

                /*
                 * Get the current bus route.
                 */
                int currentRouteId = queue.poll();

                /*
                 * Get every stop visited by this route.
                 */
                int[] currentRoute = routes[currentRouteId];

                /*
                 * Explore every stop on this bus route.
                 */
                for (int stop : currentRoute) {

                    /*
                     * DESTINATION CHECK
                     *
                     * If the current route contains target, we can
                     * reach the destination using busesTaken buses.
                     *
                     * Since BFS processes levels in increasing order,
                     * this is the minimum number of buses.
                     */
                    if (stop == target) {
                        return busesTaken;
                    }

                    /*
                     * OPTIMIZATION: PROCESS EACH STOP ONLY ONCE
                     *
                     * If this stop has already been expanded, all routes
                     * serving it have already been considered.
                     *
                     * No need to scan stopToRoutes[stop] again.
                     *
                     * Set.add() returns:
                     *
                     *     true  -> This stop was not visited before.
                     *
                     *     false -> This stop was already visited.
                     */
                    if (!visitedStops.add(stop)) {
                        continue;
                    }

                    /*
                     * We have discovered a new transfer stop.
                     *
                     * Find every bus route serving this stop.
                     *
                     * Any unvisited route in this list can be boarded
                     * by transferring at this stop.
                     */
                    List<Integer> nextRoutes = stopToRoutes.get(stop);

                    /*
                     * Visit all routes serving the current stop.
                     */
                    for (int nextRouteId : nextRoutes) {

                        /*
                         * We have already discovered this route.
                         *
                         * There is no need to add it to the queue again.
                         */
                        if (visitedRoutes[nextRouteId]) {
                            continue;
                        }

                        /*
                         * Mark the route as visited immediately.
                         *
                         * This is important:
                         *
                         * We mark it when enqueueing, not when dequeuing.
                         *
                         * Otherwise, multiple routes could discover
                         * and enqueue the same route before it is processed.
                         */
                        visitedRoutes[nextRouteId] = true;

                        /*
                         * Add the next route to the queue.
                         *
                         * It belongs to the next BFS level because
                         * we need to take one additional bus.
                         */
                        queue.offer(nextRouteId);
                    }
                }
            }
        }

        /*
         * BFS has finished.
         *
         * We could not reach target using any sequence of bus transfers.
         */
        return -1;
    }


    /*
     * =====================================================================
     * APPROACH 2: BFS OVER BUS STOPS
     * =====================================================================
     *
     * ALTERNATIVE OPTIMAL SOLUTION
     *
     * Time Complexity:
     *
     *     O(R + S) expected
     *
     * Space Complexity:
     *
     *     O(R + S)
     *
     *
     * Difference from Approach 1:
     *
     *     Approach 1:
     *         Queue contains route IDs.
     *
     *     Approach 2:
     *         Queue contains stop IDs.
     *
     *
     * BFS LEVEL INTERPRETATION:
     *
     *     Initial queue:
     *         Stops reachable without taking a bus.
     *
     *     Level 1:
     *         Stops reachable after taking one bus.
     *
     *     Level 2:
     *         Stops reachable after taking two buses.
     *
     *     And so on.
     */
    public int numBusesToDestinationUsingStopBfs(
            int[][] routes,
            int source,
            int target) {

        /*
         * We are already at the destination.
         */
        if (source == target) {
            return 0;
        }

        int numberOfRoutes = routes.length;

        /*
         * Build stop -> routes mapping.
         */
        Map<Integer, List<Integer>> stopToRoutes =
                new HashMap<>();

        for (int routeId = 0;
             routeId < numberOfRoutes;
             routeId++) {

            for (int stop : routes[routeId]) {

                stopToRoutes
                        .computeIfAbsent(
                                stop,
                                ignored -> new ArrayList<>()
                        )
                        .add(routeId);
            }
        }

        /*
         * If source or target does not occur in any route,
         * reaching the target is impossible.
         */
        if (!stopToRoutes.containsKey(source)
                || !stopToRoutes.containsKey(target)) {

            return -1;
        }

        /*
         * Queue contains BUS STOPS.
         *
         * Initially, we are at source.
         */
        Queue<Integer> queue = new ArrayDeque<>();

        queue.offer(source);

        /*
         * Each stop should be added to the BFS queue only once.
         */
        Set<Integer> visitedStops = new HashSet<>();

        visitedStops.add(source);

        /*
         * Each bus route should be expanded only once.
         *
         * Once we board a route and visit every stop on it,
         * taking the same route again cannot give us any new stops.
         */
        boolean[] visitedRoutes = new boolean[numberOfRoutes];

        /*
         * Initially, we have not taken any bus.
         */
        int busesTaken = 0;

        /*
         * BFS over stops.
         */
        while (!queue.isEmpty()) {

            /*
             * Capture the current BFS level size.
             */
            int levelSize = queue.size();

            /*
             * All stops currently in the queue are reachable using
             * busesTaken buses.
             *
             * We are about to board one additional bus from these stops.
             */
            busesTaken++;

            /*
             * Process all stops in the current level.
             */
            for (int i = 0; i < levelSize; i++) {

                /*
                 * Current stop.
                 */
                int currentStop = queue.poll();

                /*
                 * Find every bus route serving this stop.
                 */
                List<Integer> availableRoutes =
                        stopToRoutes.get(currentStop);

                /*
                 * Try boarding every route that we have not used before.
                 */
                for (int routeId : availableRoutes) {

                    /*
                     * We have already expanded this route.
                     *
                     * Its stops were already added to the BFS when
                     * it was first encountered.
                     */
                    if (visitedRoutes[routeId]) {
                        continue;
                    }

                    /*
                     * Mark the route visited before expanding it.
                     */
                    visitedRoutes[routeId] = true;

                    /*
                     * Board this bus.
                     *
                     * We can now reach every stop in this route
                     * using busesTaken buses.
                     */
                    for (int nextStop : routes[routeId]) {

                        /*
                         * If this route reaches target, we have found
                         * the minimum number of buses.
                         */
                        if (nextStop == target) {
                            return busesTaken;
                        }

                        /*
                         * Add this stop to the next BFS level only
                         * if we have not discovered it before.
                         */
                        if (visitedStops.add(nextStop)) {

                            queue.offer(nextStop);
                        }
                    }
                }
            }
        }

        /*
         * No route sequence can reach target.
         */
        return -1;
    }


    /*
     * =====================================================================
     * APPROACH 3: EXPLICIT ROUTE GRAPH
     * =====================================================================
     *
     * This method explicitly builds the graph where:
     *
     *     Node = Bus route.
     *
     *     Edge = Two routes share at least one bus stop.
     *
     * Then we perform multi-source BFS over this graph.
     *
     * It is useful for understanding the graph model.
     *
     * However, the recommended Approach 1 avoids constructing all
     * route-to-route connections.
     *
     * Let:
     *
     *     d(stop) = Number of routes serving a particular stop.
     *
     * Building route-to-route connections costs approximately:
     *
     *     O(S + sum(d(stop)^2))
     *
     * Space:
     *
     *     O(R + M)
     *
     * where M is the number of distinct route-to-route connections.
     */
    public int numBusesToDestinationUsingExplicitRouteGraph(
            int[][] routes,
            int source,
            int target) {

        /*
         * No bus is needed if we are already at the destination.
         */
        if (source == target) {
            return 0;
        }

        int numberOfRoutes = routes.length;

        /*
         * Build stop -> routes mapping first.
         */
        Map<Integer, List<Integer>> stopToRoutes =
                new HashMap<>();

        for (int routeId = 0;
             routeId < numberOfRoutes;
             routeId++) {

            for (int stop : routes[routeId]) {

                stopToRoutes
                        .computeIfAbsent(
                                stop,
                                ignored -> new ArrayList<>()
                        )
                        .add(routeId);
            }
        }

        /*
         * If source or target is not served by any route,
         * the destination is unreachable.
         */
        if (!stopToRoutes.containsKey(source)
                || !stopToRoutes.containsKey(target)) {

            return -1;
        }

        /*
         * Explicit route graph.
         *
         * routeGraph[0] contains all routes that share at least
         * one stop with Route 0.
         *
         * We use a Set to avoid duplicate route-to-route connections.
         *
         * For example:
         *
         *     Route 0 = [1, 2, 7]
         *     Route 1 = [2, 5, 7]
         *
         * These routes share both stops 2 and 7.
         *
         * We still need only one edge:
         *
         *     Route 0 <-> Route 1
         */
        List<Set<Integer>> routeGraph = new ArrayList<>();

        for (int routeId = 0;
             routeId < numberOfRoutes;
             routeId++) {

            routeGraph.add(new HashSet<>());
        }

        /*
         * For every stop, connect all routes serving that stop.
         */
        for (List<Integer> routesAtStop : stopToRoutes.values()) {

            int size = routesAtStop.size();

            /*
             * Every pair of routes sharing this stop becomes adjacent.
             */
            for (int i = 0; i < size; i++) {

                int firstRoute = routesAtStop.get(i);

                for (int j = i + 1; j < size; j++) {

                    int secondRoute = routesAtStop.get(j);

                    /*
                     * Add an undirected edge between the two routes.
                     */
                    routeGraph.get(firstRoute).add(secondRoute);

                    routeGraph.get(secondRoute).add(firstRoute);
                }
            }
        }

        /*
         * Determine which routes contain the destination.
         *
         * We can also simply check routes while processing BFS.
         *
         * For this implementation, we use a boolean array to make
         * the destination condition explicit.
         */
        boolean[] containsTarget = new boolean[numberOfRoutes];

        for (int routeId : stopToRoutes.get(target)) {

            containsTarget[routeId] = true;
        }

        /*
         * Multi-source BFS over the explicit route graph.
         */
        Queue<Integer> queue = new ArrayDeque<>();

        boolean[] visitedRoutes = new boolean[numberOfRoutes];

        /*
         * Every route serving source is a valid starting route.
         */
        for (int routeId : stopToRoutes.get(source)) {

            visitedRoutes[routeId] = true;

            queue.offer(routeId);
        }

        /*
         * Initial routes require one bus.
         */
        int busesTaken = 0;

        while (!queue.isEmpty()) {

            int levelSize = queue.size();

            busesTaken++;

            for (int i = 0; i < levelSize; i++) {

                int currentRoute = queue.poll();

                /*
                 * If this route contains target, we have reached
                 * the destination.
                 */
                if (containsTarget[currentRoute]) {
                    return busesTaken;
                }

                /*
                 * Explore every route sharing at least one stop
                 * with the current route.
                 */
                for (int nextRoute : routeGraph.get(currentRoute)) {

                    if (visitedRoutes[nextRoute]) {
                        continue;
                    }

                    visitedRoutes[nextRoute] = true;

                    queue.offer(nextRoute);
                }
            }
        }

        return -1;
    }
}
