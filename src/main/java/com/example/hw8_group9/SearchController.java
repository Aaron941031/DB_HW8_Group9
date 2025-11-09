package com.example.hw8_group9;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller; // <-- 1. 將 @RestController 改為 @Controller
import org.springframework.ui.Model; // <-- 2. 引入 Model
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@Controller // 告訴 Spring Boot 這是一個視圖控制器
public class SearchController {

    @Autowired
    private SearchService searchService;

    // 處理首頁請求 (GET /)
    @GetMapping("/")
    public String index() {
        // 返回 templates/searchweb.html (這是您網頁的入口點)
        return "searchweb"; 
    }

    /**
     * 處理搜尋請求 (GET /search?keyword=...)
     * @param keyword 前端傳來的 "keyword" 參數
     * @param model Spring 用來傳遞數據給 HTML 模板的物件
     * @return 渲染 templates/index.html 
     */
    @GetMapping("/search")
    public String handleSearch(@RequestParam("keyword") String keyword, Model model) {
        
        // 1. 呼叫 SearchService 執行搜尋
        List<Map<String, String>> results = searchService.search(keyword, 10);
        
        // 2. 將數據放入 Model，以便在 HTML 模板中使用
        model.addAttribute("keyword", keyword);
        model.addAttribute("results", results); // 這是包含 title 和 link 的 List

        // 3. 渲染 searchweb.html 模板
        return "searchweb";
    }
}