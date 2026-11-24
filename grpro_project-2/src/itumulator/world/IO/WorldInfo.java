package itumulator.world.IO;

import java.util.List;

public record WorldInfo(int size, List<SpawnRequest> spawns) {
}
