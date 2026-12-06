import java.awt.*;
import java.io.IOException;

import models.animals.Animal;
import registry.Registry;
import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.world.World;
import models.animals.Rabbit;
import models.animals.Wolf;
import models.plants.Grass;
import models.structures.RabbitHole;
import models.structures.Carcass;
import models.structures.WolfDen;
import utils.ThemeReader;

public class Main {

    public static void main(String[] args) {
        try {
            ThemeReader reader = new ThemeReader("resources/tema/tema2/week-2/tf2-1.txt");

            Program p = new Program(reader.getWorldSize(), 800, 200);
            World w = p.getWorld();

            Registry.load(w, reader.getEntities());

            p.show();
            for (int i = 0; i < 1000; i++) {
                p.simulate();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
