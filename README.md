# COMP301 – gRPC Product Service

**Course / assignment:** COMP301 Software Architectures – Building a gRPC-Based Product Service
**Student:** Zeynep İclal Ülper –
**Student no:** U20232905049

A standalone Product Service built with gRPC Java and Protocol Buffers. It has a server with an in-memory repository and a client that demonstrates unary RPCs, `NOT_FOUND` handling, a two-second deadline, server streaming, Protobuf serialization and schema evolution.

## Prerequisites

- JDK 21
- Maven 3.9.x
- gRPC Java `1.86.0`, Protobuf / `protoc` `3.25.9` (pinned in `pom.xml`)

## Project structure

```
src/main/proto/product.proto                                 Protobuf contract
src/main/java/com/example/product/repository/ProductRepository.java  In-memory data (9 products)
src/main/java/com/example/product/server/ProductServiceImpl.java     RPC implementations
src/main/java/com/example/product/server/ProductServer.java          gRPC server (port 9090)
src/main/java/com/example/product/client/ProductClient.java          Test client
src/main/java/com/example/product/serialization/SerializationDemo.java  Task 5.1
```

## Build

```bash
mvn clean compile
```

This runs `protoc` and the gRPC Java plugin. Generated sources go to `target/generated-sources/` (not committed).

## Run

Host / port: **localhost:9090**

**Terminal 1 – server**

```bash
mvn exec:java -Dexec.mainClass="com.example.product.server.ProductServer"
```

**Terminal 2 – client**

```bash
mvn exec:java -Dexec.mainClass="com.example.product.client.ProductClient"
```

The client runs in this order: GetProduct for IDs 1, 4 and 8 → GetAvailableProducts → unknown ID 999 (`NOT_FOUND`) → deadline test with ID 7 → StreamProducts → channel shutdown.

### Deadline test (Task 4.3)

All client calls use `withDeadlineAfter(2, TimeUnit.SECONDS)`. The artificial delay on the server is **disabled by default**, so the normal demo finishes without errors. To see `DEADLINE_EXCEEDED`, restart the server with the delay enabled for product 7 (3 s > 2 s deadline):

```bash
mvn exec:java -Dexec.mainClass="com.example.product.server.ProductServer" -Dproduct.slowProductId=7
```

Then run the client again. The deadline section prints:

```
OK: DEADLINE_EXCEEDED - the server did not answer within 2 seconds
```

### Serialization demo (Task 5.1)

```bash
mvn exec:java -Dexec.mainClass="com.example.product.serialization.SerializationDemo"
```

Output:

```
Serialized bytes (hex): 08 96 01
Length: 3 bytes
Decoded productId: 150
OK: round trip successful
```

`08` is the tag (field number 1, wire type 0 = varint): `(1 << 3) | 0 = 0x08`. `96 01` is 150 as a varint: the low 7 bits `0010110` with the continuation bit set give `0x96`, and the remaining bit `1` gives `0x01`.

## Contract summary

| Message | Fields |
|---|---|
| `Product` | `int32 product_id = 1`, `string name = 2`, `string description = 3`, `double price = 4`, `bool available = 5`, `string category = 6`, `float rating = 7` |
| `ProductRequest` | `int32 product_id = 1` |
| `ProductListRequest` | *(empty)* |
| `ProductListResponse` | `repeated Product products = 1` |

| RPC | Type |
|---|---|
| `GetProduct(ProductRequest) returns (Product)` | unary |
| `GetAvailableProducts(ProductListRequest) returns (ProductListResponse)` | unary |
| `StreamProducts(ProductListRequest) returns (stream Product)` | server streaming |

### Schema evolution (Task 5.2)

`float rating = 7` was added to `Product` after the original six fields, using the next unused field number. No existing field number was changed or reused. Every sample product has a rating, and the client prints it.

## Sample data

9 products in Electronics, Books, Home and Accessories. IDs 3, 5 and 9 are unavailable, so `GetAvailableProducts` and `StreamProducts` return 6 products.

## Incomplete features

None.
