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
     * Interface to receive live updates from the mission.
     */
    public interface MissionListener {
        void onActionUpdate(String message);
        void onStateUpdate(String threatName, int cm1Hp, int cm1Max, int cm2Hp, int cm2Max, int threatHp, int threatMax);
        void onMissionEnd(boolean success, String summary);
    }

    /**
     * Sends step-by-step updates to the listener so the display can update!!
     */
    public void launchMission(CrewMember cm1, CrewMember cm2, MissionListener listener) {
        Threat threat = new Threat();
        int round = 1;

        listener.onActionUpdate("--- Mission Started! ---");
        listener.onActionUpdate("Crew: " + cm1.getName() + " & " + cm2.getName());
        listener.onActionUpdate("Threat spotted: " + threat.getName() + "!");
        
        // Initial state
        sendState(cm1, cm2, threat, listener);

        while (!threat.isDefeated() && (cm1.getCurrentEnergy() > 0 || cm2.getCurrentEnergy() > 0)) {
            listener.onActionUpdate("ROUND " + round++);

            // Crew Member 1 Turn
            if (cm1.getCurrentEnergy() > 0) {
                int damage = cm1.act();
                listener.onActionUpdate(cm1.getName() + " strikes for " + damage + " damage!");
                
                String threatDefMsg = threat.defend(damage);
                listener.onActionUpdate(threatDefMsg);
                sendState(cm1, cm2, threat, listener);
                
                if (threat.isDefeated()) break;
                
                String threatAtkMsg = threat.attack(cm1);
                listener.onActionUpdate(threatAtkMsg);
                sendState(cm1, cm2, threat, listener);
                
                if (cm1.getCurrentEnergy() <= 0) {
                    listener.onActionUpdate(cm1.getName() + " has fallen!");
                }
            }

            if (threat.isDefeated()) break;

            // Crew Member 2 Turn
            if (cm2.getCurrentEnergy() > 0) {
                int damage = cm2.act();
                listener.onActionUpdate(cm2.getName() + " strikes for " + damage + " damage!");
                
                String threatDefMsg = threat.defend(damage);
                listener.onActionUpdate(threatDefMsg);
                sendState(cm1, cm2, threat, listener);
                
                if (threat.isDefeated()) break;

                //Threat attacks more!
                String threatAtkMsg = threat.attack(cm2);
                listener.onActionUpdate(threatAtkMsg);
                sendState(cm1, cm2, threat, listener);
                
                if (cm2.getCurrentEnergy() <= 0) {
                    listener.onActionUpdate(cm2.getName() + " has fallen!");
                }
            }
        }

        finalizeMission(cm1, cm2, threat, listener);
    }
    
    private void sendState(CrewMember cm1, CrewMember cm2, Threat threat, MissionListener listener) {
        // Ensure HP doesn't go below 0 for display
        int c1h = Math.max(0, cm1.getCurrentEnergy());
        int c2h = Math.max(0, cm2.getCurrentEnergy());
        int th = Math.max(0, threat.getEnergy());
        
        listener.onStateUpdate(
            threat.getName(),
            c1h, cm1.getMaxEnergy(),
            c2h, cm2.getMaxEnergy(),
            th, threat.getMaxEnergy()
        );
    }

    private void finalizeMission(CrewMember cm1, CrewMember cm2, Threat threat, MissionListener listener) {
        Storage storage = Storage.getInstance();
        OvenQuarters oven = OvenQuarters.getInstance();
        
        boolean success = threat.isDefeated();
        String summary;

        if (success) {
            summary = "MISSION SUCCESS! " + threat.getName() + " was defeated.";
            missionHistory.add("Success: " + threat.getName() + " defeated by " + cm1.getName() + " and " + cm2.getName());

            //Add exp for crew since they did it!!:3
            if (cm1.getCurrentEnergy() > 0) cm1.setExperience(cm1.getExperience() + 20);
            if (cm2.getCurrentEnergy() > 0) cm2.setExperience(cm2.getExperience() + 20);
        } else {
            summary = "MISSION FAILED! The crew was defeated by " + threat.getName();
            missionHistory.add("Failure: Crew defeated by " + threat.getName());
        }

        //Defeated members are deleted poof gone from EVERYTHING
        if (cm1.getCurrentEnergy() <= 0) {
            storage.removeCrewMember(cm1);
            oven.removeCrewMember(cm1.getId());
        }
        if (cm2.getCurrentEnergy() <= 0) {
            storage.removeCrewMember(cm2);
            oven.removeCrewMember(cm2.getId());
        }

        listener.onMissionEnd(success, summary);
    }

    public List<String> getMissionHistory() {
        return missionHistory;
    }
}
