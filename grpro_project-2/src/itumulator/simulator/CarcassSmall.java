package itumulator.simulator;

import itumulator.world.World;

public class CarcassSmall extends Carcass implements Actor {
    int energi;
    CarcassSmall(boolean withFungi) {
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
