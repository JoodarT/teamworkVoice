package models;

public class Candidate {

    private final int id;

    private final String name;
    private final String photo;
    private int votesCount;

    public Candidate(int id, String name, String photo) {
        this.id = id;
        this.name = name;
        this.photo = photo;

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
