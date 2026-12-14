package com.example.product.server;

import com.example.product.Product;
import com.example.product.ProductListRequest;
import com.example.product.ProductListResponse;
import com.example.product.ProductRequest;
import com.example.product.ProductServiceGrpc;
import com.example.product.repository.ProductRepository;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import java.util.List;

/**
 * gRPC implementation of ProductService.
 *
 * - GetProduct: unary response; NOT_FOUND for an unknown ID.
 * - GetAvailableProducts: one response containing all available products.
 * - StreamProducts: sends available products individually to the observer.
 */
public class ProductServiceImpl extends ProductServiceGrpc.ProductServiceImplBase {

    /**
     * Task 4.3: artificial delay used ONLY to demonstrate DEADLINE_EXCEEDED.
     * Disabled by default. Start the server with -Dproduct.slowProductId=7
     * to make GetProduct for ID 7 sleep longer than the client's 2 s deadline.
     */
    private static final int SLOW_PRODUCT_ID = Integer.getInteger("product.slowProductId", -1);
    private static final long SLOW_DELAY_MS = 3000;

    /** Small pause between streamed items so it is visible that they arrive one by one. */
    private static final long STREAM_DELAY_MS = 500;

    private final ProductRepository repository;

    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void getProduct(ProductRequest request, StreamObserver<Product> responseObserver) {
        int id = request.getProductId();
        System.out.println("[server] GetProduct id=" + id);

        if (id == SLOW_PRODUCT_ID) {
            System.out.println("[server] Artificial delay of " + SLOW_DELAY_MS + " ms for id=" + id);
            try {
                Thread.sleep(SLOW_DELAY_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                responseObserver.onError(Status.CANCELLED
                        .withDescription("Interrupted").asRuntimeException());
                return;
            }
        }

        repository.findById(id).ifPresentOrElse(
                product -> {
                    responseObserver.onNext(product);
                    responseObserver.onCompleted();
                },
                () -> responseObserver.onError(Status.NOT_FOUND
                        .withDescription("Product with ID " + id + " was not found")
                        .asRuntimeException()));
    }

    @Override
    public void getAvailableProducts(ProductListRequest request,
                                     StreamObserver<ProductListResponse> responseObserver) {
        System.out.println("[server] GetAvailableProducts");
        try {
            ProductListResponse response = ProductListResponse.newBuilder()
                    .addAllProducts(repository.findAvailable())
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Failed to load products: " + e.getMessage())
                    .withCause(e)
                    .asRuntimeException());
        }
    }

    @Override
    public void streamProducts(ProductListRequest request, StreamObserver<Product> responseObserver) {
        System.out.println("[server] StreamProducts");
        try {
            List<Product> available = repository.findAvailable();
            for (Product product : available) {
                System.out.println("[server]   -> streaming id=" + product.getProductId());
                responseObserver.onNext(product);
                Thread.sleep(STREAM_DELAY_MS);
            }
            responseObserver.onCompleted();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            responseObserver.onError(Status.CANCELLED
                    .withDescription("Streaming interrupted").asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Streaming failed: " + e.getMessage())
                    .withCause(e)
                    .asRuntimeException());
        }
    }
}
