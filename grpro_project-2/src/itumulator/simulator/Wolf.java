package itumulator.simulator;

import itumulator.world.Location;
import itumulator.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Wolf extends Animal{
    final Pack pack;
    boolean inBurrow;

    public Wolf(Pack pack) {
        super(100);

        this.pack = pack;

        pack.join(this);

        this.inBurrow = false;
    }

    /* Checks if nearest packmate is within 3 tiles.
    If so, it will find a location that still keeps nearest packmate within 3 tiles, and moves there.*/

    private void moveTowardPack(World world) {
        world.setCurrentLocation(world.getLocation(this));
            Location nearestPackMate = nearestPackmate(world);
            Set<Location> neighbours = world.getEmptySurroundingTiles();
            if(nearestPackMate != null){
            if(neighbours.isEmpty()) {
                return;
            }
            List<Location> list = new ArrayList<>(neighbours);
            for(Location l : neighbours) {
                world.setCurrentLocation(l);
                Set<Location> checkIfClose = world.getSurroundingTiles(3);
                if(checkIfClose.contains(nearestPackMate) && world.isTileEmpty(l)) {
                    world.move(this, l);
                    break;
                }
            }
        } else {
            if (neighbours.isEmpty()) {
                return;
            }
            List<Location> list = new ArrayList<>(neighbours);
            Random random = new Random();
            Location l = list.get(random.nextInt(list.size()));
            world.move(this, l);
        }
    }
    //Lets wolves find nearestPackmate, up to a radius of 3 tiles, by checking further and further out.
    private Location nearestPackmate(World world) {
        world.setCurrentLocation(world.getLocation(this));
        for(int i = 1; i < 4; i++) {
            Set<Location> Checker = world.getSurroundingTiles(i);
            if (Checker.stream().anyMatch(Wolf.class::isInstance)) {
                for (Location l : Checker) {
                    if(world.getTile(l) instanceof Wolf) {
                        return l;
                    }

                }
            }
        }

        return null;
    }
    //If a wolf from a different pack is within a tile's distance, this will return it.
    private Wolf findRivalWolf(World world) {
        for (Location l : world.getSurroundingTiles(world.getLocation(this))) {
            Object other = world.getTile(l);
            if (other instanceof Wolf w && !pack.isMember(w)) {
                return w;
            }
        }
        return null;
    }

    private void fight(World world, Wolf rival){
        if(world.getNonBlocking(world.getLocation(this)) != null) {
            world.delete(world.getNonBlocking(world.getLocation(this)));
        }
        if(world.getNonBlocking(world.getLocation(rival)) != null) {
            world.delete(world.getNonBlocking(world.getLocation(rival)));
        }
        world.setTile(world.getLocation(this), new Blood());
        world.setTile(world.getLocation(rival), new Blood());

        rival.die(world);
    }

    private void hunt(World world) {
        world.setCurrentLocation(world.getLocation(this));
        Location l = this.findNearestPrey(world);
        world.move(this, l);
        Rabbit prey = (Rabbit) world.getTile(l);
        if(world.getNonBlocking(world.getLocation(prey)) != null) {
            world.delete(world.getNonBlocking(world.getLocation(prey)));
        }
        world.setTile(world.getLocation(prey), new Blood());
        prey.die();
        energy = 100;
    }

    private Location findNearestPrey(World world) {
        world.setCurrentLocation(world.getLocation(this));
        for(int i = 1; i < 4; i++) {
            Set<Location> Checker = world.getSurroundingTiles(i);
            if (Checker.stream().anyMatch(Rabbit.class::isInstance)) {
                for (Location l : Checker) {
                    if(world.getTile(l) instanceof Rabbit) {
                        return l;
                    }
                }
            }
        }

        return null;

    }

    @Override
    protected void doAct(World world) {
        world.setCurrentLocation(world.getLocation(this));

        if(world.isDay()) {
            if(inBurrow) {
                world.setTile(world.getLocation(pack.getPackBurrow()), this);
                this.inBurrow = false;
            }
        }
        if(world.isNight()) {
            if(!inBurrow) {
                this.findBurrow(world);
            }
        } else {
            Wolf rival = findRivalWolf(world);
            if (rival != null) {
                fight(world, rival);
                return;
            }

            if (energy < 50) { //Hunts if hungry
                this.hunt(world);
                return;
            }

            moveTowardPack(world);
        }
    }

    @Override
    protected int energyCostPerStep() {
        Random random = new Random();
        return random.nextInt(4,8);
    }

    public void findBurrow(World world) {
        if(pack.getPackBurrow() != null) {
            world.move(this, world.getLocation(pack.getPackBurrow()));
            world.remove(this);
            this.inBurrow = true;
        } else {
            if(world.getNonBlocking(world.getLocation(this)) != null) {
                world.delete(world.getNonBlocking(world.getLocation(this)));
            }
            pack.assignPackBurrow(new WolfBurrow(pack));
            world.setTile(world.getLocation(this), pack.getPackBurrow());
            world.remove(this);
            this.inBurrow = true;
        }
    }

    //maybe use a method from Movement class?

    public void die(World world) {
        pack.remove(this);
        super.die(world);
    }
}