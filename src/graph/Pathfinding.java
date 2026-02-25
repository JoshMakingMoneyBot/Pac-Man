package graph;

import java.nio.file.Path;
import java.util.*;

public class Pathfinding {

    /**
     * Represents a path ending at `lastEdge.end()` along with its length (distance).
     */
    record PathEnd<E extends WeightedEdge<?>>(double distance, E lastEdge) { }

    /**
     * Returns a list of `E` edges comprising the shortest non-backtracking simple path from vertex
     * `src` to vertex `dst`. A non-backtracking path never contains two consecutive edges between
     * the same two vertices (e.g., v -> w -> v). As a part of this requirement, the first edge in
     * the returned path cannot back-track `previousEdge` (when `previousEdge` is not null). If
     * there is not a non-backtracking path from `src` to `dst`, then null is returned. Requires
     * that if `previousEdge != null` then `previousEdge.head().equals(src)`.
     */
    public static <V extends Vertex<E>, E extends WeightedEdge<V>> List<E> shortestNonBacktrackingPath(
            V src, V dst, E previousEdge) {

        Map<V, PathEnd<E>> paths = pathInfo(src, previousEdge);
        return paths.containsKey(dst) ? pathTo(paths, src, dst) : null;
    }

    /**
     * Returns a map that associates each vertex reachable from `src` along a non-backtracking path
     * with a `PathEnd` object. The `PathEnd` object summarizes relevant information about the
     * shortest non-backtracking simple path from `src` to that vertex. A non-backtracking path
     * never contains two consecutive edges between the same two vertices (e.g., v -> w -> v). As a
     * part of this requirement, the first edge in the returned path cannot backtrack `previousEdge`
     * (when `previousEdge` is not null). Requires that if `previousEdge != null` then
     * `previousEdge.head().equals(src)`.
     */
    static <V extends Vertex<E>, E extends WeightedEdge<V>> Map<V, PathEnd<E>> pathInfo(V src,
            E previousEdge) {

        assert previousEdge == null || previousEdge.head().equals(src);

        Map<V, PathEnd<E>> pathInfo = new HashMap<>();
        MinPQueue<V> frontier = new MinPQueue<>();
        frontier.addOrUpdate(src,0);
        pathInfo.put(src, new PathEnd<>(0, previousEdge));

        while(!frontier.isEmpty()){
            V current = frontier.remove();
            PathEnd<E> info = pathInfo.get(current);
            for (E edge : current.outgoingEdges()){
                V neighbor = edge.head();
                E next = info.lastEdge();
                if(next != null){
                    V valBefore = next.tail();
                    if(neighbor.equals(valBefore)){
                        continue;
                    }
                }
                double weight = info.distance() + edge.weight();
                PathEnd<E> oldInfo = pathInfo.get(neighbor);
                if(oldInfo == null || weight < oldInfo.distance()){
                    pathInfo.put(neighbor, new PathEnd<>(weight, edge));
                    frontier.addOrUpdate(neighbor, weight);
                }
            }
        }
        return pathInfo;
    }

    /**
     * Return the list of edges in the shortest non-backtracking path from `src` to `dst`, as
     * summarized by the given `pathInfo` map. Requires `pathInfo` conforms to the specification as
     * documented by the `pathInfo` method; it must contain the last edge on the shortest
     * non-backtracking simple paths from `src` to all reachable vertices.
     */
    static <V, E extends WeightedEdge<V>> List<E> pathTo(Map<V, PathEnd<E>> pathInfo, V src, V dst) {
        List<E> shortestPath = new ArrayList<>();
        PathEnd<E> edge = pathInfo.get(dst);
        V current = dst;
        while(!current.equals(src)){
            E lastEdge = edge.lastEdge();
            shortestPath.add(lastEdge);
            current = lastEdge.tail();
            edge = pathInfo.get(current);
            if (edge == null){
                return null;
            }
        }
        return reverseList(shortestPath);
    }

    private static <E> List<E> reverseList(List<E> list){
        List<E> newArrayList = new ArrayList<>();
        for(int i = list.size()-1; i >= 0; i--){
            newArrayList.add(list.get(i));
        }
        return newArrayList;
    }
}
