package lesson13;

public class HangManLogic {

    private final char PLACE_HOLDER = '⬜';
    private String word = "";
    private String answer = "";

    public HangManLogic(String word) {
        this.word = word.toUpperCase();
        this.answer = String.valueOf(PLACE_HOLDER).repeat(this.word.length());
    }

    public String checkInput(String input) throws GameException {
        System.out.println("Input = [" + input + "]");


        if (input == null) {
            throw new GameException("Input is null");
        }
        if (input.isEmpty()) {
            throw new GameException("Input is empty");
        }
        if (input.isBlank()) {
            throw new GameException("Input is blank");
        }
        if (input.length() < 2) {
            throw new GameException("Input is not long enough");
        }
        if (input.length() > 2) {
            throw new GameException("Input is too long");
        }


        int position = input.charAt(0);
        char character = input.charAt(1);


        if (position < '0'  ||  position > '9') {
            throw new GameException("Position is not a number: " + position);
        }

        if (position == '0') {
            throw new GameException("Can't handle position 0 (Zero)");
        }

        position -= '0';

        if (character >= 'a'  &&  character <= 'z') {
            throw new GameException("Can't handle lowercase letters");
        }

        if (character < 'A'  ||  character > 'Z') {
            throw new GameException("Letter is not a valid english character");
        }

        // migrate position to computer world (starting from 0, not 1.)
        position--;
        if (answer.charAt(position) != PLACE_HOLDER) {
            throw new GameException("Already answered position");
        }

        if (word.charAt(position) == character) {
            answer = answer.substring(0, position)
                    + character
                    + answer.substring(position + 1);
        }

        return answer;
    }

    public boolean isGameOver() {
        return word.equals(answer);
    }

    public void printGameState() {
        System.out.println("[" + word + "]  [" + answer + "] . enter position and char");
    }
}
