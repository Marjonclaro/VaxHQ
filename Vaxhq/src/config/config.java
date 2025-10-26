package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class config {

    private static final Scanner sc = new Scanner(System.in);
    
    //-----------------------------------------------
    // DATABASE CONNECTION METHOD
    //-----------------------------------------------
public static Connection connectDB() {
    Connection con = null;
    try {
        Class.forName("org.sqlite.JDBC");
        con = DriverManager.getConnection("jdbc:sqlite:vaxhq.db");
        System.out.println("Connection Successful");
    } catch (Exception e) {
        System.out.println("Connection Failed: " + e);
    }
    return con;
}
    //-----------------------------------------------
    // HELPER METHOD FOR PREPARED STATEMENT VALUES
    //-----------------------------------------------
    private void setPreparedStatementValues(PreparedStatement pstmt, Object... values) throws SQLException {
        for (int i = 0; i < values.length; i++) {
            if (values[i] instanceof Integer) {
                pstmt.setInt(i + 1, (Integer) values[i]);
            } else if (values[i] instanceof Double) {
                pstmt.setDouble(i + 1, (Double) values[i]);
            } else if (values[i] instanceof Float) {
                pstmt.setFloat(i + 1, (Float) values[i]);
            } else if (values[i] instanceof Long) {
                pstmt.setLong(i + 1, (Long) values[i]);
            } else if (values[i] instanceof Boolean) {
                pstmt.setBoolean(i + 1, (Boolean) values[i]);
            } else if (values[i] instanceof java.util.Date) {
                pstmt.setDate(i + 1, new java.sql.Date(((java.util.Date) values[i]).getTime()));
            } else if (values[i] instanceof java.sql.Date) {
                pstmt.setDate(i + 1, (java.sql.Date) values[i]);
            } else if (values[i] instanceof java.sql.Timestamp) {
                pstmt.setTimestamp(i + 1, (java.sql.Timestamp) values[i]);
            } else {
                // Default to String for other types, including nulls
                pstmt.setString(i + 1, values[i] != null ? values[i].toString() : null);
            }
        }
    }
    
    //-----------------------------------------------
    // ADD RECORD METHOD (INSERT)
    //-----------------------------------------------
    public void addRecord(String sql, Object... values) {
        try (Connection conn = connectDB(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            setPreparedStatementValues(pstmt, values);
            pstmt.executeUpdate();
            System.out.println("Record added successfully!");
        } catch (SQLException e) {
            System.out.println("Error adding record: " + e.getMessage());
        }
    }

    //-----------------------------------------------
    // ADD RECORD AND RETURN ID METHOD
    //-----------------------------------------------
    public int addRecordAndReturnId(String query, Object... params) {
        int generatedId = -1;
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {

            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        generatedId = rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error inserting record: " + e.getMessage());
        }
        return generatedId;
    }

    //-----------------------------------------------
    // UPDATE RECORD METHOD (UPDATE)
    //-----------------------------------------------
    public void updateRecord(String sql, Object... values) {
        try (Connection conn = connectDB(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            setPreparedStatementValues(pstmt, values);
            pstmt.executeUpdate();
            System.out.println("Record updated successfully!");
        } catch (SQLException e) {
            System.out.println("Error updating record: " + e.getMessage());
        }
    }
    
    //-----------------------------------------------
    // DELETE RECORD METHOD (DELETE)
    //-----------------------------------------------
    public void deleteRecord(String sql, Object... values) {
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < values.length; i++) {
                if (values[i] instanceof Integer) {
                    pstmt.setInt(i + 1, (Integer) values[i]);
                } else {
                    pstmt.setString(i + 1, values[i].toString());
                }
            }

            pstmt.executeUpdate();
            System.out.println("Record deleted successfully!");
        } catch (SQLException e) {
            System.out.println("Error deleting record: " + e.getMessage());
        }
    }

    //-----------------------------------------------
    // FETCH RECORDS METHOD (SELECT) - For dynamic viewing/login
    //-----------------------------------------------
    public List<Map<String, Object>> fetchRecords(String sqlQuery, Object... values) {
        List<Map<String, Object>> records = new ArrayList<>();

        try (Connection conn = this.connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sqlQuery)) {

            for (int i = 0; i < values.length; i++) {
                pstmt.setObject(i + 1, values[i]);
            }

            ResultSet rs = pstmt.executeQuery();
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    row.put(metaData.getColumnName(i), rs.getObject(i));
                }
                records.add(row);
            }

        } catch (SQLException e) {
            System.out.println("Error fetching records: " + e.getMessage());
        }

        return records;
    }

    //-----------------------------------------------
    // VIEW RECORDS METHOD (DISPLAY)
    //-----------------------------------------------
    public void viewRecords(String sqlQuery, String[] columnHeaders, String[] columnNames, Object... values) {
        if (columnHeaders.length != columnNames.length) {
            System.out.println("Error: Mismatch between column headers and column names.");
            return;
        }

        try (Connection conn = this.connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sqlQuery)) {
            
            setPreparedStatementValues(pstmt, values);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                
                int colWidth = 20;
                String lineSeparator = new String(new char[colWidth * columnHeaders.length + columnHeaders.length + 1]).replace('\0', '-');

                StringBuilder headerLine = new StringBuilder();
                headerLine.append(lineSeparator).append("\n| ");
                for (String header : columnHeaders) {
                    headerLine.append(String.format("%-" + colWidth + "s | ", header)); 
                }
                headerLine.append("\n").append(lineSeparator);
                System.out.println(headerLine.toString());

                while (rs.next()) {
                    StringBuilder row = new StringBuilder("| ");
                    for (String colName : columnNames) {
                        String value = rs.getString(colName); 
                        row.append(String.format("%-" + colWidth + "s | ", value != null ? value : "")); 
                    }
                    System.out.println(row.toString());
                }
                System.out.println(lineSeparator);
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving records: " + e.getMessage());
        }
    }
    
    //-----------------------------------------------
    // GET SINGLE VALUE METHOD (e.g., for COUNT, AVG, or one specific cell)
    //-----------------------------------------------
    public double getSingleValue(String sql, Object... params) {
        double result = 0.0;
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            setPreparedStatementValues(pstmt, params);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    result = rs.getDouble(1);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving single value: " + e.getMessage());
        }
        return result;
    }

    //-----------------------------------------------
    // PASSWORD HASHING METHOD
    //-----------------------------------------------
    public static String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashedBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            System.out.println("Error hashing password: " + e.getMessage());
            return null;
        }
    }
    
    //-----------------------------------------------
    // MENU ACTIONS (from your previous code)
    //-----------------------------------------------
    public void addStudents() {
        Scanner sc = new Scanner(System.in);
        config conf = new config();
        System.out.print("Student First Name: ");
        String fname = sc.next();
        System.out.print("Student Last Name: ");
        String lname = sc.next();
        System.out.print("Student Email: ");
        String email = sc.next();
        System.out.print("Student Status: ");
        String status = sc.next();
        
        String sql = "INSERT INTO Student (s_fname, s_lname, s_email, s_status) VALUES (?, ?, ?, ?)";
        conf.addRecord(sql, fname, lname, email, status);
    }
    
    public static void viewPatients() {
        config conf = new config();
        String patientQry = "SELECT * FROM tbl_patients";
        String[] patientH = {"ID", "Name", "Date of Birth", "Contact"};
        String[] patientC = {"patient_id", "patient_name", "date_of_birth", "contact_info"};
        conf.viewRecords(patientQry, patientH, patientC);
    }

    public static void addPatient() {
        config conf = new config();
        System.out.println("\n--- Add New Patient ---");
        System.out.print("Enter Patient Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Date of Birth (YYYY-MM-DD): ");
        String dob = sc.nextLine();
        System.out.print("Enter Contact Info: ");
        String contact = sc.nextLine();

        String sqlInsert = "INSERT INTO tbl_patients (patient_name, date_of_birth, contact_info) VALUES (?, ?, ?)";
        conf.addRecord(sqlInsert, name, dob, contact);
    }
}s