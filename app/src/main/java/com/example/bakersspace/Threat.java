package com.example.bakersspace;
import android.annotation.SuppressLint;

import java.util.Random;

public class Threat {
    private String name;
    private static int skill, resilience, energy, maxEnergy;
    private String[] names = {"Threat1", "Threat2", "Threat3", "Threat4", "Threat5"};

    /**
     * Constructor for Threat
     * Randomizes every threat's stats
     */
    public Threat() {
        Random random = new Random();
        int i = random.nextInt(names.length-1);
        name = names[i];
        int skill = random.nextInt(10);
        int resilience = random.nextInt(10);
        int energy = random.nextInt(10);
    }

    /**
     * The method returns true if the threat is defeated.
     * @return true if the threat is defeated, false otherwise
     */
    public boolean isDefeated(){
        if(energy <= 0){
            return true;
        }
        return false;
    }


    /**
     * The method ensures a threat attacks a crew member.
     * @param cm the threat's target
     */
    public static void attack(CrewMember cm){
        Random random = new Random();
        @SuppressLint({"NewApi", "LocalSuppress"}) int scale = random.nextInt(50, 150);//Api call misbehavior lol
        int damage = skill * scale / 100;    //scales damage randomly

        //add once Crewmember functionality is there
        //cm.setEnergy(cm.getEnergy() - damage);

    }


    /**
     * Getters and setters
     */
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public static int getSkill() {
        return skill;
    }

    public static void setSkill(int skill) {
        Threat.skill = skill;
    }

    public static int getResilience() {
        return resilience;
    }

    public static void setResilience(int resilience) {
        Threat.resilience = resilience;
    }

    public static int getEnergy() {
        return energy;
    }

    public static void setEnergy(int energy) {
        Threat.energy = energy;
    }

    public static int getMaxEnergy() {
        return maxEnergy;
    }

    public static void setMaxEnergy(int maxEnergy) {
        Threat.maxEnergy = maxEnergy;
    }

    public String[] getNames() {
        return names;
    }

    public void setNames(String[] names) {
        this.names = names;
    }
}
