package com.indecisive_gaming.IndecisiveIndustries;

enum ResourceKind {
    ORE("Ore"),
    CROPS("Crops"),
    IDEAS("Ideas");

    final String label;

    ResourceKind(String label) {
        this.label = label;
    }
}
