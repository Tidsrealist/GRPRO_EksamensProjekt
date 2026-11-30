package itumulator.simulator.Animals;

import itumulator.simulator.Actor;
import itumulator.simulator.forages.Fungi;
import itumulator.world.World;

public class CarcassSmall extends Carcass {
    int energi;

    public CarcassSmall(boolean withFungi) {
        super(withFungi);
        this.energi = 10;
        this.decay = 80;
    }

    @Override
    protected int getFungiCountdown() { return 80; }
}