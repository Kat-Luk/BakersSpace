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

    public interface MissionListener {
        void onActionUpdate(String message);
        void onStateUpdate(String threatName, int cm1Hp, int cm1Max, int cm2Hp, int cm2Max, int threatHp, int threatMax);
        void onMissionEnd(boolean success, String summary);
    }

    public void addHistory(String entry) {
        missionHistory.add(entry);
    }

    public List<String> getMissionHistory() {
        return missionHistory;
    }

    public void launchMission(CrewMember cm1, CrewMember cm2, MissionListener listener) {
        SimulationManager.getInstance().startMission(cm1, cm2);
        SimulationManager.getInstance().setMissionListener(listener);
    }
}
