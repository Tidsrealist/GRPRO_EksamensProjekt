package itumulator.simulator.Animals;

import itumulator.simulator.Actor;
import itumulator.simulator.forages.Fungi;
import itumulator.world.Location;
import itumulator.world.World;

public class Carcass implements Actor {
    boolean withFungi = false;
    int energy;
    int decay;

    public Carcass(boolean withFungi){
        this.withFungi = withFungi;
        this.energy = 30;
        this.decay = 100;
    }

    public int getEnergy(){
        return energy;
    }

    public int getDecay() {return decay;}

    public boolean getFungiBool(){
        return withFungi;
    }

    @Override
    public void act(World world) {
        if(getDecay()<=0){
            if(getFungiBool()){
                Location l = world.getLocation(this);
                world.delete(this);
                new Fungi(l,world,100);
            }else{
                world.delete(this);
            }
        } else{
            decay -= 5;
        }
    }
}
