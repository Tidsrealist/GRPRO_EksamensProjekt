package itumulator.world.IO;

import itumulator.world.Location;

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
