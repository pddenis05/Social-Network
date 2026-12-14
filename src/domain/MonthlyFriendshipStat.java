package domain;

import java.time.YearMonth;

/**
 * Represents the count of newly created friendships within a specific month.
 *
 * @param month the {@link YearMonth} period
 * @param count the number of friendships created in that month
 */
public record MonthlyFriendshipStat(YearMonth month, long count) {
}