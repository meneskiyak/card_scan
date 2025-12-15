package com.cardscan.cardscanbackend.controller;

import com.cardscan.cardscanbackend.entity.User;
import com.cardscan.cardscanbackend.service.BenchmarkService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/benchmark")
public class BenchmarkController {

    private final BenchmarkService benchmarkService;

    public BenchmarkController(BenchmarkService benchmarkService) {
        this.benchmarkService = benchmarkService;
    }

    @PostMapping("/full-compare")
    public ResponseEntity<Map<String, Object>> compareFull(@RequestParam(defaultValue = "1000") int count) {
        Map<String, Object> results = new LinkedHashMap<>();

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) auth.getPrincipal();

        long t1_sql = benchmarkService.testSqlInsert(count, currentUser);
        long t1_mongo = benchmarkService.testMongoInsert(count, currentUser.getUserId().toString());
        results.put("1_Create_SQL", t1_sql + " ms");
        results.put("1_Create_Mongo", t1_mongo + " ms");

        long t2_sql = benchmarkService.testSqlRead();
        long t2_mongo = benchmarkService.testMongoRead();
        results.put("2_Read_SQL", t2_sql + " ms");
        results.put("2_Read_Mongo", t2_mongo + " ms");

        String searchKey = "Test Person " + (count / 2);
        long t3_sql = benchmarkService.testSqlSearch(searchKey);
        long t3_mongo = benchmarkService.testMongoSearch(searchKey);
        results.put("3_Search_SQL", t3_sql + " ms");
        results.put("3_Search_Mongo", t3_mongo + " ms");

        long t4_sql = benchmarkService.testSqlUpdate();
        long t4_mongo = benchmarkService.testMongoUpdate();
        results.put("4_Update_SQL", t4_sql + " ms");
        results.put("4_Update_Mongo", t4_mongo + " ms");
        results.put("4_Winner", t4_sql < t4_mongo ? "SQL (Bulk Update)" : "MongoDB");

        benchmarkService.cleanup();

        return ResponseEntity.ok(results);
    }
}