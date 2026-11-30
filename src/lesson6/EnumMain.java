package lesson6;
import lesson6.Movie.*;
import lesson6.Movie.GENRE.*;

import static lesson6.Movie.GENRE;

public class EnumMain {

    public void start() {
        Movie[] movies = new Movie[]{
                new Movie("Avengers", 100, GENRE.ACTION),
                new Movie("Dictator", 200, GENRE.ACTION),
                new Movie("Zohan", 200, GENRE.COMEDY),
                new Movie("Batman", 120, GENRE.DRAMA),
                new Movie("The Shawshank Redemption", 142, GENRE.DRAMA),
                new Movie("Fight Club", 200, GENRE.ACTION),
                new Movie("Superman", 120, GENRE.SCI_FI),
        };

        for (Movie movie : movies) {
            if (movie.getGenre() == GENRE.DRAMA) {
                continue;
            }

            System.out.println(movie);
        }
    }
}
