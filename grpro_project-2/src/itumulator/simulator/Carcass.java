package itumulator.simulator;

public class Carcass {
    boolean withFungi = false;
    int energy;

    public Carcass(boolean withFungi){
        this.withFungi = withFungi;
        this.energy = 30;
    }

    public int getEnergy(){
        return energy;
    }
}
