# **1353. Maximum Number of Events That Can Be Attended**

**Difficulty:** Medium\
**Pattern:** Greedy + Sorting + Min Heap (PriorityQueue)\
**Key idea:** Always attend the event that expires the earliest among all events currently available.

# **0. Simplify the problem statement**

You are given several events. Each event has:

- `startDay`: The first day you can attend it.
- `endDay`: The last day you can attend it.

Rules:

1. You can attend an event on any one day between its start and end days (inclusive).
2. You can attend at most one event per day.
3. Once you attend an event, you cannot attend it again.
4. Your goal is to attend the maximum possible number of events.

**Example:**

```
events = [[1,2], [2,3], [3,4]]
```

We can attend:

```
Day 1 -> Event [1,2]
Day 2 -> Event [2,3]
Day 3 -> Event [3,4]
```

Answer = `3`.

The interesting part is that multiple events might be available on the same day, but we can attend only one.

So the question becomes:

**When multiple events are available, which one should we attend first?**

That is where Greedy comes in.

# **1. Clarifying questions to ask the interviewer**

| Question                                           | Why clarify?                                                |
| -------------------------------------------------- | ----------------------------------------------------------- |
| Can we attend only one event per day?              | Establishes the scheduling constraint.                      |
| Are start and end days inclusive?                  | Determines whether attending on the boundary days is valid. |
| Can we attend an event on any day in its interval? | Confirms that we choose the attendance day ourselves.       |
| Can we reorder events arbitrarily?                 | Confirms that input order does not constrain scheduling.    |
| Are event intervals guaranteed to be valid?        | Determines whether additional validation is necessary.      |

Given the problem statement, we can assume all these conditions hold.

# **2. Core intuition: Why Greedy + Min Heap?**

Imagine today is day 2.

We have three available events:

```
Event A: [1, 5]
Event B: [2, 3]
Event C: [2, 8]
```

We can attend only one event today.

Which one should we choose?

- Event A expires on day 5.
- Event B expires on day 3.
- Event C expires on day 8.

**We should attend Event B because it expires the earliest.**

Why?

Because Event B has the least flexibility. If we postpone it, we might lose the opportunity to attend it.

Events A and C have more flexibility. We can potentially attend them on later days.

This gives us the fundamental greedy rule:

> Always attend the available event with the earliest ending day.

This is called the **Earliest Deadline First (EDF)** greedy strategy.

## **2.1 Why do we need a Min Heap?**

On any particular day, multiple events may be available.

We need to efficiently identify the event with the smallest ending day.

A Min Heap gives us:

- Insert an event's ending day: `O(log n)`
- Get the smallest ending day: `O(1)`
- Remove the smallest ending day: `O(log n)`

Java provides `PriorityQueue`, which implements a Min Heap by default.

```
PriorityQueue<Integer> minHeap = new PriorityQueue<>();
```

The smallest element is always at the top.

## **2.2 Why sort events by start day?**

We process days chronologically.

When we reach day `d`, we need to know which events have started.

Sorting by start day allows us to efficiently add all events that have become available.

For example:

```
Events:
[1, 4]
[1, 2]
[2, 5]
[4, 6]
```

After sorting by start day:

```
[1, 4]
[1, 2]
[2, 5]
[4, 6]
```

As we move through the days, we add events whose start day is less than or equal to the current day.

The heap handles the ending days.

So we maintain:

- Sorted array: helps us discover newly available events.
- Min Heap: helps us choose the event that expires earliest.

# **3. Optimal algorithm: Step-by-step walkthrough**

Consider:

```
events = [[1,2], [2,3], [3,4], [1,2]]
```

Sort by starting day:

```
Index  Event
  0    [1,2]
  1    [1,2]
  2    [2,3]
  3    [3,4]
```

We maintain:

```
day       = Current day
i         = Index of next unprocessed event
minHeap   = Ending days of available events
answer    = Number of attended events
```

### **Day 1**

Two events start on day 1.

```
Add [1,2] -> Heap: [2]
Add [1,2] -> Heap: [2,2]
```

Choose the event ending earliest.

```
Attend one event ending on day 2.

Heap: [2]
answer = 1
```

### **Day 2**

Add events starting on day 2.

```
Add [2,3]

Heap: [2,3]
```

Choose the event ending earliest.

```
Attend event ending on day 2.

Heap: [3]
answer = 2
```

### **Day 3**

Add events starting on day 3.

```
Add [3,4]

Heap: [3,4]
```

Attend event ending on day 3.

```
Heap: [4]
answer = 3
```

### **Day 4**

```
Heap: [4]
```

Attend the remaining event.

```
Heap: []
answer = 4
```

Final answer:

```
4
```

## **3.1 Visual representation**

\#chatgpt-mermaid-\_r_djc\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_djc\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_djc\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_djc\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_djc\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_djc\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_djc\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_djc\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_djc\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_djc\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_djc\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_djc\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_djc\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_djc\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_djc\_ p{margin:0;}#chatgpt-mermaid-\_r_djc\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_djc\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_djc\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_djc\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_djc\_ .label text,#chatgpt-mermaid-\_r_djc\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_djc\_ .node rect,#chatgpt-mermaid-\_r_djc\_ .node circle,#chatgpt-mermaid-\_r_djc\_ .node ellipse,#chatgpt-mermaid-\_r_djc\_ .node polygon,#chatgpt-mermaid-\_r_djc\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_djc\_ .rough-node .label text,#chatgpt-mermaid-\_r_djc\_ .node .label text,#chatgpt-mermaid-\_r_djc\_ .image-shape .label,#chatgpt-mermaid-\_r_djc\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_djc\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_djc\_ .rough-node .label,#chatgpt-mermaid-\_r_djc\_ .node .label,#chatgpt-mermaid-\_r_djc\_ .image-shape .label,#chatgpt-mermaid-\_r_djc\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_djc\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_djc\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_djc\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_djc\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_djc\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_djc\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_djc\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_djc\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_djc\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_djc\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_djc\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_djc\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_djc\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_djc\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_djc\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_djc\_ .icon-shape,#chatgpt-mermaid-\_r_djc\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_djc\_ .icon-shape p,#chatgpt-mermaid-\_r_djc\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_djc\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_djc\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_djc\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_djc\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_djc\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_djc\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_djc\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_djc\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_djc\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_djc\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_djc\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_djc\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_djc\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_djc\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_djc\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_djc\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_djc\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_djc\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_djc\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_djc\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_djc\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_djc\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_djc\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_djc\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_djc\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_djc\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_djc\_ .node rect,#chatgpt-mermaid-\_r_djc\_ .node circle,#chatgpt-mermaid-\_r_djc\_ .node ellipse,#chatgpt-mermaid-\_r_djc\_ .node polygon,#chatgpt-mermaid-\_r_djc\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_djc\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_djc\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_djc\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_djc\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_djc\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Sort events by start dayInitialize Min HeapMove to current dayAdd all events starting todayor earlierRemove expired eventsIs heap empty?Skip to next event's start dayAttend event with earliestend dayIncrement answer and dayAll events processed andheap empty?Return answerYesNoNoYes

# **4. All possible solutions in Java 24**

## **Approach 1: Brute Force — Try every possible assignment**

**Mental model:** For each day, try attending each available event and explore all possible combinations.

We can use backtracking to explore every possible schedule.

```java
class Solution {

    public int maxEvents(int[][] events) {

        // Find the maximum ending day.
        int maxDay = 0;

        for (int[] event : events) {
            maxDay = Math.max(maxDay, event[1]);
        }

        // Track which events have already been attended.
        boolean[] attended = new boolean[events.length];

        return backtrack(events, attended, 1, maxDay);
    }

    private int backtrack(
            int[][] events,
            boolean[] attended,
            int day,
            int maxDay
    ) {

        // No days remain, so no additional events can be attended.
        if (day > maxDay) {
            return 0;
        }

        // Option 1:
        // Do not attend any event today.
        // This allows us to explore schedules where we intentionally
        // leave a day unused.
        int best = backtrack(events, attended, day + 1, maxDay);

        // Option 2:
        // Try attending each event available today.
        for (int i = 0; i < events.length; i++) {

            // An event can be attended only if:
            // 1. It has not already been attended.
            // 2. Its start day is not after today.
            // 3. Its ending day is not before today.
            if (!attended[i]
                    && events[i][0] <= day
                    && day <= events[i][1]) {

                attended[i] = true;

                // Attend this event and explore the remaining days.
                best = Math.max(
                        best,
                        1 + backtrack(
                                events,
                                attended,
                                day + 1,
                                maxDay
                        )
                );

                // Backtrack:
                // Restore the event's availability so other
                // scheduling combinations can be explored.
                attended[i] = false;
            }
        }

        return best;
    }
}
```

**Complexity analysis:**

- Time: Exponential in the worst case. The algorithm explores combinations of events and attendance days.
- Space: `O(n + D)` for the recursion stack and the `attended` array, where `D` is the maximum ending day.

This approach is useful for understanding the problem but is completely impractical for `n = 100,000`.

## **Approach 2: Greedy + Sorting + Linear Search**

**Mental model:** Sort events by their starting days. For each event, find the earliest available day within its interval.

We maintain a `TreeSet` of available days.

However, a more straightforward implementation uses a `TreeSet` to efficiently find the smallest available day.

```java
import java.util.*;

class Solution {

    public int maxEvents(int[][] events) {

        // Sort events by their starting day.
        Arrays.sort(events, Comparator.comparingInt(e -> e[0]));

        // Find the maximum ending day.
        int maxDay = 0;

        for (int[] event : events) {
            maxDay = Math.max(maxDay, event[1]);
        }

        // TreeSet stores days that are still available.
        // Initially, every day is available.
        TreeSet<Integer> availableDays = new TreeSet<>();

        for (int day = 1; day <= maxDay; day++) {
            availableDays.add(day);
        }

        int answer = 0;

        for (int[] event : events) {

            int start = event[0];
            int end = event[1];

            // Find the earliest available day >= start.
            Integer day = availableDays.ceiling(start);

            // If no available day exists within the event's interval,
            // this event cannot be attended.
            if (day != null && day <= end) {

                // Attend this event on the earliest available day.
                answer++;

                // Remove the day because only one event
                // can be attended on a particular day.
                availableDays.remove(day);
            }
        }

        return answer;
    }
}
```

**Important:** This is a valid greedy approach, but it is not the same greedy strategy as the Min Heap solution.

Here we process events by starting day and assign each event to its earliest available day. The earliest available day is a useful scheduling rule for interval matching.

**Complexity analysis:**

- Sorting: `O(n log n)`.
- Building the TreeSet: `O(D log D)`.
- Each event requires a ceiling lookup and potentially a removal: `O(log D)`.
- Total time: `O(n log n + D log D)`.
- Space: `O(D)`.

Here, `D` is the maximum ending day, at most `100,000`.

This approach is accepted under the given constraints, but it uses more memory than necessary.

## **Approach 3: Optimal — Greedy + Sorting + Min Heap**

This is the most commonly expected interview solution.

### **Java 24 implementation**

```java
import java.util.*;

class Solution {

    public int maxEvents(int[][] events) {

        // STEP 1: Sort events by their starting day.
        //
        // WHY?
        // We process days chronologically.
        // Sorting lets us add events as soon as they become available.
        //
        // Example:
        // [2, 5], [1, 3], [1, 2]
        //
        // After sorting:
        // [1, 3], [1, 2], [2, 5]
        //
        // Time: O(n log n)
        // Space: O(log n) auxiliary sorting space in typical
        // Java primitive-array sorting implementations.
        Arrays.sort(events, Comparator.comparingInt(e -> e[0]));

        // STEP 2: Create a Min Heap.
        //
        // We store only ending days.
        //
        // WHY only ending days?
        // Once an event has started, we only need to know
        // when it expires to decide which event to attend.
        //
        // The smallest ending day will always be at the top.
        //
        // add(): O(log n)
        // peek(): O(1)
        // poll(): O(log n)
        PriorityQueue<Integer> minHeap = new PriorityQueue<>();

        int n = events.length;

        // Index of the next event that has not been added to the heap.
        int i = 0;

        // Current day.
        int day = 1;

        // Number of events attended.
        int answer = 0;

        // Continue while there are unprocessed events
        // or events waiting in the heap.
        while (i < n || !minHeap.isEmpty()) {

            // STEP 3: Handle days when no event is currently available.
            //
            // If the heap is empty, there is nothing to attend today.
            // Instead of incrementing day one by one, jump directly
            // to the next event's starting day.
            //
            // WHY?
            // Consider events = [[100000, 100000]].
            // We should not unnecessarily process 99,999 empty days.
            if (minHeap.isEmpty()) {
                day = Math.max(day, events[i][0]);
            }

            // STEP 4: Add all events that have started by today.
            //
            // An event is available if:
            // startDay <= currentDay
            //
            // We add its ending day to the Min Heap.
            while (i < n && events[i][0] <= day) {

                minHeap.offer(events[i][1]);

                i++;
            }

            // STEP 5: Remove expired events.
            //
            // An event is expired if:
            // endDay < currentDay
            //
            // Notice the strict less-than comparison.
            //
            // If endDay == day, the event is STILL attendable today
            // because the interval is inclusive.
            //
            // We remove expired events until the heap contains
            // only events that can still be attended.
            while (!minHeap.isEmpty() && minHeap.peek() < day) {
                minHeap.poll();
            }

            // STEP 6: Attend the event with the earliest ending day.
            //
            // WHY?
            // The event with the earliest deadline has the least
            // remaining flexibility.
            //
            // Postponing it could cause us to lose it.
            // Events with later deadlines can potentially be attended
            // on subsequent days.
            if (!minHeap.isEmpty()) {

                // Remove the event with the earliest deadline.
                minHeap.poll();

                // We successfully attended one event today.
                answer++;

                // Move to the next day because only one event
                // can be attended per day.
                day++;
            }
        }

        // STEP 7: Return the maximum number of events attended.
        return answer;
    }
}
```

### **Complexity analysis**

Let:

- `n` = number of events.
- `D` = maximum ending day.
- At most `n` events enter the heap.
- At most `n` events leave the heap.

| Operation               | Complexity   |
| ----------------------- | ------------ |
| Sorting events          | `O(n log n)` |
| Inserting into heap     | `O(n log n)` |
| Removing expired events | `O(n log n)` |
| Attending events        | `O(n log n)` |
| Heap peek               | `O(1)`       |

**Overall time complexity:**

\\[ \boxed{O(n\log n)} \\]

Why?

Every event is inserted into the heap at most once and removed at most once. Therefore, all heap operations together take `O(n log n)`.

**Space complexity:**

\\[ \boxed{O(n)} \\]

Why?

In the worst case, all events can be simultaneously available, so the heap can contain up to `n` ending days.

# **5. Important edge cases**

| Input                       | Expected output | Explanation                                  |
| --------------------------- | --------------- | -------------------------------------------- |
| `[[1,1]]`                   | 1               | Single event, single available day.          |
| `[[1,2],[1,2]]`             | 2               | Two events can be attended on separate days. |
| `[[1,1],[1,1],[1,1]]`       | 1               | All events have the same single-day window.  |
| `[[1,10],[2,2],[3,3]]`      | 3               | Attend restrictive events first.             |
| `[[1,2],[2,3],[3,4]]`       | 3               | Consecutive overlapping intervals.           |
| `[[5,5],[6,6],[7,7]]`       | 3               | Events begin in the future.                  |
| `[[1,100000]]`              | 1               | Large ending day.                            |
| `[[1,2],[1,2],[1,2],[1,2]]` | 2               | Only two available days.                     |

## **Particularly important: Expired event condition**

Remember this line:

```
while (!minHeap.isEmpty() && minHeap.peek() < day) {
    minHeap.poll();
}
```

Why not use `<=`?

Consider:

```
Event = [1, 3]
Current day = 3
```

The event is still valid on day 3.

Therefore:

```
endDay < day
```

is correct.

Using:

```
endDay <= day
```

would incorrectly discard an event on its final valid day.

# **6. Why does the greedy strategy actually work?**

This is the most important interview discussion.

Suppose today is day `d`.

Available events:

```
A = [1, 5]
B = [2, 3]
C = [2, 7]
```

Our algorithm chooses B because it expires on day 3.

Could choosing A or C instead produce a better answer?

No.

Consider any optimal schedule.

If the optimal schedule attends B on a later day, we can move B to today and move the event scheduled today to B's original day, provided that event is still valid then.

More formally, consider the event with the earliest ending day among all currently available events.

There is an optimal schedule that attends this event today:

1. If the optimal schedule already attends this event today, nothing changes.
2. If the optimal schedule attends another event today and attends our earliest-ending event later, swap their attendance days.
3. The other event has an ending day no earlier than our chosen event's ending day. Therefore, if the chosen event is valid on its later scheduled day, the other event is also valid on that day.
4. The chosen event is valid today because it has already started and has not expired.

Thus, the swap preserves feasibility and the number of attended events.

Therefore, choosing the earliest-ending available event is safe.

This is the **greedy-choice property**.

# **7. Interviewer follow-up questions and answers**

### **Q1. Why do we sort by starting day rather than ending day?**

Because we process the calendar chronologically.

Sorting by start day lets us discover which events become available on each day.

The Min Heap separately handles the ending days.

### **Q2. Why do we use a Min Heap instead of a Max Heap?**

We want the event that expires first.

A Min Heap gives us the smallest ending day in `O(1)`.

A Max Heap would give us the event with the largest ending day, which is the opposite of our greedy requirement.

### **Q3. Why do we store only ending days in the heap?**

Once an event has started, its starting day is no longer needed.

We only care about:

- Whether it has expired.
- When it expires relative to other available events.

Therefore, storing just `endDay` is sufficient.

### **Q4. Why do we increment the day after attending an event?**

Because we can attend only one event per day.

After attending one event, the current day is consumed.

### **Q5. Why do we jump to the next event's starting day when the heap is empty?**

Because there is no event available to attend on the current day.

Processing empty days individually is unnecessary.

For example:

```
events = [[100000, 100000]]
```

We can jump directly to day `100000` rather than processing every preceding day.

### **Q6. Can we solve this using Dynamic Programming?**

Yes, but it is unnecessary.

A DP formulation could track the maximum number of events attended by a particular day, but the state transitions become more complicated.

The greedy approach achieves:

\\[ O(n\log n) \\]

with a much simpler implementation.

### **Q7. What if we want to return the actual events attended, not just the count?**

Store additional information in the heap.

For example:

```
record Event(int start, int end, int id) {}
```

Then maintain a heap ordered by ending day and record the selected event IDs and attendance days.

### **Q8. What is the difference between this problem and interval scheduling?**

Classic interval scheduling usually asks us to select the maximum number of non-overlapping intervals, where attending an interval occupies its entire duration.

Here, attending an event consumes only one day, and we can choose any day inside its interval.

That difference changes the greedy strategy.

# **8. Final interview revision**

Remember this mental model:

**Sort by start day + Min Heap by end day + Process one event per day.**

| Component             | Responsibility                                 |
| --------------------- | ---------------------------------------------- |
| Sorting               | Discover events in chronological order.        |
| Min Heap              | Find the event that expires earliest.          |
| Current day           | Track the day being used.                      |
| Expired-event removal | Discard events that can no longer be attended. |
| Greedy choice         | Attend the event with the earliest deadline.   |

The entire optimal algorithm can be remembered in five steps:

```
1. Sort events by start day.

2. If the heap is empty, jump to the next event's start day.

3. Add all events whose startDay <= currentDay.

4. Remove all events whose endDay < currentDay.

5. Attend the event with the smallest endDay.
   Increment answer and currentDay.
```

**The one sentence to remember forever:**

> When multiple events are available on the same day, attend the one that expires first because it has the least flexibility.

**Final complexity:**

- Time: `O(n log n)`
- Space: `O(n)`

This is the optimal approach for the given constraints of up to `100,000` events.
