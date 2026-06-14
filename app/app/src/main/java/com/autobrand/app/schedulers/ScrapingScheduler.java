package com.autobrand.app.schedulers;

import com.autobrand.app.services.ProductService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScrapingScheduler {

    private final ProductService productService;

    public ScrapingScheduler(ProductService productService) {
        this.productService = productService;
    }

    @Scheduled(cron = "0 0 12-18 * * *")
    //@Scheduled(fixedDelay = 10000)
    public void runScrapingTask() {
        productService.executeScrapingCronjob();
    }
}