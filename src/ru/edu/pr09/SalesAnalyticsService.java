package ru.edu.pr09;

import java.util.*;
import java.util.stream.*;

public class SalesAnalyticsService {

    // Получение топа очень крупных продаж (вариант 4, часть А)
    public List<Sale> topSales(List<Sale> sales, double min, int limit) {
        return sales.stream()
                .filter(s -> s.amount() >= Math.max(min, 200000))
                .sorted(Comparator.comparingDouble(Sale::amount).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    // Поиск максимальной продажи
    public Optional<Sale> maxSale(List<Sale> sales) {
        return sales.stream()
                .max(Comparator.comparingDouble(Sale::amount));
    }

    // Суммирование продаж по менеджерам
    public Map<String, Double> totalsByManager(List<Sale> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        Sale::manager,
                        Collectors.summingDouble(Sale::amount)
                ));
    }

    // Средняя сумма продаж по региону
    public double averageByRegion(List<Sale> sales, String region) {
        return sales.stream()
                .filter(s -> s.region().equals(region))
                .mapToDouble(Sale::amount)
                .average()
                .orElse(0.0);
    }

    // Менеджер с наибольшей суммарной выручкой (вариант 4, часть Б)
    public Optional<String> bestManager(List<Sale> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        Sale::manager,
                        Collectors.summingDouble(Sale::amount)))
                .entrySet().stream()
                .max(Comparator.<Map.Entry<String, Double>>comparingDouble(Map.Entry::getValue)
                        .thenComparing(Map.Entry::getKey, Comparator.reverseOrder()))
                .map(Map.Entry::getKey);
    }
}
