# **1942. The Number of the Smallest Unoccupied Chair**

**Difficulty:** Medium\
**Topics:** Sorting, Priority Queue, Greedy, Simulation

## **0. Simplify the problem statement**

Imagine a party with infinitely many chairs:

- Chair numbers start from `0`.
- Whenever a friend arrives, they must take the **smallest-numbered available chair**.
- Whenever a friend leaves, their chair becomes available immediately.
- If someone leaves and another person arrives at the same time, the arriving person can reuse the chair that was just freed.

You are given:

```
times[i] = [arrivalTime, leavingTime]
```

Here, `i` is the friend's ID.

Your task is to find:

**Which chair does&#x20;**`targetFriend`**&#x20;occupy when they arrive?**

### **Example**

```
times = [[1,4], [2,3], [4,6]]
targetFriend = 1
```

Friends arrive and leave as follows:

| Time | Event            | Chair allocation     |
| ---- | ---------------- | -------------------- |
| 1    | Friend 0 arrives | Chair 0              |
| 2    | Friend 1 arrives | Chair 1              |
| 3    | Friend 1 leaves  | Chair 1 becomes free |
| 4    | Friend 0 leaves  | Chair 0 becomes free |
| 4    | Friend 2 arrives | Chair 0              |

Friend `1` occupied chair `1`.

**Answer: 1**

## **1. Clarifying questions to ask the interviewer**

Before implementing, clarify these details:

1. **Are arrival times unique?**

   Yes, the constraints guarantee distinct arrival times. Therefore, we never need to resolve two simultaneous arrivals.
2. **Can a friend leave at exactly the same time another friend arrives?**

   Yes. The leaving friend must release their chair before the arriving friend chooses a chair.

   This is important because it determines event-processing order.
3. **Do we need to simulate all chairs or only chairs used so far?**

   Only chairs used so far. Although infinitely many chairs exist, we can generate chair numbers sequentially.
4. **Can we assume friend IDs correspond to indices in&#x20;**`times`**?**

   Yes. `times[i]` represents friend `i`.

## **2. Core intuition: Two priority queues**

The key observation is that we need to efficiently answer two different questions.

**Question 1: Which occupied chair becomes available next?**

We need to know which friend leaves earliest.

**Question 2: Which available chair has the smallest number?**

We need to assign the smallest available chair.

These are two different ordering requirements.

Therefore, use two min-heaps (priority queues).

### **Heap 1: Occupied chairs**

Stores:

```
[arrival-independent leavingTime, chairNumber]
```

More precisely, each entry represents:

```
(leavingTime, chairNumber)
```

This heap helps us find the friend who leaves earliest.

Ordering:

```
Smallest leavingTime first
```

### **Heap 2: Available chairs**

Stores:

```
chairNumber
```

This heap helps us find the smallest available chair.

Ordering:

```
Smallest chairNumber first
```

### **What about chairs that have never been used?**

We don't need to insert infinitely many chairs into the heap!

Maintain a variable:

```
int nextChair = 0;
```

It represents the smallest chair number that has never been allocated.

When no previously occupied chair is available:

```
chair = nextChair++;
```

Otherwise:

```
chair = availableChairs.poll();
```

This is the important optimization.

## **3. Visualizing the algorithm**

Consider:

```
times = [[1,4], [2,3], [4,6]]
targetFriend = 1
```

Initially:

```
Available chairs = []
Occupied chairs  = []
nextChair = 0
```

**Time = 1: Friend 0 arrives**

No available chairs.

Assign chair `0`.

```
Available = []
Occupied  = [(4, 0)]
nextChair = 1
```

**Time = 2: Friend 1 arrives**

No available chairs.

Assign chair `1`.

```
Available = []
Occupied  = [(3, 1), (4, 0)]
nextChair = 2
```

Friend `1` is our target!

Therefore, we can immediately return `1`.

Notice that we don't need to simulate the remaining events.

### **General event-processing diagram**

\#chatgpt-mermaid-\_r_cqa\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_cqa\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_cqa\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_cqa\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_cqa\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_cqa\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_cqa\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_cqa\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_cqa\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_cqa\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_cqa\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_cqa\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_cqa\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_cqa\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_cqa\_ p{margin:0;}#chatgpt-mermaid-\_r_cqa\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_cqa\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_cqa\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_cqa\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_cqa\_ .label text,#chatgpt-mermaid-\_r_cqa\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_cqa\_ .node rect,#chatgpt-mermaid-\_r_cqa\_ .node circle,#chatgpt-mermaid-\_r_cqa\_ .node ellipse,#chatgpt-mermaid-\_r_cqa\_ .node polygon,#chatgpt-mermaid-\_r_cqa\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_cqa\_ .rough-node .label text,#chatgpt-mermaid-\_r_cqa\_ .node .label text,#chatgpt-mermaid-\_r_cqa\_ .image-shape .label,#chatgpt-mermaid-\_r_cqa\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_cqa\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_cqa\_ .rough-node .label,#chatgpt-mermaid-\_r_cqa\_ .node .label,#chatgpt-mermaid-\_r_cqa\_ .image-shape .label,#chatgpt-mermaid-\_r_cqa\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_cqa\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_cqa\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_cqa\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_cqa\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_cqa\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_cqa\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_cqa\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_cqa\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_cqa\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_cqa\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_cqa\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_cqa\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_cqa\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_cqa\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_cqa\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_cqa\_ .icon-shape,#chatgpt-mermaid-\_r_cqa\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_cqa\_ .icon-shape p,#chatgpt-mermaid-\_r_cqa\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_cqa\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_cqa\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_cqa\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_cqa\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_cqa\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_cqa\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_cqa\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_cqa\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_cqa\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_cqa\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_cqa\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_cqa\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_cqa\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_cqa\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_cqa\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_cqa\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_cqa\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_cqa\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_cqa\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_cqa\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_cqa\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_cqa\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_cqa\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_cqa\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_cqa\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_cqa\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_cqa\_ .node rect,#chatgpt-mermaid-\_r_cqa\_ .node circle,#chatgpt-mermaid-\_r_cqa\_ .node ellipse,#chatgpt-mermaid-\_r_cqa\_ .node polygon,#chatgpt-mermaid-\_r_cqa\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_cqa\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_cqa\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_cqa\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_cqa\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_cqa\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Sort friends by arrival timeProcess next arriving friendRemove all chairs whoseleaving time <= arrival timeAdd released chairs toavailable min-heapAny available chair?Take smallest available chairAllocate next unused chairIs this the target friend?Return chair numberAdd chair to occupiedmin-heapYesNoYesNo

The most important detail is:

```
leavingTime <= arrivalTime
```

Not:

```
leavingTime < arrivalTime
```

Why?

Because chairs become available at the exact moment their owners leave.

# **4. All possible solutions**

## **Solution 1: Brute force simulation**

### **Intuition**

We can simulate every arrival and departure without using priority queues.

Maintain an array:

```
boolean[] occupied;
```

For every arriving friend:

1. Check all previously assigned chairs.
2. Mark chairs as free if their owners have already left.
3. Scan from chair `0` to find the first available chair.
4. Assign that chair to the arriving friend.
5. If this is the target friend, return the chair.

We can sort friends by arrival time first.

### **Java 24 implementation**

```java

import java.util.*;

class Solution {

    public int smallestChair(int[][] times, int targetFriend) {

        int n = times.length;

        // Each entry contains:
        // [arrivalTime, leavingTime, friendId]
        int[][] friends = new int[n][3];

        for (int i = 0; i < n; i++) {
            friends[i][0] = times[i][0];
            friends[i][1] = times[i][1];
            friends[i][2] = i;
        }

        // Process friends in chronological arrival order.
        Arrays.sort(friends, Comparator.comparingInt(a -> a[0]));

        // At most n chairs will ever be occupied.
        boolean[] occupied = new boolean[n];

        // chairOfFriend[i] stores the chair assigned to friend i.
        int[] chairOfFriend = new int[n];

        for (int[] friend : friends) {

            int arrival = friend[0];
            int leaving = friend[1];
            int friendId = friend[2];

            // Release chairs belonging to friends who have left.
            // <= is important because leaving at the exact arrival
            // time makes the chair immediately available.
            for (int previous = 0; previous < n; previous++) {

                if (occupied[previous]
                        && chairOfFriend[previous] >= 0) {

                    // This brute-force implementation needs
                    // each friend's leaving time, so we inspect
                    // their original interval.
                    if (times[previous][1] <= arrival) {

                        occupied[chairOfFriend[previous]] = false;
                        chairOfFriend[previous] = -1;
                    }
                }
            }

            // Find the smallest available chair.
            int chair = 0;

            while (chair < n && occupied[chair]) {
                chair++;
            }

            occupied[chair] = true;
            chairOfFriend[friendId] = chair;

            if (friendId == targetFriend) {
                return chair;
            }

            // Store leaving time indirectly through times[].
            // The original interval is available for each friend.
        }

        return -1;
    }
}

```

**Important:** This implementation contains a subtle issue: `chairOfFriend` alone cannot distinguish a friend who has left from one who has never arrived, and releasing chairs by scanning friend IDs is not a clean simulation. A correct brute-force implementation should track each friend's current occupancy and release events explicitly.

Here is the corrected, simpler brute-force implementation:

```java

import java.util.*;

class Solution {

    public int smallestChair(int[][] times, int targetFriend) {

        int n = times.length;

        int[][] friends = new int[n][3];

        for (int i = 0; i < n; i++) {
            friends[i] = new int[]{
                times[i][0], times[i][1], i
            };
        }

        Arrays.sort(friends, Comparator.comparingInt(a -> a[0]));

        // chairOwner[c] = friend currently occupying chair c.
        // -1 means the chair is free.
        int[] chairOwner = new int[n];
        Arrays.fill(chairOwner, -1);

        for (int[] friend : friends) {

            int arrival = friend[0];
            int leaving = friend[1];
            int friendId = friend[2];

            // Release every chair whose owner has already left.
            for (int chair = 0; chair < n; chair++) {

                int owner = chairOwner[chair];

                if (owner != -1 && times[owner][1] <= arrival) {
                    chairOwner[chair] = -1;
                }
            }

            // Scan from chair 0 to find the smallest free chair.
            int chair = 0;

            while (chair < n && chairOwner[chair] != -1) {
                chair++;
            }

            // Assign the smallest free chair.
            chairOwner[chair] = friendId;

            if (friendId == targetFriend) {
                return chair;
            }
        }

        return -1;
    }
}

```

**Complexity:**

- Sorting: \\(O(n\log n)\\).
- Releasing chairs: \\(O(n)\\) per arrival.
- Finding a free chair: \\(O(n)\\) per arrival.
- Total time: \\(O(n^2)\\).
- Space: \\(O(n)\\).

This is acceptable for understanding the simulation but not the optimal approach.

## **Solution 2: Optimal approach using two min-heaps**

This is the recommended interview solution.

### **Step 1: Sort friends by arrival time**

We need to process events chronologically.

Each friend has:

```
arrivalTime
leavingTime
friendId
```

We preserve the original friend ID because sorting changes the order.

### **Step 2: Maintain two priority queues**

```
PriorityQueue<Integer> available;
```

Stores available chair numbers.

```
PriorityQueue<OccupiedChair> occupied;
```

Stores occupied chairs, ordered by leaving time.

We can use a Java record to represent occupied chairs.

### **Step 3: Release chairs before assigning a new one**

For the current friend's arrival time:

```
while (!occupied.isEmpty()
        && occupied.peek().leavingTime() <= arrival) {

    available.offer(occupied.poll().chairNumber());
}
```

This is the heart of the problem.

Why use a `while` instead of an `if`?

Because multiple friends might have left before the current arrival.

We must release all of their chairs, not just one.

### **Step 4: Allocate the smallest available chair**

```
int chair;

if (!available.isEmpty()) {
    chair = available.poll();
} else {
    chair = nextChair++;
}
```

Because `available` is a min-heap, `poll()` always returns the smallest free chair.

### **Step 5: Check whether this is the target friend**

```
if (friendId == targetFriend) {
    return chair;
}
```

We don't need to process any more friends.

### **Step 6: Mark the chair as occupied**

```
occupied.offer(new OccupiedChair(leaving, chair));
```

Now the heap knows when this chair will become available.

## **Optimal Java 24 implementation**

```java

import java.util.*;

class Solution {

    // Represents a chair that is currently occupied.
    //
    // leavingTime: when the chair becomes available.
    // chairNumber: which chair will become available.
    //
    // Records are useful here because this is an immutable
    // data carrier with automatically generated accessors.
    private record OccupiedChair(
        int leavingTime,
        int chairNumber
    ) {}

    public int smallestChair(int[][] times, int targetFriend) {

        int n = times.length;

        // ------------------------------------------------
        // STEP 1: Sort friends by arrival time.
        // ------------------------------------------------
        //
        // Store:
        // [arrivalTime, leavingTime, friendId]
        //
        // We must preserve friendId because sorting changes
        // the original ordering of friends.
        //
        // Arrival times are guaranteed to be distinct,
        // so no secondary sorting criterion is necessary.

        int[][] friends = new int[n][3];

        for (int i = 0; i < n; i++) {

            friends[i][0] = times[i][0];
            friends[i][1] = times[i][1];
            friends[i][2] = i;
        }

        Arrays.sort(
            friends,
            Comparator.comparingInt(friend -> friend[0])
        );

        // ------------------------------------------------
        // STEP 2: Create two min-heaps.
        // ------------------------------------------------

        // Heap 1:
        // Stores chairs that are currently unoccupied.
        //
        // The smallest chair number must be allocated first.
        //
        // Example:
        // available = [0, 2, 5]
        // poll() returns 0.

        PriorityQueue<Integer> available = new PriorityQueue<>();

        // Heap 2:
        // Stores currently occupied chairs.
        //
        // We prioritize the friend who leaves earliest.
        //
        // Example:
        // occupied = [(3, 1), (5, 0), (7, 2)]
        // peek() returns (3, 1).
        //
        // If two friends leave simultaneously, their chair
        // release order does not matter. Both will be released
        // before the next arrival.

        PriorityQueue<OccupiedChair> occupied =
            new PriorityQueue<>(
                Comparator.comparingInt(OccupiedChair::leavingTime)
            );

        // The smallest chair number that has NEVER been allocated.
        //
        // Initially, no chair has been allocated.
        // Therefore, the first unused chair is 0.
        //
        // We do not need to insert infinitely many chairs
        // into the available heap.

        int nextChair = 0;

        // ------------------------------------------------
        // STEP 3: Process friends chronologically.
        // ------------------------------------------------

        for (int[] friend : friends) {

            int arrival = friend[0];
            int leaving = friend[1];
            int friendId = friend[2];

            // ------------------------------------------------
            // STEP 4: Release all chairs that have become free.
            // ------------------------------------------------
            //
            // Important condition:
            //
            // leavingTime <= arrival
            //
            // Why <= and not < ?
            //
            // Because a friend leaving at time 4 makes their
            // chair available to someone arriving at time 4.
            //
            // The occupied min-heap guarantees that we always
            // process the earliest leaving time first.
            //
            // We continue until no more chairs can be released.

            while (
                !occupied.isEmpty()
                && occupied.peek().leavingTime() <= arrival
            ) {

                // Remove the friend who leaves earliest.
                OccupiedChair freed = occupied.poll();

                // Return their chair to the available heap.
                available.offer(freed.chairNumber());
            }

            // ------------------------------------------------
            // STEP 5: Allocate the smallest available chair.
            // ------------------------------------------------

            int chair;

            if (!available.isEmpty()) {

                // Reuse the smallest previously freed chair.
                //
                // PriorityQueue.poll() returns the minimum.
                chair = available.poll();

            } else {

                // No previously allocated chair is available.
                //
                // Allocate the next never-used chair.
                chair = nextChair++;
            }

            // ------------------------------------------------
            // STEP 6: Check whether this is our target friend.
            // ------------------------------------------------

            // We only need the chair assigned at arrival.
            // There is no reason to simulate future events.
            if (friendId == targetFriend) {
                return chair;
            }

            // ------------------------------------------------
            // STEP 7: Mark this chair as occupied.
            // ------------------------------------------------

            // Store when this chair will become available again.
            //
            // The occupied heap will automatically maintain
            // chronological leaving-time order.

            occupied.offer(new OccupiedChair(leaving, chair));
        }

        // Every friend is guaranteed to arrive.
        // This statement is unreachable for valid input.
        return -1;
    }
}

```

## **5. Dry run of the optimal solution**

Consider a slightly more interesting example:

```
times = new int[][] {
    {1, 8},  // Friend 0
    {2, 5},  // Friend 1
    {3, 6},  // Friend 2
    {4, 7},  // Friend 3
    {5, 9}   // Friend 4
};

targetFriend = 4;
```

### **Initial state**

```
available = []
occupied  = []
nextChair = 0
```

### **Time 1: Friend 0 arrives**

No available chairs.

Allocate chair `0`.

```
available = []
occupied  = [(8, 0)]
nextChair = 1
```

### **Time 2: Friend 1 arrives**

No available chairs.

Allocate chair `1`.

```
available = []
occupied  = [(5, 1), (8, 0)]
nextChair = 2
```

### **Time 3: Friend 2 arrives**

No available chairs.

Allocate chair `2`.

```
available = []
occupied  = [(5, 1), (8, 0), (6, 2)]
nextChair = 3
```

### **Time 4: Friend 3 arrives**

No available chairs.

Allocate chair `3`.

```
available = []
occupied  = [(5, 1), (6, 2), (8, 0), (7, 3)]
nextChair = 4
```

### **Time 5: Friend 4 arrives**

This is where the interesting part happens.

Before allocating a chair, inspect the occupied heap.

```
occupied = [(5, 1), (6, 2), (7, 3), (8, 0)]
```

The earliest leaving time is `5`.

Since:

```
5 <= 5
```

Friend 1 leaves, and chair `1` becomes available.

Update:

```
available = [1]
occupied  = [(6, 2), (7, 3), (8, 0)]
```

Now allocate the smallest available chair:

```
chair = available.poll();
```

Therefore:

```
chair = 1
```

Friend 4 is our target.

**Answer: 1**

Notice something important:

Even though chairs `0`, `2`, and `3` are occupied, chair `1` is reused immediately.

## **6. Why does the optimal algorithm work?**

There are two important correctness properties.

### **Property 1: The occupied heap always releases every eligible chair**

The occupied heap is ordered by leaving time.

Therefore, its root always represents the earliest departure.

When processing an arrival at time `t`, we repeatedly remove entries satisfying:

\\[ leavingTime \leq t \\]

When the loop finishes, every chair whose owner has already left is available.

No chair that should be released remains in the occupied heap.

### **Property 2: The available heap always gives the smallest free chair**

Every previously allocated chair that becomes free is inserted into the available min-heap.

The smallest never-used chair is tracked separately by `nextChair`.

If the available heap is non-empty, its minimum must be smaller than `nextChair`.

Why?

Because chairs are allocated sequentially starting from zero. Any chair smaller than `nextChair` has already been allocated at least once.

Thus:

- If a previously allocated chair is available, it is smaller than every never-used chair.
- The available min-heap returns the smallest such chair.
- Otherwise, `nextChair` is the smallest available chair.

Therefore, we always assign the smallest unoccupied chair.

Together, these properties prove that the algorithm assigns the correct chair to every friend, including the target.

# **7. Complexity analysis**

Let `n` be the number of friends.

| Operation                  | Time complexity  |
| -------------------------- | ---------------- |
| Construct friend array     | \\(O(n)\\)       |
| Sort friends by arrival    | \\(O(n\log n)\\) |
| Insert into occupied heap  | \\(O(\log n)\\)  |
| Remove from occupied heap  | \\(O(\log n)\\)  |
| Insert into available heap | \\(O(\log n)\\)  |
| Remove from available heap | \\(O(\log n)\\)  |

### **Overall time complexity**

\\[ \boxed{O(n\log n)} \\]

Why?

- Sorting takes \\(O(n\log n)\\).
- Each friend enters the occupied heap at most once.
- Each friend leaves the occupied heap at most once.
- Each chair is inserted into and removed from the available heap at most once during the simulation.

There are only \\(O(n)\\) heap operations, each costing \\(O(\log n)\\).

### **Overall space complexity**

\\[ \boxed{O(n)} \\]

Breakdown:

| Data structure      | Space      |
| ------------------- | ---------- |
| Sorted friend array | \\(O(n)\\) |
| Occupied min-heap   | \\(O(n)\\) |
| Available min-heap  | \\(O(n)\\) |
| Other variables     | \\(O(1)\\) |

Total auxiliary space:

\\[ O(n) \\]

# **8. Edge cases to watch out for**

### **Case 1: A friend leaves exactly when another arrives**

```
times = new int[][] {
    {1, 4},
    {2, 5},
    {4, 6}
};

targetFriend = 2;
```

At time `4`, friend 0 leaves and friend 2 arrives.

Friend 2 must receive chair `0`.

This is why we use:

```
leavingTime <= arrival
```

### **Case 2: Multiple friends leave before an arrival**

```
Friend 0: [1, 5] -> chair 0
Friend 1: [2, 6] -> chair 1
Friend 2: [3, 7] -> chair 2

Friend 3 arrives at time 8.
```

All three chairs are available.

```
available = [0, 1, 2]
```

Friend 3 must get chair `0`.

The `while` loop is essential here.

### **Case 3: Available chairs are not released in numerical order**

```
Chair 0 becomes free at time 10.
Chair 1 becomes free at time 5.
Chair 2 becomes free at time 7.
```

Suppose someone arrives at time 11.

All three chairs are free.

The correct answer is chair `0`, not the chair that became free first.

This is why we need two different heaps:

- Occupied heap: ordered by leaving time.
- Available heap: ordered by chair number.

### **Case 4: No previously allocated chair is available**

```
available = []
nextChair = 4
```

The next arriving friend gets chair `4`.

### **Case 5: Target friend arrives first**

The target gets chair `0`, because every chair is initially available and chair `0` is the smallest.

# **9. Interviewer follow-up questions**

**Q1. Why do we need two priority queues? Can't we solve this using just one?**

We have two independent ordering requirements:

- Find the earliest departure.
- Find the smallest available chair.

One min-heap cannot efficiently maintain both orderings simultaneously.

Two heaps give us \\(O(\log n)\\) insertion and removal for both requirements.

**Q2. Why don't we store all infinite chairs in the available heap?**

Because that is impossible and unnecessary.

We only store previously allocated chairs that have become free.

The `nextChair` variable represents the smallest never-used chair.

This allows us to simulate infinitely many chairs using only \\(O(n)\\) space.

**Q3. Why do we sort by arrival time instead of departure time?**

The problem requires assigning chairs in arrival order.

The next arriving friend must receive the smallest unoccupied chair at that particular moment.

Sorting by departure time would not preserve the required sequence of assignments.

**Q4. Why do we check&#x20;**`<=`**&#x20;rather than&#x20;**`<`**?**

Because a chair becomes available at the exact departure time.

If one friend leaves at time `5` and another arrives at time `5`, the arriving friend can immediately reuse that chair.

**Q5. Can we avoid sorting the friends?**

Yes.

We can use a `TreeMap` keyed by arrival time, or sort friend IDs using their arrival times.

However, sorting is the simplest and most efficient approach for this input representation.

**Q6. Can we use a&#x20;**`TreeSet`**&#x20;instead of a priority queue for available chairs?**

Yes.

A `TreeSet<Integer>` maintains sorted order and supports:

```
available.first();
available.remove(chair);
available.add(chair);
```

All these operations take \\(O(\log n)\\).

However, a `PriorityQueue` is simpler because we only need to insert and extract the minimum.

**Q7. What if two friends have the same leaving time?**

No problem.

Both entries can exist in the occupied heap.

When the next friend arrives, the `while` loop releases both chairs if their leaving times are less than or equal to the arrival time.

We don't care which one is released first because the available heap independently orders chairs by chair number.

**Q8. Can we stop processing immediately after finding the target friend's chair?**

Absolutely.

The question asks only which chair the target occupies upon arrival.

Once that chair has been assigned, future arrivals and departures cannot change the answer.

# **10. What to remember for interviews**

This problem is a classic example of **two priority queues solving two different greedy requirements**.

Remember this mental model:

| Requirement                       | Data structure                   |
| --------------------------------- | -------------------------------- |
| Who leaves earliest?              | Min-heap ordered by leaving time |
| Which chair is smallest and free? | Min-heap ordered by chair number |
| Smallest never-used chair?        | `nextChair` variable             |
| Which friend arrives next?        | Sort by arrival time             |

The entire algorithm can be remembered with four steps:

```
// 1. Process friends by arrival time.

// 2. Release all chairs where leavingTime <= arrivalTime.

// 3. Take the smallest available chair,
//    or allocate nextChair if none is available.

// 4. If this is targetFriend, return the chair.
//    Otherwise, add the chair to occupied.
```

**The key interview insight:** Whenever a problem asks you to maintain two different minimums over two different sets of objects, consider using two priority queues.

This pattern appears frequently in:

- Meeting Rooms III.
- CPU Task Scheduling.
- Minimum Number of Platforms.
- Server Allocation.
- Resource Scheduling.
- Event Simulation.

**Final recommended solution:** Two min-heaps + sorting, with \\(O(n\log n)\\) time and \\(O(n)\\) space.
