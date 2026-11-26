package itumulator.simulator;

public class CarcassSmall extends Carcass{
    int energi;
    CarcassSmall(boolean withFungi) {
        super(withFungi);
        energi = 10;
    }

    public int getEnergi(){
        return energi;
    }
}
