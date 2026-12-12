package aoc.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * A range of values from lo to hi (inclusive), each carrying the same count: for example, how many starting values
 * have reached each value in the range so far. Unlike {@link RangeFinder}, which takes the union of ranges, overlapping
 * counted ranges add up: see {@link #combine(List)}.
 */
public record CountedRange(long lo, long hi, long count) {
    public boolean isEmpty() {
        return lo > hi;
    }

    public boolean contains(long value) {
        return lo <= value && value <= hi;
    }

    /** How many values the range covers. */
    public long size() {
        return isEmpty() ? 0 : hi - lo + 1;
    }

    /**
     * Adds up overlapping ranges into disjoint ones, in order, merging neighbours that end up with the same count and
     * leaving out values whose count comes to zero. Each range adds its count where it starts and takes it away just
     * past where it ends; a running total then gives the count between consecutive boundaries.
     */
    public static List<CountedRange> combine(List<CountedRange> ranges) {
        TreeMap<Long, Long> changes = new TreeMap<>();
        for (CountedRange range : ranges) {
            if (range.isEmpty()) continue;
            changes.merge(range.lo(), range.count(), Long::sum);
            changes.merge(range.hi() + 1, -range.count(), Long::sum);
        }

        List<CountedRange> result = new ArrayList<>();
        long count = 0;
        Long lo = null;
        for (Map.Entry<Long, Long> change : changes.entrySet()) {
            if (lo != null && count != 0) {
                long hi = change.getKey() - 1;
                CountedRange last = result.isEmpty() ? null : result.getLast();
                if (last != null && last.count() == count && last.hi() + 1 == lo) {
                    result.set(result.size() - 1, new CountedRange(last.lo(), hi, count));
                } else {
                    result.add(new CountedRange(lo, hi, count));
                }
            }
            count += change.getValue();
            lo = change.getKey();
        }
        return result;
    }
}
