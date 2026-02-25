package model;

import graph.MazeGraph;

import java.awt.*;

public class Pinky extends Ghost{
    public Pinky(GameModel gameModel){
        super(gameModel, Color.PINK, 4000);
    }
    @Override
    protected MazeGraph.MazeVertex target() {
        if (state() == GhostState.CHASE) {
            MazeGraph.MazeEdge edge = model.pacMann().location.edge();
            MazeGraph.MazeVertex vertex = model.pacMann().nearestVertex();
            MazeGraph.IPair loc = vertex.loc();
            if (edge.direction() == MazeGraph.Direction.UP) {
                return model.graph().closestTo(loc.i(), loc.j() - 3);
            } else if (edge.direction() == MazeGraph.Direction.DOWN) {
                return model.graph().closestTo(loc.i(), loc.j() + 3);
            } else if (edge.direction() == MazeGraph.Direction.LEFT) {
                return model.graph().closestTo(loc.i()-3, loc.j());
            } else if (edge.direction() == MazeGraph.Direction.RIGHT) {
                return model.graph().closestTo(loc.i() +3, loc.j());
            }
        }
        if (state() == GhostState.FLEE) {
            return model.graph().closestTo(model.width() - 3, 2);
        }
        return null;
    }
}
