package itumulator.simulator;

import itumulator.world.Location;
import itumulator.world.World;

public class Bear extends Animal {
    Location territory;

    public Bear(){
        super(100);
        this.territory = new Location(0,0);
    }
    public Bear(Location location){
        super(100);
        this.territory = location;
    }


    @Override
    public void act(World world) {

    }

    @Override
    protected void doAct(World world) {

    }

    @Override
    protected int energyCostPerStep() {
        return 1;
    }

    @Override
    protected void die(World world) {
    }
}
