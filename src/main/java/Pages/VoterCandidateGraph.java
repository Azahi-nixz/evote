package Pages;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

public class VoterCandidateGraph {

    // Adjacency list: age group label -> LinkedList of candidate names voted by that group
    // BE
    private Map<String, LinkedList<String>> adjacencyList;

    VoterCandidateGraph() {
        adjacencyList = new HashMap<>();
        // Initialize the four age group nodes
        adjacencyList.put("18 - 30", new LinkedList<>());
        adjacencyList.put("31 - 45", new LinkedList<>());
        adjacencyList.put("46 - 60", new LinkedList<>());
        adjacencyList.put("61+",     new LinkedList<>());
    }

    public void addEdge(int age, String candidateName) {
        String group = getAgeGroup(age);
        adjacencyList.get(group).add(candidateName); //BE
    }

    public int getVoteCount(String ageGroup) {
        return adjacencyList.get(ageGroup).size();
    }

    public Map<String, LinkedList<String>> getAdjacencyList() {
        return adjacencyList;
    }

    public void clear() {
        for (String key : adjacencyList.keySet()) {
            adjacencyList.get(key).clear();
        }
    }

    private String getAgeGroup(int age) {
        if (age >= 18 && age <= 30) {
            return "18 - 30";
        } else if (age >= 31 && age <= 45) {
            return "31 - 45";
        } else if (age >= 46 && age <= 60) {
            return "46 - 60";
        } else {
            return "61+";
        }
    }

    @Override
    public String toString() {
        return adjacencyList.toString();
    }
}
