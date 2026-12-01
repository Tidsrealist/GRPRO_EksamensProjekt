package itumulator.simulator.Animals;

import itumulator.simulator.Actor;
import itumulator.simulator.forages.Fungi;
import itumulator.world.Location;
import itumulator.world.World;

public class Carcass implements Actor {
    private boolean withFungi;
    int energy;
    int decay;

    public Carcass(boolean withFungi) {
        this.withFungi = withFungi;
        this.energy = 30;
        this.decay = 100;
    }

    public boolean getFungiBool() { return this.withFungi; }
    public void setFungi(boolean fungi) { this.withFungi = fungi; }

    public int getEnergy() { return this.energy; }
    public int getDecay() { return this.decay; }
    public void setDecay(int decay) {
        this.decay = getDecay()-decay;
    }

    protected int getFungiCountdown() { return 100; }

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