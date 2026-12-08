package org.uob.a2.gameobjects;
import org.uob.a2.simulation.Resource;
import org.uob.a2.gameobjects.GameMap;

public class WinCondition implements EndCondition {
    public boolean isMet(GameMap gameMap) {
        Resource oxygen = gameMap.getResourceManage().getResource("oxygen");
        return gameMap.isAlienDefeated()
                && gameMap.getCurrentRoom().getName().endsWith("(R5)")
                && oxygen != null
                && oxygen.getAmount() >= 10;
    }
    public String getMessage() {
        return "You defeated the alien and escaped with enough oxygen. You win!";
    }
}