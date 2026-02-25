package model;

import graph.MazeGraph;

import java.awt.*;

public class Blinky extends Ghost{
    public Blinky(GameModel gameModel){
       super(gameModel, Color.RED, 2000);
    }

    @Override
    protected MazeGraph.MazeVertex target() {
        if (state() == GhostState.CHASE) {
            return model.pacMann().nearestVertex();
        }
        if (state() == GhostState.FLEE) {
            return model.graph().closestTo(2, 2);
        }
        return null;
    }
}
