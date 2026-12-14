package com.example.product.client;

import com.example.product.Product;
import com.example.product.ProductListRequest;
import com.example.product.ProductListResponse;
import com.example.product.ProductRequest;
import com.example.product.ProductServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;

import java.util.Iterator;
import java.util.concurrent.TimeUnit;

/**
 * Client for ProductService: unary calls, NOT_FOUND handling, a two-second
 * deadline, server-streaming consumption and graceful channel shutdown.
 */
public class ProductClient {

    public static final String HOST = "localhost";
    public static final int PORT = 9090;

    /** ID used for the deadline test (Task 4.3). */
    private static final int DEADLINE_TEST_ID = 7;

    public static void main(String[] args) throws Exception {
        ManagedChannel channel = ManagedChannelBuilder.forAddress(HOST, PORT)
                .usePlaintext()
                .build();

        try {
            ProductServiceGrpc.ProductServiceBlockingStub stub =
                    ProductServiceGrpc.newBlockingStub(channel);

            // ---- Task 4.1: unary GetProduct for three existing IDs ----
            section("Task 4.1 - GetProduct (unary)");
            for (int id : new int[]{1, 4, 8}) {
                Product product = stub.withDeadlineAfter(2, TimeUnit.SECONDS)
                        .getProduct(ProductRequest.newBuilder().setProductId(id).build());
                print(product);
            }

            // ---- Task 4.1: GetAvailableProducts ----
            section("Task 4.1 - GetAvailableProducts (unary list)");
            ProductListResponse list = stub.withDeadlineAfter(2, TimeUnit.SECONDS)
                    .getAvailableProducts(ProductListRequest.getDefaultInstance());
            System.out.println("Available products: " + list.getProductsCount());
            list.getProductsList().forEach(ProductClient::print);

            // ---- Task 4.2: NOT_FOUND ----
            section("Task 4.2 - Unknown ID (NOT_FOUND)");
            try {
                stub.withDeadlineAfter(2, TimeUnit.SECONDS)
                        .getProduct(ProductRequest.newBuilder().setProductId(999).build());
                System.out.println("Unexpected: product 999 was returned");
            } catch (StatusRuntimeException e) {
                Status.Code code = e.getStatus().getCode();
                System.out.println("Received status: " + code + " - " + e.getStatus().getDescription());
                System.out.println(code == Status.Code.NOT_FOUND
                        ? "OK: NOT_FOUND verified"
                        : "Unexpected status code");
            }

            // ---- Task 4.3: two-second deadline ----
            section("Task 4.3 - Two-second deadline");
            try {
                Product product = stub.withDeadlineAfter(2, TimeUnit.SECONDS)
                        .getProduct(ProductRequest.newBuilder().setProductId(DEADLINE_TEST_ID).build());
                System.out.println("Completed within the deadline:");
                print(product);
            } catch (StatusRuntimeException e) {
                if (e.getStatus().getCode() == Status.Code.DEADLINE_EXCEEDED) {
                    System.out.println("OK: DEADLINE_EXCEEDED - the server did not answer within 2 seconds");
                } else {
                    System.out.println("Unexpected status: " + e.getStatus());
                }
            }

            // ---- Task 4.4: server streaming ----
            section("Task 4.4 - StreamProducts (server streaming)");
            Iterator<Product> stream = stub.withDeadlineAfter(10, TimeUnit.SECONDS)
                    .streamProducts(ProductListRequest.getDefaultInstance());
            int count = 0;
            while (stream.hasNext()) {          // each product is printed as soon as it arrives
                Product product = stream.next();
                count++;
                System.out.print("[stream #" + count + "] ");
                print(product);
            }
            System.out.println("Stream completed, " + count + " products received.");

        } catch (StatusRuntimeException e) {
            System.err.println("RPC failed: " + e.getStatus());
        } finally {
            channel.shutdown();
            if (!channel.awaitTermination(5, TimeUnit.SECONDS)) {
                channel.shutdownNow();
            }
            System.out.println("\nChannel closed.");
        }
    }

    private static void section(String title) {
        System.out.println("\n=== " + title + " ===");
    }

    private static void print(Product p) {
        System.out.printf("#%d | %-38s | %-11s | %9.2f TL | available=%-5s | rating=%.1f%n",
                p.getProductId(), p.getName(), p.getCategory(), p.getPrice(),
                p.getAvailable(), p.getRating());
    }
}
