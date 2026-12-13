package com.one.es.v8.entity;

import lombok.Data;

@Data
public class Book {

    private Long id;

    private String text;

    private String language;

    private String author;

    private Double price;

    private String description;
}
