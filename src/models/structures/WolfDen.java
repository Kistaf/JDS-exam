package models.structures;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.NonBlocking;
import models.animals.Wolf;
import models.animals.WolfPack;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class WolfDen implements NonBlocking, DynamicDisplayInformationProvider {
    private List<Wolf> occupyingWolfs;

    public WolfDen(){
        occupyingWolfs = new ArrayList<>();
    }

    public List<Wolf> getOccupyingWolfs() {
        return occupyingWolfs;
    }

    public void enter(Wolf wolf){
        occupyingWolfs.add(wolf);
    }

    public void exit(Wolf wolf){
        occupyingWolfs.remove(wolf);
    }


    @Override
    public DisplayInformation getInformation() {
        return new DisplayInformation(Color.DARK_GRAY, "hole");
    }
}
