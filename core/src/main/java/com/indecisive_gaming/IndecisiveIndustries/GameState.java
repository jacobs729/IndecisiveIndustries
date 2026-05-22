package com.indecisive_gaming.IndecisiveIndustries;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

final class GameState {
    final EnumMap<ResourceKind, Resource> resources = new EnumMap<>(ResourceKind.class);
    final List<Department> departments = new ArrayList<>();
    double credits = 25;
    int efficiencyMemoLevel;

    GameState() {
        for (ResourceKind kind : ResourceKind.values()) {
            resources.put(kind, new Resource(kind));
        }

        departments.add(new Department(
            "mining",
            "Mining",
            "We are pivoting into rocks.",
            ResourceKind.ORE,
            1.0,
            1.0,
            new Upgrade("Committee-Approved Pickaxes", 15, 1.65, 0.75)
        ));
        departments.add(new Department(
            "farming",
            "Farming",
            "Agriculture has been approved by upper management for now.",
            ResourceKind.CROPS,
            0.7,
            1.2,
            new Upgrade("Harvest Optimization Deck", 15, 1.6, 0.75)
        ));
        departments.add(new Department(
            "research",
            "Research",
            "Research has discovered the concept of productivity.",
            ResourceKind.IDEAS,
            0.08,
            0,
            new Upgrade("Brainstorming Rooms With Doors", 40, 1.8, 0.8)
        ));
    }

    void update(float deltaSeconds) {
        for (Department department : departments) {
            resource(department.resourceKind).amount += productionPerSecond(department) * deltaSeconds;
        }
    }

    Department department(String id) {
        for (Department department : departments) {
            if (department.id.equals(id)) {
                return department;
            }
        }
        throw new IllegalArgumentException("Unknown department: " + id);
    }

    Resource resource(ResourceKind kind) {
        return resources.get(kind);
    }

    double productionPerSecond(Department department) {
        return department.baseProductionPerSecond
            * department.upgrade.productionMultiplier()
            * bonusMultiplier(department.id);
    }

    double bonusMultiplier(String departmentId) {
        double multiplier = 1;
        if (("mining".equals(departmentId) || "farming".equals(departmentId)) && efficiencyMemoLevel > 0) {
            multiplier += efficiencyMemoLevel * 0.15;
        }
        if ("farming".equals(departmentId) && department("mining").upgrade.level >= 2) {
            multiplier += 0.10;
        }
        if ("research".equals(departmentId) && department("farming").upgrade.level >= 2) {
            multiplier += 0.10;
        }
        return multiplier;
    }

    boolean buyUpgrade(Department department) {
        double cost = department.upgrade.currentCost();
        if (credits < cost) {
            return false;
        }
        credits -= cost;
        department.upgrade.level++;
        return true;
    }

    boolean sellResource(Department department) {
        Resource resource = resource(department.resourceKind);
        if (department.creditValuePerResource <= 0 || resource.amount < 1) {
            return false;
        }
        credits += Math.floor(resource.amount) * department.creditValuePerResource;
        resource.amount -= Math.floor(resource.amount);
        return true;
    }

    int memoCost() {
        return 8 + efficiencyMemoLevel * 12;
    }

    boolean buyEfficiencyMemo() {
        Resource ideas = resource(ResourceKind.IDEAS);
        if (ideas.amount < memoCost()) {
            return false;
        }
        ideas.amount -= memoCost();
        efficiencyMemoLevel++;
        return true;
    }

    List<Bonus> bonusesFor(Department department) {
        List<Bonus> bonuses = new ArrayList<>();
        if ("mining".equals(department.id) || "farming".equals(department.id)) {
            bonuses.add(new Bonus(
                "Efficiency Memos",
                "+" + (efficiencyMemoLevel * 15) + "% from Research. Synergy detected. Please pretend this was planned.",
                efficiencyMemoLevel > 0
            ));
        }
        if ("farming".equals(department.id)) {
            bonuses.add(new Bonus(
                "Better Tools",
                "+10% from Mining level 2.",
                department("mining").upgrade.level >= 2
            ));
        }
        if ("research".equals(department.id)) {
            bonuses.add(new Bonus(
                "Employee Snacks",
                "+10% from Farming level 2.",
                department("farming").upgrade.level >= 2
            ));
        }
        return bonuses;
    }
}
