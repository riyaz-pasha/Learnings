# **2402. Meeting Rooms III — Hard**

**Pattern: Greedy + Two Priority Queues (Min Heaps)**

This is a classic problem where we combine **sorting, greedy scheduling, and two min-heaps**.

The key challenge is that meetings can be delayed, and when a room becomes available, we must respect two priorities:

1. Choose the available room with the smallest room number.
2. If no room is available, choose the room that becomes free earliest. If multiple rooms become free at the same time, choose the smallest room number.

Let's break it down as we would in a senior-level Java interview.

## **0. Simplify the problem**

Imagine we have `n` meeting rooms numbered:

```
0, 1, 2, ..., n-1
```

We receive meetings:

```
[startTime, endTime]
```

We need to schedule them according to these rules:

- If one or more rooms are free, use the room with the smallest number.
- If all rooms are occupied, delay the meeting.
- A delayed meeting must retain its original duration.
- When a room becomes free, the meeting with the earliest original start time gets priority.
- Finally, return the room that hosted the most meetings. If there's a tie, return the smallest room number.

**Important observation:** Meetings must be processed in increasing order of their original start times.

Since all start times are unique, sorting by start time gives us an unambiguous meeting order.

## **1. Clarifying questions to ask the interviewer**

| Question                                                                             | Why clarify?                                                                                    |
| ------------------------------------------------------------------------------------ | ----------------------------------------------------------------------------------------------- |
| Are meeting start times unique?                                                      | Determines whether we need a secondary sorting condition. The constraints guarantee uniqueness. |
| Does a meeting ending at time `t` free its room for another meeting starting at `t`? | Clarifies interval boundaries. Since intervals are `[start, end)`, the answer is yes.           |
| If multiple rooms become available simultaneously, which room should be selected?    | We must choose the smallest room number.                                                        |
| If multiple rooms have the same maximum meeting count, what should we return?        | We return the smallest room number.                                                             |
| Does a delayed meeting retain its original duration?                                 | Yes. Its new end time must be calculated using its original duration.                           |

## **2. Core intuition — Two Min Heaps**

The most important part of this problem is understanding why we need **two priority queues**.

We have two independent requirements:

1. Find the smallest available room number.
2. Find the room that becomes available earliest.

Trying to handle both requirements using one priority queue makes the implementation unnecessarily complicated.

Instead, maintain two heaps.

### **Heap 1: Available Rooms**

A min-heap containing room numbers that are currently available.

```
availableRooms

       0
      / \
     2   1
```

The smallest room number is always at the root.

Java:

```
PriorityQueue<Integer> availableRooms = new PriorityQueue<>();
```

### **Heap 2: Busy Rooms**

A min-heap containing rooms currently hosting meetings.

Each entry stores:

```
record BusyRoom(long endTime, int room);
```

The heap is ordered by:

1. Earliest meeting end time.
2. Smallest room number when end times are equal.

Java:

```
PriorityQueue<BusyRoom> busyRooms =
    new PriorityQueue<>(
        Comparator.comparingLong(BusyRoom::endTime)
                  .thenComparingInt(BusyRoom::room)
    );
```

### **Overall mental model**

\#chatgpt-mermaid-\_r_gt3\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_gt3\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_gt3\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_gt3\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_gt3\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_gt3\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_gt3\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_gt3\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_gt3\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_gt3\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_gt3\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_gt3\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_gt3\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_gt3\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_gt3\_ p{margin:0;}#chatgpt-mermaid-\_r_gt3\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_gt3\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_gt3\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_gt3\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_gt3\_ .label text,#chatgpt-mermaid-\_r_gt3\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_gt3\_ .node rect,#chatgpt-mermaid-\_r_gt3\_ .node circle,#chatgpt-mermaid-\_r_gt3\_ .node ellipse,#chatgpt-mermaid-\_r_gt3\_ .node polygon,#chatgpt-mermaid-\_r_gt3\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_gt3\_ .rough-node .label text,#chatgpt-mermaid-\_r_gt3\_ .node .label text,#chatgpt-mermaid-\_r_gt3\_ .image-shape .label,#chatgpt-mermaid-\_r_gt3\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_gt3\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_gt3\_ .rough-node .label,#chatgpt-mermaid-\_r_gt3\_ .node .label,#chatgpt-mermaid-\_r_gt3\_ .image-shape .label,#chatgpt-mermaid-\_r_gt3\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_gt3\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_gt3\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_gt3\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_gt3\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_gt3\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_gt3\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_gt3\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_gt3\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_gt3\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_gt3\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_gt3\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_gt3\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_gt3\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_gt3\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_gt3\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_gt3\_ .icon-shape,#chatgpt-mermaid-\_r_gt3\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_gt3\_ .icon-shape p,#chatgpt-mermaid-\_r_gt3\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_gt3\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_gt3\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_gt3\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_gt3\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_gt3\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_gt3\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_gt3\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_gt3\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_gt3\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_gt3\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_gt3\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_gt3\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_gt3\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_gt3\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_gt3\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_gt3\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_gt3\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_gt3\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_gt3\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_gt3\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_gt3\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_gt3\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_gt3\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_gt3\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_gt3\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_gt3\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_gt3\_ .node rect,#chatgpt-mermaid-\_r_gt3\_ .node circle,#chatgpt-mermaid-\_r_gt3\_ .node ellipse,#chatgpt-mermaid-\_r_gt3\_ .node polygon,#chatgpt-mermaid-\_r_gt3\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_gt3\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_gt3\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_gt3\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_gt3\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_gt3\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Sort meetings by start timeProcess next meetingAny busy room ending <=start?Move finished rooms toavailable heapAvailable room exists?Pick smallest room numberPick earliest finishing roomDelay meeting and preservedurationSchedule meetingUpdate meeting countMore meetings?Return room with maximumcountYesNoYesNoYesNo

### **The scheduling algorithm**

For every meeting:

**Step 1: Release completed meetings.**

While the earliest busy room has an end time less than or equal to the current meeting's original start time:

- Remove it from the busy heap.
- Add its room number to the available heap.

Why `<=`?

Because meeting intervals are half-open `[start, end)`. A meeting ending at time `10` does not occupy the room at time `10`.

**Step 2: Check whether a room is available.**

If the available heap is not empty:

- Extract the smallest room number.
- Schedule the meeting at its original start time.

Otherwise:

- Extract the room that becomes free earliest.
- Start the meeting at that room's end time.
- Preserve the original duration.

**Step 3: Calculate the new end time.**

If:

```
Original meeting: [10, 20)
Duration: 10
Room becomes available at: 25
```

Then:

```
Delayed meeting: [25, 35)
```

Notice that the duration remains unchanged.

**Step 4: Update the meeting count.**

Increment the count for the selected room.

**Step 5: Add the room to the busy heap.**

Store its newly calculated end time.

## **3. Dry run — Example 1**

Input:

```
n = 2;

meetings = new int[][] {
    {0, 10},
    {1, 5},
    {2, 7},
    {3, 4}
};
```

Initially:

```
Available rooms: [0, 1]
Busy rooms:      []
Counts:          [0, 0]
```

| Meeting | Scheduling decision                         | Room | New end time |
| ------- | ------------------------------------------- | ---- | ------------ |
| [0,10)  | Room 0 available                            | 0    | 10           |
| [1,5)   | Room 1 available                            | 1    | 5            |
| [2,7)   | Both busy; room 1 finishes first            | 1    | 10           |
| [3,4)   | Both busy; both finish at 10; choose room 0 | 0    | 11           |

Let's examine the delayed meetings.

**Meeting [2,7):**

- Original duration = 5.
- Room 1 becomes available at time 5.
- New meeting interval = `[5,10)`.

**Meeting [3,4):**

- Original duration = 1.
- Both rooms become available at time 10.
- Choose room 0 because it has the smaller number.
- New meeting interval = `[10,11)`.

Final counts:

```
Room 0: 2 meetings
Room 1: 2 meetings
```

Answer:

```
0
```

Because both rooms have the same count, we return the smaller room number.

# **4. All possible solutions**

## **Approach 1: Brute Force — Simulate Every Room**

### **Intuition**

We don't necessarily need priority queues.

We can maintain the next available time of every room.

For each meeting:

1. Iterate over all rooms.
2. Find whether any room is available.
3. If multiple rooms are available, choose the smallest room number.
4. If none are available, choose the room with the smallest next available time.
5. Update its next available time and meeting count.

Since room numbers are traversed in increasing order, ties can be resolved naturally.

### **Java 24 implementation**

```java

class Solution {

    public int mostBooked(int n, int[][] meetings) {

        // Sort meetings by original start time.
        // This is essential because delayed meetings must retain
        // their priority according to their original start times.
        Arrays.sort(meetings, Comparator.comparingInt(a -> a[0]));

        // nextAvailable[i] represents the time when room i becomes free.
        //
        // Initially, all rooms are free at time 0.
        //
        // Use long because delayed meetings can finish considerably
        // later than their original end times.
        long[] nextAvailable = new long[n];

        // meetingsCount[i] stores how many meetings room i hosted.
        int[] meetingsCount = new int[n];

        // Process meetings in increasing order of original start time.
        for (int[] meeting : meetings) {

            long start = meeting[0];
            long end = meeting[1];

            // Original duration must remain unchanged when delayed.
            long duration = end - start;

            int selectedRoom = -1;

            // -------------------------------------------------
            // Step 1: Find the smallest-numbered available room.
            // -------------------------------------------------
            //
            // A room is available if its next available time
            // is <= the current meeting's original start time.
            //
            // Iterate from 0 to n-1 so the first available room
            // is automatically the smallest-numbered room.
            for (int room = 0; room < n; room++) {

                if (nextAvailable[room] <= start) {
                    selectedRoom = room;
                    break;
                }
            }

            // -------------------------------------------------
            // Step 2: If no room is available, find the room
            // that becomes free earliest.
            // -------------------------------------------------
            if (selectedRoom == -1) {

                // Initially assume room 0 becomes free earliest.
                selectedRoom = 0;

                for (int room = 1; room < n; room++) {

                    // Select the room with the earliest available time.
                    //
                    // On equal times, retain the smaller room number.
                    // Since we iterate in ascending order, we only
                    // update when we find a strictly smaller time.
                    if (nextAvailable[room] <
                        nextAvailable[selectedRoom]) {

                        selectedRoom = room;
                    }
                }

                // Delay the meeting until the selected room is free.
                //
                // Preserve the original meeting duration.
                nextAvailable[selectedRoom] += duration;

            } else {

                // Room is available at the original start time.
                nextAvailable[selectedRoom] = end;
            }

            // Count this meeting for the selected room.
            meetingsCount[selectedRoom]++;
        }

        // -------------------------------------------------
        // Step 3: Find the room that hosted the most meetings.
        // -------------------------------------------------
        //
        // Traverse in ascending order.
        // Update only for a strictly larger count.
        // This automatically resolves ties in favor of
        // the smallest room number.
        int answer = 0;

        for (int room = 1; room < n; room++) {

            if (meetingsCount[room] > meetingsCount[answer]) {
                answer = room;
            }
        }

        return answer;
    }
}

/*
COMPLEXITY ANALYSIS:

Let:
    n = number of rooms
    m = number of meetings

1. Sorting:
   O(m log m)

2. Processing meetings:
   For every meeting, we may scan all n rooms twice:
   - Once to find an available room.
   - Once to find the earliest finishing room.

   Worst-case time: O(n) per meeting.

   Total: O(m * n)

3. Finding the answer:
   O(n)

Overall Time Complexity:
   O(m log m + m*n + n)

Auxiliary Space:
   O(n)

The sorting operation may additionally require O(log m)
stack space depending on the sorting implementation.

This approach is straightforward and works within the
constraints because n <= 100.

However, it repeatedly scans all rooms, making it less
efficient and less scalable than the heap-based approach.
*/

```

## **Approach 2: Optimal — Two Min Heaps**

This is the expected interview solution.

### **Why is this optimal?**

Instead of scanning all rooms for every meeting:

- Available room selection takes `O(log n)`.
- Earliest finishing room selection takes `O(log n)`.
- Releasing completed rooms takes `O(log n)` per released room.

Each room can be released only once per meeting scheduling cycle, so the total number of heap insertions and removals is bounded by `O(m log n)`.

### **Java 24 implementation**

```java

class Solution {

    // Modern Java record:
    // Represents a room currently occupied by a meeting.
    //
    // endTime = when the meeting finishes.
    // room    = room number.
    //
    // Records automatically provide constructor, accessors,
    // equals(), hashCode(), and toString().
    private record BusyRoom(long endTime, int room) {}

    public int mostBooked(int n, int[][] meetings) {

        // -----------------------------------------------------
        // Step 1: Sort meetings by original start time.
        // -----------------------------------------------------
        //
        // Meeting priority is based on ORIGINAL start time,
        // not the time at which a delayed meeting eventually runs.
        //
        // All original start times are unique, so no secondary
        // sorting condition is necessary.
        Arrays.sort(meetings, Comparator.comparingInt(a -> a[0]));

        // -----------------------------------------------------
        // Step 2: Create two min-heaps.
        // -----------------------------------------------------

        // Heap 1:
        // Contains room numbers that are currently available.
        //
        // Natural Integer ordering ensures the smallest room
        // number is always extracted first.
        PriorityQueue<Integer> availableRooms = new PriorityQueue<>();

        // Initially, every room is available.
        for (int room = 0; room < n; room++) {
            availableRooms.offer(room);
        }

        // Heap 2:
        // Contains rooms currently hosting meetings.
        //
        // Priority:
        // 1. Earliest ending meeting.
        // 2. Smallest room number when end times are equal.
        PriorityQueue<BusyRoom> busyRooms = new PriorityQueue<>(
            Comparator.comparingLong(BusyRoom::endTime)
                      .thenComparingInt(BusyRoom::room)
        );

        // Number of meetings hosted by each room.
        int[] meetingsCount = new int[n];

        // -----------------------------------------------------
        // Step 3: Process meetings chronologically.
        // -----------------------------------------------------
        for (int[] meeting : meetings) {

            long start = meeting[0];
            long end = meeting[1];

            // Preserve the original duration.
            long duration = end - start;

            // -------------------------------------------------
            // Step 4: Release all rooms whose meetings have ended.
            // -------------------------------------------------
            //
            // Since intervals are [start, end), a room finishing
            // exactly at 'start' is already available.
            //
            // The busy heap gives us the earliest finishing room.
            // Keep releasing rooms until no more rooms are free.
            while (!busyRooms.isEmpty()
                    && busyRooms.peek().endTime() <= start) {

                BusyRoom finished = busyRooms.poll();

                // The room can now be reused.
                availableRooms.offer(finished.room());
            }

            // -------------------------------------------------
            // Step 5: Select a room and calculate the new end time.
            // -------------------------------------------------

            int selectedRoom;
            long newEndTime;

            if (!availableRooms.isEmpty()) {

                // CASE 1:
                // At least one room is available.
                //
                // Greedy rule:
                // Always choose the smallest available room number.
                selectedRoom = availableRooms.poll();

                // Meeting starts at its original start time.
                newEndTime = end;

            } else {

                // CASE 2:
                // All rooms are occupied.
                //
                // Greedy rule:
                // Select the room that becomes available earliest.
                //
                // The comparator also handles ties by selecting
                // the smallest room number.
                BusyRoom earliest = busyRooms.poll();

                selectedRoom = earliest.room();

                // The meeting starts when this room becomes free.
                //
                // IMPORTANT:
                // Add the ORIGINAL duration, not the original end.
                //
                // Example:
                // Original meeting = [10, 20)
                // Duration = 10
                // Room becomes free at 25
                // New meeting = [25, 35)
                newEndTime = earliest.endTime() + duration;
            }

            // -------------------------------------------------
            // Step 6: Update the selected room's meeting count.
            // -------------------------------------------------
            meetingsCount[selectedRoom]++;

            // -------------------------------------------------
            // Step 7: Mark the room as busy again.
            // -------------------------------------------------
            //
            // Whether the meeting started immediately or was delayed,
            // the room is now occupied until newEndTime.
            busyRooms.offer(new BusyRoom(newEndTime, selectedRoom));
        }

        // -----------------------------------------------------
        // Step 8: Find the room with the maximum meeting count.
        // -----------------------------------------------------

        int answer = 0;

        for (int room = 1; room < n; room++) {

            // Strict comparison is intentional.
            //
            // If counts are equal, we retain the smaller room number.
            if (meetingsCount[room] > meetingsCount[answer]) {
                answer = room;
            }
        }

        return answer;
    }
}

/*
COMPLEXITY ANALYSIS:

Let:
    n = number of rooms
    m = number of meetings

1. Sorting meetings:
   O(m log m)

2. Initializing availableRooms:
   n insertions into a min-heap.
   O(n log n)

3. Processing meetings:

   For each meeting:

   a. Releasing completed rooms:
      Each released room requires:
          O(log n) for removal from busyRooms.
          O(log n) for insertion into availableRooms.

      Across the entire algorithm, the number of releases
      is O(m), because each scheduled meeting is eventually
      removed from the busy heap at most once.

   b. Selecting a room:
      O(log n) for poll().

   c. Scheduling the meeting:
      O(log n) for offer().

   Total processing:
      O(m log n)

4. Finding the room with the maximum count:
   O(n)

OVERALL TIME COMPLEXITY:

   O(m log m + n log n + m log n + n)

   Simplified:
   O(m log m + (m+n) log n)

AUXILIARY SPACE COMPLEXITY:

   O(n) for the two priority queues.
   O(n) for the meeting count array.

   Total auxiliary space:
   O(n)

   The sorting operation may additionally use O(log m)
   stack space.

WHY LONG IS IMPORTANT:

   Original meeting end times are at most 5 * 10^5.

   However, delayed meetings can be scheduled much later
   than their original end times.

   Therefore, use long for:
       - Meeting duration calculations.
       - Busy-room end times.
       - Delayed meeting end times.

   Using int for accumulated meeting end times is unsafe
   as a general implementation practice.
*/

```

## **5. Edge cases to watch out for**

| Edge case                                | Expected behavior                                     |
| ---------------------------------------- | ----------------------------------------------------- |
| Only one room                            | Every meeting uses room 0.                            |
| All rooms initially available            | Choose the smallest room number.                      |
| All rooms busy                           | Delay until the earliest finishing room becomes free. |
| Multiple rooms finish simultaneously     | Choose the smallest room number.                      |
| Meeting starts exactly when another ends | Reuse the room immediately.                           |
| Multiple meetings are delayed            | Preserve their original start-time priority.          |
| Equal meeting counts                     | Return the smallest room number.                      |
| Large accumulated end times              | Use `long`.                                           |

### **Particularly important edge case**

Consider:

```
n = 2;

meetings = new int[][] {
    {0, 10},
    {1, 10},
    {2, 5}
};
```

At time 2:

```
Room 0 finishes at 10.
Room 1 finishes at 10.
```

Both rooms become free simultaneously.

The third meeting must use room 0.

This is why our busy-room comparator is:

```
Comparator.comparingLong(BusyRoom::endTime)
          .thenComparingInt(BusyRoom::room)
```

Without the secondary comparison, we would not explicitly guarantee the required tie-breaking behavior.

# **6. Interviewer follow-up questions and answers**

### **Q1. Why do we need two priority queues?**

Because we have two different selection criteria.

| Situation                 | Required priority                            | Data structure           |
| ------------------------- | -------------------------------------------- | ------------------------ |
| At least one room is free | Smallest room number                         | Min-heap of room numbers |
| All rooms are occupied    | Earliest end time, then smallest room number | Min-heap of BusyRoom     |

Using two heaps allows us to maintain both priorities efficiently.

### **Q2. Why do we sort meetings by original start time?**

The problem explicitly states that meetings with earlier original start times receive priority when rooms become available.

Consider:

```
Meeting A: [2, 10)
Meeting B: [3, 5)
```

Even though meeting B is shorter, meeting A must be scheduled first.

We must never reorder meetings according to duration or delayed start time.

### **Q3. Why do we use&#x20;**`<=`**&#x20;instead of&#x20;**`<`**?**

Because intervals are half-open.

```
Meeting A: [0, 10)
Meeting B: [10, 15)
```

Meeting A finishes at time 10.

Meeting B can immediately start at time 10.

Therefore:

```
busyRooms.peek().endTime() <= start
```

is correct.

### **Q4. Why do we add duration to the previous end time?**

Suppose:

```
Original meeting: [5, 12)
Duration: 7

Room becomes available: 20
```

The delayed meeting must be:

```
[20, 27)
```

Therefore:

```
newEndTime = earliest.endTime() + duration;
```

Using the original end time would incorrectly produce the wrong duration.

### **Q5. Can we use a TreeSet instead of PriorityQueue?**

Yes.

A `TreeSet` can maintain sorted room information and support:

- Finding the smallest available room.
- Finding the earliest finishing room.

However, two priority queues are simpler and more natural for this problem.

Also, if using a `TreeSet`, we must ensure the comparator distinguishes entries correctly.

### **Q6. Can we solve this without sorting?**

Yes, but it would require repeatedly finding the next meeting with the smallest original start time.

That would introduce additional searching overhead.

Sorting once is much more efficient:

```
O(m log m)
```

### **Q7. Why is the delayed meeting's original start time not updated?**

Because meeting priority is determined by the original start time.

The actual execution time changes, but its scheduling priority does not.

### **Q8. Why is the busy heap's ordering important?**

Suppose:

```
Room 1 -> ends at 15
Room 0 -> ends at 15
Room 2 -> ends at 20
```

The next delayed meeting must use room 0.

A comparator that considers only end time does not explicitly enforce this requirement.

Hence, we compare both fields.

### **Q9. What happens if we remove all completed rooms before scheduling?**

That is exactly what we should do.

Suppose:

```
Room 0 ends at 10.
Room 1 ends at 15.
Current meeting starts at 12.
```

Room 0 must be released before choosing a room.

The `while` loop ensures that all rooms that have become available are moved into the available heap.

### **Q10. Why is the time complexity not O(m log n) alone?**

Because we must also sort the meetings.

The complete complexity is:

\\[ O(m\log m + (m+n)\log n) \\]

This includes:

- Sorting meetings.
- Initializing the heaps.
- Processing all meetings.
- Finding the final answer.

# **7. Final interview takeaway**

Remember this problem as:

**Two heaps + Greedy scheduling + Chronological processing.**

| Concept               | Responsibility                                   |
| --------------------- | ------------------------------------------------ |
| Sorting               | Process original meetings in chronological order |
| Available min-heap    | Find the smallest available room                 |
| Busy min-heap         | Find the earliest finishing room                 |
| Greedy                | Always make the locally required room selection  |
| Duration preservation | Correctly schedule delayed meetings              |
| Frequency array       | Count meetings hosted by each room               |

**The optimal solution to present in an interview is Approach 2.**

The most important insight is:

> Whenever a problem requires choosing between the smallest available resource and the resource that becomes available earliest, consider maintaining two separate priority queues, each representing one ordering criterion.

This pattern also appears in CPU scheduling, server allocation, task scheduling, and resource management problems.

