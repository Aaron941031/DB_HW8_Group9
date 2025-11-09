package com.example.hw8_group9;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

@Service
public class SearchService {

    private static final String API_KEY = "AIzaSyDLmb1Ft_jm-i1A2xN2vyhrfFbTx6DRekM"; 
    private static final String CX_ID = "02dc93011f4fd4726"; // 你的搜尋引擎 ID    
  
    private static final String ALLOWED_KEYWORD = "鞋子";

    /**
     * 執行 Google 自訂搜尋
     * @param query 搜尋關鍵字
     * @param numResults 想要的結果數量
     * @return 一個包含 "title" 和 "link" 的列表
     */
    public List<Map<String, String>> search(String query, int numResults) {
        
        List<Map<String, String>> results = new ArrayList<>();

        // --- 關鍵字檢查 ---
        if (!query.equalsIgnoreCase(ALLOWED_KEYWORD)) {
            System.out.println("沒有找到結果。 (你輸入的 '" + query + "' 不是 '" + ALLOWED_KEYWORD + "')");
            // 直接返回「空」的列表
            return results; 
        }
        
        if (numResults > 10) numResults = 10;

        try {
            HttpClient client = HttpClient.newHttpClient();
            String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
            String url = String.format(
                "https://www.googleapis.com/customsearch/v1?key=%s&cx=%s&q=%s&num=%d",
                API_KEY, CX_ID, encodedQuery, numResults
            );

            System.out.println("正在呼叫 API (關鍵字: " + query + ")");
            
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode jsonResponse = mapper.readTree(response.body());

                if (jsonResponse.has("items")) {
                    JsonNode items = jsonResponse.get("items");
                    
                    if (!items.isArray() || items.size() == 0) {
                        System.out.println("沒有找到結果。 (Google API 真的找不到 '" + query + "')");
                        return results; // 返回空的列表
                    }

                    //把結果裝進 List
                    System.out.printf("\n--- 關鍵字 '%s' 的前 %d 筆搜尋結果 ---\n\n", query, items.size());
                    for (int i = 0; i < items.size(); i++) {
                        JsonNode item = items.get(i);
                        String title = item.path("title").asText("");
                        String link = item.path("link").asText("");
                        
                        // 建立一個 Map來裝一筆結果
                        Map<String, String> resultItem = new HashMap<>();
                        resultItem.put("title", title);
                        resultItem.put("link", link);
                        
                        // 把這筆結果加到 List 中
                        results.add(resultItem);

                    }
                } else {
                    System.out.println("沒有找到結果。 (API 回應中沒有 'items' 欄位)");
                }
            } else {
                System.err.println("API 請求失敗，狀態碼: " + response.statusCode());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // 最終，返回包含所有結果的 List (如果失敗，它會是空的)
        return results;
    }
}