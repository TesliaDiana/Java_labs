package workshop.task_3_1;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Compares sequential, parallel stream, and CompletableFuture approaches
 * for querying product prices across multiple shops.
 */
public class BestPriceFinder {

    private static final double TAX_PERCENT = 0.08;
    private static final double PROMO_DISCOUNT = 0.05;
    private static final int MAX_THREAD_POOL_SIZE = 100;

    private static final Function<ProductPrice, ProductPrice> FINALPRICER = price -> {
        price.calculateFinalPrice();
        return price;
    };

    private static ExecutorService createDaemonExecutor(int requestedSize) {
        int poolSize = Math.max(1, Math.min(requestedSize, MAX_THREAD_POOL_SIZE));
        ThreadFactory daemonThreadFactory = runnable -> {
            Thread thread = new Thread(runnable);
            thread.setDaemon(true);
            return thread;
        };
        return Executors.newFixedThreadPool(poolSize, daemonThreadFactory);
    }

    public static List<ProductPrice> findPricesSequential(List<Shop> shops, String product) {
        if (shops == null || shops.isEmpty()) {
            return Collections.emptyList();
        }

        Function<Shop, ProductPrice> shopPricer = shop ->
                new ProductPrice(shop.getName(), shop.getPrice(product), TAX_PERCENT, PROMO_DISCOUNT);

        return shops.stream()
                .map(shopPricer.andThen(FINALPRICER))
                .collect(Collectors.toList());
    }

    public static List<ProductPrice> findPricesParallel(List<Shop> shops, String product) {
        if (shops == null || shops.isEmpty()) {
            return Collections.emptyList();
        }

        Function<Shop, ProductPrice> shopPricer = shop ->
                new ProductPrice(shop.getName(), shop.getPrice(product), TAX_PERCENT, PROMO_DISCOUNT);

        return shops.parallelStream()
                .map(shopPricer.andThen(FINALPRICER))
                .collect(Collectors.toList());
    }

    public static List<ProductPrice> findPricesFuture(List<Shop> shops, String product) {
        if (shops == null || shops.isEmpty()) {
            return Collections.emptyList();
        }

        ExecutorService executor = createDaemonExecutor(shops.size());
        try {
            List<CompletableFuture<ProductPrice>> priceFutures = shops.stream()
                    .map(shop -> CompletableFuture
                            .supplyAsync(
                                    () -> new ProductPrice(shop.getName(), shop.getPrice(product), TAX_PERCENT, PROMO_DISCOUNT),
                                    executor)
                            .thenApply(FINALPRICER))
                    .collect(Collectors.toList());

            return priceFutures.stream()
                    .map(CompletableFuture::join)
                    .collect(Collectors.toList());
        } finally {
            executor.shutdown();
        }
    }

    public static List<ProductPrice> findPricesFutureAsync(List<Shop> shops, String product) {
        if (shops == null || shops.isEmpty()) {
            return Collections.emptyList();
        }

        ExecutorService executorPrice = createDaemonExecutor(shops.size());
        ExecutorService executorFinalPrice = createDaemonExecutor(shops.size());
        try {
            List<CompletableFuture<ProductPrice>> priceFutures = shops.stream()
                    .map(shop -> CompletableFuture
                            .supplyAsync(
                                    () -> new ProductPrice(shop.getName(), shop.getPrice(product), TAX_PERCENT, PROMO_DISCOUNT),
                                    executorPrice)
                            .thenApplyAsync(FINALPRICER, executorFinalPrice))
                    .collect(Collectors.toList());

            return priceFutures.stream()
                    .map(CompletableFuture::join)
                    .collect(Collectors.toList());
        } finally {
            executorPrice.shutdown();
            executorFinalPrice.shutdown();
        }
    }

    public static List<ProductPrice> findPricesFutureAllOf(List<Shop> shops, String product) {
        if (shops == null || shops.isEmpty()) {
            return Collections.emptyList();
        }

        ExecutorService executor = createDaemonExecutor(shops.size());
        try {
            List<CompletableFuture<ProductPrice>> priceFutures = shops.stream()
                    .map(shop -> CompletableFuture
                            .supplyAsync(
                                    () -> new ProductPrice(shop.getName(), shop.getPrice(product), TAX_PERCENT, PROMO_DISCOUNT),
                                    executor)
                            .thenApply(FINALPRICER))
                    .collect(Collectors.toList());

            CompletableFuture<Void> allDone = CompletableFuture.allOf(
                    priceFutures.toArray(new CompletableFuture[0]));

            return allDone
                    .thenApply(ignored -> priceFutures.stream()
                            .map(CompletableFuture::join)
                            .collect(Collectors.toList()))
                    .join();
        } finally {
            executor.shutdown();
        }
    }

    public static List<ProductPrice> findPricesFutureComposed(List<Shop> shops, String product) {
        if (shops == null || shops.isEmpty()) {
            return Collections.emptyList();
        }

        ExecutorService executor = createDaemonExecutor(shops.size());
        try {
            List<CompletableFuture<ProductPrice>> priceFutures = shops.stream()
                    .map(shop -> CompletableFuture
                            .supplyAsync(
                                    () -> new ProductPrice(shop.getName(), shop.getPrice(product), TAX_PERCENT, PROMO_DISCOUNT),
                                    executor)
                            .thenCompose(price -> CompletableFuture.supplyAsync(
                                    () -> FINALPRICER.apply(price),
                                    executor)))
                    .collect(Collectors.toList());

            return CompletableFuture
                    .allOf(priceFutures.toArray(new CompletableFuture[0]))
                    .thenApply(ignored -> priceFutures.stream()
                            .map(CompletableFuture::join)
                            .collect(Collectors.toList()))
                    .join();
        } finally {
            executor.shutdown();
        }
    }
}
