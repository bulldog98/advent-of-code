package utils.ranges

class LongRangeUnion {
    private val ranges = mutableListOf<LongRange>()

    fun insert(range: LongRange) {
        if (range.isEmpty()) return

        var start = range.first
        var end = range.last

        // find the first range that overlaps or borders the new range
        var i = 0
        while (i < ranges.size && isBeforeWithGap(ranges[i].last, start)) {
            i++
        }

        val mergeStart = i

        // merge all ranges that can be merged.
        while (i < ranges.size && overlapsOrTouches(end, ranges[i])) {
            start = minOf(start, ranges[i].first)
            end = maxOf(end, ranges[i].last)
            i++
        }

        ranges.subList(mergeStart, i).clear()
        ranges.add(mergeStart, start..end)
    }

    fun toList(): List<LongRange> = ranges.toList()

    private fun isBeforeWithGap(rangeEnd: Long, newStart: Long): Boolean =
        rangeEnd < newStart && rangeEnd + 1 < newStart

    private fun overlapsOrTouches(end: Long, range: LongRange): Boolean =
        range.first <= end || range.first == end + 1
}