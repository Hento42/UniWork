package org.uob.a1;

public class Map {
    private int width;
    private int height;
    private char[][] mapArray;
    final private char EMPTY = '.';

    public Map(int width, int height) {
        this.width = width;
        this.height = height;
        this.mapArray = new char[height][width];

        for (int i = 0; i < height;  i++) {
            for (int j = 0; j < width; j++) {
                this.mapArray[i][j] = this.EMPTY;
            }
        }
    }

    public void placeRoom (Position pos, char symbol) {
        this.mapArray[pos.y][pos.x] = symbol;
    }

    public String display() {
        String displayString = "";
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                displayString += this.mapArray[i][j];
            }
            displayString+="\n";
        }
        return displayString;

    }
}