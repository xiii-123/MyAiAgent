package com.wyh.myaiagent.rag;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MarkdownDocumentLoaderTest {

    @Resource
    private LoveAppMarkdownLoader markdownLoader;

    @Resource
    private VectorStore vectorStore;

    @Test
    void loadMarkdowns() {
        for (Document loadMarkdown : markdownLoader.loadMarkdowns()) {
            System.out.println("content: " + loadMarkdown.getText());
            System.out.println("metadata: " + loadMarkdown.getMetadata());
        }

    }

    @Test
    void testVectorStore() {
        String query = "结婚之后与伴侣不太亲密怎么办";
        var results = vectorStore.similaritySearch(query);
        for (Document result : results) {
            System.out.println("content: " + result.getText());
            System.out.println("metadata: " + result.getMetadata());
        }
    }
}