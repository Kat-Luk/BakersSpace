package com.example.bakersspace;

import java.util.ArrayList;
import java.util.List;

public class MissionControl {
    private static MissionControl instance;
    private final List<String> missionHistory = new ArrayList<>();

    private MissionControl() {}

    public static MissionControl getInstance() {
        if (instance == null) {
            instance = new MissionControl();
        }
        return instance;
    }

    /**
     * Launches a mission with two crew members against a generated threat.
     * Rounds play out: CM1 acts, Threat attacks CM1, CM2 acts, Threat attacks CM2.
     *
     * @param cm1 First crew member
     * @param cm2 Second crew member
     */
    public void launchMission(CrewMember cm1, CrewMember cm2) {
        Threat threat = new Threat();
        int round = 1;

        System.out.println("--- Mission Started! ---");
        System.out.println("Crew: " + cm1.getName() + " & " + cm2.getName());
        System.out.println("Threat: " + threat.getName() + " (Energy: " + threat.getEnergy() + ")");

        while (!threat.isDefeated() && (cm1.getCurrentEnergy() > 0 || cm2.getCurrentEnergy() > 0)) {
            System.out.println("\nRound " + round++);

            // Crew Member 1 Turn
            if (cm1.getCurrentEnergy() > 0) {
                int damage = cm1.act();
                threat.defend(damage);
                if (threat.isDefeated()) break;
                
                // Threat counter-attacks CM1
                threat.attack(cm1);
                if (cm1.getCurrentEnergy() <= 0) {
                    System.out.println(cm1.getName() + " has fallen!");
                }
            }

            // Crew Member 2 Turn
            if (threat.isDefeated()) break;
            
            if (cm2.getCurrentEnergy() > 0) {
                int damage = cm2.act();
                threat.defend(damage);
                if (threat.isDefeated()) break;

                // Threat counter-attacks CM2
                threat.attack(cm2);
                if (cm2.getCurrentEnergy() <= 0) {
                    System.out.println(cm2.getName() + " has fallen!");
                }
            }
            
            if (cm1.getCurrentEnergy() <= 0 && cm2.getCurrentEnergy() <= 0) {
                break; // Both defeated
            }
        }

        finalizeMission(cm1, cm2, threat);
    }

    private void finalizeMission(CrewMember cm1, CrewMember cm2, Threat threat) {
        Storage storage = Storage.getInstance();
        if (threat.isDefeated()) {
            System.out.println("\nMISSION SUCCESS! " + threat.getName() + " was defeated.");
            missionHistory.add("Success: " + threat.getName() + " defeated by " + cm1.getName() + " and " + cm2.getName());
            
            // Gain experience for survivors
            if (cm1.getCurrentEnergy() > 0) {
                cm1.setExperience(cm1.getExperience() + 20);
                System.out.println(cm1.getName() + " gained 20 XP!");
            }
            if (cm2.getCurrentEnergy() > 0) {
                cm2.setExperience(cm2.getExperience() + 20);
                System.out.println(cm2.getName() + " gained 20 XP!");
            }
        } else {
            System.out.println("\nMISSION FAILED! The crew was defeated by " + threat.getName());
            missionHistory.add("Failure: Crew defeated by " + threat.getName());
        }

        // Remove defeated members from program
        if (cm1.getCurrentEnergy() <= 0) {
            System.out.println(cm1.getName() + " has been removed from the crew.");
            storage.removeCrewMember(cm1);
        }
        if (cm2.getCurrentEnergy() <= 0) {
            System.out.println(cm2.getName() + " has been removed from the crew.");
            storage.removeCrewMember(cm2);
        }
    }

    public List<String> getMissionHistory() {
        return missionHistory;
    }
}
