package io.github.magneticraft.util;

public enum MGCResource {
    ALUMINIUM("aluminium", true, false, false, true, true),
    COBALT("cobalt", true, true, true, true, true),
    COPPER("copper", false, true, false, true, true),
    GOLD("gold", false, true, false, true, false),
    IRON("iron", false, true, false, true, true),
    LEAD("lead", true, true, true, true, true),
    MITHRIL("mithril", true, false, false, true, true),
    NICKEL("nickel", true, false, false, true, true),
    OSMIUM("osmium", true, false, false, true, true),
    PYRITE("pyrite", false, false, true, false, false),
    SILVER("silver", true, false, false, true, true),
    STEEL("steel", true, true, false, false, true),
    TIN("tin", true, false, false, true, true),
    TUNGSTEN("tungsten", true, true, true, true, true),
    ZINC("zinc", true, false, false, true, true);

    private final String name;
    private final boolean hasIngot;
    private final boolean hasPlate;
    private final boolean hasOre;
    private final boolean hasChunk;
    private final boolean hasNugget;

    MGCResource (String name, boolean hasIngot, boolean hasPlate, boolean hasOre, boolean hasChunk, boolean hasNugget) {
        this.name = name;
        this.hasIngot = hasIngot;
        this.hasPlate = hasPlate;
        this.hasOre = hasOre;
        this.hasChunk = hasChunk;
        this.hasNugget = hasNugget;
    }

    public String  getName()   { return this.name;      }
    public boolean hasIngot()  { return this.hasIngot;  }
    public boolean hasPlate()  { return this.hasPlate;  }
    public boolean hasOre()    { return this.hasOre;    }
    public boolean hasChunk()  { return this.hasChunk;  }
    public boolean hasNugget() { return this.hasNugget; }
}
