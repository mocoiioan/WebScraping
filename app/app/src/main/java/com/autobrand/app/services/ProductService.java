package com.autobrand.app.services;

import com.autobrand.app.entities.Product;
import com.autobrand.app.repositories.ProductRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public void executeScrapingCronjob() {
        try {
            Map<String, String> sessionCookies = authenticate();

            if (sessionCookies != null && !sessionCookies.isEmpty()) {
                double exchangeRate = getExchangeRate();
                List<Product> extractedProducts = scrapeProducts(sessionCookies, exchangeRate);
                saveProductsToDatabase(extractedProducts);
            }
        } catch (Exception e) {
            System.err.println("Scraping error: " + e.getMessage());
        }
    }

    private Map<String, String> authenticate() throws Exception {
        Connection.Response loginResponse = Jsoup.connect("https://www.web-scraping.dev/api/login")
                .data("username", "user123")
                .data("password", "password")
                .method(Connection.Method.POST)
                .execute();
        return loginResponse.cookies();
    }

    private List<Product> scrapeProducts(Map<String, String> cookies, double exchangeRate) throws Exception {
        List<Product> products = new ArrayList<>();

        Document doc = Jsoup.connect("https://www.web-scraping.dev/products?category=consumables")
                .cookies(cookies)
                .get();

        Elements productElements = doc.select(".row.product");
        for (Element el : productElements) {
            String pictureURL = el.select("img.img-thumbnail").attr("src");
            String productName = el.select("h3.mb-0").text();
            String productPrice = el.select("div.price").text();
            String productDescription = el.select("div.short-description").text();
            String productPriceRON = convertPriceToRON(productPrice, exchangeRate);
            products.add(new Product(pictureURL.trim(), productName.trim(), productPrice.trim(), productPriceRON, productDescription));
        }

        return products;
    }

    private void saveProductsToDatabase(List<Product> products) {
        for (Product product : products) {
            if (!productRepository.existsByProductName(product.getProductName())) {
                productRepository.save(product);
            }
        }
    }

    public double fetchExchangeRate() throws Exception {
        return getExchangeRate();
    }

    private double getExchangeRate() throws Exception {
        RestTemplate restTemplate = new RestTemplate();
        String url = "https://api.frankfurter.dev/v1/latest?base=USD&symbols=RON";

        String jsonResponse = restTemplate.getForObject(url, String.class);

        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode jsonNode = objectMapper.readTree(jsonResponse);
        double rate = jsonNode.get("rates").get("RON").asDouble();
        return rate;
    }

    public String convertUSDtoRON(String priceUSD, double exchangeRate) {
        return convertPriceToRON(priceUSD, exchangeRate);
    }

    private String convertPriceToRON(String priceUSD, double exchangeRate) {
        try {
            String cleanPrice = priceUSD.replaceAll("[^\\d.]", "");
            double priceInUSD = Double.parseDouble(cleanPrice);
            double priceInRON = priceInUSD * exchangeRate;
            return String.format("%.2f RON", priceInRON);
        } catch (Exception e) {
            System.err.println("Error converting price: " + e.getMessage());
            return "N/A";
        }
    }
}
