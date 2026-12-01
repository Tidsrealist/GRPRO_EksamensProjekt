package itumulator.simulator.forages;

import itumulator.simulator.Actor;
import itumulator.simulator.Animals.Carcass;
import itumulator.simulator.Animals.CarcassSmall;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.HashSet;
import java.util.Set;

public class Fungi implements Actor {
    Location spawnLoc;
    World world;
    int deathCountdown;
    Carcass carcass;
    Set<Location> spreadable = new HashSet<>();
    public Fungi(Location spawnLoc, World world, int deathCountdown){
        this.spawnLoc = spawnLoc;
        world.setTile(spawnLoc,this);
        this.deathCountdown = deathCountdown;
    }

    public boolean canSpread(World world) {
        spreadable.clear(); // avoid stale entries from earlier ticks
        Set<Location> neighbours = world.getSurroundingTiles(7);
        for (Location l : neighbours) {
            Object tile = world.getTile(l);
            if (tile instanceof Carcass c && !c.getFungiBool()) {
                spreadable.add(l);
            }
        }
        return !spreadable.isEmpty();
    }

    public void spreadFungi(World world) {
        for (Location l : spreadable) {
            if (world.getTile(l) instanceof Carcass c) {
                c.setFungi(true);
            }
        }
        deathCountdown = 200;
    }

    @Override
    public void act(World world) {
        if(deathCountdown<=0){
            Location l = spawnLoc;
            if(world.getNonBlocking(l) == null) {
                world.remove(this);
                world.setTile(l, new Grass());
            }
            world.delete(this);
        } else{
            deathCountdown -= 10;
            if(canSpread(world)){
                spreadFungi(world);
            }
        }
    }
}
