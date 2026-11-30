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
        Set<Location> neighbours = world.getSurroundingTiles(3);
        for(Location l : neighbours){
            if (world.getTile(l) instanceof Carcass && !carcass.getFungiBool()
                || world.getTile(l) instanceof CarcassSmall && !carcass.getFungiBool()){
                spreadable.add(l);
            }
        }
        return !spreadable.isEmpty();
    }

    public void spreadFungi(World world){
        for (Location l : spreadable){
            if (world.getTile(l) instanceof Carcass){
                world.setTile(l,new Carcass(true));
            } else if(world.getTile(l) instanceof CarcassSmall){
                world.setTile(l,new CarcassSmall(true));
            }
        }
        deathCountdown = 80;
    }

    @Override
    public void act(World world) {
        if(deathCountdown<=0){
            world.delete(this);
        } else{
            deathCountdown -= 10;
            if(canSpread(world)){
                spreadFungi(world);
            }
        }
    }
}
