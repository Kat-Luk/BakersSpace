package com.example.bakersspace;

import android.annotation.SuppressLint;

import java.util.Random;
import java.util.UUID;

public abstract class CrewMember {
    private final String id;
    private String name;
    private String specialization;
    private int skill;
    private int resilience;
    private int maxEnergy;
    private int currentEnergy;
    private int experience;
    private static int totalCrewMembers = 0;
    private int avatarResId = -1;//need this so that the profile pic appears in the member info

    CrewMember(String name, String specialization, int skill, int resilence, int maxEnergy, int experience){
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.specialization = specialization;
        this.skill = skill;
        this.resilience = resilence;
        this.maxEnergy = maxEnergy;
        this.currentEnergy = maxEnergy;
        this.experience = experience;
        totalCrewMembers++;
    }

    CrewMember(){
        this.id = UUID.randomUUID().toString();
        totalCrewMembers++;
    }

    public int calculateDamage(){
        Random random = new Random();
        @SuppressLint({"NewApi", "LocalSuppress"}) int scale = random.nextInt(50, 150);
        return skill * scale / 100;
    }

    public abstract int act();

    public String getVoiceLine() {
        return "For SweetieBlob!";
    }

    public CrewMember defend(int damage){
        int energy = damage - getResilence();
        if (energy < 0) {
            energy = 0; //so we are not adding energy points if damage is less then resilience
        }
        setCurrentEnergy(getCurrentEnergy()-energy);
        return this;
    }
    public static int getTotalMembersCreated(){
        return totalCrewMembers;
    }

    /**
     * getters & setters
     */
    public String getId(){
        return this.id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name){
        this.name = name;
    }

    public String getSpecialization() {
        return specialization;
    }
    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public int getSkill() {
        return skill;
    }
    public void setSkill(int skill) {
        this.skill = skill;
    }

    public int getResilence() {
        return resilience;
    }
    public void setResilence(int resilence) {
        this.resilience = resilence;
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }
    public void setMaxEnergy(int maxEnergy) {
        this.maxEnergy = maxEnergy;
    }

    public int getCurrentEnergy() {
        return currentEnergy;
    }

    public void setCurrentEnergy(int currentEnergy) {
        this.currentEnergy = currentEnergy;
    }

    public int getExperience() {
        return experience;
    }
    public void setExperience(int experience) {
        this.experience = experience;
    }
    public int getAvatarResId() {
        return avatarResId;
    }
    public void setAvatarResId(int avatarResId) {
        this.avatarResId = avatarResId;
    }
}
