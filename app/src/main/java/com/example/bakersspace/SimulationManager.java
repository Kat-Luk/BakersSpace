package com.example.bakersspace;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Singleton to manage active simulations and missions so they persist across activity recreation.
 */
public class SimulationManager {
    private static SimulationManager instance;
    private Map<String, CookingSimulation> activeSimulations = new HashMap<>();
    
    // Mission 
    private CrewMember missionCm1, missionCm2;
    private Threat missionThreat;
    private List<MissionEvent> missionEventLog = new ArrayList<>();
    private boolean missionComplete = false;
    private boolean missionRunning = false;
    private MissionControl.MissionListener missionListener;

    public static class MissionEvent {
        public String message;
        public String threatName;
        public int cm1Hp, cm1Max, cm2Hp, cm2Max, tHp, tMax;
        public boolean isEnd = false;
        public String summary;

        public MissionEvent(String message, String threatName, int c1h, int c1m, int c2h, int c2m, int th, int tm) {
            this.message = message;
            this.threatName = threatName;
            this.cm1Hp = c1h; this.cm1Max = c1m;
            this.cm2Hp = c2h; this.cm2Max = c2m;
            this.tHp = th; this.tMax = tm;
        }
    }

    private SimulationManager() {}

    public static SimulationManager getInstance() {
        if (instance == null) {
            instance = new SimulationManager();
        }
        return instance;
    }

    public void startSimulation(CrewMember member) {
        if (!activeSimulations.containsKey(member.getId())) {
            CookingSimulation sim = new CookingSimulation(member);
            activeSimulations.put(member.getId(), sim);
            sim.runSession();
        }
    }

    public CookingSimulation getSimulation(String memberId) {
        return activeSimulations.get(memberId);
    }

    public void removeSimulation(String memberId) {
        activeSimulations.remove(memberId);
    }
    
    public Map<String, CookingSimulation> getActiveSimulations() {
        return activeSimulations;
    }

    public void startMission(CrewMember cm1, CrewMember cm2) {
        if (missionRunning || (missionCm1 != null && !missionComplete)) return;
        
        OvenQuarters.getInstance().removeCrewMember(cm1.getId());
        OvenQuarters.getInstance().removeCrewMember(cm2.getId());

        this.missionCm1 = cm1;
        this.missionCm2 = cm2;
        this.missionThreat = new Threat();
        this.missionEventLog.clear();
        this.missionComplete = false;
        this.missionRunning = true;

        new Thread(() -> {
            int round = 1;
            logMissionAction("--- Mission Started! ---");
            logMissionAction("Crew: " + missionCm1.getName() + " & " + missionCm2.getName());
            logMissionAction("Threat spotted: " + missionThreat.getName() + "!");
            sendMissionState();

            while (!missionThreat.isDefeated() && (missionCm1.getCurrentEnergy() > 0 || missionCm2.getCurrentEnergy() > 0)) {
                pauseMission();
                logMissionAction("ROUND " + round++);

                // Crew Member 1 Turn
                if (missionCm1.getCurrentEnergy() > 0) {
                    pauseMission();
                    int damage = missionCm1.act();

                    logMissionAction(missionCm1.getName() + ": \"" + missionCm1.getVoiceLine() + "\"");
                    
                    pauseMission();
                    logMissionAction(missionCm1.getName() + " strikes for " + damage + " damage!");
                    
                    pauseMission();
                    logMissionAction(missionThreat.defend(damage));
                    sendMissionState();
                    if (missionThreat.isDefeated()) break;
                    
                    pauseMission();
                    logMissionAction(missionThreat.attack(missionCm1));
                    sendMissionState();
                    if (missionCm1.getCurrentEnergy() <= 0) {
                        pauseMission();
                        logMissionAction(missionCm1.getName() + " has fallen!");
                    }
                }

                if (missionThreat.isDefeated()) break;

                // Crew Member 2 Turn
                if (missionCm2.getCurrentEnergy() > 0) {
                    pauseMission();
                    int damage = missionCm2.act();

                    logMissionAction(missionCm2.getName() + ": \"" + missionCm2.getVoiceLine() + "\"");
                    
                    pauseMission();
                    logMissionAction(missionCm2.getName() + " strikes for " + damage + " damage!");
                    
                    pauseMission();
                    logMissionAction(missionThreat.defend(damage));
                    sendMissionState();
                    if (missionThreat.isDefeated()) break;

                    pauseMission();
                    logMissionAction(missionThreat.attack(missionCm2));
                    sendMissionState();
                    if (missionCm2.getCurrentEnergy() <= 0) {
                        pauseMission();
                        logMissionAction(missionCm2.getName() + " has fallen!");
                    }
                }
            }

            pauseMission();
            finalizeMission();
        }).start();
    }

    public void setMissionListener(MissionControl.MissionListener listener) {
        this.missionListener = listener;
        if (listener != null && missionCm1 != null) {
            for (MissionEvent ev : new ArrayList<>(missionEventLog)) {
                if (ev.isEnd) {
                    listener.onMissionEnd(missionThreat.isDefeated(), ev.summary);
                } else {
                    if (ev.message != null) listener.onActionUpdate(ev.message);
                    listener.onStateUpdate(ev.threatName, ev.cm1Hp, ev.cm1Max, ev.cm2Hp, ev.cm2Max, ev.tHp, ev.tMax);
                }
            }
        }
    }

    private void pauseMission() {
        try { Thread.sleep(1500); } catch (InterruptedException e) {}
    }

    private void logMissionAction(String message) {
        MissionEvent ev = createMissionEvent(message);
        missionEventLog.add(ev);
        if (missionListener != null) missionListener.onActionUpdate(message);
    }

    private void sendMissionState() {
        MissionEvent ev = createMissionEvent(null);
        missionEventLog.add(ev);
        if (missionListener != null) {
            missionListener.onStateUpdate(missionThreat.getName(), ev.cm1Hp, ev.cm1Max, ev.cm2Hp, ev.cm2Max, ev.tHp, ev.tMax);
        }
    }

    private MissionEvent createMissionEvent(String message) {

        String threatName = "Unknown";
        int c1Hp = 0, c1Max = 0, c2Hp = 0, c2Max = 0, tHp = 0, tMax = 0;


        if (missionThreat != null) {
            threatName = missionThreat.getName();
            tHp = Math.max(0, missionThreat.getEnergy());
            tMax = missionThreat.getMaxEnergy();
        }

        if (missionCm1 != null) {
            c1Hp = Math.max(0, missionCm1.getCurrentEnergy());
            c1Max = missionCm1.getMaxEnergy();
        }

        if (missionCm2 != null) {
            c2Hp = Math.max(0, missionCm2.getCurrentEnergy());
            c2Max = missionCm2.getMaxEnergy();
        }

        return new MissionEvent(message, threatName, c1Hp, c1Max, c2Hp, c2Max, tHp, tMax);
    }

    private void finalizeMission() {
        boolean success = missionThreat.isDefeated();
        String summary = success ? 
            "MISSION SUCCESS! " + missionThreat.getName() + " was defeated." : 
            "MISSION FAILED! The crew was defeated by " + missionThreat.getName();

        MissionControl.getInstance().addHistory(success ? 
            "Success: " + missionThreat.getName() + " defeated by " + missionCm1.getName() + " and " + missionCm2.getName() :
            "Failure: Crew defeated by " + missionThreat.getName());

        if (success) {
            if (missionCm1.getCurrentEnergy() > 0) {
                missionCm1.setExperience(missionCm1.getExperience() + 20);
                OvenQuarters.getInstance().receiveFromSimulation(missionCm1);
            }
            if (missionCm2.getCurrentEnergy() > 0) {
                missionCm2.setExperience(missionCm2.getExperience() + 20);
                OvenQuarters.getInstance().receiveFromSimulation(missionCm2);
            }
        }

        if (missionCm1.getCurrentEnergy() <= 0) {
            Storage.getInstance().removeCrewMember(missionCm1);
        }
        if (missionCm2.getCurrentEnergy() <= 0) {
            Storage.getInstance().removeCrewMember(missionCm2);
        }

        MissionEvent endEv = createMissionEvent(summary);
        endEv.isEnd = true;
        endEv.summary = summary;
        missionEventLog.add(endEv);
        
        missionComplete = true;
        missionRunning = false;
        if (missionListener != null) missionListener.onMissionEnd(success, summary);
    }

    public boolean isMissionActive() { return missionCm1 != null; }
    public boolean isMissionComplete() { return missionComplete; }
    public void clearMission() {
        missionCm1 = null; missionCm2 = null; missionThreat = null;
        missionEventLog.clear(); missionComplete = false; missionRunning = false;
    }
    public CrewMember getMissionCm1() { return missionCm1; }
    public CrewMember getMissionCm2() { return missionCm2; }
}
