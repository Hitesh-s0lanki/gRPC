package com.grpc.basic;

import com.grpc.models.section2.Book;
import com.grpc.models.section2.Library;

import java.util.Arrays;

public class SimpleProtoDemo {

    private static Book newBookBuilder(String title, String author, int publication_year){
        return Book.newBuilder()
                .setTitle(title)
                .setAuthor(author)
                .setPublicationYear(publication_year)
                .build();
    }

    public static void main(String[] args) {

        Library message = Library.newBuilder()
                .setName("Poddar")
                .addAllBooks(Arrays.asList(
                        newBookBuilder("All in One", "Hitesh", 3),
                        newBookBuilder("One in ALl", "Kapil", 2)
                ))
                .build();

        System.out.println(message);

    }
}
