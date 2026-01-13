package controller;

import dao.WeatherDAO;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.*;

public class WeatherServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");

        PrintWriter out = res.getWriter();
        String action = req.getParameter("action");

        try {

            /* ===== HISTORY ===== */
            if ("history".equals(action)) {

                List<Map<String, String>> history =
                        WeatherDAO.getHistory();

                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < history.size(); i++) {
                    Map<String, String> r = history.get(i);

                    json.append("{")
                        .append("\"city\":\"").append(r.get("city")).append("\",")
                        .append("\"temp\":\"").append(r.get("temp")).append("\",")
                        .append("\"humidity\":\"").append(r.get("humidity")).append("\",")
                        .append("\"wind\":\"").append(r.get("wind")).append("\",")
                        .append("\"weather\":\"").append(r.get("weather")).append("\",")
                        .append("\"time\":\"").append(r.get("time")).append("\"")
                        .append("}");

                    if (i < history.size() - 1) json.append(",");
                }
                json.append("]");

                out.print(json.toString());
                return;
            }

            /* ===== SAVE SEARCH ===== */
            String city = req.getParameter("city");
            double temp = Double.parseDouble(req.getParameter("temp"));
            int humidity = Integer.parseInt(req.getParameter("humidity"));
            double wind = Double.parseDouble(req.getParameter("wind"));
            String weather = req.getParameter("weather");

            WeatherDAO.saveSearch(city, temp, humidity, wind, weather);
            out.print("{\"status\":\"saved\"}");

        } catch (Exception e) {
            System.err.println("❌ SERVLET ERROR");
            e.printStackTrace();

            // ALWAYS return JSON (never HTML)
            out.print("{\"error\":\"server error\"}");
        }
    }
}
