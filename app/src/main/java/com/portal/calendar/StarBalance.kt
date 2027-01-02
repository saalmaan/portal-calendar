package com.portal.calendar

/** How many stars each person can still spend. Pure logic, so it is unit-tested without Android. */
object StarBalance {
    const val PENDING = "pending"
    const val APPROVED = "approved"
    const val DECLINED = "declined"

    /** Stars asked for by [memberId]; a pending request holds its stars, a declined one frees them. */
    data class Spend(val memberId: String, val cost: Int, val status: String)

    /** Points that earn one more star, so routines count towards rewards too. */
    const val POINTS = 50

    /** [stars] plus what each person's [points] have earned. Points themselves are never used up. */
    fun withPoints(stars: Map<String, Int>, points: Map<String, Int>): Map<String, Int> =
        (stars.keys + points.keys).associateWith { (stars[it] ?: 0) + (points[it] ?: 0) / POINTS }

    /**
     * [banked] is the running total for chores (and spending) old enough to have left the
     * logs, [earned] one member id per logged star.
     */
    fun of(banked: Map<String, Int>, earned: List<String>, spends: List<Spend>): Map<String, Int> {
        val out = HashMap(banked)
        for (m in earned) if (m.isNotEmpty()) out[m] = (out[m] ?: 0) + 1
        for (s in spends) if (s.status != DECLINED) out[s.memberId] = (out[s.memberId] ?: 0) - s.cost
        return out
    }
}
