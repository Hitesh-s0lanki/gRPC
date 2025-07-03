package com.grpc.basic;

public record JsonPerson(String name,
                         int age,
                         String email,
                         boolean employed,
                         double salary,
                         long bankAccountNumber,
                         int balance) {
}