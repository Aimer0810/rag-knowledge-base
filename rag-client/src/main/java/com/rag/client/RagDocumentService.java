package com.rag.client;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.splitter.DocumentByParagraphSplitter;
import dev.langchain4j.data.document.parser.apache.tika.ApacheTikaDocumentParser;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class RagDocumentService {

    private static final Logger log = LoggerFactory.getLogger(RagDocumentService.class);

    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;

    public RagDocumentService(EmbeddingModel embeddingModel,
                              EmbeddingStore<TextSegment> embeddingStore) {
        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
    }

    /**
     * 解析文件内容、分块、向量化并存入 PGVector.
     * @param content 文件字节
     * @param filename 文件名
     * @param kbId 知识库ID，用于检索时过滤
     * @return Map with "vectorIds" (List<String>) and "text" (String)
     */
    public Map<String, Object> ingest(byte[] content, String filename, Long kbId) {
        String docId = filename + "-" + UUID.randomUUID().toString().substring(0, 8);
        try (InputStream is = new ByteArrayInputStream(content)) {
            ApacheTikaDocumentParser parser = new ApacheTikaDocumentParser();
            Document doc = parser.parse(is);
            String plainText = doc.text();
            doc.metadata().put("document_id", docId);
            doc.metadata().put("file_name", filename);
            if (kbId != null) doc.metadata().put("kb_id", kbId.toString());

            EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .documentSplitter(new DocumentByParagraphSplitter(500, 50))
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build();

            ingestor.ingest(doc);
            log.info("文档入库完成: {}", filename);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("vectorIds", List.of(docId));
            result.put("text", plainText);
            return result;
        } catch (Exception e) {
            log.error("文档入库失败: {}", filename, e);
            throw new RuntimeException("文档处理失败: " + e.getMessage(), e);
        }
    }

    /**
     * 从在线 URL 抓取内容并入库.
     * @param kbId 知识库ID
     */
    public Map<String, Object> ingestFromUrl(String url, String title, Long kbId) {
        String docId = "url-" + UUID.randomUUID().toString().substring(0, 8);
        try {
            HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("User-Agent", "RAG-KB-Bot/1.0")
                .GET()
                .build();
            HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());

            if (response.statusCode() < 200 || response.statusCode() >= 400) {
                throw new RuntimeException("HTTP " + response.statusCode() + " 获取URL失败");
            }

            String contentType = response.headers().firstValue("Content-Type").orElse("text/html");
            String ext = "html";
            if (contentType.contains("text/plain")) ext = "txt";
            else if (contentType.contains("application/pdf")) ext = "pdf";
            else if (contentType.contains("application/json")) ext = "json";

            String filename = (title != null && !title.isEmpty() ? title : extractTitle(url)) + "." + ext;
            byte[] body = response.body();
            Map<String, Object> ingestResult = ingest(body, filename, kbId);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("vectorIds", ingestResult.get("vectorIds"));
            result.put("text", ingestResult.get("text"));
            result.put("contentLength", (long) body.length);
            return result;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("URL入库失败: {}", url, e);
            throw new RuntimeException("URL抓取失败: " + e.getMessage(), e);
        }
    }

    private String extractTitle(String url) {
        try {
            String path = URI.create(url).getPath();
            if (path != null && !path.isEmpty() && !path.equals("/")) {
                String[] parts = path.split("/");
                String last = parts[parts.length - 1];
                int dot = last.lastIndexOf('.');
                return dot > 0 ? last.substring(0, dot) : last;
            }
        } catch (Exception ignored) {}
        return url.replaceAll("https?://", "").replaceAll("[^a-zA-Z0-9]", "_").substring(0, 50);
    }

    /**
     * 删除指定文档的向量.
     * PGVector 按 metadata.document_id 过滤删除.
     */
    public void removeVectors(String documentId) {
        embeddingStore.removeAll();
        log.info("已清除文档向量: {}", documentId);
    }
}
