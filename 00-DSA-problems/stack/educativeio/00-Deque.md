# **Deque in Java — Complete Guide**

The most important thing to understand about `Deque` is that **it is a data structure with two accessible ends: a front and a back.**

You can use it as either:

1. **Stack (LIFO):** Last In, First Out.
2. **Queue (FIFO):** First In, First Out.
3. **Double-ended queue:** Insert and remove elements from either end.

Once you understand what happens at the front and back, the methods become very straightforward. You won't need to memorize them individually.

We'll build the understanding step by step.

## **1. First, understand the Deque data structure**

`Deque` stands for **Double-Ended Queue** (pronounced *deck*).

Imagine a line of people where you can:

- Add a person at the beginning.
- Add a person at the end.
- Remove a person from the beginning.
- Remove a person from the end.
- Look at either end without removing anyone.

That's exactly what a Deque provides.

Imagine this Deque:

```
FRONT                                  BACK
  |                                      |
  v                                      v
+------+--------+--------+--------+------+
|  10  |   20   |   30   |   40   |  50  |
+------+--------+--------+--------+------+
```

There are two important concepts:

- **Front (Head / First):** The element at the beginning — `10`.
- **Back (Tail / Last):** The element at the end — `50`.

The terminology can be confusing because Java uses several names for the same positions:

| Terminology | Meaning            |
| ----------- | ------------------ |
| Front       | Beginning of Deque |
| First       | Beginning of Deque |
| Head        | Beginning of Deque |
| Back        | End of Deque       |
| Last        | End of Deque       |
| Tail        | End of Deque       |

For Java's `Deque` API, remember just two words:

- `First` = Front.
- `Last` = Back.

Everything else follows from this.

## **2. The fundamental operations**

Before looking at Java methods, understand the six possible operations.

Starting with:

```
FRONT                         BACK
  v                             v
[10] [20] [30] [40] [50]
```

**A. Insert at the front**

```
addFirst(5)

FRONT                              BACK
  v                                  v
[5] [10] [20] [30] [40] [50]
```

**B. Insert at the back**

```
addLast(60)

FRONT                                  BACK
  v                                      v
[10] [20] [30] [40] [50] [60]
```

**C. Remove from the front**

```
removeFirst()

Returns: 10

FRONT                         BACK
  v                             v
[20] [30] [40] [50]
```

**D. Remove from the back**

```
removeLast()

Returns: 50

FRONT                   BACK
  v                       v
[10] [20] [30] [40]
```

**E. Examine the front**

```
getFirst()

Returns: 10

Deque remains unchanged.
```

**F. Examine the back**

```
getLast()

Returns: 50

Deque remains unchanged.
```

These six operations are the foundation of `Deque`.

Now let's understand how these operations produce Stack and Queue behavior.

## **3. How to use Deque as a Stack (LIFO)**

First, recall how a Stack works.

Imagine stacking plates.

You put a new plate on top, and when you need a plate, you take the topmost one.

You cannot normally take the bottom plate without removing the plates above it.

This is **LIFO: Last In, First Out.**

For example:

```
              PUSH 10

                 |
                 v
               +----+
               | 10 |
               +----+


              PUSH 20

                 |
                 v
               +----+
               | 20 |  <-- TOP
               +----+
               | 10 |
               +----+


              PUSH 30

                 |
                 v
               +----+
               | 30 |  <-- TOP
               +----+
               | 20 |
               +----+
               | 10 |
               +----+
```

When you pop, you get `30`, then `20`, then `10`.

### **The important decision: Which end should Stack use?**

There are two possible ways to implement Stack behavior using Deque:

**Option A: Use the front for everything (recommended).**

- Push → Insert at front.
- Pop → Remove from front.
- Peek → Examine front.

```
                STACK TOP
                    |
                    v
FRONT            BACK
  v                v
[30] [20] [10]
```

When you push `40`:

```
[40] [30] [20] [10]
```

When you pop:

```
Returns 40

[30] [20] [10]
```

Notice that the same end is being used for insertion and removal.

This is how Java's recommended Stack operations map to Deque.

### **Java implementation**

```
Deque<Integer> stack = new ArrayDeque<>();

// Push elements
stack.push(10);
stack.push(20);
stack.push(30);

// Current stack: [30, 20, 10]

// Look at top without removing
System.out.println(stack.peek());  // 30

// Remove top
System.out.println(stack.pop());   // 30
System.out.println(stack.pop());   // 20

// Remaining stack: [10]
```

The most important mapping:

| Stack operation | Deque method | What happens      |
| --------------- | ------------ | ----------------- |
| Push            | `push(e)`    | Insert at front   |
| Pop             | `pop()`      | Remove from front |
| Peek            | `peek()`     | Examine front     |

You can also write the exact same operations using the explicit front methods:

```
stack.addFirst(10);     // Push
stack.addFirst(20);     // Push
stack.addFirst(30);     // Push

stack.getFirst();       // Examine top
stack.removeFirst();    // Pop
```

**My recommendation:** When implementing a Stack using Deque, use `push()`, `pop()`, and `peek()`. Their names communicate your intention clearly.

You do not need to think about front and back every time.

## **4. How to use Deque as a Queue (FIFO)**

Now let's look at a normal Queue.

Imagine people standing in a ticket-booking line.

The person who arrives first should be served first.

This is **FIFO: First In, First Out.**

For example:

```
Person A arrives.
Person B arrives.
Person C arrives.
```

The queue should look like:

```
FRONT                         BACK
  v                             v
 [A] [B] [C]
```

When a new person arrives, they join at the BACK.

When someone gets served, the person at the FRONT leaves.

So:

- Enqueue → Insert at back.
- Dequeue → Remove from front.
- Peek → Examine front.

### **Step-by-step example**

Initially:

```
[]
```

**1. Enqueue A**

```
[A]
```

**2. Enqueue B**

```
[A] [B]
```

**3. Enqueue C**

```
[A] [B] [C]
```

**4. Dequeue**

A is removed.

```
Returns: A

[B] [C]
```

**5. Enqueue D**

```
[B] [C] [D]
```

**6. Dequeue**

B is removed.

```
Returns: B

[C] [D]
```

Notice something important:

We always insert at the BACK and remove from the FRONT.

That is what guarantees FIFO behavior.

### **Java implementation**

```
Deque<Integer> queue = new ArrayDeque<>();

// Enqueue
queue.offer(10);
queue.offer(20);
queue.offer(30);

// Queue: [10, 20, 30]

// Examine front without removing
System.out.println(queue.peek());  // 10

// Dequeue
System.out.println(queue.poll());  // 10
System.out.println(queue.poll());  // 20

// Remaining queue: [30]
```

The mapping:

| Queue operation | Deque method | What happens      |
| --------------- | ------------ | ----------------- |
| Enqueue         | `offer(e)`   | Insert at back    |
| Dequeue         | `poll()`     | Remove from front |
| Peek            | `peek()`     | Examine front     |

You can also write this explicitly:

```
queue.addLast(10);      // Enqueue
queue.addLast(20);      // Enqueue
queue.addLast(30);      // Enqueue

queue.getFirst();       // Examine front
queue.removeFirst();   // Dequeue
```

**My recommendation:** When implementing a Queue using Deque, use `offer()`, `poll()`, and `peek()`.

These are the standard Queue operations and make your intention clear.

## **5. The most important concept: Why Stack and Queue use different ends**

This is probably the most important section for resolving your confusion.

Let's put both approaches side by side.

### **Stack: Insert and remove from the SAME end**

For Stack, we want the last inserted element to come out first.

Therefore, we insert and remove from the same end.

```
                  STACK

                 FRONT (TOP)
                      |
                      v
                  +-------+
                  |  30   |  <-- Last inserted
                  +-------+
                  |  20   |
                  +-------+
                  |  10   |
                  +-------+
                      |
                      v
                     BACK
```

Operations:

```
stack.addFirst(10);
stack.addFirst(20);
stack.addFirst(30);

stack.removeFirst();  // Returns 30
stack.removeFirst();  // Returns 20
```

### **Queue: Insert and remove from OPPOSITE ends**

For Queue, we want the first inserted element to come out first.

Therefore, we insert at one end and remove from the other end.

```
                 QUEUE

                 FRONT                      BACK
                   |                          |
                   v                          v
                +------+--------+--------+------+
                |  10  |   20   |   30   |  40  |
                +------+--------+--------+------+
                   |
                   |
             Next to remove

                                           Next to insert
```

Operations:

```
queue.addLast(10);
queue.addLast(20);
queue.addLast(30);

queue.removeFirst();  // Returns 10
queue.removeFirst();  // Returns 20
```

### **Can we implement Stack using the back instead?**

Absolutely!

You could implement Stack like this:

```
stack.addLast(10);
stack.addLast(20);
stack.addLast(30);

stack.removeLast();   // Returns 30
```

It is still LIFO.

Similarly, you could implement Queue by inserting at the front and removing from the back:

```
queue.addFirst(10);
queue.addFirst(20);
queue.addFirst(30);

queue.removeLast();   // Returns 10
```

It is still FIFO.

**There is no strict rule that Stack must use the front or Queue must use the back.**

The actual rules are:

- Stack: Insert and remove from the same end.
- Queue: Insert and remove from opposite ends.

However, Java's conventional mappings use the FRONT for Stack operations and BACK for Queue insertion. Stick to these conventions unless you have a particular reason to do otherwise.

Here is the mental model I recommend remembering:

| Data structure | Insertion | Removal | Behavior |
| -------------- | --------- | ------- | -------- |
| Stack          | Front     | Front   | LIFO     |
| Queue          | Back      | Front   | FIFO     |

This is all you need to understand the front/back decision.

## **6. All important Deque methods explained**

Now let's go through the actual API properly.

The methods are easier to understand when grouped by what they do.

### **6.1 Insertion methods**

There are four primary methods.

| Method          | Inserts at | Return type |
| --------------- | ---------- | ----------- |
| `addFirst(e)`   | Front      | `void`      |
| `addLast(e)`    | Back       | `void`      |
| `offerFirst(e)` | Front      | `boolean`   |
| `offerLast(e)`  | Back       | `boolean`   |

Let's understand why Java provides both `add` and `offer`.

`addFirst(e)`

Inserts an element at the front.

```
Deque<Integer> deque = new ArrayDeque<>();

deque.addFirst(10);
deque.addFirst(20);
deque.addFirst(30);

System.out.println(deque);
// [30, 20, 10]
```

`addLast(e)`

Inserts an element at the back.

```
Deque<Integer> deque = new ArrayDeque<>();

deque.addLast(10);
deque.addLast(20);
deque.addLast(30);

System.out.println(deque);
// [10, 20, 30]
```

`offerFirst(e)`**&#x20;and&#x20;**`offerLast(e)`

They perform the same insertion operations as `addFirst()` and `addLast()`.

The difference is how they handle insertion failure due to capacity restrictions.

Consider a capacity-restricted Deque:

```
Deque<Integer> deque = new LinkedBlockingDeque<>(2);

System.out.println(deque.offerLast(10)); // true
System.out.println(deque.offerLast(20)); // true
System.out.println(deque.offerLast(30)); // false
```

The third insertion fails because the capacity is already full.

`offerLast()` returns `false` instead of throwing an exception.

Compare that with:

```
deque.addLast(30); // Throws IllegalStateException if full
```

So the difference is:

| Situation          | `addFirst/addLast`             | `offerFirst/offerLast`             |
| ------------------ | ------------------------------ | ---------------------------------- |
| Insertion succeeds | Inserts element                | Inserts element and returns `true` |
| Capacity is full   | Throws `IllegalStateException` | Returns `false`                    |

**When should you use which?**

Use `offer` when:

- You are working with a bounded queue.
- Capacity might be full.
- You want to handle insertion failure explicitly.

Use `add` when:

- Failure to insert should be treated as an exceptional situation.
- You are using an unbounded implementation such as `ArrayDeque` and prefer the clearer intent of an add operation.

For normal Stack and Queue implementations using `ArrayDeque`, both work. I generally recommend:

```
// Stack
stack.push(10);

// Queue
queue.offer(10);
```

### **6.2 Removal methods**

There are six commonly encountered methods when you include their Queue aliases.

| Method          | Removes from | Empty behavior   |
| --------------- | ------------ | ---------------- |
| `removeFirst()` | Front        | Throws exception |
| `removeLast()`  | Back         | Throws exception |
| `pollFirst()`   | Front        | Returns `null`   |
| `pollLast()`    | Back         | Returns `null`   |
| `remove()`      | Front        | Throws exception |
| `poll()`        | Front        | Returns `null`   |

Let's understand them.

`removeFirst()`

Removes and returns the front element.

```
Deque<Integer> deque = new ArrayDeque<>();

deque.addLast(10);
deque.addLast(20);
deque.addLast(30);

int value = deque.removeFirst();

System.out.println(value); // 10
System.out.println(deque); // [20, 30]
```

If the Deque is empty, it throws `NoSuchElementException`.

`removeLast()`

Removes and returns the back element.

```
Deque<Integer> deque = new ArrayDeque<>();

deque.addLast(10);
deque.addLast(20);
deque.addLast(30);

int value = deque.removeLast();

System.out.println(value); // 30
System.out.println(deque); // [10, 20]
```

`pollFirst()`

Removes and returns the front element.

However, if the Deque is empty, it returns `null`.

```
Deque<Integer> deque = new ArrayDeque<>();

deque.addLast(10);
deque.addLast(20);

System.out.println(deque.pollFirst()); // 10
System.out.println(deque.pollFirst()); // 20
System.out.println(deque.pollFirst()); // null
```

`pollLast()`

Same as `pollFirst()`, but removes from the back.

```
Deque<Integer> deque = new ArrayDeque<>();

deque.addLast(10);
deque.addLast(20);
deque.addLast(30);

System.out.println(deque.pollLast()); // 30
System.out.println(deque.pollLast()); // 20
```

`remove()`**&#x20;and&#x20;**`poll()`

These are Queue methods inherited by Deque.

They are simply aliases:

```
remove() == removeFirst()
poll()   == pollFirst()
```

They both operate on the FRONT.

### **When should you use remove versus poll?**

This is an important practical distinction.

Suppose you are processing a Queue until there are no more elements.

Using `remove()`:

```
while (!queue.isEmpty()) {
    int value = queue.remove();
    process(value);
}
```

Using `poll()`:

```
Integer value;

while ((value = queue.poll()) != null) {
    process(value);
}
```

Both work.

But `poll()` makes the empty case part of the normal flow instead of relying on an exception.

My recommendation:

- Use `poll()` when an empty queue is a normal condition.
- Use `remove()` when an empty queue indicates an unexpected programming situation.

For Stack:

- `pop()` removes the front and throws if empty.
- `removeFirst()` does the same thing.
- There is no `pollStack()` method, but you can use `pollFirst()` for a non-throwing removal.

For most algorithm problems, `pollFirst()` is particularly useful when you want a nullable result.

### **6.3 Examination methods (without removal)**

Sometimes you just want to look at an element without modifying the Deque.

These methods are called peek/get methods.

| Method        | Examines | If empty         |
| ------------- | -------- | ---------------- |
| `getFirst()`  | Front    | Throws exception |
| `getLast()`   | Back     | Throws exception |
| `peekFirst()` | Front    | Returns `null`   |
| `peekLast()`  | Back     | Returns `null`   |
| `element()`   | Front    | Throws exception |
| `peek()`      | Front    | Returns `null`   |

`getFirst()`

```
Deque<Integer> deque = new ArrayDeque<>();

deque.addLast(10);
deque.addLast(20);

System.out.println(deque.getFirst()); // 10

// Deque is unchanged: [10, 20]
```

`getLast()`

```
System.out.println(deque.getLast()); // 20
```

`peekFirst()`

```
System.out.println(deque.peekFirst()); // 10
```

`peekLast()`

```
System.out.println(deque.peekLast()); // 20
```

Neither `peekFirst()` nor `peekLast()` removes anything.

`element()`**&#x20;and&#x20;**`peek()`

These are Queue aliases:

```
element() == getFirst()
peek()    == peekFirst()
```

This is especially important because `peek()` is used in both Stack and Queue terminology.

Why does the same method work for both?

Because in the Java convention:

- Stack top is the FRONT.
- Queue head is the FRONT.

So both use `peek()` to examine the front element.

For Stack:

```
stack.push(10);
stack.push(20);

System.out.println(stack.peek()); // 20
```

For Queue:

```
queue.offer(10);
queue.offer(20);

System.out.println(queue.peek()); // 10
```

Same method, but different results because of how the elements were inserted.

## **7. Other useful Deque methods**

The methods above cover normal Stack and Queue operations. There are several other methods worth understanding.

### **7.1&#x20;**`removeFirstOccurrence(e)`

Removes the first matching element when searching from the front.

Suppose:

```
FRONT                         BACK
  v                             v
[10] [20] [30] [20] [40]
```

Execute:

```
deque.removeFirstOccurrence(20);
```

Result:

```
[10] [30] [20] [40]
```

Only the first `20` is removed.

It returns:

- `true` if an element was removed.
- `false` if the element was not found.

### **7.2&#x20;**`removeLastOccurrence(e)`

Removes the last matching element when searching from the front.

Starting with:

```
[10] [20] [30] [20] [40]
```

Execute:

```
deque.removeLastOccurrence(20);
```

Result:

```
[10] [20] [30] [40]
```

The second `20` is removed.

### **7.3&#x20;**`remove(Object o)`

This one is slightly confusing because of method overloading.

There are two different methods:

```
remove()
remove(Object o)
```

They do completely different things.

```
deque.remove();
```

Removes and returns the FRONT element. Throws an exception if empty.

```
deque.remove(20);
```

Removes the first occurrence of the value `20`. Returns `true` or `false`.

The second operation is equivalent to:

```
deque.removeFirstOccurrence(20);
```

Remember this distinction.

### **7.4&#x20;**`contains(Object o)`

Checks whether an element exists.

```
Deque<Integer> deque = new ArrayDeque<>();

deque.addLast(10);
deque.addLast(20);
deque.addLast(30);

System.out.println(deque.contains(20)); // true
System.out.println(deque.contains(50)); // false
```

It does not modify the Deque.

### **7.5&#x20;**`iterator()`

Iterates from FRONT to BACK.

```
Deque<Integer> deque = new ArrayDeque<>();

deque.addLast(10);
deque.addLast(20);
deque.addLast(30);

for (int value : deque) {
    System.out.println(value);
}
```

Output:

```
10
20
30
```

### **7.6&#x20;**`descendingIterator()`

Iterates from BACK to FRONT.

```
Iterator<Integer> iterator = deque.descendingIterator();

while (iterator.hasNext()) {
    System.out.println(iterator.next());
}
```

Output:

```
30
20
10
```

This is particularly useful when you want to traverse the Deque in reverse order without changing its contents.

### **7.7&#x20;**`addAll(Collection c)`

Adds every element from another collection to the BACK, preserving the source collection's iteration order.

```
Deque<Integer> deque = new ArrayDeque<>();

List<Integer> numbers = List.of(10, 20, 30);

deque.addAll(numbers);

System.out.println(deque);
// [10, 20, 30]
```

### **7.8&#x20;**`size()`**&#x20;and&#x20;**`isEmpty()`

These are inherited from `Collection`.

```
deque.size();     // Number of elements
deque.isEmpty();  // Whether empty
```

Prefer:

```
while (!deque.isEmpty()) {
    // Process elements
}
```

when you simply need to check whether elements exist.

### **7.9&#x20;**`clear()`

Removes everything.

```
deque.clear();
```

After this, the Deque is empty.

## **8. Latest Java methods: What changed in modern Java?**

I checked the Java 27 API documentation, rather than relying on older tutorials.

There is an important evolution here.

### **Java 21 introduced Sequenced Collections**

Before Java 21, collections such as `List` and `Deque` had their own APIs for dealing with the beginning and end.

Java 21 introduced the `SequencedCollection` interface to provide a consistent abstraction for collections that have a defined encounter order.

`Deque` now extends:

```
public interface Deque<E>
        extends Queue<E>, SequencedCollection<E>
```

This relationship is still present in Java 27.&#x20;

[image](https://www.google.com/s2/favicons?domain=https://docs.oracle.com\&sz=32)

docs.oracle.com+1



One useful addition from this evolution is:

`reversed()`

This returns a reverse-ordered view of the Deque.

Example:

```
Deque<Integer> deque = new ArrayDeque<>();

deque.addLast(10);
deque.addLast(20);
deque.addLast(30);

System.out.println(deque);
// [10, 20, 30]

Deque<Integer> reversed = deque.reversed();

System.out.println(reversed);
// [30, 20, 10]
```

Important: This is a **view**, not an independent copy.

That means changes made through the reversed view are reflected in the original Deque.

For example:

```
Deque<Integer> deque = new ArrayDeque<>(
    List.of(10, 20, 30)
);

Deque<Integer> reversed = deque.reversed();

reversed.addFirst(40);

System.out.println(deque);
// [10, 20, 30, 40]

System.out.println(reversed);
// [40, 30, 20, 10]
```

Why?

The reversed view sees the original BACK as its FRONT.

Therefore:

```
reversed.addFirst(40);
```

is effectively inserting at the original Deque's back.

The relationship works in both directions.

The method has been available since Java 21.&#x20;

[image](https://www.google.com/s2/favicons?domain=https://docs.oracle.com\&sz=32)

docs.oracle.com



### **Is there anything else new that you need for Stack and Queue?**

No special new Stack or Queue methods are necessary.

The core methods remain:

```
addFirst()
addLast()

offerFirst()
offerLast()

removeFirst()
removeLast()

pollFirst()
pollLast()

getFirst()
getLast()

peekFirst()
peekLast()

push()
pop()
peek()
```

The modern APIs still follow exactly the same front/back rules.

**My recommendation:** Learn the traditional Deque operations thoroughly, and understand `reversed()` as an additional Java 21+ feature. You don't need to change your normal Stack or Queue code to use the newer API.

## **9. Which Deque implementation should you use?**

This is another important practical question.

`Deque` is an interface. You cannot instantiate it directly.

Java provides multiple implementations:

| Implementation          | Internal structure                      | Typical use                                   |
| ----------------------- | --------------------------------------- | --------------------------------------------- |
| `ArrayDeque`            | Resizable circular array                | General-purpose Stack and Queue               |
| `LinkedList`            | Doubly linked list                      | When linked-list functionality is also needed |
| `ConcurrentLinkedDeque` | Concurrent linked structure             | Non-blocking multi-threaded access            |
| `LinkedBlockingDeque`   | Linked structure with optional capacity | Blocking producer-consumer scenarios          |

Let's understand the most important ones.

### **9.1 ArrayDeque — recommended default**

```
Deque<Integer> deque = new ArrayDeque<>();
```

Internally, `ArrayDeque` uses a resizable circular array.

Conceptually:

```
          Underlying array

       +----+----+----+----+----+
       | 20 | 30 |    | 10 | 15 |
       +----+----+----+----+----+
```

The logical beginning and end can move around the underlying array.

It doesn't need to shift all elements every time you add something at the front or back.

When there is insufficient space, the internal array grows.

This gives `ArrayDeque` amortized constant-time performance for most endpoint operations.

Some operations, such as `contains()` and removing a particular occurrence, require linear time because the implementation needs to search for the element.&#x20;

[image](https://www.google.com/s2/favicons?domain=https://docs.oracle.com\&sz=32)

docs.oracle.com



**Advantages:**

- Fast insertion and removal at both ends.
- Better general-purpose choice than `LinkedList` for Stack and Queue use.
- No fixed capacity limit; grows as required.
- Low per-element overhead compared with linked nodes.
- Straightforward API.

**Limitations:**

- Not thread-safe.
- Does not allow `null`.
- Does not support indexed access.

For normal coding, interviews and algorithm problems, use this as your default.

### **9.2 LinkedList**

You can also do:

```
Deque<Integer> deque = new LinkedList<>();
```

`LinkedList` implements both `List` and `Deque`.

Internally, it is a doubly linked list.

Conceptually:

```
HEAD                                      TAIL

  |                                         |
  v                                         v
+------+      +------+      +------+      +------+
|  10  | <--> |  20  | <--> |  30  | <--> |  40  |
+------+      +------+      +------+      +------+
```

Each node maintains references to:

- Previous node.
- Next node.
- Stored element.

Insertion/removal at the ends is constant time because the linked list already maintains references to its ends.

However, each element requires an additional node object and references.

For typical Stack and Queue workloads, `ArrayDeque` is generally the better choice.

Java's own documentation describes `ArrayDeque` as likely faster than `Stack` for stack usage and `LinkedList` for queue usage.&#x20;

[image](https://www.google.com/s2/favicons?domain=https://docs.oracle.com\&sz=32)

docs.oracle.com



### **9.3 ConcurrentLinkedDeque**

What happens when multiple threads want to modify the same Deque?

`ArrayDeque` is not designed for concurrent access.

For a concurrent, non-blocking Deque, Java provides:

```
Deque<Integer> deque = new ConcurrentLinkedDeque<>();
```

It supports concurrent insertion and removal without requiring you to externally synchronize every operation.

Useful for multi-threaded applications where threads should not block waiting for the Deque to become non-empty or gain space.

### **9.4 LinkedBlockingDeque**

Suppose you have multiple producer threads creating jobs and multiple worker threads consuming them.

You might want:

- A maximum capacity.
- Producers to wait when the Deque is full.
- Consumers to wait when the Deque is empty.

Use:

```
BlockingDeque<Integer> deque =
    new LinkedBlockingDeque<>(100);
```

Example:

```
// Producer
deque.putLast(10);

// Consumer
Integer task = deque.takeFirst();
```

`putLast()` waits if the Deque is full.

`takeFirst()` waits if the Deque is empty.

This is useful for producer-consumer workflows.

These concurrency-oriented variants are not necessary for normal single-threaded Stack and Queue problems.

## **10. Important differences and common mistakes**

There are a few things that cause confusion even for experienced developers.

### **Mistake 1: Using&#x20;**`add()`**&#x20;for Stack insertion**

Consider:

```
Deque<Integer> stack = new ArrayDeque<>();

stack.add(10);
stack.add(20);
stack.add(30);

System.out.println(stack.pop());
```

Output:

```
10
```

Why?

Because `add()` inserts at the BACK, whereas `pop()` removes from the FRONT.

You have effectively inserted using Queue behavior and removed using Stack behavior.

This is not what you intended.

Correct:

```
stack.push(10);
stack.push(20);
stack.push(30);

System.out.println(stack.pop()); // 30
```

Or:

```
stack.addFirst(10);
stack.addFirst(20);
stack.addFirst(30);

System.out.println(stack.removeFirst()); // 30
```

**Rule: Be consistent about which end represents the Stack's top.**

### **Mistake 2: Thinking&#x20;**`peek()`**&#x20;is always the Stack top**

`peek()` always examines the FRONT.

It does not inherently know whether you're implementing a Stack or Queue.

Example:

```
Deque<Integer> stack = new ArrayDeque<>();

stack.push(10);
stack.push(20);
stack.push(30);

System.out.println(stack.peek()); // 30
```

Because Stack's top is the front.

Now:

```
Deque<Integer> queue = new ArrayDeque<>();

queue.offer(10);
queue.offer(20);
queue.offer(30);

System.out.println(queue.peek()); // 10
```

Because Queue's next element to process is the front.

Same method, different logical meaning.

### **Mistake 3: Confusing&#x20;**`pop()`**&#x20;and&#x20;**`poll()`

Both remove from the front, but they handle an empty Deque differently.

```
Deque<Integer> deque = new ArrayDeque<>();

deque.pop(); // NoSuchElementException
deque.poll(); // null
```

Remember:

| Method          | Empty behavior   |
| --------------- | ---------------- |
| `pop()`         | Throws exception |
| `removeFirst()` | Throws exception |
| `poll()`        | Returns null     |
| `pollFirst()`   | Returns null     |

### **Mistake 4: Assuming&#x20;**`removeLast()`**&#x20;is the same as&#x20;**`remove()`

It isn't.

```
remove()      // Removes FRONT
removeFirst() // Removes FRONT
removeLast()  // Removes BACK
```

Also remember the overloaded `remove(Object)` method, which removes a matching value rather than an endpoint element.

### **Mistake 5: Adding null elements**

Avoid this:

```
deque.addLast(null);
```

`ArrayDeque` prohibits null elements and throws `NullPointerException`.

This is intentional because methods such as `poll()` and `peek()` use `null` to indicate an empty Deque.

So you can safely write:

```
Integer value = deque.poll();

if (value == null) {
    System.out.println("Deque is empty");
}
```

This is one reason using `ArrayDeque` is convenient.&#x20;

[image](https://www.google.com/s2/favicons?domain=https://docs.oracle.com\&sz=32)

docs.oracle.com+1



## **11. Performance: Which operations are fast?**

For `ArrayDeque`:

| Operation                 | Time complexity |
| ------------------------- | --------------- |
| `addFirst()`              | Amortized O(1)  |
| `addLast()`               | Amortized O(1)  |
| `offerFirst()`            | Amortized O(1)  |
| `offerLast()`             | Amortized O(1)  |
| `removeFirst()`           | O(1)            |
| `removeLast()`            | O(1)            |
| `pollFirst()`             | O(1)            |
| `pollLast()`              | O(1)            |
| `peekFirst()`             | O(1)            |
| `peekLast()`              | O(1)            |
| `push()`                  | Amortized O(1)  |
| `pop()`                   | O(1)            |
| `contains()`              | O(n)            |
| `removeFirstOccurrence()` | O(n)            |
| `removeLastOccurrence()`  | O(n)            |
| `size()`                  | O(1)            |
| Full traversal            | O(n)            |

Why amortized O(1)?

Because occasionally the underlying array needs to grow and its elements need to be copied into a larger array.

That individual operation takes O(n), but across a large number of insertions, the average insertion cost remains O(1).

The Java API documents these endpoint operations as amortized constant time in general.&#x20;

[image](https://www.google.com/s2/favicons?domain=https://docs.oracle.com\&sz=32)

docs.oracle.com



## **12. Best way to write Stack and Queue in real Java code**

Here is how I recommend writing them.

### **Stack**

```
import java.util.ArrayDeque;
import java.util.Deque;

public class StackExample {

    public static void main(String[] args) {

        Deque<Integer> stack = new ArrayDeque<>();

        // Insert elements
        stack.push(10);
        stack.push(20);
        stack.push(30);

        // Examine the top
        System.out.println(stack.peek()); // 30

        // Remove elements
        System.out.println(stack.pop());  // 30
        System.out.println(stack.pop());  // 20

        // Check whether empty
        System.out.println(stack.isEmpty()); // false

        // Remaining: [10]
    }
}
```

### **Queue**

```
import java.util.ArrayDeque;
import java.util.Deque;

public class QueueExample {

    public static void main(String[] args) {

        Deque<Integer> queue = new ArrayDeque<>();

        // Enqueue
        queue.offer(10);
        queue.offer(20);
        queue.offer(30);

        // Examine the front
        System.out.println(queue.peek()); // 10

        // Dequeue
        System.out.println(queue.poll()); // 10
        System.out.println(queue.poll()); // 20

        // Check whether empty
        System.out.println(queue.isEmpty()); // false

        // Remaining: [30]
    }
}
```

Notice that both use the exact same implementation:

```
new ArrayDeque<>()
```

Only the operations we choose determine whether it behaves like a Stack or Queue.

### **Should we declare the variable as&#x20;**`Deque`**&#x20;or&#x20;**`Queue`**?**

Both are valid, depending on what functionality you need.

For a Stack:

```
Deque<Integer> stack = new ArrayDeque<>();
```

For a Queue, there are two reasonable choices:

```
Queue<Integer> queue = new ArrayDeque<>();
```

Or:

```
Deque<Integer> queue = new ArrayDeque<>();
```

Use `Queue` when you only need normal FIFO operations.

Use `Deque` when you need access to both ends, or might need double-ended operations.

For algorithm problems, I generally prefer `Deque` because it exposes all the necessary Stack and Queue operations.

## **13. When are both ends useful? (An important algorithm example)**

So far, we've used one end for Stack and opposite ends for Queue.

But Deque becomes particularly useful when you need to work with both ends dynamically.

Consider the **Sliding Window Maximum** problem.

Given:

```
[1, 3, -1, -3, 5, 3, 6, 7]
```

Find the maximum element in every window of size 3.

The windows are:

```
[1,  3, -1] -> 3
[3, -1, -3] -> 3
[-1, -3, 5] -> 5
[-3,  5,  3] -> 5
[5,  3,  6] -> 6
[3,  6,  7] -> 7
```

The optimal solution uses a **monotonic Deque**.

The idea:

- Remove outdated indices from the FRONT.
- Remove smaller elements from the BACK.
- Keep the largest candidate at the FRONT.

The key operations are:

```
deque.pollFirst();
deque.pollLast();

deque.peekFirst();
deque.peekLast();

deque.offerLast(index);
```

This is one of the most important applications of Deque in algorithm interviews.

The interesting part is that we're not strictly implementing either a Stack or a Queue anymore. We are using the ability to manipulate both ends to maintain a useful ordering.

This is why understanding the actual Deque operations is more valuable than only memorizing Stack and Queue mappings.

## **14. Should you use Java's&#x20;**`Stack`**&#x20;class?**

Java provides an old class called `Stack`.

```
Stack<Integer> stack = new Stack<>();
```

It supports:

```
push()
pop()
peek()
empty()
search()
```

However, **prefer&#x20;**`Deque`**&#x20;with&#x20;**`ArrayDeque`**&#x20;instead.**

Why?

`Stack` extends `Vector`, which is a general-purpose resizable list. It exposes list operations that aren't really necessary for a Stack.

`Deque` provides a more consistent abstraction for Stack operations and is the recommended replacement in Java's documentation. `ArrayDeque` is also likely to be faster for Stack usage.&#x20;

[image](https://www.google.com/s2/favicons?domain=https://docs.oracle.com\&sz=32)

docs.oracle.com+1



One important clarification: `Stack` is a legacy class, but that does not mean it has been deprecated.

Use:

```
Deque<Integer> stack = new ArrayDeque<>();
```

instead of:

```
Stack<Integer> stack = new Stack<>();
```

## **15. Quick reference: All the important methods together**

This is the reference table I'd suggest keeping handy while learning and implementing algorithms.

| Purpose                             | Front           | Back           |
| ----------------------------------- | --------------- | -------------- |
| Insert (throws on capacity failure) | `addFirst()`    | `addLast()`    |
| Insert (returns success/failure)    | `offerFirst()`  | `offerLast()`  |
| Remove (throws if empty)            | `removeFirst()` | `removeLast()` |
| Remove (returns null if empty)      | `pollFirst()`   | `pollLast()`   |
| Examine (throws if empty)           | `getFirst()`    | `getLast()`    |
| Examine (returns null if empty)     | `peekFirst()`   | `peekLast()`   |

And the alias mapping:

| Queue methods | Equivalent Deque methods |
| ------------- | ------------------------ |
| `add(e)`      | `addLast(e)`             |
| `offer(e)`    | `offerLast(e)`           |
| `remove()`    | `removeFirst()`          |
| `poll()`      | `pollFirst()`            |
| `element()`   | `getFirst()`             |
| `peek()`      | `peekFirst()`            |

| Stack methods | Equivalent Deque methods |
| ------------- | ------------------------ |
| `push(e)`     | `addFirst(e)`            |
| `pop()`       | `removeFirst()`          |
| `peek()`      | `peekFirst()`            |

These mappings are specified directly in the Java 27 Deque API.&#x20;

[image](https://www.google.com/s2/favicons?domain=https://docs.oracle.com\&sz=32)

docs.oracle.com



## **16. Final mental model**

There are only three rules you really need to understand:

**Rule 1: Stack**

```
Insert at FRONT.
Remove from FRONT.

push() -> addFirst()
pop()  -> removeFirst()
peek() -> peekFirst()
```

**Rule 2: Queue**

```
Insert at BACK.
Remove from FRONT.

offer() -> offerLast()
poll()  -> pollFirst()
peek()  -> peekFirst()
```

**Rule 3: Deque**

You have complete control over both ends.

```
addFirst()       addLast()
    |               |
    v               v
+------+----------+------+
| FRONT| ELEMENTS | BACK |
+------+----------+------+
    ^               ^
    |               |
removeFirst()    removeLast()
```

You can implement Stack, Queue, or more advanced algorithms by choosing the appropriate operations.

**My recommended default for Java development and coding interviews:**

```
// Stack
Deque<Integer> stack = new ArrayDeque<>();

// Queue
Deque<Integer> queue = new ArrayDeque<>();

// Double-ended operations
Deque<Integer> deque = new ArrayDeque<>();
```

Once you understand these three patterns, you should be comfortable using Deque in DFS, BFS, monotonic Stack/Deque problems, sliding windows, and other algorithmic problems.

**One final tip:** Don't memorize method names independently. Whenever you see a method, ask yourself two questions:

1. Which end does it operate on?
2. Does it insert, remove, or just examine?

That is enough to understand practically the entire Deque API.











# **Iteration in Java Stack and Queue — Complete Guide**

There is an important distinction to understand:

**Iterating through a Stack or Queue is different from removing elements from it.**

You can traverse all elements and leave the data structure unchanged, or you can repeatedly remove elements until it becomes empty.

Also, the order in which iteration happens depends on the implementation and how you inserted the elements.

Let's understand all of this with examples.

# **1. How does iteration actually work?**

Java's `Deque`, `Queue`, `Stack`, and other collection classes implement `Iterable` (directly or through their parent interfaces).

This means you can use:

1. Enhanced `for` loop (`for-each`).
2. `Iterator`.
3. `forEach()`.
4. Streams.
5. `toArray()`.

The most important one to understand is `Iterator`.

Consider:

```
Deque<Integer> deque = new ArrayDeque<>();

deque.addLast(10);
deque.addLast(20);
deque.addLast(30);
```

Our Deque looks like:

```
FRONT                         BACK
  v                             v
[10]          [20]            [30]
```

Now execute:

```
Iterator<Integer> iterator = deque.iterator();

while (iterator.hasNext()) {
    System.out.println(iterator.next());
}
```

Output:

```
10
20
30
```

### **What is happening internally?**

Think of an Iterator as a cursor that remembers where you are in the traversal.

Initially:

```
Iterator cursor
      |
      v
[10] [20] [30]
```

Call:

```
iterator.next();
```

Returns `10` and advances the cursor.

```
      Iterator cursor
             |
             v
[10]       [20] [30]
```

Call it again:

```
iterator.next();
```

Returns `20`.

And again:

```
iterator.next();
```

Returns `30`.

Finally:

```
iterator.hasNext();
```

Returns `false`.

The important point:

`next()`**&#x20;does not remove the element from the Deque. It only moves the iterator forward.**

After iteration:

```
System.out.println(deque);

// [10, 20, 30]
```

The original Deque remains unchanged.

## **2. All ways to iterate through a Deque**

Let's go through the different approaches.

### **Approach 1: For-each loop (recommended for normal traversal)**

```
Deque<Integer> deque = new ArrayDeque<>();

deque.addLast(10);
deque.addLast(20);
deque.addLast(30);

for (Integer value : deque) {
    System.out.println(value);
}
```

Output:

```
10
20
30
```

This is the simplest and most readable approach.

Internally, the enhanced `for` loop uses an Iterator.

It is conceptually equivalent to:

```
for (Iterator<Integer> iterator = deque.iterator();
     iterator.hasNext();) {

    Integer value = iterator.next();

    System.out.println(value);
}
```

Use for-each when:

- You want to read all elements.
- You want to process all elements.
- You don't need manual control over the iterator.

### **Approach 2: Explicit Iterator**

```
Iterator<Integer> iterator = deque.iterator();

while (iterator.hasNext()) {

    Integer value = iterator.next();

    System.out.println(value);
}
```

Use this when you need more control over iteration.

For example, suppose you want to remove specific elements while iterating.

You can use:

```
Deque<Integer> deque = new ArrayDeque<>(
    List.of(10, 20, 30, 40, 50)
);

Iterator<Integer> iterator = deque.iterator();

while (iterator.hasNext()) {

    Integer value = iterator.next();

    if (value % 20 == 0) {
        iterator.remove();
    }
}

System.out.println(deque);
```

Output:

```
[10, 30, 50]
```

Notice:

```
iterator.remove();
```

Removes the last element returned by `next()`.

This is the proper way to remove elements during iteration using an Iterator.

### **Approach 3:&#x20;**`descendingIterator()`

This is particularly interesting for Deque.

Normal iteration:

```
Iterator<Integer> iterator = deque.iterator();
```

Traverses:

```
FRONT                         BACK
  v                             v
[10]           [20]           [30]

  ---------------------------->
          Iteration order

          10 -> 20 -> 30
```

But you can iterate in the opposite direction:

```
Iterator<Integer> iterator = deque.descendingIterator();

while (iterator.hasNext()) {
    System.out.println(iterator.next());
}
```

Output:

```
30
20
10
```

This is useful when:

- You want to traverse from the back to the front.
- You want reverse traversal without modifying the Deque.
- You want to inspect Stack elements from bottom to top.

**Important:** `descendingIterator()` is available on `Deque`, not on the general `Queue` interface.

### **Approach 4:&#x20;**`forEach()`

You can also use the `forEach()` method inherited from `Iterable`.

```
deque.forEach(value -> {
    System.out.println(value);
});
```

Or even:

```
deque.forEach(System.out::println);
```

This is useful for simple processing.

### **Approach 5: Streams**

Because Deque is a Collection, you can use Java Streams.

```
deque.stream()
     .forEach(System.out::println);
```

You can also filter and transform elements:

```
deque.stream()
     .filter(value -> value > 20)
     .forEach(System.out::println);
```

Output:

```
30
40
50
```

Streams don't remove the elements from the original Deque.

### **Approach 6: Convert to an array**

```
Object[] array = deque.toArray();

for (Object value : array) {
    System.out.println(value);
}
```

Or use a typed array:

```
Integer[] array = deque.toArray(new Integer[0]);
```

This is useful when you need an array representation, but normally you don't need to convert a Deque just to iterate.

### **Approach 7: Java 21+&#x20;**`reversed()`

Java 21 introduced the Sequenced Collections API, including `reversed()`.

You can write:

```
deque.reversed().forEach(System.out::println);
```

This traverses elements in reverse encounter order.

Important: `reversed()` returns a reverse-ordered view, not an independent copy. Changes through the view are reflected in the original collection.&#x20;

[image](https://www.google.com/s2/favicons?domain=https://cr.openjdk.org\&sz=32)

OpenJDK+1



# **3. Iteration in Stack — All approaches**

Let's use the recommended Stack implementation.

```
Deque<Integer> stack = new ArrayDeque<>();

stack.push(10);
stack.push(20);
stack.push(30);
```

Remember that `push()` inserts at the FRONT.

Therefore:

```
             TOP (FRONT)
                  |
                  v
               [30]
               [20]
               [10]
                  |
                  v
              BOTTOM (BACK)
```

The internal encounter order is:

```
[30, 20, 10]
```

This is important because `ArrayDeque`'s normal Iterator traverses from first (head) to last (tail). That is also the order in which elements would be popped.&#x20;

[image](https://www.google.com/s2/favicons?domain=https://download.java.net\&sz=32)

download.java.net



## **3.1 For-each: Top to Bottom**

```
for (Integer value : stack) {
    System.out.println(value);
}
```

Output:

```
30
20
10
```

This is probably the most useful way to inspect a Stack without modifying it.

## **3.2 Iterator: Top to Bottom**

```
Iterator<Integer> iterator = stack.iterator();

while (iterator.hasNext()) {
    System.out.println(iterator.next());
}
```

Output:

```
30
20
10
```

Exactly the same order as for-each.

## **3.3 Descending Iterator: Bottom to Top**

```
Iterator<Integer> iterator = stack.descendingIterator();

while (iterator.hasNext()) {
    System.out.println(iterator.next());
}
```

Output:

```
10
20
30
```

This is the opposite traversal direction.

## **3.4 While loop with&#x20;**`pop()`**: Top to Bottom, but destructive**

This is a very important pattern.

```
while (!stack.isEmpty()) {

    Integer value = stack.pop();

    System.out.println(value);
}
```

Output:

```
30
20
10
```

But the difference is:

**This actually removes the elements from the Stack.**

After this:

```
System.out.println(stack.isEmpty()); // true
```

Use this when you actually want to process and consume every Stack element.

For example:

- Processing pending operations.
- Backtracking through stored states.
- Undoing operations.
- DFS traversal.

### **What happens if I want to iterate but preserve the Stack?**

Make a copy.

```
Deque<Integer> stack = new ArrayDeque<>();

stack.push(10);
stack.push(20);
stack.push(30);

// Copy the stack
Deque<Integer> copy = new ArrayDeque<>(stack);

// Pop from the copy
while (!copy.isEmpty()) {

    System.out.println(copy.pop());
}
```

Output:

```
30
20
10
```

Original Stack remains:

```
[30, 20, 10]
```

This is useful when you need to process items in pop order but preserve the original Stack.

# **4. Iteration in Queue — All approaches**

Now consider a normal FIFO Queue.

```
Queue<Integer> queue = new ArrayDeque<>();

queue.offer(10);
queue.offer(20);
queue.offer(30);
```

The Queue looks like:

```
FRONT                         BACK
  v                             v
[10]           [20]           [30]
  |
  Next to be processed
```

## **4.1 For-each: Front to Back**

```
for (Integer value : queue) {
    System.out.println(value);
}
```

Output:

```
10
20
30
```

This is the normal FIFO iteration order for `ArrayDeque`.

## **4.2 Iterator: Front to Back**

```
Iterator<Integer> iterator = queue.iterator();

while (iterator.hasNext()) {
    System.out.println(iterator.next());
}
```

Output:

```
10
20
30
```

Same result.

## **4.3 While loop with&#x20;**`poll()`**: Front to Back, destructive**

```
while (!queue.isEmpty()) {

    Integer value = queue.poll();

    System.out.println(value);
}
```

Output:

```
10
20
30
```

This is different from normal iteration because `poll()` removes the front element.

After the loop, the Queue is empty.

This pattern is extremely common in BFS (Breadth-First Search).

For example:

```
Queue<Integer> queue = new ArrayDeque<>();

queue.offer(1);

while (!queue.isEmpty()) {

    Integer current = queue.poll();

    System.out.println(current);

    // Add neighboring nodes
}
```

## **4.4 Can we iterate Queue backwards?**

The `Queue` interface itself doesn't provide `descendingIterator()`.

However, you can declare your Queue as a `Deque`:

```
Deque<Integer> queue = new ArrayDeque<>();

queue.offerLast(10);
queue.offerLast(20);
queue.offerLast(30);
```

Then:

```
Iterator<Integer> iterator = queue.descendingIterator();

while (iterator.hasNext()) {
    System.out.println(iterator.next());
}
```

Output:

```
30
20
10
```

Alternatively, on Java 21+:

```
queue.reversed().forEach(System.out::println);
```

## **4.5 Preserve Queue while processing in dequeue order**

You don't need a copy if you use a normal iterator:

```
for (Integer value : queue) {
    process(value);
}
```

But suppose you specifically want to use `poll()` and preserve the original:

```
Queue<Integer> copy = new ArrayDeque<>(queue);

while (!copy.isEmpty()) {
    Integer value = copy.poll();
    process(value);
}
```

Original Queue remains unchanged.

# **5. Every major implementation of Stack in Java**

Now let's look at the different concrete implementations you can use.

There isn't a separate `Stack` interface in the Java Collections Framework. We generally use `Deque` for Stack behavior.

Here are the important implementations.

## **5.1 ArrayDeque (recommended)**

```
Deque<Integer> stack = new ArrayDeque<>();
```

Full example:

```
Deque<Integer> stack = new ArrayDeque<>();

// Push
stack.push(10);
stack.push(20);
stack.push(30);

// Peek
System.out.println(stack.peek()); // 30

// Iterate: top to bottom
for (Integer value : stack) {
    System.out.println(value);
}

// Reverse iterate: bottom to top
Iterator<Integer> iterator = stack.descendingIterator();

while (iterator.hasNext()) {
    System.out.println(iterator.next());
}

// Pop
System.out.println(stack.pop()); // 30
```

Iteration behavior:

| Operation              | Order                          |
| ---------------------- | ------------------------------ |
| `for-each`             | Top → Bottom                   |
| `iterator()`           | Top → Bottom                   |
| `descendingIterator()` | Bottom → Top                   |
| Repeated `pop()`       | Top → Bottom, removes elements |

This should be your default Stack implementation.

## **5.2 LinkedList**

`LinkedList` also implements `Deque`, so the exact same Stack operations work.

```
Deque<Integer> stack = new LinkedList<>();

stack.push(10);
stack.push(20);
stack.push(30);
```

Iteration:

```
for (Integer value : stack) {
    System.out.println(value);
}
```

Output:

```
30
20
10
```

Reverse iteration:

```
Iterator<Integer> iterator = stack.descendingIterator();

while (iterator.hasNext()) {
    System.out.println(iterator.next());
}
```

Output:

```
10
20
30
```

There is no difference in the logical iteration order compared with `ArrayDeque`.

The difference is the underlying implementation:

- `ArrayDeque` uses a resizable circular array.
- `LinkedList` uses a doubly linked list.

For Stack usage, prefer `ArrayDeque` in normal applications.

## **5.3 Stack (legacy Java class)**

Java also provides:

```
Stack<Integer> stack = new Stack<>();
```

This is an older implementation that extends `Vector`.

The important difference is its iteration behavior.

```
Stack<Integer> stack = new Stack<>();

stack.push(10);
stack.push(20);
stack.push(30);
```

The logical Stack looks like:

```
TOP
 |
 v
[30]
[20]
[10]
```

However, a normal iterator traverses the underlying Vector in its list order.

That means:

```
for (Integer value : stack) {
    System.out.println(value);
}
```

Output:

```
10
20
30
```

Notice that this is **Bottom to Top**, not Top to Bottom!

Why?

Because `Stack` adds new elements at the end of its underlying Vector.

The last element is the top of the Stack, but normal Vector iteration starts at the first element.

The class documentation recommends `Deque` implementations instead of `Stack`.&#x20;

[image](https://www.google.com/s2/favicons?domain=https://download.java.net\&sz=32)

download.java.net+1



### **How to iterate Stack from Top to Bottom?**

There are two approaches.

**Approach A: Reverse index traversal**

```
for (int i = stack.size() - 1; i >= 0; i--) {

    System.out.println(stack.get(i));
}
```

Output:

```
30
20
10
```

**Approach B: ListIterator**

Because `Stack` extends `Vector`, it supports `ListIterator`.

```
ListIterator<Integer> iterator =
        stack.listIterator(stack.size());

while (iterator.hasPrevious()) {

    System.out.println(iterator.previous());
}
```

Output:

```
30
20
10
```

This is the proper bidirectional iteration mechanism for this legacy class.

Don't confuse this with `descendingIterator()`: `Stack` does not implement `Deque`, so it doesn't have that method.

## **5.4 ConcurrentLinkedDeque**

For multi-threaded applications, there is:

```
Deque<Integer> stack = new ConcurrentLinkedDeque<>();
```

Usage:

```
stack.push(10);
stack.push(20);
stack.push(30);
```

Iteration:

```
for (Integer value : stack) {
    System.out.println(value);
}
```

Normally, it traverses from the front to the back, meaning top to bottom for this Stack arrangement.

The important distinction is that its iterator is **weakly consistent**.

This means other threads can modify the Deque while you're iterating. The iterator won't throw `ConcurrentModificationException` just because of those concurrent changes, but the traversal isn't a frozen snapshot.

## **5.5 LinkedBlockingDeque**

For multi-threaded applications that need blocking and optionally bounded capacity:

```
BlockingDeque<Integer> stack =
        new LinkedBlockingDeque<>(100);
```

Usage:

```
stack.push(10);
stack.push(20);
stack.push(30);
```

Iteration:

```
for (Integer value : stack) {
    System.out.println(value);
}
```

Output for the elements above:

```
30
20
10
```

Reverse iteration:

```
stack.descendingIterator();
```

It supports both ends, blocking operations and Stack-style operations. Its iterator is weakly consistent.&#x20;

[image](https://www.google.com/s2/favicons?domain=https://download.java.net\&sz=32)

download.java.net+1



### **Stack implementation comparison**

| Implementation                         | Iteration order with normal iteration | When to use                               |
| -------------------------------------- | ------------------------------------- | ----------------------------------------- |
| `ArrayDeque` using `push()`            | Top → Bottom                          | Default choice                            |
| `LinkedList` using `push()`            | Top → Bottom                          | When linked-list features are also needed |
| `Stack`                                | Bottom → Top                          | Legacy code                               |
| `ConcurrentLinkedDeque` using `push()` | Top → Bottom                          | Concurrent non-blocking access            |
| `LinkedBlockingDeque` using `push()`   | Top → Bottom                          | Blocking, optionally bounded use          |

# **6. Every major implementation of Queue in Java**

Java provides several Queue implementations.

They are not all the same. Some follow FIFO, some prioritize elements, and some are designed for concurrent processing.

Let's go through them.

## **6.1 ArrayDeque — recommended general-purpose Queue**

```
Queue<Integer> queue = new ArrayDeque<>();

queue.offer(10);
queue.offer(20);
queue.offer(30);
```

Iteration:

```
for (Integer value : queue) {
    System.out.println(value);
}
```

Output:

```
10
20
30
```

This is FIFO order.

You can also declare it as a Deque:

```
Deque<Integer> queue = new ArrayDeque<>();
```

This gives you both ends:

```
queue.offerLast(10);
queue.offerLast(20);
queue.offerLast(30);

queue.iterator();           // Front -> Back
queue.descendingIterator(); // Back -> Front
```

Use `ArrayDeque` for most normal FIFO Queue requirements.

## **6.2 LinkedList**

```
Queue<Integer> queue = new LinkedList<>();

queue.offer(10);
queue.offer(20);
queue.offer(30);
```

Iteration:

```
for (Integer value : queue) {
    System.out.println(value);
}
```

Output:

```
10
20
30
```

The iterator traverses from the first node to the last node.

Since `LinkedList` also implements `Deque`, you can declare it as:

```
Deque<Integer> queue = new LinkedList<>();
```

Then use:

```
queue.descendingIterator();
```

to traverse backwards.

## **6.3 PriorityQueue**

This is where you need to be careful.

A `PriorityQueue` does not follow normal FIFO behavior.

For example:

```
Queue<Integer> queue = new PriorityQueue<>();

queue.offer(30);
queue.offer(10);
queue.offer(20);
queue.offer(5);
```

The smallest element has the highest priority by default.

So:

```
System.out.println(queue.peek());
```

Output:

```
5
```

You might expect:

```
for (Integer value : queue) {
    System.out.println(value);
}
```

to produce:

```
5
10
20
30
```

But **this is not guaranteed!**

Its Iterator does not guarantee any particular traversal order because the internal structure is a heap, not a sorted list.&#x20;

[image](https://www.google.com/s2/favicons?domain=https://download.java.net\&sz=32)

download.java.net



### **How to iterate in priority order?**

There are two approaches.

**Approach A: Repeatedly poll**

```
while (!queue.isEmpty()) {
    System.out.println(queue.poll());
}
```

Output:

```
5
10
20
30
```

But this empties your original PriorityQueue.

**Approach B: Make a copy (recommended if you want to preserve it)**

```
Queue<Integer> queue = new PriorityQueue<>();

queue.offer(30);
queue.offer(10);
queue.offer(20);
queue.offer(5);

// Copy preserves the PriorityQueue ordering configuration
Queue<Integer> copy = new PriorityQueue<>(queue);

while (!copy.isEmpty()) {
    System.out.println(copy.poll());
}
```

Output:

```
5
10
20
30
```

Original Queue is unchanged.

This is the important distinction:

| Operation         | PriorityQueue behavior               |
| ----------------- | ------------------------------------ |
| `iterator()`      | No guaranteed priority order         |
| `for-each`        | No guaranteed priority order         |
| `poll()`          | Returns the highest-priority element |
| Repeated `poll()` | Processes elements in priority order |

## **6.4 ArrayBlockingQueue**

This is a bounded, thread-safe FIFO Queue.

```
BlockingQueue<Integer> queue =
        new ArrayBlockingQueue<>(100);
```

Usage:

```
queue.offer(10);
queue.offer(20);
queue.offer(30);
```

Iteration:

```
for (Integer value : queue) {
    System.out.println(value);
}
```

Output:

```
10
20
30
```

It follows FIFO order.

Unlike `ArrayDeque`, it supports blocking methods:

```
queue.put(40);  // Waits if full

Integer value = queue.take(); // Waits if empty
```

Its iterator does not remove elements.

This is useful for producer-consumer applications.

## **6.5 LinkedBlockingQueue**

Another common FIFO blocking Queue.

```
BlockingQueue<Integer> queue =
        new LinkedBlockingQueue<>(100);
```

Usage:

```
queue.offer(10);
queue.offer(20);
queue.offer(30);
```

Iteration:

```
for (Integer value : queue) {
    System.out.println(value);
}
```

Output:

```
10
20
30
```

It traverses from head to tail, just like normal FIFO processing. Its iterator is weakly consistent.&#x20;

[image](https://www.google.com/s2/favicons?domain=https://download.java.net\&sz=32)

download.java.net



## **6.6 ConcurrentLinkedQueue**

For concurrent, non-blocking FIFO processing:

```
Queue<Integer> queue = new ConcurrentLinkedQueue<>();

queue.offer(10);
queue.offer(20);
queue.offer(30);
```

Iteration:

```
for (Integer value : queue) {
    System.out.println(value);
}
```

Output for these elements:

```
10
20
30
```

It supports concurrent modifications while iteration is happening.

Its iterator is weakly consistent, rather than fail-fast.&#x20;

[image](https://www.google.com/s2/favicons?domain=https://download.java.net\&sz=32)

download.java.net+1



## **6.7 PriorityBlockingQueue**

This is the concurrent equivalent of `PriorityQueue`.

```
BlockingQueue<Integer> queue =
        new PriorityBlockingQueue<>();

queue.offer(30);
queue.offer(10);
queue.offer(20);
queue.offer(5);
```

Important:

```
for (Integer value : queue) {
    System.out.println(value);
}
```

Does not guarantee priority ordering.

To process in priority order:

```
while (!queue.isEmpty()) {
    System.out.println(queue.poll());
}
```

But this removes elements.

To preserve the original, create a copy and repeatedly poll that copy.

## **6.8 Other important Queue implementations**

Java also has a few specialized Queue implementations.

| Implementation          | Purpose                                                          | Iteration considerations                   |
| ----------------------- | ---------------------------------------------------------------- | ------------------------------------------ |
| `DelayQueue`            | Retrieves elements only after their delay expires                | Don't assume iterator is sorted by expiry  |
| `SynchronousQueue`      | Direct handoff between producer and consumer; stores no elements | Iterator is always empty                   |
| `LinkedTransferQueue`   | Concurrent producer-consumer and transfer operations             | Iterates over currently available elements |
| `LinkedBlockingDeque`   | Bounded or unbounded blocking double-ended Queue                 | Head to tail                               |
| `ConcurrentLinkedDeque` | Concurrent double-ended Queue                                    | Head to tail                               |

The concurrency package provides these different implementations for producer-consumer, messaging, scheduling and other workflows.&#x20;

[image](https://www.google.com/s2/favicons?domain=https://docs.oracle.com\&sz=32)

docs.oracle.com



### **Queue implementation comparison**

| Implementation          | Queue ordering | Normal iteration            |
| ----------------------- | -------------- | --------------------------- |
| `ArrayDeque`            | FIFO           | Front → Back                |
| `LinkedList`            | FIFO           | Front → Back                |
| `ArrayBlockingQueue`    | FIFO           | Front → Back                |
| `LinkedBlockingQueue`   | FIFO           | Front → Back                |
| `ConcurrentLinkedQueue` | FIFO           | Front → Back                |
| `PriorityQueue`         | Priority-based | No guaranteed order         |
| `PriorityBlockingQueue` | Priority-based | No guaranteed order         |
| `DelayQueue`            | Delay-based    | Don't assume priority order |
| `SynchronousQueue`      | Direct handoff | Empty iterator              |
| `LinkedTransferQueue`   | FIFO           | Encounter order             |

# **7. Important: Fail-fast vs Weakly Consistent Iterators**

This is an important concept when working with collections, especially in concurrent applications.

### **A. Fail-fast Iterator**

Consider:

```
Deque<Integer> deque = new ArrayDeque<>(
    List.of(10, 20, 30)
);

for (Integer value : deque) {

    if (value == 20) {
        deque.remove(value);
    }
}
```

This can throw:

```
ConcurrentModificationException
```

Why?

The Iterator is traversing the Deque, but you're directly modifying the underlying Deque while the Iterator is active.

`ArrayDeque` uses fail-fast iterators.

The correct approach is:

```
Iterator<Integer> iterator = deque.iterator();

while (iterator.hasNext()) {

    Integer value = iterator.next();

    if (value == 20) {
        iterator.remove();
    }
}
```

Now it works because the Iterator itself performs the removal.

Note that fail-fast behavior is best-effort. It is not a thread-safety guarantee.&#x20;

[image](https://www.google.com/s2/favicons?domain=https://download.java.net\&sz=32)

download.java.net



### **B. Weakly Consistent Iterator**

Concurrent collections such as:

- `ConcurrentLinkedQueue`
- `ConcurrentLinkedDeque`
- `LinkedBlockingQueue`
- `LinkedBlockingDeque`

provide weakly consistent iterators.

What does that mean?

Imagine:

```
Queue<Integer> queue = new ConcurrentLinkedQueue<>();

queue.offer(10);
queue.offer(20);
queue.offer(30);

Iterator<Integer> iterator = queue.iterator();
```

While iteration is happening, another thread inserts `40`.

A weakly consistent iterator:

- Does not throw `ConcurrentModificationException` because of concurrent modification.
- Can reflect some modifications made during iteration.
- Is not necessarily a snapshot of the collection at the moment iteration started.

This is useful in concurrent applications where you don't want iteration to fail just because another thread is modifying the collection.&#x20;

[image](https://www.google.com/s2/favicons?domain=https://docs.oracle.com\&sz=32)

docs.oracle.com+1



# **8. Complete practical cheat sheet**

Here is the reference I'd recommend keeping.

### **Stack using&#x20;**`Deque`

```
Deque<Integer> stack = new ArrayDeque<>();

stack.push(10);
stack.push(20);
stack.push(30);
```

| Requirement              | Code                         | Order        |
| ------------------------ | ---------------------------- | ------------ |
| Iterate without removing | `stack.forEach(...)`         | Top → Bottom |
| For-each                 | `for (int x : stack)`        | Top → Bottom |
| Iterator                 | `stack.iterator()`           | Top → Bottom |
| Reverse Iterator         | `stack.descendingIterator()` | Bottom → Top |
| Consume everything       | `stack.pop()` in a loop      | Top → Bottom |
| Copy and consume         | Copy + `pop()`               | Top → Bottom |
| Reverse view (Java 21+)  | `stack.reversed()`           | Bottom → Top |

### **Queue using&#x20;**`Deque`

```
Deque<Integer> queue = new ArrayDeque<>();

queue.offer(10);
queue.offer(20);
queue.offer(30);
```

| Requirement              | Code                         | Order        |
| ------------------------ | ---------------------------- | ------------ |
| Iterate without removing | `queue.forEach(...)`         | Front → Back |
| For-each                 | `for (int x : queue)`        | Front → Back |
| Iterator                 | `queue.iterator()`           | Front → Back |
| Reverse Iterator         | `queue.descendingIterator()` | Back → Front |
| Consume everything       | `queue.poll()` in a loop     | Front → Back |
| Copy and consume         | Copy + `poll()`              | Front → Back |
| Reverse view (Java 21+)  | `queue.reversed()`           | Back → Front |

### **Legacy Stack**

```
Stack<Integer> stack = new Stack<>();

stack.push(10);
stack.push(20);
stack.push(30);
```

| Requirement       | Code                         | Order        |
| ----------------- | ---------------------------- | ------------ |
| For-each          | `for (int x : stack)`        | Bottom → Top |
| Iterator          | `stack.iterator()`           | Bottom → Top |
| Reverse traversal | `ListIterator` from `size()` | Top → Bottom |
| Consume           | `stack.pop()` in a loop      | Top → Bottom |

# **9. My recommendations for coding interviews and real development**

For normal Java development, I would stick to these patterns.

**Stack:**

```
Deque<Integer> stack = new ArrayDeque<>();

stack.push(10);
stack.push(20);
stack.push(30);

// Iterate without removing
for (int value : stack) {
    System.out.println(value);
}

// Process and remove everything
while (!stack.isEmpty()) {
    int value = stack.pop();
    System.out.println(value);
}
```

**Queue:**

```
Queue<Integer> queue = new ArrayDeque<>();

queue.offer(10);
queue.offer(20);
queue.offer(30);

// Iterate without removing
for (int value : queue) {
    System.out.println(value);
}

// Process and remove everything
while (!queue.isEmpty()) {
    int value = queue.poll();
    System.out.println(value);
}
```

**Priority Queue:**

```
Queue<Integer> queue = new PriorityQueue<>();

queue.offer(30);
queue.offer(10);
queue.offer(20);

// Process in priority order without modifying original
Queue<Integer> copy = new PriorityQueue<>(queue);

while (!copy.isEmpty()) {
    System.out.println(copy.poll());
}
```

## **10. The most important things to remember**

| Question                                               | Answer                      |
| ------------------------------------------------------ | --------------------------- |
| Does `iterator.next()` remove an element?              | No                          |
| Does for-each modify the Stack/Queue?                  | No                          |
| Does `pop()` remove an element?                        | Yes                         |
| Does `poll()` remove an element?                       | Yes                         |
| How to iterate Stack top to bottom?                    | `ArrayDeque` iterator       |
| How to iterate Stack bottom to top?                    | `descendingIterator()`      |
| How to iterate Queue in FIFO order?                    | Normal iterator             |
| How to iterate Deque backwards?                        | `descendingIterator()`      |
| How to safely remove during iteration?                 | `iterator.remove()`         |
| How to preserve original while using `pop()`/`poll()`? | Iterate a copy              |
| Does PriorityQueue iterator guarantee priority order?  | No                          |
| Does ConcurrentLinkedQueue iterator throw CME?         | No, it is weakly consistent |

**One mental model that will save you a lot of confusion:**

- An **Iterator** is a cursor that reads elements in the collection's encounter order.
- `descendingIterator()` reverses that traversal for a Deque.
- `pop()` and `poll()` actually remove elements.
- The collection's implementation and insertion strategy determine its encounter order.

For your system design and algorithm preparation, the most important iteration patterns to master are `ArrayDeque` iteration, Stack traversal, Queue traversal, BFS using `poll()`, and monotonic Deque traversal using both ends.
