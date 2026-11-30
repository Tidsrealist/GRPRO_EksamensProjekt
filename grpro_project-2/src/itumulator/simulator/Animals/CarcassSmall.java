package itumulator.simulator.Animals;

import itumulator.simulator.Actor;
import itumulator.simulator.forages.Fungi;
import itumulator.world.World;

public class CarcassSmall extends Carcass implements Actor {
    int energi;
    public CarcassSmall(boolean withFungi) {
        super(withFungi);
        this.energi = 10;
        this.decay = 80;
    }

    @Override
    public void act(World world) {
        if(getDecay()<=0){
            if(withFungi){
                new Fungi(world.getLocation(this),world,80);
                world.remove(this);
            }else{
                world.remove(this);
            }
        } else{
            decay -= 5;
        }
    }
}
