// controller/SearchController.java
package dev.itboot.rest.controller;

import dev.itboot.rest.model.Book;
import dev.itboot.rest.service.MeilisearchService;
import dev.itboot.rest.service.NdlService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SearchController {

    private final NdlService ndlService;
    private final MeilisearchService meilisearchService;

    // 検索エンドポイント
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> search(
        @RequestParam String q,
        @RequestParam(defaultValue = "20") int limit,
        @RequestParam(defaultValue = "0")  int offset
    ) throws Exception {
        Map<String, Object> result =
            meilisearchService.search(q, limit, offset);
        return ResponseEntity.ok(result);
    }

    // NDLからデータ取得 → Meilisearchに登録（初期セットアップ用）
    @PostMapping("/admin/index")
    public ResponseEntity<String> buildIndex(
        @RequestParam(defaultValue = "古事記") String keyword,
        @RequestParam(defaultValue = "100") int count
    ) throws Exception {
        List<Book> books = ndlService.fetchBooks(keyword, count);
        meilisearchService.indexBooks(books);
        return ResponseEntity.ok(books.size() + "件をインデックスしました");
    }

    // IIIF Manifest URLを返す
    @GetMapping("/book/{bookId}")
    public ResponseEntity<Map<String, String>> getBook(
        @PathVariable String bookId
    ) {
        String manifestUrl =
            "https://www.dl.ndl.go.jp/api/iiif/" + bookId + "/manifest.json";
        return ResponseEntity.ok(Map.of(
            "bookId", bookId,
            "manifestUrl", manifestUrl
        ));
    }
}