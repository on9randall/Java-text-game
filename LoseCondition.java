package org.uob.a2.gameobjects;
import org.uob.a2.simulation.Resource;

import org.uob.a2.gameobjects.GameMap;

public class LoseCondition implements EndCondition {
    public boolean isMet(GameMap gameMap) {

        Resource oxygen = gameMap.getResourceManage().getResource("oxygen");

        return oxygen != null && oxygen.getAmount() <= 0;
    }
    public String getMessage() {
        return "You have run out of oxygen. Game over!";
    }
}