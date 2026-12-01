package ru.edu.pr09;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

public class SelfCheck {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws IOException {
        System.out.println("=== UNIT CHECKS ===");
        runUnitChecks();

        System.out.println("\n=== DATA-DRIVEN: data/sample.csv ===");
        runDataDriven(Path.of("data", "sample.csv"));

        if (args.length > 0 && args[0].equals("interactive")) {
            runInteractive();
        }

        System.out.println("\n===== RESULT: passed=" + passed + ", failed=" + failed + " =====");
        if (failed > 0) System.exit(1);
    }

    private static void runUnitChecks() {
        SalesAnalyticsService service = new SalesAnalyticsService();
        List<Sale> sales = new ArrayList<>();
        sales.add(new Sale("S1", "Ivanov", "Moscow", 150000));
        sales.add(new Sale("S2", "Petrova", "SPb", 92000));
        sales.add(new Sale("S3", "Ivanov", "Moscow", 240000));
        sales.add(new Sale("S4", "Lee", "Kazan", 45000));

        check("topSales: strict threshold (Variant 1)", () -> {
            List<Sale> top = service.topSales(sales, 100000, 10);
            return top.size() == 2 && top.get(0).id().equals("S3");
        });
        check("topSales: limit works", () -> {
            List<Sale> top = service.topSales(sales, 0, 1);
            return top.size() == 1 && top.get(0).amount() == 240000;
        });
        check("maxSale: returns max", () -> {
            Optional<Sale> max = service.maxSale(sales);
            return max.isPresent() && max.get().id().equals("S3");
        });
        check("maxSale: empty list", () -> service.maxSale(new ArrayList<>()).isEmpty());

        check("totalsByManager: Ivanov", () -> {
            Map<String, Double> totals = service.totalsByManager(sales);
            return totals.get("Ivanov") == 390000.0;
        });
        check("totalsByManager: Lee", () -> {
            Map<String, Double> totals = service.totalsByManager(sales);
            return totals.get("Lee") == 45000.0;
        });

        check("averageByRegion: Moscow", () -> {
            double avg = service.averageByRegion(sales, "Moscow");
            return avg == 195000.0;
        });
        check("averageByRegion: unknown region", () -> {
            double avg = service.averageByRegion(sales, "Unknown");
            return avg == 0.0;
        });

        check("variant1: totalRevenueByRegion", () -> {
            Map<String, Double> totals = service.totalRevenueByRegion(sales);
            return totals.get("Moscow") == 390000.0 && totals.get("SPb") == 92000.0;
        });
    }

    private static void runDataDriven(Path csv) throws IOException {
        if (!Files.exists(csv)) {
            System.out.println("[data-driven] file not found: " + csv);
            failed++;
            return;
        }
        List<Sale> sales = new ArrayList<>();
        List<String> lines = Files.readAllLines(csv);
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] p = line.split(";", -1);
            if (p.length == 4) {
                sales.add(new Sale(p[0], p[1], p[2], Double.parseDouble(p[3])));
            }
        }

        SalesAnalyticsService service = new SalesAnalyticsService();
        
        // Проверка на данных из CSV
        check("CSV: max sale is S3", () -> 
            service.maxSale(sales).map(s -> s.id().equals("S3")).orElse(false));
        
        check("CSV: Ivanov total", () -> 
            service.totalsByManager(sales).get("Ivanov") == 390000.0);
        
        check("CSV: Moscow average", () -> 
            service.averageByRegion(sales, "Moscow") == 195000.0);
    }

    private static void runInteractive() {
        System.out.println("\n=== Interactive mode (stub) ===");
        System.out.println("Press Enter to exit...");
        new Scanner(System.in).nextLine();
    }

    private static void check(String name, CheckBody body) {
        try {
            boolean ok = body.run();
            if (ok) { passed++; System.out.println("[PASS] " + name); }
            else { failed++; System.out.println("[FAIL] " + name); }
        } catch (Exception e) {
            failed++; System.out.println("[FAIL] " + name + " exception: " + e.getMessage());
        }
    }

    @FunctionalInterface
    interface CheckBody { boolean run() throws Exception; }
}