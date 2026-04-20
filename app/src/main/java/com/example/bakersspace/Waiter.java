package com.example.bakersspace;

import java.util.Random;

/**
 * The waiter crew member is all about serving... obviously
 * the waiter starts serving with serve level at 5,
 * each round the serve level adds (+1),
 * less than 5 serve level - basic damage, from 5 up to 9 (including) - doubled damage, 10 and more serve level - tripled damage,
 * if waiter gets hit serve level is subtracted (not cool... aura -2)
 */
public class Waiter extends CrewMember{
    private int servingLevel;
    private final String[] servingQuotes = {
            "ATE. Left no crumbs.",
            "Can you serve? Yes. Yes I can 💅",
            "Serving 💅"
    };
    private final String[] noServingQuotes = {
            "That did NOT serve",
            "The disrespect?! The audacity?!",
            "Serving 💅",
            "Can you serve? No sir I cannot ToT"
    };

    Waiter(String name){
        super(name, "Waiter", 6, 5, 90, 0);
        this.servingLevel = 5;
    }

    @Override
    public int act() {
        int damage = calculateDamage();
        servingLevel++;
        if (servingLevel >= 10) {
            servingLevel = 10;
            return damage * 3;
        } else if (servingLevel >= 5) {
            return damage * 2;
        }
        return damage;
    }

    @Override
    public String getVoiceLine() {
        Random random = new Random();
        if (servingLevel >= 5) {
            return servingQuotes[random.nextInt(servingQuotes.length)];
        }
        return noServingQuotes[random.nextInt(noServingQuotes.length)];
    }

    @Override
    public CrewMember defend(int damage) {
        servingLevel -= 2;
        if (servingLevel < 0) {
            servingLevel = 0;
        }
        return super.defend(damage);
    }
}
