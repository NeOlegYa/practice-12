package ru.edu.pr09;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class SalesAnalyticsService {

    // TODO 1 + Вариант 1 (часть А): отбираем строго больше порога
    public List<Sale> topSales(List<Sale> sales, double minAmount, int limit) {
        return sales.stream()
                .filter(s -> s.amount() > minAmount) // Строго больше!
                .sorted(Comparator.comparingDouble(Sale::amount).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    // TODO 2: максимум (Optional)
    public Optional<Sale> maxSale(List<Sale> sales) {
        return sales.stream()
                .max(Comparator.comparingDouble(Sale::amount));
    }

    // TODO 3: группировка по менеджеру + сумма
    public Map<String, Double> totalsByManager(List<Sale> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        Sale::manager,
                        Collectors.summingDouble(Sale::amount)
                ));
    }

    // TODO 4: средняя сумма по региону
    public double averageByRegion(List<Sale> sales, String region) {
        return sales.stream()
                .filter(s -> s.region().equals(region))
                .mapToDouble(Sale::amount)
                .average()
                .orElse(0.0);
    }

    // Вариант 1, часть Б: общая сумма по регионам
    public Map<String, Double> totalRevenueByRegion(List<Sale> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        Sale::region,
                        Collectors.summingDouble(Sale::amount)
                ));
    }
}