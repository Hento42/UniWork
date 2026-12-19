package org.uob.a1;

public class Score {
    double score;
    int startingScore;
    int roomsVisited;
    int puzzlesSolved;
    private final int PUZZLE_VALUE = 10;

    public Score(int startingScore) {
        this.startingScore = startingScore;
        this.roomsVisited = 0;
        this.puzzlesSolved = 0;
    }

    public void visitRoom() {
        this.roomsVisited ++;
    }

    public void solvePuzzle() {
        this.puzzlesSolved ++;
    }

    public double getScore() {
        this.score = this.startingScore - this.roomsVisited + (this.puzzlesSolved * this.PUZZLE_VALUE);
        return this.score;
    }
        
}