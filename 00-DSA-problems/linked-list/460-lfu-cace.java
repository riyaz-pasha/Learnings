import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;

class LFUCache {

    /* ---------------- Node ---------------- */
    private static class Node {
        int key, value, freq;
        Node prev, next;

        Node(int key, int value) {
            this.key = key;
            this.value = value;
            this.freq = 1;
        }
    }

    /* -------- Doubly Linked List -------- */
    private static class DoublyLinkedList {
        Node head, tail;
        int size;

        DoublyLinkedList() {
            head = new Node(0, 0); // dummy
            tail = new Node(0, 0); // dummy
            head.next = tail;
            tail.prev = head;
            size = 0;
        }

        void addToHead(Node node) {
            node.next = head.next;
            node.prev = head;
            head.next.prev = node;
            head.next = node;
            size++;
        }

        void remove(Node node) {
            node.prev.next = node.next;
            node.next.prev = node.prev;
            size--;
        }

        Node removeTail() {
            if (size == 0) return null;
            Node node = tail.prev;
            remove(node);
            return node;
        }
    }

    /* ---------------- LFU Cache ---------------- */
    private final int capacity;
    private int minFreq;

    private final Map<Integer, Node> nodeMap;          // key -> node
    private final Map<Integer, DoublyLinkedList> freqMap; // freq -> DLL

    public LFUCache(int capacity) {
        this.capacity = capacity;
        this.minFreq = 0;
        this.nodeMap = new HashMap<>();
        this.freqMap = new HashMap<>();
    }

    /* ---------------- GET ---------------- */
    public int get(int key) {
        if (!nodeMap.containsKey(key)) {
            return -1;
        }
        Node node = nodeMap.get(key);
        updateFrequency(node);
        return node.value;
    }

    /* ---------------- PUT ---------------- */
    public void put(int key, int value) {
        if (capacity == 0) return;

        if (nodeMap.containsKey(key)) {
            Node node = nodeMap.get(key);
            node.value = value;
            updateFrequency(node);
            return;
        }

        if (nodeMap.size() == capacity) {
            DoublyLinkedList minFreqList = freqMap.get(minFreq);
            Node toRemove = minFreqList.removeTail();
            nodeMap.remove(toRemove.key);
        }

        Node newNode = new Node(key, value);
        nodeMap.put(key, newNode);

        freqMap
            .computeIfAbsent(1, f -> new DoublyLinkedList())
            .addToHead(newNode);

        minFreq = 1;
    }

    /* -------- Frequency Update -------- */
    private void updateFrequency(Node node) {
        int freq = node.freq;
        DoublyLinkedList oldList = freqMap.get(freq);
        oldList.remove(node);

        if (freq == minFreq && oldList.size == 0) {
            minFreq++;
        }

        node.freq++;

        freqMap
            .computeIfAbsent(node.freq, f -> new DoublyLinkedList())
            .addToHead(node);
    }

    /* ---------------- MAIN (Test) ---------------- */
    public static void main(String[] args) {
        LFUCache cache = new LFUCache(2);

        cache.put(1, 1);
        cache.put(2, 2);
        System.out.println(cache.get(1)); // 1

        cache.put(3, 3); // evicts key 2
        System.out.println(cache.get(2)); // -1
        System.out.println(cache.get(3)); // 3

        cache.put(4, 4); // evicts key 1
        System.out.println(cache.get(1)); // -1
        System.out.println(cache.get(3)); // 3
        System.out.println(cache.get(4)); // 4
    }
}


/**
 * Simple LFU Cache - evicts least frequently used items
 */
class LFUCache2<K, V> {
    
    class Node {
        K key;
        V value;
        int freq = 1;
    }
    
    private final int capacity;
    private int minFreq = 0;
    private final Map<K, Node> cache = new HashMap<>();
    private final Map<Integer, LinkedHashSet<K>> freqMap = new HashMap<>();
    
    public LFUCache2(int capacity) {
        this.capacity = capacity;
    }
    
    public V get(K key) {
        Node node = cache.get(key);
        if (node == null) return null;
        
        updateFreq(node);
        return node.value;
    }
    
    public void put(K key, V value) {
        if (capacity == 0) return;
        
        Node node = cache.get(key);
        
        if (node != null) {
            node.value = value;
            updateFreq(node);
        } else {
            if (cache.size() >= capacity) {
                evict();
            }
            
            Node newNode = new Node();
            newNode.key = key;
            newNode.value = value;
            cache.put(key, newNode);
            freqMap.computeIfAbsent(1, k -> new LinkedHashSet<>()).add(key);
            minFreq = 1;
        }
    }
    
    private void updateFreq(Node node) {
        int oldFreq = node.freq;
        freqMap.get(oldFreq).remove(node.key);
        
        if (freqMap.get(oldFreq).isEmpty()) {
            freqMap.remove(oldFreq);
            if (minFreq == oldFreq) minFreq++;
        }
        
        node.freq++;
        freqMap.computeIfAbsent(node.freq, k -> new LinkedHashSet<>()).add(node.key);
    }
    
    private void evict() {
        K evictKey = freqMap.get(minFreq).iterator().next();
        freqMap.get(minFreq).remove(evictKey);
        cache.remove(evictKey);
    }
    
    public static void main(String[] args) {
        LFUCache2<Integer, String> cache = new LFUCache2<>(2);
        
        cache.put(1, "A");
        cache.put(2, "B");
        System.out.println(cache.get(1));  // A, freq=2
        
        cache.put(3, "C");  // evicts key 2 (freq=1)
        System.out.println(cache.get(2));  // null
        System.out.println(cache.get(3));  // C
        
        cache.put(4, "D");  // evicts key 3 (freq=2, but older)
        System.out.println(cache.get(1));  // A
        System.out.println(cache.get(3));  // null
        System.out.println(cache.get(4));  // D
    }
}












































import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;

/*
 * =================================================================================================
 * LFU CACHE (LEAST FREQUENTLY USED) — COMPLETE STUDY NOTE & MULTI-APPROACH JAVA IMPLEMENTATION
 * =================================================================================================
 *
 * -------------------------------------------------------------------------------------------------
 * 0. PROBLEM STATEMENT (LeetCode 460)
 * -------------------------------------------------------------------------------------------------
 * Design and implement a data structure for a Least Frequently Used (LFU) cache.
 *
 * Implement the LFUCache class:
 *   - LFUCache(int capacity) : Initializes the object with the capacity of the data structure.
 *   - int get(int key)       : Gets the value of the key if it exists in the cache; otherwise -1.
 *   - void put(int key, int value) : Updates the value of the key if present, or inserts the key
 *                              if not already present. When the cache reaches its capacity, it
 *                              should invalidate and remove the LFU key before inserting a new
 *                              item. If there is a tie (two or more keys with the same frequency),
 *                              the Least Recently Used (LRU) key among them is invalidated.
 *
 * Constraint: Both `get` and `put` MUST run in O(1) average time complexity.
 *
 * -------------------------------------------------------------------------------------------------
 * 1. CLARIFYING QUESTIONS (Ask before coding in an interview)
 * -------------------------------------------------------------------------------------------------
 * 1. Can `capacity` be 0?
 *    -> Why it matters: If capacity == 0, `put` must immediately return without inserting or trying
 *       to evict from an empty min-frequency bucket (which would otherwise throw NullPointerException).
 * 2. Does `put(existingKey, newValue)` count as a use that increments the key's frequency?
 *    -> Why it matters: Yes in standard LFU; forgetting `updateFrequency` on an overwrite leaves
 *       the key stale at its old frequency and breaks LRU tie-breaking.
 * 3. What is the initial frequency of a newly inserted key, and does `minFreq` always reset to 1?
 *    -> Why it matters: Even if existing keys all have frequency >= 5, a brand-new key starts at
 *       freq = 1, so `minFreq` MUST immediately become 1 on every new insertion.
 * 4. What are the bounds on `capacity`, `key`, `value`, and total operations?
 *    -> Why it matters: Up to 2 * 10^5 operations with capacity up to 10^4 means O(N) or O(log N)
 *       per operation can pass borderline tests or TLE, whereas O(1) guarantees optimal throughput.
 * 5. Is thread safety required?
 *    -> Why it matters: Single-threaded requires no locks; concurrent access would require sharding
 *       or ReentrantReadWriteLock around the coupled maps and `minFreq` state.
 * 6. Should `get` on a missing key affect any internal state or statistics?
 *    -> Why it matters: No, cache misses return -1 with zero side effects.
 *
 * -------------------------------------------------------------------------------------------------
 * 2. THE REASONING JOURNEY (From Brute Force to Optimal O(1))
 * -------------------------------------------------------------------------------------------------
 * Binding Constraint:
 * Every `get` and `put` must locate a key, increment its usage count, reorder it among keys with
 * the same count, and—on overflow—find and evict the minimum-frequency, oldest-timestamp key in O(1).
 *
 * --- Approach A: Brute Force (HashMap + Linear Scan on Eviction) ---
 *   - Idea: Store `key -> Entry(value, freq, lastUsedTimestamp)` in a single HashMap.
 *   - Why it works: `get` and non-evicting `put` simply look up the key and update `freq` and
 *     `timestamp` in O(1). On eviction, scan all entries to find the smallest `(freq, timestamp)`.
 *   - Why it's too slow: Eviction scans all C entries in O(C) time. Over N operations where capacity
 *     is full, total time degrades to O(N * C).
 *   - Repeated work: Re-scanning all cached keys on every single eviction to rediscover which key
 *     has the minimum frequency and oldest timestamp.
 *   - Time Complexity : O(1) for `get`, O(C) worst-case for `put` — because eviction iterates over
 *                       all C entries in the map.
 *   - Space Complexity: O(C) — because one Entry object is stored per cached key up to capacity C.
 *
 * --- Approach B: HashMap + TreeSet / Min-Heap (Ordered by (freq, timestamp)) ---
 *   - Idea: Maintain a balanced BST (`TreeSet`) sorted by `(freq, timestamp)` alongside `HashMap`.
 *   - Why it works: The minimum element `treeSet.first()` is always the exact LFU+LRU victim.
 *     Before modifying a node's `freq`, remove it from `TreeSet`, mutate it, and re-insert it.
 *   - Why it's suboptimal: Every `get` and `put` performs tree rotations/rebalancing in O(log C).
 *   - What property removes the bottleneck: Frequencies are positive integers that ONLY EVER change
 *     by `+1` (on access/update) or start at `1` (on new insert). We do NOT need general arbitrary-key
 *     sorting (`O(log C)`): we can index frequency buckets directly via a HashMap (`freq -> bucket`)
 *     and track `minFreq` as a single integer!
 *   - Time Complexity : O(log C) for both `get` and `put` — because `TreeSet.remove` and `add`
 *                       traverse tree height log2(C) on every cache hit and insertion.
 *   - Space Complexity: O(C) — because each of the C keys exists once in the HashMap and TreeSet.
 *
 * --- Approach C: Two HashMaps + Doubly Linked List / LinkedHashSet (Optimal O(1)) ---
 *   - Idea:
 *       1. `nodeMap`: `key -> Node` for O(1) direct lookup by key.
 *       2. `freqMap`: `freq -> DoublyLinkedList` (ordered from Most Recently Used at head to
 *          Least Recently Used at tail) for O(1) bucket lookup and O(1) middle-node removal.
 *       3. `minFreq`: tracks the lowest active frequency in O(1) without scanning `freqMap`.
 *   - Why it works:
 *       - When a node at `freq` is accessed, we detach it from `freqMap.get(freq)` in O(1) (since
 *         we already hold the direct `Node` reference!) and attach it to `freqMap.get(freq + 1)`.
 *       - If `freq == minFreq` and the old bucket becomes empty, `minFreq` must become `minFreq + 1`
 *         because that exact node just moved into `minFreq + 1`.
 *       - On eviction, `freqMap.get(minFreq).removeTail()` evicts the LFU + LRU victim in O(1).
 *   - Time Complexity : O(1) for both `get` and `put` — because HashMap lookup/insert and doubly
 *                       linked list pointer rewiring each execute a constant number of operations.
 *   - Space Complexity: O(C) — because `nodeMap` holds at most C nodes and `freqMap` holds at most
 *                       C total node references across all non-empty frequency buckets.
 *
 * --- Why NOT ArrayDeque? (Important Interview Question!) ---
 *   - Can we replace `DoublyLinkedList` with `ArrayDeque<Integer>`?
 *   - Asymptotically NO: `ArrayDeque` is backed by a circular array. While adding/removing at the
 *     two ends (`addFirst` / `removeLast`) is amortized O(1), `updateFrequency` must remove a key
 *     from the ARBITRARY MIDDLE of its current frequency bucket when that key is accessed!
 *   - In `ArrayDeque`, `deque.remove(key)` performs a linear search O(K) to find `key` and shifts
 *     up to K/2 elements in the backing array, degrading `get` and `put` to O(C) worst-case.
 *   - If you want standard-library simplicity without writing a custom `DoublyLinkedList`, use
 *     `LinkedHashSet<Integer>` (which is a HashMap + Doubly Linked List under the hood -> true O(1)).
 *
 * --- Which approach to write in a 45-minute interview? ---
 *   - Write the Custom Doubly Linked List (`LFUCacheCustomDLL`) if the interviewer tests pointer
 *     manipulation and zero-allocation-overhead mechanics (it is faster in practice than
 *     `LinkedHashSet` because it avoids boxing `Integer` keys into internal `HashMap.Node`s).
 *   - Write the `LinkedHashSet` version (`LFUCacheLinkedHashSet`) if you want ultra-clean,
 *     bug-free code in ~35 lines with zero pointer edge cases. Mention both to show mastery!
 *
 * -------------------------------------------------------------------------------------------------
 * 3. EDGE CASES
 * -------------------------------------------------------------------------------------------------
 * - `capacity == 0`: `put(1, 1)` must do nothing; `get(1)` returns `-1`.
 * - `capacity == 1`: Every new key evicts the sole existing key; `minFreq` drops from e.g. 10 -> 1.
 * - Updating an existing key via `put(k, newVal)`: Must NOT trigger eviction even when `size == capacity`,
 *   and MUST increment `k`'s frequency just like `get(k)`.
 * - Tie-breaking on eviction: Keys {1, 2} both have `freq == 2`; key 1 was touched earlier than key 2
 *   -> key 1 is evicted, key 2 stays.
 * - Promoting the sole node in `minFreq`: If `minFreq == 1` has only key 1, and `get(1)` is called,
 *   bucket `1` becomes empty -> `minFreq` advances to `2`.
 * - Promoting a node when `minFreq` still has other nodes: If bucket `1` has {1, 2}, and `get(1)` is
 *   called, key 1 moves to bucket `2`, while `minFreq` stays `1` because key 2 is still in bucket `1`.
 *
 * -------------------------------------------------------------------------------------------------
 * 4. KEY INSIGHT, VISUAL DRY RUN, PITFALLS & PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------------------
 * Key Insight (Question to ask yourself):
 *   "Why don't we need a min-heap or sorted map to track `minFreq` when a key is evicted?"
 *   -> Because `minFreq` only ever moves in TWO ways:
 *      1. Resets to `1` whenever a brand-new key is inserted.
 *      2. Increments by `+1` (`minFreq++`) ONLY when the last key in the `minFreq` bucket gets
 *         promoted to `minFreq + 1`.
 *      A key's frequency never decreases and never jumps by more than 1, so `minFreq` can never
 *      skip across an arbitrary gap!
 *
 * ASCII Architecture Diagram (capacity = 3):
 *
 *   nodeMap (key -> Node)              freqMap (freq -> DoublyLinkedList [MRU ... LRU])
 *   +---+                              +---+
 *   | 1 | ------> [k=1,v=10,f=2] <---> | 2 | : head <-> [k=1] <-> tail
 *   | 2 | ------> [k=2,v=20,f=1] <---+ +---+
 *   | 3 | ------> [k=3,v=30,f=1] <---+ | 1 | : head <-> [k=3] <-> [k=2] <-> tail
 *   +---+                              +---+                  ^
 *                                        ^                    |
 *                                     minFreq = 1      eviction victim (tail.prev)
 *
 * Dry Run (capacity = 2):
 *   1. put(1, 1) -> nodeMap={1}, freqMap={1:[1]}, minFreq=1
 *   2. put(2, 2) -> nodeMap={1,2}, freqMap={1:[2 <-> 1]}, minFreq=1  (2 is MRU, 1 is LRU)
 *   3. get(1)    -> returns 1; 1 moves from freq 1 to freq 2; bucket 1 still has [2] so minFreq=1.
 *                   State: freqMap={1:[2], 2:[1]}, minFreq=1
 *   4. put(3, 3) -> full! Evicts tail of freqMap[minFreq=1] -> removes key 2.
 *                   Inserts key 3 at freq 1 -> minFreq=1.
 *                   State: nodeMap={1,3}, freqMap={1:[3], 2:[1]}, minFreq=1
 *   5. get(2)    -> key 2 not in nodeMap -> returns -1.
 *   6. get(3)    -> returns 3; 3 moves from freq 1 to freq 2; bucket 1 is now EMPTY & freq==minFreq,
 *                   so minFreq becomes 2!
 *                   State: freqMap={1:[], 2:[3 <-> 1]}, minFreq=2  (3 is MRU, 1 is LRU)
 *   7. put(4, 4) -> full! Evicts tail of freqMap[minFreq=2] -> removes key 1 (LRU among freq=2).
 *                   Inserts key 4 at freq 1 -> resets minFreq=1!
 *                   State: nodeMap={3,4}, freqMap={1:[4], 2:[3]}, minFreq=1
 *
 * Pitfalls:
 *   1. Forgetting `minFreq = 1` on new insertion: If `minFreq` was 3 before inserting a new key,
 *      leaving `minFreq = 3` causes future evictions to ignore the new freq-1 key.
 *   2. Removing an empty bucket before checking `freq == minFreq`: Check `oldList.isEmpty()`
 *      right after detaching the node, and optionally remove empty lists from `freqMap` to prevent
 *      unbounded empty-bucket memory growth over millions of operations.
 *   3. Using `ArrayDeque` thinking `remove(object)` is O(1): It is O(N) array shift!
 *
 * Pattern Recognition:
 *   - "O(1) key lookup + O(1) arbitrary-position removal + O(1) ordered eviction"
 *     -> Always pair a `HashMap<Key, Node>` with a Doubly Linked List (or `LinkedHashSet`).
 *   - Transfers directly to: LRU Cache (LC 146), All O`one Data Structure (LC 432),
 *     Design Browser History / Playlist with O(1) delete.
 *
 * Interview Script:
 *   "To achieve strict O(1) for both `get` and `put`, I'll combine two hash maps with doubly
 *    linked lists. `nodeMap` maps each key directly to its node in O(1), and `freqMap` maps
 *    each frequency count to a doubly linked list ordered from most-recently-used at the head
 *    to least-recently-used at the tail. Because we hold the direct node reference from `nodeMap`,
 *    promoting a node on access detaches it from its old frequency list and prepends it to `freq + 1`
 *    in O(1). Tracking `minFreq` as a single integer lets us evict the tail of `freqMap[minFreq]`
 *    in O(1) without scanning. That gives us O(1) time for both operations and O(capacity) space."
 *
 * -------------------------------------------------------------------------------------------------
 * 5. FOLLOW-UPS
 * -------------------------------------------------------------------------------------------------
 * Q1: What if `put` is called millions of times and frequencies climb very high — do empty buckets
 *     in `freqMap` leak memory?
 * A1: Yes, if left inside `freqMap` forever! Calling `freqMap.remove(freq)` whenever `oldList`
 *     becomes empty keeps `freqMap`'s bucket count strictly bounded by `O(capacity)`.
 *
 * Q2: How would you add TTL (Time-To-Live expiration) to each cache entry?
 * A2: Store an `expireAt` timestamp on each `Node` and maintain a third structure (a min-heap by
 *     `expireAt`, or a timing wheel if TTLs are fixed). Before evicting LFU on `put`, purge any
 *     expired entries first; on `get`, treat an expired node as a miss, remove it, and return -1.
 *
 * Q3: How would you make this thread-safe for high-concurrency production traffic?
 * A3: Either partition the cache into K independent shards (striped by `hash(key) % K`), each
 *     protected by its own `ReentrantLock`, or—in real systems like Caffeine—buffer reads in a
 *     lock-free ring buffer and apply frequency updates asynchronously on batched drain cycles.
 * =================================================================================================
 */
public class LFUCacheStudyNote {

    // =============================================================================================
    // IMPLEMENTATION 1 (CLEANEST & FASTEST O(1)): Custom Intrusive Doubly Linked List
    // =============================================================================================
    // Why this is cleaner than the original:
    //   1. Removes unused `LinkedHashSet` import and clarifies dummy sentinel nodes.
    //   2. Cleans up empty frequency buckets (`freqMap.remove(oldFreq)`) so memory stays strictly O(C).
    //   3. Expressive helper methods (`isEmpty()`, `evictLru()`, `promote(node)`).
    static class LFUCache {

        // Represents a single cached entry. Storing `prev` and `next` directly inside `Node`
        // (an "intrusive" linked list) lets us unlink any node in O(1) without searching a list.
        private static final class Node {
            final int key;   // Stored so we can delete `toRemove.key` from `nodeMap` upon eviction
            int value;       // Mutable because `put(existingKey, newValue)` updates the value
            int freq;        // Access count; every newly created node starts at frequency 1
            Node prev;       // Pointer toward the Most Recently Used (head) end of its freq bucket
            Node next;       // Pointer toward the Least Recently Used (tail) end of its freq bucket

            Node(int key, int value) {
                this.key = key;
                this.value = value;
                this.freq = 1; // Every insertion counts as 1 initial use
            }
        }

        // Doubly linked list representing all keys sharing the exact same frequency.
        // Ordering invariant: [dummy head] <-> [MRU] <-> ... <-> [LRU] <-> [dummy tail]
        private static final class DoublyLinkedList {
            private final Node head; // Dummy sentinel at front: eliminates null checks on insert
            private final Node tail; // Dummy sentinel at back: eliminates null checks on remove
            private int size;        // Number of real nodes in this frequency bucket

            DoublyLinkedList() {
                this.head = new Node(0, 0); // Sentinel values are never read
                this.tail = new Node(0, 0);
                this.head.next = this.tail; // Initially empty list: head <--> tail
                this.tail.prev = this.head;
                this.size = 0;
            }

            boolean isEmpty() {
                return size == 0;
            }

            // Inserts `node` right after dummy `head` (marks it Most Recently Used in this bucket).
            // Time: O(1) — updates 4 pointers.
            void addFirst(Node node) {
                node.next = head.next; // 1. Point new node forward to current first real node
                node.prev = head;      // 2. Point new node backward to dummy head
                head.next.prev = node; // 3. Point old first node backward to new node
                head.next = node;      // 4. Point dummy head forward to new node
                size++;
            }

            // Unlinks `node` from its current position in O(1).
            // Safe for ANY node in the list because dummy `head` and `tail` guarantee non-null neighbors.
            void remove(Node node) {
                node.prev.next = node.next; // Bypass `node` going forward
                node.next.prev = node.prev; // Bypass `node` going backward
                node.prev = null;           // Help GC and prevent accidental dangling pointer bugs
                node.next = null;
                size--;
            }

            // Removes and returns the Least Recently Used node in this bucket (right before dummy `tail`).
            // Time: O(1).
            Node removeLast() {
                if (isEmpty()) return null;
                Node lruNode = tail.prev; // `tail.prev` is always the oldest node in this frequency bucket
                remove(lruNode);
                return lruNode;
            }
        }

        private final int capacity; // Maximum number of key-value pairs allowed in the cache
        private int minFreq;        // Tracks the smallest frequency currently present in `freqMap`

        // Example state when capacity=3:
        // nodeMap: { 1 -> Node(1, 10, freq=2), 2 -> Node(2, 20, freq=1) }
        private final Map<Integer, Node> nodeMap;

        // Example state:
        // freqMap: { 1 -> [head <-> Node(2) <-> tail], 2 -> [head <-> Node(1) <-> tail] }
        private final Map<Integer, DoublyLinkedList> freqMap;

        public LFUCache(int capacity) {
            this.capacity = capacity;
            this.minFreq = 0; // No keys exist yet
            this.nodeMap = new HashMap<>();
            this.freqMap = new HashMap<>();
        }

        // Time: O(1) | Space: O(1) auxiliary
        public int get(int key) {
            Node node = nodeMap.get(key); // O(1) lookup; avoids double lookup (`containsKey` + `get`)
            if (node == null) {
                return -1; // Cache miss
            }
            promote(node);     // Cache hit: increment frequency and move to MRU of next bucket
            return node.value;
        }

        // Time: O(1) | Space: O(1) auxiliary (at most 1 new Node allocated, bounded by `capacity`)
        public void put(int key, int value) {
            if (capacity == 0) {
                return; // Edge case: zero-capacity cache cannot store anything
            }

            // Case 1: Key already exists -> update value in-place and promote frequency (no eviction!)
            Node existing = nodeMap.get(key);
            if (existing != null) {
                existing.value = value;
                promote(existing);
                return;
            }

            // Case 2: Cache is at full capacity -> evict the LFU (and LRU on ties) entry first
            if (nodeMap.size() == capacity) {
                DoublyLinkedList minBucket = freqMap.get(minFreq); // O(1) access to lowest-freq bucket
                Node victim = minBucket.removeLast();              // O(1) evict LRU node from that bucket
                nodeMap.remove(victim.key);                        // O(1) remove from key lookup map
                if (minBucket.isEmpty()) {
                    freqMap.remove(minFreq); // Clean up empty bucket to prevent memory leak
                }
            }

            // Case 3: Insert the brand-new key into frequency bucket 1
            Node freshNode = new Node(key, value);
            nodeMap.put(key, freshNode);
            freqMap.computeIfAbsent(1, k -> new DoublyLinkedList()).addFirst(freshNode);
            minFreq = 1; // Any newly inserted key always has frequency 1, which is the global minimum
        }

        // Moves `node` from its current frequency bucket `f` to the front of bucket `f + 1`.
        // Time: O(1)
        private void promote(Node node) {
            int oldFreq = node.freq;
            DoublyLinkedList oldBucket = freqMap.get(oldFreq);

            oldBucket.remove(node); // O(1) detach from old bucket

            if (oldBucket.isEmpty()) {
                freqMap.remove(oldFreq); // Remove empty bucket so `freqMap` never accumulates dead lists
                if (oldFreq == minFreq) {
                    // Why `minFreq++` is guaranteed valid:
                    // `node` was the ONLY entry at `minFreq`, and its frequency just became `minFreq + 1`.
                    // No entry with frequency <= `minFreq` can exist anymore.
                    minFreq++;
                }
            }

            node.freq++; // Increment node's usage counter
            freqMap.computeIfAbsent(node.freq, k -> new DoublyLinkedList()).addFirst(node);
        }
    }

    // =============================================================================================
    // IMPLEMENTATION 2 (ULTRA-CONCISE STANDARD LIBRARY O(1)): HashMap + LinkedHashSet
    // =============================================================================================
    // Uses Java's `LinkedHashSet<Integer>` instead of a custom `DoublyLinkedList`.
    // Internally, `LinkedHashSet` maintains a HashMap + Doubly Linked List of insertion order:
    //   - `add(key)` appends to the tail (Most Recently Used).
    //   - `remove(key)` unlinks from the middle in O(1).
    //   - `iterator().next()` fetches the head (Least Recently Used) in O(1).
    static class LFUCacheLinkedHashSet {
        private final int capacity;
        private int minFreq;
        private final Map<Integer, Integer> keyToVal = new HashMap<>();
        private final Map<Integer, Integer> keyToFreq = new HashMap<>();
        private final Map<Integer, LinkedHashSet<Integer>> freqToKeys = new HashMap<>();

        public LFUCacheLinkedHashSet(int capacity) {
            this.capacity = capacity;
        }

        // Time: O(1)
        public int get(int key) {
            Integer val = keyToVal.get(key);
            if (val == null) return -1;
            promote(key);
            return val;
        }

        // Time: O(1)
        public void put(int key, int value) {
            if (capacity == 0) return;

            if (keyToVal.containsKey(key)) {
                keyToVal.put(key, value);
                promote(key);
                return;
            }

            if (keyToVal.size() == capacity) {
                LinkedHashSet<Integer> minBucket = freqToKeys.get(minFreq);
                int victimKey = minBucket.iterator().next(); // First element = oldest (LRU) in bucket
                minBucket.remove(victimKey);                 // O(1) unlink
                if (minBucket.isEmpty()) {
                    freqToKeys.remove(minFreq);
                }
                keyToVal.remove(victimKey);
                keyToFreq.remove(victimKey);
            }

            keyToVal.put(key, value);
            keyToFreq.put(key, 1);
            freqToKeys.computeIfAbsent(1, k -> new LinkedHashSet<>()).add(key);
            minFreq = 1;
        }

        // Time: O(1)
        private void promote(int key) {
            int freq = keyToFreq.get(key);
            LinkedHashSet<Integer> oldBucket = freqToKeys.get(freq);
            oldBucket.remove(key); // O(1) removal from middle of LinkedHashSet

            if (oldBucket.isEmpty()) {
                freqToKeys.remove(freq);
                if (freq == minFreq) minFreq++;
            }

            int nextFreq = freq + 1;
            keyToFreq.put(key, nextFreq);
            freqToKeys.computeIfAbsent(nextFreq, k -> new LinkedHashSet<>()).add(key);
        }
    }

    // =============================================================================================
    // IMPLEMENTATION 3 (ARRAYDEQUE VERSION — EDUCATIONAL COMPARISON: O(C) WORST-CASE!)
    // =============================================================================================
    // Why this is included:
    //   You asked whether LFU can be solved with `ArrayDeque`. Functionally YES — `ArrayDeque`
    //   supports `addLast` (MRU), `pollFirst` (evict LRU), and `remove(Object)` (remove accessed key).
    //   HOWEVER, `ArrayDeque.remove(Object)` scans the backing circular array linearly and shifts
    //   subsequent elements, making `get` and `put` O(C) instead of O(1)!
    //   Use Implementation 1 or 2 in interviews; keep this as a proof of the data-structure trade-off.
    static class LFUCacheArrayDeque {
        private final int capacity;
        private int minFreq;
        private final Map<Integer, Integer> keyToVal = new HashMap<>();
        private final Map<Integer, Integer> keyToFreq = new HashMap<>();
        private final Map<Integer, Deque<Integer>> freqToDeque = new HashMap<>();

        public LFUCacheArrayDeque(int capacity) {
            this.capacity = capacity;
        }

        // Time: O(C) worst-case because `promote` calls `ArrayDeque.remove(key)`!
        public int get(int key) {
            Integer val = keyToVal.get(key);
            if (val == null) return -1;
            promote(key);
            return val;
        }

        // Time: O(1) for brand-new insert/eviction at ends, O(C) when updating an existing key
        public void put(int key, int value) {
            if (capacity == 0) return;

            if (keyToVal.containsKey(key)) {
                keyToVal.put(key, value);
                promote(key);
                return;
            }

            if (keyToVal.size() == capacity) {
                Deque<Integer> minBucket = freqToDeque.get(minFreq);
                int victimKey = minBucket.pollFirst(); // O(1) remove oldest (front of deque)
                if (minBucket.isEmpty()) {
                    freqToDeque.remove(minFreq);
                }
                keyToVal.remove(victimKey);
                keyToFreq.remove(victimKey);
            }

            keyToVal.put(key, value);
            keyToFreq.put(key, 1);
            freqToDeque.computeIfAbsent(1, k -> new ArrayDeque<>()).addLast(key); // O(1) append MRU
            minFreq = 1;
        }

        // Time: O(C) — `oldBucket.remove(key)` linearly searches and shifts array elements!
        private void promote(int key) {
            int freq = keyToFreq.get(key);
            Deque<Integer> oldBucket = freqToDeque.get(freq);
            oldBucket.remove(key); // <-- BOTTLENECK: O(K) linear scan + array element shift

            if (oldBucket.isEmpty()) {
                freqToDeque.remove(freq);
                if (freq == minFreq) minFreq++;
            }

            int nextFreq = freq + 1;
            keyToFreq.put(key, nextFreq);
            freqToDeque.computeIfAbsent(nextFreq, k -> new ArrayDeque<>()).addLast(key);
        }
    }

    // =============================================================================================
    // 6. VERIFICATION HARNESS (Cross-checks all 3 implementations on standard + edge cases)
    // =============================================================================================
    public static void main(String[] args) {
        // Test 1: Standard LeetCode example (tests frequency promotion + LRU tie-breaking)
        runStandardSequence("CustomDLL", new LFUCache(2));
        runStandardSequence("LinkedHashSet", new LFUCacheLinkedHashSet(2));
        runStandardSequence("ArrayDeque", new LFUCacheArrayDeque(2));

        // Test 2: Edge case — capacity == 0
        LFUCache zeroCap = new LFUCache(0);
        zeroCap.put(1, 100);
        assert zeroCap.get(1) == -1 : "Expected -1 for capacity 0";

        // Test 3: Edge case — updating existing key at full capacity must NOT evict
        LFUCache updateTest = new LFUCache(2);
        updateTest.put(1, 10);
        updateTest.put(2, 20);
        updateTest.put(1, 15); // Key 1 updated -> now freq=2; Key 2 stays at freq=1
        updateTest.put(3, 30); // Must evict key 2 (freq=1), NOT key 1 (freq=2)
        assert updateTest.get(1) == 15 : "Key 1 should still exist with updated value 15";
        assert updateTest.get(2) == -1 : "Key 2 should have been evicted";
        assert updateTest.get(3) == 30 : "Key 3 should exist with value 30";

        System.out.println("All assertions passed across CustomDLL, LinkedHashSet, and ArrayDeque!");
    }

    private static void runStandardSequence(String label, Object cacheObj) {
        int[] results = new int[5];
        if (cacheObj instanceof LFUCache c) {
            c.put(1, 1);
            c.put(2, 2);
            results[0] = c.get(1); // 1
            c.put(3, 3);           // evicts 2
            results[1] = c.get(2); // -1
            results[2] = c.get(3); // 3
            c.put(4, 4);           // evicts 1
            results[3] = c.get(1); // -1
            results[4] = c.get(3); // 3
        } else if (cacheObj instanceof LFUCacheLinkedHashSet c) {
            c.put(1, 1);
            c.put(2, 2);
            results[0] = c.get(1);
            c.put(3, 3);
            results[1] = c.get(2);
            results[2] = c.get(3);
            c.put(4, 4);
            results[3] = c.get(1);
            results[4] = c.get(3);
        } else if (cacheObj instanceof LFUCacheArrayDeque c) {
            c.put(1, 1);
            c.put(2, 2);
            results[0] = c.get(1);
            c.put(3, 3);
            results[1] = c.get(2);
            results[2] = c.get(3);
            c.put(4, 4);
            results[3] = c.get(1);
            results[4] = c.get(3);
        }
        int[] expected = {1, -1, 3, -1, 3};
        for (int i = 0; i < expected.length; i++) {
            assert results[i] == expected[i] : label + " mismatch at step " + i;
        }
    }
}

/*
 * =================================================================================================
 * 7. SHORT SUMMARY
 * =================================================================================================
 * - Core Pattern       : HashMap for O(1) direct node lookup + Frequency-indexed Doubly Linked
 *                        Lists (`freq -> MRU...LRU`) for O(1) arbitrary removal and LRU tie-breaking.
 * - Key Observation    : Frequencies only ever start at 1 or increment by +1, so `minFreq` never
 *                        needs a heap—it simply resets to 1 on new inserts and increments (`minFreq++`)
 *                        when the last node at `minFreq` is promoted.
 * - Memorize vs. Grasp : Understand *why* `ArrayDeque` fails O(1) (removing an accessed key from the
 *                        middle of an array shifts elements in O(C)); memorize the `minFreq++` rule
 *                        and the `minFreq = 1` reset on new insertion.
 * - Most Common Trap   : Forgetting to promote frequency when `put` updates an already-present key,
 *                        or forgetting `capacity == 0` guard.
 * - One-Line Trigger   : "O(1) lookup + O(1) frequency promotion + LRU tie-break" -> `HashMap<Key, Node>`
 *                        + `HashMap<Freq, DoublyLinkedList>` + `minFreq`.
 * =================================================================================================
 */
















































import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.TreeMap;

/*
 * LeetCode 460: LFU Cache
 *
 * LFU = Least Frequently Used.
 *
 * Implement a cache supporting:
 *
 * 1. get(key):
 *    - Return the value if key exists.
 *    - Otherwise return -1.
 *    - Every successful get increases the key's frequency by 1.
 *
 * 2. put(key, value):
 *    - Insert a new key or update an existing key.
 *    - Updating an existing key also increases its frequency by 1.
 *    - If capacity is exceeded, evict the least frequently used key.
 *
 * 3. Tie-breaking:
 *    - If multiple keys have the same frequency, evict the
 *      least recently used (LRU) key among them.
 *
 * Example:
 *
 * LFUCache cache = new LFUCache(2);
 *
 * cache.put(1, 1);
 * cache.put(2, 2);
 *
 * cache.get(1);       // Returns 1, frequency of key 1 becomes 2.
 *
 * cache.put(3, 3);    // Evicts key 2 (frequency 1).
 *
 * cache.get(2);       // Returns -1.
 * cache.get(3);       // Returns 3, frequency becomes 2.
 *
 * cache.put(4, 4);    // Evicts key 1 (frequency 2, LRU among
 *                     // keys 1 and 3, both frequency 2).
 *
 * cache.get(1);       // Returns -1.
 * cache.get(3);       // Returns 3.
 * cache.get(4);       // Returns 4.
 *
 * Constraints:
 * 0 <= capacity <= 10^4
 * 0 <= key, value <= 10^5
 * At most 2 * 10^5 calls to get and put.
 *
 *
 * CORE CHALLENGE:
 *
 * We need to support three operations efficiently:
 *
 * 1. Find a key in O(1).
 * 2. Increase its frequency in O(1).
 * 3. Evict the LFU key, breaking ties using LRU, in O(1).
 *
 * A single HashMap is insufficient because it does not maintain
 * frequency or recency ordering.
 *
 * We need two levels of organization:
 *
 * KEY -> NODE
 *
 * FREQUENCY -> DOUBLY LINKED LIST OF NODES
 *
 * Each frequency bucket maintains its nodes in LRU order:
 *
 * Most Recently Used (MRU) -> ... -> Least Recently Used (LRU)
 *
 * Eviction happens at the LRU end of the minimum-frequency bucket.
 */


/* ================================================================
 * APPROACH 1: TWO HASHMAPS + DOUBLY LINKED LISTS (OPTIMAL)
 * ================================================================
 *
 * This is the standard O(1) LFU Cache implementation.
 *
 * DATA STRUCTURES:
 *
 * 1. keyToNode:
 *
 *    Map<Integer, Node>
 *
 *    Maps each key to its corresponding node.
 *
 *    Example:
 *
 *    keyToNode:
 *    {
 *       1 -> Node(key=1, value=10, freq=2),
 *       2 -> Node(key=2, value=20, freq=1)
 *    }
 *
 *    Purpose:
 *    - Find a node in O(1) average time.
 *    - Avoid searching through frequency lists.
 *
 * 2. freqToList:
 *
 *    Map<Integer, DoublyLinkedList>
 *
 *    Maps each frequency to a doubly linked list.
 *
 *    Example:
 *
 *    freqToList:
 *
 *    1 -> [MRU: key 2 -> key 3: LRU]
 *    2 -> [MRU: key 1]
 *    3 -> [MRU: key 4 -> key 5: LRU]
 *
 *    Purpose:
 *    - Group nodes by frequency.
 *    - Maintain LRU order inside each frequency.
 *
 * 3. minFrequency:
 *
 *    Stores the minimum frequency currently present in the cache.
 *
 *    Example:
 *
 *    Frequency 1: [key 2, key 3]
 *    Frequency 2: [key 1]
 *    Frequency 3: [key 4]
 *
 *    minFrequency = 1
 *
 *    Eviction:
 *    - Find freqToList.get(minFrequency).
 *    - Remove its LRU node.
 *
 *
 * DOUBLY LINKED LIST:
 *
 * Each frequency has its own doubly linked list.
 *
 * Dummy head and tail eliminate special handling.
 *
 * head <-> MRU <-> Node <-> Node <-> LRU <-> tail
 *
 * Operations:
 *
 * addFirst(node):
 * - Insert node immediately after dummy head.
 * - O(1).
 * - Makes node the most recently used.
 *
 * remove(node):
 * - Remove a node using its direct reference.
 * - O(1).
 *
 * removeLast():
 * - Remove the node immediately before dummy tail.
 * - O(1).
 * - Returns the least recently used node.
 *
 *
 * FREQUENCY INCREASE:
 *
 * Suppose key 1 has frequency 2.
 *
 * Before:
 *
 * Frequency 2: [key 1 -> key 3]
 * Frequency 3: [key 4]
 *
 * After accessing key 1:
 *
 * 1. Remove key 1 from frequency 2.
 * 2. Increase its frequency to 3.
 * 3. Insert it at the MRU position of frequency 3.
 *
 * After:
 *
 * Frequency 2: [key 3]
 * Frequency 3: [key 1 -> key 4]
 *
 * Why insert at the beginning?
 *
 * Because key 1 was just accessed, so it becomes the
 * most recently used node among frequency-3 nodes.
 *
 *
 * MINIMUM FREQUENCY UPDATE:
 *
 * Suppose:
 *
 * Frequency 1: [key 1]
 * Frequency 2: [key 2, key 3]
 *
 * minFrequency = 1
 *
 * Access key 1:
 *
 * - Remove key 1 from frequency 1.
 * - Its frequency becomes 2.
 * - Frequency 1 becomes empty.
 *
 * Therefore:
 *
 * minFrequency = 2.
 *
 * IMPORTANT:
 *
 * We only need to update minFrequency when the old minimum
 * frequency bucket becomes empty.
 *
 * Since the accessed node's frequency increases by exactly 1,
 * the next possible minimum frequency is oldMinFrequency + 1.
 *
 *
 * WHY IS minFrequency NOT A TREE OR HEAP?
 *
 * Because frequency only increases by one.
 *
 * When the minimum frequency bucket becomes empty, the node
 * that caused this transition moves directly into the next
 * frequency bucket.
 *
 * Consequently, the new minimum is exactly old minimum + 1.
 *
 * No search across all frequencies is required.
 *
 *
 * TIME COMPLEXITY:
 *
 * get(key): O(1) average
 *
 * 1. keyToNode.get(key): O(1) average.
 * 2. Remove node from its frequency list: O(1).
 * 3. Increment frequency: O(1).
 * 4. Insert into new frequency list: O(1).
 * 5. Update minFrequency if necessary: O(1).
 *
 * Total: O(1) average.
 *
 * put(key, value): O(1) average
 *
 * Existing key:
 * 1. Find node: O(1).
 * 2. Update value: O(1).
 * 3. Increase frequency: O(1).
 *
 * New key:
 * 1. Check capacity: O(1).
 * 2. Evict LFU/LRU node if needed: O(1).
 * 3. Create new node: O(1).
 * 4. Insert into keyToNode: O(1) average.
 * 5. Insert into frequency-1 list: O(1).
 *
 * Total: O(1) average.
 *
 * SPACE COMPLEXITY: O(capacity)
 *
 * keyToNode:
 * - Stores at most capacity node references.
 * - O(capacity).
 *
 * freqToList:
 * - Each active frequency bucket contains at least one node.
 * - Number of active buckets cannot exceed capacity.
 * - Therefore, O(capacity).
 *
 * Doubly linked lists:
 * - Each cache node appears in exactly one frequency list.
 * - Total cache nodes = at most capacity.
 * - Dummy head/tail nodes add at most two nodes per active bucket.
 * - O(capacity).
 *
 * Total auxiliary space: O(capacity).
 */

class LFUCache {

    /*
     * Node represents one cache entry.
     *
     * Each node belongs to exactly one frequency list.
     *
     * prev and next allow O(1) removal and insertion.
     */
    private static class Node {

        int key;
        int value;
        int frequency;

        Node prev;
        Node next;

        Node(int key, int value) {
            this.key = key;
            this.value = value;
            this.frequency = 1;
        }
    }

    /*
     * DoublyLinkedList maintains LRU order for one frequency.
     *
     * Ordering:
     *
     * head <-> MRU <-> ... <-> LRU <-> tail
     *
     * The dummy nodes simplify insertion and deletion.
     */
    private static class DoublyLinkedList {

        Node head;
        Node tail;

        int size;

        DoublyLinkedList() {

            head = new Node(-1, -1);
            tail = new Node(-1, -1);

            head.next = tail;
            tail.prev = head;

            size = 0;
        }

        /*
         * Insert node immediately after dummy head.
         *
         * This makes it the MRU node.
         *
         * Time: O(1)
         * Space: O(1)
         */
        void addFirst(Node node) {

            Node first = head.next;

            node.next = first;
            node.prev = head;

            head.next = node;
            first.prev = node;

            size++;
        }

        /*
         * Remove a specific node using its direct reference.
         *
         * No traversal is required.
         *
         * Time: O(1)
         * Space: O(1)
         */
        void remove(Node node) {

            node.prev.next = node.next;
            node.next.prev = node.prev;

            node.prev = null;
            node.next = null;

            size--;
        }

        /*
         * Remove and return the LRU node.
         *
         * The LRU node is immediately before dummy tail.
         *
         * Time: O(1)
         * Space: O(1)
         */
        Node removeLast() {

            if (size == 0) {
                return null;
            }

            Node lru = tail.prev;

            remove(lru);

            return lru;
        }

        boolean isEmpty() {
            return size == 0;
        }
    }

    private final int capacity;

    // Maps key -> corresponding cache node.
    private final Map<Integer, Node> keyToNode;

    // Maps frequency -> LRU list of nodes with that frequency.
    private final Map<Integer, DoublyLinkedList> freqToList;

    // Minimum frequency currently present in the cache.
    private int minFrequency;

    public LFUCache(int capacity) {

        this.capacity = capacity;

        keyToNode = new HashMap<>();
        freqToList = new HashMap<>();

        minFrequency = 0;
    }

    /*
     * GET:
     *
     * 1. Find key.
     * 2. If absent, return -1.
     * 3. If present, increase frequency.
     * 4. Return value.
     *
     * Time: O(1) average.
     * Space: O(1) auxiliary.
     */
    public int get(int key) {

        Node node = keyToNode.get(key);

        if (node == null) {
            return -1;
        }

        // Successful access increases frequency and updates recency.
        increaseFrequency(node);

        return node.value;
    }

    /*
     * PUT:
     *
     * Case 1: Capacity is zero.
     *         Nothing can be inserted.
     *
     * Case 2: Key already exists.
     *         Update value and increase frequency.
     *
     * Case 3: New key.
     *         Evict LFU/LRU if cache is full.
     *         Insert new node with frequency 1.
     *
     * Time: O(1) average.
     * Space: O(1) auxiliary, excluding the stored cache node.
     */
    public void put(int key, int value) {

        // Zero-capacity cache cannot store anything.
        if (capacity == 0) {
            return;
        }

        Node existing = keyToNode.get(key);

        // Case 1: Existing key.
        if (existing != null) {

            existing.value = value;

            // Updating an existing key also increases its frequency.
            increaseFrequency(existing);

            return;
        }

        // Case 2: New key and cache is full.
        if (keyToNode.size() == capacity) {

            // Get the list containing the minimum-frequency nodes.
            DoublyLinkedList minFrequencyList =
                    freqToList.get(minFrequency);

            // Remove the LRU node from that list.
            Node evicted = minFrequencyList.removeLast();

            // Remove evicted key from the key lookup map.
            keyToNode.remove(evicted.key);

            // Remove empty frequency bucket to avoid stale buckets.
            if (minFrequencyList.isEmpty()) {
                freqToList.remove(minFrequency);
            }
        }

        // Case 3: Insert new node.
        Node newNode = new Node(key, value);

        keyToNode.put(key, newNode);

        // Every new node starts with frequency 1.
        DoublyLinkedList frequencyOneList =
                freqToList.computeIfAbsent(
                        1,
                        frequency -> new DoublyLinkedList()
                );

        // New node is the most recently used frequency-1 node.
        frequencyOneList.addFirst(newNode);

        // Every new insertion has the minimum frequency 1.
        minFrequency = 1;
    }

    /*
     * INCREASE FREQUENCY:
     *
     * Move node from frequency f to frequency f + 1.
     *
     * Steps:
     * 1. Find old frequency list.
     * 2. Remove node from old list.
     * 3. If old list becomes empty, remove that bucket.
     * 4. If old frequency was minimum, increment minFrequency.
     * 5. Increase node frequency.
     * 6. Insert node at MRU position of new frequency list.
     *
     * Time: O(1) average.
     * Space: O(1) auxiliary.
     */
    private void increaseFrequency(Node node) {

        int oldFrequency = node.frequency;

        DoublyLinkedList oldList = freqToList.get(oldFrequency);

        // Remove node from its current frequency list.
        oldList.remove(node);

        // If old frequency list becomes empty, remove the bucket.
        if (oldList.isEmpty()) {

            freqToList.remove(oldFrequency);

            // The minimum frequency bucket has disappeared.
            // Since this node moves from f to f + 1,
            // the next minimum frequency is f + 1.
            if (minFrequency == oldFrequency) {
                minFrequency++;
            }
        }

        // Increase node frequency.
        node.frequency++;

        // Get or create the new frequency bucket.
        DoublyLinkedList newList =
                freqToList.computeIfAbsent(
                        node.frequency,
                        frequency -> new DoublyLinkedList()
                );

        // Node was just accessed, so it becomes MRU.
        newList.addFirst(node);
    }
}


/* ================================================================
 * APPROACH 2: TWO HASHMAPS + JAVA LINKEDHASHSET
 * ================================================================
 *
 * Idea:
 * Use LinkedHashSet instead of implementing a custom doubly
 * linked list.
 *
 * LinkedHashSet maintains insertion order.
 *
 * We can use:
 *
 * keyToNode:
 * Map<Integer, Node>
 *
 * freqToKeys:
 * Map<Integer, LinkedHashSet<Integer>>
 *
 * Example:
 *
 * freqToKeys:
 *
 * 1 -> [2, 3, 5]
 * 2 -> [1, 4]
 *
 * Insertion order:
 * - Oldest key is at the beginning.
 * - Newest key is at the end.
 *
 * For a frequency bucket:
 *
 * [LRU -> ... -> MRU]
 *
 * When a key is accessed:
 * 1. Remove it from its old frequency set.
 * 2. Increment frequency.
 * 3. Add it to the new frequency set.
 *
 * When eviction is needed:
 * 1. Find the minimum frequency set.
 * 2. Remove its first element (LRU).
 *
 * WHY LINKEDHASHSET?
 *
 * It combines:
 * - HashSet lookup: O(1) average.
 * - Doubly linked insertion order: O(1) removal and insertion.
 *
 * Unlike HashSet, LinkedHashSet preserves insertion order.
 *
 * Time Complexity:
 *
 * get(): O(1) average.
 * put(): O(1) average.
 *
 * LinkedHashSet:
 * - add(): O(1) average.
 * - remove(): O(1) average.
 * - iterator().next(): O(1) for the first element.
 *
 * Space Complexity: O(capacity).
 *
 * This solution is simpler because Java handles the linked
 * list implementation internally.
 *
 * Trade-off:
 * - More object overhead than a custom linked list.
 * - Less control over individual node links.
 * - Very readable and concise.
 */

class LFUCacheUsingLinkedHashSet {

    private static class Node {

        int key;
        int value;
        int frequency;

        Node(int key, int value) {
            this.key = key;
            this.value = value;
            this.frequency = 1;
        }
    }

    private final int capacity;

    private final Map<Integer, Node> keyToNode;

    private final Map<Integer, java.util.LinkedHashSet<Integer>> freqToKeys;

    private int minFrequency;

    public LFUCacheUsingLinkedHashSet(int capacity) {

        this.capacity = capacity;

        keyToNode = new HashMap<>();
        freqToKeys = new HashMap<>();

        minFrequency = 0;
    }

    public int get(int key) {

        Node node = keyToNode.get(key);

        if (node == null) {
            return -1;
        }

        increaseFrequency(node);

        return node.value;
    }

    public void put(int key, int value) {

        if (capacity == 0) {
            return;
        }

        Node node = keyToNode.get(key);

        // Existing key: update and increase frequency.
        if (node != null) {

            node.value = value;

            increaseFrequency(node);

            return;
        }

        // Evict when capacity is reached.
        if (keyToNode.size() == capacity) {

            java.util.LinkedHashSet<Integer> minSet =
                    freqToKeys.get(minFrequency);

            // First inserted key is the LRU key.
            int lruKey = minSet.iterator().next();

            minSet.remove(lruKey);

            keyToNode.remove(lruKey);

            if (minSet.isEmpty()) {
                freqToKeys.remove(minFrequency);
            }
        }

        // Insert new key with frequency 1.
        Node newNode = new Node(key, value);

        keyToNode.put(key, newNode);

        freqToKeys.computeIfAbsent(
                1,
                frequency -> new java.util.LinkedHashSet<>()
        ).add(key);

        minFrequency = 1;
    }

    private void increaseFrequency(Node node) {

        int oldFrequency = node.frequency;

        java.util.LinkedHashSet<Integer> oldSet =
                freqToKeys.get(oldFrequency);

        // Remove key from old frequency bucket.
        oldSet.remove(node.key);

        // Remove empty bucket.
        if (oldSet.isEmpty()) {

            freqToKeys.remove(oldFrequency);

            // Update minimum frequency when necessary.
            if (minFrequency == oldFrequency) {
                minFrequency++;
            }
        }

        // Increase frequency.
        node.frequency++;

        // Add to the new frequency bucket.
        // LinkedHashSet.add() places it at the MRU end.
        freqToKeys.computeIfAbsent(
                node.frequency,
                frequency -> new java.util.LinkedHashSet<>()
        ).add(node.key);
    }
}


/* ================================================================
 * APPROACH 3: TWO HASHMAPS + PRIORITY QUEUE
 * ================================================================
 *
 * Idea:
 * Maintain cache entries in a PriorityQueue ordered by:
 *
 * 1. Lowest frequency first.
 * 2. Least recently used first when frequencies are equal.
 *
 * Every successful get or existing-key put:
 * - Increases frequency.
 * - Updates last access timestamp.
 *
 * Eviction:
 * - Remove the entry at the top of the priority queue.
 *
 * DATA STRUCTURES:
 *
 * keyToNode:
 * Map<Integer, Node>
 *
 * PriorityQueue<Node>:
 * Orders nodes by frequency, then access time.
 *
 * timestamp:
 * Monotonically increasing counter representing recency.
 *
 * Comparator:
 *
 * Compare by:
 * 1. frequency ascending.
 * 2. lastUsed ascending.
 *
 * WHY DOES THIS WORK?
 *
 * A smaller frequency has higher eviction priority.
 *
 * If frequencies match, an older timestamp has higher
 * eviction priority.
 *
 * IMPORTANT PROBLEM:
 *
 * PriorityQueue does not efficiently update an element's
 * priority in place.
 *
 * Therefore, when a node's frequency changes:
 * 1. Remove the old node from the PriorityQueue.
 * 2. Update its frequency and timestamp.
 * 3. Insert it again.
 *
 * Java PriorityQueue.remove(Object) takes O(n).
 *
 * Therefore:
 *
 * get(): O(n) worst case.
 * put(): O(n) worst case.
 *
 * poll(): O(log n).
 * offer(): O(log n).
 *
 * Space Complexity: O(capacity).
 *
 * This approach is correct but does NOT achieve the required
 * O(1) average get and put complexity.
 *
 * Also, a TreeSet or indexed heap can improve update complexity
 * to O(log n), but not O(1).
 */

class LFUCacheUsingPriorityQueue {

    private static class Node {

        int key;
        int value;
        int frequency;
        long lastUsed;

        Node(int key, int value, long lastUsed) {

            this.key = key;
            this.value = value;

            this.frequency = 1;
            this.lastUsed = lastUsed;
        }
    }

    private final int capacity;

    private long timestamp;

    private final Map<Integer, Node> keyToNode;

    private final java.util.PriorityQueue<Node> minHeap;

    public LFUCacheUsingPriorityQueue(int capacity) {

        this.capacity = capacity;

        keyToNode = new HashMap<>();

        minHeap = new java.util.PriorityQueue<>(
                (a, b) -> {

                    // Lower frequency gets evicted first.
                    int frequencyComparison =
                            Integer.compare(a.frequency, b.frequency);

                    if (frequencyComparison != 0) {
                        return frequencyComparison;
                    }

                    // For equal frequency, older access is evicted first.
                    return Long.compare(a.lastUsed, b.lastUsed);
                }
        );
    }

    public int get(int key) {

        Node node = keyToNode.get(key);

        if (node == null) {
            return -1;
        }

        // Remove old priority entry before changing comparator fields.
        minHeap.remove(node);

        node.frequency++;
        node.lastUsed = ++timestamp;

        minHeap.offer(node);

        return node.value;
    }

    public void put(int key, int value) {

        if (capacity == 0) {
            return;
        }

        Node existing = keyToNode.get(key);

        // Existing key.
        if (existing != null) {

            minHeap.remove(existing);

            existing.value = value;
            existing.frequency++;
            existing.lastUsed = ++timestamp;

            minHeap.offer(existing);

            return;
        }

        // Evict LFU/LRU node if full.
        if (keyToNode.size() == capacity) {

            Node evicted = minHeap.poll();

            keyToNode.remove(evicted.key);
        }

        // Insert new node.
        Node newNode = new Node(key, value, ++timestamp);

        keyToNode.put(key, newNode);

        minHeap.offer(newNode);
    }
}


/* ================================================================
 * APPROACH 4: TREE MAP + DOUBLY LINKED LISTS
 * ================================================================
 *
 * Idea:
 * Instead of maintaining minFrequency manually, maintain
 * frequencies in a TreeMap.
 *
 * TreeMap:
 *
 * Map<Frequency, DoublyLinkedList>
 *
 * TreeMap keeps frequency keys sorted.
 *
 * Minimum frequency:
 * freqToList.firstEntry()
 *
 * Eviction:
 * 1. Get the first frequency entry.
 * 2. Remove the LRU node from that frequency list.
 *
 * Frequency update:
 * 1. Remove node from old frequency list.
 * 2. Increase frequency.
 * 3. Insert node into new frequency list.
 *
 * This avoids manually maintaining minFrequency.
 *
 * Trade-off:
 *
 * TreeMap lookup/insertion/removal:
 * O(log F), where F is the number of distinct active frequencies.
 *
 * get(): O(log F).
 * put(): O(log F).
 *
 * Space Complexity: O(capacity).
 *
 * This approach is easier to reason about if minimum-frequency
 * tracking is undesirable, but it is not O(1).
 */

class LFUCacheUsingTreeMap {

    private static class Node {

        int key;
        int value;
        int frequency;

        Node prev;
        Node next;

        Node(int key, int value) {
            this.key = key;
            this.value = value;
            this.frequency = 1;
        }
    }

    private static class DoublyLinkedList {

        Node head = new Node(-1, -1);
        Node tail = new Node(-1, -1);

        int size;

        DoublyLinkedList() {
            head.next = tail;
            tail.prev = head;
        }

        void addFirst(Node node) {

            Node first = head.next;

            node.next = first;
            node.prev = head;

            head.next = node;
            first.prev = node;

            size++;
        }

        void remove(Node node) {

            node.prev.next = node.next;
            node.next.prev = node.prev;

            node.prev = null;
            node.next = null;

            size--;
        }

        Node removeLast() {

            if (size == 0) {
                return null;
            }

            Node node = tail.prev;

            remove(node);

            return node;
        }

        boolean isEmpty() {
            return size == 0;
        }
    }

    private final int capacity;

    private final Map<Integer, Node> keyToNode;

    // Sorted frequency buckets.
    private final TreeMap<Integer, DoublyLinkedList> freqToList;

    public LFUCacheUsingTreeMap(int capacity) {

        this.capacity = capacity;

        keyToNode = new HashMap<>();

        freqToList = new TreeMap<>();
    }

    public int get(int key) {

        Node node = keyToNode.get(key);

        if (node == null) {
            return -1;
        }

        increaseFrequency(node);

        return node.value;
    }

    public void put(int key, int value) {

        if (capacity == 0) {
            return;
        }

        Node existing = keyToNode.get(key);

        if (existing != null) {

            existing.value = value;

            increaseFrequency(existing);

            return;
        }

        // Evict node with minimum frequency.
        if (keyToNode.size() == capacity) {

            Map.Entry<Integer, DoublyLinkedList> minEntry =
                    freqToList.firstEntry();

            int minFreq = minEntry.getKey();

            DoublyLinkedList minList = minEntry.getValue();

            Node evicted = minList.removeLast();

            keyToNode.remove(evicted.key);

            if (minList.isEmpty()) {
                freqToList.remove(minFreq);
            }
        }

        // New nodes always start at frequency 1.
        Node newNode = new Node(key, value);

        keyToNode.put(key, newNode);

        freqToList.computeIfAbsent(
                1,
                frequency -> new DoublyLinkedList()
        ).addFirst(newNode);
    }

    private void increaseFrequency(Node node) {

        int oldFrequency = node.frequency;

        DoublyLinkedList oldList = freqToList.get(oldFrequency);

        oldList.remove(node);

        if (oldList.isEmpty()) {
            freqToList.remove(oldFrequency);
        }

        node.frequency++;

        freqToList.computeIfAbsent(
                node.frequency,
                frequency -> new DoublyLinkedList()
        ).addFirst(node);
    }
}


/* ================================================================
 * APPROACH COMPARISON
 * ================================================================
 *
 * +--------------------------------+-------------+-------------+
 * | Approach                       | get()       | put()       |
 * +--------------------------------+-------------+-------------+
 * | Two HashMaps + Custom DLL      | O(1) avg    | O(1) avg    |
 * | Two HashMaps + LinkedHashSet   | O(1) avg    | O(1) avg    |
 * | HashMap + PriorityQueue        | O(n) worst  | O(n) worst  |
 * | HashMap + TreeMap + DLL        | O(log F)    | O(log F)    |
 * +--------------------------------+-------------+-------------+
 *
 * F = Number of distinct active frequencies.
 * n = Number of cache entries.
 *
 * SPACE COMPLEXITY:
 *
 * All approaches use O(capacity) space.
 *
 *
 * WHICH APPROACH SHOULD YOU USE?
 *
 * 1. Two HashMaps + Custom Doubly Linked List:
 *    Best for understanding the LFU design and demonstrating
 *    complete control over O(1) pointer operations.
 *
 * 2. Two HashMaps + LinkedHashSet:
 *    Excellent Java implementation with less boilerplate.
 *
 * 3. PriorityQueue:
 *    Useful for understanding why dynamically changing
 *    priorities are problematic in ordinary heaps.
 *
 * 4. TreeMap:
 *    Useful when maintaining the minimum frequency explicitly
 *    is not desired and O(log F) is acceptable.
 *
 *
 * IMPORTANT INTERVIEW CONCEPTS:
 *
 * 1. LRU vs LFU:
 *
 *    LRU:
 *    Evict the least recently accessed key.
 *
 *    LFU:
 *    Evict the least frequently accessed key.
 *    Resolve frequency ties using LRU.
 *
 * 2. Why two HashMaps?
 *
 *    One map provides direct key lookup.
 *    Another map organizes nodes by frequency.
 *
 * 3. Why doubly linked lists?
 *
 *    We need O(1) removal of an arbitrary node.
 *    A singly linked list requires finding its predecessor.
 *
 * 4. Why maintain minFrequency?
 *
 *    It allows us to locate the eviction bucket directly
 *    without scanning all frequencies.
 *
 * 5. Why addFirst()?
 *
 *    A newly accessed node becomes MRU within its frequency.
 *
 * 6. Why removeLast()?
 *
 *    The LRU node must be evicted when frequencies tie.
 *
 * 7. Why reset minFrequency to 1 after inserting a new key?
 *
 *    Every new key starts with frequency 1.
 *    No frequency can be lower than 1.
 *
 * 8. Why increment minFrequency when its bucket becomes empty?
 *
 *    The node responsible for emptying the minimum bucket
 *    moves from frequency f to f + 1.
 *    Therefore, the next minimum is f + 1.
 *
 * 9. Why does updating an existing key increase frequency?
 *
 *    The problem explicitly defines put() on an existing key
 *    as an access that increases its frequency.
 *
 * 10. Why is a HashMap-based implementation O(1) average
 *     rather than guaranteed O(1)?
 *
 *     HashMap operations are O(1) average under normal hashing
 *     assumptions, but collisions can affect worst-case behavior.
 *
 *
 * EDGE CASES:
 *
 * 1. Capacity = 0:
 *    put() does nothing; get() returns -1.
 *
 * 2. Capacity = 1:
 *    Inserting a different key evicts the existing key.
 *
 * 3. Updating an existing key:
 *    Value changes and frequency increases.
 *
 * 4. Multiple keys with equal frequency:
 *    Evict the least recently used among them.
 *
 * 5. Successful get():
 *    Increases frequency and updates recency.
 *
 * 6. Unsuccessful get():
 *    Does not change cache state.
 *
 * 7. New insertion:
 *    Frequency always starts at 1.
 *
 * 8. Eviction empties minimum-frequency bucket:
 *    The bucket is removed.
 *
 * 9. Frequency bucket becomes empty after get():
 *    minFrequency is updated when appropriate.
 */
