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
        if (isCrashing){
            isCrashing = false;
            sugarRushLevel = 0;
            return 0;
        }
        sugarRushLevel++;
        if (sugarRushLevel >= 3) {
            isCrashing = true;
            return damage + 10;
        } else {
            return damage;
        }
    }

    @Override
    public String getVoiceLine() {
        Random random = new Random();
        if (isCrashing) {
            return sugarRushQuotes[random.nextInt(sugarRushQuotes.length)];
        } else if (sugarRushLevel == 0) {
            return noSugarRushQuotes[random.nextInt(noSugarRushQuotes.length)];
        } else {
            return "Sugar about to kick in... (" + sugarRushLevel + "/3)";
        }
    }
}
