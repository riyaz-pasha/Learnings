/*
 * Problem Statement: Given an array ‘arr of integer numbers, ‘ar[i]’ represents
 * the number of pages in the ‘i-th’ book. There are a ‘m’ number of students,
 * and the task is to allocate all the books to the students.
 * Allocate books in such a way that:
 * 
 * Each student gets at least one book.
 * Each book should be allocated to only one student.
 * Book allocation should be in a contiguous manner.
 * You have to allocate the book to ‘m’ students such that the maximum number of
 * pages assigned to a student is minimum. If the allocation of books is not
 * possible. return -1
 * 
 * Examples
 * 
 * Example 1:
 * Input Format: n = 4, m = 2, arr[] = {12, 34, 67, 90}
 * Result: 113
 * Explanation: The allocation of books will be 12, 34, 67 | 90. One student
 * will get the first 3 books and the other will get the last one.
 * 
 * Example 2:
 * Input Format: n = 5, m = 4, arr[] = {25, 46, 28, 49, 24}
 * Result: 71
 * Explanation: The allocation of books will be 25, 46 | 28 | 49 | 24.
 */

import java.util.Collections;
import java.util.List;

class AllocateMinimumNumberOfPages {

    /**
     * Problem:
     * Given an array/list "pages" where pages[i] = number of pages in i-th book.
     * We must allocate books to "numberOfStudents" students such that:
     *
     * 1) Each student gets at least 1 book
     * 2) Books must be assigned in contiguous order (no reordering)
     * 3) We want to minimize the maximum pages assigned to any student
     *
     * Return the minimum possible value of the maximum pages.
     *
     * Example:
     * pages = [10, 20, 30, 40], students = 2
     *
     * Possible allocation:
     *   Student1: [10,20,30] -> 60 pages
     *   Student2: [40]       -> 40 pages
     *   max = 60
     *
     * Another:
     *   Student1: [10,20] -> 30 pages
     *   Student2: [30,40] -> 70 pages
     *   max = 70
     *
     * Minimum max is 60.
     *
     * ---------------------------------------------------------
     * Why Binary Search on Answer?
     *
     * We are asked to MINIMIZE the maximum pages.
     *
     * If we assume a limit X = maximum pages allowed per student,
     * we can check feasibility:
     *
     *   "Can we allocate all books to students such that no student
     *    gets more than X pages?"
     *
     * Feasibility is monotonic:
     *   - If X works, then any larger value X+1, X+2 also works.
     *   - If X does NOT work, then any smaller value also does not work.
     *
     * Pattern becomes:
     *   false false false true true true ...
     *
     * So we binary search the smallest feasible X.
     *
     * ---------------------------------------------------------
     * Search Space:
     * low  = max(pages)    (at least one student must take the largest book)
     * high = sum(pages)    (one student takes all books)
     *
     * Time Complexity:
     *   O(n log(sum(pages)))
     *
     * Space Complexity:
     *   O(1)
     */
    public int findPages(List<Integer> pages, int numberOfStudents) {

        // If students > books, impossible because each student needs at least 1 book
        if (numberOfStudents > pages.size()) {
            return -1;
        }

        // Minimum possible maximum pages = largest single book
        int low = Collections.max(pages);

        // Maximum possible maximum pages = sum of all books (one student reads all)
        int high = pages.stream().mapToInt(Integer::intValue).sum();

        // Binary search for the FIRST feasible maxPages value
        while (low <= high) {

            int mid = low + (high - low) / 2;

            // If we set maxPagesAllowed = mid,
            // compute how many students are required.
            int studentsNeeded = getNumberOfStudentsNeeded(pages, mid);

            // If we need more students than available,
            // it means mid is too small (not enough capacity per student).
            if (studentsNeeded > numberOfStudents) {
                low = mid + 1;
            }
            // Otherwise mid is feasible, but we want minimum, so try smaller.
            else {
                high = mid - 1;
            }
        }

        // low is the smallest feasible maximum pages allocation
        return low;
    }

    /**
     * Given a maximum limit "maxPages", calculate how many students are required
     * if we allocate books in order.
     *
     * Greedy approach:
     * - Keep adding books to current student until adding the next book exceeds maxPages.
     * - Then assign next book to a new student.
     *
     * This greedy strategy gives the MINIMUM number of students needed
     * for a given maxPages.
     *
     * Example:
     * pages = [10,20,30,40], maxPages = 60
     *
     * Student1: 10 + 20 + 30 = 60
     * Student2: 40
     * studentsNeeded = 2
     *
     * Time Complexity: O(n)
     */
    private int getNumberOfStudentsNeeded(List<Integer> pages, int maxPages) {

        int studentsNeeded = 1;   // start with first student
        int currentSum = 0;       // pages allocated to current student

        for (int pagesCount : pages) {

            // If we can add this book without exceeding maxPages, allocate it
            if (currentSum + pagesCount <= maxPages) {
                currentSum += pagesCount;
            }
            // Otherwise allocate this book to a new student
            else {
                studentsNeeded++;
                currentSum = pagesCount;
            }
        }

        return studentsNeeded;
    }
}











































import java.util.List;
import java.util.Random;

/**
 * ============================================================================
 * ALLOCATE MINIMUM NUMBER OF PAGES (BOOK ALLOCATION PROBLEM)
 * ============================================================================
 *
 * Problem
 * -------
 * We are given an ordered list of books. pages[i] is the number of pages in
 * book i, and we have `students` students.
 *
 * We must:
 *   1. Allocate every book to exactly one student.
 *   2. Give every student at least one book.
 *   3. Preserve the original book order. Therefore, each student receives one
 *      contiguous block of books; we cannot distribute books arbitrarily.
 *   4. Minimize the maximum number of pages assigned to any one student.
 *
 * Return that minimum possible maximum. If students > number of books, return
 * -1, because every student must receive at least one book.
 *
 * Example:
 *   pages = [12, 34, 67, 90], students = 2
 *
 *   Allocation A: [12, 34, 67] | [90]
 *       Student totals: 113 and 90; maximum = 113.
 *
 *   Allocation B: [12, 34] | [67, 90]
 *       Student totals: 46 and 157; maximum = 157.
 *
 *   Allocation C: [12] | [34, 67, 90]
 *       Student totals: 12 and 191; maximum = 191.
 *
 *   The best possible maximum is 113.
 *
 * IMPORTANT ASSUMPTIONS
 * --------------------
 * - Every book has a positive number of pages.
 * - The input list is in the required allocation order and must not be sorted.
 * - `students` must be positive.
 * - We use long for page totals and candidate capacities to avoid int overflow.
 *
 * This file contains:
 *   1. Brute-force linear search over candidate maximum page limits.
 *   2. Binary search on the answer (optimal approach).
 *   3. A greedy feasibility check and its correctness reasoning.
 *   4. Monotonicity explanation, search-bound derivation, and dry run.
 *   5. Example tests and randomized cross-checks.
 */
class AllocateMinimumNumberOfPages {

    // ------------------------------------------------------------------------
    // 1. PUBLIC ENTRY POINT
    // ------------------------------------------------------------------------

    /**
     * Interview / submission method: returns the minimum possible maximum
     * pages assigned to any student.
     *
     * This delegates to the optimal binary-search solution.
     *
     * @return minimum possible maximum pages, or -1 if students > books
     */
    public static long findPages(List<Integer> pages, int students) {
        return findPagesBinarySearch(pages, students);
    }

    // ------------------------------------------------------------------------
    // 2. APPROACH ONE: BRUTE FORCE / LINEAR SEARCH
    // ------------------------------------------------------------------------

    /**
     * BRUTE-FORCE IDEA
     * ----------------
     * Instead of trying every possible way to split the books, guess a maximum
     * page limit and ask:
     *
     *   "Can we allocate all books while keeping every student's total <= limit?"
     *
     * Try candidate limits in increasing order:
     *
     *   maxBookPages, maxBookPages + 1, ..., totalPages
     *
     * For each candidate, use the greedy feasibility check. The first feasible
     * candidate is the minimum possible answer because all smaller candidates
     * have already been tested and rejected.
     *
     * Why does this count as brute force?
     * We are checking candidate answers one by one rather than using binary
     * search to eliminate half of the remaining candidate range.
     *
     * TIME COMPLEXITY
     * ---------------
     * Let:
     *   n = number of books
     *   S = sum of all book pages
     *   M = maximum pages in one book
     *
     * Finding M and S: O(n)
     * Number of candidate limits: S - M + 1
     * One feasibility check: O(n)
     *
     * Total: O(n * (S - M + 1)), commonly written as O(n * S).
     *
     * This can be extremely slow when S is large.
     *
     * SPACE COMPLEXITY
     * ----------------
     * O(1) auxiliary space. We use only a few counters and do not copy or sort
     * the input list.
     */
    public static long findPagesBruteForce(List<Integer> pages, int students) {
        validateBasicInput(pages, students);

        // A student must receive at least one book. There are not enough books.
        if (students > pages.size()) {
            return -1L;
        }

        SearchBounds bounds = findSearchBounds(pages);

        // Try every possible maximum page limit from smallest to largest.
        for (long candidateLimit = bounds.low();
             candidateLimit <= bounds.high();
             candidateLimit++) {

            // Is this candidate limit sufficient for all students?
            if (canAllocateWithinLimit(pages, students, candidateLimit)) {
                // Since limits are tested in ascending order, this is minimal.
                return candidateLimit;
            }
        }

        // Unreachable for valid positive-page input when students <= pages.size(),
        // because a limit equal to the sum of all pages is always feasible.
        return -1L;
    }

    // ------------------------------------------------------------------------
    // 3. APPROACH TWO: BINARY SEARCH ON THE ANSWER (OPTIMAL)
    // ------------------------------------------------------------------------

    /**
     * BINARY-SEARCH IDEA
     * ------------------
     * We are not searching for a book or an index in the input list.
     * We are searching for the answer itself: the minimum allowed page limit.
     *
     * Define:
     *
     *   canAllocate(limit) =
     *       true, if all books can be allocated to at most `students` non-empty
     *       contiguous groups, with each group's sum <= limit;
     *       false, otherwise.
     *
     * We want the SMALLEST limit for which canAllocate(limit) is true.
     * This is a FIRST TRUE binary-search problem.
     *
     * Search space:
     *   low  = max(pages)
     *   high = sum(pages)
     *
     * We use the explicit-result form of binary search:
     *   - Feasible: save mid; try a smaller limit (high = mid - 1).
     *   - Not feasible: limit is too small (low = mid + 1).
     *
     * TIME COMPLEXITY
     * ---------------
     * Finding max and sum: O(n)
     * Binary-search iterations: O(log(S - M + 1)), bounded by O(log S)
     * Each feasibility check: O(n)
     *
     * Total: O(n log S).
     *
     * SPACE COMPLEXITY
     * ----------------
     * O(1) auxiliary space. Binary search is iterative, and the feasibility
     * check uses only counters. The input list is not copied or sorted.
     */
    public static long findPagesBinarySearch(List<Integer> pages, int students) {
        validateBasicInput(pages, students);

        // Impossible: there are fewer books than students, but every student
        // must receive at least one book.
        if (students > pages.size()) {
            return -1L;
        }

        SearchBounds bounds = findSearchBounds(pages);

        // Smallest possible answer: the largest single book.
        long low = bounds.low();

        // A guaranteed feasible answer: all books can be handled under this
        // total limit (and, because students <= books, the group can be split
        // into exactly `students` non-empty contiguous groups if necessary).
        long high = bounds.high();

        // `high` is known to be feasible, so it is a safe initial answer.
        long answer = high;

        // Find the FIRST feasible capacity / page limit.
        while (low <= high) {

            // Safe midpoint calculation: avoids low + high overflow.
            long mid = low + (high - low) / 2;

            // Ask whether this page limit can serve the requested students.
            if (canAllocateWithinLimit(pages, students, mid)) {

                // mid is feasible. Record it because it may be the minimum.
                answer = mid;

                // We want the minimum feasible limit, so search smaller values.
                // Exclude mid itself because it has already been recorded.
                high = mid - 1;

            } else {

                // mid is too small: we need a larger per-student page limit.
                // Every value smaller than mid is also infeasible (monotonicity).
                low = mid + 1;
            }
        }

        return answer;
    }

    // ------------------------------------------------------------------------
    // 4. GREEDY FEASIBILITY CHECK
    // ------------------------------------------------------------------------

    /**
     * Checks whether the books can be allocated within `studentsAllowed`
     * students when no student may receive more than `pageLimit` pages.
     *
     * GREEDY STRATEGY
     * ---------------
     * Process books from left to right, preserving their order.
     *
     * For the current student:
     *   - Keep adding the next book while the total stays <= pageLimit.
     *   - If the next book would exceed pageLimit, start a new student and
     *     assign that book to the new student.
     *
     * In other words, give each student the longest possible consecutive block
     * that fits under the current limit.
     *
     * The greedy check returns true when the minimum number of students needed
     * is <= studentsAllowed.
     *
     * WHY DOES GREEDY WORK HERE?
     * -------------------------
     * 1. Books must stay in their original order, so each student must receive
     *    the next consecutive block of books.
     * 2. All page counts are positive. Adding another book can only increase a
     *    student's total; it can never make the total smaller.
     * 3. To minimize the number of students for a fixed pageLimit, we should
     *    delay starting a new student as long as the next book still fits.
     * 4. Therefore, taking the longest possible prefix for the current student
     *    cannot use more students than stopping earlier. After that prefix, the
     *    same reasoning applies to the remaining suffix.
     *
     * A more formal exchange argument:
     *   Consider any valid allocation under pageLimit. Its first student cannot
     *   take more books than the greedy first student, because greedy already
     *   takes the longest prefix whose sum is <= pageLimit. Thus, greedy's first
     *   cut is at least as far to the right as the first cut in any other valid
     *   allocation. Applying the same argument to the remaining books shows
     *   that greedy never needs more groups than another valid allocation.
     *   Hence greedy uses the minimum possible number of students.
     *
     * WHY CHECK `studentsUsed <= studentsAllowed` WHEN THE PROBLEM SAYS EXACTLY
     * `students` STUDENTS?
     * ------------------------------------------------------------------------
     * The greedy algorithm computes the minimum number of non-empty contiguous
     * groups needed under pageLimit.
     *
     * If it needs more than studentsAllowed, allocation is impossible.
     * If it needs fewer, we can split existing groups into smaller contiguous
     * groups until we have exactly studentsAllowed groups, provided
     * studentsAllowed <= number of books. That condition was checked before
     * binary search. Every resulting group remains non-empty and its page sum
     * cannot exceed the original group's sum.
     *
     * Therefore:
     *   minimumStudentsNeeded <= studentsAllowed
     * is exactly the feasibility condition we need.
     *
     * TIME COMPLEXITY: O(n), one pass over all books.
     * SPACE COMPLEXITY: O(1), only two counters are used.
     */
    private static boolean canAllocateWithinLimit(
            List<Integer> pages,
            int studentsAllowed,
            long pageLimit) {

        int studentsUsed = 1;  // Start by assigning books to the first student.
        long currentStudentPages = 0L;

        for (int bookPages : pages) {

            // Can this book fit with the current student's existing books?
            if (currentStudentPages + bookPages <= pageLimit) {
                currentStudentPages += bookPages;

            } else {
                // It does not fit. Preserve order and start the next student.
                studentsUsed++;
                currentStudentPages = bookPages;

                // We already need too many students. More books cannot reduce
                // the number of students used, so we can stop immediately.
                if (studentsUsed > studentsAllowed) {
                    return false;
                }
            }
        }

        // Greedy used the minimum possible number of students for this limit.
        return studentsUsed <= studentsAllowed;
    }

    // ------------------------------------------------------------------------
    // 5. WHY THESE BINARY-SEARCH BOUNDS?
    // ------------------------------------------------------------------------

    /**
     * Computes the inclusive search range [maximum single book, total pages].
     *
     * LOWER BOUND = max(pages)
     * -----------------------
     * Every book must be assigned to some student. In particular, the student
     * receiving the largest book must receive at least that many pages.
     * Therefore, a page limit smaller than max(pages) is impossible.
     *
     * UPPER BOUND = sum(pages)
     * -----------------------
     * The sum of all pages is always enough as a per-student limit: all books
     * fit under that limit even if considered as one group. If more than one
     * student is required, split this group between books. Since students <=
     * number of books, it is possible to form the required number of non-empty
     * contiguous groups.
     *
     * Using these bounds is tighter than searching an arbitrary range such as
     * [1, Integer.MAX_VALUE]. It also guarantees that the binary-search upper
     * endpoint is feasible for valid input.
     */
    private static SearchBounds findSearchBounds(List<Integer> pages) {
        long maxPagesInOneBook = 0L;
        long totalPages = 0L;

        for (int bookPages : pages) {
            maxPagesInOneBook = Math.max(maxPagesInOneBook, bookPages);
            totalPages += bookPages;
        }

        return new SearchBounds(maxPagesInOneBook, totalPages);
    }

    private record SearchBounds(long low, long high) {}

    // ------------------------------------------------------------------------
    // 6. INPUT VALIDATION
    // ------------------------------------------------------------------------

    private static void validateBasicInput(List<Integer> pages, int students) {
        if (pages == null || pages.isEmpty()) {
            throw new IllegalArgumentException("pages must be non-null and non-empty");
        }

        if (students <= 0) {
            throw new IllegalArgumentException("students must be positive");
        }

        // The problem defines positive page counts. Validate this once before
        // running an approach so the greedy and bound proofs remain applicable.
        for (Integer bookPages : pages) {
            if (bookPages == null || bookPages <= 0) {
                throw new IllegalArgumentException("Every book must have a positive page count");
            }
        }
    }

    // ------------------------------------------------------------------------
    // 7. MONOTONICITY: HOW TO RECOGNIZE BINARY SEARCH ON THE ANSWER
    // ------------------------------------------------------------------------

    /*
     * We are minimizing a numeric value: the maximum pages allowed per student.
     *
     * Ask a feasibility question for a candidate limit X:
     *
     *   feasible(X) = "Can I allocate all books using at most m students,
     *                  without any student receiving more than X pages?"
     *
     * Now compare two limits X1 and X2 where X2 > X1.
     *
     * If X1 works, then X2 must also work: the exact same allocation that obeys
     * X1 also obeys the larger limit X2. A larger limit never invalidates an
     * existing allocation.
     *
     * Therefore, feasibility has this shape as the limit increases:
     *
     *       too small             first valid limit          larger limits
     *     false false false false | true true true true true
     *                              ^
     *                         answer (FIRST TRUE)
     *
     * This is the monotonic property binary search needs.
     *
     * HOW TO THINK ABOUT THIS IN AN INTERVIEW
     * ---------------------------------------
     * 1. Identify what is being minimized: maximum pages assigned to a student.
     * 2. Guess a candidate answer X: allow at most X pages per student.
     * 3. Convert the problem into a yes/no question: can we allocate under X?
     * 4. Find an efficient feasibility check: greedily pack consecutive books.
     * 5. Test how feasibility changes when X grows: it can change false -> true,
     *    but never true -> false.
     * 6. Search for the first true value using binary search.
     *
     * A useful general cue:
     *   "Minimize the maximum ..." often suggests trying a maximum allowed limit
     *   and checking whether a valid partition is possible.
     *
     * Similar problems include Ship Packages Within D Days and Split Array
     * Largest Sum. They share the answer-space / greedy-feasibility structure,
     * although their exact partition rules differ.
     */

    // ------------------------------------------------------------------------
    // 8. DETAILED DRY RUN
    // ------------------------------------------------------------------------

    /*
     * Input:
     *   pages = [12, 34, 67, 90]
     *   students = 2
     *
     * Search bounds:
     *   low  = max(pages) = 90
     *   high = sum(pages) = 203
     *
     * We binary-search the smallest feasible page limit.
     *
     *  Iteration | low | high | mid | Greedy allocation / students | Feasible?
     *  ----------|-----|------|-----|-------------------------------|----------
     *      1     |  90 |  203 | 146 | [12,34,67] | [90] -> 2        | YES
     *      2     |  90 |  145 | 117 | [12,34,67] | [90] -> 2        | YES
     *      3     |  90 |  116 | 103 | [12,34] | [67] | [90] -> 3     | NO
     *      4     | 104 |  116 | 110 | [12,34] | [67] | [90] -> 3     | NO
     *      5     | 111 |  116 | 113 | [12,34,67] | [90] -> 2        | YES
     *      6     | 111 |  112 | 111 | [12,34] | [67] | [90] -> 3     | NO
     *      7     | 112 |  112 | 112 | [12,34] | [67] | [90] -> 3     | NO
     *
     * Notice the important boundary:
     *   limit = 112 -> needs 3 students -> invalid
     *   limit = 113 -> needs 2 students -> valid
     *
     * Thus the first feasible limit is 113.
     *
     * The answer is NOT the sum divided by the number of students. We must
     * preserve the book order and cannot split a book between students.
     */

    // ------------------------------------------------------------------------
    // 9. TESTING: EXAMPLES + EDGE CASES + RANDOMIZED CROSS-CHECKS
    // ------------------------------------------------------------------------

    private record TestCase(List<Integer> pages, int students, long expected) {}

    public static void main(String[] args) {
        List<TestCase> testCases = List.of(
                // Problem example 1: [12, 34, 67] | [90] -> max 113.
                new TestCase(List.of(12, 34, 67, 90), 2, 113L),

                // Problem example 2: [25, 46] | [28] | [49] | [24] -> max 71.
                new TestCase(List.of(25, 46, 28, 49, 24), 4, 71L),

                // One student must take all books.
                new TestCase(List.of(10, 20, 30, 40), 1, 100L),

                // One book per student: answer is the largest book.
                new TestCase(List.of(10, 20, 30), 3, 30L),

                // All books can be split into two groups with limit 3.
                new TestCase(List.of(1, 2, 3, 4), 2, 6L),

                // More students than books is impossible.
                new TestCase(List.of(10, 20), 3, -1L),

                // Single book and single student.
                new TestCase(List.of(100), 1, 100L)
        );

        System.out.println("--- Example and Boundary Tests ---");
        for (int i = 0; i < testCases.size(); i++) {
            TestCase test = testCases.get(i);

            long bruteForce = findPagesBruteForce(test.pages(), test.students());
            long binarySearch = findPagesBinarySearch(test.pages(), test.students());

            boolean passed = bruteForce == test.expected()
                    && binarySearch == test.expected();

            System.out.printf(
                    "Test %d | pages=%-25s | students=%d | expected=%d | brute=%d | binary=%d | %s%n",
                    i + 1,
                    test.pages(),
                    test.students(),
                    test.expected(),
                    bruteForce,
                    binarySearch,
                    passed ? "PASSED" : "FAILED"
            );

            if (!passed) {
                throw new AssertionError("Example test failed: " + test);
            }
        }

        // Randomized verification: compare the optimal answer against brute
        // force on many small inputs. Small values keep brute force inexpensive.
        System.out.println("\n--- Randomized Cross-Checks ---");
        Random random = new Random(42); // fixed seed makes runs reproducible
        int trials = 2_000;

        for (int trial = 0; trial < trials; trial++) {
            int n = 1 + random.nextInt(8);
            List<Integer> pages = new java.util.ArrayList<>(n);

            for (int i = 0; i < n; i++) {
                pages.add(1 + random.nextInt(30));
            }

            // Generate a valid number of students: 1 <= students <= n.
            int students = 1 + random.nextInt(n);

            long bruteForce = findPagesBruteForce(pages, students);
            long binarySearch = findPagesBinarySearch(pages, students);

            if (bruteForce != binarySearch) {
                throw new AssertionError(
                        "Mismatch on trial " + trial
                                + ": pages=" + pages
                                + ", students=" + students
                                + ", bruteForce=" + bruteForce
                                + ", binarySearch=" + binarySearch
                );
            }
        }

        System.out.println("All " + trials + " randomized cross-checks passed.");
    }
}














































class BookAllocation {

    public static boolean canAllocate(int[] arr, int m, int maxPages) {
        int studentCount = 1;
        int pagesSum = 0;

        for (int pages : arr) {
            if (pages > maxPages)
                return false; // Single book is larger than mid

            if (pagesSum + pages > maxPages) {
                studentCount++;
                pagesSum = pages;

                if (studentCount > m)
                    return false;
            } else {
                pagesSum += pages;
            }
        }

        return true;
    }

    public static int findMinimumPages(int[] arr, int m) {
        int n = arr.length;
        if (m > n)
            return -1;

        int low = arr[0], high = 0;
        for (int pages : arr) {
            low = Math.max(low, pages);
            high += pages;
        }

        int result = -1;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (canAllocate(arr, m, mid)) {
                result = mid; // Try for a better minimum
                high = mid - 1;
            } else {
                low = mid + 1; // Increase the max pages per student
            }
        }

        return result;
    }

    public static void main(String[] args) {
        int[] books1 = { 12, 34, 67, 90 };
        int m1 = 2;
        System.out.println(findMinimumPages(books1, m1)); // Output: 113

        int[] books2 = { 25, 46, 28, 49, 24 };
        int m2 = 4;
        System.out.println(findMinimumPages(books2, m2)); // Output: 71
    }

}

/*
 * Algorithm:
 * 
 * If m > n: In this case, book allocation is not possible and so, we will
 * return -1.
 * 
 * Place the 2 pointers i.e. low and high: Initially, we will place the
 * pointers. The pointer low will point to max(arr[]) and the high will point to
 * sum(arr[]).
 * 
 * Calculate the ‘mid’: Now, inside the loop, we will calculate the value of
 * ‘mid’ using the following formula:
 * mid = (low+high) // 2 ( ‘//’ refers to integer division)
 * 
 * Eliminate the halves based on the number of students returned by
 * countStudents():
 * We will pass the potential number of pages, represented by the variable
 * 'mid', to the ‘countStudents()' function. This function will return the
 * number of students to whom we can allocate the books.
 * 
 * - If students > m: On satisfying this condition, we can conclude that the
 * number ‘mid’ is smaller than our answer. So, we will eliminate the left half
 * and consider the right half(i.e. low = mid+1).
 * 
 * - Otherwise, the value mid is one of the possible answers. But we want the
 * minimum value. So, we will eliminate the right half and consider the left
 * half(i.e. high = mid-1).
 * 
 * Finally, outside the loop, we will return the value of low as the pointer
 * will be pointing to the answer.
 * 
 * Time Complexity: O(N * log(sum(arr[])-max(arr[])+1)), where N = size of the
 * array, sum(arr[]) = sum of all array elements, max(arr[]) = maximum of all
 * array elements.
 * Reason: We are applying binary search on [max(arr[]), sum(arr[])]. Inside the
 * loop, we are calling the countStudents() function for the value of ‘mid’.
 * Now, inside the countStudents() function, we are using a loop that runs for N
 * times.
 * 
 * Space Complexity: O(1) as we are not using any extra space to solve this
 * problem.
 */
