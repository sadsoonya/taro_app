package com.example.tarotwhisper;

public class Card {
    private String name;
    private String meaning;

    public Card(String name, String meaning) {
        this.name = name;
        this.meaning = meaning;
    }

    public String getName() { return name; }
    public String getMeaning() { return meaning; }
}