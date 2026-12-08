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
            ThemeReader reader = new ThemeReader("resources/tema/tema3/week-3/t3-2ab.txt");

            Program p = new Program(reader.getWorldSize(), 800, 500);
            World w = p.getWorld();

            try {
                Registry.load(w, reader.getEntities());
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }

            p.show();
            while (w.getEntities().keySet().stream().anyMatch(entity -> entity instanceof Animal)) {
                p.simulate();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
