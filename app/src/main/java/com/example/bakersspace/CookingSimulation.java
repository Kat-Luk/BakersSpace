package com.example.bakersspace;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * CookingSimulation is where crew members go to train and get stronger.
 * Each session runs a number of training rounds. Every round the crew member
 * uses their unique act() method (so Baker throws bread, Chef gets angry, etc.)
 * After training, their skill goes up and they can go back to OvenQuarters.
 * How to use it:
 *   CookingSimulation session = oven.sendToSimulation(maisie.getId());
 *   session.runSession();
 *   session.finishAndReturn(oven);
 */
public class CookingSimulation {

    // How many rounds of training happen in one session
    private static final int TRAINING_ROUNDS = 5;

    // How much energy the crew member loses per round
    private static final int ENERGY_COST_PER_ROUND = 5;

    // How much XP they earn per round
    private static final int XP_PER_ROUND = 10;

    // The crew member who is currently training
    private CrewMember trainee;

    // Keeps track of everything that happened during training (for display/debugging)
    private List<String> trainingLog = new ArrayList<>();

    // Tracks whether the session has finished or not
    private boolean isComplete = false;

    // Fun quotes shown during training
    private String[] encouragingQuotes = {
            "What's cookin, good-lookin?",
            "This girl is on fireeee!",
            "You got like hella power pmpmpmpmmm",
            "What doesn't kill you makes you stronger!"
    };

    /**
     * Creates a new training session for a crew member.
     * OvenQuarters calls this automatically when you use sendToSimulation().
     */
    public CookingSimulation(CrewMember trainee) {
        this.trainee = trainee;

        // Log the starting stats so we can compare at the end
        log("=== Training started for " + trainee.getName() + " (" + trainee.getSpecialization() + ") ===");
        log("Starting stats — Skill: " + trainee.getSkill()
                + " | Energy: " + trainee.getCurrentEnergy() + "/" + trainee.getMaxEnergy()
                + " | XP: " + trainee.getExperience());
    }

    /**
     * Runs all training rounds at once from start to finish.
     * Each round calls the crew member's own act() method, so each
     * specialization trains differently (Baker cycles bread, Chef rages, etc.)
     * Call finishAndReturn() after this to send them back to OvenQuarters.
     */
    public void runSession() {
        // Don't run again if training already finished
        if (isComplete) {
            log("Training is already done for " + trainee.getName() + ".");
            return;
        }

        Random random = new Random();

        // Run each training round one by one
        for (int round = 1; round <= TRAINING_ROUNDS; round++) {
            log("\n--- Round " + round + " of " + TRAINING_ROUNDS + " ---");

            // Stop early if they run out of energy
            if (trainee.getCurrentEnergy() <= 0) {
                log(trainee.getName() + " ran out of energy! Ending session early.");
                break;
            }

            // Call the crew member's unique act() - this is polymorphism!
            // Each subclass (Baker, Chef, Taster...) does something different here
            int trainingOutput = trainee.act();
            log(trainee.getName() + " dealt " + trainingOutput + " training damage.");

            // Subtract energy cost for this round (minimum 0, never goes negative)
            int newEnergy = Math.max(0, trainee.getCurrentEnergy() - ENERGY_COST_PER_ROUND);
            trainee.setCurrentEnergy(newEnergy);
            log("Energy remaining: " + trainee.getCurrentEnergy() + "/" + trainee.getMaxEnergy());

            // Add XP for completing the round
            trainee.setExperience(trainee.getExperience() + XP_PER_ROUND);
            log("XP: +" + XP_PER_ROUND + " (Total: " + trainee.getExperience() + ")");

            // Print a random encouraging quote
            log(encouragingQuotes[random.nextInt(encouragingQuotes.length)]);
        }

        // After all rounds are done, boost their skill by a random small amount (1 to 3)
        int skillGain = random.nextInt(3) + 1; // nextInt(3) gives 0,1,2 so +1 makes it 1,2,3
        trainee.setSkill(Math.min(99, trainee.getSkill() + skillGain)); // cap at 99

        // Mark the session as finished
        isComplete = true;

        log("\n=== Training complete! ===");
        log("Final stats — Skill: " + trainee.getSkill()
                + " | Energy: " + trainee.getCurrentEnergy() + "/" + trainee.getMaxEnergy()
                + " | XP: " + trainee.getExperience());
        log(trainee.getName() + " is ready to return to Oven Quarters.");
    }

    /**
     * Sends the crew member back to OvenQuarters after training is done.
     * Make sure to call runSession() before this!
     *
     */
    public void finishAndReturn(OvenQuarters ovenQuarters) {
        // Make sure training actually finished before returning
        if (!isComplete) {
            log("Session not finished yet! Call runSession() first.");
            return;
        }

        // Hand the crew member back to OvenQuarters
        ovenQuarters.receiveFromSimulation(trainee);
    }

    /**
     * Adds a message to the training log and also prints it to the console.
     * Private because only this class needs to call it.
     *
     * @param message the text to log
     */
    private void log(String message) {
        trainingLog.add(message);
        System.out.println(message);
    }

    // --- Getters ---

    /** Returns the crew member who is training */
    public CrewMember getTrainee() {
        return trainee;
    }

    /** Returns true if the training session has finished */
    public boolean isComplete() {
        return isComplete;
    }

    /** Returns the full list of log messages from this session */
    public List<String> getTrainingLog() {
        return trainingLog;
    }
}