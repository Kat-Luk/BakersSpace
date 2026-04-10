package com.example.bakersspace;

import java.util.Random;

/**
 * The Potager crew member or as we like to call him - The soup dude,
 * switches between Hot N Cold every round,
 * if soup is hot the damage is doubled, but takes 5 from his life,
 * if soup is cold the damaged is halved, but adds 10 to his life.
 * May I interest you with Adam Driver appreciating good soup? -> https://www.youtube.com/watch?v=gkXzeZ0KE5Q
 */
public class Potager extends CrewMember{
    private boolean isHot;
    private final String[] attackQuotes = {
            "Good soup 👌",
            "Let me cook!",
            "I'm on fire!",
            "I need to let off some steam",
            "My soup is almost as hot as you, pumpkin <3",
            "This soup bussin’ bussin’",
            "'Cause you're hot, then you're cold!"
    };
    Potager(String name) {
        super(name, "Potager", 10, 5, 90, 0);
        this.isHot = true;
    }

    @Override
    public int act() {
        int damage = calculateDamage();
        Random random = new Random();
        System.out.println(getName() + ": " + attackQuotes[random.nextInt(attackQuotes.length)]);

        if (isHot) {
            this.setCurrentEnergy(this.getCurrentEnergy() - 5);
            isHot = false;
            return damage * 2;
        } else {
            this.setCurrentEnergy(this.getCurrentEnergy() + 10);
            isHot = true;
            return damage / 2;
        }
    }
}
