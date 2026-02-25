package model;

import graph.MazeGraph;

import java.awt.*;
public class Inky extends Ghost {
    public Inky(GameModel gameModel) {
        super(gameModel, Color.CYAN, 6000);
    }

    @Override
    protected MazeGraph.MazeVertex target() {
        MazeGraph.MazeVertex blinky = model.blinky().nearestVertex();
        MazeGraph.MazeVertex pacMan = model.pacMann().nearestVertex();
        MazeGraph.IPair blinkyLoc = blinky.loc();
        MazeGraph.IPair pacManLoc = pacMan.loc();
        if (state() == GhostState.CHASE) {
            int x = (pacManLoc.i() * 2) - blinkyLoc.i();
            int y = (pacManLoc.j() * 2) - blinkyLoc.j();
            return model.graph().closestTo(x, y);
        }
        if (state() == GhostState.FLEE) {
            return model.graph().closestTo(2, model.height() - 3);
        }
        return null;
    }

}