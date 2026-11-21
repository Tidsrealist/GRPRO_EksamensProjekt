package itumulator.simulator;

import itumulator.world.Location;
import itumulator.world.World;

public class Wolf extends Animal{
    final Pack pack;

    public Wolf(Pack pack) {
        super(100);

        this.pack = pack;

        pack.join(this);
    }

    private void moveTowardPack(World world, Location here) {
        Location nearestPackMate = nearestPackmate(world, here);
        if(nearestPackMate == null){
            System.out.println("filler");
            //If there isn't a nearestPackMate it should maybe just walk around randomly.
        }
    }
    private Location nearestPackmate(World world, Location here) {
        //
        Location packMateLocation = null;
        return packMateLocation;
    }

    private Wolf findRivalWolf(World world, Location here) {
        for (Location l : world.getSurroundingTiles(here)) {
            Object other = world.getTile(l);
            if (other instanceof Wolf w && !pack.isMember(w)) {
                return w;
            }
        }
        return null;
    }

    private void fight(World world, Wolf rival){

    }

    @Override
    protected void doAct(World world) {
        Location here = world.getLocation(this);

        Wolf rival = findRivalWolf(world, here);
        if (rival != null) {
            fight(world, rival);
        }

        //hunt if hungry method here

        //
        moveTowardPack(world, here);
    }

    @Override
    protected int energyCostPerStep() {
        return 1;
    }

    //maybe use a method from Movement class?

    public void die(World world) {
        pack.remove(this);
        super.die(world);
    }
}