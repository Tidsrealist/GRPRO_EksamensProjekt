package itumulator.simulator;

public class Carcass {
    boolean withFungi = false;
    int energi;

    public Carcass(boolean withFungi){
        this.withFungi = withFungi;
        this.energi = 30;
    }

    public int getEnergi(){
        return energi;
    }
}
