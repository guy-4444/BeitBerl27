package lesson13;

import java.util.Scanner;

public class HangManGame {

    public void start() {
        Scanner scanner = new Scanner(System.in);
        HangManLogic logic = new HangManLogic("Tiger");

        while (!logic.isGameOver()) {
            String input = scanner.nextLine();
            logic.printGameState();

            try {
                logic.checkInput(input);
            } catch (GameException ex) {
                System.out.println("Error: " + ex.getMessage());
                //ex.printStackTrace();
            }
        }

    }



}
