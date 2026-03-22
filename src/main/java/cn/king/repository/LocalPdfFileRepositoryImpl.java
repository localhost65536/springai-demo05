package cn.king.repository;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Properties;

/**
 * @author: wjl@king.cn
 * @time: 2026/3/20
 * @version: 1.0.0
 * @description: 将上传的 PDF 保存到本地磁盘
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LocalPdfFileRepositoryImpl implements FileRepository {

    private final VectorStore vectorStore;

    // 会话id 与 文件名的对应关系，方便查询会话历史时重新加载文件
    // 此处存内存, 生产环境存 oss
    private final Properties chatFiles = new Properties();

    @Override
    public boolean saveFile(String chatId, Resource resource) {
        // 保存到本地磁盘
        String filename = resource.getFilename();
        File target = new File(Objects.requireNonNull(filename));
        if (!target.exists()) {
            try {
                Files.copy(resource.getInputStream(), target.toPath());
            } catch (IOException e) {
                log.error("Failed to save PDF resource.", e);
                return false;
            }
        }
        // 保存映射关系. 记录 chatId 和 文件的对应关系
        chatFiles.put(chatId, filename);
        return true;
    }

    @Override
    public Resource getFileByChatId(String chatId) {
        return new FileSystemResource(chatFiles.getProperty(chatId));
    }

    /* 持久化. 项目启动将两个文件加载到内存 */
    @PostConstruct
    private void init() {
        // 记录会话 id 和文件映射关系
        FileSystemResource pdfResource = new FileSystemResource("chat-pdf.properties");
        if (pdfResource.exists()) {
            try {
                chatFiles.load(new BufferedReader(new InputStreamReader(pdfResource.getInputStream())));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        // 从磁盘读取向量库
        FileSystemResource vectorResource = new FileSystemResource("chat-pdf.json");
        if (vectorResource.exists()) {
            SimpleVectorStore simpleVectorStore = (SimpleVectorStore) vectorStore;
            simpleVectorStore.load(vectorResource);
        }
    }

    /* 持久化. 将会话 id 和文件映射关系写入文件,将向量库写入文件 */
    @PreDestroy
    private void persistent() {
        try {
            chatFiles.store(new FileWriter("chat-pdf.properties"), LocalDateTime.now().toString());
            SimpleVectorStore simpleVectorStore = (SimpleVectorStore) vectorStore;
            simpleVectorStore.save(new File("chat-pdf.json"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
