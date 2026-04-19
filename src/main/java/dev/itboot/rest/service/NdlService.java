// service/NdlService.java
package dev.itboot.rest.service;

import dev.itboot.rest.model.Book;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.ByteArrayInputStream;
import java.util.*;

@Service
public class NdlService {

    private static final String NDL_API = "https://iss.ndl.go.jp/api/opensearch";
    private final WebClient webClient = WebClient.create();

    public List<Book> fetchBooks(String keyword, int count) {
        String xml = webClient.get()
            .uri(uriBuilder -> uriBuilder
                .scheme("https")
                .host("iss.ndl.go.jp")
                .path("/api/opensearch")
                .queryParam("title", keyword)
                .queryParam("mediatype", "1")
                .queryParam("cnt", count)
                .queryParam("idx", 1)
                .build())
            .retrieve()
            .bodyToMono(String.class)
            .block();

        return parseXml(xml);
    }

    private List<Book> parseXml(String xml) {
        List<Book> books = new ArrayList<>();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(
                new ByteArrayInputStream(xml.getBytes("UTF-8"))
            );

            NodeList items = doc.getElementsByTagName("item");
            for (int i = 0; i < items.getLength(); i++) {
                Element item = (Element) items.item(i);

                String title = getTagText(item, "title");
                String link  = getTagText(item, "link");
                String desc  = getTagText(item, "description");

                // URLの末尾からIDを取得
                String bid = link.replaceAll("/$", "")
                                 .substring(link.lastIndexOf("/") + 1);
                String thumbnail =
                    "https://thumbnail.ndl.go.jp/thumbnail/" + bid;

                books.add(new Book(bid, title, desc, link, thumbnail));
            }
        } catch (Exception e) {
            throw new RuntimeException("NDL APIのXML解析に失敗しました", e);
        }
        return books;
    }

    private String getTagText(Element el, String tag) {
        NodeList nodes = el.getElementsByTagName(tag);
        if (nodes.getLength() > 0) return nodes.item(0).getTextContent();
        return "";
    }
}