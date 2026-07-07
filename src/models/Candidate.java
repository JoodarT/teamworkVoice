package models;

public class Candidate {

    private final int id;
    private final String name;
    private final String photo;
    private int votesCount;
    private double votesPercent;

    public Candidate(int id, String name, String photo) {
        this.id = id;
        this.name = name;
        this.photo = photo;
    }

    public double getVotesPercent() {
        return votesPercent;
    }

    public void setVotesPercent(double votesPercent) {
        this.votesPercent = votesPercent;
    }

    public int getId() {
        return id;
    }

    public String getPhoto() {
        return photo;
    }

    public String getName() {
        return name;
    }

    public int getVotesCount() {
        return votesCount;
    }

    public void setVotesCount(int votesCount) {
        this.votesCount = votesCount;
    }
}
