package lesson6;

public class Movie {

    public enum GENRE {
        ACTION,
        DRAMA,
        COMEDY,
        SCI_FI,
    }

    private String title;
    private int duration;
    private GENRE genre;

    public Movie(String title, int duration, GENRE genre) {
        this.title = title;
        this.duration = duration;
        this.genre = genre;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public GENRE getGenre() {
        return genre;
    }

    public void setGenre(GENRE genre) {
        this.genre = genre;
    }

    @Override
    public String toString() {
        return String.format("%-25s | %3d min | %-15s",
                title, duration, genre);
    }
}
