package ru.edu.pr09;

import java.util.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

public class SelfCheck {

    private static int passed = 0;

    // Вывод результата unit-проверки
    private static void check(int number, boolean ok) {
        if (ok) {
            System.out.println("PASS " + number);
            passed++;
        } else {
            System.out.println("FAIL " + number);
        }
    }

    // Сравнение дробных чисел
    private static boolean equal(double actual, double expected) {
        return Math.abs(actual - expected) < 0.001;
    }

    public static void main(String[] args) {

        // Отдельный запуск data-driven режима
        if (args.length > 0 && args[0].equals("data")) {
            runDataDriven();
            return;
        }

        // Интерактивный режим
        if (args.length > 0 && args[0].equals("--interactive")) {
            runInteractive();
            return;
        }

        // ===== UNIT-ПРОВЕРКИ =====

        SalesAnalyticsService service = new SalesAnalyticsService();

        Sale s1 = new Sale("S1", "Ivanov", "Moscow", 150000);
        Sale s2 = new Sale("S2", "Petrova", "SPb", 92000);
        Sale s3 = new Sale("S3", "Ivanov", "Moscow", 240000);
        Sale s4 = new Sale("S4", "Lee", "Kazan", 45000);

        List<Sale> sales = new ArrayList<>(
                List.of(s1, s2, s3, s4));

        List<Sale> original = new ArrayList<>(sales);

        System.out.println("=== UNIT CHECKS ===");

        try {

            // 1. Топ продаж с учётом порога 200000
            check(1, service.topSales(sales, 50000, 3)
                    .equals(List.of(s3)));

            // 2. Пустой список
            check(2, service.topSales(List.of(), 50000, 3)
                    .isEmpty());

            // 3. Все продажи ниже порога
            check(3, service.topSales(sales, 300000, 3)
                    .isEmpty());

            // 4. Ограничение количества
            Sale extra = new Sale(
                    "S7", "Lee", "Kazan", 220000);

            check(4, service.topSales(
                    List.of(s1, s2, s3, s4, extra), 0, 2)
                    .equals(List.of(s3, extra)));

            // 5. Исходный список не изменился
            check(5, sales.size() == 4
                    && sales.equals(original));

            // 6. Максимальная продажа
            check(6, service.maxSale(sales)
                    .equals(Optional.of(s3)));

            // 7. Максимум пустого списка
            check(7, service.maxSale(List.of())
                    .isEmpty());

            // 8. Максимум одной продажи
            check(8, service.maxSale(List.of(s1))
                    .equals(Optional.of(s1)));

            // 9. Суммы продаж по менеджерам
            Map<String, Double> totals =
                    service.totalsByManager(sales);

            check(9, totals.size() == 3
                    && equal(totals.get("Ivanov"), 390000.0));

            // 10. Группировка пустого списка
            check(10, service.totalsByManager(List.of())
                    .isEmpty());

            // 11. Продажи одного менеджера
            check(11, service.totalsByManager(List.of(s1, s3))
                    .size() == 1);

            // 12. Средняя сумма по Moscow
            check(12, equal(
                    service.averageByRegion(sales, "Moscow"),
                    195000.0));

            // 13. Несуществующий регион
            check(13, equal(
                    service.averageByRegion(sales, "Omsk"),
                    0.0));

            // 14. Среднее для пустого списка
            check(14, equal(
                    service.averageByRegion(List.of(), "Moscow"),
                    0.0));

            // 15. Сортировка по убыванию суммы
            check(15, service.topSales(sales, 0, 4)
                    .get(0).equals(s3));

            // 16. Вторичная сортировка по менеджеру
            Sale a = new Sale(
                    "S5", "Petrova", "Moscow", 150000);

            Sale b = new Sale(
                    "S6", "Ivanov", "Moscow", 150000);

            List<Sale> sorted = List.of(a, b).stream()
                    .sorted(Comparator.comparingDouble(Sale::amount)
                            .reversed()
                            .thenComparing(Sale::manager))
                    .toList();

            check(16, sorted.equals(List.of(b, a)));

            // 17. Отсутствие изменения исходных данных
            service.topSales(sales, 50000, 3);

            check(17, sales.equals(original));

            // 18. Возвращается новый список
            List<Sale> result =
                    service.topSales(sales, 50000, 2);

            check(18, result != sales
                    && result.equals(List.of(s3)));

            // ===== ВАРИАНТ 4. ЧАСТЬ А =====

            // 19. Сумма 199999 не проходит порог
            Sale v1 = new Sale(
                    "V1", "Ivanov", "Moscow", 199999);

            check(19, service.topSales(List.of(v1), 0, 1)
                    .isEmpty());

            // 20. Сумма ровно 200000 проходит порог
            Sale v2 = new Sale(
                    "V2", "Ivanov", "Moscow", 200000);

            check(20, service.topSales(List.of(v2), 0, 1)
                    .equals(List.of(v2)));

            // ===== ВАРИАНТ 4. ЧАСТЬ Б =====

            // 21. Победитель определяется общей выручкой, а не одной сделкой
            check(21, service.bestManager(List.of(
                    new Sale("B1", "Ivanov", "Moscow", 150000),
                    new Sale("B2", "Ivanov", "SPb", 150000),
                    new Sale("B3", "Petrova", "Kazan", 250000)))
                    .equals(Optional.of("Ivanov")));

            // 22. Для пустого списка менеджера нет
            check(22, service.bestManager(List.of()).isEmpty());

            // 23. Равная выручка: устойчивый выбор по имени менеджера
            check(23, service.bestManager(List.of(
                    new Sale("B4", "Petrova", "SPb", 200000),
                    new Sale("B5", "Ivanov", "Moscow", 200000)))
                    .equals(Optional.of("Ivanov")));

        } catch (Exception e) {
            System.out.println(
                    "FAIL exception: " + e.getMessage());
        }

        System.out.println(
                "Unit checks: " + passed + "/23 passed");

        // Автоматический запуск data-driven режима
        runDataDriven();
    }

    // ===== DATA-DRIVEN РЕЖИМ =====

    private static void runDataDriven() {

        SalesAnalyticsService service =
                new SalesAnalyticsService();

        int passedData = 0;
        int totalData = 0;

        Path path = Path.of("data", "sample.csv");

        System.out.println("\n=== DATA-DRIVEN ===");

        try (BufferedReader reader = Files.newBufferedReader(
                path, StandardCharsets.UTF_8)) {

            String line;
            boolean headerSkipped = false;

            while ((line = reader.readLine()) != null) {

                // Пропускаем пустые строки и комментарии
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }

                // Пропускаем заголовок CSV
                if (!headerSkipped) {
                    headerSkipped = true;
                    continue;
                }

                totalData++;

                try {

                    String[] parts = line.split(";", -1);

                    if (parts.length != 5) {
                        throw new IllegalArgumentException(
                                "Expected 5 columns");
                    }

                    String id = parts[0];
                    String manager = parts[1];
                    String region = parts[2];

                    double amount =
                            Double.parseDouble(parts[3]);

                    if (amount <= 0 || !Double.isFinite(amount)) {
                        throw new IllegalArgumentException(
                                "Amount must be positive and finite");
                    }

                    if (!parts[4].equals("true")
                            && !parts[4].equals("false")) {
                        throw new IllegalArgumentException(
                                "Expected true or false");
                    }

                    boolean expected =
                            Boolean.parseBoolean(parts[4]);

                    Sale sale = new Sale(
                            id, manager, region, amount);

                    boolean actual = !service.topSales(
                            List.of(sale), 0, 1)
                            .isEmpty();

                    if (actual == expected) {
                        System.out.println("PASS");
                        passedData++;
                    } else {
                        System.out.println("FAIL");
                    }

                } catch (Exception e) {
                    System.out.println("FAIL");
                }
            }

        } catch (IOException e) {
            System.out.println(
                    "FAIL CSV: " + e.getMessage());
            return;
        }

        System.out.println("Data-driven: "
                + passedData + "/" + totalData + " passed");
    }

    // ===== ИНТЕРАКТИВНЫЙ РЕЖИМ =====

    private static void runInteractive() {

        Scanner scanner = new Scanner(System.in);

        SalesAnalyticsService service =
                new SalesAnalyticsService();

        List<Sale> sales = new ArrayList<>();

        System.out.println("=== INTERACTIVE MODE ===");
        System.out.println("Type exit or press Enter to stop.");

        while (true) {

            System.out.print("\nSale ID: ");
            String id = scanner.nextLine().trim();

            // Завершение интерактивного режима
            if (id.isEmpty() || id.equalsIgnoreCase("exit")) {
                break;
            }

            try {

                System.out.print("Manager: ");
                String manager = scanner.nextLine().trim();

                System.out.print("Region: ");
                String region = scanner.nextLine().trim();

                System.out.print("Amount: ");
                double amount = Double.parseDouble(
                        scanner.nextLine().trim());

                if (amount <= 0 || !Double.isFinite(amount)) {
                    throw new IllegalArgumentException(
                            "Amount must be positive and finite");
                }

                if (manager.isEmpty() || region.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Manager and region cannot be empty");
                }

                Sale sale = new Sale(
                        id, manager, region, amount);

                // Добавляем продажу в общий список
                sales.add(sale);

                // Вывод результатов анализа
                System.out.println("\n=== RESULTS ===");

                System.out.println("Top sales: "
                        + service.topSales(sales, 200000, 3));

                System.out.println("Max sale: "
                        + service.maxSale(sales));

                System.out.println("Totals by manager: "
                        + service.totalsByManager(sales));

                System.out.println("Average by region: "
                        + service.averageByRegion(sales, region));

                // Вариант 4. Часть Б
                System.out.println("Best manager: "
                        + service.bestManager(sales));

            } catch (IllegalArgumentException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }

        scanner.close();

        System.out.println("Interactive mode finished.");
    }
}
