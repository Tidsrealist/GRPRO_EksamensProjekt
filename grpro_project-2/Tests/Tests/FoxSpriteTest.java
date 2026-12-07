package Tests;

import itumulator.simulator.Animals.Fox;
import itumulator.simulator.Animals.Rabbit;
import itumulator.simulator.burrows.Burrow;
import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Ligger i samme package som Fox, så vi kan bruge protected setEnergy().
class FoxSpriteTest {

    private World world;
    private Fox fox;

    @BeforeEach
    void setUp() {
        world = new World(5);
        world.setNight();                       // ræven er kun aktiv om natten

        // Et kaninhul med en kanin i, midt på kortet
        Burrow burrow = new Burrow();
        world.setTile(new Location(2, 2), burrow);

        Rabbit rabbit = new Rabbit();
        burrow.addInhabitant(rabbit);
        world.add(rabbit);                      // kaninen er i verden, men ikke på kortet

        // Sulten ræv lige ved siden af hullet
        fox = new Fox();
        fox.setEnergy(10);                      // under hungerThreshold (37)
        world.setTile(new Location(2, 3), fox);
    }

    @Test
    void foxStartsWithNormalSprite() {
        assertEquals("fox", fox.getInformation().getImageKey());
    }

    @Test
    void foxShowsRabbitSpriteAfterRaid() {
        fox.act(world);                         // sulten + ved hullet -> raider
        assertEquals("fox-with-rabbit", fox.getInformation().getImageKey());
    }

    @Test
    void foxGoesBackToNormalSpriteAfterCarryTurns() {
        fox.act(world);                         // raid, carryTicks = 5

        for (int i = 0; i < 4; i++) {
            fox.act(world);
            assertEquals("fox-with-rabbit", fox.getInformation().getImageKey(),
                    "should still carry the rabbit after " + (i + 1) + " more turns");
        }

        fox.act(world);                         // 5. tick efter raidet
        assertEquals("fox", fox.getInformation().getImageKey());
    }
}