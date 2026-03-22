package cn.king.repository;

import org.springframework.core.io.Resource;

/**
 * @author: wjl@king.cn
 * @time: 2026/3/20
 * @version: 1.0.0
 * @description:
 */
public interface FileRepository {

    /**
     * 保存文件，还要记录chatId与文件的映射关系
     *
     * @param chatId   会话id
     * @param resource 文件
     * @return 上传成功，返回true；否则返回false
     */
    boolean saveFile(String chatId, Resource resource);

    /**
     * 根据chatId获取文件
     *
     * @param chatId 会话id
     * @return 找到的文件
     */
    Resource getFileByChatId(String chatId);

}

