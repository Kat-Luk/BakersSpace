package com.example.bakersspace;

import java.util.ArrayList;
import java.util.List;

/**
 * OvenQuarters is like a waiting room for crew members.
 * When crew members are not on a mission or training, they rest here.
 * You can add new members, recharge their energy, or send them off to train.
 * This class is a "singleton" - that means there is only ever ONE OvenQuarters
 * in the whole game. You get access to it by calling OvenQuarters.getInstance().
 */
public class OvenQuarters {

    // This is the one and only OvenQuarters object that will ever exist
    private static OvenQuarters instance;

    // A list that stores all the crew members currently resting here
    private List<CrewMember> members = new ArrayList<>();

    // The constructor is private so nobody can do "new OvenQuarters()" by accident
    private OvenQuarters() {}

    /**
     * Use this to get the OvenQuarters anywhere in your code.
     * Example: OvenQuarters oven = OvenQuarters.getInstance();
     */
    public static OvenQuarters getInstance() {
        // If no OvenQuarters exists yet, create one
        if (instance == null) {
            instance = new OvenQuarters();
        }
        // Return the existing one
        return instance;
    }

    /**
     * Adds a new crew member to the Oven Quarters.
     * Call this right after creating a new Baker, Chef, Taster, etc.
     * Example:
     *   Baker maisie = new Baker("Maisie");
     *   oven.bakeCrewMember(maisie);
     */
    public void bakeCrewMember(CrewMember newMember) {
        members.add(newMember);
        System.out.println(newMember.getName() + " has been baked and placed in Oven Quarters!");
    }

    /**
     * Removes a crew member from the list using their unique ID.
     * This is called automatically when you send someone to train or on a mission.
     */
    public void removeCrewMember(String id) {
        // Loop through the list and remove the one whose ID matches
        members.removeIf(member -> member.getId().equals(id));
    }

    /**
     * Finds and returns a crew member by their ID.
     * Returns null if no one with that ID is found.
     */
    public CrewMember getCrewMember(String id) {
        // Go through each member and return the first one whose ID matches
        for (CrewMember member : members) {
            if (member.getId().equals(id)) {
                return member;
            }
        }
        return null; // Nobody found with that ID
    }

    /**
     * Refills a crew member's energy back to their maximum.
     * Think of it like plugging them in to charge overnight.
     */
    public void rechargeCrewMember(String id) {
        CrewMember member = getCrewMember(id); // First find the member

        if (member != null) {
            // Set their current energy back to their max energy
            member.setCurrentEnergy(member.getMaxEnergy());
            System.out.println(member.getName() + " is fully recharged! "
                    + "Energy: " + member.getCurrentEnergy() + "/" + member.getMaxEnergy());
        } else {
            System.out.println("No crew member found with that ID.");
        }
    }

    /**
     * Recharges every crew member in Oven Quarters at once.
     * Useful at the start of a new day/round.
     */
    public void rechargeAll() {
        for (CrewMember member : members) {
            member.setCurrentEnergy(member.getMaxEnergy());
        }
        System.out.println("All crew members have been recharged!");
    }

    /**
     * Sends a crew member to the Cooking Simulation for training.
     * They are removed from Oven Quarters while they train.
     * Returns the training session so you can run it.
     * Example:
     *   CookingSimulation session = oven.sendToSimulation(maisie.getId());
     *   session.runSession();
     */
    public CookingSimulation sendToSimulation(String id) {
        CrewMember member = getCrewMember(id); // Find the member first

        // Check if the member actually exists
        if (member == null) {
            System.out.println("No crew member found with that ID.");
            return null;
        }

        // Check if they have enough energy to train
        if (member.getCurrentEnergy() <= 10) {
            System.out.println(member.getName() + " is too tired to train! Recharge them first.");
            return null;
        }

        // Remove them from Oven Quarters while they go train
        removeCrewMember(id);
        System.out.println(member.getName() + " is heading to the Cooking Simulation!");

        // Create and return a new training session for this member
        return new CookingSimulation(member);
    }

    /**
     * Call this when a crew member finishes training and comes back.
     * This adds them back into the Oven Quarters list.
     */
    public void receiveFromSimulation(CrewMember member) {
        members.add(member);
        System.out.println(member.getName() + " is back from training! New skill level: " + member.getSkill());
    }

    /**
     * Prints out every crew member currently in Oven Quarters with their stats.
     */
    public void listMembers() {
        if (members.isEmpty()) {
            System.out.println("Oven Quarters is empty!");
            return;
        }

        System.out.println("=== Oven Quarters ===");
        for (CrewMember member : members) {
            System.out.println("- " + member.getName()
                    + " | Type: " + member.getSpecialization()
                    + " | Skill: " + member.getSkill()
                    + " | Resilience: " + member.getResilence()
                    + " | Energy: " + member.getCurrentEnergy() + "/" + member.getMaxEnergy()
                    + " | XP: " + member.getExperience());
        }
        System.out.println("Total members resting: " + members.size());
    }

    /**
     * Returns the full list of crew members currently in Oven Quarters.
     * Useful if you need to display them in a RecyclerView or loop through them.
     */
    public List<CrewMember> getMembers() {
        return members;
    }

    /**
     * Returns how many crew members are currently in Oven Quarters.
     * @return number of members
     */
    public int getMemberCount() {
        return members.size();
    }
}