package com.example.bakersspace;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Storage {
    private String name;
    private List<CrewMember> members = new ArrayList<>();
    private List<Threat> threats = new ArrayList<>();
    private static Storage instance;

    private Storage(){
        this.name = "Bakers Space Storage";
        this.members = new ArrayList<>();
    }

    public static Storage getInstance() {
        if (instance == null) {
            instance = new Storage();
        }
        return instance;
    }

    public void bakeCrewMembers(CrewMember cm){
        this.members.add(cm);
    }

    public void removeCrewMember(CrewMember cm) {
        this.members.remove(cm);
    }

    public void addThreat(Threat t){
        threats.add(t);
    }

    /**
     * finds member and handles nonexisting id cases
     * @return CrewMember cm
     */
    public CrewMember getCrewMember(String id){
        return members.stream()
                .filter(cm -> cm.getId().equals(id))
                .findAny()
                .orElse(null);
    }

    /**
     * @return List of crew members
     */
    public List<CrewMember> listCrewMembers(){
        return this.members;
    }

    /**
     * @return list of defeated threats
     */
    public List<Threat> listThreatsDefeated(){
        return threats.stream()
                .filter(t -> t.isDefeated())
                .collect(Collectors.toList());
    }

}
