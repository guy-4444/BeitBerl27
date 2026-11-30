package lesson5;

public class MatrixMain {

    public void start() {
        int[][] map = new int[10][10];

        for (int i = 0; i < map.length; i++) {
            for (int j = 0; j < map[0].length; j++) {
                map[i][j] = (i+1) * (j+1);
            }
        }

        printMatrix(map);

        int[][] newMap = new int[][] {
                {1, 2, 3, 8},
                {4, 5, 6, 8},
                {6, 7, 8, 8},
        };

        Car[][] cars = new Car[2][2];
        Car[][] cars2 = new Car[][] {
                {new Car(), new Car()},
                {new Car(), new Car()},
        };

        for (Car[] car : cars) {

        }

    }

    public void printMatrix(int[][] mat) {
        for (int i = 0; i < mat.length; i++) {
            for (int j = 0; j < mat[0].length; j++) {
                System.out.printf("%4d", mat[i][j]);
            }
            System.out.println();
        }
    }

    private class Car {

    }
}
