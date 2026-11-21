package itumulator.simulator;

import itumulator.world.World;

public class Bear extends Animal {
    int territoryX;
    int territoryY;

    public Bear(){
        super(100);
        this.territoryX = 0;
        this.territoryY = 0;
    }
    public Bear(int x, int y){
        super(100);
        this.territoryX = x;
        this.territoryY = y;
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
