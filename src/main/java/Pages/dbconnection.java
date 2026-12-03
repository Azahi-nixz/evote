package Pages;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class dbconnection {

    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashed = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashed) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return password;
        }
    }

    public static Connection connect() {
        Connection con = null;
        try {
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/swing_demo", "root", "");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return con;
    }

    public static void createDatabase() {
        try {
            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/", "root", "");
            PreparedStatement stmt = con.prepareStatement(
                    "CREATE DATABASE IF NOT EXISTS swing_demo");
            stmt.executeUpdate();
            con.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void createTables() {

        try {
            Connection con = connect();

            String[] tables = {
                "CREATE TABLE IF NOT EXISTS users ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "username VARCHAR(100) NOT NULL UNIQUE, "
                    + "password VARCHAR(100) NOT NULL, "
                    + "region VARCHAR(100), "
                    + "age INT DEFAULT 0, "
                    + "is_verified TINYINT(1) DEFAULT 0"
                    + ")",

                "CREATE TABLE IF NOT EXISTS candidates ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "name VARCHAR(50) NOT NULL, "
                    + "party VARCHAR(50), "
                    + "position VARCHAR(50)"
                    + ")",

                "CREATE TABLE IF NOT EXISTS election_settings ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "is_started TINYINT(1) DEFAULT 0"
                    + ")",

                "CREATE TABLE IF NOT EXISTS votes ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "username VARCHAR(50) NOT NULL, "
                    + "candidate_id INT NOT NULL, "
                    + "vote_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "UNIQUE KEY unique_vote (username)"
                    + ")",

                "CREATE TABLE IF NOT EXISTS candidacy_applications ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "candidate_id VARCHAR(50), "
                    + "name VARCHAR(50), "
                    + "party VARCHAR(50), "
                    + "status VARCHAR(20) DEFAULT 'pending', "
                    + "voter_id VARCHAR(50)"
                    + ")"
            };

            for (String sql : tables) {
                PreparedStatement stmt = con.prepareStatement(sql);
                stmt.executeUpdate();
            }

            PreparedStatement check = con.prepareStatement(
                    "SELECT COUNT(*) FROM election_settings");
            ResultSet rs = check.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                PreparedStatement seed = con.prepareStatement(
                        "INSERT INTO election_settings (is_started) VALUES (0)");
                seed.executeUpdate();
            }
    
            
            PreparedStatement adminSeed = con.prepareStatement(
                    "INSERT INTO users (username, password, region, is_verified) VALUES (?, ?, ?, ?) "
                    + "ON DUPLICATE KEY UPDATE password = VALUES(password)");
            adminSeed.setString(1, "administrator");
            adminSeed.setString(2, hashPassword("admin1234"));
            adminSeed.setString(3, "National Capital Region (NCR)");
            adminSeed.setBoolean(4, true);
            adminSeed.executeUpdate();

            con.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }


        try {
            Connection con = connect();
            PreparedStatement stmt = con.prepareStatement(
                    "ALTER TABLE users ADD COLUMN age INT DEFAULT 0");
            stmt.executeUpdate();
            con.close();
        } catch (SQLException e) {
            
        }

        
        try {
            Connection con = connect();
            PreparedStatement stmt = con.prepareStatement(
                    "ALTER TABLE votes ADD COLUMN vote_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP");
            stmt.executeUpdate();
            con.close();
        } catch (SQLException e) {
            
        }
    }
}
