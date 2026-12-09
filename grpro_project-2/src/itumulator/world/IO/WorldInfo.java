package itumulator.world.IO;

import java.util.List;

/**
 * The world info contains data about how the world will be setup, created by the {@link InputParser}.
 * It has the integer describing the size of the world, as well as a list of {@link SpawnRequest}
 */
public class WorldInfo{
    int size;
    List<SpawnRequest> spawns;
    WorldInfo(int size, List<SpawnRequest> spawns){
        this.size = size;
        this.spawns = spawns;
    }

    public List<SpawnRequest> getSpawns(){
        return spawns;
    }

    public int getSize(){
        return size;
    }
}
