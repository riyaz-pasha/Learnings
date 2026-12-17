/*
 * Reverse bits of a given 32 bits unsigned integer.
 * 
 * Note:
 * 
 * Note that in some languages, such as Java, there is no unsigned integer type.
 * In this case, both input and output will be given as a signed integer type.
 * They should not affect your implementation, as the integer's internal binary
 * representation is the same, whether it is signed or unsigned.
 * In Java, the compiler represents the signed integers using 2's complement
 * notation. Therefore, in Example 2 above, the input represents the signed
 * integer -3 and the output represents the signed integer -1073741825.
 * 
 * 
 * Example 1:
 * Input: n = 00000010100101000001111010011100
 * Output: 964176192 (00111001011110000010100101000000)
 * Explanation: The input binary string 00000010100101000001111010011100
 * represents the unsigned integer 43261596, so return 964176192 which its
 * binary representation is 00111001011110000010100101000000.
 * 
 * Example 2:
 * Input: n = 11111111111111111111111111111101
 * Output: 3221225471 (10111111111111111111111111111111)
 * Explanation: The input binary string 11111111111111111111111111111101
 * represents the unsigned integer 4294967293, so return 3221225471 which its
 * binary representation is 10111111111111111111111111111111.
 */

class ReverseBits {

    // Solution 1: Bit-by-bit reversal (Most intuitive)
    public int reverseBits1(int n) {
        int result = 0;
        for (int i = 0; i < 32; i++) {
            // Shift result left to make room for next bit
            result <<= 1;
            // Add the least significant bit of n to result
            result |= (n & 1);
            // Shift n right to process next bit
            n >>= 1;
        }
        return result;
    }

    // Solution 2: Alternative bit-by-bit approach
    public int reverseBits2(int n) {
        int result = 0;
        for (int i = 0; i < 32; i++) {
            // Extract bit at position i from right
            int bit = (n >> i) & 1;
            // Place it at position (31-i) from right
            result |= (bit << (31 - i));
        }
        return result;
    }

    // Solution 3: Divide and conquer (Most efficient)
    public int reverseBits3(int n) {
        // Swap 16-bit halves
        n = (n >>> 16) | (n << 16);
        // Swap 8-bit quarters
        n = ((n & 0xff00ff00) >>> 8) | ((n & 0x00ff00ff) << 8);
        // Swap 4-bit groups
        n = ((n & 0xf0f0f0f0) >>> 4) | ((n & 0x0f0f0f0f) << 4);
        // Swap 2-bit pairs
        n = ((n & 0xcccccccc) >>> 2) | ((n & 0x33333333) << 2);
        // Swap individual bits
        n = ((n & 0xaaaaaaaa) >>> 1) | ((n & 0x55555555) << 1);
        return n;
    }

    // Solution 4: Using StringBuilder (Less efficient but readable)
    public int reverseBits4(int n) {
        StringBuilder sb = new StringBuilder();

        // Convert to 32-bit binary string
        for (int i = 0; i < 32; i++) {
            sb.append((n & 1));
            n >>= 1;
        }

        // Convert back to integer
        return Integer.parseUnsignedInt(sb.toString(), 2);
    }

    // Solution 5: Lookup table approach (for multiple calls)
    private int[] lookupTable = new int[256];
    private boolean tableInitialized = false;

    public int reverseBits5(int n) {
        if (!tableInitialized) {
            initializeLookupTable();
            tableInitialized = true;
        }

        int result = 0;
        for (int i = 0; i < 4; i++) {
            result <<= 8;
            result |= lookupTable[n & 0xff];
            n >>= 8;
        }
        return result;
    }

    private void initializeLookupTable() {
        for (int i = 0; i < 256; i++) {
            int reversed = 0;
            int num = i;
            for (int j = 0; j < 8; j++) {
                reversed <<= 1;
                reversed |= (num & 1);
                num >>= 1;
            }
            lookupTable[i] = reversed;
        }
    }

    // Helper method to print binary representation
    public static String toBinaryString(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 31; i >= 0; i--) {
            sb.append((n >> i) & 1);
        }
        return sb.toString();
    }

    // Test the solutions
    public static void main(String[] args) {
        ReverseBits solution = new ReverseBits();

        // Test cases
        int[] testCases = {
                0b00000010100101000001111010011100, // 43261596
                0b11111111111111111111111111111101, // -3 (4294967293 unsigned)
                0b00000000000000000000000000000001, // 1
                0b10000000000000000000000000000000, // -2147483648
                0b00000000000000000000000000000000 // 0
        };

        System.out.println("Testing all solutions:");
        for (int test : testCases) {
            System.out.printf("Input:  %s (%d)\n", toBinaryString(test), test);

            int result1 = solution.reverseBits1(test);
            int result2 = solution.reverseBits2(test);
            int result3 = solution.reverseBits3(test);
            int result4 = solution.reverseBits4(test);
            int result5 = solution.reverseBits5(test);

            System.out.printf("Output: %s (%d)\n", toBinaryString(result1), result1);

            boolean allMatch = (result1 == result2) && (result2 == result3) &&
                    (result3 == result4) && (result4 == result5);
            System.out.printf("All solutions match: %s\n\n", allMatch ? "✓" : "✗");
        }

        // Performance comparison for large number of operations
        System.out.println("Performance test (1 million operations):");
        int testValue = 0b00000010100101000001111010011100;
        int iterations = 1000000;

        long start = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            solution.reverseBits1(testValue);
        }
        long time1 = System.nanoTime() - start;

        start = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            solution.reverseBits3(testValue);
        }
        long time3 = System.nanoTime() - start;

        System.out.printf("Solution 1 (bit-by-bit): %.2f ms\n", time1 / 1_000_000.0);
        System.out.printf("Solution 3 (divide & conquer): %.2f ms\n", time3 / 1_000_000.0);
        System.out.printf("Speedup: %.2fx\n", (double) time1 / time3);
    }

}

// This function efficiently reverses the bits of a 32-bit integer using a
// divide and conquer approach.
// Instead of reversing each bit individually, it swaps groups of bits (16-bit
// halves, 8-bit chunks, etc.)
// in multiple stages using bitwise operations. This makes it extremely fast and
// constant time: O(1).
//
// ------------------------------------------------------------
// 🔧 Bitwise Operators Used (Clean Explanation)
// ------------------------------------------------------------
//
// 1. >>> Unsigned Right Shift
// - Shifts all bits to the right by a given number of positions.
// - Leftmost bits are filled with 0, regardless of the sign.
// - Used to move higher-order bits to lower positions.
// - Example: 10000000 >>> 1 = 01000000
//
// 2. << Left Shift
// - Shifts all bits to the left by a given number of positions.
// - Rightmost bits are filled with 0.
// - Used to move lower-order bits to higher positions.
// - Example: 00000001 << 1 = 00000010
//
// 3. & Bitwise AND
// - Compares corresponding bits of two numbers.
// - The result bit is 1 if both bits are 1, else 0.
// - Often used with masks to filter out (zero out) unwanted bits.
// - Example: 1100 & 1010 = 1000
//
// 4. | Bitwise OR
// - Compares corresponding bits of two numbers.
// - The result bit is 1 if either bit is 1.
// - Used to merge/combine results after shifting.
// - Example: 1100 | 1010 = 1110
//
// ------------------------------------------------------------
// 🧠 Step-by-Step Bit Reversal Process
// ------------------------------------------------------------
//
// Step 1: Swap 16-bit halves
// - Use right shift (>>>) and left shift (<<) to move the left 16 bits to the
// right
// and right 16 bits to the left.
// - Combine using OR (|) to get swapped halves.
//
// Step 2: Swap 8-bit quarters (each byte) within the halves
// - Use mask 0xff00ff00 to isolate higher bytes, then shift them right by 8
// bits.
// - Use mask 0x00ff00ff to isolate lower bytes, then shift them left by 8 bits.
// - OR the two results to swap the positions of each 8-bit chunk.
//
// Step 3: Swap 4-bit groups (nibbles) within each byte
// - Use mask 0xf0f0f0f0 to extract the upper 4 bits of each byte.
// - Use mask 0x0f0f0f0f to extract the lower 4 bits of each byte.
// - Shift and recombine to swap the nibbles in place.
//
// Step 4: Swap 2-bit pairs
// - Use mask 0xcccccccc (binary: 11001100...) to get upper 2 bits in each
// nibble.
// - Use mask 0x33333333 (binary: 00110011...) to get lower 2 bits.
// - Shift and recombine to swap 2-bit pairs.
//
// Step 5: Swap individual bits
// - Use mask 0xaaaaaaaa (binary: 10101010...) to extract bits at even
// positions.
// - Use mask 0x55555555 (binary: 01010101...) to extract bits at odd positions.
// - Shift and recombine to swap each bit with its neighbor.
//
// ------------------------------------------------------------
// ✅ Final Result
// ------------------------------------------------------------
// - After these 5 stages, the 32-bit integer is fully bit-reversed.
// - This method uses no loops and only a fixed number of operations,
// so it is highly optimized and runs in constant time (O(1)).
// - Commonly used in low-level applications, graphics, bitboards, and network
// protocols.
















































public int reverseBits3(int n) {

    /*
     * OPTIMAL APPROACH: BIT MANIPULATION (DIVIDE AND SWAP)
     *
     * Time Complexity:  O(1)
     *   - Exactly 5 rounds of bit manipulation.
     *   - Each round performs a constant number of bitwise operations.
     *   - We always process exactly 32 bits, regardless of the input value.
     *
     * Space Complexity: O(1)
     *   - We modify the input integer directly.
     *   - No additional arrays, collections, or data structures are used.
     *
     * CORE IDEA:
     *
     * Instead of reversing all 32 bits individually, we progressively swap
     * groups of bits.
     *
     * Round 1: Swap two 16-bit halves.
     * Round 2: Swap adjacent 8-bit groups.
     * Round 3: Swap adjacent 4-bit groups.
     * Round 4: Swap adjacent 2-bit groups.
     * Round 5: Swap adjacent individual bits.
     *
     * Notice the pattern:
     *
     *       16 -> 8 -> 4 -> 2 -> 1
     *
     * Each round divides the group size by 2.
     *
     * After all 5 rounds, the bits are completely reversed.
     *
     *
     * EXAMPLE:
     *
     * Suppose we have these 8 bits:
     *
     * Original:  1 0 1 1  0 0 1 0
     *
     * After swapping 4-bit groups:
     *            0 0 1 0  1 0 1 1
     *
     * After swapping 2-bit groups:
     *            1 0 0 0  1 1 1 0
     *
     * After swapping individual bits:
     *            0 1 0 0  1 1 1 0
     *
     * Result:   0 1 0 0 1 1 1 0
     *
     * The same idea is applied to all 32 bits.
     */


    // ================================================================
    // ROUND 1: SWAP THE TWO 16-BIT HALVES
    // ================================================================

    /*
     * An int in Java contains exactly 32 bits.
     *
     * Consider the bits as two groups:
     *
     *    [ Upper 16 bits ][ Lower 16 bits ]
     *
     * Our goal is to swap these two groups.
     *
     * Example:
     *
     *    Before:
     *    1111000011110000  1010101010101010
     *    |---- 16 bits --|  |---- 16 bits --|
     *
     *    After:
     *    1010101010101010  1111000011110000
     *
     *
     * PART 1: n >>> 16
     *
     * >>> is the UNSIGNED RIGHT SHIFT operator.
     *
     * It moves every bit 16 positions to the right.
     * Empty positions on the left are filled with zeros.
     *
     * Why >>> instead of >>?
     *
     * Java int is signed. If the most significant bit is 1,
     * the number is considered negative.
     *
     * >> preserves the sign bit and fills the left side with 1s
     * for negative numbers.
     *
     * >>> always fills the left side with zeros.
     *
     * For bit manipulation, >>> is what we need here.
     *
     * After n >>> 16:
     *
     *    Original:
     *    [ Upper 16 bits ][ Lower 16 bits ]
     *
     *    After:
     *    [ 0000000000000000 ][ Original upper 16 bits ]
     *
     *
     * PART 2: n << 16
     *
     * It moves every bit 16 positions to the left.
     *
     * Bits that move beyond the 32-bit boundary are discarded.
     *
     * After n << 16:
     *
     *    Original:
     *    [ Upper 16 bits ][ Lower 16 bits ]
     *
     *    After:
     *    [ Original lower 16 bits ][ 0000000000000000 ]
     *
     *
     * PART 3: OR ( | )
     *
     * We combine the two shifted results.
     *
     * The two groups occupy different halves, so OR combines
     * them without overwriting any useful bits.
     *
     * Result:
     *
     *    [ Original lower 16 bits ][ Original upper 16 bits ]
     *
     * Why 16?
     *
     * Because 32 / 2 = 16.
     * We first swap the two equal halves of the integer.
     */

    n = (n >>> 16) | (n << 16);


    // ================================================================
    // ROUND 2: SWAP ADJACENT 8-BIT GROUPS (BYTES)
    // ================================================================

    /*
     * Now consider the 32 bits as four bytes:
     *
     *    [ Byte 3 ][ Byte 2 ][ Byte 1 ][ Byte 0 ]
     *
     * Each byte contains 8 bits.
     *
     * We want to swap adjacent bytes:
     *
     *    Before:
     *    [ A ][ B ][ C ][ D ]
     *
     *    After:
     *    [ B ][ A ][ D ][ C ]
     *
     * Here A, B, C, and D represent 8-bit groups.
     *
     *
     * MASK 1: 0xff00ff00
     *
     * Let's understand this hexadecimal number.
     *
     * In hexadecimal:
     *
     *    F = 1111 in binary
     *
     * Therefore:
     *
     *    FF = 11111111 (8 bits)
     *    00 = 00000000 (8 bits)
     *
     * So:
     *
     *    0xff00ff00
     *
     * In binary:
     *
     *    11111111 00000000 11111111 00000000
     *    |-- FF --| |-- 00 --| |-- FF --| |-- 00 --|
     *
     * This mask selects the first byte of every 16-bit pair.
     *
     * n & 0xff00ff00
     *
     * The AND operation preserves bits wherever the mask has 1
     * and clears bits wherever the mask has 0.
     *
     * Therefore, only the selected bytes remain.
     *
     *
     * >>> 8
     *
     * Moves those selected bytes 8 positions to the right.
     *
     * Why 8?
     *
     * Because each byte contains 8 bits.
     * We are moving each selected byte into its neighboring byte's
     * position.
     *
     *
     * MASK 2: 0x00ff00ff
     *
     * Its binary representation is:
     *
     *    00000000 11111111 00000000 11111111
     *
     * This is the opposite of the previous mask.
     *
     * It selects the second byte of every 16-bit pair.
     *
     * n & 0x00ff00ff
     *
     *    Preserves the selected bytes and clears the others.
     *
     * << 8
     *
     * Moves those selected bytes 8 positions to the left.
     *
     *
     * FINAL OR:
     *
     *    ((n & 0xff00ff00) >>> 8)
     *       |
     *    ((n & 0x00ff00ff) << 8)
     *
     * The first part moves the selected upper bytes right.
     * The second part moves the selected lower bytes left.
     *
     * OR combines both results.
     *
     * Result:
     *
     *    [ A ][ B ][ C ][ D ]
     *
     *       becomes
     *
     *    [ B ][ A ][ D ][ C ]
     *
     * Why these exact masks?
     *
     * 0xff00ff00 selects every alternate byte, starting with
     * the leftmost byte.
     *
     * 0x00ff00ff selects the remaining bytes.
     *
     * Together, they cover all 32 bits without overlap.
     */

    n = ((n & 0xff00ff00) >>> 8)
      | ((n & 0x00ff00ff) << 8);


    // ================================================================
    // ROUND 3: SWAP ADJACENT 4-BIT GROUPS (NIBBLES)
    // ================================================================

    /*
     * Now consider each byte as two 4-bit groups.
     *
     * A 4-bit group is called a NIBBLE.
     *
     * Example:
     *
     *    One byte:
     *
     *    [ 1010 ][ 0110 ]
     *      Upper   Lower
     *      nibble  nibble
     *
     * We want to swap the two nibbles in every byte.
     *
     *    Before:
     *    [ A ][ B ][ C ][ D ][ E ][ F ][ G ][ H ]
     *
     *    After:
     *    [ B ][ A ][ D ][ C ][ F ][ E ][ H ][ G ]
     *
     * Each letter represents a 4-bit group.
     *
     *
     * MASK 1: 0xf0f0f0f0
     *
     * Remember:
     *
     *    F = 1111
     *    0 = 0000
     *
     * Therefore:
     *
     *    0xf0f0f0f0
     *
     * In binary:
     *
     *    11110000 11110000 11110000 11110000
     *
     * Notice the repeating pattern:
     *
     *    1111 0000
     *
     * This selects the upper 4 bits of every byte.
     *
     * n & 0xf0f0f0f0
     *
     * Preserves the upper nibble of each byte and clears
     * the lower nibble.
     *
     *
     * >>> 4
     *
     * Moves each selected 4-bit group 4 positions right.
     *
     * This places each upper nibble into the lower nibble's
     * original position.
     *
     *
     * MASK 2: 0x0f0f0f0f
     *
     * In binary:
     *
     *    00001111 00001111 00001111 00001111
     *
     * This selects the lower 4 bits of every byte.
     *
     * n & 0x0f0f0f0f
     *
     * Preserves the lower nibble of each byte.
     *
     *
     * << 4
     *
     * Moves each selected nibble 4 positions left.
     *
     *
     * FINAL OR:
     *
     *    Upper nibbles move right.
     *    Lower nibbles move left.
     *
     * OR combines the two results.
     *
     * Example:
     *
     *    Before: 1010 0110
     *    After:  0110 1010
     *
     * Why these exact masks?
     *
     * We need to select alternating 4-bit groups:
     *
     *    1111 0000 1111 0000 ...
     *    0000 1111 0000 1111 ...
     *
     * These are represented by:
     *
     *    0xf0f0f0f0
     *    0x0f0f0f0f
     *
     * The shift amount is 4 because each group has 4 bits.
     */

    n = ((n & 0xf0f0f0f0) >>> 4)
      | ((n & 0x0f0f0f0f) << 4);


    // ================================================================
    // ROUND 4: SWAP ADJACENT 2-BIT GROUPS
    // ================================================================

    /*
     * Now consider every 4-bit nibble as two 2-bit groups.
     *
     * We want to swap adjacent pairs of bits.
     *
     * Example:
     *
     *    Before:
     *    [ 10 ][ 01 ][ 11 ][ 00 ]
     *
     *    After:
     *    [ 01 ][ 10 ][ 00 ][ 11 ]
     *
     * Each bracket represents a 2-bit group.
     *
     *
     * MASK 1: 0xcccccccc
     *
     * Remember:
     *
     *    C in hexadecimal = 12 in decimal
     *
     *    12 in binary = 1100
     *
     * Therefore:
     *
     *    0xcccccccc
     *
     * In binary:
     *
     *    11001100 11001100 11001100 11001100
     *
     * Notice the repeating pattern:
     *
     *    1100 1100 1100 1100 ...
     *
     * This selects the first 2 bits of every 4-bit nibble.
     *
     * n & 0xcccccccc
     *
     * Preserves those selected 2-bit groups and clears
     * the remaining 2-bit groups.
     *
     *
     * >>> 2
     *
     * Moves every selected 2-bit group 2 positions right.
     *
     *
     * MASK 2: 0x33333333
     *
     * Remember:
     *
     *    3 in hexadecimal = 3 in decimal
     *
     *    3 in binary = 0011
     *
     * Therefore:
     *
     *    0x33333333
     *
     * In binary:
     *
     *    00110011 00110011 00110011 00110011
     *
     * Notice the repeating pattern:
     *
     *    0011 0011 0011 0011 ...
     *
     * This selects the second 2 bits of every 4-bit nibble.
     *
     * n & 0x33333333
     *
     * Preserves those selected 2-bit groups.
     *
     *
     * << 2
     *
     * Moves each selected 2-bit group 2 positions left.
     *
     *
     * FINAL OR:
     *
     * The first part moves one group right.
     * The second part moves its neighboring group left.
     *
     * OR combines the two results.
     *
     * Example:
     *
     *    Before: 10 01
     *    After:  01 10
     *
     * Why these exact masks?
     *
     * We need alternating 2-bit groups:
     *
     *    1100 1100 1100 ...
     *    0011 0011 0011 ...
     *
     * In hexadecimal:
     *
     *    C = 1100
     *    3 = 0011
     *
     * Hence:
     *
     *    0xcccccccc
     *    0x33333333
     *
     * The shift amount is 2 because each group has 2 bits.
     */

    n = ((n & 0xcccccccc) >>> 2)
      | ((n & 0x33333333) << 2);


    // ================================================================
    // ROUND 5: SWAP ADJACENT INDIVIDUAL BITS
    // ================================================================

    /*
     * This is the final round.
     *
     * Every 2-bit group contains two individual bits.
     *
     * Our final task is to swap these individual bits.
     *
     * Example:
     *
     *    Before:
     *    [ 1 ][ 0 ][ 1 ][ 1 ][ 0 ][ 0 ][ 1 ][ 0 ]
     *
     *    After:
     *    [ 0 ][ 1 ][ 1 ][ 1 ][ 0 ][ 0 ][ 0 ][ 1 ]
     *
     *
     * MASK 1: 0xaaaaaaaa
     *
     * Remember:
     *
     *    A in hexadecimal = 10 in decimal
     *
     *    10 in binary = 1010
     *
     * Therefore:
     *
     *    0xaaaaaaaa
     *
     * In binary:
     *
     *    10101010 10101010 10101010 10101010
     *
     * Notice the repeating pattern:
     *
     *    10 10 10 10 10 10 ...
     *
     * This selects every alternate bit.
     *
     * n & 0xaaaaaaaa
     *
     * Preserves the selected bits and clears the remaining bits.
     *
     *
     * >>> 1
     *
     * Moves the selected bits one position right.
     *
     *
     * MASK 2: 0x55555555
     *
     * Remember:
     *
     *    5 in hexadecimal = 5 in decimal
     *
     *    5 in binary = 0101
     *
     * Therefore:
     *
     *    0x55555555
     *
     * In binary:
     *
     *    01010101 01010101 01010101 01010101
     *
     * Notice the repeating pattern:
     *
     *    01 01 01 01 01 01 ...
     *
     * This selects the remaining bits.
     *
     * n & 0x55555555
     *
     * Preserves these bits and clears the others.
     *
     *
     * << 1
     *
     * Moves the selected bits one position left.
     *
     *
     * FINAL OR:
     *
     * One set of bits moves right.
     * The other set moves left.
     *
     * OR combines both results.
     *
     * Every adjacent pair has now been swapped.
     *
     * Example:
     *
     *    Before: 10
     *    After:  01
     *
     * Why these exact masks?
     *
     * We need to select alternating individual bits:
     *
     *    10101010 10101010 ...
     *    01010101 01010101 ...
     *
     * In hexadecimal:
     *
     *    A = 1010
     *    5 = 0101
     *
     * Hence:
     *
     *    0xaaaaaaaa
     *    0x55555555
     *
     * The shift amount is 1 because each group contains
     * exactly one bit.
     */

    n = ((n & 0xaaaaaaaa) >>> 1)
      | ((n & 0x55555555) << 1);


    // ================================================================
    // FINAL RESULT
    // ================================================================

    /*
     * All 5 rounds are complete.
     *
     * We started by swapping 16-bit groups and progressively
     * swapped smaller and smaller groups:
     *
     *    16-bit groups
     *       |
     *       v
     *     8-bit groups
     *       |
     *       v
     *     4-bit groups
     *       |
     *       v
     *     2-bit groups
     *       |
     *       v
     *     1-bit groups
     *
     * Every bit has now moved to its mirror position.
     *
     * For example:
     *
     *    Original:  10010110
     *    Reversed:  01101001
     *
     * IMPORTANT:
     *
     * Java int is signed, but that does not affect the bit pattern.
     * The returned int may be negative when its most significant bit
     * is 1. Its 32 bits are still correctly reversed.
     *
     * Java also provides Integer.reverse(n), which performs the
     * same bit-reversal operation directly.
     */

    return n;
}


/*
 * ================================================================
 * HOW TO REMEMBER THIS ALGORITHM
 * ================================================================
 *
 * 1. REMEMBER THE GROUP SIZES:
 *
 *       16 -> 8 -> 4 -> 2 -> 1
 *
 *    Start with two halves and keep dividing the group size by 2.
 *
 *
 * 2. REMEMBER THE MASK PATTERN:
 *
 *    For every round, create two opposite masks.
 *
 *    Group size = 8:
 *
 *       FF00FF00
 *       00FF00FF
 *
 *    Group size = 4:
 *
 *       F0F0F0F0
 *       0F0F0F0F
 *
 *    Group size = 2:
 *
 *       CCCCCCCC
 *       33333333
 *
 *    Group size = 1:
 *
 *       AAAAAAAA
 *       55555555
 *
 *
 * 3. UNDERSTAND THE HEXADECIMAL DIGITS:
 *
 *       F = 1111
 *       0 = 0000
 *       C = 1100
 *       3 = 0011
 *       A = 1010
 *       5 = 0101
 *
 *    These digits are chosen because their binary representations
 *    create the alternating bit patterns needed by each round.
 *
 *
 * 4. REMEMBER THE GENERAL FORMULA:
 *
 *       (n & LEFT_MASK)  >>> GROUP_SIZE
 *                      |
 *                      OR
 *                      |
 *       (n & RIGHT_MASK) << GROUP_SIZE
 *
 *    The exact masks change in every round, but the operation
 *    remains the same:
 *
 *       1. Select one set of groups using AND.
 *       2. Move them right.
 *       3. Select the complementary groups using AND.
 *       4. Move them left.
 *       5. Combine them using OR.
 *
 *
 * 5. THE MOST IMPORTANT INSIGHT:
 *
 *    We are NOT reversing bits one by one using loops.
 *
 *    We are reversing the order of progressively smaller groups.
 *
 *    First, reverse the order of the two 16-bit halves.
 *    Then reverse the order of 8-bit groups.
 *    Then reverse the order of 4-bit groups.
 *    Then reverse the order of 2-bit groups.
 *    Finally, reverse the order of individual bits.
 *
 *    This gives us a constant-time algorithm with only 5 rounds.
 */
