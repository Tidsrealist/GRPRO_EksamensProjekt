package itumulator.world.IO;

import java.util.List;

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
