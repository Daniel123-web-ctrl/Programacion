import java.io.Serializable;
import java.util.Date;

public class Movie implements Serializable {
    private static final long serialVersionUID = 1L;

    private String title;
    private String genre;
    private double budget;
    private Date launchDate;

    public Movie(String title, String genre, double budget, Date launchDate) {
        this.title = title;
        this.genre = genre;
        this.budget = budget;
        this.launchDate = launchDate;
    }

    @Override
    public String toString() {
        return "Movie{title='" + title + "', genre='" + genre +
               "', budget=" + budget + ", launchDate=" + launchDate + "}";
    }
}