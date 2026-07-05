package models;

public class Candidate {

    private final String name;
    private final String photo;
    private int votesCount;

    public Candidate(String name, String photo) {
        this.name = name;
        this.photo = photo;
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
