package itumulator.simulator.Animals;

import itumulator.simulator.Actor;
import itumulator.simulator.forages.Fungi;
import itumulator.world.Location;
import itumulator.world.World;

/**
 * A carcass, left in the world after an animal dies. Edible for all predator animals.
 */
public class Carcass implements Actor {
    private boolean withFungi;
    protected int energy;
    protected int decay;

    /**
     * Initializes the Carcass, as well as if it has {@link Fungi}, it's energy level, and it's decay level.
     * @param withFungi a boolean describing if the Carcass is infected with {@link Fungi} or not.
     */
    public Carcass(boolean withFungi) {
        this.withFungi = withFungi;
        this.energy = 30;
        this.decay = 100;
    }

    /**
     * Provides the boolean describing the presence of {@link Fungi} infection.
     * @return a boolean, if it has fungi or not.
     */
    public boolean getFungiBool() { return this.withFungi; }

    /**
     * Sets the boolean {@link withFungi}.
     * @param fungi the boolean value it will be set to.
     */
    public void setFungi(boolean fungi) { this.withFungi = fungi; }

    /**
     * Provides the energy level of the Carcass.
     * @return an integer, describing the energy level
     */
    public int getEnergy() { return this.energy; }

    /**
     * Provides the decay level.
     * @return an integer, describing the decay level.
     */
    public int getDecay() { return this.decay; }

    /**
     * Sets the decay level to a given value. Primarily for testing purposes.
     * @param decay the integer that decay will be set to.
     */
    public void setDecay(int decay) {
        this.decay = getDecay()-decay;
    }

    /**
     * Provides the fungi countdown, describing how long the {@link Fungi} stays after the carcass has decayed.
     * @return an integer for the fungi countdown. Always 100.
     */
    protected int getFungiCountdown() { return 100; }

    /**
     * Checks if decay has reached 0 or below. If it has, it will be deleted.
     * If the carcass has a fungal infection, a mushroom will be placed in it's place.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    public void act(World world) {
        if (getDecay() <= 0) {
            Location l = world.getLocation(this); // before deleting
            world.delete(this);
            if (getFungiBool()) {
                new Fungi(l, world, getFungiCountdown());
            }
        } else {
            setDecay(5);
        }
    }
}