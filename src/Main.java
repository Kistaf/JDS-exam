import java.awt.*;
import java.io.IOException;

import models.animals.Animal;
import registry.Registry;
import itumulator.executable.Program;
import itumulator.world.World;
import utils.ThemeReader;

public class Main {

    /**
     * Entry point for the program & simulation
     */
    static void main() {
        try {
            ThemeReader reader = new ThemeReader("resources/tema/tema1/week-1/t1-2cde.txt");
//            ThemeReader reader = new ThemeReader("resources/tema/tema2/week-2/tf2-1.txt");
//            ThemeReader reader = new ThemeReader("resources/tema/tema3/week-3/t3-2ab.txt");

            Program p = new Program(reader.getWorldSize(), 800, 500);
            World w = p.getWorld();

            try {
                Registry.load(w, reader.getEntities());
            } catch (Exception e) {
                System.out.println(e.getMessage());
                System.exit(1);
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
