/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package utils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.List;

public class HtmlBuilder {

    private static final String HTML_OPEN = "<html>";
    private static final String HTML_CLOSE = "</html>";
    private static final String BODY_OPEN = "<body>";
    private static final String BODY_CLOSE = "</body>";

    private static final String LOGO = "https://i.ibb.co/NdF8pmpk/Torner-a-Rectificaciones-2.png";
    private static final String QR_CODE = "https://i.ibb.co/RHTys7W/Whats-App-Image-2024-10-18-at-17-15-37.jpg";

    public static String generateTableHelp(String title, String explanation, String[] headers, List<String[]> data) {
        // Create the logo HTML
        String logoHtml = "<img src='" + LOGO + "' alt='Logo' style='max-width: 400px; max-height: 200px; margin-bottom: 10px;'>";

        // Create table headers HTML
        String tableHeadersHtml = "";
        for (String header : headers) {
            tableHeadersHtml += "<th style=\"border: 1px solid #ddd; padding: 12px; background-color: #003366; color: #fff;\">" + header + "</th>";
        }

        // Create table body HTML
        String tableBodyHtml = "";
        int rowNum = 0;
        for (String[] element : data) {
            String rowColor = (rowNum % 2 == 0) ? "#f9f9f9" : "#ffffff";  // Alternating white and light gray rows
            tableBodyHtml += "<tr style=\"border: 1px solid #ddd; background-color: " + rowColor + ";\">";
            for (String value : element) {
                tableBodyHtml += "<td style=\"border: 1px solid #ddd; padding: 12px;\">" + value + "</td>";
            }
            tableBodyHtml += "</tr>";
            rowNum++;
        }

        // Complete HTML structure
        String html =
                "<div style=\"max-width: 800px; margin: 0 auto; padding: 20px; background-color: #ffffff; border-radius: 8px; box-shadow: 0 0 10px rgba(0, 0, 0, 0.1); text-align: center;\">" +
                        logoHtml +
                        "<h2 style=\"color: #003366; margin-bottom: 10px;\">" + title + "</h2>" +
                        "<p style=\"font-size: 16px; color: #555; margin-bottom: 20px;\">" + explanation + "</p>" +
                        "<table style=\"width: 100%; border-collapse: collapse;\">" +
                        "<thead style=\"background-color: #003366; color: #fff;\">" + tableHeadersHtml + "</thead>" +
                        "<tbody>" + tableBodyHtml + "</tbody>" +
                        "</table>" +
                        "</div>";

        return insertInHtml(html);
    }

    public static String generateTable(String title, String[] headers, List<String[]> data) {
        String tableHeadersHtml = "";
        for (String header : headers) {
            tableHeadersHtml += "<th style=\"border: 1px solid #ddd; padding: 12px; background-color: #003366; color: #ffffff;\">" + header + "</th>";
        }

        String tableBodyHtml = "";
        int rowNum = 0;
        for (String[] element : data) {
            String rowColor = (rowNum % 2 == 0) ? "#f9f9f9" : "#ffffff";
            tableBodyHtml += "<tr style=\"border: 1px solid #ddd; background-color: " + rowColor + ";\">";
            for (String value : element) {
                tableBodyHtml += "<td style=\"border: 1px solid #ddd; padding: 12px; color: #333;\">" + value + "</td>";
            }
            tableBodyHtml += "</tr>";
            rowNum++;
        }

        String logoHtml = "<img src=\"" + LOGO + "\" alt=\"Company Logo\" style=\"max-width: 400px; max-height: 200px;\">";

        String html =
                "<div style=\"max-width: 800px; margin: 0 auto; padding: 20px; background-color: #ffffff; border-radius: 8px; box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);\">" +
                        "<center>" + logoHtml + "</center>" +
                        "<center><h2 style=\"color: #003366; margin-bottom: 10px;\">" + title + "</h2></center>" +
                        "<table style=\"width: 100%; border-collapse: collapse;\">" +
                        "<thead style=\"background-color: #003366; color: #ffffff;\">" + tableHeadersHtml + "</thead>" +
                        "<tbody>" + tableBodyHtml + "</tbody>" +
                        "</table>" +
                        "</div>";

        return insertInHtml(html);
    }

    public static String generateTwoTables(String title1, String[] headers1, List<String[]> data1, String title2, String[] headers2, List<String[]> data2) {
        String tableHeadersHtml1 = "";
        for (String header : headers1) {
            tableHeadersHtml1 += "<th style=\"border: 1px solid #ddd; padding: 12px; background-color: #003366; color: #ffffff;\">" + header + "</th>";
        }
        String tableBodyHtml1 = "";
        int rowNum1 = 0;
        for (String[] element : data1) {
            String rowColor = (rowNum1 % 2 == 0) ? "#f9f9f9" : "#ffffff";
            tableBodyHtml1 += "<tr style=\"border: 1px solid #ddd; background-color: " + rowColor + ";\">";
            for (String value : element) {
                tableBodyHtml1 += "<td style=\"border: 1px solid #ddd; padding: 12px; color: #333;\">" + value + "</td>";
            }
            tableBodyHtml1 += "</tr>";
            rowNum1++;
        }
        String tableHeadersHtml2 = "";
        for (String header : headers2) {
            tableHeadersHtml2 += "<th style=\"border: 1px solid #ddd; padding: 12px; background-color: #003366; color: #ffffff;\">" + header + "</th>";
        }
        String tableBodyHtml2 = "";
        int rowNum2 = 0;
        for (String[] element : data2) {
            String rowColor = (rowNum2 % 2 == 0) ? "#f9f9f9" : "#ffffff";
            tableBodyHtml2 += "<tr style=\"border: 1px solid #ddd; background-color: " + rowColor + ";\">";
            for (String value : element) {
                tableBodyHtml2 += "<td style=\"border: 1px solid #ddd; padding: 12px; color: #333;\">" + value + "</td>";
            }
            tableBodyHtml2 += "</tr>";
            rowNum2++;
        }
        String logoHtml = "<img src=\"" + LOGO + "\" alt=\"Company Logo\" style=\"max-width: 400px; max-height: 200px;\">";
        String html =
                "<div style=\"max-width: 900px; margin: 0 auto; padding: 20px; background-color: #ffffff; border-radius: 8px; box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);\">" +
                        "<center>" + logoHtml + "</center>" +
                        "<center><h2 style=\"color: #003366; margin-bottom: 10px;\">" + title1 + "</h2></center>" +
                        "<table style=\"width: 100%; border-collapse: collapse; margin-bottom: 24px;\">" +
                        "<thead style=\"background-color: #003366; color: #ffffff;\">" + tableHeadersHtml1 + "</thead>" +
                        "<tbody>" + tableBodyHtml1 + "</tbody>" +
                        "</table>" +
                        "<center><h2 style=\"color: #003366; margin-bottom: 10px;\">" + title2 + "</h2></center>" +
                        "<table style=\"width: 100%; border-collapse: collapse;\">" +
                        "<thead style=\"background-color: #003366; color: #ffffff;\">" + tableHeadersHtml2 + "</thead>" +
                        "<tbody>" + tableBodyHtml2 + "</tbody>" +
                        "</table>" +
                        "</div>";
        return insertInHtml(html);
    }

    public static String generateText(String[] args) {
        StringBuilder accumulatedHtml = new StringBuilder("<div style=\"border: 2px solid #003366; padding: 20px; background-color: #ffffff; color: #003366; border-radius: 8px; box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);\">"
                + "<center><img src=\"" + LOGO + "\" alt=\"Logo\" style=\"width: 225px; height: 225px;\">"
                + "<h2 style=\"color: #003366; font-size: 24px;\">Informe de petición</h2></center>");

        for (String arg : args) {
            accumulatedHtml.append("<p style=\"color: #003366; font-size: 18px\">").append(arg).append("</p>");
        }

        accumulatedHtml.append("</div>");
        return insertInHtml(accumulatedHtml.toString());
    }

    public static String generatePaymentReport(String ventaId, String fechaPago, String monto, String metodoPago) {
        String accumulatedHtml = "<div style=\"border: 2px solid #003366; padding: 20px; background-color: #ffffff; color: #003366; border-radius: 8px; box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);\">"
                + "<center><img src=\"" + LOGO + "\" alt=\"Logo\" style=\"width: 225px; height: 225px;\">"
                + "<h2 style=\"color: #003366; font-size: 24px;\">Informe de pago</h2></center>"
                + "<p style=\"color: #003366;\">ID de Venta: " + ventaId + "</p>"
                + "<p style=\"color: #003366;\">Monto: $" + monto + "</p>"
                + "<p style=\"color: #003366;\">Fecha de Pago: " + fechaPago + "</p>"
                + "<p style=\"color: #003366;\">Método de Pago: " + metodoPago + "</p>"
                + "<center><img src=\"" + QR_CODE + "\" alt=\"QR Code\" style=\"width: 330px; height: 462px;\"></center>"
                + "</div>";

        return insertInHtml(accumulatedHtml);
    }

    public static String generateGrafica(String title, List<String[]> data) {
        StringBuilder labels = new StringBuilder();
        StringBuilder values = new StringBuilder();

        for (String[] element : data) {
            labels.append("'").append(element[0]).append("',");
            values.append(element[1]).append(",");
        }

        String labelsStr = labels.substring(0, labels.length() - 1);
        String valuesStr = values.substring(0, values.length() - 1);

        String chartConfig = "{type:'pie',data:{labels:[" + labelsStr + "],datasets:[{data:[" + valuesStr + "]}]}}";

        String encodedConfig = null;
        try {
            encodedConfig = URLEncoder.encode(chartConfig, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            return "";
        }

        String graficas = "<div style=\"border: 2px solid #003366; padding: 20px; background-color: #ffffff; color: #003366; border-radius: 8px; box-shadow: 0 0 10px rgba(0, 0, 0, 0.1); max-width: 800px; margin: 0 auto; text-align: center;\">"
                + "<center><img src=\"" + LOGO + "\" alt=\"Logo\" style=\"width: 225px; height: 225px;\">"
                + "<h2 style=\"color: #003366; font-size: 24px;\">" + title + "</h2></center>"
                + "<div>"
                + "<img src=\"https://quickchart.io/chart?c=" + encodedConfig + "\" style=\"max-width: 100%; height: auto;\">"
                + "</div>\n"
                + "</div>";

        return insertInHtml(graficas);
    }

    public static String generateBarChart(String title, List<String[]> data) {
        StringBuilder labels = new StringBuilder();
        StringBuilder values = new StringBuilder();
        for (String[] element : data) {
            labels.append("'").append(element[0]).append("',");
            values.append(element[1]).append(",");
        }
        String labelsStr = labels.substring(0, labels.length() - 1);
        String valuesStr = values.substring(0, values.length() - 1);
        String chartConfig = "{type:'bar',data:{labels:[" + labelsStr + "],datasets:[{label:'Cantidad',data:[" + valuesStr + "]}]},options:{legend:{display:false}}}";
        try {
            String encoded = URLEncoder.encode(chartConfig, "UTF-8");
            String html = "<div style=\"border: 2px solid #003366; padding: 20px; background-color: #ffffff; color: #003366; border-radius: 8px; box-shadow: 0 0 10px rgba(0, 0, 0, 0.1); max-width: 800px; margin: 0 auto; text-align: center;\">"
                    + "<center><img src=\"" + LOGO + "\" alt=\"Logo\" style=\"width: 225px; height: 225px;\">"
                    + "<h2 style=\"color: #003366; font-size: 24px;\">" + title + "</h2></center>"
                    + "<div><img src=\"https://quickchart.io/chart?c=" + encoded + "\" style=\"max-width: 100%; height: auto;\"></div>"
                    + "</div>";
            return insertInHtml(html);
        } catch (UnsupportedEncodingException e) {
            return "";
        }
    }

    public static String generateLineChart(String title, List<String[]> data) {
        StringBuilder labels = new StringBuilder();
        StringBuilder values = new StringBuilder();
        for (String[] element : data) {
            labels.append("'").append(element[0]).append("',");
            values.append(element[1]).append(",");
        }
        String labelsStr = labels.substring(0, labels.length() - 1);
        String valuesStr = values.substring(0, values.length() - 1);
        String chartConfig = "{type:'line',data:{labels:[" + labelsStr + "],datasets:[{label:'Total',fill:true,data:[" + valuesStr + "]}]},options:{legend:{display:false}}}";
        try {
            String encoded = URLEncoder.encode(chartConfig, "UTF-8");
            String html = "<div style=\"border: 2px solid #003366; padding: 20px; background-color: #ffffff; color: #003366; border-radius: 8px; box-shadow: 0 0 10px rgba(0, 0, 0, 0.1); max-width: 800px; margin: 0 auto; text-align: center;\">"
                    + "<center><img src=\"" + LOGO + "\" alt=\"Logo\" style=\"width: 225px; height: 225px;\">"
                    + "<h2 style=\"color: #003366; font-size: 24px;\">" + title + "</h2></center>"
                    + "<div><img src=\"https://quickchart.io/chart?c=" + encoded + "\" style=\"max-width: 100%; height: auto;\"></div>"
                    + "</div>";
            return insertInHtml(html);
        } catch (UnsupportedEncodingException e) {
            return "";
        }
    }

    private static String insertInHtml(String data) {
        return HTML_OPEN + BODY_OPEN + data + BODY_CLOSE + HTML_CLOSE;
    }
}
