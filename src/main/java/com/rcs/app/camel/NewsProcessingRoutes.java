package com.rcs.app.camel;

import com.rcs.app.entity.NewsArticle;
import com.rcs.app.entity.ProcessingResult;
import com.rcs.app.service.NewsService;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Camel routes for news processing
 */
@Component
public class NewsProcessingRoutes extends RouteBuilder {

    @Autowired
    private NewsService newsService;

    @Override
    public void configure() throws Exception {

        from("direct:processNews")
            .routeId("processNewsRoute")
            .log("Processing news article: ${body}")
            .process(exchange -> {
                NewsArticle article = exchange.getIn().getBody(NewsArticle.class);

                try {
                    // Simple processing - could be enhanced with AI/ML processing
                    if (article.getTitle() == null || article.getTitle().trim().isEmpty()) {
                        throw new IllegalArgumentException("Article title cannot be empty");
                    }

                    if (article.getContent() == null || article.getContent().trim().isEmpty()) {
                        throw new IllegalArgumentException("Article content cannot be empty");
                    }

                    // Update article status to processing
                    ProcessingResult result = newsService.updateArticle(
                        article.getId(),
                        article.getTitle(),
                        article.getContent(),
                        article.getAuthor()
                    );

                    exchange.getIn().setBody(result);

                } catch (Exception e) {
                    ProcessingResult failureResult = new ProcessingResult.Failure(
                        "PROCESS_NEWS",
                        "Failed to process news article",
                        e
                    );
                    exchange.getIn().setBody(failureResult);
                }
            })
            .log("News processing completed: ${body}");

        from("timer://newsTimer?period=60000")
            .routeId("newsTimerRoute")
            .log("Running scheduled news processing")
            .process(exchange -> {
                // Fetch and process pending articles
                log.info("Checking for articles to process...");
            });
    }
}


