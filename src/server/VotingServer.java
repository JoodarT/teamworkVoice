package server;

import com.sun.net.httpserver.HttpExchange;
import models.Candidate;
import service.VotingService;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VotingServer extends BasicServer {

    private final VotingService votingService = VotingService.getInstance();

    public VotingServer(String host, int port) throws IOException {
        super(host, port);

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
        String candidateId = util.Utils.parseQuery(query).get("id");

        if (candidateId == null) {
            redirect303(exchange, "/candidates");
            return;
        }

        boolean success = votingService.incrementVote(candidateId);

        if (!success) {
            try {
                var data = "404 Not found".getBytes();
                sendByteData(exchange, ResponseCodes.NOT_FOUND, ContentType.TEXT_PLAIN, data);
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        Cookie<String> votedCookie = Cookie.make("voted_for", candidateId);
        votedCookie.setMaxAge(60 * 60 * 24);
        setCookie(exchange, votedCookie);

        redirect303(exchange, "/thank-you");
    }

    private void handleThankYou(HttpExchange exchange) {
        String rawCookies = getCookies(exchange);
        Map<String, String> parsedCookies = Cookie.parse(rawCookies);
        String votedId = parsedCookies.get("voted_for");

        Candidate votedCandidate = votingService.getCandidateById(votedId);

        Map<String, Object> data = new HashMap<>();
        data.put("candidate", votedCandidate);

        renderTemplate(exchange, "templates/thankyou.ftlh", data);
    }

    private void handleStats(HttpExchange exchange) {
        List<Candidate> sortedCandidates = votingService.getSortedCandidates();
        int totalVotes = votingService.getTotalVotes();

        Map<String, Object> data = new HashMap<>();
        data.put("candidates", sortedCandidates);
        data.put("totalVotes", totalVotes);

        renderTemplate(exchange, "templates/votes.ftlh", data);
    }
}