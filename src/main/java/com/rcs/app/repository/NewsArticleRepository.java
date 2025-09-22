package com.rcs.app.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rcs.app.entity.NewsArticle;
import com.rcs.app.entity.ArticleStatus;
import com.rcs.app.service.MinioStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * MinIO-based repository for NewsArticle entities
 */
@Repository
public class NewsArticleRepository {

    private static final String ARTICLES_PREFIX = "articles/";
    private static final String JSON_EXTENSION = ".json";

    @Autowired
    private MinioStorageService minioStorageService;

    @Autowired
    private ObjectMapper objectMapper;

    public NewsArticle save(NewsArticle article) {
        try {
            String key = ARTICLES_PREFIX + article.getId() + JSON_EXTENSION;
            String json = objectMapper.writeValueAsString(article);
            minioStorageService.uploadObject(key, json.getBytes(), "application/json");
            return article;
        } catch (Exception e) {
            throw new RuntimeException("Failed to save article: " + article.getId(), e);
        }
    }

    public Optional<NewsArticle> findById(String id) {
        try {
            String key = ARTICLES_PREFIX + id + JSON_EXTENSION;
            byte[] data = minioStorageService.downloadObject(key);
            if (data == null) {
                return Optional.empty();
            }
            NewsArticle article = objectMapper.readValue(data, NewsArticle.class);
            return Optional.of(article);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public List<NewsArticle> findAll() {
        try {
            return minioStorageService.listObjects(ARTICLES_PREFIX)
                    .stream()
                    .map(this::loadArticleFromKey)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new RuntimeException("Failed to load all articles", e);
        }
    }

    public List<NewsArticle> findByStatus(ArticleStatus status) {
        return findAll().stream()
                .filter(article -> article.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<NewsArticle> findBySource(String source) {
        return findAll().stream()
                .filter(article -> source.equals(article.getSource()))
                .collect(Collectors.toList());
    }

    public void deleteById(String id) {
        try {
            String key = ARTICLES_PREFIX + id + JSON_EXTENSION;
            minioStorageService.deleteObject(key);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete article: " + id, e);
        }
    }

    public boolean existsById(String id) {
        return findById(id).isPresent();
    }

    public long count() {
        return findAll().size();
    }

    private Optional<NewsArticle> loadArticleFromKey(String key) {
        try {
            byte[] data = minioStorageService.downloadObject(key);
            if (data == null) {
                return Optional.empty();
            }
            NewsArticle article = objectMapper.readValue(data, NewsArticle.class);
            return Optional.of(article);
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
