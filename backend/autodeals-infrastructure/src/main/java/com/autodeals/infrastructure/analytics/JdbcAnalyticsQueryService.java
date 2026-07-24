package com.autodeals.infrastructure.analytics;

import com.autodeals.application.dto.AdminDashboardMetrics;
import com.autodeals.application.dto.TimeSeriesPoint;
import com.autodeals.application.dto.UserDashboardMetrics;
import com.autodeals.application.service.AnalyticsQueryService;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * High-performance analytics via JdbcTemplate (Dapper equivalent).
 *
 * <p>SQL is written for PostgreSQL (window functions / date_trunc).
 * H2 local profile uses compatible CASE WHEN aggregations where needed;
 * prefer running against PostgreSQL 16 via docker-compose for full fidelity.
 */
@Service
public class JdbcAnalyticsQueryService implements AnalyticsQueryService {

    private final JdbcTemplate jdbc;

    public JdbcAnalyticsQueryService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public UserDashboardMetrics getUserDashboard(UUID userId) {
        UserDashboardMetrics m = new UserDashboardMetrics();
        m.setUserId(userId);

        m.setActiveListings(nullSafeLong(jdbc.queryForObject(
                "SELECT COUNT(*) FROM vehicle_listings WHERE seller_id = ? AND status = 'ACTIVE'",
                Long.class, userId)));
        m.setSoldListings(nullSafeLong(jdbc.queryForObject(
                "SELECT COUNT(*) FROM vehicle_listings WHERE seller_id = ? AND status = 'SOLD'",
                Long.class, userId)));
        m.setTotalViews(nullSafeLong(jdbc.queryForObject(
                "SELECT COALESCE(SUM(view_count), 0) FROM vehicle_listings WHERE seller_id = ?",
                Long.class, userId)));
        m.setActiveBids(nullSafeLong(jdbc.queryForObject(
                """
                SELECT COUNT(DISTINCT b.auction_id) FROM bids b
                JOIN auctions a ON a.id = b.auction_id
                WHERE b.bidder_id = ? AND a.status = 'LIVE'
                """,
                Long.class, userId)));
        m.setWinningBids(nullSafeLong(jdbc.queryForObject(
                "SELECT COUNT(*) FROM bids WHERE bidder_id = ? AND is_winning = TRUE",
                Long.class, userId)));
        m.setOpenOrders(nullSafeLong(jdbc.queryForObject(
                """
                SELECT COUNT(*) FROM orders WHERE buyer_id = ?
                AND status IN ('PENDING_PAYMENT','PAID','PROCESSING')
                """,
                Long.class, userId)));
        m.setTotalSpent(nullSafeDecimal(jdbc.queryForObject(
                """
                SELECT COALESCE(SUM(total_amount), 0) FROM orders
                WHERE buyer_id = ? AND status IN ('PAID','PROCESSING','COMPLETED')
                """,
                BigDecimal.class, userId)));
        m.setTotalEarned(nullSafeDecimal(jdbc.queryForObject(
                """
                SELECT COALESCE(SUM(oi.line_total), 0)
                FROM order_items oi
                JOIN orders o ON o.id = oi.order_id
                JOIN vehicle_listings vl ON vl.id = oi.listing_id
                WHERE vl.seller_id = ? AND o.status IN ('PAID','PROCESSING','COMPLETED')
                """,
                BigDecimal.class, userId)));

        // Listing views over time — approximate using listing created_at buckets + view_count
        // PostgreSQL: date_trunc; H2: CAST(created_at AS DATE)
        List<TimeSeriesPoint> views = jdbc.query(
                """
                SELECT CAST(created_at AS DATE) AS d,
                       COALESCE(SUM(view_count), 0) AS c
                FROM vehicle_listings
                WHERE seller_id = ?
                  AND created_at >= CURRENT_TIMESTAMP - INTERVAL '30' DAY
                GROUP BY CAST(created_at AS DATE)
                ORDER BY d
                """,
                (rs, rowNum) -> {
                    Date d = rs.getDate("d");
                    return new TimeSeriesPoint(d != null ? d.toLocalDate() : LocalDate.now(), rs.getLong("c"));
                },
                userId);
        m.setViewsOverTime(views);
        return m;
    }

    @Override
    public AdminDashboardMetrics getAdminDashboard() {
        AdminDashboardMetrics m = new AdminDashboardMetrics();

        // Platform MRR proxy: sum of platform_fee from paid orders in last 30 days annualized / 12
        BigDecimal last30Fees = nullSafeDecimal(jdbc.queryForObject(
                """
                SELECT COALESCE(SUM(platform_fee), 0) FROM orders
                WHERE status IN ('PAID','PROCESSING','COMPLETED')
                  AND paid_at >= CURRENT_TIMESTAMP - INTERVAL '30' DAY
                """,
                BigDecimal.class));
        m.setMrr(last30Fees);
        m.setPlatformRevenue(nullSafeDecimal(jdbc.queryForObject(
                """
                SELECT COALESCE(SUM(platform_fee), 0) FROM orders
                WHERE status IN ('PAID','PROCESSING','COMPLETED')
                """,
                BigDecimal.class)));
        m.setGrossMerchandiseValue(nullSafeDecimal(jdbc.queryForObject(
                """
                SELECT COALESCE(SUM(subtotal), 0) FROM orders
                WHERE status IN ('PAID','PROCESSING','COMPLETED')
                """,
                BigDecimal.class)));

        m.setTotalUsers(nullSafeLong(jdbc.queryForObject("SELECT COUNT(*) FROM users", Long.class)));
        m.setNewUsersThisMonth(nullSafeLong(jdbc.queryForObject(
                """
                SELECT COUNT(*) FROM users
                WHERE created_at >= CURRENT_TIMESTAMP - INTERVAL '30' DAY
                """,
                Long.class)));

        long prevMonthUsers = nullSafeLong(jdbc.queryForObject(
                """
                SELECT COUNT(*) FROM users
                WHERE created_at >= CURRENT_TIMESTAMP - INTERVAL '60' DAY
                  AND created_at < CURRENT_TIMESTAMP - INTERVAL '30' DAY
                """,
                Long.class));
        double growth = prevMonthUsers == 0 ? (m.getNewUsersThisMonth() > 0 ? 100.0 : 0.0)
                : ((double) m.getNewUsersThisMonth() - prevMonthUsers) / prevMonthUsers * 100.0;
        m.setUserGrowthPercent(Math.round(growth * 100.0) / 100.0);

        m.setTotalListings(nullSafeLong(jdbc.queryForObject(
                "SELECT COUNT(*) FROM vehicle_listings", Long.class)));
        m.setNewListingsThisWeek(nullSafeLong(jdbc.queryForObject(
                """
                SELECT COUNT(*) FROM vehicle_listings
                WHERE created_at >= CURRENT_TIMESTAMP - INTERVAL '7' DAY
                """,
                Long.class)));
        // Listing velocity: avg new listings per day over last 7 days
        m.setListingVelocity(Math.round((m.getNewListingsThisWeek() / 7.0) * 100.0) / 100.0);

        m.setTotalBids(nullSafeLong(jdbc.queryForObject("SELECT COUNT(*) FROM bids", Long.class)));
        m.setConvertedBids(nullSafeLong(jdbc.queryForObject(
                "SELECT COUNT(*) FROM bids WHERE is_winning = TRUE", Long.class)));
        m.setBidConversionRate(m.getTotalBids() == 0 ? 0.0
                : Math.round((m.getConvertedBids() * 10000.0 / m.getTotalBids())) / 100.0);

        m.setOpenReports(nullSafeLong(jdbc.queryForObject(
                "SELECT COUNT(*) FROM reports WHERE resolved = FALSE", Long.class)));
        m.setOpenDisputes(nullSafeLong(jdbc.queryForObject(
                "SELECT COUNT(*) FROM disputes WHERE status IN ('OPEN','UNDER_REVIEW')", Long.class)));

        m.setUserGrowthOverTime(jdbc.query(
                """
                SELECT CAST(created_at AS DATE) AS d, COUNT(*) AS c
                FROM users
                WHERE created_at >= CURRENT_TIMESTAMP - INTERVAL '30' DAY
                GROUP BY CAST(created_at AS DATE)
                ORDER BY d
                """,
                (rs, rowNum) -> new TimeSeriesPoint(rs.getDate("d").toLocalDate(), rs.getLong("c"))));

        m.setRevenueOverTime(jdbc.query(
                """
                SELECT CAST(paid_at AS DATE) AS d, COUNT(*) AS c, COALESCE(SUM(platform_fee), 0) AS amt
                FROM orders
                WHERE paid_at IS NOT NULL
                  AND paid_at >= CURRENT_TIMESTAMP - INTERVAL '30' DAY
                GROUP BY CAST(paid_at AS DATE)
                ORDER BY d
                """,
                (rs, rowNum) -> new TimeSeriesPoint(
                        rs.getDate("d").toLocalDate(),
                        rs.getLong("c"),
                        rs.getBigDecimal("amt"))));

        m.setViewsOverTime(jdbc.query(
                """
                SELECT CAST(created_at AS DATE) AS d, COALESCE(SUM(view_count), 0) AS c
                FROM vehicle_listings
                WHERE created_at >= CURRENT_TIMESTAMP - INTERVAL '30' DAY
                GROUP BY CAST(created_at AS DATE)
                ORDER BY d
                """,
                (rs, rowNum) -> new TimeSeriesPoint(rs.getDate("d").toLocalDate(), rs.getLong("c"))));

        return m;
    }

    private static long nullSafeLong(Long v) {
        return v == null ? 0L : v;
    }

    private static BigDecimal nullSafeDecimal(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }
}
