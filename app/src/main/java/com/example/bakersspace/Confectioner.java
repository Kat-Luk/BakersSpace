package com.example.bakersspace;

import java.util.Random;

/**
 * The Confectioner crew member builds up sugar level each round,
 * once he is on level 3 he gets sugar rush which adds +10 to his attack
 * after sugar rush attack he crashes for one round unable to attack, and starts building sugar level from zero again
 */
public class Confectioner extends CrewMember{
    private int sugarRushLevel;
    private boolean isCrashing;
    private String[] sugarRushQuotes = {
            "more passion more passion more energy more footwork more passion!",
            "ADHD kicking in",
            "LEEEEETTTTTSSSSS GOOOOOOOOOO"
    };
    private String[] noSugarRushQuotes = {
            "How about no",
            "I had a plan and then i didn't",
            "Executive dysfunction said not today",
            "Sorry I wasn't paying attention XD"
    };

    Confectioner(String name) {
        super(name, "Confectioner", 7, 4, 80, 0);
        this.sugarRushLevel = 0;
        this.isCrashing = false;
    }

    @Override
    public int act() {
        int damage = calculateDamage();
        Random random = new Random();
        if (isCrashing){
            System.out.println(getName() + ": " + noSugarRushQuotes[random.nextInt(noSugarRushQuotes.length)]);
            isCrashing = false;
            return 0;
        }
        sugarRushLevel++;
        if (sugarRushLevel >= 3) {
            System.out.println(getName() + ": " + sugarRushQuotes[random.nextInt(sugarRushQuotes.length)]);
            isCrashing = true;
            return damage + 10;
        } else {
            System.out.println(getName() + ": Sugar about to kick in... (" + sugarRushLevel + "/3)");
            return damage;
        }
    }
}
