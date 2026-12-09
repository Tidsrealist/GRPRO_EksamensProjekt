package itumulator.simulator.forages;

import itumulator.simulator.Actor;
import itumulator.simulator.Animals.Carcass;
import itumulator.simulator.Animals.CarcassSmall;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.HashSet;
import java.util.Set;

/**
 * Provides a Fungi. Fungi will infect {@link Carcass}, and it'll be placed on the ground after the carcass decays.
 */
public class Fungi implements Actor {
    Location spawnLoc;
    World world;
    public int deathCountdown;
    Carcass carcass;
    Set<Location> spreadable = new HashSet<>();

    /**
     * Creates a Fungi.
     * @param spawnLoc the {@link Location} where the Fungi is spawned.
     * @param world providing details of the position on which the actor is currently located and much more.
     * @param deathCountdown The time until the Fungi dies out without a {@link Carcass} to infect.
     */
    public Fungi(Location spawnLoc, World world, int deathCountdown){
        this.spawnLoc = spawnLoc;
        world.setTile(spawnLoc,this);
        this.deathCountdown = deathCountdown;
    }

    /**
     * Checks in a 7-tile radius, if there are any available {@link Carcass} to infect.
     * @param world providing details of the position on which the actor is currently located and much more.
     * @return a boolean value, true if there is a target to spread to, false if not.
     */
    public boolean canSpread(World world) {
        spreadable.clear(); // avoid stale entries from earlier ticks
        world.setCurrentLocation(world.getLocation(this));
        Set<Location> neighbours = world.getSurroundingTiles(7);
        for (Location l : neighbours) {
            Object tile = world.getTile(l);
            if (tile instanceof Carcass c && !c.getFungiBool()) {
                spreadable.add(l);
            }
        }
        return !spreadable.isEmpty();
    }

    /**
     * Spreads the Fungal infection to all available {@link Carcass} and sets the deathcountdown to 200.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    public void spreadFungi(World world) {
        for (Location l : spreadable) {
            if (world.getTile(l) instanceof Carcass c) {
                c.setFungi(true);
            }
        }
        deathCountdown = 200;
    }

    /**
     * The primary method that decides and calls the actions the fungi will take for a step.
     * If the deathCountdown has reached 0, the fungi will be removed. If there isn't any
       {@link itumulator.world.NonBlocking} objects beneath it a patch of {@link Grass} will be placed.
     * if the deathCountdown is not below 0, 10 will be subtracted.
     * If the Fungi can spread, it will spread.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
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
