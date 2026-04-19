// service/MeilisearchService.java
package dev.itboot.rest.service;

import dev.itboot.rest.model.Book;
import com.meilisearch.sdk.Client;
import com.meilisearch.sdk.Config;
import com.meilisearch.sdk.Index;
import com.meilisearch.sdk.SearchRequest;
import com.meilisearch.sdk.model.SearchResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class MeilisearchService {

    private final Client client;
    private final ObjectMapper mapper = new ObjectMapper();

    public MeilisearchService() {
        this.client = new Client(new Config(
            "http://localhost:7700", "masterKey"
        ));
    }

    public void indexBooks(List<Book> books) throws Exception {
        Index index = client.index("books");

        // 検索設定
        index.updateSearchableAttributesSettings(
            new String[]{"title", "description"}
        );

        // JSON文字列に変換して一括登録
        String json = mapper.writeValueAsString(books);
        index.addDocuments(json);
    }

    public Map<String, Object> search(String query, int limit, int offset)
        throws Exception {

        Index index = client.index("books");

        SearchRequest request = SearchRequest.builder()
            .q(query)
            .limit(limit)
            .offset(offset)
            .attributesToHighlight(new String[]{"title", "description"})
            .highlightPreTag("<mark>")
            .highlightPostTag("</mark>")
            .build();

        SearchResult result = (SearchResult) index.search(request);

        Map<String, Object> response = new HashMap<>();
        response.put("hits", result.getHits());
        response.put("total", result.getEstimatedTotalHits());
        response.put("query", query);
        return response;
    }
}