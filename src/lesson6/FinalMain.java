package lesson6;

import static lesson6.Movie.GENRE;

public class FinalMain {

    public static final int MAX_CAPACITY = 1000;

    public void start() {
        // this.MAX_CAPACITY++; // WRONG


        final int id = 1111;
        // id = 2222;  // WORNG


        final Movie m;
        m = new Movie("", 1, GENRE.ACTION);
        // m = new Movie("", 1, GENRE.ACTION); // WRONG

        final int max;
        max = 100;
        // max = 100; // WRONG




        final Movie m1 = new Movie("Avengers", 100, GENRE.ACTION);
        Movie m2 = new Movie("Dictator", 200, GENRE.ACTION);

        m2 = m1;
        // m1 = m2; // WRONG

        m1.setTitle("");
        m2.setTitle("");

        m1.code = 1;
        m2.code = 1;


        final int[] numbers = {10, 20, 30};
        numbers[1] = 50;
        System.out.print(numbers[1]);
    }




    class User {

        private final int id;
        private String name;

        public User() {
            this.id = 1;
        }

        public User(String name) {
            this.id = 1;
            this.name = name;
        }
    }
}
