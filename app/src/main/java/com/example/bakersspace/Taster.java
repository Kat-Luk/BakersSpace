package com.example.bakersspace;

import java.util.Random;

/**
 * The Taster crew member is fragile and has low resilience, but diva nonetheless,
 * if the Taster has the tea to spill the attack is 4 times stronger,
 * each round there is 40% chance to have the tea
 */
public class Taster extends CrewMember{
    private boolean hasTheTea;
    private final String[] teaQuotes = {
      "OMG! you won't believe this tea...",
      "The tea is teaing",
      "Bestie i have tea to spill",
      "Not me spilling everything rn. lol"
    };
    private final String[] noTeaQuotes = {
            "I mean I'm trying my best here...",
            "One sec I'm gathering intel",
            "I can offer a cup of tea... without the tea tho",
            "This is booooooring. We need some boiling tea!"
    };

    Taster(String name){
        super(name, "Taster", 6, 2, 70, 0);
        this.hasTheTea = false;
    }

    @Override
    public int act() {
        int damage = calculateDamage();
        Random random = new Random();
        hasTheTea = random.nextInt(100) < 40;

        if (hasTheTea) {
            System.out.println(getName() + ": " + teaQuotes[random.nextInt(teaQuotes.length)]);
            hasTheTea = false;
            return damage * 4;
        }
        System.out.println(getName() + ": " + noTeaQuotes[random.nextInt(noTeaQuotes.length)]);
        return damage;
    }
}
