package model;

import graph.MazeGraph;

import java.awt.*;
import java.util.Random;

public class Clyde extends Ghost {
    private final Random random;
    public Clyde(GameModel gameModel, Random random) {
        super(gameModel, Color.ORANGE, 8000);
        this.random = random;
    }

    @Override
    protected MazeGraph.MazeVertex target() {
        MazeGraph.MazeVertex clyde = model.clyde().nearestVertex();
        MazeGraph.MazeVertex pacMan = model.pacMann().nearestVertex();

        MazeGraph.IPair clydeLoc = clyde.loc();
        MazeGraph.IPair pacManLoc = pacMan.loc();
        if (state() == GhostState.CHASE) {
            int x = (clydeLoc.i() - pacManLoc.i());
            int y = (clydeLoc.j() - pacManLoc.j());
            double euclideanDistance = Math.sqrt(x * x + y * y);
            if(euclideanDistance >= 10.0){
                return model.pacMann().nearestVertex();
            } else if (euclideanDistance < 10.0) {
                int randomI = random.nextInt(model.width());
                int randomJ = random.nextInt(model.height());
                return model.graph().closestTo(randomI, randomJ);
            }
        }
        if (state() == GhostState.FLEE) {
            return model.graph().closestTo(model.width() - 3 , model.height() - 3);
        }
        return null;
    }
}