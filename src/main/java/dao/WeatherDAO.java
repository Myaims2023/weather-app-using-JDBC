package dao;

import util.DBConnection;
import java.sql.*;
import java.util.*;

public class WeatherDAO {

    public static void saveSearch(
            String city,
            double temperature,
            int humidity,
            double windSpeed,
            String weather) {

        String sql = "INSERT INTO search_history " +
                     "(city, temperature, humidity, wind_speed, weather) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, city);
            ps.setDouble(2, temperature);
            ps.setInt(3, humidity);
            ps.setDouble(4, windSpeed);
            ps.setString(5, weather);

            ps.executeUpdate();

        } catch (Exception e) {
            System.err.println("❌ DB INSERT ERROR");
            e.printStackTrace();
        }
    }

    public static List<Map<String, String>> getHistory() {

        List<Map<String, String>> list = new ArrayList<>();

        String sql =
            "SELECT city, temperature, humidity, wind_speed, weather, search_time " +
            "FROM search_history ORDER BY search_time DESC";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Map<String, String> row = new HashMap<>();
                row.put("city", rs.getString("city"));
                row.put("temp", rs.getString("temperature"));
                row.put("humidity", rs.getString("humidity"));
                row.put("wind", rs.getString("wind_speed"));
                row.put("weather", rs.getString("weather"));
                row.put("time", rs.getString("search_time"));
                list.add(row);
            }

        } catch (Exception e) {
            System.err.println("❌ DB FETCH ERROR");
            e.printStackTrace();
        }

        return list;
    }
}