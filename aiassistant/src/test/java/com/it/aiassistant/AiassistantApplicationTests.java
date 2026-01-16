package com.it.aiassistant;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.FileSystemResource;

import java.util.List;

@SpringBootTest
class AiassistantApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void test1(){
        // 2. 第一步：Tika解析文档（提取原始文本）
        FileSystemResource resource = new FileSystemResource("D:\\llm_demo\\快递常见问题.txt");
        // 创建 TikaDocumentReader
        TikaDocumentReader tikaReader = new TikaDocumentReader(resource);
        List<Document> rawDocuments = tikaReader.read();
        System.out.println(rawDocuments);
    }

}
