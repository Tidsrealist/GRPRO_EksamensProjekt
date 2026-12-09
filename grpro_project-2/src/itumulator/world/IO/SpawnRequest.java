package itumulator.world.IO;

import itumulator.simulator.Animals.Animal;
import itumulator.world.Location;

/**
 * The spawn request is made by the InputParser, and contains data about the {@link Animal} type, amount, and {@link Location}.
 */
public class SpawnRequest{
    String type, subType;
    int amount;
    Location location;
    SpawnRequest(String type, String subType, int amount, Location location){
        this.type = type;
        this.subType = subType;
        this.amount = amount;
        this.location = location;
    }

    public String getType(){
        return type;
    }

    public String getSubType(){
        return subType;
    }

    public int getAmount(){
        return amount;
    }

    public Location getLocation(){
        return location;
    }
}
