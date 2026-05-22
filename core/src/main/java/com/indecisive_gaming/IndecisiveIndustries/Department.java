package com.indecisive_gaming.IndecisiveIndustries;

final class Department {
    final String id;
    final String name;
    final String flavor;
    final ResourceKind resourceKind;
    final double baseProductionPerSecond;
    final double creditValuePerResource;
    final Upgrade upgrade;

    Department(
        String id,
        String name,
        String flavor,
        ResourceKind resourceKind,
        double baseProductionPerSecond,
        double creditValuePerResource,
        Upgrade upgrade
    ) {
        this.id = id;
        this.name = name;
        this.flavor = flavor;
        this.resourceKind = resourceKind;
        this.baseProductionPerSecond = baseProductionPerSecond;
        this.creditValuePerResource = creditValuePerResource;
        this.upgrade = upgrade;
    }
}
