package itumulator.simulator.Animals;

import itumulator.simulator.Actor;
import itumulator.simulator.forages.Fungi;
import itumulator.world.World;

/**
 * A smaller carcass than {@link Carcass}. Spawned in when a rabbit dies.
 */
public class CarcassSmall extends Carcass {
    int energi;

    /**
     * initializes the CarcassSmall. It calls the constructor for {@link Carcass} and sets the energi and decay.
     * @param withFungi if the carcass has a fungal infection or not.
     */
    public CarcassSmall(boolean withFungi) {
        super(withFungi);
        this.energi = 10;
        this.decay = 80;
    }

    /**
     * Provides the fungi countdown, determining how long the {@link Fungi} exists after the decay of the Carcass.
     * @return an integer, describing the fungi countdown.
     */
    @Override
    protected int getFungiCountdown() { return 80; }
}