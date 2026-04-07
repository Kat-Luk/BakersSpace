package com.example.bakersspace;

import java.util.Random;

/**
 * The (Gordon Ramsay inspired) Chef crew member gets angrier the harder the threat hits him, Tee hee,
 * the angrier he is, the harder he hits (It rhymes OwO)
 */
public class Chef extends CrewMember{
    private int lastDamageTaken;
    private final String[] gordonRamsayQuotes = {
            "What are you?! An idiot sandwich!",
            "It's raw! It's f*cking RAW!",
            "This chicken is pinker than your f*cking lipstick!",
            "You f*cking donut!",
            "You twat",
            "You surprise me... to how shit you are!"
    };
    Chef(String name) {
        super(name, "Chef", 8, 6, 100, 0);
        this.lastDamageTaken = 0;
    }

    @Override
    public int act() {
        int damage = calculateDamage();
        Random random = new Random();
        System.out.println(getName() + ": " + gordonRamsayQuotes[random.nextInt(gordonRamsayQuotes.length)]);
        int rageDamage = damage + lastDamageTaken;
        lastDamageTaken = 0;
        return rageDamage;
    }

    @Override
    public CrewMember defend(int damage) {
        lastDamageTaken = damage;
        return super.defend(damage);
    }
}
