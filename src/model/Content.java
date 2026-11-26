package model;

public class Content {

    private int id;
    private String title;
    private String category;
    private String genre;
    private Integer releaseYear;
    private Integer totalEpisodes;
    private Integer durationSeconds;
    private String status;
    private Double rating;
    private String notes;

    // Constructor
    public Content() {
    }

    public Content(String title, String category, String genre,
                   Integer releaseYear, Integer totalEpisodes,
                   Integer durationSeconds, String status,
                   Double rating, String notes) {

        this.title = title;
        this.category = category;
        this.genre = genre;
        this.releaseYear = releaseYear;
        this.totalEpisodes = totalEpisodes;
        this.durationSeconds = durationSeconds;
        this.status = status;
        this.rating = rating;
        this.notes = notes;
    }

    // Getter and Setter
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(Integer releaseYear) {
        this.releaseYear = releaseYear;
    }

    public Integer getTotalEpisodes() {
        return totalEpisodes;
    }

    public void setTotalEpisodes(Integer totalEpisodes) {
        this.totalEpisodes = totalEpisodes;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
