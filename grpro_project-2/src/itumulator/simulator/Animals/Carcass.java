package itumulator.simulator.Animals;

import itumulator.simulator.Actor;
import itumulator.simulator.forages.Fungi;
import itumulator.world.Location;
import itumulator.world.World;

public class Carcass implements Actor {
    private boolean fungi;
    int energy;
    int decay;

    public Carcass(boolean withFungi) {
        this.fungi = withFungi;
        this.energy = 30;
        this.decay = 100;
    }

    public boolean getFungiBool() { return fungi; }
    public void setFungi(boolean fungi) { this.fungi = fungi; }

    public int getEnergy() { return energy; }
    public int getDecay() { return decay; }

    protected int getFungiCountdown() { return 100; }

    @Override
    public void act(World world) {
        if (decay <= 0) {
            Location l = world.getLocation(this); // before deleting
            world.delete(this);
            if (fungi) {
                new Fungi(l, world, getFungiCountdown());
            }
        } else {
            decay -= 5;
        }
    }
}