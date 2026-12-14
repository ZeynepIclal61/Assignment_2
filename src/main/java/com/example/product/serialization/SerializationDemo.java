package com.example.product.serialization;

import com.example.product.ProductRequest;

/**
 * Task 5.1: serialize a ProductRequest with productId = 150, print the bytes
 * in hexadecimal, then parse them back and verify the ID.
 */
public class SerializationDemo {

    public static void main(String[] args) throws Exception {
        ProductRequest request = ProductRequest.newBuilder()
                .setProductId(150)
                .build();

        byte[] data = request.toByteArray();

        System.out.print("Serialized bytes (hex): ");
        for (byte value : data) {
            System.out.printf("%02X ", value & 0xFF);
        }
        System.out.println();
        System.out.println("Length: " + data.length + " bytes");

        ProductRequest decoded = ProductRequest.parseFrom(data);
        System.out.println("Decoded productId: " + decoded.getProductId());
        System.out.println(decoded.getProductId() == 150
                ? "OK: round trip successful"
                : "ERROR: decoded value does not match");
    }
}
