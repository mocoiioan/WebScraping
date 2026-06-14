package com.autobrand.app.services;

import com.autobrand.app.dtos.ItemDto;
import com.opencsv.CSVWriter;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.Loader;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;

@Service
public class ItemService {

    public byte[] processPdfGenerateCsv(MultipartFile file) {
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {

            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String pdfText = stripper.getText(document);

            List<ItemDto> items = extractItemsFromText(pdfText);

            return generateCsvBytes(items);

        } catch (Exception e) {
            throw new RuntimeException("PDF error: " + e.getMessage());
        }
    }

    private List<ItemDto> extractItemsFromText(String text) {
        List<ItemDto> items = new ArrayList<>();
        String[] lines = text.split("\\r?\\n");
        boolean inProductsTable = false;

        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                "^(\\d+)\\s+(\\S+)\\s+(.+?)\\s+(-?\\d+[.,\\d]*)\\s+(RON|EUR|USD)\\s+(-?\\d+[.,\\d]*).*$"
        );

        for (String line : lines) {
            String lowerLine = line.toLowerCase();

            if (lowerLine.contains("nume articol") && lowerLine.contains("cantitate")) {
                inProductsTable = true;
                continue;
            }

            if (inProductsTable && (lowerLine.contains("total de plata") || lowerLine.contains("scadenta") || lowerLine.contains("nota:"))) {
                inProductsTable = false;
                break;
            }

            if (inProductsTable && !line.trim().isEmpty()) {
                java.util.regex.Matcher matcher = pattern.matcher(line.trim());
                if (matcher.matches()) {
                    try {
                        ItemDto item = new ItemDto();
                        item.setProductCode(matcher.group(2).trim());
                        item.setProductName(matcher.group(3).trim());
                        item.setUnitPrice(matcher.group(4).trim());
                        item.setCurrency(matcher.group(5).trim());
                        item.setQuantity(matcher.group(6).trim());
                        
                        items.add(item);
                    } catch (Exception e) {
                        System.err.println("Error mapping line: " + line);
                    }
                } else {
                    System.out.println("Line ignored: " + line);
                }
            }
        }

        return items;
    }

    private byte[] generateCsvBytes(List<ItemDto> items) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try (CSVWriter writer = new CSVWriter(new OutputStreamWriter(out))) {
            writer.writeNext(new String[]{
                    "productCode",
                    "productName",
                    "unitPrice",
                    "currency",
                    "quantity"
            });

            for (ItemDto item : items) {
                writer.writeNext(new String[]{
                        item.getProductCode(),
                        item.getProductName(),
                        item.getUnitPrice(),
                        item.getCurrency(),
                        item.getQuantity()
                });
            }
        }
        return out.toByteArray();
    }
}
