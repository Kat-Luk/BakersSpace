package com.example.bakersspace;

import java.util.Random;

/**
 * The Baker crew member fights with different types of bread as their weapon,
 * different breads adds different values to the attack,
 * croissant being the weakest... the worst it can do is making a mess :( and rye being the strongest as it is quite literally an edible brick
 * please watch this absolute banger to appreciate our attack quotes : https://www.youtube.com/watch?v=J1DAmmROUX8
 */
public class Baker extends CrewMember{
    private final String[] breadTypes = {
            "garlic", "focaccia", "naan", "baguette", "croissant", "rye", "brioche"
    };
    private int currentBreadIndex;
    private final String[] attackQuotes = {
            "All I, all I, all I, all I Wanted was a bit of bread",
            "Mama called me disappointment, Papa called me fat",
            "It's always on my mind Bread",
            "Sold my mom for a piece of pie, Bye-bye",
            "Oh, mamma mia That was a bad idea Explosive diarrhea",
            "Bread makes me kinda horny",
            "I'm a celiac and dead"
    };
    Baker(String name){
        super(name, "Baker", 5, 7, 100, 0);
        this.currentBreadIndex = 0;
    }


    @Override
    public int act() {
        int damage = calculateDamage();
        String currentBread = breadTypes[currentBreadIndex];
        currentBreadIndex = (currentBreadIndex + 1) % breadTypes.length;
        
        switch (currentBread) {
            case "croissant":
                return damage + 1;
            case "brioche":
                return damage + 3;
            case "focaccia":
                return damage + 5;
            case "naan":
                return damage + 7;
            case "garlic":
                return damage + 9;
            case "baguette":
                return damage + 11;
            default:
                return damage + 13;
        }
    }

    @Override
    public String getVoiceLine() {
        return attackQuotes[new Random().nextInt(attackQuotes.length)];
    }
}
