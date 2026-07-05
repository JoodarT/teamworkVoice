package service;

import models.Candidate;
import util.JsonHandler;

import java.util.List;
import java.util.stream.Collectors;

public class VotingService {

    private static VotingService instance;
    private final String FILE_PATH = "data/json/candidates.json";

    private VotingService() {}

    public static synchronized VotingService getInstance() {
        if (instance == null) {
            instance = new VotingService();
        }
        return instance;
    }

    public List<Candidate> getAllCandidates() {
        return JsonHandler.loadEntries(FILE_PATH, Candidate[].class);
    }

    public Candidate getCandidateById(String id) {
        return getAllCandidates().stream()
                .filter(c -> String.valueOf(c.getId()).equals(id))
                .findFirst()
                .orElse(null);
    }

    public boolean incrementVote(String id) {
        List<Candidate> candidates = getAllCandidates();
        boolean found = false;

        for (Candidate c : candidates) {
            if (String.valueOf(c.getId()).equals(id)) {
                c.setVotesCount(c.getVotesCount() + 1);
                found = true;
                break;
            }
        }

        if (found) {
            JsonHandler.saveEntries(candidates, FILE_PATH);
        }
        return found;
    }

    public int getTotalVotes() {
        return getAllCandidates().stream()
                .mapToInt(Candidate::getVotesCount)
                .sum();
    }

    public List<Candidate> getSortedCandidates() {
        return getAllCandidates().stream()
                .sorted((c1, c2) -> Integer.compare(c2.getVotesCount(), c1.getVotesCount()))
                .collect(Collectors.toList());
    }
}