package com.example.bakersspace;

import java.util.Random;

public class Threat {
    private String name;
    private int skill, resilience, energy, maxEnergy;
    private final String[] names = {"Candy Crab", "Tiramisu Thundercloud", "Biscuit Beaver", "Donut Deer", "Hungry Harpy"};

    /**
     * Constructor for Threat
     * Randomizes every threat's stats
     */
    public Threat() {
        Random random = new Random();
        int i = random.nextInt(names.length);
        this.name = names[i];
        this.skill = random.nextInt(10) + 5;
        this.resilience = random.nextInt(5) + 1;
        this.maxEnergy = random.nextInt(50) + 50;
        this.energy = maxEnergy;
    }

    /**
     * The method returns true if the threat is defeated.
     * @return true if the threat is defeated, false otherwise
     */
    public boolean isDefeated(){
        return energy <= 0;
    }

    /**
     * The method ensures a threat attacks a crew member with varied damage logic.
     * Includes Critical Hits, Misses, and Special Abilities based on Threat type.
     * @param cm the threat's target
     * @return message describing the attack
     */
    public String attack(CrewMember cm){
        Random random = new Random();
        int roll = random.nextInt(100);
        int scale = 100;
        String attackType = "striking";

        if (roll < 5) { // 5% Miss chance
            return name + " lunges at " + cm.getName() + " but trips and misses:(";
        } else if (roll < 25) { // 20% Special Ability chance
            scale = 200;
            attackType = getSpecialAbilityName();
        } else if (roll > 95) { // 5% Critical Hit chance
            scale = 500;
            attackType = "CRITICAL HITTING!! YOU'RE COOKED";
        }

        int damage = (skill * scale) / 100;
        cm.defend(damage);
        return name + " is " + attackType + " " + cm.getName() + ", inflicting " + damage + " damage!";
    }

    private String getSpecialAbilityName() {
        switch (name) {
            case "Candy Crab": return "snapping sweetly at";
            case "Tiramisu Thundercloud": return "tira missing";
            case "Biscuit Beaver": return "building that dam for";
            case "Donut Deer": return "having enough of glazing";
            case "Hungry Harpy": return "starting to feast on";
            default: return "rushing at";
        }
    }

    /**
     * Handles taking damage with defense mechanics of dodging.
     * @param damage the damage dealt to the threat
     * @return message describing the defense
     */
    public String defend(int damage) {
        Random random = new Random();
        
        // 15% dodge chance
        if (random.nextInt(100) < 15) {
            return name + " performed a quick maneuver and DODGED the attack!";
        }

        int currentResilience = resilience;
        StringBuilder sb = new StringBuilder();
        
        // Double resilience when below 35% health
        if (energy < (maxEnergy * 0.35)) {
            sb.append(name).append(" is angy!!>:( Its defenses have hardened!\n");
            currentResilience *= 2;
        }

        int actualDamage = damage - currentResilience;
        if (actualDamage < 0) {
            actualDamage = 0;
        }

        energy -= actualDamage;
        if (energy < 0) energy = 0;

        sb.append(name).append(" takes ").append(actualDamage).append(" damage! (Health: ").append(energy).append("/").append(maxEnergy).append(")");
        return sb.toString();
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

    public int getSkill() {
        return skill;
    }

    public void setSkill(int skill) {
        this.skill = skill;
    }

    public int getResilience() {
        return resilience;
    }

    public void setResilience(int resilience) {
        this.resilience = resilience;
    }

    public int getEnergy() {
        return energy;
    }

    public void setEnergy(int energy) {
        this.energy = energy;
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public void setMaxEnergy(int maxEnergy) {
        this.maxEnergy = maxEnergy;
    }

    public String[] getNames() {
        return names;
    }
}
