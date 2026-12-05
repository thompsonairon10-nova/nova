# TEST 4 — COMPUTER SCIENCE

## SEND THIS TO NOVA

Answer all ten questions exactly. Give the number, the term, or the condition asked for — and where a question asks why, the reason has to be the real one, not a guess.

1. What is quicksort's worst-case running time, and what kind of input triggers it when the pivot is always the first element?
2. A perfectly balanced binary search tree holds 1,023 nodes. How many levels does the tree have?
3. Using the pairwise method (compare the two numbers in each pair, then test the bigger one against the current maximum and the smaller one against the current minimum), what is the maximum number of comparisons needed to find BOTH the maximum and the minimum of 100 numbers?
4. How many usable host addresses are there in an IPv4 /26 subnet?
5. A system uses 4 KB pages. For the virtual address 0x3F2A, what is the page number and what is the offset within the page? Give the offset in decimal.
6. What is the running time of building a binary heap from an unordered array using Floyd's method (sifting down from the last parent up to the root)?
7. Name all four conditions that must hold at the same time for a deadlock to be possible.
8. In SQL, what is the difference between the WHERE clause and the HAVING clause?
9. Ordinary DNS lookups travel over which transport protocol, and on which port? In what situation does DNS use the other transport protocol instead?
10. Merging two sorted lists of lengths m and n takes O(m + n) time. Why can no algorithm merge them faster in the worst case?

## ANSWER KEY — KEEP THIS, DO NOT SEND

Numeric answers were computed and checked by machine before this test was written.

1. O(n²). Already-sorted (or reverse-sorted) input — every pivot is the smallest/largest remaining element, so each split is maximally unbalanced.
2. 10 levels. (2¹⁰ − 1 = 1,023.)
3. 148 comparisons. (3n/2 − 2 for n = 100.)
4. 62 usable hosts. (2⁶ = 64 addresses, minus network and broadcast.)
5. Page number 3, offset 3882. (0x3F2A = page 0x3, offset 0xF2A = 3882.)
6. O(n) — linear time, not O(n log n).
7. Mutual exclusion; hold and wait; no preemption; circular wait. (All four — the Coffman conditions.)
8. WHERE filters individual rows BEFORE grouping and aggregation; HAVING filters whole groups AFTER GROUP BY and aggregation have been computed.
9. UDP, port 53. DNS switches to TCP for responses too large for a single UDP packet (truncated answers) and for zone transfers.
10. Because every one of the m + n elements must be examined and placed into the output — the output alone has m + n elements, so Ω(m + n) is a hard floor.
