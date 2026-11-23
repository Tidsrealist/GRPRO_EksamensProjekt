package itumulator.simulator;

import itumulator.world.Location;
import itumulator.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Wolf extends Animal{
    final Pack pack;

    public Wolf(Pack pack) {
        super(100);

        this.pack = pack;

        pack.join(this);
    }

    /* Checks if nearest packmate is within 3 tiles.
    If so, it will find a location that still keeps nearest packmate within 3 tiles, and moves there.*/

    private void moveTowardPack(World world, Location here) {
        world.setCurrentLocation(world.getLocation(this));
        Location nearestPackMate = nearestPackmate(world, here);
        Set<Location> neighbours = world.getEmptySurroundingTiles();
        Set<Location> TrackNearestPackmate = world.getSurroundingTiles(3);
        if(nearestPackMate == !null && TrackNearestPackmate.contains(nearestPackMate)){
            if(neighbours.isEmpty()) {
                return;
            }
            List<Location> list = new ArrayList<>(neighbours);
            for(Location l : neighbours) {
                world.setCurrentLocation(l);
                Set<Location> checkIfClose = world.getSurroundingTiles(3);
                if(checkIfClose.contains(nearestPackMate) && world.isTileEmpty(l)) {
                    world.move(this, l);
                    break;
                }
            }
        } else {
            if (neighbours.isEmpty()) {
                return;
            }
            List<Location> list = new ArrayList<>(neighbours);
            Random random = new Random();
            Location l = list.get(random.nextInt(list.size()));
            world.move(this, l);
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