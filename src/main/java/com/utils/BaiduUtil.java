package com.utils;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BaiduUtil {

    private static final int DEFAULT_CONNECT_TIMEOUT_MS = 4000;
    private static final int DEFAULT_READ_TIMEOUT_MS = 8000;

    private BaiduUtil() {
    }

    public static Map<String, String> getCityByLonLat(String key, String lng, String lat) {
        String location = lat + "," + lng;
        try {
            String url = "http://api.map.baidu.com/reverse_geocoding/v3/?ak=" + key
                + "&output=json&coordtype=wgs84ll&location=" + location;
            String result = HttpClientUtils.doGet(url);
            JSONObject root = new JSONObject(result);
            JSONObject address = root.getJSONObject("result").getJSONObject("addressComponent");
            Map<String, String> area = new HashMap<String, String>();
            area.put("province", address.optString("province"));
            area.put("city", address.optString("city"));
            area.put("district", address.optString("district"));
            area.put("street", address.optString("street"));
            return area;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String getAuth(String ak, String sk) {
        String authHost = "https://aip.baidubce.com/oauth/2.0/token?";
        String getAccessTokenUrl = authHost
            + "grant_type=client_credentials"
            + "&client_id=" + ak
            + "&client_secret=" + sk;

        HttpURLConnection connection = null;
        try {
            URL realUrl = new URL(getAccessTokenUrl);
            connection = (HttpURLConnection) realUrl.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(DEFAULT_CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(DEFAULT_READ_TIMEOUT_MS);
            connection.connect();

            Map<String, List<String>> headers = connection.getHeaderFields();
            for (String key : headers.keySet()) {
                System.err.println(key + "--->" + headers.get(key));
            }

            StringBuilder result = new StringBuilder();
            BufferedReader in = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)
            );
            String line;
            while ((line = in.readLine()) != null) {
                result.append(line);
            }
            in.close();

            System.err.println("result:" + result);
            JSONObject jsonObject = new JSONObject(result.toString());
            return jsonObject.optString("access_token", null);
        } catch (Exception e) {
            System.err.println("获取token失败");
            e.printStackTrace(System.err);
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
