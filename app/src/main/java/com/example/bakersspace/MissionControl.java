package com.example.bakersspace;

import java.util.ArrayList;

public class MissionControl {
    private static MissionControl instance;
    private static ArrayList<String> missions = new ArrayList<>();

    private MissionControl() {}

    public static MissionControl getInstance() {
        if (instance == null) {
            instance = new MissionControl();
        }
        return instance;
    }

    public void launchMission(CrewMember cm1, CrewMember cm2) {
        int id = missions.size() + 1;
        Threat threat = new Threat();

        System.out.println("Mission started!");
        System.out.println("Mission ID: " + id);
        System.out.println("Crew members: 2");
        System.out.println("Threat: " + threat.getName());
        System.out.println("- Power: " + threat.getEnergy());
        System.out.println("- Skill: " + threat.getSkill());
        System.out.println("- Resilience: " + threat.getResilience());

        // activating once cm functionality is added
//        while (!threat.isDefeated() || !cm1.isDefeated() || !cm2.isDefeated()){
//            cm1.attack(threat);
//            cm2.attack(threat);
//            threat.attack(cm1);
//            threat.attack(cm2);
//        }
//
        if (threat.isDefeated()) {
            System.out.println("Threat defeated!");
        } else {
            System.out.println("Mission unsuccessful!");
        }
    }
}
