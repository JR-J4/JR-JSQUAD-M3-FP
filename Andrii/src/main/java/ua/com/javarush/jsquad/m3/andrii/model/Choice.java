package ua.com.javarush.jsquad.m3.andrii.model;

import lombok.AllArgsConstructor;
import lombok.Data;

// Генерує геттери, сеттери, equals, hashCode та toString
@Data

@AllArgsConstructor

public class Choice {
    private String text;
    private String nextNodeId;
}


