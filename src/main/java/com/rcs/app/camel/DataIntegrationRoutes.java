package com.rcs.app.camel;

import com.rcs.app.entity.ProcessingResult;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

/**
 * Camel routes for data integration
 */
@Component
public class DataIntegrationRoutes extends RouteBuilder {

    @Override
    public void configure() throws Exception {

        from("direct:integrateData")
            .routeId("dataIntegrationRoute")
            .log("Integrating data: ${body}")
            .process(exchange -> {
                Object data = exchange.getIn().getBody();

                try {
                    // Simple data integration logic
                    log.info("Processing data integration for: " + data.toString());

                    ProcessingResult result = new ProcessingResult.Success(
                        "INTEGRATE_DATA",
                        "Data integrated successfully",
                        data
                    );

                    exchange.getIn().setBody(result);

                } catch (Exception e) {
                    ProcessingResult failureResult = new ProcessingResult.Failure(
                        "INTEGRATE_DATA",
                        "Failed to integrate data",
                        e
                    );
                    exchange.getIn().setBody(failureResult);
                    log.error("Data integration failed", e);
                }
            })
            .log("Data integration completed: ${body}");

        // Simple timer-based route instead of HTTP webhook
        from("timer://dataIntegrationTimer?period=300000&repeatCount=0")
            .routeId("dataIntegrationTimerRoute")
            .log("Running periodic data integration check")
            .process(exchange -> {
                log.info("Checking for data integration tasks...");
            });
    }
}
