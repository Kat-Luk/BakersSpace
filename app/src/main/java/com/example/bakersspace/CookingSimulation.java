package com.example.bakersspace;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * CookingSimulation is where crew members go to train and get stronger.
 */
public class CookingSimulation {

    public static final int TRAINING_ROUNDS = 5;
    private static final int ENERGY_COST_PER_ROUND = 5;
    private static final int XP_PER_ROUND = 10;

    private CrewMember trainee;
    private List<String> trainingLog = new ArrayList<>();
    private boolean isComplete = false;
    private boolean isRunning = false;
    private int currentRound = 0;

    // Fun quotes shown during training
    private String[] encouragingQuotes = {
            "What's cookin, good-lookin?",
            "This girl is on fireeee!",
            "You got like hella power pmpmpmpmmm",
            "What doesn't kill you makes you stronger!"
    };

    public interface SimulationListener {
        void onActionUpdate(String message);
        void onProgressUpdate(int round, int totalRounds, int currentEnergy, int maxEnergy, int xp);
        void onSimulationEnd(String summary);
    }

    private SimulationListener listener;

    public CookingSimulation(CrewMember trainee) {
        this.trainee = trainee;
    }

    public void setListener(SimulationListener listener) {
        this.listener = listener;
        // When a new listener attaches, give it the current state immediately
        if (listener != null) {
            listener.onProgressUpdate(currentRound, TRAINING_ROUNDS, trainee.getCurrentEnergy(), trainee.getMaxEnergy(), trainee.getExperience());
            for (String logEntry : trainingLog) {
                listener.onActionUpdate(logEntry);
            }
            if (isComplete) {
                listener.onSimulationEnd("Training complete! " + trainee.getName() + " is ready to return.");
            }
        }
    }

    public void runSession() {
        if (isComplete || isRunning) return;
        isRunning = true;

        new Thread(() -> {
            Random random = new Random();
            
            String startMsg = "--- Training started for " + trainee.getName() + " ---";
            logAndNotify(startMsg);
            notifyProgress();

            for (int round = 1; round <= TRAINING_ROUNDS; round++) {
                currentRound = round;
                try { Thread.sleep(2000); } catch (InterruptedException e) { break; }

                if (trainee.getCurrentEnergy() < ENERGY_COST_PER_ROUND) {
                    String tiredMsg = trainee.getName() + " ran out of energy! Ending session early.";
                    logAndNotify(tiredMsg);
                    break;
                }

                int trainingOutput = trainee.act();
                String actMsg = "Round " + round + ": " + trainee.getName() + " dealt " + trainingOutput + " training damage.";
                logAndNotify(actMsg);

                int newEnergy = Math.max(0, trainee.getCurrentEnergy() - ENERGY_COST_PER_ROUND);
                trainee.setCurrentEnergy(newEnergy);
                trainee.setExperience(trainee.getExperience() + XP_PER_ROUND);

                String quote = encouragingQuotes[random.nextInt(encouragingQuotes.length)];
                logAndNotify(quote);
                notifyProgress();
            }

            int skillGain = random.nextInt(3) + 1;
            trainee.setSkill(Math.min(99, trainee.getSkill() + skillGain));
            isComplete = true;
            isRunning = false;

            String endMsg = "Training complete! " + trainee.getName() + " gained " + skillGain + " skill points.";
            logAndNotify(endMsg);
            if (listener != null) listener.onSimulationEnd(endMsg);
        }).start();
    }

    private void logAndNotify(String msg) {
        trainingLog.add(msg);
        if (listener != null) listener.onActionUpdate(msg);
    }

    private void notifyProgress() {
        if (listener != null) {
            listener.onProgressUpdate(currentRound, TRAINING_ROUNDS, trainee.getCurrentEnergy(), trainee.getMaxEnergy(), trainee.getExperience());
        }
    }

    public void finishAndReturn(OvenQuarters ovenQuarters) {
        if (!isComplete) return;
        ovenQuarters.receiveFromSimulation(trainee);
    }

    public CrewMember getTrainee() { return trainee; }
    public boolean isComplete() { return isComplete; }
    public boolean isRunning() { return isRunning; }
    public List<String> getTrainingLog() { return new ArrayList<>(trainingLog); }
}
