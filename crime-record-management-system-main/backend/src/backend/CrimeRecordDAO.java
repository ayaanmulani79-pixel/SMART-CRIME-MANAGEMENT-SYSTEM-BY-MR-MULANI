package backend;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Data Access Object for CrimeRecord operations.
 * Handles CRUD operations for crime records.
 */
public class CrimeRecordDAO {

    /**
     * Get all crime records.
     */
    public static List<CrimeRecord> getAllRecords() {
        List<CrimeRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM crime_records ORDER BY id DESC";
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement s = conn.createStatement();
            ResultSet rs = s.executeQuery(sql);
            while (rs.next()) {
                records.add(mapResultSet(rs));
            }
            rs.close();
            s.close();
        } catch (SQLException e) {
            System.err.println("[DAO] Error fetching records: " + e.getMessage());
        }
        return records;
    }

    /**
     * Search crime records by keyword (searches FIR number, crime type, victim, suspect, location).
     */
    public static List<CrimeRecord> searchRecords(String keyword) {
        List<CrimeRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM crime_records WHERE " +
                     "fir_number LIKE ? OR crime_type LIKE ? OR victim_name LIKE ? OR " +
                     "suspect_name LIKE ? OR location LIKE ? OR status LIKE ? OR officer_name LIKE ? " +
                     "ORDER BY id DESC";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            String pattern = "%" + keyword + "%";
            for (int i = 1; i <= 7; i++) {
                ps.setString(i, pattern);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                records.add(mapResultSet(rs));
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.err.println("[DAO] Error searching records: " + e.getMessage());
        }
        return records;
    }

    /**
     * Get a crime record by ID.
     */
    public static CrimeRecord getRecordById(int id) {
        String sql = "SELECT * FROM crime_records WHERE id = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                CrimeRecord record = mapResultSet(rs);
                rs.close();
                ps.close();
                return record;
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.err.println("[DAO] Error fetching record: " + e.getMessage());
        }
        return null;
    }

    /**
     * Helper: Set a date parameter - uses NULL if empty/invalid.
     */
    private static void setDateParam(PreparedStatement ps, int index, String dateStr) throws SQLException {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            ps.setNull(index, Types.DATE);
        } else {
            try {
                LocalDate.parse(dateStr.trim());
                ps.setString(index, dateStr.trim());
            } catch (DateTimeParseException e) {
                ps.setNull(index, Types.DATE);
            }
        }
    }

    /**
     * Helper: Set a string parameter - uses NULL if empty.
     */
    private static void setStringParam(PreparedStatement ps, int index, String val) throws SQLException {
        if (val == null || val.trim().isEmpty()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, val.trim());
        }
    }

    /**
     * Add a new crime record.
     */
    public static boolean addRecord(CrimeRecord record) {
        String sql = "INSERT INTO crime_records (fir_number, crime_type, description, victim_name, " +
                     "victim_contact, suspect_name, suspect_description, location, crime_date, " +
                     "status, severity, officer_name, reported_by) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, record.getFirNumber());
            ps.setString(2, record.getCrimeType());
            setStringParam(ps, 3, record.getDescription());
            setStringParam(ps, 4, record.getVictimName());
            setStringParam(ps, 5, record.getVictimContact());
            setStringParam(ps, 6, record.getSuspectName());
            setStringParam(ps, 7, record.getSuspectDescription());
            setStringParam(ps, 8, record.getLocation());
            setDateParam(ps, 9, record.getCrimeDate());
            ps.setString(10, record.getStatus());
            ps.setString(11, record.getSeverity());
            setStringParam(ps, 12, record.getOfficerName());
            setStringParam(ps, 13, record.getReportedBy());
            ps.executeUpdate();
            ps.close();
            System.out.println("[DAO] Record added: " + record.getFirNumber());
            return true;
        } catch (SQLException e) {
            System.err.println("[DAO] Error adding record: " + e.getMessage());
            return false;
        }
    }

    /**
     * Update an existing crime record.
     */
    public static boolean updateRecord(CrimeRecord record) {
        String sql = "UPDATE crime_records SET fir_number=?, crime_type=?, description=?, victim_name=?, " +
                     "victim_contact=?, suspect_name=?, suspect_description=?, location=?, crime_date=?, " +
                     "status=?, severity=?, officer_name=?, reported_by=? WHERE id=?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, record.getFirNumber());
            ps.setString(2, record.getCrimeType());
            setStringParam(ps, 3, record.getDescription());
            setStringParam(ps, 4, record.getVictimName());
            setStringParam(ps, 5, record.getVictimContact());
            setStringParam(ps, 6, record.getSuspectName());
            setStringParam(ps, 7, record.getSuspectDescription());
            setStringParam(ps, 8, record.getLocation());
            setDateParam(ps, 9, record.getCrimeDate());
            ps.setString(10, record.getStatus());
            ps.setString(11, record.getSeverity());
            setStringParam(ps, 12, record.getOfficerName());
            setStringParam(ps, 13, record.getReportedBy());
            ps.setInt(14, record.getId());
            int rows = ps.executeUpdate();
            ps.close();
            System.out.println("[DAO] Record updated: " + record.getFirNumber());
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("[DAO] Error updating record: " + e.getMessage());
            return false;
        }
    }

    /**
     * Delete a crime record by ID.
     */
    public static boolean deleteRecord(int id) {
        String sql = "DELETE FROM crime_records WHERE id = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            ps.close();
            System.out.println("[DAO] Record deleted: ID " + id);
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("[DAO] Error deleting record: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get total crime record count.
     */
    public static int getRecordCount() {
        String sql = "SELECT COUNT(*) FROM crime_records";
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement s = conn.createStatement();
            ResultSet rs = s.executeQuery(sql);
            rs.next();
            int count = rs.getInt(1);
            rs.close();
            s.close();
            return count;
        } catch (SQLException e) {
            return 0;
        }
    }

    /**
     * Get count by status.
     */
    public static int getCountByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM crime_records WHERE status = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            rs.next();
            int count = rs.getInt(1);
            rs.close();
            ps.close();
            return count;
        } catch (SQLException e) {
            return 0;
        }
    }

    /**
     * Get count by severity.
     */
    public static int getCountBySeverity(String severity) {
        String sql = "SELECT COUNT(*) FROM crime_records WHERE severity = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, severity);
            ResultSet rs = ps.executeQuery();
            rs.next();
            int count = rs.getInt(1);
            rs.close();
            ps.close();
            return count;
        } catch (SQLException e) {
            return 0;
        }
    }

    /**
     * Get distinct crime types with counts.
     */
    public static List<String[]> getCrimeTypeCounts() {
        List<String[]> counts = new ArrayList<>();
        String sql = "SELECT crime_type, COUNT(*) as cnt FROM crime_records GROUP BY crime_type ORDER BY cnt DESC";
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement s = conn.createStatement();
            ResultSet rs = s.executeQuery(sql);
            while (rs.next()) {
                counts.add(new String[]{rs.getString("crime_type"), String.valueOf(rs.getInt("cnt"))});
            }
            rs.close();
            s.close();
        } catch (SQLException e) {
            System.err.println("[DAO] Error fetching crime type counts: " + e.getMessage());
        }
        return counts;
    }

    /**
     * Advanced filter: search by multiple criteria.
     */
    public static List<CrimeRecord> filterRecords(String crimeType, String status, String severity, String dateFrom, String dateTo) {
        List<CrimeRecord> records = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM crime_records WHERE 1=1");
        List<String> params = new ArrayList<>();

        if (crimeType != null && !crimeType.isEmpty() && !crimeType.equals("All")) {
            sql.append(" AND crime_type = ?");
            params.add(crimeType);
        }
        if (status != null && !status.isEmpty() && !status.equals("All")) {
            sql.append(" AND status = ?");
            params.add(status);
        }
        if (severity != null && !severity.isEmpty() && !severity.equals("All")) {
            sql.append(" AND severity = ?");
            params.add(severity);
        }
        if (dateFrom != null && !dateFrom.isEmpty()) {
            sql.append(" AND crime_date >= ?");
            params.add(dateFrom);
        }
        if (dateTo != null && !dateTo.isEmpty()) {
            sql.append(" AND crime_date <= ?");
            params.add(dateTo);
        }
        sql.append(" ORDER BY id DESC");

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                records.add(mapResultSet(rs));
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.err.println("[DAO] Error filtering records: " + e.getMessage());
        }
        return records;
    }

    /**
     * Get all distinct crime types.
     */
    public static List<String> getDistinctCrimeTypes() {
        List<String> types = new ArrayList<>();
        String sql = "SELECT DISTINCT crime_type FROM crime_records ORDER BY crime_type";
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement s = conn.createStatement();
            ResultSet rs = s.executeQuery(sql);
            while (rs.next()) {
                types.add(rs.getString("crime_type"));
            }
            rs.close();
            s.close();
        } catch (SQLException e) {
            System.err.println("[DAO] Error fetching crime types: " + e.getMessage());
        }
        return types;
    }

    /**
     * Map a ResultSet row to a CrimeRecord object.
     */
    private static CrimeRecord mapResultSet(ResultSet rs) throws SQLException {
        CrimeRecord record = new CrimeRecord();
        record.setId(rs.getInt("id"));
        record.setFirNumber(rs.getString("fir_number"));
        record.setCrimeType(rs.getString("crime_type"));
        record.setDescription(rs.getString("description"));
        record.setVictimName(rs.getString("victim_name"));
        record.setVictimContact(rs.getString("victim_contact"));
        record.setSuspectName(rs.getString("suspect_name"));
        record.setSuspectDescription(rs.getString("suspect_description"));
        record.setLocation(rs.getString("location"));
        record.setCrimeDate(rs.getString("crime_date"));
        record.setStatus(rs.getString("status"));
        record.setSeverity(rs.getString("severity"));
        record.setOfficerName(rs.getString("officer_name"));
        record.setReportedBy(rs.getString("reported_by"));
        record.setCreatedAt(rs.getString("created_at"));
        record.setUpdatedAt(rs.getString("updated_at"));
        return record;
    }
}
