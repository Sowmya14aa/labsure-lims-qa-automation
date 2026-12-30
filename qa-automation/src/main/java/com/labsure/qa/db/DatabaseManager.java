package com.labsure.qa.db;

import com.labsure.qa.config.ConfigManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reusable JDBC helper for database integrity verification and
 * API-to-Database reconciliation checks.
 */
public final class DatabaseManager {

    private DatabaseManager() {}

    public static Connection openConnection() throws SQLException {
        return DriverManager.getConnection(
                ConfigManager.dbUrl(),
                ConfigManager.dbUser(),
                ConfigManager.dbPassword()
        );
    }

    public static List<Map<String, Object>> query(String sql, Object... params) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int cols = meta.getColumnCount();
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int c = 1; c <= cols; c++) {
                        row.put(meta.getColumnLabel(c), rs.getObject(c));
                    }
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    public static long queryCount(String sql, Object... params) throws SQLException {
        List<Map<String, Object>> rows = query(sql, params);
        if (rows.isEmpty()) return 0;
        Object val = rows.get(0).values().iterator().next();
        return val instanceof Number n ? n.longValue() : Long.parseLong(String.valueOf(val));
    }
}
