package model;

import graph.MazeGraph;

public class PacMannManual extends PacMann {

    /**
     * Construct a new PacMannManual associated with the given GameModel
     */
    public PacMannManual(GameModel gameModel){
        super(gameModel);
    }

    @Override
    public MazeGraph.MazeEdge nextEdge() {
        if(nearestVertex().edgeInDirection(model.playerCommand()) != null){
             return nearestVertex().edgeInDirection(model.playerCommand());
         }
        if(nearestVertex().edgeInDirection(currentEdge().direction()) != null){
            return nearestVertex().edgeInDirection(currentEdge().direction());
        }
        return null;
    }
}



