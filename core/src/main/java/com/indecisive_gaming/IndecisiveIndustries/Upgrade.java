package com.indecisive_gaming.IndecisiveIndustries;

final class Upgrade {
    final String name;
    final double baseCost;
    final double costGrowth;
    final double productionBonusPerLevel;
    int level;

    Upgrade(String name, double baseCost, double costGrowth, double productionBonusPerLevel) {
        this.name = name;
        this.baseCost = baseCost;
        this.costGrowth = costGrowth;
        this.productionBonusPerLevel = productionBonusPerLevel;
    }

    double currentCost() {
        return Math.ceil(baseCost * Math.pow(costGrowth, level));
    }

    double productionMultiplier() {
        return 1f + level * productionBonusPerLevel;
    }
}
