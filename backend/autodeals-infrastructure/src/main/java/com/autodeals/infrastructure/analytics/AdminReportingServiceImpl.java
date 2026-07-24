package com.autodeals.infrastructure.analytics;

import com.autodeals.application.dto.AdminSalesReportDto;
import com.autodeals.application.dto.TimeSeriesPoint;
import com.autodeals.application.service.AdminReportingService;
import com.autodeals.domain.enums.VehicleCategory;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class AdminReportingServiceImpl implements AdminReportingService {

    private static final String CATEGORY_EXPR = """
            CASE
              WHEN vl.body_type IN ('PICKUP','VAN') THEN 'TRUCK'
              WHEN vl.body_type = 'MOTORCYCLE' THEN 'MOTORCYCLE'
              ELSE 'CAR'
            END
            """;

    private final JdbcTemplate jdbc;

    public AdminReportingServiceImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public AdminSalesReportDto getSalesReport(VehicleCategory category, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(size, 1), 100);
        String categoryFilter = categoryFilterSql(category);
        List<Object> filterArgs = categoryArgs(category);

        AdminSalesReportDto report = new AdminSalesReportDto();

        report.setTotalInventory(nullSafeLong(jdbc.queryForObject(
                "SELECT COUNT(*) FROM vehicle_listings vl WHERE vl.status IN ('ACTIVE','RESERVED','DRAFT') "
                        + categoryFilter,
                Long.class,
                filterArgs.toArray())));

        report.setAuctionsConverted(nullSafeLong(jdbc.queryForObject(
                """
                SELECT COUNT(*) FROM auctions a
                JOIN vehicle_listings vl ON vl.id = a.listing_id
                WHERE a.status IN ('ENDED','SETTLED')
                """ + categoryFilter,
                Long.class,
                filterArgs.toArray())));

        report.setDepositSalesCount(nullSafeLong(jdbc.queryForObject(
                """
                SELECT COUNT(DISTINCT o.id) FROM orders o
                JOIN order_items oi ON oi.order_id = o.id
                JOIN vehicle_listings vl ON vl.id = oi.listing_id
                WHERE o.status IN ('DEPOSIT_PAID','PAID','PROCESSING','COMPLETED')
                """ + categoryFilter,
                Long.class,
                filterArgs.toArray())));

        report.setConvertedSalesCount(nullSafeLong(jdbc.queryForObject(
                """
                SELECT COUNT(DISTINCT o.id) FROM orders o
                JOIN order_items oi ON oi.order_id = o.id
                JOIN vehicle_listings vl ON vl.id = oi.listing_id
                WHERE o.status = 'COMPLETED'
                """ + categoryFilter,
                Long.class,
                filterArgs.toArray())));

        // Deposit revenue = deposit + service charge collected at checkout
        report.setDepositRevenue(nullSafeDecimal(jdbc.queryForObject(
                """
                SELECT COALESCE(SUM(o.amount_due_now), 0) FROM orders o
                WHERE o.id IN (
                  SELECT DISTINCT o2.id FROM orders o2
                  JOIN order_items oi ON oi.order_id = o2.id
                  JOIN vehicle_listings vl ON vl.id = oi.listing_id
                  WHERE o2.status IN ('DEPOSIT_PAID','PAID','PROCESSING','COMPLETED')
                  """ + categoryFilter + """
                )
                """,
                BigDecimal.class,
                filterArgs.toArray())));

        // Full converted sales = vehicle + service charge once remainder paid
        report.setConvertedSalesRevenue(nullSafeDecimal(jdbc.queryForObject(
                """
                SELECT COALESCE(SUM(o.total_amount), 0) FROM orders o
                WHERE o.id IN (
                  SELECT DISTINCT o2.id FROM orders o2
                  JOIN order_items oi ON oi.order_id = o2.id
                  JOIN vehicle_listings vl ON vl.id = oi.listing_id
                  WHERE o2.status = 'COMPLETED'
                  """ + categoryFilter + """
                )
                """,
                BigDecimal.class,
                filterArgs.toArray())));

        report.setInventoryByCategory(jdbc.query(
                """
                SELECT %s AS category, COUNT(*) AS cnt
                FROM vehicle_listings vl
                WHERE vl.status IN ('ACTIVE','RESERVED','DRAFT','SOLD')
                GROUP BY %s
                ORDER BY category
                """.formatted(CATEGORY_EXPR, CATEGORY_EXPR),
                (rs, rowNum) -> new AdminSalesReportDto.CategoryMetric(
                        rs.getString("category"),
                        rs.getLong("cnt"),
                        BigDecimal.ZERO)));

        report.setRevenueByCategory(jdbc.query(
                """
                SELECT %s AS category,
                       COALESCE(SUM(CASE WHEN o.status = 'COMPLETED' THEN o.total_amount ELSE 0 END), 0) AS amount,
                       COUNT(DISTINCT CASE WHEN o.status IN ('DEPOSIT_PAID','PAID','PROCESSING','COMPLETED') THEN o.id END) AS cnt
                FROM orders o
                JOIN order_items oi ON oi.order_id = o.id
                JOIN vehicle_listings vl ON vl.id = oi.listing_id
                GROUP BY %s
                ORDER BY category
                """.formatted(CATEGORY_EXPR, CATEGORY_EXPR),
                (rs, rowNum) -> new AdminSalesReportDto.CategoryMetric(
                        rs.getString("category"),
                        rs.getLong("cnt"),
                        rs.getBigDecimal("amount"))));

        report.setDepositRevenueOverTime(queryRevenueSeries(
                """
                SELECT CAST(o.deposit_paid_at AS DATE) AS d,
                       COALESCE(SUM(o.amount_due_now), 0) AS amount,
                       COUNT(*) AS cnt
                FROM orders o
                JOIN order_items oi ON oi.order_id = o.id
                JOIN vehicle_listings vl ON vl.id = oi.listing_id
                WHERE o.deposit_paid_at IS NOT NULL
                  AND o.status IN ('DEPOSIT_PAID','PAID','PROCESSING','COMPLETED')
                """ + categoryFilter + """
                GROUP BY CAST(o.deposit_paid_at AS DATE)
                ORDER BY d
                """,
                filterArgs));

        report.setConvertedRevenueOverTime(queryRevenueSeries(
                """
                SELECT CAST(o.remainder_paid_at AS DATE) AS d,
                       COALESCE(SUM(o.total_amount), 0) AS amount,
                       COUNT(*) AS cnt
                FROM orders o
                JOIN order_items oi ON oi.order_id = o.id
                JOIN vehicle_listings vl ON vl.id = oi.listing_id
                WHERE o.remainder_paid_at IS NOT NULL
                  AND o.status = 'COMPLETED'
                """ + categoryFilter + """
                GROUP BY CAST(o.remainder_paid_at AS DATE)
                ORDER BY d
                """,
                filterArgs));

        long totalElements = nullSafeLong(jdbc.queryForObject(
                """
                SELECT COUNT(*) FROM vehicle_listings vl
                WHERE vl.status <> 'REMOVED'
                """ + categoryFilter,
                Long.class,
                filterArgs.toArray()));

        int totalPages = (int) Math.ceil(totalElements / (double) safeSize);
        int offset = safePage * safeSize;

        List<Object> pageArgs = new ArrayList<>(filterArgs);
        pageArgs.add(safeSize);
        pageArgs.add(offset);

        List<AdminSalesReportDto.ReportRow> rows = jdbc.query(
                """
                SELECT vl.id, vl.title, vl.body_type, vl.status, vl.price, vl.updated_at,
                       %s AS category,
                       CASE WHEN a.id IS NOT NULL THEN 'AUCTION' ELSE 'FIXED' END AS sale_type,
                       o.status AS order_status,
                       o.amount_due_now AS deposit_revenue,
                       CASE WHEN o.status = 'COMPLETED' THEN o.total_amount ELSE NULL END AS converted_revenue
                FROM vehicle_listings vl
                LEFT JOIN auctions a ON a.listing_id = vl.id
                LEFT JOIN (
                  SELECT oi.listing_id, o.status, o.amount_due_now, o.total_amount,
                         ROW_NUMBER() OVER (PARTITION BY oi.listing_id ORDER BY o.created_at DESC) AS rn
                  FROM order_items oi
                  JOIN orders o ON o.id = oi.order_id
                ) o ON o.listing_id = vl.id AND o.rn = 1
                WHERE vl.status <> 'REMOVED'
                %s
                ORDER BY vl.updated_at DESC
                LIMIT ? OFFSET ?
                """.formatted(CATEGORY_EXPR, categoryFilter),
                (rs, rowNum) -> {
                    AdminSalesReportDto.ReportRow row = new AdminSalesReportDto.ReportRow();
                    row.setListingId(UUID.fromString(rs.getString("id")));
                    row.setTitle(rs.getString("title"));
                    row.setBodyType(rs.getString("body_type"));
                    row.setListingStatus(rs.getString("status"));
                    row.setListPrice(rs.getBigDecimal("price"));
                    row.setCategory(rs.getString("category"));
                    row.setSaleType(rs.getString("sale_type"));
                    row.setOrderStatus(rs.getString("order_status"));
                    row.setDepositRevenue(rs.getBigDecimal("deposit_revenue"));
                    row.setConvertedRevenue(rs.getBigDecimal("converted_revenue"));
                    Timestamp updated = rs.getTimestamp("updated_at");
                    if (updated != null) {
                        row.setUpdatedAt(updated.toInstant());
                    }
                    return row;
                },
                pageArgs.toArray());

        report.setRows(rows);
        report.setPage(safePage);
        report.setSize(safeSize);
        report.setTotalElements(totalElements);
        report.setTotalPages(Math.max(totalPages, 1));
        return report;
    }

    private List<TimeSeriesPoint> queryRevenueSeries(String sql, List<Object> args) {
        List<TimeSeriesPoint> points = jdbc.query(sql, (rs, rowNum) -> {
            TimeSeriesPoint p = new TimeSeriesPoint();
            LocalDate d = rs.getDate("d").toLocalDate();
            p.setDate(d);
            p.setAmount(rs.getBigDecimal("amount"));
            p.setCount(rs.getLong("cnt"));
            return p;
        }, args.toArray());
        return points != null ? points : List.of();
    }

    private static String categoryFilterSql(VehicleCategory category) {
        if (category == null) {
            return "";
        }
        return switch (category) {
            case TRUCK -> " AND vl.body_type IN ('PICKUP','VAN') ";
            case MOTORCYCLE -> " AND vl.body_type = 'MOTORCYCLE' ";
            case CAR -> " AND vl.body_type NOT IN ('PICKUP','VAN','MOTORCYCLE') ";
        };
    }

    private static List<Object> categoryArgs(VehicleCategory category) {
        return new ArrayList<>();
    }

    private static long nullSafeLong(Long value) {
        return value == null ? 0L : value;
    }

    private static BigDecimal nullSafeDecimal(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
