package server;

import com.sun.net.httpserver.HttpExchange;
import models.Candidate;
import service.VotingService;
import util.Utils;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VotingServer extends BasicServer {

    private final VotingService votingService = VotingService.getInstance();

    public VotingServer(String host, int port) throws IOException {
        super(host, port);
        registerGet("/", this::handleCandidates);
        registerGet("/candidates", this::handleCandidates);
        registerGet("/vote", this::handleVote);
        registerGet("/thank-you", this::handleThankYou);
        registerGet("/stats", this::handleStats);
    }

    private void handleCandidates(HttpExchange exchange) {
        List<Candidate> candidates = votingService.getAllCandidates();

        Map<String, Object> data = new HashMap<>();
        data.put("candidates", candidates);

        renderTemplate(exchange, "templates/candidates.ftlh", data);
    }

    private void handleVote(HttpExchange exchange) {
        String query = exchange.getRequestURI().getQuery();
        String candidateId = Utils.parseQuery(query).get("id");

        if (candidateId == null) {
            redirect303(exchange, "/candidates");
            return;
        }

        boolean success = votingService.incrementVote(candidateId);

        if (!success) {
                String errorMessage = "Кандидат не найден!";
                Map<String, Object> data = new HashMap<>();
                data.put("errorMessage", errorMessage);
                renderTemplate(exchange, "templates/error.ftlh", data);
            return;
        }

        Cookie<String> votedCookie = Cookie.make("voted_for", candidateId);
        votedCookie.setMaxAge(60 * 60 * 24);
        setCookie(exchange, votedCookie);

        redirect303(exchange, "/thank-you");
    }

    private void handleThankYou(HttpExchange exchange) {
        String votedId = getVoteId(exchange);

        Candidate votedCandidate = votingService.getCandidateById(votedId);

        if(votedCandidate == null){
            String errorMessage = "Кандидат не найден!";
            Map<String, Object> data = new HashMap<>();
            data.put("errorMessage", errorMessage);
            renderTemplate(exchange, "templates/error.ftlh", data);
            return;
        }
        votedCandidate.setVotesPercent(getPercentageOfVotesOneCandidate(votedCandidate));

        Map<String, Object> data = new HashMap<>();
        data.put("candidate", votedCandidate);
        data.put("votedCandidateId", votedId);

        renderTemplate(exchange, "templates/thankyou.ftlh", data);
    }

    private void handleStats(HttpExchange exchange) {
        List<Candidate> sortedCandidates = votingService.getSortedCandidates();
        String votedId = getVoteId(exchange);

        Map<String, Object> data = new HashMap<>();
        setVotePercentForAllCandidates();
        data.put("candidates", sortedCandidates);
        data.put("votedCandidateId", votedId);

        renderTemplate(exchange, "templates/votes.ftlh", data);
    }

    private double getPercentageOfVotesOneCandidate(Candidate candidate) {
        int candidateVotes = candidate.getVotesCount();
        int totalVotes = votingService.getTotalVotes();
        double percentage = 0;

        if (totalVotes > 0) {
            return ((double) candidateVotes / totalVotes) * 100;
        }
        return percentage;
    }

    private void setVotePercentForAllCandidates() {
        double totalVotes = votingService.getTotalVotes();
        List<Candidate> candidates = votingService.getAllCandidates();

        for (Candidate c : candidates){
            c.setVotesPercent((c.getVotesCount() / totalVotes) * 100);
        }
    }

    private String getVoteId(HttpExchange exchange) {
        String rawCookies = getCookies(exchange);
        Map<String, String> parsedCookies = Cookie.parse(rawCookies);
        return parsedCookies.get("voted_for");
    }


}